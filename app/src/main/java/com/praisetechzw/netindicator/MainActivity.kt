package com.praisetechzw.netindicator

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import androidx.compose.runtime.collectAsState
import com.praisetechzw.netindicator.data.preferences.AppPreferencesDataSource
import com.praisetechzw.netindicator.data.preferences.AppSettings
import com.praisetechzw.netindicator.engine.NetworkState
import com.praisetechzw.netindicator.engine.NetworkStateDetector
import com.praisetechzw.netindicator.engine.service.ServiceController
import com.praisetechzw.netindicator.navigation.NetIndicatorNavGraph
import com.praisetechzw.netindicator.navigation.Screen
import com.praisetechzw.netindicator.navigation.bottomNavItems
import com.praisetechzw.netindicator.navigation.components.FloatingPillTabBar
import com.praisetechzw.netindicator.navigation.components.LocalFloatingBarBottomPadding
import com.praisetechzw.netindicator.navigation.components.LocalTabBarNestedScroll
import com.praisetechzw.netindicator.navigation.components.TabHaptics
import com.praisetechzw.netindicator.navigation.components.TabShortcut
import com.praisetechzw.netindicator.navigation.components.rememberReducedMotion
import com.praisetechzw.netindicator.navigation.components.rememberScrollAwareTabBarController
import com.praisetechzw.netindicator.navigation.components.rememberTabBadgeTracker
import com.praisetechzw.netindicator.navigation.components.rememberTabScrollRegistry
import com.praisetechzw.netindicator.ui.stats.StatsViewModel
import com.praisetechzw.netindicator.ui.theme.NetIndicatorTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var networkStateDetector: NetworkStateDetector

    @Inject
    lateinit var preferencesDataSource: AppPreferencesDataSource

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setOnExitAnimationListener { splashViewProvider ->
            val scaleSetting = try {
                android.provider.Settings.Global.getFloat(
                    contentResolver,
                    android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
                )
            } catch (_: Exception) {
                1f
            }

            if (scaleSetting == 0f) {
                splashViewProvider.remove()
            } else {
                val view = splashViewProvider.view
                view.animate()
                    .alpha(0f)
                    .scaleX(1.04f)
                    .scaleY(1.04f)
                    .setDuration(240L)
                    .withEndAction { splashViewProvider.remove() }
                    .start()
            }
        }

        enableEdgeToEdge()

        // Start the high-performance background tracking engine
        ServiceController(applicationContext).startMonitoring()

        setContent {
            val settings by preferencesDataSource.settingsFlow.collectAsState(initial = AppSettings())
            NetIndicatorTheme(
                darkTheme = settings.darkTheme,
                dynamicColor = settings.dynamicColors
            ) {
                MainScreen(networkStateDetector = networkStateDetector)
                RequestNotificationPermission()
            }
        }
    }
}

