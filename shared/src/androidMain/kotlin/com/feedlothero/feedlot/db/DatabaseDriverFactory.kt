package com.feedlothero.feedlot.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

actual class DatabaseDriverFactory actual constructor() {
    private var context: Context? = null

    constructor(context: Context) : this() {
        this.context = context
    }

    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            FeedlotHeroDatabase.Schema,
            context ?: throw IllegalStateException("Context not provided for AndroidSqliteDriver"),
            "feedlot_hero.db"
        )
    }
}
