package com.praisetechzw.netindicator.ui.diagnostics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.praisetechzw.netindicator.engine.NetworkState
import com.praisetechzw.netindicator.navigation.components.FocusModeScaffold
import com.praisetechzw.netindicator.navigation.components.rememberReducedMotion
import com.praisetechzw.netindicator.ui.components.AccordionCard
import com.praisetechzw.netindicator.ui.components.NeumorphicButton
import com.praisetechzw.netindicator.ui.components.NeumorphicCard
import com.praisetechzw.netindicator.ui.components.NeumorphicIconWell
import com.praisetechzw.netindicator.ui.components.NeumorphicInsetWell
import com.praisetechzw.netindicator.ui.components.NeumorphicPulseDot
import com.praisetechzw.netindicator.ui.theme.SignalBad
import com.praisetechzw.netindicator.ui.theme.SignalExcellent
import com.praisetechzw.netindicator.ui.theme.SignalFair

@Composable
fun DiagnosticsScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: DiagnosticsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var expandedKey by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        viewModel.refreshSystemChecks(context)
        onDispose { }
    }

    val issueCount = (if (!state.isNotificationsEnabled) 1 else 0) +
        (if (state.isBatteryOptimized) 1 else 0)

    FocusModeScaffold(
        title = "System Diagnostics",
        onNavigateBack = onNavigateBack
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 8.dp,
                bottom = navBarBottom + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                NeumorphicInsetWell(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = 16.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NeumorphicPulseDot(
                            color = if (issueCount == 0) SignalExcellent else SignalFair,
                            isPulsing = issueCount > 0,
                            reducedMotion = reducedMotion
                        )
                        Column {
                            Text(
                                text = if (issueCount == 0) "All critical checks passed"
                                else "$issueCount issue${if (issueCount > 1) "s" else ""} need attention",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap a permission row to expand guidance and jump to settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { DiagnosticSectionHeader("Critical Permissions") }

            item {
                AccordionCard(
                    title = "Notification Visibility",
                    subtitle = if (state.isNotificationsEnabled) "Foreground Notification Active"
                    else "Blocked: Service cannot show status bar speed",
                    icon = Icons.Default.NotificationsActive,
                    statusColor = if (state.isNotificationsEnabled) SignalExcellent else SignalBad,
                    expanded = expandedKey == "notifications",
                    onToggle = { expandedKey = if (expandedKey == "notifications") null else "notifications" },
                    reducedMotion = reducedMotion,
                    actionButton = {
                        NeumorphicButton(
                            text = "Open Notification Settings",
                            icon = Icons.Default.OpenInNew,
                            accentColor = MaterialTheme.colorScheme.primary,
                            reducedMotion = reducedMotion,
                            onClick = { viewModel.openNotificationSettings(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("diag_open_notifications")
                        )
                    }
                ) {
                    Text(
                        text = "Android requires an ongoing notification to display live download/upload speed in the top status bar and keep background sampling alive.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Enable 'Allow notifications'\n• Keep the speed indicator channel silent if you prefer no chimes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            item {
                AccordionCard(
                    title = "Battery Restrictions",
                    subtitle = if (state.isBatteryOptimized) "Optimized: Android may kill the engine"
                    else "Unrestricted: Deep polling secure",
                    icon = Icons.Default.BatteryAlert,
                    statusColor = if (state.isBatteryOptimized) SignalBad else SignalExcellent,
                    expanded = expandedKey == "battery",
                    onToggle = { expandedKey = if (expandedKey == "battery") null else "battery" },
                    reducedMotion = reducedMotion,
                    actionButton = {
                        NeumorphicButton(
                            text = "Open Battery Settings",
                            icon = Icons.Default.OpenInNew,
                            accentColor = MaterialTheme.colorScheme.primary,
                            reducedMotion = reducedMotion,
                            onClick = { viewModel.openBatteryOptimization(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("diag_open_battery")
                        )
                    }
                ) {
                    Text(
                        text = "When battery optimization is active, Android can freeze background polling a few minutes after your screen turns off.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Choose 'Unrestricted' or 'Don't optimize'\n• NetPulse only polls local TrafficStats counters and uses minimal battery",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (state.autoStartSupported) {
                item {
                    AccordionCard(
                        title = "OEM Auto-Start Lock",
                        subtitle = "Custom OS limits boot connections.",
                        icon = Icons.Default.Security,
                        statusColor = SignalFair,
                        expanded = expandedKey == "autostart",
                        onToggle = { expandedKey = if (expandedKey == "autostart") null else "autostart" },
                        reducedMotion = reducedMotion,
                        actionButton = {
                            NeumorphicButton(
                                text = "Open Auto-Start Settings",
                                icon = Icons.Default.OpenInNew,
                                accentColor = MaterialTheme.colorScheme.primary,
                                reducedMotion = reducedMotion,
                                onClick = { viewModel.openAutoStartSettings(context) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("diag_open_autostart")
                            )
                        }
                    ) {
                        Text(
                            text = "Some device manufacturers block apps from restarting after a reboot unless Auto-Start is explicitly allowed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Toggle NetPulse ON in the OEM Auto-Start manager\n• Lock NetPulse in Recents if the indicator still stops",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item { DiagnosticSectionHeader("Engine Telemetry") }

            item {
                DiagnosticInfoCard(
                    title = "Foreground Engine State",
                    description = if (state.isServiceRunning) "Actively bound to OS limits" else "Engine halted cleanly",
                    icon = Icons.Default.Memory,
                    statusColor = if (state.isServiceRunning) SignalExcellent else SignalFair
                )
            }

            item {
                val activeSensorIcon = when (state.networkState) {
                    NetworkState.WIFI -> Icons.Default.Wifi
                    NetworkState.MOBILE_DATA -> Icons.Default.SignalCellular4Bar
                    NetworkState.VPN -> Icons.Default.VpnLock
                    NetworkState.DISCONNECTED -> Icons.Default.WifiOff
                    NetworkState.UNKNOWN -> Icons.Default.Wifi
                }
                DiagnosticInfoCard(
                    title = "Active Sensor Mode",
                    description = state.networkState.name.replace("_", " "),
                    icon = activeSensorIcon,
                    statusColor = if (state.networkState != NetworkState.DISCONNECTED &&
                        state.networkState != NetworkState.UNKNOWN
                    ) SignalExcellent else SignalBad
                )
            }

            item { DiagnosticSectionHeader("Hardware Bounds") }

            item {
                DiagnosticInfoCard(
                    title = "${state.deviceManufacturer} ${state.deviceModel}",
                    description = "Android Version ${state.androidVersion}",
                    icon = Icons.Default.PhoneAndroid,
                    statusColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DiagnosticSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp, start = 6.dp)
    )
}

@Composable
private fun DiagnosticInfoCard(
    title: String,
    description: String,
    icon: ImageVector,
    statusColor: Color
) {
    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        elevation = 5.dp,
        blur = 10.dp,
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                NeumorphicIconWell(
                    icon = icon,
                    tint = statusColor,
                    size = 46.dp,
                    iconSize = 22.dp,
                    inset = true
                )
                Spacer(Modifier.width(14.dp))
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

            Icon(
                imageVector = if (statusColor == SignalBad) Icons.Default.Error else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
