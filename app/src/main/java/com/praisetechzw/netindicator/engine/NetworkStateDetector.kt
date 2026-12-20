package com.praisetechzw.netindicator.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NetworkState {
    WIFI,
    MOBILE_DATA,
    VPN,
    DISCONNECTED,
    UNKNOWN
}

/**
 * Reliable listener built on [ConnectivityManager.NetworkCallback].
 * Always evaluates the device's current active network rather than a secondary callback network
 * so background network flaps never hide or falsely disconnect an active Wi-Fi/Cellular link.
 */
class NetworkStateDetector(private val context: Context) {

    private val connectivityManager: ConnectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _networkStateFlow = MutableStateFlow(NetworkState.UNKNOWN)
    val networkStateFlow: StateFlow<NetworkState> = _networkStateFlow.asStateFlow()

    @Volatile
    private var isRegistered = false

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            super.onCapabilitiesChanged(network, networkCapabilities)
            refreshActiveNetworkState()
        }

        override fun onLost(network: Network) {
            super.onLost(network)
            refreshActiveNetworkState()
        }

        override fun onAvailable(network: Network) {
            super.onAvailable(network)
            refreshActiveNetworkState()
        }
    }

    fun startDetection() {
        if (!isRegistered) {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            try {
                connectivityManager.registerNetworkCallback(request, networkCallback)
                isRegistered = true
            } catch (e: Exception) {
                Log.w("NetPulse_Detector", "Could not register network callback", e)
            }
        }
        refreshActiveNetworkState()
    }

    fun stopDetection() {
        if (!isRegistered) return
        try {
            connectivityManager.unregisterNetworkCallback(networkCallback)
        } catch (_: IllegalArgumentException) {
            // Already unregistered
        } finally {
            isRegistered = false
        }
    }

    fun refreshActiveNetworkState() {
        val active = connectivityManager.activeNetwork
        val caps = if (active != null) connectivityManager.getNetworkCapabilities(active) else null
        updateState(caps)
    }

    private fun updateState(caps: NetworkCapabilities?) {
        val newState = when {
            caps == null -> NetworkState.DISCONNECTED
            !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> NetworkState.DISCONNECTED
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> NetworkState.VPN
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkState.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkState.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkState.MOBILE_DATA
            else -> NetworkState.UNKNOWN
        }

        if (_networkStateFlow.value != newState) {
            _networkStateFlow.value = newState
        }
    }
}
