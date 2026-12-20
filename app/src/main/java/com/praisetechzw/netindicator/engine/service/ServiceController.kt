package com.praisetechzw.netindicator.engine.service

import android.app.ForegroundServiceStartNotAllowedException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Controller class that ViewModels, activities, and receivers use to safely start/stop
 * the Foreground Service without crashing on Android 12+ background launch restrictions.
 */
class ServiceController(private val context: Context) {

    companion object {
        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        internal fun updateServiceState(running: Boolean) {
            _isRunning.value = running
        }
    }

    fun startMonitoring() {
        if (_isRunning.value) return

        val intent = Intent(context, NetPulseService::class.java).apply {
            action = NetPulseService.ACTION_START
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (e: Exception) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && e is ForegroundServiceStartNotAllowedException) {
                Log.w("NetPulse_Controller", "Background foreground-service start blocked by OS; will start on next app open", e)
            } else {
                Log.w("NetPulse_Controller", "Unable to start monitoring service", e)
            }
        }
    }

    fun stopMonitoring() {
        if (!_isRunning.value) return

        val intent = Intent(context, NetPulseService::class.java).apply {
            action = NetPulseService.ACTION_STOP
        }
        try {
            context.startService(intent)
        } catch (e: Exception) {
            Log.w("NetPulse_Controller", "Unable to deliver stop action cleanly", e)
            _isRunning.value = false
        }
    }
}
