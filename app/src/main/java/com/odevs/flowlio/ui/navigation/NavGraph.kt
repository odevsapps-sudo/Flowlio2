package com.odevs.flowlio.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.odevs.flowlio.navigation.CategoriesScreen
import com.odevs.flowlio.navigation.LedgerScreen
import com.odevs.flowlio.ui.screens.CalendarScreen
import com.odevs.flowlio.ui.screens.HomeScreen


object FlowlioRoutes {
    const val HOME = "home"
    const val CALENDAR = "calendar"
    const val LEDGER = "ledger"
    const val CATEGORIES = "categories"
}

@Composable
fun FlowlioNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = FlowlioRoutes.HOME
    ) {
        composable(FlowlioRoutes.HOME) {
            HomeScreen(navController = navController)
        }
        composable(FlowlioRoutes.CALENDAR) {
            CalendarScreen()
        }

        composable(FlowlioRoutes.LEDGER) {
            LedgerScreen(navController = navController)
        }

        composable(FlowlioRoutes.CATEGORIES) {
            CategoriesScreen(navController = navController)
        }

    }
}