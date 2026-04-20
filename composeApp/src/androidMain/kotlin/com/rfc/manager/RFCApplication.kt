package com.rfc.manager

import android.app.Application
import com.rfc.manager.app.appModule
import com.rfc.manager.database.DbDriverFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class RFCApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@RFCApplication)
            modules(
                appModule,
                module { single { DbDriverFactory(androidContext()) } }
            )
        }
    }
}
