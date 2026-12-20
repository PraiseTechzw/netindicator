package com.praisetechzw.netindicator.engine

/**
 * Data class holding real-time calculated network speed and per-interface byte deltas.
 */
data class NetworkSpeed(
    val downloadBytesPerSec: Long,
    val uploadBytesPerSec: Long,
    val totalBytesPerSec: Long,
    val rxDeltaBytes: Long = 0,
    val txDeltaBytes: Long = 0,
    val mobileRxDeltaBytes: Long = 0,
    val mobileTxDeltaBytes: Long = 0
)

/**
 * Interface defining the contract for the core network speed monitor engine.
 */
interface NetworkMonitor {

    /** Connects to the system APIs to begin monitoring and emitting via [speedFlow]. */
    fun startMonitoring()

    /** Halts calculation and disconnects. */
    fun stopMonitoring()

    /**
     * Signals an actual network transport transition, resetting baselines and clearing stale
     * deltas so offline/handoff spikes never corrupt readings or daily usage.
     */
    fun onNetworkChanged()

    /** Updates polling cadence dynamically (e.g. 1s Fast, 2s Balanced, 3s Eco). */
    fun setUpdateInterval(intervalMs: Long) {}

    /** Pauses/resumes polling (e.g. when the screen turns off) to eliminate idle CPU drain. */
    fun setPaused(paused: Boolean) {}

    /** Flow of calculated network speeds. */
    val speedFlow: kotlinx.coroutines.flow.StateFlow<NetworkSpeed>
}
