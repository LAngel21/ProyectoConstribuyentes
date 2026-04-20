package com.rfc.manager.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

actual class DbDriverFactory(private val context: Context) {
    actual fun build(): SqlDriver =
        AndroidSqliteDriver(RFCDatabase.Schema, context, "rfc_manager.db")
}
