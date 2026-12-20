package com.praisetechzw.netindicator.ui.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.praisetechzw.netindicator.ui.components.NeumorphicIconWell
import com.praisetechzw.netindicator.ui.components.NeumorphicInsetWell
import com.praisetechzw.netindicator.ui.components.NeumorphicSegmentedChip
import com.praisetechzw.netindicator.ui.components.NeumorphicToggle
import com.praisetechzw.netindicator.ui.components.PickerWheelBottomSheet
import com.praisetechzw.netindicator.ui.components.StatusBarDesignerCard
import com.praisetechzw.netindicator.ui.theme.SignalExcellent
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle
import kotlinx.coroutines.launch

private val POLLING_INTERVAL_PRESETS = listOf(5, 10, 15, 20, 30, 45, 60, 90, 120)
private val RETENTION_DAY_PRESETS = listOf(1, 3, 7, 14, 30, 45, 60, 90)

@Composable
fun SettingsScreen(
    scrollState: ScrollState = rememberScrollState(),
    reducedMotion: Boolean = false,
    onNavigateToDiagnostics: () -> Unit = {},
    onNavigateToHelp: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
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
                        description = "Stops polling & redraws while locked",
                        icon = Icons.Rounded.BatterySaver,
                        iconTint = SignalExcellent,
                        checked = settings.pauseOnScreenOff,
                        reducedMotion = reducedMotion,
                        onCheckedChange = { viewModel.setPauseOnScreenOff(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NeumorphicIconWell(
                                icon = Icons.Rounded.Speed,
                                tint = MaterialTheme.colorScheme.primary,
                                size = 40.dp,
                                iconSize = 20.dp,
                                inset = true
                            )
                            Column {
                                Text(
                                    text = "Speed Refresh Rate",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Eco lowers CPU & battery usage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(1000L to "1s Fast", 2000L to "2s Eco", 3000L to "3s Ultra").forEach { (ms, label) ->
                                NeumorphicSegmentedChip(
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
                        description = "Drag or tap badge for picker wheel",
                        icon = Icons.Rounded.Timer,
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
                        description = "Drag or tap badge for picker wheel",
                        icon = Icons.Rounded.AutoDelete,
                        value = settings.retentionDays.toFloat(),
                        onValueChange = { viewModel.setRetentionDays(it.toInt()) },
                        valueRange = 1f..90f,
                        onBadgeClick = { showRetentionPicker = true },
                        sliderTag = "retention_days_slider",
                        badgeTag = "retention_days_picker_button"
                    )
                }
            }

            SectionHeader("Appearance & System")
            NeumorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, contentPadding = 18.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    NeuSettingSwitchRow(
                        title = "Dark Theme",
                        description = "Switch to machined slate neumorphism",
                        icon = Icons.Rounded.DarkMode,
                        iconTint = MaterialTheme.colorScheme.primary,
                        checked = settings.darkTheme,
                        reducedMotion = reducedMotion,
                        onCheckedChange = { viewModel.setDarkTheme(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    NeuSettingSwitchRow(
                        title = "Dynamic Colors",
                        description = "Harmonize accents from wallpaper (Android 12+)",
                        icon = Icons.Rounded.Palette,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        checked = settings.dynamicColors,
                        reducedMotion = reducedMotion,
                        onCheckedChange = { viewModel.setDynamicColors(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    NeuSettingSwitchRow(
                        title = "Foreground Notifications",
                        description = "Show live speed in notification & status bar",
                        icon = Icons.Rounded.NotificationsActive,
                        iconTint = MaterialTheme.colorScheme.primary,
                        checked = settings.showNotifications,
                        reducedMotion = reducedMotion,
                        onCheckedChange = { viewModel.setShowNotifications(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    NeuSettingSwitchRow(
                        title = "Start on Boot",
                        description = "Resume monitoring after device restart",
                        icon = Icons.Rounded.RestartAlt,
                        iconTint = SignalExcellent,
                        checked = settings.startOnBoot,
                        reducedMotion = reducedMotion,
                        onCheckedChange = { viewModel.setStartOnBoot(it) }
                    )
                }
            }

            SectionHeader("Support & Info")
            NeumorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, contentPadding = 8.dp) {
                Column {
                    SettingsNavRow(
                        title = "System Diagnostics",
                        subtitle = "Permissions, battery & sensor checks",
                        icon = Icons.Rounded.HealthAndSafety,
                        iconTint = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateToDiagnostics,
                        testTag = "open_diagnostics_button"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                    SettingsNavRow(
                        title = "Help & FAQ",
                        subtitle = "Status bar rules, Eco tips & troubleshooting",
                        icon = Icons.Rounded.HelpOutline,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        onClick = onNavigateToHelp,
                        testTag = "open_help_button"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                    SettingsNavRow(
                        title = "About & Developer",
                        subtitle = "Praise Masunga • WhatsApp +263 78 622 3289",
                        icon = Icons.Rounded.Person,
                        iconTint = SignalExcellent,
                        onClick = onNavigateToAbout,
                        testTag = "open_about_button"
                    )
                }
            }

            SectionHeader("Data Management")
            NeumorphicButton(
                text = "Clear All Historical Data",
                icon = Icons.Rounded.DeleteOutline,
                accentColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.error,
                reducedMotion = reducedMotion,
                onClick = { showClearActionSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clear_all_data_button")
            )

            Text(
                text = "NetPulse v1.1.0 • Developed by Praise Masunga",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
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
private fun SettingsNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            NeumorphicIconWell(
                icon = icon,
                tint = iconTint,
                size = 42.dp,
                iconSize = 20.dp,
                inset = true
            )
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = "Open $title",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun NeuSettingSwitchRow(
    title: String,
    description: String,
    icon: ImageVector,
    iconTint: Color,
    checked: Boolean,
    reducedMotion: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeumorphicIconWell(
                icon = icon,
                tint = iconTint,
                size = 40.dp,
                iconSize = 20.dp,
                inset = true
            )
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
    icon: ImageVector,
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
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeumorphicIconWell(
                    icon = icon,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 40.dp,
                    iconSize = 20.dp,
                    inset = true
                )
                Spacer(Modifier.width(12.dp))
                Column {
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
