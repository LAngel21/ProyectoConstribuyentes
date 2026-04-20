package com.rfc.manager

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.rfc.manager.app.appModule
import com.rfc.manager.database.DbDriverFactory
import org.koin.core.context.startKoin
import org.koin.dsl.module

fun main() {
    startKoin {
        modules(
            appModule,
            module { single { DbDriverFactory() } }
        )
    }
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "RFC Manager — Gestión de Contribuyentes",
            state = rememberWindowState(width = 1100.dp, height = 750.dp)
        ) {
            App()
        }
    }
}
