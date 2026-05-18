package com.feedlothero.feedlot.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.feedlothero.feedlot.ui.billing.BillingScreen
import com.feedlothero.feedlot.ui.customer.CustomerDetailScreen
import com.feedlothero.feedlot.ui.customer.CustomerListScreen
import com.feedlothero.feedlot.ui.feedcall.DailyFeedCallScreen
import com.feedlothero.feedlot.ui.feedcall.PreMixedLoadsScreen
import com.feedlothero.feedlot.ui.feeding.FeedingScreen
import com.feedlothero.feedlot.ui.lot.LotDetailScreen
import com.feedlothero.feedlot.ui.lot.LotListScreen
import com.feedlothero.feedlot.ui.mixing.MixingScreen
import com.feedlothero.feedlot.ui.pen.FeedHistoryScreen
import com.feedlothero.feedlot.ui.ration.RationCreatorScreen
import com.feedlothero.feedlot.ui.vet.TreatmentScreen
import com.feedlothero.feedlot.ui.vet.VetSupplyScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object FeedCall : Screen("feed_call", "Feed", Icons.Default.Menu)
    object Customers : Screen("customers", "Customers", Icons.Default.Group)
    object Lots : Screen("lots", "Lots", Icons.Default.Group) // Replaced list with group for simplicity
    object Rations : Screen("rations", "Rations", Icons.Default.Restaurant)
    object Vet : Screen("vet", "Vet", Icons.Default.MedicalServices)
    object Billing : Screen("billing", "Billing", Icons.Default.Payments)
    
    object Mixing : Screen("mixing/{loadMixId}", "Mixing") {
        fun createRoute(loadMixId: Long) = "mixing/$loadMixId"
    }
    object Feeding : Screen("feeding/{loadMixId}", "Feeding") {
        fun createRoute(loadMixId: Long) = "feeding/$loadMixId"
    }
    object PreMixed : Screen("pre_mixed", "Pre-Mixed")
    object PenHistory : Screen("pen_history/{penId}", "Pen History") {
        fun createRoute(penId: Long) = "pen_history/$penId"
    }
    object CustomerDetail : Screen("customer_detail/{customerId}", "Customer Detail") {
        fun createRoute(id: Long) = "customer_detail/$id"
    }
    object LotDetail : Screen("lot_detail/{lotId}", "Lot Detail") {
        fun createRoute(id: Long) = "lot_detail/$id"
    }
    object VetSupplies : Screen("vet_supplies", "Vet Inventory")
}

@Composable
fun FeedlotNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.FeedCall.route,
        modifier = modifier
    ) {
        composable(Screen.FeedCall.route) {
            DailyFeedCallScreen(
                onNavigateBack = { /* Exit app? */ },
                onNavigateToMixing = { id -> navController.navigate(Screen.Mixing.createRoute(id)) },
                onNavigateToFeeding = { id -> navController.navigate(Screen.Feeding.createRoute(id)) },
                onNavigateToPreMixed = { navController.navigate(Screen.PreMixed.route) },
                onNavigateToPenHistory = { id -> navController.navigate(Screen.PenHistory.createRoute(id)) }
            )
        }
        
        composable(Screen.Vet.route) {
            TreatmentScreen(
                onNavigateToSupplies = { navController.navigate(Screen.VetSupplies.route) }
            )
        }

        composable(Screen.VetSupplies.route) {
            VetSupplyScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.Mixing.route,
            arguments = listOf(navArgument("loadMixId") { type = NavType.LongType })
        ) {
            MixingScreen(
                onNavigateBack = { navController.popBackStack() },
                onMixingDone = { id -> navController.navigate(Screen.Feeding.createRoute(id)) }
            )
        }

        composable(
            route = Screen.Feeding.route,
            arguments = listOf(navArgument("loadMixId") { type = NavType.LongType })
        ) {
            FeedingScreen(
                onNavigateBack = { navController.popBackStack() },
                onFeedingDone = { navController.navigate(Screen.FeedCall.route) }
            )
        }

        composable(Screen.PreMixed.route) {
            PreMixedLoadsScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.PenHistory.route,
            arguments = listOf(navArgument("penId") { type = NavType.LongType })
        ) {
            FeedHistoryScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Customers.route) {
            CustomerListScreen(
                onCustomerClick = { id -> navController.navigate(Screen.CustomerDetail.createRoute(id)) },
                onAddCustomer = { navController.navigate(Screen.CustomerDetail.createRoute(-1L)) }
            )
        }

        composable(
            route = Screen.CustomerDetail.route,
            arguments = listOf(navArgument("customerId") { type = NavType.LongType })
        ) { backStackEntry ->
            val customerId = backStackEntry.arguments?.getLong("customerId") ?: -1L
            CustomerDetailScreen(
                customerId = customerId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Lots.route) {
            LotListScreen(
                onLotClick = { id -> navController.navigate(Screen.LotDetail.createRoute(id)) },
                onAddLot = { navController.navigate(Screen.LotDetail.createRoute(-1L)) }
            )
        }

        composable(
            route = Screen.LotDetail.route,
            arguments = listOf(navArgument("lotId") { type = NavType.LongType })
        ) { backStackEntry ->
            val lotId = backStackEntry.arguments?.getLong("lotId") ?: -1L
            LotDetailScreen(
                lotId = lotId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Rations.route) {
            RationCreatorScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Billing.route) {
            BillingScreen()
        }
    }
}
