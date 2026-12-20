package com.praisetechzw.netindicator.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.praisetechzw.netindicator.navigation.components.NavMotionTokens
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle
import kotlinx.coroutines.delay

/**
 * Soft staggered entrance reveal kept inside 180–320ms and completely disabled under Reduce Motion.
 */
@Composable
fun NeumorphicStaggeredReveal(
    index: Int,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (reducedMotion) {
        content()
        return
    }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index * 45L).coerceAtMost(180L))
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(NavMotionTokens.TitleSettleMs, easing = FastOutSlowInEasing)) +
            slideInVertically(
                animationSpec = tween(NavMotionTokens.TitleSettleMs, easing = FastOutSlowInEasing),
                initialOffsetY = { it / 6 }
            ),
        modifier = modifier
    ) {
        content()
    }
}

/**
 * Subtle vertical tick-swap animation for changing live telemetry numbers.
 */
@Composable
fun AnimatedTelemetryText(
    text: String,
    style: TextStyle,
    color: androidx.compose.ui.graphics.Color,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(snap()) togetherWith fadeOut(snap())
            } else {
                (fadeIn(tween(150)) + slideInVertically(tween(150)) { it / 3 }) togetherWith
                    (fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 3 })
            }
        },
        label = "telemetry_digits",
        modifier = modifier
    ) { value ->
        Text(
            text = value,
            style = style,
            color = color,
            maxLines = 1
        )
    }
}

/**
 * Real-time rolling throughput sparkline drawn inside a carved neumorphic inset cavity.
 */
@Composable
fun NeumorphicThroughputWave(
    samples: List<Long>,
    peakFormatted: String,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)

    NeumorphicInsetWell(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        depth = 4.dp,
        blur = 8.dp,
        contentPadding = 16.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVE WAVEFORM",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Peak $peakFormatted",
                    style = TelemetrySmallStyle,
                    color = if (isActive) primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
            ) {
                val w = size.width
                val h = size.height
                val baseline = h - 6.dp.toPx()
                val topPad = 8.dp.toPx()
                val usableH = (baseline - topPad).coerceAtLeast(1f)

                // Subtle horizontal instrument guides
                for (i in 0..2) {
                    val y = topPad + usableH * (i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (samples.size < 2) {
                    drawLine(
                        color = primary.copy(alpha = 0.35f),
                        start = Offset(0f, baseline),
                        end = Offset(w, baseline),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    return@Canvas
                }

                val maxVal = samples.maxOrNull()?.coerceAtLeast(1024L)?.toFloat() ?: 1024f
                val stepX = w / (samples.size - 1).coerceAtLeast(1)

                val points = samples.mapIndexed { idx, value ->
                    val x = idx * stepX
                    val ratio = (value.toFloat() / maxVal).coerceIn(0f, 1f)
                    val y = baseline - ratio * usableH
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val cx = (prev.x + curr.x) / 2f
                        cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, baseline)
                    lineTo(points.first().x, baseline)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primary.copy(alpha = if (isActive) 0.30f else 0.12f),
                            secondary.copy(alpha = 0.02f)
                        ),
                        startY = topPad,
                        endY = baseline
                    )
                )

                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(primary, secondary)),
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Glowing live sample dot
                val last = points.last()
                drawCircle(
                    color = primary.copy(alpha = 0.25f),
                    radius = 7.dp.toPx(),
                    center = last
                )
                drawCircle(
                    color = primary,
                    radius = 3.5.dp.toPx(),
                    center = last
                )
            }
        }
    }
}
