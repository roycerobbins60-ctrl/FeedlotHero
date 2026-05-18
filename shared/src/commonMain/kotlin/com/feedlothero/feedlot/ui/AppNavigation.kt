package com.feedlothero.feedlot.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import com.feedlothero.feedlot.ui.dashboard.DashboardTab
import com.feedlothero.feedlot.ui.feedcall.FeedCallTab
import com.feedlothero.feedlot.ui.mixing.MixingFeedingTab
import com.feedlothero.feedlot.ui.ration.RationsTab
import com.feedlothero.feedlot.ui.customer.CustomersLotsTab
import com.feedlothero.feedlot.ui.billing.BillingTab
import com.feedlothero.feedlot.ui.vet.TreatmentsTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    TabNavigator(DashboardTab) { tabNavigator ->
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(tabNavigator.current.options.title) }
                )
            },
            bottomBar = {
                NavigationBar {
                    TabNavigationItem(DashboardTab)
                    TabNavigationItem(FeedCallTab)
                    TabNavigationItem(MixingFeedingTab)
                    TabNavigationItem(RationsTab)
                    TabNavigationItem(CustomersLotsTab)
                    TabNavigationItem(BillingTab)
                    TabNavigationItem(TreatmentsTab)
                }
            },
            floatingActionButton = {
                if (tabNavigator.current == FeedCallTab) {
                    ExtendedFloatingActionButton(
                        onClick = { /* Start New Load logic */ },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Start New Load") }
                    )
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                Crossfade(targetState = tabNavigator.current) { tab ->
                    tab.Content()
                }
            }
        }
    }
}

@Composable
private fun RowScope.TabNavigationItem(tab: Tab) {
    val tabNavigator = LocalTabNavigator.current

    NavigationBarItem(
        selected = tabNavigator.current == tab,
        onClick = { tabNavigator.current = tab },
        label = { Text(tab.options.title) },
        icon = { Icon(painter = tab.options.icon!!, contentDescription = tab.options.title) }
    )
}
