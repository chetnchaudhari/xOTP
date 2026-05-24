package org.xotp.authenticator.settings

import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings

actual class SettingsFactory(private val context: Context) {
    actual fun create(name: String): Settings {
        return SharedPreferencesSettings.Factory(context).create(name)
    }
}
