package org.xotp.authenticator.settings

fun createUserSettings(factory: SettingsFactory, name: String): UserSettings {
    val settings = factory.create(name)
    return UserSettings(settings)
}
