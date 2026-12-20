package com.praisetechzw.netindicator.navigation.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.praisetechzw.netindicator.navigation.Screen

/**
 * Holds surviving scroll states per tab so switching tabs always remembers exact position
 * and tapping the active tab can smoothly scroll back to the top.
 */
@Stable
class TabScrollRegistry(
    val dashboardListState: LazyListState,
    val usageListState: LazyListState,
    val statsListState: LazyListState,
    val settingsScrollState: ScrollState,
    val historyListState: LazyListState
) {
    fun isAtTop(route: String?): Boolean = when (route) {
        Screen.Dashboard.route ->
            dashboardListState.firstVisibleItemIndex == 0 &&
                dashboardListState.firstVisibleItemScrollOffset == 0
        Screen.Usage.route ->
            usageListState.firstVisibleItemIndex == 0 &&
                usageListState.firstVisibleItemScrollOffset == 0
        Screen.Stats.route ->
            statsListState.firstVisibleItemIndex == 0 &&
                statsListState.firstVisibleItemScrollOffset == 0
        Screen.Settings.route ->
            settingsScrollState.value == 0
        Screen.History.route ->
            historyListState.firstVisibleItemIndex == 0 &&
                historyListState.firstVisibleItemScrollOffset == 0
        else -> true
    }

    suspend fun scrollToTop(route: String?, reducedMotion: Boolean) {
        when (route) {
            Screen.Dashboard.route ->
                if (reducedMotion) dashboardListState.scrollToItem(0)
                else dashboardListState.animateScrollToItem(0)
            Screen.Usage.route ->
                if (reducedMotion) usageListState.scrollToItem(0)
                else usageListState.animateScrollToItem(0)
            Screen.Stats.route ->
                if (reducedMotion) statsListState.scrollToItem(0)
                else statsListState.animateScrollToItem(0)
            Screen.Settings.route ->
                if (reducedMotion) settingsScrollState.scrollTo(0)
                else settingsScrollState.animateScrollTo(0)
            Screen.History.route ->
                if (reducedMotion) historyListState.scrollToItem(0)
                else historyListState.animateScrollToItem(0)
        }
    }
}

@Composable
fun rememberTabScrollRegistry(): TabScrollRegistry {
    val dashboard = remember { LazyListState() }
    val usage = remember { LazyListState() }
    val stats = remember { LazyListState() }
    val settings = remember { ScrollState(0) }
    val history = remember { LazyListState() }
    return remember {
        TabScrollRegistry(
            dashboardListState = dashboard,
            usageListState = usage,
            statsListState = stats,
            settingsScrollState = settings,
            historyListState = history
        )
    }
}

/**
 * Tracks vertical scroll gestures to compact the floating tab bar while reading
 * and expand it immediately upon any upward scroll.
 */
@Stable
class ScrollAwareTabBarController(
    private val shrinkThresholdPx: Float,
    private val expandThresholdPx: Float
) {
    var isCompact by mutableStateOf(false)
        private set

    private var accumulatedDelta by mutableFloatStateOf(0f)

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val dy = available.y
            if (dy == 0f) return Offset.Zero

            if (dy < 0f) {
                // Scrolling content down -> shrink pill once past threshold
                if (accumulatedDelta < 0f) accumulatedDelta = 0f
                accumulatedDelta += -dy
                if (accumulatedDelta >= shrinkThresholdPx && !isCompact) {
                    isCompact = true
                }
            } else {
                // Scrolling content up -> restore full pill immediately
                if (accumulatedDelta > 0f) accumulatedDelta = 0f
                accumulatedDelta -= dy
                if (-accumulatedDelta >= expandThresholdPx && isCompact) {
                    isCompact = false
                }
            }
            return Offset.Zero
        }
    }

    fun expand() {
        isCompact = false
        accumulatedDelta = 0f
    }
}

@Composable
fun rememberScrollAwareTabBarController(
    shrinkThreshold: Dp = 18.dp,
    expandThreshold: Dp = 6.dp
): ScrollAwareTabBarController {
    val density = LocalDensity.current
    val shrinkPx = with(density) { shrinkThreshold.toPx() }
    val expandPx = with(density) { expandThreshold.toPx() }
    return remember(shrinkPx, expandPx) {
        ScrollAwareTabBarController(shrinkPx, expandPx)
    }
}

val LocalTabBarNestedScroll = compositionLocalOf<NestedScrollConnection> {
    object : NestedScrollConnection {}
}

val LocalFloatingBarBottomPadding = compositionLocalOf { 104.dp }