@Composable
fun MainScreen(
    networkStateDetector: NetworkStateDetector? = null
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val reducedMotion = rememberReducedMotion()
    val scrollRegistry = rememberTabScrollRegistry()
    val tabBarController = rememberScrollAwareTabBarController()
    val serviceController = remember(context) { ServiceController(context) }

    // Shared StatsViewModel scoped at the shell so long-press shortcuts and tab returns preserve range
    val statsViewModel: StatsViewModel = hiltViewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isFocusMode = Screen.isFocusMode(currentRoute)
    val activeTabRoute = Screen.parentTabRoute(currentRoute)

    val isServiceRunning by ServiceController.isRunning.collectAsStateWithLifecycle()
    val networkState by (networkStateDetector?.networkStateFlow
        ?.collectAsStateWithLifecycle(initialValue = NetworkState.UNKNOWN)
        ?: remember { androidx.compose.runtime.mutableStateOf(NetworkState.UNKNOWN) })

    val badgeTracker = rememberTabBadgeTracker(
        context = context,
        currentRoute = currentRoute,
        networkState = networkState,
        isServiceRunning = isServiceRunning
    )

    val navBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val floatingBarClearance = navBarsBottom + 104.dp

    val navigateToTab: (String) -> Unit = { targetRoute ->
        tabBarController.expand()
        navController.navigate(targetRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val shortcutsFor: (String) -> List<TabShortcut> = { route ->
        when (route) {
            Screen.Dashboard.route -> listOf(
                TabShortcut(
                    label = if (isServiceRunning) "Stop monitoring" else "Start monitoring",
                    icon = if (isServiceRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    onClick = {
                        if (isServiceRunning) serviceController.stopMonitoring()
                        else serviceController.startMonitoring()
                    }
                ),
                TabShortcut(
                    label = "Open Diagnostics",
                    icon = Icons.Filled.Build,
                    onClick = { navController.navigate(Screen.Diagnostics.route) }
                )
            )
            Screen.Usage.route -> listOf(
                TabShortcut(
                    label = "Open Event Log",
                    icon = Icons.Filled.History,
                    onClick = { navController.navigate(Screen.History.route) }
                ),
                TabShortcut(
                    label = "Jump to Today",
                    icon = Icons.Filled.Today,
                    onClick = {
                        navigateToTab(Screen.Usage.route)
                        scope.launch {
                            scrollRegistry.scrollToTop(Screen.Usage.route, reducedMotion)
                        }
                    }
                )
            )
            Screen.Stats.route -> listOf(
                TabShortcut(
                    label = "Last 7 days",
                    icon = Icons.Filled.DateRange,
                    onClick = {
                        statsViewModel.selectRange(7)
                        navigateToTab(Screen.Stats.route)
                    }
                ),
                TabShortcut(
                    label = "Last 14 days",
                    icon = Icons.Filled.DateRange,
                    onClick = {
                        statsViewModel.selectRange(14)
                        navigateToTab(Screen.Stats.route)
                    }
                ),
                TabShortcut(
                    label = "Last 30 days",
                    icon = Icons.Filled.DateRange,
                    onClick = {
                        statsViewModel.selectRange(30)
                        navigateToTab(Screen.Stats.route)
                    }
                )
            )
            Screen.Settings.route -> listOf(
                TabShortcut(
                    label = "Open Diagnostics",
                    icon = Icons.Rounded.HealthAndSafety,
                    onClick = { navController.navigate(Screen.Diagnostics.route) }
                ),
                TabShortcut(
                    label = "Help & FAQ",
                    icon = Icons.Rounded.HelpOutline,
                    onClick = { navController.navigate(Screen.Help.route) }
                ),
                TabShortcut(
                    label = "About Developer",
                    icon = Icons.Rounded.Person,
                    onClick = { navController.navigate(Screen.About.route) }
                )
            )
            else -> emptyList()
        }
    }

    CompositionLocalProvider(
        LocalTabBarNestedScroll provides tabBarController.nestedScrollConnection,
        LocalFloatingBarBottomPadding provides floatingBarClearance
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NetIndicatorNavGraph(
                navController = navController,
                scrollRegistry = scrollRegistry,
                statsViewModel = statsViewModel,
                reducedMotion = reducedMotion
            )

            FloatingPillTabBar(
                items = bottomNavItems,
                activeRoute = activeTabRoute,
                isVisible = !isFocusMode,
                isCompact = tabBarController.isCompact,
                reducedMotion = reducedMotion,
                badgeFor = { route -> badgeTracker.badgeFor(route) },
                shortcutsFor = shortcutsFor,
                onTabClick = { item ->
                    val target = item.screen.route
                    TabHaptics.tabTick(view)

                    if (currentRoute == target) {
                        // Active root tab tapped again: scroll to top first, otherwise ensure expanded
                        if (!scrollRegistry.isAtTop(target)) {
                            scope.launch {
                                scrollRegistry.scrollToTop(target, reducedMotion)
                            }
                        }
                        tabBarController.expand()
                    } else if (activeTabRoute == target && isFocusMode) {
                        // Active tab is behind a Focus Mode route: pop back to tab root
                        navController.popBackStack(target, inclusive = false)
                        tabBarController.expand()
                    } else {
                        navigateToTab(target)
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionState = rememberPermissionState(permission = Manifest.permission.POST_NOTIFICATIONS)
        val hasRequestedOnce = remember { androidx.compose.runtime.mutableStateOf(false) }

        androidx.compose.runtime.LaunchedEffect(Unit) {
            if (!hasRequestedOnce.value && !permissionState.status.isGranted) {
                hasRequestedOnce.value = true
                permissionState.launchPermissionRequest()
            }
        }
    }
}