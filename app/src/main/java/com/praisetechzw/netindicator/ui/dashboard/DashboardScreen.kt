package com.praisetechzw.netindicator.ui.dashboard

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.praisetechzw.netindicator.domain.model.DailyUsageSummary
import com.praisetechzw.netindicator.engine.NetworkState
import com.praisetechzw.netindicator.engine.SpeedFormatter
import com.praisetechzw.netindicator.engine.service.ServiceController
import com.praisetechzw.netindicator.navigation.components.CollapsingTabScaffold
import com.praisetechzw.netindicator.navigation.components.LocalFloatingBarBottomPadding
import com.praisetechzw.netindicator.navigation.components.NavMotionTokens
import com.praisetechzw.netindicator.ui.components.NeumorphicButton
import com.praisetechzw.netindicator.ui.components.NeumorphicCard
import com.praisetechzw.netindicator.ui.components.NeumorphicIconWell
import com.praisetechzw.netindicator.ui.components.NeumorphicInsetWell
import com.praisetechzw.netindicator.ui.components.NeumorphicMetricTile
import com.praisetechzw.netindicator.ui.components.NeumorphicPulseDot
import com.praisetechzw.netindicator.ui.components.NeumorphicSpeedGauge
import com.praisetechzw.netindicator.ui.components.NeumorphicSplitBar
import com.praisetechzw.netindicator.ui.components.NeumorphicStaggeredReveal
import com.praisetechzw.netindicator.ui.components.NeumorphicThroughputWave
import com.praisetechzw.netindicator.ui.components.StatusBanner
import com.praisetechzw.netindicator.ui.theme.MobileAccent
import com.praisetechzw.netindicator.ui.theme.SignalBad
import com.praisetechzw.netindicator.ui.theme.SignalExcellent
import com.praisetechzw.netindicator.ui.theme.SignalFair
import com.praisetechzw.netindicator.ui.theme.TelemetryMediumStyle
import com.praisetechzw.netindicator.ui.theme.WifiAccent
import com.praisetechzw.netindicator.utils.FormatUtils

