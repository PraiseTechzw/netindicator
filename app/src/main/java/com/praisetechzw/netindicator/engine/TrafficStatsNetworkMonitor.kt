package com.praisetechzw.netindicator.engine

import android.net.TrafficStats
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Low-overhead network speed engine using [TrafficStats].
 * - Tracks separate mobile vs total deltas so Wi-Fi/Cellular/Hotspot usage stays accurate.
 * - Rejects sleep/wake jumps, negative counter resets, and implausible single-tick spikes.
 * - Supports dynamic refresh cadence and clean screen-off pausing to prevent CPU/battery drain.
 */
class TrafficStatsNetworkMonitor(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default),
    @Volatile private var updateIntervalMs: Long = 1000L
) : NetworkMonitor {

    private companion object {
        const val MAX_SAMPLE_GAP_MS = 15_000L
        // 500 MB/s sanity ceiling (4 Gbps) prevents OS counter-reset glitches from inflating totals
        const val MAX_BYTES_PER_SECOND = 500_000_000L
    }

    private val _speedFlow = MutableStateFlow(NetworkSpeed(0, 0, 0))
    override val speedFlow: StateFlow<NetworkSpeed> = _speedFlow.asStateFlow()

    private var monitorJob: Job? = null
    @Volatile private var isPaused = false

    private var lastTotalRx: Long = -1L
    private var lastTotalTx: Long = -1L
    private var lastMobileRx: Long = -1L
    private var lastMobileTx: Long = -1L
    private var lastTimeMs: Long = -1L

    override fun startMonitoring() {
        if (monitorJob?.isActive == true) return
        resetBaselines()

        monitorJob = scope.launch {
            while (isActive) {
                delay(updateIntervalMs)
                if (!isPaused) {
                    calculateSpeeds()
                }
            }
        }
    }

    override fun stopMonitoring() {
        monitorJob?.cancel()
        monitorJob = null
        resetBaselines()
        _speedFlow.value = NetworkSpeed(0, 0, 0)
    }

    override fun onNetworkChanged() {
        resetBaselines()
        // Immediately zero out stale deltas so disconnected ticks never accumulate ghost usage
        _speedFlow.value = NetworkSpeed(0, 0, 0)
    }

    override fun setUpdateInterval(intervalMs: Long) {
        updateIntervalMs = intervalMs.coerceIn(1000L, 5000L)
    }

    override fun setPaused(paused: Boolean) {
        if (isPaused == paused) return
        isPaused = paused
        // Always reset baselines on pause/resume so wake-up deltas don't spike usage
        resetBaselines()
        if (paused) {
            _speedFlow.value = NetworkSpeed(0, 0, 0)
        }
    }

    private fun resetBaselines() {
        lastTotalRx = safeTrafficStat(TrafficStats.getTotalRxBytes())
        lastTotalTx = safeTrafficStat(TrafficStats.getTotalTxBytes())
        lastMobileRx = safeTrafficStat(TrafficStats.getMobileRxBytes())
        lastMobileTx = safeTrafficStat(TrafficStats.getMobileTxBytes())
        lastTimeMs = SystemClock.elapsedRealtime()
    }

    private fun safeTrafficStat(value: Long): Long =
        if (value == TrafficStats.UNSUPPORTED.toLong() || value < 0L) -1L else value

    private fun calculateSpeeds() {
        val currentTotalRx = safeTrafficStat(TrafficStats.getTotalRxBytes())
        val currentTotalTx = safeTrafficStat(TrafficStats.getTotalTxBytes())
        val currentMobileRx = safeTrafficStat(TrafficStats.getMobileRxBytes())
        val currentMobileTx = safeTrafficStat(TrafficStats.getMobileTxBytes())
        val currentTimeMs = SystemClock.elapsedRealtime()

        if (currentTotalRx == -1L || currentTotalTx == -1L) {
            _speedFlow.value = NetworkSpeed(0, 0, 0)
            return
        }

        if (lastTotalRx == -1L || lastTotalTx == -1L || lastTimeMs == -1L) {
            resetBaselines()
            return
        }

        val timeDeltaMs = currentTimeMs - lastTimeMs
        if (timeDeltaMs <= 0L) return

        // If the device slept or stalled for >15s, re-baseline instead of attributing backlog to 1s
        if (timeDeltaMs > MAX_SAMPLE_GAP_MS) {
            resetBaselines()
            _speedFlow.value = NetworkSpeed(0, 0, 0)
            return
        }

        val maxDeltaForInterval = (MAX_BYTES_PER_SECOND * timeDeltaMs) / 1000L

        var rxDelta = currentTotalRx - lastTotalRx
        var txDelta = currentTotalTx - lastTotalTx
        var mobileRxDelta = if (currentMobileRx != -1L && lastMobileRx != -1L) {
            (currentMobileRx - lastMobileRx).coerceAtLeast(0L)
        } else 0L
        var mobileTxDelta = if (currentMobileTx != -1L && lastMobileTx != -1L) {
            (currentMobileTx - lastMobileTx).coerceAtLeast(0L)
        } else 0L

        // Reject negative deltas (counter wrap/reset) or implausible glitch spikes
        val invalid = rxDelta < 0L || txDelta < 0L ||
            rxDelta > maxDeltaForInterval || txDelta > maxDeltaForInterval

        if (invalid) {
            resetBaselines()
            _speedFlow.value = NetworkSpeed(0, 0, 0)
            return
        }

        // Ensure mobile deltas never exceed total deltas on quirks/hotspot implementations
        mobileRxDelta = mobileRxDelta.coerceAtMost(rxDelta)
        mobileTxDelta = mobileTxDelta.coerceAtMost(txDelta)

        lastTotalRx = currentTotalRx
        lastTotalTx = currentTotalTx
        lastMobileRx = currentMobileRx
        lastMobileTx = currentMobileTx
        lastTimeMs = currentTimeMs

        val downloadBps = (rxDelta * 1000L) / timeDeltaMs
        val uploadBps = (txDelta * 1000L) / timeDeltaMs

        _speedFlow.value = NetworkSpeed(
            downloadBytesPerSec = downloadBps,
            uploadBytesPerSec = uploadBps,
            totalBytesPerSec = downloadBps + uploadBps,
            rxDeltaBytes = rxDelta,
            txDeltaBytes = txDelta,
            mobileRxDeltaBytes = mobileRxDelta,
            mobileTxDeltaBytes = mobileTxDelta
        )
    }
}
