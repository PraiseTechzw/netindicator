package com.praisetechzw.netindicator.ui.help

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.ViewCompact
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.praisetechzw.netindicator.navigation.components.FocusModeScaffold
import com.praisetechzw.netindicator.navigation.components.rememberReducedMotion
import com.praisetechzw.netindicator.ui.components.AccordionCard
import com.praisetechzw.netindicator.ui.components.NeumorphicButton
import com.praisetechzw.netindicator.ui.theme.SignalExcellent
import com.praisetechzw.netindicator.ui.theme.SignalFair

private data class HelpFaqItem(
    val title: String,
    val subtitle: String,
    val body: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun HelpScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToDiagnostics: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {}
) {
    val reducedMotion = rememberReducedMotion()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var expandedIndex by remember { mutableStateOf<Int?>(0) }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    val faqs = remember(primary, secondary) {
        listOf(
            HelpFaqItem(
                title = "Why is the icon on the left side?",
                subtitle = "Android system placement rule",
                body = "Android places all app notification icons on the left side of the status bar and reserves the right side for OS indicators (Wi-Fi, cellular, battery). No third-party app can move its icon to the right without root or custom ROM support.",
                icon = Icons.Rounded.Speed,
                accent = primary
            ),
            HelpFaqItem(
                title = "Why is there a notification in the shade?",
                subtitle = "Required on Android 8+",
                body = "Android requires a persistent foreground notification while live monitoring runs so the OS doesn't kill the speed indicator. Turn on Compact Mode (enabled by default) to keep it to a single slim, quiet line.",
                icon = Icons.Rounded.ViewCompact,
                accent = secondary
            ),
            HelpFaqItem(
                title = "Stopping battery drain & overheating",
                subtitle = "Eco mode & screen-off pause",
                body = "NetPulse reuses a single drawing buffer, skips redundant updates when speeds don't change, and pauses automatically while your screen is locked. For even lower CPU usage, switch Refresh Rate to 2s Eco or 3s Ultra in Settings.",
                icon = Icons.Rounded.BatterySaver,
                accent = SignalExcellent
            ),
            HelpFaqItem(
                title = "Indicator disappears after a few minutes",
                subtitle = "Battery optimization & Auto-Start",
                body = "Some phones aggressively put background apps into deep sleep. Open System Diagnostics to set battery usage to Unrestricted and enable Auto-Start on devices that require it.",
                icon = Icons.Rounded.NotificationsActive,
                accent = SignalFair
            ),
            HelpFaqItem(
                title = "Hiding speed when offline",
                subtitle = "Clean status bar when disconnected",
                body = "With Hide Speed Offline turned ON, NetPulse switches to a silent minimal channel when you lose Wi-Fi and mobile data—no stuck white box or phantom usage—and instantly restores when you reconnect.",
                icon = Icons.Rounded.WifiOff,
                accent = primary
            ),
            HelpFaqItem(
                title = "Privacy & zero ads guarantee",
                subtitle = "No cloud sync or tracking",
                body = "NetPulse has no ads, no analytics SDKs, and no spam notifications. All usage records and network logs stay strictly on your device.",
                icon = Icons.Rounded.PrivacyTip,
                accent = SignalExcellent
            )
        )
    }

    FocusModeScaffold(
        title = "Help & FAQ",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "COMMON QUESTIONS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }

            itemsIndexed(faqs) { index, faq ->
                AccordionCard(
                    title = faq.title,
                    subtitle = faq.subtitle,
                    icon = faq.icon,
                    statusColor = faq.accent,
                    expanded = expandedIndex == index,
                    onToggle = { expandedIndex = if (expandedIndex == index) null else index },
                    reducedMotion = reducedMotion,
                    actionButton = if (index == 3) {
                        {
                            NeumorphicButton(
                                text = "Open System Diagnostics",
                                icon = Icons.Rounded.BatterySaver,
                                accentColor = MaterialTheme.colorScheme.primary,
                                reducedMotion = reducedMotion,
                                onClick = onNavigateToDiagnostics,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("help_open_diagnostics")
                            )
                        }
                    } else null
                ) {
                    Text(
                        text = faq.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                NeumorphicButton(
                    text = "Contact Developer on WhatsApp",
                    icon = Icons.Rounded.Forum,
                    accentColor = SignalExcellent,
                    filledAccent = true,
                    reducedMotion = reducedMotion,
                    onClick = onNavigateToAbout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .testTag("help_contact_developer")
                )
            }
        }
    }
}
