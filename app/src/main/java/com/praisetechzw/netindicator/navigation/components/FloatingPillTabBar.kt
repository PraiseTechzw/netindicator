package com.praisetechzw.netindicator.navigation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.praisetechzw.netindicator.navigation.BottomNavItem
import com.praisetechzw.netindicator.ui.components.neumorphicInset
import com.praisetechzw.netindicator.ui.components.neumorphicRaised
import com.praisetechzw.netindicator.ui.theme.LocalNeumorphicColors
import kotlinx.coroutines.delay

data class TabShortcut(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

/**
 * Floating neumorphic pill navigation bar that compacts on scroll down, expands on scroll up,
 * animates Outlined/Filled icon transitions into a carved inset active well, shows meaningful
 * badges, supports long-press shortcuts, fires light haptics, and hides cleanly in Focus Mode.
 */
@Composable
fun FloatingPillTabBar(
    items: List<BottomNavItem>,
    activeRoute: String?,
    isVisible: Boolean,
    isCompact: Boolean,
    reducedMotion: Boolean,
    badgeFor: (String) -> TabBadgeInfo,
    shortcutsFor: (String) -> List<TabShortcut>,
    onTabClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = LocalNeumorphicColors.current

    val enterAnim = if (reducedMotion) {
        fadeIn(animationSpec = snap())
    } else {
        slideInVertically(
            animationSpec = tween(NavMotionTokens.FocusVisibilityMs, easing = FastOutSlowInEasing),
            initialOffsetY = { it }
        ) + fadeIn(animationSpec = tween(NavMotionTokens.FocusVisibilityMs))
    }

    val exitAnim = if (reducedMotion) {
        fadeOut(animationSpec = snap())
    } else {
        slideOutVertically(
            animationSpec = tween(NavMotionTokens.FocusVisibilityMs, easing = FastOutSlowInEasing),
            targetOffsetY = { it }
        ) + fadeOut(animationSpec = tween(NavMotionTokens.FocusVisibilityMs))
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = enterAnim,
        exit = exitAnim,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val pillHeight by animateDpAsState(
                targetValue = if (isCompact) 54.dp else 70.dp,
                animationSpec = if (reducedMotion) snap() else tween(
                    durationMillis = NavMotionTokens.PillCompactMs,
                    easing = FastOutSlowInEasing
                ),
                label = "pill_height"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .height(pillHeight)
                    .neumorphicRaised(
                        cornerRadius = 32.dp,
                        elevation = 9.dp,
                        blur = 18.dp,
                        neuColors = neu,
                        surfaceColor = neu.surfaceElevated
                    )
                    .clip(RoundedCornerShape(32.dp))
                    .testTag("floating_pill_tab_bar"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val isSelected = activeRoute == item.screen.route
                        val badge = badgeFor(item.screen.route)
                        val shortcuts = shortcutsFor(item.screen.route)

                        FloatingPillTabItem(
                            item = item,
                            isSelected = isSelected,
                            isCompact = isCompact,
                            reducedMotion = reducedMotion,
                            badge = badge,
                            shortcuts = shortcuts,
                            onClick = { onTabClick(item) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FloatingPillTabItem(
    item: BottomNavItem,
    isSelected: Boolean,
    isCompact: Boolean,
    reducedMotion: Boolean,
    badge: TabBadgeInfo,
    shortcuts: List<TabShortcut>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = LocalNeumorphicColors.current
    val view = LocalView.current
    var showMenu by remember { mutableStateOf(false) }

    // Brief celebratory scale pop on selection (disabled when Reduce Motion is enabled)
    var popTrigger by remember { mutableStateOf(false) }
    LaunchedEffect(isSelected) {
        if (isSelected && !reducedMotion) {
            popTrigger = true
            delay(NavMotionTokens.IconTransitionMs.toLong() / 2)
            popTrigger = false
        }
    }

    val iconScale by animateFloatAsState(
        targetValue = if (popTrigger && !reducedMotion) 1.14f else 1f,
        animationSpec = if (reducedMotion) snap() else tween(
            durationMillis = NavMotionTokens.IconTransitionMs,
            easing = FastOutSlowInEasing
        ),
        label = "tab_icon_scale"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = if (reducedMotion) snap() else tween(NavMotionTokens.IconTransitionMs),
        label = "tab_content_color"
    )

    val pillIndicatorAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(NavMotionTokens.IconTransitionMs),
        label = "tab_indicator_alpha"
    )

    val a11yCustomActions = remember(shortcuts) {
        shortcuts.map { shortcut ->
            CustomAccessibilityAction(label = shortcut.label) {
                shortcut.onClick()
                true
            }
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(24.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true),
                    onClick = onClick,
                    onLongClick = if (shortcuts.isNotEmpty()) {
                        {
                            TabHaptics.shortcutOpen(view)
                            showMenu = true
                        }
                    } else null
                )
                .semantics {
                    role = Role.Tab
                    selected = isSelected
                    contentDescription = item.label
                    if (badge.contentDescription != null) {
                        stateDescription = badge.contentDescription
                    }
                    if (a11yCustomActions.isNotEmpty()) {
                        customActions = a11yCustomActions
                    }
                }
                .padding(horizontal = 4.dp, vertical = if (isCompact) 4.dp else 6.dp)
                .testTag("nav_tab_${item.screen.route}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Carved inset well indicates the active hardware tab
                Box(
                    modifier = Modifier
                        .size(width = if (isCompact) 48.dp else 54.dp, height = 32.dp)
                        .graphicsLayer { alpha = pillIndicatorAlpha }
                        .neumorphicInset(
                            cornerRadius = 16.dp,
                            depth = 3.dp,
                            blur = 6.dp,
                            neuColors = neu
                        )
                )

                BadgedBox(
                    badge = {
                        when {
                            badge.count > 0 -> {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ) {
                                    Text(
                                        text = if (badge.count > 9) "9+" else badge.count.toString(),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            badge.showDot -> {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                ) {
                    AnimatedContent(
                        targetState = isSelected,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(snap()) togetherWith fadeOut(snap()) using SizeTransform(clip = false)
                            } else {
                                fadeIn(tween(NavMotionTokens.IconTransitionMs)) togetherWith
                                    fadeOut(tween(NavMotionTokens.IconTransitionMs))
                            }
                        },
                        label = "tab_icon_swap",
                        modifier = Modifier.graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                    ) { active ->
                        Icon(
                            imageVector = if (active) item.selectedIcon else item.unselectedIcon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = !isCompact,
                enter = if (reducedMotion) fadeIn(snap()) else
                    expandVertically(tween(NavMotionTokens.PillCompactMs)) +
                        fadeIn(tween(NavMotionTokens.PillCompactMs)),
                exit = if (reducedMotion) fadeOut(snap()) else
                    shrinkVertically(tween(NavMotionTokens.PillCompactMs)) +
                        fadeOut(tween(NavMotionTokens.PillCompactMs / 2))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (shortcuts.isNotEmpty()) {
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier.testTag("tab_shortcut_menu_${item.screen.route}")
            ) {
                shortcuts.forEach { shortcut ->
                    DropdownMenuItem(
                        text = { Text(shortcut.label) },
                        leadingIcon = {
                            Icon(
                                imageVector = shortcut.icon,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = {
                            showMenu = false
                            TabHaptics.tabTick(view)
                            shortcut.onClick()
                        }
                    )
                }
            }
        }
    }
}
