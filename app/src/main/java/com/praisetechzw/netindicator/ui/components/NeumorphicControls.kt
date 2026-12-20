package com.praisetechzw.netindicator.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.praisetechzw.netindicator.navigation.components.NavMotionTokens
import com.praisetechzw.netindicator.navigation.components.TabHaptics
import com.praisetechzw.netindicator.ui.theme.LocalNeumorphicColors
import kotlin.math.roundToInt

/**
 * Tactile neumorphic button that smoothly sinks into its surface when pressed.
 */
@Composable
fun NeumorphicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = accentColor,
    filledAccent: Boolean = false,
    reducedMotion: Boolean = false
) {
    val neu = LocalNeumorphicColors.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.985f else 1f,
        animationSpec = if (reducedMotion) snap() else tween(120),
        label = "neu_btn_scale"
    )

    val cornerRadius = 20.dp
    val surfaceColor = if (filledAccent) accentColor else neu.surfaceElevated
    val fgColor = if (filledAccent) Color.White else contentColor

    val depthModifier = if (isPressed && !filledAccent) {
        Modifier.neumorphicInset(cornerRadius = cornerRadius, depth = 3.dp, blur = 7.dp, neuColors = neu)
    } else {
        Modifier.neumorphicRaised(
            cornerRadius = cornerRadius,
            elevation = if (isPressed) 2.dp else 6.dp,
            blur = if (isPressed) 6.dp else 13.dp,
            neuColors = neu,
            surfaceColor = surfaceColor,
            showRim = true
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .heightIn(min = 54.dp)
            .then(depthModifier)
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                role = Role.Button,
                onClick = {
                    TabHaptics.tabTick(view)
                    onClick()
                }
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = fgColor
            )
        }
    }
}

/**
 * Recessed neumorphic toggle switch with a raised sliding thumb and glowing status LED.
 */
@Composable
fun NeumorphicToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
    description: String? = null
) {
    val neu = LocalNeumorphicColors.current
    val view = LocalView.current
    val trackWidth = 58.dp
    val trackHeight = 32.dp
    val thumbSize = 24.dp
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) trackWidth - thumbSize - 4.dp else 4.dp,
        animationSpec = if (reducedMotion) snap() else tween(
            NavMotionTokens.IconTransitionMs,
            easing = FastOutSlowInEasing
        ),
        label = "neu_toggle_offset"
    )
    val ledColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else neu.darkShadow,
        animationSpec = if (reducedMotion) snap() else tween(NavMotionTokens.IconTransitionMs),
        label = "neu_toggle_led"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (neu.isDark) 0.24f else 0.16f)
        } else {
            neu.insetFloor
        },
        animationSpec = if (reducedMotion) snap() else tween(NavMotionTokens.IconTransitionMs),
        label = "neu_toggle_track"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics {
                role = Role.Switch
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                if (description != null) contentDescription = description
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    TabHaptics.tabTick(view)
                    onCheckedChange(!checked)
                }
            )
            .size(width = trackWidth, height = 48.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(width = trackWidth, height = trackHeight)
                .neumorphicInset(
                    cornerRadius = trackHeight / 2,
                    depth = 3.dp,
                    blur = 6.dp,
                    neuColors = neu,
                    floorColor = trackColor
                )
        )
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .neumorphicRaised(
                    cornerRadius = thumbSize / 2,
                    elevation = 3.dp,
                    blur = 6.dp,
                    neuColors = neu,
                    surfaceColor = neu.surfaceElevated
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(ledColor)
            )
        }
    }
}

/**
 * Tactile carved-groove neumorphic slider supporting smooth tap & drag gestures.
 */
