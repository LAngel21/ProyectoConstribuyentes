package com.rfc.manager.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File

actual class DbDriverFactory {
    actual fun build(): SqlDriver {
        val dir = File(System.getProperty("user.home"), ".rfc_manager")
        dir.mkdirs()
        val dbFile = File(dir, "rfc_manager.db")
        val isNew  = !dbFile.exists()
        val driver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
        if (isNew) {
            RFCDatabase.Schema.create(driver)
        }
        return driver
    }
}