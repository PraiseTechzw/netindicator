package com.praisetechzw.netindicator.ui.diagnostics

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.praisetechzw.netindicator.engine.NetworkState
import com.praisetechzw.netindicator.navigation.components.FocusModeScaffold
import com.praisetechzw.netindicator.navigation.components.rememberReducedMotion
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
                                text = "Tap any item below to adjust Android system rules.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { DiagnosticSectionHeader("Critical Permissions") }

            item {
                DiagnosticItemCard(
                    title = "Notification Visibility",
                    description = if (state.isNotificationsEnabled) "Foreground Notification Active"
                    else "Blocked: Service cannot run persistently",
                    icon = Icons.Default.NotificationsActive,
                    statusColor = if (state.isNotificationsEnabled) SignalExcellent else SignalBad,
                    onClick = { viewModel.openNotificationSettings(context) }
                )
            }

            item {
                DiagnosticItemCard(
                    title = "Battery Restrictions",
                    description = if (state.isBatteryOptimized) "Optimized: Android may kill the engine"
                    else "Unrestricted: Deep polling secure",
                    icon = Icons.Default.BatteryAlert,
                    statusColor = if (state.isBatteryOptimized) SignalBad else SignalExcellent,
                    onClick = { viewModel.openBatteryOptimization(context) }
                )
            }

            if (state.autoStartSupported) {
                item {
                    DiagnosticItemCard(
                        title = "OEM Auto-Start Lock",
                        description = "Custom OS limits boot connections.",
                        icon = Icons.Default.Security,
                        statusColor = SignalFair,
                        onClick = { viewModel.openAutoStartSettings(context) }
                    )
                }
            }

            item { DiagnosticSectionHeader("Engine Telemetry") }

            item {
                DiagnosticItemCard(
                    title = "Foreground Thread State",
                    description = if (state.isServiceRunning) "Actively bound to OS limits" else "Engine halted cleanly",
                    icon = Icons.Default.Settings,
                    statusColor = if (state.isServiceRunning) SignalExcellent else SignalFair,
                    onClick = null
                )
            }

            item {
                DiagnosticItemCard(
                    title = "Active Sensor Mode",
                    description = state.networkState.name.replace("_", " "),
                    icon = Icons.Default.Wifi,
                    statusColor = if (state.networkState != NetworkState.DISCONNECTED &&
                        state.networkState != NetworkState.UNKNOWN
                    ) SignalExcellent else SignalBad,
                    onClick = null
                )
            }

            item { DiagnosticSectionHeader("Hardware Bounds") }

            item {
                DiagnosticItemCard(
                    title = "${state.deviceManufacturer} ${state.deviceModel}",
                    description = "Android Version ${state.androidVersion}",
                    icon = Icons.Default.PhoneAndroid,
                    statusColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = null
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
private fun DiagnosticItemCard(
    title: String,
    description: String,
    icon: ImageVector,
    statusColor: Color,
    onClick: (() -> Unit)?
) {
    NeumorphicCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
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

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (statusColor == SignalBad) Icons.Default.Error else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(22.dp)
                )
                if (onClick != null) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