@Composable
fun NeumorphicSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    semanticsDescription: String = ""
) {
    val neu = LocalNeumorphicColors.current
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val density = LocalDensity.current
    val thumbSize = 26.dp
    val trackHeight = 10.dp

    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start))
        .coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .semantics {
                if (semanticsDescription.isNotBlank()) {
                    contentDescription = semanticsDescription
                }
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value,
                    range = valueRange
                )
                setProgress { targetValue ->
                    val clamped = targetValue.roundToInt().toFloat()
                        .coerceIn(valueRange.start, valueRange.endInclusive)
                    onValueChange(clamped)
                    true
                }
            }
            .pointerInput(valueRange) {
                detectTapGestures { offset ->
                    val thumbPx = with(density) { thumbSize.toPx() }
                    val usable = (size.width - thumbPx).coerceAtLeast(1f)
                    val newFraction = ((offset.x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
                    val mapped = valueRange.start + newFraction * (valueRange.endInclusive - valueRange.start)
                    onValueChange(mapped.roundToInt().toFloat().coerceIn(valueRange.start, valueRange.endInclusive))
                }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val thumbPx = with(density) { thumbSize.toPx() }
                    val usable = (size.width - thumbPx).coerceAtLeast(1f)
                    val newFraction = ((change.position.x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
                    val mapped = valueRange.start + newFraction * (valueRange.endInclusive - valueRange.start)
                    onValueChange(mapped.roundToInt().toFloat().coerceIn(valueRange.start, valueRange.endInclusive))
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val usableWidth = (maxWidth - thumbSize).coerceAtLeast(0.dp)
        val thumbOffset = usableWidth * fraction

        // Recessed track groove
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = thumbSize / 2)
                .height(trackHeight)
                .neumorphicInset(
                    cornerRadius = trackHeight / 2,
                    depth = 2.5.dp,
                    blur = 5.dp,
                    neuColors = neu
                )
        )

        // Glowing filled segment
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = thumbSize / 2)
                .height(trackHeight)
        ) {
            val fillWidth = (size.width * fraction).coerceAtLeast(if (fraction > 0f) size.height else 0f)
            if (fillWidth > 0f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(accent, secondary)),
                    topLeft = Offset.Zero,
                    size = Size(fillWidth, size.height),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                )
            }
        }

        // Raised sculpted thumb knob
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .neumorphicRaised(
                    cornerRadius = thumbSize / 2,
                    elevation = 4.dp,
                    blur = 8.dp,
                    neuColors = neu,
                    surfaceColor = neu.surfaceElevated
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
    }
}

/**
 * Tactile segmented chip: raised when inactive, carved inset when selected.
 */
@Composable
fun NeumorphicSegmentedChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = LocalNeumorphicColors.current
    val view = LocalView.current
    val cornerRadius = 16.dp
    val accent = MaterialTheme.colorScheme.primary

    val surfaceModifier = if (selected) {
        Modifier.neumorphicInset(
            cornerRadius = cornerRadius,
            depth = 3.dp,
            blur = 6.dp,
            neuColors = neu,
            floorColor = neu.insetFloor
        )
    } else {
        Modifier.neumorphicRaised(
            cornerRadius = cornerRadius,
            elevation = 4.dp,
            blur = 8.dp,
            neuColors = neu,
            surfaceColor = neu.surfaceElevated
        )
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .then(surfaceModifier)
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(
                role = Role.Tab,
                onClick = {
                    TabHaptics.tabTick(view)
                    onClick()
                }
            )
            .semantics {
                this.selected = selected
            }
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Recessed horizontal progress bar with gradient accent fill.
 */
@Composable
fun NeumorphicProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    startColor: Color = MaterialTheme.colorScheme.primary,
    endColor: Color = MaterialTheme.colorScheme.secondary
) {
    val neu = LocalNeumorphicColors.current
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .neumorphicInset(
                cornerRadius = height / 2,
                depth = 2.dp,
                blur = 4.dp,
                neuColors = neu
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width * clamped
            if (w > 0f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(startColor, endColor)),
                    topLeft = Offset.Zero,
                    size = Size(w.coerceAtLeast(size.height), size.height),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                )
            }
        }
    }
}
