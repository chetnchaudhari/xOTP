package org.xotp.authenticator.settings

import com.russhwolf.settings.Settings

expect class SettingsFactory {
    fun create(name: String): Settings
}
