package com.feedlothero.feedlot.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(FeedlotHeroDatabase.Schema, "feedlot_hero.db")
    }
}
