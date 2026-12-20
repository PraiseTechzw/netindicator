package com.praisetechzw.netindicator.engine.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.praisetechzw.netindicator.data.preferences.AppPreferencesDataSource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Restarts the background monitor after reboot or app updates when enabled in Settings.
 * Properly cancels its coroutine scope and finishes the BroadcastReceiver hold cleanly.
 */
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var appPreferences: AppPreferencesDataSource

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            val pendingResult = goAsync()
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

            scope.launch {
                try {
                    val settings = appPreferences.settingsFlow.first()
                    if (settings.startOnBoot) {
                        ServiceController(context.applicationContext).startMonitoring()
                    }
                } catch (e: Exception) {
                    Log.e("NetPulse_Boot", "Failed resolving DataStore in BootReceiver", e)
                } finally {
                    pendingResult.finish()
                    scope.cancel()
                }
            }
        }
    }
}
