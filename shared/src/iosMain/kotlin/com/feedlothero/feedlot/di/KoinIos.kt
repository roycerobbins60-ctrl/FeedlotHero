package com.feedlothero.feedlot.di

import app.cash.sqldelight.db.SqlDriver
import com.feedlothero.feedlot.db.DatabaseDriverFactory
import org.koin.dsl.module

fun initKoinIos() = initKoin(
    platformModules = listOf(module {
        single<SqlDriver> { DatabaseDriverFactory().createDriver() }
    })
)
