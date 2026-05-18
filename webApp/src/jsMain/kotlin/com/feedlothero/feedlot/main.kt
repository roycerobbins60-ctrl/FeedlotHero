package com.feedlothero.feedlot

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.feedlothero.feedlot.di.initKoin
import com.feedlothero.feedlot.db.DatabaseDriverFactory
import kotlinx.browser.document
import org.koin.dsl.module

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin(
        platformModules = listOf(module {
            single<app.cash.sqldelight.db.SqlDriver> { DatabaseDriverFactory().createDriver() }
        })
    )
    
    ComposeViewport(document.body!!) {
        App()
    }
}
