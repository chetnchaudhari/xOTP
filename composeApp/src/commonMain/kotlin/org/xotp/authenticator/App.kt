package org.xotp.authenticator

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*

import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

import org.xotp.authenticator.database.Database
import org.xotp.authenticator.settings.UserSettings
import org.xotp.authenticator.ui.screens.LockScreen
import org.xotp.authenticator.ui.screens.MainAppScreen
import org.xotp.authenticator.ui.theme.AppTheme

@Composable
@Preview
fun App(database: Database, userSettings: UserSettings, lockApp: Boolean) {
    var theme by remember { mutableStateOf(userSettings.theme) }
    AppTheme(theme) {
        var isLocked by remember { mutableStateOf(lockApp && userSettings.password.isNotEmpty()) }

        if (isLocked) {
            LockScreen(userSettings, onUnlock = { isLocked = false })
        } else {
            MainAppScreen(database, userSettings, onThemeChange = { theme = userSettings.theme })
        }
    }
}
