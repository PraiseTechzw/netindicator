package com.praisetechzw.netindicator.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.praisetechzw.netindicator.domain.model.DailyUsageSummary
import com.praisetechzw.netindicator.domain.model.NetworkStats
import com.praisetechzw.netindicator.navigation.components.CollapsingTabScaffold
import com.praisetechzw.netindicator.navigation.components.LocalFloatingBarBottomPadding
import com.praisetechzw.netindicator.ui.components.NeumorphicCard
import com.praisetechzw.netindicator.ui.components.NeumorphicInsetWell
import com.praisetechzw.netindicator.ui.components.NeumorphicLatencyLineChart
import com.praisetechzw.netindicator.ui.components.NeumorphicMetricTile
import com.praisetechzw.netindicator.ui.components.NeumorphicProgressBar
import com.praisetechzw.netindicator.ui.components.NeumorphicSegmentedChip
import com.praisetechzw.netindicator.ui.components.NeumorphicSpeedBarChart
import com.praisetechzw.netindicator.ui.theme.SignalBad
import com.praisetechzw.netindicator.ui.theme.SignalExcellent
import com.praisetechzw.netindicator.ui.theme.SignalFair
import com.praisetechzw.netindicator.ui.theme.TelemetryMediumStyle
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle
import com.praisetechzw.netindicator.utils.FormatUtils

@Composable
fun StatsScreen(
    listState: LazyListState = rememberLazyListState(),
    viewModel: StatsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dailyUsage by viewModel.dailyUsage.collectAsStateWithLifecycle()
    val selectedRange by viewModel.selectedRangeDays.collectAsStateWithLifecycle()
    val bottomPadding = LocalFloatingBarBottomPadding.current

    CollapsingTabScaffold(
        title = "Statistics",
        subtitle = "$selectedRange-day performance"
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 8.dp,
                bottom = bottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(7, 14, 30).forEach { days ->
                        NeumorphicSegmentedChip(
                            label = "${days}d",
                            selected = selectedRange == days,
                            onClick = { viewModel.selectRange(days) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stats_range_${days}d")
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                item {
                    NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Calculating metrics...",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NeumorphicProgressBar(progress = 0.55f)
                        }
                    }
                }
            } else {
                uiState.stats?.let { stats ->
                    item {
                        GlobalStatsCard(stats, selectedRange)
                    }
                }
            }

            if (dailyUsage.isNotEmpty()) {
                item {
                    NeumorphicSpeedBarChart(days = dailyUsage)
                }
                item {
                    NeumorphicLatencyLineChart(days = dailyUsage)
                }
            }

            item {
                Text(
                    text = "Daily Summary (Last $selectedRange Days)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }

            if (dailyUsage.isEmpty()) {
                item {
                    NeumorphicInsetWell(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 22.dp
                    ) {
                        Text(
                            text = "No daily records captured yet for this window.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(dailyUsage, key = { it.date }) { usage ->
                    DailyUsageRow(usage)
                }
            }
        }
    }
}

@Composable
private fun GlobalStatsCard(stats: NetworkStats, rangeDays: Int) {
    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        contentPadding = 20.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$rangeDays-Day Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${stats.uptimePercent}% uptime",
                        style = TelemetrySmallStyle,
                        color = MaterialTheme.colorScheme.primary
                    )
                    com.praisetechzw.netindicator.ui.components.InfoTooltipIcon(
                        tooltipText = "Estimated share of recorded checks with an active connection.",
                        contentDescription = "About estimated uptime"
                    )
                }
            }

            NeumorphicProgressBar(
                progress = (stats.uptimePercent / 100.0).toFloat().coerceIn(0f, 1f),
                height = 10.dp,
                startColor = SignalExcellent,
                endColor = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeumorphicMetricTile(
                    label = "Avg Down",
                    value = FormatUtils.formatSpeed(stats.avgDownloadBps.toLong()),
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                NeumorphicMetricTile(
                    label = "Avg Up",
                    value = FormatUtils.formatSpeed(stats.avgUploadBps.toLong()),
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeumorphicMetricTile(
                    label = "Avg Ping",
                    value = FormatUtils.formatPing(stats.avgPingMs.toLong()),
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                NeumorphicMetricTile(
                    label = "Est. Uptime",
                    value = "${stats.uptimePercent}%",
                    accentColor = SignalExcellent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DailyUsageRow(usage: DailyUsageSummary) {
    val pingColor = when {
        usage.avgPingMs < 60 -> SignalExcellent
        usage.avgPingMs < 150 -> SignalFair
        else -> SignalBad
    }

    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        elevation = 5.dp,
        blur = 10.dp,
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = usage.date,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${usage.sessionCount} checks",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "↓ ${FormatUtils.formatSpeed(usage.avgDownloadBps)}",
                    style = TelemetrySmallStyle,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "↑ ${FormatUtils.formatSpeed(usage.avgUploadBps)}",
                    style = TelemetrySmallStyle,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            NeumorphicInsetWell(
                cornerRadius = 12.dp,
                depth = 2.dp,
                blur = 4.dp,
                contentPadding = 0.dp
            ) {
                Text(
                    text = FormatUtils.formatPing(usage.avgPingMs),
                    style = TelemetryMediumStyle.copy(fontSize = androidx.compose.ui.unit.TextUnit(14f, androidx.compose.ui.unit.TextUnitType.Sp)),
                    color = pingColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
