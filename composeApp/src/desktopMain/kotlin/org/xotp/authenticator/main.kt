package org.xotp.authenticator

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.jetbrains.compose.resources.painterResource
import xotp.composeapp.generated.resources.Res
import xotp.composeapp.generated.resources.app_icon

import org.xotp.authenticator.database.DriverFactory
import org.xotp.authenticator.database.createDatabase

import org.xotp.authenticator.settings.UserSettings
import org.xotp.authenticator.settings.SettingsFactory
import org.xotp.authenticator.settings.createUserSettings

import com.russhwolf.settings.Settings

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "xOTP",
        icon = painterResource(Res.drawable.app_icon),
    ) {
        val driverFactory = DriverFactory()
        val database = createDatabase(driverFactory)

        val factory = SettingsFactory()
        val userSettings = createUserSettings(factory, "user_settings_desktop")

        App(database, userSettings, userSettings.lockApp)
    }
}
