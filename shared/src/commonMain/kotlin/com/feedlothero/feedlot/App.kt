package com.feedlothero.feedlot

import androidx.compose.runtime.Composable
import com.feedlothero.feedlot.ui.AppNavigation
import com.feedlothero.feedlot.ui.theme.FeedlotHeroTheme
import org.koin.compose.KoinContext

@Composable
fun App() {
    KoinContext {
        FeedlotHeroTheme {
            AppNavigation()
        }
    }
}
