package org.xotp.authenticator.settings

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import com.russhwolf.settings.get

class UserSettings(private val settings: Settings) {

    var hideToken: Boolean
        get() = settings.getBoolean("hideToken", false)
        set(value) { settings["hideToken"] = value }

    var settingsDrawerOnRight: Boolean
        get() = settings.getBoolean("settingsDrawerOnRight", false)
        set(value) { settings["settingsDrawerOnRight"] = value }

    var showAccountIcon: Boolean
        get() = settings.getBoolean("showAccountIcon", true)
        set(value) { settings["showAccountIcon"] = value }

    var showAccountName: Boolean
        get() = settings.getBoolean("showAccountName", true)
        set(value) { settings["showAccountName"] = value }

    var showNextOtp: Boolean
        get() = settings.getBoolean("showNextOtp", false)
        set(value) { settings["showNextOtp"] = value }

    var lockApp: Boolean
        get() = settings.getBoolean("lockApp", false)
        set(value) { settings["lockApp"] = value }

    var password: String
        get() = settings.getString("password", "")
        set(value) { settings["password"] = value }

    var theme: String
        get() = settings.getString("theme", Theme.LIGHT.name)
        set(value) { settings["theme"] = value }
}

enum class Theme {
    LIGHT,
    DARK,
    SYSTEM
}
