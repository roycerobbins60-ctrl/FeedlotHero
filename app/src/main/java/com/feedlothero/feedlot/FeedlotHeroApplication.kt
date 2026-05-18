package com.feedlothero.feedlot

import android.app.Application
import com.feedlothero.feedlot.di.initKoin
import com.feedlothero.feedlot.db.DatabaseDriverFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

class FeedlotHeroApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(
            platformModules = listOf(module {
                single<app.cash.sqldelight.db.SqlDriver> { DatabaseDriverFactory(this@FeedlotHeroApplication).createDriver() }
            })
        ) {
            androidContext(this@FeedlotHeroApplication)
        }
    }
}
