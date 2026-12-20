package com.praisetechzw.netindicator.ui.history

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.praisetechzw.netindicator.domain.model.NetworkEvent
import com.praisetechzw.netindicator.domain.model.NetworkType
import com.praisetechzw.netindicator.navigation.components.FocusModeScaffold
import com.praisetechzw.netindicator.navigation.components.rememberReducedMotion
import com.praisetechzw.netindicator.ui.components.DestructiveActionSheet
import com.praisetechzw.netindicator.ui.components.NeumorphicCard
import com.praisetechzw.netindicator.ui.components.NeumorphicIconWell
import com.praisetechzw.netindicator.ui.components.NeumorphicInsetWell
import com.praisetechzw.netindicator.ui.components.NeumorphicSegmentedChip
import com.praisetechzw.netindicator.ui.theme.LocalNeumorphicColors
import com.praisetechzw.netindicator.ui.theme.SignalBad
import com.praisetechzw.netindicator.ui.theme.SignalExcellent
import com.praisetechzw.netindicator.ui.theme.SignalFair
import com.praisetechzw.netindicator.ui.theme.SignalGood
import com.praisetechzw.netindicator.ui.theme.SignalPoor
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle
import com.praisetechzw.netindicator.utils.FormatUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    listState: LazyListState = rememberLazyListState(),
    onNavigateBack: () -> Unit = {},
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val allEvents by viewModel.events.collectAsStateWithLifecycle()
    val filteredEvents by viewModel.filteredEvents.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val reducedMotion = rememberReducedMotion()

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val formatter = remember { SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault()) }
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val neu = LocalNeumorphicColors.current

    var showOverflowMenu by remember { mutableStateOf(false) }
    var showClearActionSheet by remember { mutableStateOf(false) }

    FocusModeScaffold(
        title = "Event Log",
        onNavigateBack = onNavigateBack,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = navBarBottom + 8.dp)
            )
        },
        actions = {
            Box {
                IconButton(
                    onClick = { showOverflowMenu = true },
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("history_overflow_button")
                ) {
                    NeumorphicIconWell(
                        icon = Icons.Default.MoreVert,
                        tint = MaterialTheme.colorScheme.onSurface,
                        size = 40.dp,
                        iconSize = 20.dp,
                        contentDescription = "More event log options"
                    )
                }

                DropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false },
                    modifier = Modifier.testTag("history_overflow_menu")
                ) {
                    EventTypeFilter.entries.forEach { filter ->
                        DropdownMenuItem(
                            text = { Text("Filter: ${filter.label}") },
                            trailingIcon = if (selectedFilter == filter) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                viewModel.setFilter(filter)
                                showOverflowMenu = false
                            }
                        )
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Clear Event Log",
                                color = if (allEvents.isNotEmpty()) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                }
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = if (allEvents.isNotEmpty()) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                }
                            )
                        },
                        enabled = allEvents.isNotEmpty(),
                        onClick = {
                            showOverflowMenu = false
                            showClearActionSheet = true
                        }
                    )
                }
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Live Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search SSID, carrier, or network type") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = { viewModel.setSearchQuery("") },
                            modifier = Modifier.testTag("history_search_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = neu.insetFloor,
                    unfocusedContainerColor = neu.insetFloor,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .semantics {
                        contentDescription = "Search event log"
                    }
                    .testTag("history_search_bar")
            )

            // Quick type filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EventTypeFilter.entries.forEach { filter ->
                    NeumorphicSegmentedChip(
                        label = filter.label,
                        selected = selectedFilter == filter,
                        onClick = { viewModel.setFilter(filter) },
                        modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}")
                    )
                }
            }

            if (filteredEvents.isEmpty()) {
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
                                icon = if (allEvents.isEmpty()) Icons.Default.History else Icons.Default.Search,
                                tint = MaterialTheme.colorScheme.primary,
                                size = 56.dp,
                                iconSize = 26.dp
                            )
                            Text(
                                text = if (allEvents.isEmpty()) "No events recorded yet"
                                else "No matching events",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (allEvents.isEmpty()) {
                                    "Network transitions and latency checks will appear here."
                                } else {
                                    "Try clearing your search or choosing a different filter."
                                },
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
                        top = 10.dp,
                        bottom = navBarBottom + 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredEvents, key = { it.id }) { event ->
                        HistoryEventItem(event, formatter)
                    }
                }
            }
        }
    }

    if (showClearActionSheet) {
        DestructiveActionSheet(
            title = "Clear event log?",
            message = "This removes all recorded network transition events. Your daily Wi-Fi and mobile usage totals will stay intact.",
            destructiveLabel = "Clear Event Log",
            reducedMotion = reducedMotion,
            onConfirm = {
                viewModel.clearEvents()
                scope.launch {
                    snackbarHostState.showSnackbar("Event log cleared")
                }
            },
            onDismiss = { showClearActionSheet = false },
            testTagPrefix = "clear_events_action_sheet"
        )
    }
}

@Composable
private fun HistoryEventItem(event: NetworkEvent, formatter: SimpleDateFormat) {
    val typeIcon = when (event.networkType) {
        NetworkType.WIFI -> Icons.Rounded.Wifi
        NetworkType.MOBILE_5G, NetworkType.MOBILE_4G, NetworkType.MOBILE_3G, NetworkType.MOBILE_2G ->
            Icons.Rounded.SignalCellularAlt
        NetworkType.ETHERNET -> Icons.Rounded.SettingsEthernet
        NetworkType.NONE -> Icons.Rounded.WifiOff
        NetworkType.UNKNOWN -> Icons.Rounded.Public
    }
    val typeTint = if (event.isConnected) MaterialTheme.colorScheme.primary else SignalBad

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeumorphicIconWell(
                        icon = typeIcon,
                        tint = typeTint,
                        size = 36.dp,
                        iconSize = 18.dp,
                        inset = true
                    )
                    NeumorphicInsetWell(
                        cornerRadius = 10.dp,
                        depth = 2.dp,
                        blur = 4.dp,
                        contentPadding = 0.dp
                    ) {
                        Text(
                            text = event.networkType.name.replace("_", " "),
                            style = MaterialTheme.typography.labelSmall,
                            color = typeTint,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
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
                            text = "$dbm dBm",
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
