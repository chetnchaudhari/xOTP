package org.xotp.authenticator.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.xotp.authenticator.settings.Theme
import org.xotp.authenticator.settings.UserSettings

@Composable
fun SettingsContent(userSettings: UserSettings, onUpdate: () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val scroll = rememberScrollState()
        Column(modifier = Modifier.verticalScroll(scroll).padding(bottom = 24.dp)) {

            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 4.dp, end = 16.dp)
            ) {
                Icon(Icons.Outlined.Settings, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text("Settings", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary)
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))

            // ── Appearance ───────────────────────────────────
            SettingsSectionHeader("Appearance")

            var theme by remember { mutableStateOf(userSettings.theme) }
            var showThemeDialog by remember { mutableStateOf(false) }

            SettingsItem(
                icon = Icons.Outlined.ColorLens,
                title = "Theme",
                subtitle = theme.lowercase().replaceFirstChar { it.uppercase() },
                onClick = { showThemeDialog = true }
            )
            if (showThemeDialog) {
                ThemeSelectionDialog(
                    currentTheme = Theme.valueOf(theme),
                    onThemeChange = { newTheme ->
                        userSettings.theme = newTheme.name
                        theme = newTheme.name
                        onUpdate()
                    },
                    onDismiss = { showThemeDialog = false }
                )
            }

            var settingsOnRight by remember { mutableStateOf(userSettings.settingsDrawerOnRight) }
            SettingsToggleItem(
                icon = Icons.Outlined.SwapHoriz,
                title = "Drawer on Right",
                subtitle = "Show this panel on the right side",
                checked = settingsOnRight,
                onToggle = {
                    userSettings.settingsDrawerOnRight = it
                    settingsOnRight = it
                    onUpdate()
                }
            )

            // ── Display ──────────────────────────────────────
            SettingsSectionHeader("Display")

            var showAccountIcon by remember { mutableStateOf(userSettings.showAccountIcon) }
            SettingsToggleItem(
                icon = Icons.Outlined.AccountCircle,
                title = "Show Account Icon",
                checked = showAccountIcon,
                onToggle = {
                    userSettings.showAccountIcon = it
                    showAccountIcon = it
                    onUpdate()
                }
            )

            var showAccountName by remember { mutableStateOf(userSettings.showAccountName) }
            SettingsToggleItem(
                icon = Icons.Outlined.Badge,
                title = "Show Account Name",
                checked = showAccountName,
                onToggle = {
                    userSettings.showAccountName = it
                    showAccountName = it
                    onUpdate()
                }
            )

            var showNextOtp by remember { mutableStateOf(userSettings.showNextOtp) }
            SettingsToggleItem(
                icon = Icons.Outlined.SkipNext,
                title = "Show Next OTP",
                subtitle = "Preview the upcoming code",
                checked = showNextOtp,
                onToggle = {
                    userSettings.showNextOtp = it
                    showNextOtp = it
                    onUpdate()
                }
            )

            var hideToken by remember { mutableStateOf(userSettings.hideToken) }
            SettingsToggleItem(
                icon = Icons.Outlined.VisibilityOff,
                title = "Hide Tokens",
                subtitle = "Tap a card to reveal its code",
                checked = hideToken,
                onToggle = {
                    userSettings.hideToken = it
                    hideToken = it
                    onUpdate()
                }
            )

            // ── Security ─────────────────────────────────────
            SettingsSectionHeader("Security")

            var lockApp by remember { mutableStateOf(userSettings.lockApp) }
            var showSetPasswordDialog by remember { mutableStateOf(false) }
            var showChangePasswordDialog by remember { mutableStateOf(false) }

            SettingsToggleItem(
                icon = Icons.Outlined.Lock,
                title = "Lock App on Start",
                subtitle = "Require password to open",
                checked = lockApp,
                onToggle = {
                    if (!lockApp) showSetPasswordDialog = true
                    else {
                        userSettings.password = ""
                        userSettings.lockApp = false
                        lockApp = false
                    }
                    onUpdate()
                }
            )

            if (lockApp) {
                SettingsItem(
                    icon = Icons.Outlined.Key,
                    title = "Change Password",
                    onClick = { showChangePasswordDialog = true }
                )
            }

            if (showSetPasswordDialog) {
                SetPasswordDialog(
                    onConfirm = {
                        userSettings.lockApp = true
                        userSettings.password = it
                        lockApp = true
                        onUpdate()
                        showSetPasswordDialog = false
                    },
                    onDismiss = { showSetPasswordDialog = false }
                )
            }
            if (showChangePasswordDialog) {
                ChangePasswordDialog(
                    currentPassword = userSettings.password,
                    onConfirm = {
                        userSettings.password = it
                        onUpdate()
                        showChangePasswordDialog = false
                    },
                    onDismiss = { showChangePasswordDialog = false }
                )
            }
        }
    }
}

// ── Sub-components ────────────────────────────────────────────────────────────

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 4.dp)
    )
}

@Composable
fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                if (subtitle != null)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun SettingsToggleItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Surface(
        onClick = { onToggle(!checked) },
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                if (subtitle != null)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onToggle)
        }
    }
}

// ── Dialogs ───────────────────────────────────────────────────────────────────

@Composable
fun ThemeSelectionDialog(currentTheme: Theme, onThemeChange: (Theme) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Choose Theme") },
        text = {
            Column {
                Theme.values().forEach { t ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(selected = currentTheme == t, onClick = { onThemeChange(t); onDismiss() })
                        Spacer(Modifier.width(8.dp))
                        Text(t.name.lowercase().replaceFirstChar { it.uppercase() })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun SetPasswordDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var pw by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Set Password") },
        text = {
            OutlinedTextField(
                value = pw, onValueChange = { pw = it },
                label = { Text("New Password") }, singleLine = true,
                visualTransformation = if (!visible) PasswordVisualTransformation() else VisualTransformation.None,
                trailingIcon = {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null)
                    }
                },
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { Button(onClick = { onConfirm(pw) }, enabled = pw.isNotBlank()) { Text("Set Password") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ChangePasswordDialog(currentPassword: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var oldPw by remember { mutableStateOf("") }
    var newPw by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showOld by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Change Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = oldPw, onValueChange = { oldPw = it; error = null },
                    label = { Text("Current Password") }, singleLine = true,
                    visualTransformation = if (!showOld) PasswordVisualTransformation() else VisualTransformation.None,
                    trailingIcon = { IconButton(onClick = { showOld = !showOld }) {
                        Icon(if (showOld) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null)
                    }},
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPw, onValueChange = { newPw = it },
                    label = { Text("New Password") }, singleLine = true,
                    visualTransformation = if (!showNew) PasswordVisualTransformation() else VisualTransformation.None,
                    trailingIcon = { IconButton(onClick = { showNew = !showNew }) {
                        Icon(if (showNew) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null)
                    }},
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (oldPw == currentPassword) onConfirm(newPw) else error = "Current password is incorrect"
                },
                enabled = oldPw.isNotBlank() && newPw.isNotBlank()
            ) { Text("Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
