package com.praisetechzw.netindicator.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.praisetechzw.netindicator.domain.model.DailyUsageSummary
import com.praisetechzw.netindicator.ui.theme.LocalNeumorphicColors
import com.praisetechzw.netindicator.ui.theme.MobileAccent
import com.praisetechzw.netindicator.ui.theme.SignalBad
import com.praisetechzw.netindicator.ui.theme.SignalExcellent
import com.praisetechzw.netindicator.ui.theme.SignalFair
import com.praisetechzw.netindicator.ui.theme.TelemetryMediumStyle
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle
import com.praisetechzw.netindicator.ui.theme.WifiAccent
import com.praisetechzw.netindicator.utils.FormatUtils

/**
 * Tactile neumorphic donut ring showing Wi-Fi vs. Mobile share with animated arcs.
 */
@Composable
fun NeumorphicSplitDonut(
    wifiBytes: Long,
    mobileBytes: Long,
    reducedMotion: Boolean = false,
    size: Dp = 176.dp,
    modifier: Modifier = Modifier
) {
    val neu = LocalNeumorphicColors.current
    val total = (wifiBytes + mobileBytes).coerceAtLeast(0L)
    val wifiTarget = if (total > 0L) wifiBytes.toFloat() / total.toFloat() else 0f
    val mobileTarget = if (total > 0L) mobileBytes.toFloat() / total.toFloat() else 0f

    val wifiFraction by animateFloatAsState(
        targetValue = wifiTarget,
        animationSpec = if (reducedMotion) snap() else tween(360, easing = FastOutSlowInEasing),
        label = "donut_wifi"
    )
    val mobileFraction by animateFloatAsState(
        targetValue = mobileTarget,
        animationSpec = if (reducedMotion) snap() else tween(360, easing = FastOutSlowInEasing),
        label = "donut_mobile"
    )

    val wifiPercent = if (total > 0L) ((wifiBytes * 100L) / total).toInt() else 0
    val mobilePercent = if (total > 0L) 100 - wifiPercent else 0

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .semantics {
                    contentDescription = "Today's usage donut: ${FormatUtils.formatBytes(total)}. Wi-Fi $wifiPercent percent, Mobile $mobilePercent percent."
                },
            contentAlignment = Alignment.Center
        ) {
            // Outer sculpted ring well
            Box(
                modifier = Modifier
                    .size(size)
                    .neumorphicInset(
                        cornerRadius = size / 2,
                        depth = 4.dp,
                        blur = 8.dp,
                        neuColors = neu
                    )
            )

            Canvas(modifier = Modifier.size(size - 20.dp)) {
                val strokeWidth = 16.dp.toPx()
                val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                // Recessed track ring
                drawArc(
                    color = neu.darkShadow.copy(alpha = if (neu.isDark) 0.4f else 0.2f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                val wifiSweep = (wifiFraction * 360f).coerceIn(0f, 360f)
                val mobileSweep = (mobileFraction * 360f).coerceIn(0f, 360f)

                if (wifiSweep > 1f) {
                    drawArc(
                        color = WifiAccent,
                        startAngle = -90f,
                        sweepAngle = (wifiSweep - if (mobileSweep > 1f) 3f else 0f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                if (mobileSweep > 1f) {
                    drawArc(
                        color = MobileAccent,
                        startAngle = -90f + wifiSweep + if (wifiSweep > 1f) 3f else 0f,
                        sweepAngle = (mobileSweep - if (wifiSweep > 1f) 3f else 0f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            // Inner raised ceramic dial center
            Box(
                modifier = Modifier
                    .size(size - 64.dp)
                    .neumorphicRaised(
                        cornerRadius = (size - 64.dp) / 2,
                        elevation = 5.dp,
                        blur = 10.dp,
                        neuColors = neu,
                        surfaceColor = neu.surfaceElevated
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "TOTAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = FormatUtils.formatBytes(total),
                        style = TelemetryMediumStyle,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
        ) {
            ChartLegendPill(label = "Wi-Fi", value = "$wifiPercent%", color = WifiAccent)
            ChartLegendPill(label = "Mobile", value = "$mobilePercent%", color = MobileAccent)
        }
    }
}

@Composable
private fun ChartLegendPill(
    label: String,
    value: String,
    color: Color
) {
    NeumorphicInsetWell(
        cornerRadius = 14.dp,
        depth = 2.dp,
        blur = 4.dp,
        contentPadding = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = TelemetrySmallStyle,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Interactive stacked daily usage bar chart (Wi-Fi + Mobile) for the Usage screen.
 */
@Composable
fun NeumorphicUsageBarChart(
    days: List<DailyUsageSummary>,
    modifier: Modifier = Modifier
) {
    val ordered = remember(days) { days.sortedBy { it.date }.takeLast(7) }
    var selectedIdx by remember(ordered) { mutableIntStateOf(ordered.lastIndex.coerceAtLeast(0)) }

    val maxTotal = remember(ordered) {
        ordered.maxOfOrNull { it.totalDownloadBytes + it.totalUploadBytes }?.coerceAtLeast(1L) ?: 1L
    }

    val active = ordered.getOrNull(selectedIdx)

    NeumorphicCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = 18.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "7-Day Traffic Trend",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (active != null) "${active.date} • Tap any bar to inspect"
                        else "Daily bars appear as data accumulates",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (active != null) {
                    NeumorphicInsetWell(
                        cornerRadius = 12.dp,
                        depth = 2.dp,
                        blur = 4.dp,
                        contentPadding = 0.dp
                    ) {
                        Text(
                            text = FormatUtils.formatBytes(active.totalDownloadBytes + active.totalUploadBytes),
                            style = TelemetrySmallStyle,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            NeumorphicInsetWell(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                depth = 3.dp,
                blur = 6.dp,
                contentPadding = 14.dp
            ) {
                if (ordered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No daily chart data yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ordered.forEachIndexed { idx, day ->
                            val wifi = day.wifiRxBytes + day.wifiTxBytes
                            val mobile = day.mobileRxBytes + day.mobileTxBytes
                            val total = wifi + mobile
                            val isSelected = idx == selectedIdx
                            val totalFrac = (total.toFloat() / maxTotal.toFloat()).coerceIn(0.06f, 1f)
                            val wifiFrac = if (total > 0L) wifi.toFloat() / total.toFloat() else 0f

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(role = Role.Button) { selectedIdx = idx }
                                    .padding(vertical = 2.dp)
                                    .semantics {
                                        contentDescription = "${day.date}: ${FormatUtils.formatBytes(total)}"
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .width(if (isSelected) 20.dp else 14.dp)
                                        .height(98.dp)
                                ) {
                                    val barH = size.height * totalFrac
                                    val barTop = size.height - barH
                                    val corner = CornerRadius(size.width / 2f, size.width / 2f)

                                    // Background subtle track
                                    drawRoundRect(
                                        color = Color.Gray.copy(alpha = 0.12f),
                                        topLeft = Offset.Zero,
                                        size = size,
                                        cornerRadius = corner
                                    )

                                    // Mobile bottom slice + Wi-Fi top slice
                                    val wifiH = barH * wifiFrac
                                    val mobileH = barH - wifiH
                                    if (mobileH > 0f) {
                                        drawRoundRect(
                                            color = MobileAccent.copy(alpha = if (isSelected) 1f else 0.72f),
                                            topLeft = Offset(0f, size.height - mobileH),
                                            size = Size(size.width, mobileH),
                                            cornerRadius = corner
                                        )
                                    }
                                    if (wifiH > 0f) {
                                        drawRoundRect(
                                            color = WifiAccent.copy(alpha = if (isSelected) 1f else 0.78f),
                                            topLeft = Offset(0f, barTop),
                                            size = Size(size.width, wifiH),
                                            cornerRadius = corner
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = day.date.takeLast(2),
                                    style = TelemetrySmallStyle,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Side-by-side Download vs Upload average throughput chart for StatsScreen.
 */
@Composable
fun NeumorphicSpeedBarChart(
    days: List<DailyUsageSummary>,
    modifier: Modifier = Modifier
) {
    val ordered = remember(days) { days.sortedBy { it.date }.takeLast(10) }
    var selectedIdx by remember(ordered) { mutableIntStateOf(ordered.lastIndex.coerceAtLeast(0)) }

    val maxSpeed = remember(ordered) {
        ordered.maxOfOrNull { maxOf(it.avgDownloadBps, it.avgUploadBps) }?.coerceAtLeast(1L) ?: 1L
    }

    val active = ordered.getOrNull(selectedIdx)
    val downColor = MaterialTheme.colorScheme.primary
    val upColor = MaterialTheme.colorScheme.secondary

    NeumorphicCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = 18.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Throughput Comparison",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (active != null) "${active.date} • ↓ ${FormatUtils.formatSpeed(active.avgDownloadBps)}  ↑ ${FormatUtils.formatSpeed(active.avgUploadBps)}"
                        else "Avg Download vs Upload by day",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ChartLegendPill(label = "Down", value = "", color = downColor)
                ChartLegendPill(label = "Up", value = "", color = upColor)
            }

            NeumorphicInsetWell(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                depth = 3.dp,
                blur = 6.dp,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    ordered.forEachIndexed { idx, day ->
                        val downFrac = (day.avgDownloadBps.toFloat() / maxSpeed.toFloat()).coerceIn(0.05f, 1f)
                        val upFrac = (day.avgUploadBps.toFloat() / maxSpeed.toFloat()).coerceIn(0.05f, 1f)
                        val isSelected = idx == selectedIdx

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(role = Role.Button) { selectedIdx = idx },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(92.dp)
                            ) {
                                val bw = (size.width - 3.dp.toPx()) / 2f
                                val dh = size.height * downFrac
                                val uh = size.height * upFrac
                                val r = CornerRadius(bw / 2f, bw / 2f)

                                drawRoundRect(
                                    color = downColor.copy(alpha = if (isSelected) 1f else 0.58f),
                                    topLeft = Offset(0f, size.height - dh),
                                    size = Size(bw, dh),
                                    cornerRadius = r
                                )
                                drawRoundRect(
                                    color = upColor.copy(alpha = if (isSelected) 1f else 0.58f),
                                    topLeft = Offset(bw + 3.dp.toPx(), size.height - uh),
                                    size = Size(bw, uh),
                                    cornerRadius = r
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = day.date.takeLast(2),
                                style = TelemetrySmallStyle,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) downColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Smooth gradient latency trend line chart for StatsScreen.
 */
@Composable
fun NeumorphicLatencyLineChart(
    days: List<DailyUsageSummary>,
    modifier: Modifier = Modifier
) {
    val ordered = remember(days) { days.sortedBy { it.date }.takeLast(14) }
    val lineColor = MaterialTheme.colorScheme.tertiary
    val minPing = remember(ordered) { ordered.minOfOrNull { it.avgPingMs } ?: 0L }
    val maxPing = remember(ordered) { ordered.maxOfOrNull { it.avgPingMs }?.coerceAtLeast(minPing + 10L) ?: 100L }
    val span = (maxPing - minPing).coerceAtLeast(1L).toFloat()

    NeumorphicCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = 18.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ping Latency Trend",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Lower is faster • Range ${minPing}–${maxPing} ms",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                val latest = ordered.lastOrNull()?.avgPingMs ?: 0L
                val badgeColor = when {
                    latest < 60 -> SignalExcellent
                    latest < 150 -> SignalFair
                    else -> SignalBad
                }
                NeumorphicInsetWell(
                    cornerRadius = 12.dp,
                    depth = 2.dp,
                    blur = 4.dp,
                    contentPadding = 0.dp
                ) {
                    Text(
                        text = FormatUtils.formatPing(latest),
                        style = TelemetrySmallStyle,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            NeumorphicInsetWell(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                depth = 3.dp,
                blur = 6.dp,
                contentPadding = 14.dp
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                ) {
                    if (ordered.isEmpty()) return@Canvas

                    val padX = 8.dp.toPx()
                    val padY = 12.dp.toPx()
                    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                    val usableH = (size.height - padY * 2f).coerceAtLeast(1f)

                    // Subtle horizontal guide lines
                    for (i in 0..2) {
                        val y = padY + usableH * (i / 2f)
                        drawLine(
                            color = lineColor.copy(alpha = 0.14f),
                            start = Offset(padX, y),
                            end = Offset(size.width - padX, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val points = ordered.mapIndexed { idx, day ->
                        val x = if (ordered.size == 1) size.width / 2f
                        else padX + (idx.toFloat() / (ordered.size - 1)) * usableW
                        val norm = ((day.avgPingMs - minPing).toFloat() / span).coerceIn(0f, 1f)
                        val y = padY + usableH * (1f - norm)
                        Offset(x, y)
                    }

                    if (points.size >= 2) {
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
                            lineTo(points.last().x, size.height)
                            lineTo(points.first().x, size.height)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.0f))
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    points.forEachIndexed { idx, pt ->
                        val ping = ordered[idx].avgPingMs
                        val dotColor = when {
                            ping < 60 -> SignalExcellent
                            ping < 150 -> SignalFair
                            else -> SignalBad
                        }
                        drawCircle(color = dotColor, radius = 4.dp.toPx(), center = pt)
                    }
                }
            }
        }
    }
}
