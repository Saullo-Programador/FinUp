package com.example.finup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.finup.presentation.banks.BanksScreen
import com.example.finup.presentation.notifications.NotificationsScreen
import com.example.finup.presentation.statement.StatementScreen

object Routes {
    const val NOTIFICATIONS = "notifications"
    const val BANKS = "banks"
    const val STATEMENT = "statement"
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.NOTIFICATIONS
    ) {
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                onOpenBanks = { navController.navigate(Routes.BANKS) },
                onOpenStatement = { navController.navigate(Routes.STATEMENT) }
            )
        }

        composable(Routes.BANKS) {
            BanksScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.STATEMENT) {
            StatementScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
