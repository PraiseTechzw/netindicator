package com.praisetechzw.netindicator.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.praisetechzw.netindicator.navigation.components.NavMotionTokens
import com.praisetechzw.netindicator.navigation.components.TabScrollRegistry
import com.praisetechzw.netindicator.ui.about.AboutScreen
import com.praisetechzw.netindicator.ui.dashboard.DashboardScreen
import com.praisetechzw.netindicator.ui.diagnostics.DiagnosticsScreen
import com.praisetechzw.netindicator.ui.help.HelpScreen
import com.praisetechzw.netindicator.ui.history.HistoryScreen
import com.praisetechzw.netindicator.ui.settings.SettingsScreen
import com.praisetechzw.netindicator.ui.stats.StatsScreen
import com.praisetechzw.netindicator.ui.stats.StatsViewModel
import com.praisetechzw.netindicator.ui.usage.UsageScreen

@Composable
fun NetIndicatorNavGraph(
    navController: NavHostController,
    scrollRegistry: TabScrollRegistry,
    statsViewModel: StatsViewModel,
    reducedMotion: Boolean
) {
    val tabEnter: EnterTransition = if (reducedMotion) {
        EnterTransition.None
    } else {
        fadeIn(tween(NavMotionTokens.IconTransitionMs, easing = FastOutSlowInEasing))
    }

    val tabExit: ExitTransition = if (reducedMotion) {
        ExitTransition.None
    } else {
        fadeOut(tween(NavMotionTokens.IconTransitionMs, easing = FastOutSlowInEasing))
    }

    val detailEnter: EnterTransition = if (reducedMotion) {
        EnterTransition.None
    } else {
        slideInHorizontally(
            animationSpec = tween(NavMotionTokens.PredictiveBackMs, easing = FastOutSlowInEasing),
            initialOffsetX = { it / 4 }
        ) + fadeIn(tween(NavMotionTokens.PredictiveBackMs))
    }

    val detailExit: ExitTransition = if (reducedMotion) {
        ExitTransition.None
    } else {
        slideOutHorizontally(
            animationSpec = tween(NavMotionTokens.PredictiveBackMs, easing = FastOutSlowInEasing),
            targetOffsetX = { it / 4 }
        ) + fadeOut(tween(NavMotionTokens.PredictiveBackMs))
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        enterTransition = { tabEnter },
        exitTransition = { tabExit },
        popEnterTransition = { tabEnter },
        popExitTransition = { detailExit }
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                listState = scrollRegistry.dashboardListState,
                reducedMotion = reducedMotion,
                onNavigateToDiagnostics = {
                    navController.navigate(Screen.Diagnostics.route)
                }
            )
        }
        composable(Screen.Usage.route) {
            UsageScreen(
                listState = scrollRegistry.usageListState,
                reducedMotion = reducedMotion,
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route)
                }
            )
        }
        composable(Screen.Stats.route) {
            StatsScreen(
                listState = scrollRegistry.statsListState,
                viewModel = statsViewModel
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                scrollState = scrollRegistry.settingsScrollState,
                reducedMotion = reducedMotion,
                onNavigateToDiagnostics = {
                    navController.navigate(Screen.Diagnostics.route)
                },
                onNavigateToHelp = {
                    navController.navigate(Screen.Help.route)
                },
                onNavigateToAbout = {
                    navController.navigate(Screen.About.route)
                }
            )
        }
        composable(
            route = Screen.Diagnostics.route,
            enterTransition = { detailEnter },
            exitTransition = { detailExit },
            popEnterTransition = { tabEnter },
            popExitTransition = { detailExit }
        ) {
            DiagnosticsScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(
            route = Screen.History.route,
            enterTransition = { detailEnter },
            exitTransition = { detailExit },
            popEnterTransition = { tabEnter },
            popExitTransition = { detailExit }
        ) {
            HistoryScreen(
                listState = scrollRegistry.historyListState,
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(
            route = Screen.About.route,
            enterTransition = { detailEnter },
            exitTransition = { detailExit },
            popEnterTransition = { tabEnter },
            popExitTransition = { detailExit }
        ) {
            AboutScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(
            route = Screen.Help.route,
            enterTransition = { detailEnter },
            exitTransition = { detailExit },
            popEnterTransition = { tabEnter },
            popExitTransition = { detailExit }
        ) {
            HelpScreen(
                onNavigateBack = { navController.navigateUp() },
                onNavigateToDiagnostics = { navController.navigate(Screen.Diagnostics.route) },
                onNavigateToAbout = { navController.navigate(Screen.About.route) }
            )
        }
    }
}
