package com.praisetechzw.netindicator.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.praisetechzw.netindicator.domain.model.NetworkEvent
import com.praisetechzw.netindicator.navigation.components.FocusModeScaffold
import com.praisetechzw.netindicator.ui.components.NeumorphicCard
import com.praisetechzw.netindicator.ui.components.NeumorphicIconWell
import com.praisetechzw.netindicator.ui.components.NeumorphicInsetWell
import com.praisetechzw.netindicator.ui.theme.SignalBad
import com.praisetechzw.netindicator.ui.theme.SignalExcellent
import com.praisetechzw.netindicator.ui.theme.SignalFair
import com.praisetechzw.netindicator.ui.theme.SignalGood
import com.praisetechzw.netindicator.ui.theme.SignalPoor
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle
import com.praisetechzw.netindicator.utils.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    listState: LazyListState = rememberLazyListState(),
    onNavigateBack: () -> Unit = {},
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val formatter = remember { SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault()) }

    FocusModeScaffold(
        title = "Event Log",
        onNavigateBack = onNavigateBack
    ) {
        if (events.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = navBarBottom),
                contentAlignment = Alignment.Center
            ) {
                NeumorphicInsetWell(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = 28.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NeumorphicIconWell(
                            icon = Icons.Default.History,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 56.dp,
                            iconSize = 26.dp
                        )
                        Text(
                            text = "No events recorded yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Network transitions and latency checks will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = 8.dp,
                    bottom = navBarBottom + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(events, key = { it.id }) { event ->
                    HistoryEventItem(event, formatter)
                }
            }
        }
    }
}

@Composable
private fun HistoryEventItem(event: NetworkEvent, formatter: SimpleDateFormat) {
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeumorphicInsetWell(
                    cornerRadius = 10.dp,
                    depth = 2.dp,
                    blur = 4.dp,
                    contentPadding = 0.dp
                ) {
                    Text(
                        text = event.networkType.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = formatter.format(Date(event.timestamp)),
                    style = TelemetrySmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = event.ssid ?: event.networkOperator ?: "Unknown Network",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                event.pingMs?.let { ping ->
                    NeumorphicInsetWell(
                        cornerRadius = 10.dp,
                        depth = 2.dp,
                        blur = 4.dp,
                        contentPadding = 0.dp
                    ) {
                        Text(
                            text = "Ping ${FormatUtils.formatPing(ping)}",
                            style = TelemetrySmallStyle,
                            color = pingQualityColor(ping),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                event.signalStrength?.let { dbm ->
                    NeumorphicInsetWell(
                        cornerRadius = 10.dp,
                        depth = 2.dp,
                        blur = 4.dp,
                        contentPadding = 0.dp
                    ) {
                        Text(
                            text = "${dbm} dBm",
                            style = TelemetrySmallStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun pingQualityColor(ms: Long): Color = when {
    ms < 20 -> SignalExcellent
    ms < 60 -> SignalGood
    ms < 120 -> SignalFair
    ms < 250 -> SignalPoor
    else -> SignalBad
}
