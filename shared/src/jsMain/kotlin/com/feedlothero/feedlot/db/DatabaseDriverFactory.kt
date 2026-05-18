package com.feedlothero.feedlot.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.worker.WebWorkerDriver
import org.w3c.dom.Worker

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        // Use a Web Worker for stable SQLDelight operations on Web
        return WebWorkerDriver(
            Worker(
                js("""new URL("sqldelight-worker.js", import.meta.url)""")
            )
        )
    }
}
