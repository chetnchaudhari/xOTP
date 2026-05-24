package org.xotp.authenticator.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import org.xotp.authenticator.database.Database
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

actual class DriverFactory {
    actual fun createDriver(): SqlDriver {
        val appDir = Paths.get(System.getProperty("user.home"), ".xotp")
        Files.createDirectories(appDir)
        val dbFilePath: Path = appDir.resolve("authenticator.db")
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:$dbFilePath")

        val currentVersion = driver.executeQuery(
            identifier = null,
            sql = "PRAGMA user_version;",
            mapper = { cursor ->
                val version = if (cursor.next().value) cursor.getLong(0) ?: 0L else 0L
                QueryResult.Value(version)
            },
            parameters = 0
        ).value

        val targetVersion = Database.Schema.version
        if (currentVersion == 0L) {
            Database.Schema.create(driver)
            driver.execute(
                identifier = null,
                sql = "PRAGMA user_version = $targetVersion;",
                parameters = 0
            )
        } else if (currentVersion < targetVersion) {
            Database.Schema.migrate(driver, currentVersion, targetVersion)
            driver.execute(
                identifier = null,
                sql = "PRAGMA user_version = $targetVersion;",
                parameters = 0
            )
        }

        return driver
    }
}
