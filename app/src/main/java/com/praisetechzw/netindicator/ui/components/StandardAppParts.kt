package com.praisetechzw.netindicator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.praisetechzw.netindicator.navigation.components.NavMotionTokens
import com.praisetechzw.netindicator.navigation.components.TabHaptics
import com.praisetechzw.netindicator.ui.theme.LocalNeumorphicColors
import com.praisetechzw.netindicator.ui.theme.TelemetryDisplayStyle
import com.praisetechzw.netindicator.ui.theme.TelemetryMediumStyle
import kotlinx.coroutines.launch

/**
 * Standard Material 3 Action Sheet (ModalBottomSheet with Grabber) for confirming
 * destructive actions such as clearing historical telemetry or event logs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestructiveActionSheet(
    title: String,
    message: String,
    destructiveLabel: String,
    cancelLabel: String = "Cancel",
    reducedMotion: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    testTagPrefix: String = "action_sheet"
) {
    val neu = LocalNeumorphicColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = neu.surfaceElevated,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            )
        },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("${testTagPrefix}_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 22.dp)
                .padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NeumorphicIconWell(
                icon = Icons.Default.Warning,
                tint = MaterialTheme.colorScheme.error,
                size = 54.dp,
                iconSize = 26.dp,
                inset = true,
                contentDescription = null
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(4.dp))

            NeumorphicButton(
                text = destructiveLabel,
                accentColor = MaterialTheme.colorScheme.error,
                filledAccent = true,
                reducedMotion = reducedMotion,
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTagPrefix}_confirm_button")
            )

            NeumorphicButton(
                text = cancelLabel,
                accentColor = MaterialTheme.colorScheme.onSurface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                reducedMotion = reducedMotion,
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTagPrefix}_cancel_button")
            )
        }
    }
}

/**
 * Standard Picker Wheel presented inside a Material 3 ModalBottomSheet with a Grabber.
 * Supports smooth snap-scrolling, tap-to-center, light haptics, and TalkBack labels.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerWheelBottomSheet(
    title: String,
    subtitle: String? = null,
    values: List<Int>,
    selectedValue: Int,
    formatValue: (Int) -> String,
    reducedMotion: Boolean = false,
    onValueConfirmed: (Int) -> Unit,
    onDismiss: () -> Unit,
    testTagPrefix: String = "picker_sheet"
) {
    val neu = LocalNeumorphicColors.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialIndex = remember(values, selectedValue) {
        val exact = values.indexOf(selectedValue)
        if (exact >= 0) exact else values.indices.minByOrNull { kotlin.math.abs(values[it] - selectedValue) } ?: 0
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val itemHeight = 50.dp

    val centeredIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) initialIndex
            else {
                val center = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                visibleItems.minByOrNull { kotlin.math.abs((it.offset + it.size / 2) - center) }?.index
                    ?: initialIndex
            }
        }
    }

    var lastTickedIndex by remember { mutableIntStateOf(initialIndex) }
    LaunchedEffect(centeredIndex) {
        if (centeredIndex != lastTickedIndex && centeredIndex in values.indices) {
            lastTickedIndex = centeredIndex
            TabHaptics.tabTick(view)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = neu.surfaceElevated,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            )
        },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("${testTagPrefix}_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 22.dp)
                .padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight * 3)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                // Carved selection groove across the center wheel slot
                NeumorphicInsetWell(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight),
                    cornerRadius = 16.dp,
                    depth = 3.dp,
                    blur = 6.dp,
                    contentPadding = 0.dp
                ) {}

                LazyColumn(
                    state = listState,
                    flingBehavior = flingBehavior,
                    contentPadding = PaddingValues(vertical = itemHeight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight * 3)
                        .testTag("${testTagPrefix}_wheel"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    itemsIndexed(values) { index, value ->
                        val isSelected = index == centeredIndex
                        val distance = kotlin.math.abs(index - centeredIndex)
                        val alpha = when (distance) {
                            0 -> 1f
                            1 -> 0.55f
                            else -> 0.25f
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(itemHeight)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(role = Role.RadioButton) {
                                    scope.launch {
                                        if (reducedMotion) listState.scrollToItem(index)
                                        else listState.animateScrollToItem(index)
                                    }
                                }
                                .semantics {
                                    selected = isSelected
                                    contentDescription = formatValue(value)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = formatValue(value),
                                style = if (isSelected) TelemetryDisplayStyle.copy(
                                    fontSize = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp)
                                ) else TelemetryMediumStyle,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)
                                }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeumorphicButton(
                    text = "Cancel",
                    accentColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    reducedMotion = reducedMotion,
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${testTagPrefix}_cancel_button")
                )
                NeumorphicButton(
                    text = "Set Value",
                    accentColor = MaterialTheme.colorScheme.primary,
                    filledAccent = true,
                    reducedMotion = reducedMotion,
                    onClick = {
                        val picked = values.getOrElse(centeredIndex) { selectedValue }
                        onValueConfirmed(picked)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${testTagPrefix}_confirm_button")
                )
            }
        }
    }
}

/**
 * Persistent actionable top Banner that stays visible until fixed or dismissed.
 */
@Composable
fun StatusBanner(
    title: String,
    message: String,
    icon: ImageVector,
    accentColor: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    testTag: String = "status_banner"
) {
    NeumorphicCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        cornerRadius = 22.dp,
        elevation = 5.dp,
        blur = 10.dp,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NeumorphicIconWell(
                icon = icon,
                tint = accentColor,
                size = 42.dp,
                iconSize = 20.dp,
                inset = true,
                contentDescription = null
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (actionLabel != null && onAction != null) {
                TextButton(
                    onClick = onAction,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${testTag}_action")
                ) {
                    Text(
                        text = actionLabel,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("${testTag}_dismiss")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss banner",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact Info icon button backed by Material 3's built-in TooltipBox / PlainTooltip.
 * Opens on tap or long-press with a concise one-sentence explanation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoTooltipIcon(
    tooltipText: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()

    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                shape = RoundedCornerShape(12.dp),
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface
            ) {
                Text(
                    text = tooltipText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        },
        state = tooltipState,
        modifier = modifier
    ) {
        IconButton(
            onClick = { scope.launch { tooltipState.show() } },
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = contentDescription,
                tint = tint.copy(alpha = 0.78f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Expandable Accordion card for optional step-by-step guidance or secondary detail.
 */
@Composable
fun AccordionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    statusColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier,
    actionButton: (@Composable () -> Unit)? = null,
    expandedContent: @Composable ColumnScope.() -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(
            durationMillis = NavMotionTokens.IconTransitionMs,
            easing = FastOutSlowInEasing
        ),
        label = "accordion_chevron"
    )

    NeumorphicCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        elevation = 5.dp,
        blur = 10.dp,
        contentPadding = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(role = Role.Button, onClick = onToggle)
                    .semantics {
                        stateDescription = if (expanded) "Expanded" else "Collapsed"
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    NeumorphicIconWell(
                        icon = icon,
                        tint = statusColor,
                        size = 46.dp,
                        iconSize = 22.dp,
                        inset = true
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse details" else "Expand details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer { rotationZ = rotation }
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = if (reducedMotion) fadeIn(snap()) else
                    expandVertically(tween(NavMotionTokens.PillCompactMs)) + fadeIn(tween(NavMotionTokens.PillCompactMs)),
                exit = if (reducedMotion) fadeOut(snap()) else
                    shrinkVertically(tween(NavMotionTokens.PillCompactMs)) + fadeOut(tween(NavMotionTokens.IconTransitionMs))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    expandedContent()
                    actionButton?.invoke()
                }
            }
        }
    }
}
