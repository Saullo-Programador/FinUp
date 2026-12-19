package com.example.finup.presentation.navigation

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.finup.presentation.auth.ForgotPasswordRoute
import com.example.finup.presentation.auth.SignInRoute
import com.example.finup.presentation.auth.SignUpRoute
import com.example.finup.presentation.banks.BanksScreen
import com.example.finup.presentation.goals.GoalsRoute
import com.example.finup.presentation.goals.NewGoalRoute
import com.example.finup.presentation.home.HomeRoute
import com.example.finup.presentation.newtransaction.NewTransactionRoute
import com.example.finup.presentation.notifications.NotificationsScreen
import com.example.finup.presentation.profile.ProfileRoute
import com.example.finup.presentation.settings.SettingsRoute
import com.example.finup.presentation.splash.SplashRoute
import com.example.finup.presentation.statement.StatementScreen

object Routes {
    const val SPLASH = "splash"
    const val SIGN_IN = "sign_in"
    const val SIGN_UP = "sign_up"
    const val FORGOT_PASSWORD = "forgot_password"
    const val HOME = "home"
    const val NEW_TRANSACTION = "new_transaction"
    const val EDIT_TRANSACTION = "edit_transaction/{transactionId}"
    const val NOTIFICATIONS = "notifications"
    const val BANKS = "banks"
    const val STATEMENT = "statement"
    const val GOALS = "goals"
    const val NEW_GOAL = "new_goal"
    const val SETTINGS = "settings"
    const val PROFILE = "profile"
}

/** Codifica o id da transação porque ele pode conter caracteres como `|` e `:`. */
fun editTransactionRoute(transactionId: String): String =
    Routes.EDIT_TRANSACTION.replace("{transactionId}", Uri.encode(transactionId))

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSetTheme: (Boolean) -> Unit,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashRoute(
                onGoHome = { navController.navigateAndClear(Routes.HOME) },
                onGoSignIn = { navController.navigateAndClear(Routes.SIGN_IN) },
                onGoSignUp = { navController.navigateAndClear(Routes.SIGN_UP) },
            )
        }

        composable(Routes.SIGN_IN) {
            SignInRoute(
                onSignedIn = { navController.navigateAndClear(Routes.HOME) },
                onGoSignUp = { navController.navigate(Routes.SIGN_UP) },
                onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpRoute(
                onSignedUp = { navController.navigateAndClear(Routes.HOME) },
                onGoSignIn = {
                    navController.popBackStack(Routes.SIGN_IN, inclusive = false)
                        .also { popped -> if (!popped) navController.navigate(Routes.SIGN_IN) }
                },
            )
        }

        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordRoute(
                onRecovered = { navController.navigateAndClear(Routes.HOME) },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.HOME) {
            HomeRoute(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onAddTransaction = { navController.navigate(Routes.NEW_TRANSACTION) },
                onOpenStatement = { navController.navigate(Routes.STATEMENT) },
                onOpenGoals = { navController.navigate(Routes.GOALS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }

        composable(Routes.NEW_TRANSACTION) {
            NewTransactionRoute(
                onClose = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.EDIT_TRANSACTION,
            arguments = listOf(navArgument("transactionId") { type = NavType.StringType }),
        ) { backStackEntry ->
            NewTransactionRoute(
                onClose = { navController.popBackStack() },
                transactionId = backStackEntry.arguments?.getString("transactionId").orEmpty(),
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
                onBack = { navController.popBackStack() },
                onEditTransaction = { id -> navController.navigate(editTransactionRoute(id)) },
            )
        }

        composable(Routes.GOALS) {
            GoalsRoute(
                onAddTransaction = { navController.navigate(Routes.NEW_TRANSACTION) },
                onNewGoal = { navController.navigate(Routes.NEW_GOAL) },
                onNavigateHome = { navController.navigateHome() },
                onNavigateStatement = { navController.navigate(Routes.STATEMENT) },
                onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }

        composable(Routes.NEW_GOAL) {
            NewGoalRoute(
                onClose = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsRoute(
                isDarkTheme = isDarkTheme,
                onDarkThemeChange = onSetTheme,
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onAddTransaction = { navController.navigate(Routes.NEW_TRANSACTION) },
                onNavigateHome = { navController.navigateHome() },
                onNavigateStatement = { navController.navigate(Routes.STATEMENT) },
                onNavigateGoals = { navController.navigate(Routes.GOALS) },
                onBack = { navController.navigateHome() },
                onLogout = { navController.navigateAndClear(Routes.SIGN_IN) },
                onResetData = { navController.navigateAndClear(Routes.SIGN_UP) },
            )
        }

        composable(Routes.PROFILE) {
            ProfileRoute(
                onBack = { navController.popBackStack() },
                onOpenBanks = { navController.navigate(Routes.BANKS) },
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
            )
        }
    }
}

private fun NavHostController.navigateHome() {
    navigate(Routes.HOME) {
        popUpTo(Routes.HOME) { inclusive = false }
        launchSingleTop = true
    }
}

private fun NavHostController.navigateAndClear(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