@Composable
fun DashboardScreen(
    listState: LazyListState = rememberLazyListState(),
    reducedMotion: Boolean = false,
    onNavigateToDiagnostics: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val bottomPadding = LocalFloatingBarBottomPadding.current
    val serviceController = remember(context) { ServiceController(context) }

    var notificationsEnabled by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    var batteryOptimized by remember {
        mutableStateOf(isBatteryOptimized(context))
    }
    var batteryBannerDismissed by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
                batteryOptimized = isBatteryOptimized(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isConnected = uiState.networkState != NetworkState.DISCONNECTED &&
        uiState.networkState != NetworkState.UNKNOWN

    val showNotificationBanner = !notificationsEnabled
    val showBatteryBanner = notificationsEnabled && batteryOptimized && !batteryBannerDismissed
    val showOfflineBanner = !isConnected && uiState.networkState != NetworkState.UNKNOWN

    CollapsingTabScaffold(
        title = "NetPulse",
        subtitle = "Real-time bandwidth instrument"
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 8.dp,
                bottom = bottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                AnimatedVisibility(
                    visible = showNotificationBanner || showBatteryBanner || showOfflineBanner,
                    enter = if (reducedMotion) fadeIn(snap()) else
                        expandVertically(tween(NavMotionTokens.PillCompactMs)) + fadeIn(tween(NavMotionTokens.PillCompactMs)),
                    exit = if (reducedMotion) fadeOut(snap()) else
                        shrinkVertically(tween(NavMotionTokens.PillCompactMs)) + fadeOut(tween(NavMotionTokens.IconTransitionMs))
                ) {
                    when {
                        showNotificationBanner -> {
                            StatusBanner(
                                title = "Notifications are turned off",
                                message = "Allow notifications so live speed can appear in your status bar.",
                                icon = Icons.Default.NotificationsOff,
                                accentColor = SignalBad,
                                actionLabel = "Enable",
                                onAction = {
                                    val intent = Intent().apply {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        } else {
                                            action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                                            data = Uri.fromParts("package", context.packageName, null)
                                        }
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    context.startActivity(intent)
                                },
                                testTag = "banner_notifications_disabled"
                            )
                        }
                        showBatteryBanner -> {
                            StatusBanner(
                                title = "Battery optimization active",
                                message = "Android may pause background speed updates while idle.",
                                icon = Icons.Default.BatteryAlert,
                                accentColor = SignalFair,
                                actionLabel = "Fix",
                                onAction = onNavigateToDiagnostics,
                                onDismiss = { batteryBannerDismissed = true },
                                testTag = "banner_battery_optimized"
                            )
                        }
                        showOfflineBanner -> {
                            StatusBanner(
                                title = "You're offline",
                                message = "Live speed readings will resume automatically when reconnected.",
                                icon = Icons.Default.WifiOff,
                                accentColor = SignalBad,
                                testTag = "banner_offline"
                            )
                        }
                    }
                }
            }

            item {
                NeumorphicStaggeredReveal(index = 0, reducedMotion = reducedMotion) {
                    ConnectionStatusCard(
                        state = uiState.networkState,
                        isMonitoring = uiState.isMonitoring,
                        reducedMotion = reducedMotion
                    )
                }
            }

            item {
                NeumorphicStaggeredReveal(index = 1, reducedMotion = reducedMotion) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        NeumorphicSpeedGauge(
                            speedBytesPerSec = uiState.currentSpeed.totalBytesPerSec,
                            formattedSpeed = SpeedFormatter.formatSpeed(uiState.currentSpeed.totalBytesPerSec),
                            isActive = isConnected && uiState.isMonitoring,
                            reducedMotion = reducedMotion,
                            diameter = 232.dp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            NeumorphicMetricTile(
                                label = "↓ Download",
                                value = SpeedFormatter.formatSpeed(uiState.currentSpeed.downloadBytesPerSec),
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            NeumorphicMetricTile(
                                label = "↑ Upload",
                                value = SpeedFormatter.formatSpeed(uiState.currentSpeed.uploadBytesPerSec),
                                accentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                NeumorphicStaggeredReveal(index = 2, reducedMotion = reducedMotion) {
                    NeumorphicThroughputWave(
                        samples = uiState.speedHistory,
                        peakFormatted = SpeedFormatter.formatSpeed(uiState.peakSpeedBytesPerSec),
                        isActive = isConnected && uiState.isMonitoring
                    )
                }
            }

            item {
                NeumorphicStaggeredReveal(index = 3, reducedMotion = reducedMotion) {
                    DailyUsageCard(uiState.todayUsage)
                }
            }

            item {
                NeumorphicStaggeredReveal(index = 4, reducedMotion = reducedMotion) {
                    NeumorphicButton(
                        text = if (uiState.isMonitoring) "Stop Telemetry Engine" else "Start Deep Monitoring",
                        icon = if (uiState.isMonitoring) Icons.Default.Stop else Icons.Default.PlayArrow,
                        accentColor = if (uiState.isMonitoring) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        filledAccent = true,
                        reducedMotion = reducedMotion,
                        onClick = {
                            if (uiState.isMonitoring) serviceController.stopMonitoring()
                            else serviceController.startMonitoring()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("service_toggle_button")
                    )
                }
            }
        }
    }
}

private fun isBatteryOptimized(context: android.content.Context): Boolean {
    val pm = context.getSystemService(android.content.Context.POWER_SERVICE) as? PowerManager
        ?: return false
    return !pm.isIgnoringBatteryOptimizations(context.packageName)
}

@Composable
private fun ConnectionStatusCard(
    state: NetworkState,
    isMonitoring: Boolean,
    reducedMotion: Boolean
) {
    val isConnected = state != NetworkState.DISCONNECTED && state != NetworkState.UNKNOWN
    val statusColor by animateColorAsState(
        targetValue = if (isConnected) SignalExcellent else SignalBad,
        animationSpec = if (reducedMotion) snap() else tween(NavMotionTokens.StatusDotMs),
        label = "status_color"
    )

    val adapterIcon = when (state) {
        NetworkState.WIFI -> Icons.Filled.Wifi
        NetworkState.VPN -> Icons.Filled.VpnLock
        NetworkState.MOBILE_DATA -> Icons.Filled.SignalCellular4Bar
        NetworkState.DISCONNECTED -> Icons.Filled.WifiOff
        NetworkState.UNKNOWN -> Icons.Filled.SettingsEthernet
    }

    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        contentPadding = 18.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                NeumorphicIconWell(
                    icon = adapterIcon,
                    tint = if (isConnected) MaterialTheme.colorScheme.primary else SignalBad,
                    size = 50.dp,
                    iconSize = 24.dp,
                    inset = !isConnected,
                    contentDescription = "Network adapter"
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NeumorphicPulseDot(
                            color = statusColor,
                            isPulsing = isConnected && isMonitoring,
                            reducedMotion = reducedMotion
                        )
                        Text(
                            text = if (isConnected) "Line Active" else "Offline",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = state.name.replace("_", " "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            NeumorphicInsetWell(
                cornerRadius = 14.dp,
                depth = 2.5.dp,
                blur = 5.dp,
                contentPadding = 0.dp
            ) {
                Text(
                    text = if (isMonitoring) "LIVE" else "PAUSED",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMonitoring) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyUsageCard(usagePattern: DailyUsageSummary?) {
    val wifiTotal = (usagePattern?.wifiRxBytes ?: 0L) + (usagePattern?.wifiTxBytes ?: 0L)
    val mobileTotal = (usagePattern?.mobileRxBytes ?: 0L) + (usagePattern?.mobileTxBytes ?: 0L)
    val totalFormatted = if (usagePattern == null) "0 B"
    else FormatUtils.formatBytes(usagePattern.totalDownloadBytes + usagePattern.totalUploadBytes)

    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = 18.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NeumorphicIconWell(
                        icon = Icons.Default.DataUsage,
                        tint = MaterialTheme.colorScheme.secondary,
                        size = 46.dp,
                        iconSize = 22.dp,
                        inset = true
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Today's Usage",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Wi-Fi ${FormatUtils.formatBytes(wifiTotal)} • Cell ${FormatUtils.formatBytes(mobileTotal)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                NeumorphicInsetWell(
                    cornerRadius = 14.dp,
                    depth = 2.5.dp,
                    blur = 5.dp,
                    contentPadding = 0.dp
                ) {
                    Text(
                        text = totalFormatted,
                        style = TelemetryMediumStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
            if (wifiTotal + mobileTotal > 0L) {
                NeumorphicSplitBar(
                    wifiBytes = wifiTotal,
                    mobileBytes = mobileTotal,
                    wifiColor = WifiAccent,
                    mobileColor = MobileAccent,
                    height = 7.dp
                )
            }
        }
    }
}
