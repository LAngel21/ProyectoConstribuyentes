package com.rfc.manager.database

import app.cash.sqldelight.db.SqlDriver

expect class DbDriverFactory {
    fun build(): SqlDriver
}
