package org.xotp.authenticator.settings

import com.russhwolf.settings.Settings
import com.russhwolf.settings.PreferencesSettings
import java.util.prefs.Preferences

actual class SettingsFactory {

    actual fun create(name: String): Settings {
        // Use the Preferences API to store settings on desktop (JVM)
        val preferences = Preferences.userRoot().node(name)
        
        // Wrap the preferences in the Settings class
        return PreferencesSettings(preferences)
    }
}

