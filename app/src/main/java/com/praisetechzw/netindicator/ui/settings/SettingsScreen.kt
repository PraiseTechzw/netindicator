package com.praisetechzw.netindicator.ui.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.praisetechzw.netindicator.engine.service.NotificationDisplayMode
import com.praisetechzw.netindicator.engine.service.StatusBarIndicatorStyle
import com.praisetechzw.netindicator.navigation.components.CollapsingTabScaffold
import com.praisetechzw.netindicator.navigation.components.LocalFloatingBarBottomPadding
import com.praisetechzw.netindicator.ui.components.DestructiveActionSheet
import com.praisetechzw.netindicator.ui.components.NeumorphicButton
import com.praisetechzw.netindicator.ui.components.NeumorphicCard
import com.praisetechzw.netindicator.ui.components.NeumorphicInsetWell
import com.praisetechzw.netindicator.ui.components.NeumorphicToggle
import com.praisetechzw.netindicator.ui.components.PickerWheelBottomSheet
import com.praisetechzw.netindicator.ui.components.StatusBarDesignerCard
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle
import kotlinx.coroutines.launch

private val POLLING_INTERVAL_PRESETS = listOf(5, 10, 15, 20, 30, 45, 60, 90, 120)
private val RETENTION_DAY_PRESETS = listOf(1, 3, 7, 14, 30, 45, 60, 90)

