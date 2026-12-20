package com.praisetechzw.netindicator.ui.usage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.praisetechzw.netindicator.domain.model.DailyUsageSummary
import com.praisetechzw.netindicator.navigation.components.CollapsingTabScaffold
import com.praisetechzw.netindicator.navigation.components.LocalFloatingBarBottomPadding
import com.praisetechzw.netindicator.ui.components.NeumorphicCard
import com.praisetechzw.netindicator.ui.components.NeumorphicIconWell
import com.praisetechzw.netindicator.ui.components.NeumorphicInsetWell
import com.praisetechzw.netindicator.ui.components.NeumorphicSplitBar
import com.praisetechzw.netindicator.ui.theme.MobileAccent
import com.praisetechzw.netindicator.ui.theme.TelemetryDisplayStyle
import com.praisetechzw.netindicator.ui.theme.TelemetryMediumStyle
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle
import com.praisetechzw.netindicator.ui.theme.WifiAccent
import com.praisetechzw.netindicator.utils.FormatUtils

@Composable
fun UsageScreen(
    listState: LazyListState = rememberLazyListState(),
    onNavigateToHistory: () -> Unit = {},
    viewModel: UsageViewModel = hiltViewModel()
) {
    val todayUsage by viewModel.todayUsage.collectAsStateWithLifecycle()
    val history by viewModel.recentHistory.collectAsStateWithLifecycle()
    val bottomPadding = LocalFloatingBarBottomPadding.current

    CollapsingTabScaffold(
        title = "Data Tracker",
        subtitle = "Wi-Fi and Cellular splits",
        actions = {
            IconButton(
                onClick = onNavigateToHistory,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .testTag("open_history_button")
            ) {
                NeumorphicIconWell(
                    icon = Icons.Default.History,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 40.dp,
                    iconSize = 20.dp,
                    contentDescription = "Open Event Log"
                )
            }
        }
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
                if (todayUsage == null) {
                    EmptyTodayPlaceholder()
                } else {
                    TodaySplitCard(todayUsage!!)
                }
            }

            item {
                Text(
                    text = "30-Day History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                )
            }

            val previousDays = history.filter { it.date != todayUsage?.date }
            if (previousDays.isEmpty()) {
                item {
                    NeumorphicInsetWell(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 20.dp
                    ) {
                        Text(
                            text = "Daily history rows will appear here as data accumulates.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(previousDays, key = { it.date }) { previousDay ->
                    HistoryRowItem(previousDay)
                }
            }
        }
    }
}

@Composable
private fun TodaySplitCard(usage: DailyUsageSummary) {
    val wifiTotal = usage.wifiRxBytes + usage.wifiTxBytes
    val mobileTotal = usage.mobileRxBytes + usage.mobileTxBytes

    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        contentPadding = 20.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                NeumorphicIconWell(
                    icon = Icons.Default.DataUsage,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 50.dp,
                    iconSize = 24.dp
                )
                Column {
                    Text(
                        text = "TOTAL TODAY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = FormatUtils.formatBytes(usage.totalDownloadBytes + usage.totalUploadBytes),
                        style = TelemetryDisplayStyle,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            NeumorphicSplitBar(
                wifiBytes = wifiTotal,
                mobileBytes = mobileTotal,
                wifiColor = WifiAccent,
                mobileColor = MobileAccent,
                height = 12.dp
            )

            UsageSplitWell(
                title = "Wi-Fi Data",
                icon = Icons.Default.Wifi,
                rxBytes = usage.wifiRxBytes,
                txBytes = usage.wifiTxBytes,
                iconTint = WifiAccent
            )

            UsageSplitWell(
                title = "Mobile Data",
                icon = Icons.Default.SignalCellular4Bar,
                rxBytes = usage.mobileRxBytes,
                txBytes = usage.mobileTxBytes,
                iconTint = MobileAccent
            )
        }
    }
}

@Composable
private fun UsageSplitWell(
    title: String,
    icon: ImageVector,
    rxBytes: Long,
    txBytes: Long,
    iconTint: Color
) {
    NeumorphicInsetWell(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        depth = 3.dp,
        blur = 6.dp,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeumorphicIconWell(
                    icon = icon,
                    tint = iconTint,
                    size = 40.dp,
                    iconSize = 20.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "↓ ${FormatUtils.formatBytes(rxBytes)}",
                            style = TelemetrySmallStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "↑ ${FormatUtils.formatBytes(txBytes)}",
                            style = TelemetrySmallStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = FormatUtils.formatBytes(rxBytes + txBytes),
                style = TelemetryMediumStyle,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun HistoryRowItem(usage: DailyUsageSummary) {
    val wifiTotal = usage.wifiRxBytes + usage.wifiTxBytes
    val mobileTotal = usage.mobileRxBytes + usage.mobileTxBytes

    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        elevation = 5.dp,
        blur = 10.dp,
        contentPadding = 16.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = usage.date,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Wi-Fi ${FormatUtils.formatBytes(wifiTotal)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WifiAccent
                        )
                        Text(
                            text = "Cell ${FormatUtils.formatBytes(mobileTotal)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MobileAccent
                        )
                    }
                }
                Text(
                    text = FormatUtils.formatBytes(usage.totalDownloadBytes + usage.totalUploadBytes),
                    style = TelemetryMediumStyle,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            NeumorphicSplitBar(
                wifiBytes = wifiTotal,
                mobileBytes = mobileTotal,
                wifiColor = WifiAccent,
                mobileColor = MobileAccent,
                height = 7.dp
            )
        }
    }
}

@Composable
private fun EmptyTodayPlaceholder() {
    NeumorphicInsetWell(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = 24.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NeumorphicIconWell(
                icon = Icons.Default.DataUsage,
                tint = MaterialTheme.colorScheme.primary,
                size = 54.dp,
                iconSize = 26.dp
            )
            Text(
                text = "No recorded usage today yet",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Keep monitoring active to track Wi-Fi and cellular splits.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
