package com.praisetechzw.netindicator.engine.service

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import com.praisetechzw.netindicator.data.preferences.AppPreferencesDataSource
import com.praisetechzw.netindicator.domain.model.NetworkSnapshot
import com.praisetechzw.netindicator.domain.model.NetworkType
import com.praisetechzw.netindicator.domain.repository.NetworkRepository
import com.praisetechzw.netindicator.engine.NetworkMonitor
import com.praisetechzw.netindicator.engine.NetworkState
import com.praisetechzw.netindicator.engine.NetworkStateDetector
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * Low-CPU foreground service powering NetPulse.
 * - Pauses polling and Binder notification updates when the screen turns off (optional, default ON).
 * - Resets TrafficStats baselines ONLY on genuine network transitions (prevents stuck 0 readings).
 * - Gates all Room usage writes strictly on connected states (prevents phantom offline usage).
 * - Tracks midnight day rollover so "Today" usage always resets accurately.
 * - Survives Recents swipe-away via START_STICKY and cleans up every listener in onDestroy().
 */
@AndroidEntryPoint
class NetPulseService : Service() {

    companion object {
        const val ACTION_START = "ACTION_START_MONITORING"
        const val ACTION_STOP = "ACTION_STOP_MONITORING"
        const val NOTIFICATION_ID = 48291
        const val CHANNEL_ID = "net_pulse_foreground_channel"
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var uiUpdateJob: Job? = null
    private var stateWatchJob: Job? = null
    private var prefsWatchJob: Job? = null
    private var usageWatchJob: Job? = null

    @Volatile private var lastObservedState: NetworkState? = null
    @Volatile private var lastSnapshotMs: Long = 0L
    @Volatile private var observedEpochDay: Long = -1L
    @Volatile private var pauseOnScreenOff: Boolean = true
    @Volatile private var isScreenOn: Boolean = true
    private var isScreenReceiverRegistered: Boolean = false

    @Inject lateinit var repository: NetworkRepository
    @Inject lateinit var networkMonitor: NetworkMonitor
    @Inject lateinit var stateDetector: NetworkStateDetector
    @Inject lateinit var preferencesDataSource: AppPreferencesDataSource

    private lateinit var notificationManager: NetPulseNotificationManager

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    isScreenOn = false
                    if (pauseOnScreenOff) {
                        networkMonitor.setPaused(true)
                    }
                }
                Intent.ACTION_SCREEN_ON -> {
                    isScreenOn = true
                    stateDetector.refreshActiveNetworkState()
                    networkMonitor.setPaused(false)
                    notificationManager.resetDiffCache()
                    notificationManager.updateNotification(
                        networkMonitor.speedFlow.value,
                        stateDetector.networkStateFlow.value,
                        force = true
                    )
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = NetPulseNotificationManager(applicationContext)
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        isScreenOn = pm?.isInteractive ?: true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopForegroundMonitoring()
            ACTION_START, null -> startForegroundMonitoring()
        }
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Keep foreground monitoring running smoothly when the user swipes the app away from Recents
        super.onTaskRemoved(rootIntent)
    }

    private fun startForegroundMonitoring() {
        val notification = notificationManager.buildInitialNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        registerScreenReceiver()
        ServiceController.updateServiceState(true)
        stateDetector.startDetection()
        networkMonitor.startMonitoring()

        observePreferences()
        observeNetworkTransitions()
        ensureTodayUsageObserver()
        updateDynamicNotification()
    }

    private fun registerScreenReceiver() {
        if (isScreenReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(screenReceiver, filter)
        }
        isScreenReceiverRegistered = true
    }

    private fun unregisterScreenReceiver() {
        if (!isScreenReceiverRegistered) return
        runCatching { unregisterReceiver(screenReceiver) }
        isScreenReceiverRegistered = false
    }

    private fun observePreferences() {
        prefsWatchJob?.cancel()
        prefsWatchJob = serviceScope.launch {
            preferencesDataSource.settingsFlow.collect { settings ->
                pauseOnScreenOff = settings.pauseOnScreenOff
                networkMonitor.setUpdateInterval(settings.refreshIntervalMs)
                networkMonitor.setPaused(pauseOnScreenOff && !isScreenOn)

                notificationManager.indicatorStyle = StatusBarIndicatorStyle.fromName(settings.statusBarStyle)
                notificationManager.displayMode = NotificationDisplayMode.fromName(settings.notificationDisplayMode)
                notificationManager.hideWhenDisconnected = settings.hideWhenDisconnected
                notificationManager.showDetailedSpeed = settings.showNotifications
                notificationManager.compactMode = settings.compactNotification

                notificationManager.updateNotification(
                    networkMonitor.speedFlow.value,
                    stateDetector.networkStateFlow.value,
                    force = true
                )
            }
        }
    }

    private fun observeNetworkTransitions() {
        stateWatchJob?.cancel()
        stateWatchJob = serviceScope.launch {
            stateDetector.networkStateFlow.collect { state ->
                // Only reset TrafficStats baselines when the connection state ACTUALLY changed
                if (lastObservedState != state) {
                    val previous = lastObservedState
                    lastObservedState = state
                    if (previous != null) {
                        networkMonitor.onNetworkChanged()
                    }
                    if (state != NetworkState.UNKNOWN) {
                        saveRealSnapshot(
                            state = state,
                            downloadBps = 0L,
                            uploadBps = 0L
                        )
                    }
                    notificationManager.updateNotification(
                        speed = networkMonitor.speedFlow.value,
                        state = state,
                        force = true
                    )
                }
            }
        }
    }

    private fun ensureTodayUsageObserver() {
        val today = LocalDate.now().toEpochDay()
        if (today == observedEpochDay && usageWatchJob?.isActive == true) return
        observedEpochDay = today
        usageWatchJob?.cancel()
        usageWatchJob = serviceScope.launch {
            repository.observeDailyUsage(today).collect { usage ->
                notificationManager.todayTotalBytes = if (usage == null) 0L
                else usage.totalDownloadBytes + usage.totalUploadBytes
            }
        }
    }

    private fun stopForegroundMonitoring() {
        cleanupCollectorsAndHardware()
        ServiceController.updateServiceState(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun cleanupCollectorsAndHardware() {
        uiUpdateJob?.cancel()
        stateWatchJob?.cancel()
        prefsWatchJob?.cancel()
        usageWatchJob?.cancel()
        unregisterScreenReceiver()
        stateDetector.stopDetection()
        networkMonitor.stopMonitoring()
        notificationManager.resetDiffCache()
    }

    private fun updateDynamicNotification() {
        uiUpdateJob?.cancel()
        uiUpdateJob = serviceScope.launch {
            combine(networkMonitor.speedFlow, stateDetector.networkStateFlow) { speed, state ->
                speed to state
            }.collect { (speed, state) ->
                ensureTodayUsageObserver()

                // Never accumulate offline ghost data
                val isConnected = state != NetworkState.DISCONNECTED && state != NetworkState.UNKNOWN
                if (isConnected && (speed.rxDeltaBytes > 0 || speed.txDeltaBytes > 0)) {
                    val mobileRx = speed.mobileRxDeltaBytes
                    val mobileTx = speed.mobileTxDeltaBytes
                    val remainingRx = (speed.rxDeltaBytes - mobileRx).coerceAtLeast(0L)
                    val remainingTx = (speed.txDeltaBytes - mobileTx).coerceAtLeast(0L)

                    when (state) {
                        NetworkState.MOBILE_DATA -> {
                            // Attribute full active mobile/hotspot delta reliably
                            repository.addUsage(0L, 0L, speed.rxDeltaBytes, speed.txDeltaBytes)
                        }
                        NetworkState.WIFI -> {
                            repository.addUsage(remainingRx, remainingTx, mobileRx, mobileTx)
                        }
                        NetworkState.VPN -> {
                            repository.addUsage(remainingRx, remainingTx, mobileRx, mobileTx)
                        }
                        else -> Unit
                    }

                    val now = System.currentTimeMillis()
                    if (now - lastSnapshotMs >= 30_000L) {
                        saveRealSnapshot(state, speed.downloadBytesPerSec, speed.uploadBytesPerSec)
                    }
                }

                // Skip redundant notification pushes while paused in eco screen-off mode
                if (isScreenOn || !pauseOnScreenOff) {
                    notificationManager.updateNotification(speed, state)
                }
            }
        }
    }

    private suspend fun saveRealSnapshot(
        state: NetworkState,
        downloadBps: Long,
        uploadBps: Long
    ) {
        val now = System.currentTimeMillis()
        lastSnapshotMs = now
        val networkType = when (state) {
            NetworkState.WIFI -> NetworkType.WIFI
            NetworkState.MOBILE_DATA -> NetworkType.MOBILE_4G
            NetworkState.VPN -> NetworkType.WIFI
            NetworkState.DISCONNECTED -> NetworkType.NONE
            NetworkState.UNKNOWN -> NetworkType.UNKNOWN
        }
        val snapshot = NetworkSnapshot(
            timestamp = now,
            networkType = networkType,
            ssid = null,
            signalStrength = null,
            downloadSpeedBps = downloadBps,
            uploadSpeedBps = uploadBps,
            pingMs = null,
            isConnected = state != NetworkState.DISCONNECTED && state != NetworkState.UNKNOWN,
            ipAddress = null,
            networkOperator = null,
            linkSpeedMbps = null
        )
        runCatching { repository.saveSnapshot(snapshot) }
    }

    override fun onDestroy() {
        cleanupCollectorsAndHardware()
        serviceScope.cancel()
        ServiceController.updateServiceState(false)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