@Composable
fun SettingsScreen(
    scrollState: ScrollState = rememberScrollState(),
    reducedMotion: Boolean = false,
    onNavigateToDiagnostics: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val bottomPadding = LocalFloatingBarBottomPadding.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showClearActionSheet by remember { mutableStateOf(false) }
    var showPollingPicker by remember { mutableStateOf(false) }
    var showRetentionPicker by remember { mutableStateOf(false) }

    CollapsingTabScaffold(
        title = "Settings",
        subtitle = "Status bar, engine, and appearance",
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = bottomPadding - 8.dp)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SectionHeader("Status Bar Indicator")
            StatusBarDesignerCard(
                selectedStyle = StatusBarIndicatorStyle.fromName(settings.statusBarStyle),
                selectedDisplayMode = NotificationDisplayMode.fromName(settings.notificationDisplayMode),
                hideWhenDisconnected = settings.hideWhenDisconnected,
                compactMode = settings.compactNotification,
                reducedMotion = reducedMotion,
                onStyleSelected = { viewModel.setStatusBarStyle(it.name) },
                onDisplayModeSelected = { viewModel.setNotificationDisplayMode(it.name) },
                onHideWhenDisconnectedChanged = { viewModel.setHideWhenDisconnected(it) },
                onCompactModeChanged = { viewModel.setCompactNotification(it) }
            )

            SectionHeader("Battery & Performance")
            NeumorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, contentPadding = 18.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    NeuSettingSwitchRow(
                        title = "Pause When Screen Off",
                        description = "Stops polling & system_server redraws while locked",
                        checked = settings.pauseOnScreenOff,
                        reducedMotion = reducedMotion,
                        onCheckedChange = { viewModel.setPauseOnScreenOff(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Speed Refresh Rate",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Balanced/Eco further lowers CPU & battery usage",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(1000L to "1s Fast", 2000L to "2s Eco", 3000L to "3s Ultra").forEach { (ms, label) ->
                                com.praisetechzw.netindicator.ui.components.NeumorphicSegmentedChip(
                                    label = label,
                                    selected = settings.refreshIntervalMs == ms,
                                    onClick = { viewModel.setRefreshIntervalMs(ms) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("refresh_rate_${ms}ms")
                                )
                            }
                        }
                    }
                }
            }

            SectionHeader("Monitoring")
            NeumorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, contentPadding = 18.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    SettingValueSliderRow(
                        title = "Polling Interval",
                        badgeText = "${settings.pollingIntervalSeconds}s",
                        description = "Drag for quick adjust or tap badge for picker wheel",
                        value = settings.pollingIntervalSeconds.toFloat(),
                        onValueChange = { viewModel.setPollingInterval(it.toInt()) },
                        valueRange = 5f..120f,
                        onBadgeClick = { showPollingPicker = true },
                        sliderTag = "polling_interval_slider",
                        badgeTag = "polling_interval_picker_button"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    SettingValueSliderRow(
                        title = "Data Retention",
                        badgeText = "${settings.retentionDays}d",
                        description = "Drag for quick adjust or tap badge for picker wheel",
                        value = settings.retentionDays.toFloat(),
                        onValueChange = { viewModel.setRetentionDays(it.toInt()) },
                        valueRange = 1f..90f,
                        onBadgeClick = { showRetentionPicker = true },
                        sliderTag = "retention_days_slider",
                        badgeTag = "retention_days_picker_button"
                    )
                }
            }

            SectionHeader("Preferences")
            NeumorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, contentPadding = 18.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    NeuSettingSwitchRow(
                        title = "Dark Theme",
                        description = "Switch to machined slate neumorphism",
                        checked = settings.darkTheme,
                        reducedMotion = reducedMotion,
                        onCheckedChange = { viewModel.setDarkTheme(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    NeuSettingSwitchRow(
                        title = "Dynamic Colors",
                        description = "Harmonize accents from wallpaper (Android 12+)",
                        checked = settings.dynamicColors,
                        reducedMotion = reducedMotion,
                        onCheckedChange = { viewModel.setDynamicColors(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    NeuSettingSwitchRow(
                        title = "Foreground Notifications",
                        description = "Show persistent notification while monitoring",
                        checked = settings.showNotifications,
                        reducedMotion = reducedMotion,
                        onCheckedChange = { viewModel.setShowNotifications(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    NeuSettingSwitchRow(
                        title = "Start on Boot",
                        description = "Launch background service when device restarts",
                        checked = settings.startOnBoot,
                        reducedMotion = reducedMotion,
                        onCheckedChange = { viewModel.setStartOnBoot(it) }
                    )
                }
            }

            SectionHeader("System")
            NeumorphicButton(
                text = "System Diagnostics",
                icon = Icons.Default.Build,
                accentColor = MaterialTheme.colorScheme.primary,
                reducedMotion = reducedMotion,
                onClick = onNavigateToDiagnostics,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_diagnostics_button")
            )

            SectionHeader("Data Management")
            NeumorphicButton(
                text = "Clear All Historical Data",
                icon = Icons.Default.DeleteOutline,
                accentColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.error,
                reducedMotion = reducedMotion,
                onClick = { showClearActionSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clear_all_data_button")
            )
        }
    }

    if (showClearActionSheet) {
        DestructiveActionSheet(
            title = "Clear all historical data?",
            message = "This permanently removes recorded daily usage totals and network event history from this device.",
            destructiveLabel = "Clear All Data",
            reducedMotion = reducedMotion,
            onConfirm = {
                viewModel.clearAllData()
                scope.launch {
                    snackbarHostState.showSnackbar("Historical data cleared")
                }
            },
            onDismiss = { showClearActionSheet = false },
            testTagPrefix = "clear_all_action_sheet"
        )
    }

    if (showPollingPicker) {
        PickerWheelBottomSheet(
            title = "Polling Interval",
            subtitle = "Choose how often NetPulse samples network status",
            values = POLLING_INTERVAL_PRESETS,
            selectedValue = settings.pollingIntervalSeconds,
            formatValue = { "${it}s" },
            reducedMotion = reducedMotion,
            onValueConfirmed = { viewModel.setPollingInterval(it) },
            onDismiss = { showPollingPicker = false },
            testTagPrefix = "polling_picker"
        )
    }

    if (showRetentionPicker) {
        PickerWheelBottomSheet(
            title = "Data Retention",
            subtitle = "Choose how many days of local history to keep",
            values = RETENTION_DAY_PRESETS,
            selectedValue = settings.retentionDays,
            formatValue = { if (it == 1) "1 day" else "$it days" },
            reducedMotion = reducedMotion,
            onValueConfirmed = { viewModel.setRetentionDays(it) },
            onDismiss = { showRetentionPicker = false },
            testTagPrefix = "retention_picker"
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 6.dp)
    )
}

@Composable
private fun NeuSettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    reducedMotion: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        NeumorphicToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            reducedMotion = reducedMotion,
            description = title
        )
    }
}

@Composable
private fun SettingValueSliderRow(
    title: String,
    badgeText: String,
    description: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    onBadgeClick: () -> Unit,
    sliderTag: String,
    badgeTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            NeumorphicInsetWell(
                cornerRadius = 14.dp,
                depth = 2.dp,
                blur = 4.dp,
                contentPadding = 0.dp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button, onClick = onBadgeClick)
                    .semantics {
                        contentDescription = "$title currently $badgeText. Double tap to open picker wheel."
                    }
                    .testTag(badgeTag)
            ) {
                Text(
                    text = badgeText,
                    style = TelemetrySmallStyle,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
        // Built-in Material 3 Slider guarantees native TalkBack support and exact drag behavior
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .semantics {
                    contentDescription = "$title slider, $badgeText"
                }
                .testTag(sliderTag)
        )
    }
}
