package com.praisetechzw.netindicator.navigation

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object History : Screen("history")
    data object Stats : Screen("stats")
    data object Settings : Screen("settings")
    data object Usage : Screen("usage")
    data object Diagnostics : Screen("diagnostics")
    data object About : Screen("about")
    data object Help : Screen("help")

    companion object {
        val focusModeRoutes: Set<String> = setOf(
            Diagnostics.route,
            History.route,
            About.route,
            Help.route
        )

        fun isFocusMode(route: String?): Boolean = route != null && route in focusModeRoutes

        /** Maps nested Focus Mode destinations back to the tab that owns them. */
        fun parentTabRoute(route: String?): String? = when (route) {
            Diagnostics.route, About.route, Help.route -> Settings.route
            History.route -> Usage.route
            else -> route
        }
    }
}
