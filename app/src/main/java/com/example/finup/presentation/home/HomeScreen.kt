package com.example.finup.presentation.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.DailyExpense
import com.example.finup.domain.model.HomeSummary
import com.example.finup.domain.model.HomeTransaction
import com.example.finup.domain.model.HomeTransactionCategory
import com.example.finup.presentation.components.FinUpBottomBar
import com.example.finup.presentation.components.FinUpDestination
import com.example.finup.presentation.home.components.BalanceCard
import com.example.finup.presentation.home.components.HomeHeader
import com.example.finup.presentation.home.components.IncomeExpenseRow
import com.example.finup.presentation.home.components.RecentActivitySection
import com.example.finup.presentation.home.components.WeeklyExpensesCard
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

/** Stateful: liga o ViewModel à tela. */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeRoute(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onAddTransaction: () -> Unit,
    onOpenStatement: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        state = state,
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        onToggleBalance = viewModel::toggleBalanceVisibility,
        onMonthClick = { /* TODO: seletor de mês */ },
        onAddTransaction = onAddTransaction,
        onOpenStatement = onOpenStatement,
        onOpenGoals = onOpenGoals,
        onOpenSettings = onOpenSettings,
    )
}

/** Stateless: só recebe estado e eventos, fácil de testar e visualizar. */
@Composable
fun HomeScreen(
    state: HomeUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleBalance: () -> Unit,
    onMonthClick: () -> Unit,
    onAddTransaction: () -> Unit,
    onOpenStatement: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Scaffold(
        modifier = modifier,
        containerColor = colors.background,
        bottomBar = {
            FinUpBottomBar(
                selected = FinUpDestination.HOME,
                onSelect = {
                    when (it) {
                        FinUpDestination.HOME -> Unit
                        FinUpDestination.STATEMENT -> onOpenStatement()
                        FinUpDestination.GOALS -> onOpenGoals()
                        FinUpDestination.PROFILE -> onOpenSettings()
                    }
                },
                onAddClick = onAddTransaction,
            )
        },
    ) { padding ->
        val summary = state.summary

        if (state.isLoading || summary == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.brand)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "header") {
                    HomeHeader(
                        dateLabel = state.dateLabel,
                        monthLabel = state.monthLabel,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onMonthClick = onMonthClick,
                    )
                }
                item(key = "balance") {
                    BalanceCard(
                        balanceCents = summary.balanceCents,
                        variationPercent = summary.balanceVariationPercent,
                        isVisible = state.isBalanceVisible,
                        onToggleVisibility = onToggleBalance,
                    )
                }
                item(key = "income-expense") {
                    IncomeExpenseRow(
                        incomeCents = summary.incomeCents,
                        expenseCents = summary.expenseCents,
                        isVisible = state.isBalanceVisible,
                    )
                }
                item(key = "weekly") {
                    WeeklyExpensesCard(
                        expenses = summary.weeklyExpenses,
                        isVisible = state.isBalanceVisible,
                    )
                }
                item(key = "recent") {
                    RecentActivitySection(
                        transactions = summary.recentTransactions,
                        isVisible = state.isBalanceVisible,
                        onOpenStatement = onOpenStatement,
                    )
                }
            }
        }
    }
}

private val previewState = HomeUiState(
    isLoading = false,
    dateLabel = "QUARTA, 18 DE JUNHO",
    monthLabel = "Junho",
    summary = HomeSummary(
        balanceCents = 1_248_050,
        balanceVariationPercent = 8.2,
        incomeCents = 685_000,
        expenseCents = 342_050,
        weeklyExpenses = listOf(
            DailyExpense("Qui", 11_500),
            DailyExpense("Sex", 34_500),
            DailyExpense("Sáb", 18_800),
            DailyExpense("Dom", 9_200),
            DailyExpense("Seg", 24_800),
            DailyExpense("Ter", 13_980),
            DailyExpense("Qua", 14_200),
        ),
        recentTransactions = listOf(
            HomeTransaction("1", "Mercado Vila", "Hoje · Alimentação", -8_990, HomeTransactionCategory.GROCERIES),
            HomeTransaction("2", "Pix recebido", "Hoje · Transferência", 125_000, HomeTransactionCategory.TRANSFER),
            HomeTransaction("3", "Spotify", "Ontem · Assinatura", -2_190, HomeTransactionCategory.SUBSCRIPTION),
        ),
    ),
)

@Preview(name = "Claro", widthDp = 360, heightDp = 800)
@Composable
private fun HomeLightPreview() {
    FinUpTheme(darkTheme = false) {
        HomeScreen(previewState, false, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Escuro", widthDp = 360, heightDp = 800)
@Composable
private fun HomeDarkPreview() {
    FinUpTheme(darkTheme = true) {
        HomeScreen(previewState, true, {}, {}, {}, {}, {}, {}, {})
    }
}
