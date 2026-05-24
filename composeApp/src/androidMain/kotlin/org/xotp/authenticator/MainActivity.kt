package org.xotp.authenticator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

import org.xotp.authenticator.database.DriverFactory
import org.xotp.authenticator.database.createDatabase

import org.xotp.authenticator.settings.UserSettings
import org.xotp.authenticator.settings.SettingsFactory
import org.xotp.authenticator.settings.createUserSettings

import com.russhwolf.settings.Settings

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val driverFactory = DriverFactory(this)
        val database = createDatabase(driverFactory)

        val factory = SettingsFactory(this)
        val userSettings = createUserSettings(factory, "user_settings_android")

        enableEdgeToEdge()
        setContent {
            App(database, userSettings, userSettings.lockApp)
        }
    }
}

// @Preview
// @Composable
// fun AppAndroidPreview() {
    //     App()
    // }
