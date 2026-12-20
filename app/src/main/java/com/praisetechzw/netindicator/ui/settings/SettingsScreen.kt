package com.praisetechzw.netindicator.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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

@Composable
fun SettingsScreen(
    scrollState: ScrollState = rememberScrollState(),
    onNavigateToDiagnostics: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val bottomPadding = LocalFloatingBarBottomPadding.current

    CollapsingTabScaffold(
        title = "Settings",
        subtitle = "Monitoring engine and preferences"
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SectionTitle("Monitoring")

            SettingSlider(
                title = "Polling Interval: ${settings.pollingIntervalSeconds}s",
                description = "How often the app checks network status",
                value = settings.pollingIntervalSeconds.toFloat(),
                onValueChange = { viewModel.setPollingInterval(it.toInt()) },
                valueRange = 5f..120f,
                steps = 22
            )

            SettingSlider(
                title = "Data Retention: ${settings.retentionDays} days",
                description = "How long to keep historical data before pruning",
                value = settings.retentionDays.toFloat(),
                onValueChange = { viewModel.setRetentionDays(it.toInt()) },
                valueRange = 1f..90f,
                steps = 88
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            SectionTitle("Preferences")

            SettingSwitch(
                title = "Dark Theme",
                description = "Force dark mode (disables system follow)",
                checked = settings.darkTheme,
                onCheckedChange = { viewModel.setDarkTheme(it) }
            )

            SettingSwitch(
                title = "Dynamic Colors",
                description = "Use Material You colors (Android 12+)",
                checked = settings.dynamicColors,
                onCheckedChange = { viewModel.setDynamicColors(it) }
            )

            SettingSwitch(
                title = "Foreground Notifications",
                description = "Show persistent notification while monitoring",
                checked = settings.showNotifications,
                onCheckedChange = { viewModel.setShowNotifications(it) }
            )

            SettingSwitch(
                title = "Start on Boot",
                description = "Automatically start background service when device boots up",
                checked = settings.startOnBoot,
                onCheckedChange = { viewModel.setStartOnBoot(it) }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            SectionTitle("System")

            Button(
                onClick = { onNavigateToDiagnostics() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_diagnostics_button")
            ) {
                Text(text = "System Diagnostics")
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            SectionTitle("Data Management")

            Button(
                onClick = { viewModel.clearAllData() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Clear All Historical Data")
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun SettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Composable
private fun SettingSlider(
    title: String,
    description: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
