package com.example.finup.presentation.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.finup.presentation.banks.BanksScreen
import com.example.finup.presentation.home.HomeRoute
import com.example.finup.presentation.newtransaction.NewTransactionRoute
import com.example.finup.presentation.notifications.NotificationsScreen
import com.example.finup.presentation.statement.StatementScreen

object Routes {
    const val HOME = "home"
    const val NEW_TRANSACTION = "new_transaction"
    const val NOTIFICATIONS = "notifications"
    const val BANKS = "banks"
    const val STATEMENT = "statement"
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeRoute(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onAddTransaction = { navController.navigate(Routes.NEW_TRANSACTION) },
                onOpenStatement = { navController.navigate(Routes.STATEMENT) },
                onOpenSettings = { navController.navigate(Routes.NOTIFICATIONS) },
            )
        }

        composable(Routes.NEW_TRANSACTION) {
            NewTransactionRoute(
                onClose = { navController.popBackStack() }
            )
        }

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

