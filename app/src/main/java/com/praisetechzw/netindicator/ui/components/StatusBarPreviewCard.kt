package com.praisetechzw.netindicator.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.praisetechzw.netindicator.engine.service.NotificationDisplayMode
import com.praisetechzw.netindicator.engine.service.StatusBarIndicatorStyle
import com.praisetechzw.netindicator.navigation.components.TabHaptics
import com.praisetechzw.netindicator.ui.theme.LocalNeumorphicColors
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle

/**
 * Interactive Settings designer previewing all 5 status bar speed indicator styles
 * inside a sleek dark status bar mockup strip.
 */
@Composable
fun StatusBarDesignerCard(
    selectedStyle: StatusBarIndicatorStyle,
    selectedDisplayMode: NotificationDisplayMode,
    hideWhenDisconnected: Boolean,
    compactMode: Boolean,
    reducedMotion: Boolean,
    onStyleSelected: (StatusBarIndicatorStyle) -> Unit,
    onDisplayModeSelected: (NotificationDisplayMode) -> Unit,
    onHideWhenDisconnectedChanged: (Boolean) -> Unit,
    onCompactModeChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = LocalNeumorphicColors.current
    val view = LocalView.current

    NeumorphicCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = 18.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Live simulated Android top status bar preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF121820))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "09:41",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        StatusBarIconPreviewGlyph(style = selectedStyle)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.SignalCellular4Bar,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.BatteryFull,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Style selector row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Icon Style — ${selectedStyle.subtitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                InfoTooltipIcon(
                    tooltipText = "Choose how live speed renders in Android's top status bar.",
                    contentDescription = "About icon styles"
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusBarIndicatorStyle.entries.forEach { style ->
                    val isSelected = style == selectedStyle
                    val chipMod = if (isSelected) {
                        Modifier.neumorphicInset(16.dp, 3.dp, 6.dp, neu)
                    } else {
                        Modifier.neumorphicRaised(16.dp, 4.dp, 8.dp, neu, neu.surfaceElevated)
                    }
                    Column(
                        modifier = Modifier
                            .then(chipMod)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(role = Role.RadioButton) {
                                TabHaptics.tabTick(view)
                                onStyleSelected(style)
                            }
                            .semantics { selected = isSelected }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("statusbar_style_${style.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 26.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF1A222D)),
                            contentAlignment = Alignment.Center
                        ) {
                            StatusBarIconPreviewGlyph(style = style)
                        }
                        Text(
                            text = style.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Display mode row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Notification Readout",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                InfoTooltipIcon(
                    tooltipText = "Controls which speeds appear in the ongoing notification shade.",
                    contentDescription = "About notification readout"
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NotificationDisplayMode.entries.forEach { mode ->
                    NeumorphicSegmentedChip(
                        label = mode.label,
                        selected = mode == selectedDisplayMode,
                        onClick = { onDisplayModeSelected(mode) },
                        modifier = Modifier.testTag("notif_mode_${mode.name.lowercase()}")
                    )
                }
            }

            // Hide when offline toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Hide Speed Offline",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Silently hide status bar icon when disconnected",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                NeumorphicToggle(
                    checked = hideWhenDisconnected,
                    onCheckedChange = onHideWhenDisconnectedChanged,
                    reducedMotion = reducedMotion,
                    description = "Hide speed when offline"
                )
            }

            // Compact Notification Mode toggle (#1 user request)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Compact Mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        InfoTooltipIcon(
                            tooltipText = "Keeps the notification to one compact line. Android OS requires a minimal notification for live status bar icons and places app icons on the left.",
                            contentDescription = "About Compact Mode and Android rules"
                        )
                    }
                    Text(
                        text = "Single quiet line in the notification shade",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                NeumorphicToggle(
                    checked = compactMode,
                    onCheckedChange = onCompactModeChanged,
                    reducedMotion = reducedMotion,
                    description = "Compact notification mode"
                )
            }
        }
    }
}

@Composable
private fun StatusBarIconPreviewGlyph(style: StatusBarIndicatorStyle) {
    when (style) {
        StatusBarIndicatorStyle.PILL_BADGE -> {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color.White)
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "12.4M",
                    color = Color(0xFF121820),
                    fontSize = 7.5.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        StatusBarIndicatorStyle.STACKED -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("12.4", color = Color.White, fontSize = 8.sp, lineHeight = 8.sp, fontWeight = FontWeight.Bold)
                Text("MB", color = Color.White.copy(alpha = 0.85f), fontSize = 6.sp, lineHeight = 6.sp, fontWeight = FontWeight.Bold)
            }
        }
        StatusBarIndicatorStyle.PULSE_BARS -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("12", color = Color.White, fontSize = 7.5.sp, lineHeight = 7.5.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(1.dp))
                Canvas(modifier = Modifier.size(width = 18.dp, height = 7.dp)) {
                    val heights = listOf(0.35f, 0.55f, 0.8f, 1f)
                    val bw = 3.dp.toPx()
                    val gap = 1.5.dp.toPx()
                    heights.forEachIndexed { idx, h ->
                        val bh = size.height * h
                        drawRoundRect(
                            color = if (idx < 3) Color.White else Color.White.copy(alpha = 0.35f),
                            topLeft = Offset(idx * (bw + gap), size.height - bh),
                            size = Size(bw, bh),
                            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                        )
                    }
                }
            }
        }
        StatusBarIndicatorStyle.DUAL_SPLIT -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("↓12M", color = Color.White, fontSize = 6.5.sp, lineHeight = 7.sp, fontWeight = FontWeight.Bold)
                Text("↑2M", color = Color.White.copy(alpha = 0.8f), fontSize = 6.5.sp, lineHeight = 7.sp, fontWeight = FontWeight.Bold)
            }
        }
        StatusBarIndicatorStyle.MINIMAL_ARC -> {
            Canvas(modifier = Modifier.size(16.dp)) {
                drawArc(
                    color = Color.White,
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                )
                val p = Path().apply {
                    moveTo(size.width * 0.25f, size.height * 0.58f)
                    lineTo(size.width * 0.42f, size.height * 0.58f)
                    lineTo(size.width * 0.52f, size.height * 0.28f)
                    lineTo(size.width * 0.62f, size.height * 0.68f)
                    lineTo(size.width * 0.75f, size.height * 0.58f)
                }
                drawPath(
                    path = p,
                    color = Color.White,
                    style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}
