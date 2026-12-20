package com.praisetechzw.netindicator.ui.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.HorizontalDivider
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
import com.praisetechzw.netindicator.navigation.components.CollapsingTabScaffold
import com.praisetechzw.netindicator.navigation.components.LocalFloatingBarBottomPadding
import com.praisetechzw.netindicator.ui.components.NeumorphicButton
import com.praisetechzw.netindicator.ui.components.NeumorphicCard
import com.praisetechzw.netindicator.ui.components.NeumorphicInsetWell
import com.praisetechzw.netindicator.ui.components.NeumorphicSlider
import com.praisetechzw.netindicator.ui.components.NeumorphicToggle
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle

@Composable
fun SettingsScreen(
    scrollState: ScrollState = rememberScrollState(),
    reducedMotion: Boolean = false,
    onNavigateToDiagnostics: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val bottomPadding = LocalFloatingBarBottomPadding.current

    CollapsingTabScaffold(
        title = "Settings",
        subtitle = "Engine tuning and appearance"
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SectionHeader("Monitoring")
            NeumorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, contentPadding = 18.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    NeuSettingSliderRow(
                        title = "Polling Interval",
                        badgeText = "${settings.pollingIntervalSeconds}s",
                        description = "How often the app checks network status",
                        value = settings.pollingIntervalSeconds.toFloat(),
                        onValueChange = { viewModel.setPollingInterval(it.toInt()) },
                        valueRange = 5f..120f
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    NeuSettingSliderRow(
                        title = "Data Retention",
                        badgeText = "${settings.retentionDays}d",
                        description = "How long to keep historical data before pruning",
                        value = settings.retentionDays.toFloat(),
                        onValueChange = { viewModel.setRetentionDays(it.toInt()) },
                        valueRange = 1f..90f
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
                onClick = { viewModel.clearAllData() },
                modifier = Modifier.fillMaxWidth()
            )
        }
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
private fun NeuSettingSliderRow(
    title: String,
    badgeText: String,
    description: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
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
                cornerRadius = 12.dp,
                depth = 2.dp,
                blur = 4.dp,
                contentPadding = 0.dp
            ) {
                Text(
                    text = badgeText,
                    style = TelemetrySmallStyle,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
        NeumorphicSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}
