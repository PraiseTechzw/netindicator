package com.praisetechzw.netindicator.navigation.components

import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.praisetechzw.netindicator.engine.NetworkState
import com.praisetechzw.netindicator.engine.service.ServiceController
import com.praisetechzw.netindicator.navigation.Screen

data class TabBadgeInfo(
    val showDot: Boolean = false,
    val count: Int = 0,
    val contentDescription: String? = null
) {
    val isVisible: Boolean get() = showDot || count > 0
}

/**
 * Tracks real, actionable tab badges that clear automatically once the user views them.
 */
@Stable
class TabBadgeTracker {
    private var rawDiagnosticIssueCount by mutableIntStateOf(0)
    private var seenDiagnosticIssueCount by mutableIntStateOf(0)
    private var dashboardAlertUnread by mutableStateOf(false)

    private var lastObservedServiceRunning: Boolean? = null
    private var lastObservedNetworkOffline: Boolean? = null

    fun refreshSystemIssues(context: Context) {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        val isBatteryOptimized = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            !pm.isIgnoringBatteryOptimizations(context.packageName)
        } else {
            false
        }
        val issues = (if (!notificationsEnabled) 1 else 0) + (if (isBatteryOptimized) 1 else 0)
        // If user resolved issues, lower the seen watermark so future regressions reappear cleanly
        if (issues < seenDiagnosticIssueCount) {
            seenDiagnosticIssueCount = issues
        }
        rawDiagnosticIssueCount = issues
    }

    fun onServiceOrNetworkChanged(
        isServiceRunning: Boolean,
        networkState: NetworkState,
        currentRoute: String?
    ) {
        val isOffline = networkState == NetworkState.DISCONNECTED
        val serviceJustStopped = lastObservedServiceRunning == true && !isServiceRunning
        val justWentOffline = lastObservedNetworkOffline == false && isOffline

        lastObservedServiceRunning = isServiceRunning
        lastObservedNetworkOffline = isOffline

        if ((serviceJustStopped || justWentOffline) && currentRoute != Screen.Dashboard.route) {
            dashboardAlertUnread = true
        }
    }

    fun onRouteViewed(route: String?) {
        when (route) {
            Screen.Diagnostics.route -> seenDiagnosticIssueCount = rawDiagnosticIssueCount
            Screen.Dashboard.route -> dashboardAlertUnread = false
        }
    }

    fun badgeFor(route: String): TabBadgeInfo = when (route) {
        Screen.Settings.route -> {
            val unreadIssues = (rawDiagnosticIssueCount - seenDiagnosticIssueCount).coerceAtLeast(0)
            if (unreadIssues > 0) {
                TabBadgeInfo(
                    count = unreadIssues,
                    contentDescription = if (unreadIssues == 1) {
                        "1 diagnostic issue needs attention"
                    } else {
                        "$unreadIssues diagnostic issues need attention"
                    }
                )
            } else {
                TabBadgeInfo()
            }
        }
        Screen.Dashboard.route -> {
            if (dashboardAlertUnread) {
                TabBadgeInfo(
                    showDot = true,
                    contentDescription = "Connection or monitoring alert"
                )
            } else {
                TabBadgeInfo()
            }
        }
        else -> TabBadgeInfo()
    }
}

@Composable
fun rememberTabBadgeTracker(
    context: Context,
    currentRoute: String?,
    networkState: NetworkState,
    isServiceRunning: Boolean
): TabBadgeTracker {
    val tracker = remember { TabBadgeTracker() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, context) {
        tracker.refreshSystemIssues(context)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                tracker.refreshSystemIssues(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isServiceRunning, networkState, currentRoute) {
        tracker.onServiceOrNetworkChanged(isServiceRunning, networkState, currentRoute)
    }

    LaunchedEffect(currentRoute) {
        tracker.onRouteViewed(currentRoute)
    }

    return tracker
}
