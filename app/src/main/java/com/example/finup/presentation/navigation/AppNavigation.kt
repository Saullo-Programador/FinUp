package com.example.finup.presentation.navigation

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
import com.example.finup.presentation.statistics.StatisticsRoute
import com.example.finup.presentation.accountdetail.AccountDetailRoute
import com.example.finup.presentation.categoryexpenses.CategoryExpensesRoute
import com.example.finup.presentation.monthlybudget.MonthlyBudgetRoute

object Routes {
    const val SPLASH = "splash"
    const val SIGN_IN = "sign_in"
    const val SIGN_UP = "sign_up"
    const val FORGOT_PASSWORD = "forgot_password"
    const val HOME = "home"
    const val STATISTICS = "statistics"
    const val NEW_TRANSACTION = "new_transaction"
    const val EDIT_TRANSACTION = "edit_transaction/{transactionId}"
    const val NOTIFICATIONS = "notifications"
    const val BANKS = "banks"
    const val STATEMENT = "statement"
    const val GOALS = "goals"
    const val NEW_GOAL = "new_goal"
    const val SETTINGS = "settings"
    const val PROFILE = "profile"
    const val ACCOUNT_DETAIL = "account_detail/{bankName}"
    const val CATEGORY_EXPENSES = "category_expenses"
    const val MONTHLY_BUDGET = "monthly_budget"
}

/** Codifica o id da transação porque ele pode conter caracteres como `|` e `:`. */
fun editTransactionRoute(transactionId: String): String =
    Routes.EDIT_TRANSACTION.replace("{transactionId}", Uri.encode(transactionId))

fun accountDetailRoute(bankName: String): String =
    Routes.ACCOUNT_DETAIL.replace("{bankName}", Uri.encode(bankName))

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSetTheme: (Boolean) -> Unit,
    onSetThemePreference: (Boolean?) -> Unit = { value -> value?.let(onSetTheme) },
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = {
            fadeIn(animationSpec = tween(220)) + slideInHorizontally(tween(220)) { it / 18 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(220))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(180)) + slideOutHorizontally(tween(220)) { it / 18 }
        },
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
                onOpenStats = { navController.navigateTab(Routes.STATISTICS) },
                onOpenGoals = { navController.navigateTab(Routes.GOALS) },
                onOpenSettings = { navController.navigateTab(Routes.SETTINGS) },
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onOpenBanks = { navController.navigate(Routes.BANKS) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onEditTransaction = { id -> navController.navigate(editTransactionRoute(id)) },
            )
        }

        composable(Routes.STATISTICS) {
            StatisticsRoute(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onAddTransaction = { navController.navigate(Routes.NEW_TRANSACTION) },
                onNavigateHome = { navController.navigateHome() },
                onNavigateGoals = { navController.navigateTab(Routes.GOALS) },
                onNavigateSettings = { navController.navigateTab(Routes.SETTINGS) },
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onOpenStatement = { navController.navigate(Routes.STATEMENT) },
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
                onBack = { navController.popBackStack() },
                onOpenBanks = { navController.navigate(Routes.BANKS) },
                onOpenStatement = { navController.navigate(Routes.STATEMENT) }
            )
        }

        composable(Routes.BANKS) {
            BanksScreen(
                onBack = { navController.popBackStack() },
                onAccountClick = { bankName -> navController.navigate(accountDetailRoute(bankName)) },
            )
        }

        composable(
            route = Routes.ACCOUNT_DETAIL,
            arguments = listOf(navArgument("bankName") { type = NavType.StringType }),
        ) { backStackEntry ->
            AccountDetailRoute(
                onBack = { navController.popBackStack() },
                onEditTransaction = { id -> navController.navigate(editTransactionRoute(id)) },
            )
        }

        composable(Routes.STATEMENT) {
            StatementScreen(
                onBack = { navController.popBackStack() },
                onEditTransaction = { id -> navController.navigate(editTransactionRoute(id)) },
                onAddTransaction = { navController.navigate(Routes.NEW_TRANSACTION) },
                onNavigateHome = { navController.navigateHome() },
                onNavigateStats = { navController.navigateTab(Routes.STATISTICS) },
                onNavigateGoals = { navController.navigateTab(Routes.GOALS) },
                onNavigateSettings = { navController.navigateTab(Routes.SETTINGS) },
            )
        }

        composable(Routes.GOALS) {
            GoalsRoute(
                onAddTransaction = { navController.navigate(Routes.NEW_TRANSACTION) },
                onNewGoal = { navController.navigate(Routes.NEW_GOAL) },
                onNavigateHome = { navController.navigateHome() },
                onNavigateStats = { navController.navigateTab(Routes.STATISTICS) },
                onNavigateSettings = { navController.navigateTab(Routes.SETTINGS) },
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
                onThemePreferenceChange = onSetThemePreference,
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenBanks = { navController.navigate(Routes.BANKS) },
                onOpenStatement = { navController.navigate(Routes.STATEMENT) },
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onOpenCategoryExpenses = { navController.navigate(Routes.CATEGORY_EXPENSES) },
                onOpenMonthlyBudget = { navController.navigate(Routes.MONTHLY_BUDGET) },
                onAddTransaction = { navController.navigate(Routes.NEW_TRANSACTION) },
                onNavigateHome = { navController.navigateHome() },
                onNavigateStats = { navController.navigateTab(Routes.STATISTICS) },
                onNavigateGoals = { navController.navigateTab(Routes.GOALS) },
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

        composable(Routes.CATEGORY_EXPENSES) {
            CategoryExpensesRoute(onBack = { navController.popBackStack() })
        }

        composable(Routes.MONTHLY_BUDGET) {
            MonthlyBudgetRoute(onBack = { navController.popBackStack() })
        }
    }
}

private fun NavHostController.navigateHome() {
    navigate(Routes.HOME) {
        popUpTo(Routes.HOME) { inclusive = false }
        launchSingleTop = true
    }
}

private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.navigateAndClear(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
