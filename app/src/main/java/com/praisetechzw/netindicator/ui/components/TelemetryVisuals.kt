package com.praisetechzw.netindicator.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.praisetechzw.netindicator.navigation.components.NavMotionTokens
import com.praisetechzw.netindicator.ui.theme.LocalNeumorphicColors
import com.praisetechzw.netindicator.ui.theme.TelemetryDisplayStyle
import com.praisetechzw.netindicator.ui.theme.TelemetryMediumStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin

/**
 * Hardware-inspired sculpted circular speedometer dial showing live total throughput.
 */
@Composable
fun NeumorphicSpeedGauge(
    speedBytesPerSec: Long,
    formattedSpeed: String,
    isActive: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    diameter: Dp = 228.dp
) {
    val neu = LocalNeumorphicColors.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val inactiveTick = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f)

    // Smooth logarithmic scale so both KB/s browsing and MB/s downloads animate meaningfully
    val rawFraction = if (speedBytesPerSec <= 0L) 0f else {
        (ln(speedBytesPerSec.toDouble() + 1.0) / ln(25_000_000.0)).toFloat().coerceIn(0.04f, 1f)
    }

    val sweepFraction by animateFloatAsState(
        targetValue = if (isActive) rawFraction else 0f,
        animationSpec = if (reducedMotion) snap() else tween(
            durationMillis = NavMotionTokens.StatusDotMs,
            easing = FastOutSlowInEasing
        ),
        label = "gauge_sweep"
    )

    Box(
        modifier = modifier
            .size(diameter)
            .neumorphicRaised(
                cornerRadius = diameter / 2,
                elevation = 10.dp,
                blur = 20.dp,
                neuColors = neu,
                surfaceColor = neu.surfaceElevated
            ),
        contentAlignment = Alignment.Center
    ) {
        // Carved inner dial cavity
        Box(
            modifier = Modifier
                .size(diameter - 28.dp)
                .neumorphicInset(
                    cornerRadius = (diameter - 28.dp) / 2,
                    depth = 5.dp,
                    blur = 10.dp,
                    neuColors = neu
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val strokeWidth = 10.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                val startAngle = 140f
                val maxSweep = 260f

                // Track arc
                drawArc(
                    color = inactiveTick,
                    startAngle = startAngle,
                    sweepAngle = maxSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Subtle precision tick marks
                val center = Offset(size.width / 2f, size.height / 2f)
                val tickOuter = size.minDimension / 2f - strokeWidth - 5.dp.toPx()
                val tickInner = tickOuter - 5.dp.toPx()
                val tickCount = 20
                for (i in 0..tickCount) {
                    val angleDeg = startAngle + (maxSweep * i / tickCount)
                    val rad = angleDeg * (PI / 180.0)
                    val isLit = (i.toFloat() / tickCount) <= sweepFraction
                    val start = Offset(
                        x = center.x + (tickInner * cos(rad)).toFloat(),
                        y = center.y + (tickInner * sin(rad)).toFloat()
                    )
                    val end = Offset(
                        x = center.x + (tickOuter * cos(rad)).toFloat(),
                        y = center.y + (tickOuter * sin(rad)).toFloat()
                    )
                    drawLine(
                        color = if (isLit) primary else inactiveTick,
                        start = start,
                        end = end,
                        strokeWidth = if (i % 5 == 0) 2.5.dp.toPx() else 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Glowing live sweep arc
                if (sweepFraction > 0.005f) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(primary, secondary, primary)
                        ),
                        startAngle = startAngle,
                        sweepAngle = maxSweep * sweepFraction,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            // Inner raised telemetry hub
            Box(
                modifier = Modifier
                    .size(diameter - 84.dp)
                    .neumorphicRaised(
                        cornerRadius = (diameter - 84.dp) / 2,
                        elevation = 5.dp,
                        blur = 10.dp,
                        neuColors = neu,
                        surfaceColor = neu.surfaceElevated
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "THROUGHPUT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formattedSpeed,
                        style = TelemetryDisplayStyle.copy(
                            fontSize = androidx.compose.ui.unit.TextUnit(
                                if (formattedSpeed.length > 9) 18f else 22f,
                                androidx.compose.ui.unit.TextUnitType.Sp
                            )
                        ),
                        color = if (isActive) primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Hardware status LED dot with a subtle breathing halo (disabled when Reduce Motion is enabled).
 */
@Composable
fun NeumorphicPulseDot(
    color: Color,
    isPulsing: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val scale = if (isPulsing && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "led_pulse")
        val anim by transition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.45f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "led_pulse_scale"
        )
        anim
    } else {
        1f
    }

    Box(
        modifier = modifier.size(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(16.dp * scale.coerceAtMost(1.25f))
                .clip(CircleShape)
                .background(color.copy(alpha = if (isPulsing) 0.24f else 0.14f))
        )
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Carved dual-segment bar comparing Wi-Fi vs. Cellular usage proportions.
 */
@Composable
fun NeumorphicSplitBar(
    wifiBytes: Long,
    mobileBytes: Long,
    wifiColor: Color,
    mobileColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp
) {
    val neu = LocalNeumorphicColors.current
    val total = (wifiBytes + mobileBytes).coerceAtLeast(1L).toFloat()
    val wifiFraction = (wifiBytes / total).coerceIn(0f, 1f)
    val mobileFraction = (mobileBytes / total).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .neumorphicInset(
                cornerRadius = height / 2,
                depth = 2.5.dp,
                blur = 5.dp,
                neuColors = neu
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = CornerRadius(size.height / 2f, size.height / 2f)
            if (wifiBytes > 0L) {
                val w = (size.width * wifiFraction).coerceAtLeast(size.height)
                drawRoundRect(
                    color = wifiColor,
                    topLeft = Offset.Zero,
                    size = Size(w.coerceAtMost(size.width), size.height),
                    cornerRadius = r
                )
            }
            if (mobileBytes > 0L) {
                val gap = if (wifiBytes > 0L) 3.dp.toPx() else 0f
                val startX = (size.width * wifiFraction + gap).coerceAtMost(size.width)
                val w = (size.width - startX).coerceAtLeast(0f)
                if (w > 2f && mobileFraction > 0f) {
                    drawRoundRect(
                        color = mobileColor,
                        topLeft = Offset(startX, 0f),
                        size = Size(w, size.height),
                        cornerRadius = r
                    )
                }
            }
        }
    }
}

/**
 * Recessed mini telemetry readout tile used across Dashboard and Stats screens.
 */
@Composable
fun NeumorphicMetricTile(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    NeumorphicInsetWell(
        modifier = modifier,
        cornerRadius = 18.dp,
        depth = 3.dp,
        blur = 6.dp,
        contentPadding = 14.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = TelemetryMediumStyle,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
