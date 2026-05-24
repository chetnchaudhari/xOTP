package org.xotp.authenticator.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Composable
fun InfoContent() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val scroll = rememberScrollState()
        Column(modifier = Modifier.verticalScroll(scroll).padding(bottom = 24.dp)) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 4.dp, end = 16.dp)
            ) {
                Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text("About 2FA", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))

            InfoAccordion(
                icon = Icons.Outlined.Shield,
                title = "What is 2FA?",
            ) {
                Text(
                    "Two-Factor Authentication (2FA) adds a second lock to your accounts. " +
                    "Even if someone steals your password, they cannot sign in without the " +
                    "time-sensitive code from this app.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            InfoAccordion(
                icon = Icons.Outlined.VerifiedUser,
                title = "Why use 2FA?",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoPoint("Security", "If your password leaks, attackers still can't get in without the code.")
                    InfoPoint("Privacy", "Protects personal data, email, banking, and cloud services.")
                    InfoPoint("Convenience", "Codes refresh every 30 seconds — no internet needed.")
                    InfoPoint("Industry Standard", "Google, Microsoft, banks and social platforms all recommend it.")
                }
            }

            InfoAccordion(
                icon = Icons.Outlined.AddCircleOutline,
                title = "How to Add an Account",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "Open the website or app you want to secure.",
                        "Go to Settings → Security → Two-Factor Authentication.",
                        "Choose \"Authenticator App\" as the method.",
                        "Scan the QR Code or manually paste the secret key.",
                        "A 6-digit code will appear — enter it to verify.",
                        "Done! A new code generates every 30 seconds."
                    ).forEachIndexed { i, step ->
                        Row {
                            Text(
                                "${i + 1}. ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(step, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            InfoAccordion(
                icon = Icons.Outlined.Timer,
                title = "TOTP — Time-Based OTP",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "TOTP generates a fresh code every 30 seconds using your secret key " +
                        "combined with the current time. Both your app and the server compute " +
                        "the same code — if they match, you're in.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    InfoChipRow(listOf("Secret Key", "Current Time", "SHA-1 / SHA-256 / SHA-512"))
                    Text(
                        "Used by: Google, GitHub, Twitter, banking apps, and most modern services.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            InfoAccordion(
                icon = Icons.Outlined.Pin,
                title = "HOTP — Counter-Based OTP",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "HOTP generates a code based on a counter that increments each time you " +
                        "request a new code, rather than the current time. The code stays valid " +
                        "until it is used.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    InfoChipRow(listOf("Secret Key", "Counter Value", "SHA-1 / SHA-256 / SHA-512"))
                    Text(
                        "Used by: hardware tokens, offline authentication, enterprise systems.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoPoint(title: String, body: String) {
    Column {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(body, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun InfoChipRow(items: List<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        items.forEach { label ->
            SuggestionChip(
                onClick = {},
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                shape = RoundedCornerShape(8.dp)
            )
        }
    }
}

@Composable
fun InfoAccordion(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        onClick = { expanded = !expanded },
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(14.dp))
                Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Box(modifier = Modifier.padding(start = 56.dp, end = 20.dp, bottom = 16.dp)) {
                    content()
                }
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}
