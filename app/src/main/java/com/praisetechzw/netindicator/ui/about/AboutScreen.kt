package com.praisetechzw.netindicator.ui.about

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.praisetechzw.netindicator.navigation.components.FocusModeScaffold
import com.praisetechzw.netindicator.navigation.components.rememberReducedMotion
import com.praisetechzw.netindicator.ui.components.NeumorphicButton
import com.praisetechzw.netindicator.ui.components.NeumorphicCard
import com.praisetechzw.netindicator.ui.components.NeumorphicIconWell
import com.praisetechzw.netindicator.ui.components.NeumorphicInsetWell
import com.praisetechzw.netindicator.ui.theme.SignalExcellent
import com.praisetechzw.netindicator.ui.theme.TelemetrySmallStyle
import kotlinx.coroutines.launch

private const val DEVELOPER_NAME = "Praise Masunga"
private const val DEVELOPER_WHATSAPP_DISPLAY = "+263 78 622 3289"
private const val DEVELOPER_WHATSAPP_URL = "https://wa.me/263786223289"
private const val GITHUB_REPO_URL = "https://github.com/PraiseTechzw/netindicator"

@Composable
fun AboutScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    FocusModeScaffold(
        title = "About & Developer",
        onNavigateBack = onNavigateBack,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = navBarBottom + 8.dp)
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 8.dp,
                bottom = navBarBottom + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // App identity card
            item {
                NeumorphicCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    contentPadding = 24.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeumorphicIconWell(
                            icon = Icons.Rounded.Speed,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 68.dp,
                            iconSize = 34.dp,
                            contentDescription = "NetPulse logo"
                        )
                        Text(
                            text = "NetPulse",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        NeumorphicInsetWell(
                            cornerRadius = 12.dp,
                            depth = 2.dp,
                            blur = 4.dp,
                            contentPadding = 0.dp
                        ) {
                            Text(
                                text = "Version 1.1.0 • Ad-Free",
                                style = TelemetrySmallStyle,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            text = "Lightweight, privacy-first real-time network speed monitor with customizable status bar indicators.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Developer profile card
            item {
                Text(
                    text = "DEVELOPER",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }

            item {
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
                                icon = Icons.Rounded.Person,
                                tint = MaterialTheme.colorScheme.secondary,
                                size = 56.dp,
                                iconSize = 28.dp,
                                inset = true,
                                contentDescription = "Developer profile"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = DEVELOPER_NAME,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Creator • PraiseTechzw",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "WhatsApp: $DEVELOPER_WHATSAPP_DISPLAY",
                                    style = TelemetrySmallStyle,
                                    color = SignalExcellent
                                )
                            }
                        }

                        NeumorphicButton(
                            text = "Chat on WhatsApp",
                            icon = Icons.Rounded.Forum,
                            accentColor = SignalExcellent,
                            filledAccent = true,
                            reducedMotion = reducedMotion,
                            onClick = {
                                val opened = openExternalUrl(context, DEVELOPER_WHATSAPP_URL)
                                if (!opened) {
                                    copyToClipboard(context, "Developer WhatsApp", "+263786223289")
                                    scope.launch {
                                        snackbarHostState.showSnackbar("WhatsApp not found — number copied")
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_whatsapp_button")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NeumorphicButton(
                                text = "Copy Number",
                                icon = Icons.Rounded.ContentCopy,
                                accentColor = MaterialTheme.colorScheme.primary,
                                reducedMotion = reducedMotion,
                                onClick = {
                                    copyToClipboard(context, "Developer WhatsApp", "+263786223289")
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Copied $DEVELOPER_WHATSAPP_DISPLAY")
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("about_copy_whatsapp")
                            )
                            NeumorphicButton(
                                text = "GitHub",
                                icon = Icons.Rounded.Code,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                reducedMotion = reducedMotion,
                                onClick = {
                                    openExternalUrl(context, GITHUB_REPO_URL)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("about_github_button")
                            )
                        }
                    }
                }
            }

            // Privacy & Promises card
            item {
                NeumorphicCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = 18.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        NeumorphicIconWell(
                            icon = Icons.Rounded.Shield,
                            tint = SignalExcellent,
                            size = 46.dp,
                            iconSize = 22.dp,
                            inset = true
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "100% Local-First & Private",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Zero ads, zero tracking SDKs, zero pop-ups. Your traffic history and daily usage stay strictly on your device in local storage.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Built with Kotlin, Jetpack Compose, Material 3, Room & Hilt",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun openExternalUrl(context: Context, url: String): Boolean {
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}
