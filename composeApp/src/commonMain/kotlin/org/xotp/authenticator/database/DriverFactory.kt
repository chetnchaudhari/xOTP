package org.xotp.authenticator.database

import org.xotp.authenticator.database.Database
import app.cash.sqldelight.db.SqlDriver

expect class DriverFactory {
    fun createDriver(): SqlDriver
}

fun createDatabase(driverFactory: DriverFactory): Database {
    val driver = driverFactory.createDriver()
    // val database = Database(driver)

    return Database(driver)
}
