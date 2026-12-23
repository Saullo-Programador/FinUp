package com.example.finup.presentation.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.AccountSummary
import com.example.finup.domain.model.DailyExpense
import com.example.finup.domain.model.HomeSummary
import com.example.finup.domain.model.HomeTransaction
import com.example.finup.domain.model.HomeTransactionCategory
import com.example.finup.domain.model.MonthlyInsight
import com.example.finup.presentation.components.AccountCard
import com.example.finup.presentation.components.BalanceTitle
import com.example.finup.presentation.components.BudgetCard
import com.example.finup.presentation.components.FinUpBottomBar
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinUpDestination
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.FintrackHomeHeader
import com.example.finup.presentation.components.InsightCard
import com.example.finup.presentation.components.LineChartCard
import com.example.finup.presentation.components.LineChartPoint
import com.example.finup.presentation.components.QuickActionItem
import com.example.finup.presentation.components.QuickActions
import com.example.finup.presentation.components.SegmentedTabs
import com.example.finup.presentation.components.TransactionItem
import com.example.finup.presentation.core.TransactionType as UiTransactionType
import com.example.finup.presentation.core.TransactionUiModel
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl
import com.example.finup.util.toTimePtBr
import kotlin.math.abs

private enum class HomeHistoryTab(val label: String) {
    ALL("Tudo"),
    EXPENSE("Gastos"),
    INCOME("Receitas"),
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeRoute(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onAddTransaction: () -> Unit,
    onOpenStatement: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenBanks: () -> Unit,
    onOpenProfile: () -> Unit,
    onEditTransaction: (String) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        state = state,
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        onToggleBalance = viewModel::toggleBalanceVisibility,
        onAddTransaction = onAddTransaction,
        onOpenStatement = onOpenStatement,
        onOpenStats = onOpenStats,
        onOpenGoals = onOpenGoals,
        onOpenSettings = onOpenSettings,
        onOpenNotifications = onOpenNotifications,
        onOpenBanks = onOpenBanks,
        onOpenProfile = onOpenProfile,
        onEditTransaction = onEditTransaction,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleBalance: () -> Unit,
    onAddTransaction: () -> Unit,
    onOpenStatement: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenBanks: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onEditTransaction: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    var historyTab by rememberSaveable { mutableStateOf(HomeHistoryTab.ALL) }

    Scaffold(
        modifier = modifier,
        containerColor = colors.background,
        bottomBar = {
            FinUpBottomBar(
                selected = FinUpDestination.HOME,
                onSelect = {
                    when (it) {
                        FinUpDestination.HOME -> Unit
                        FinUpDestination.STATS -> onOpenStats()
                        FinUpDestination.GOALS -> onOpenGoals()
                        FinUpDestination.MORE -> onOpenSettings()
                    }
                },
                onAddClick = onAddTransaction,
            )
        },
    ) { padding ->
        val summary = state.summary
        if (state.isLoading || summary == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.primary)
            }
        } else {
            val filteredRecent = remember(summary.recentTransactions, historyTab) {
                summary.recentTransactions.filter {
                    when (historyTab) {
                        HomeHistoryTab.ALL -> true
                        HomeHistoryTab.EXPENSE -> it.amountCents < 0
                        HomeHistoryTab.INCOME -> it.amountCents >= 0
                    }
                }.take(5)
            }

            val chartPoints = remember(summary.weeklyIncome, summary.weeklyExpenses) {
                summary.weeklyExpenses.mapIndexed { idx, expense ->
                    val income = summary.weeklyIncome.getOrNull(idx)?.amountCents ?: 0L
                    LineChartPoint(
                        label = expense.dayLabel,
                        primaryCents = income,
                        secondaryCents = expense.amountCents,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(top = FinUpSpacing.md, bottom = FinUpSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sectionGap),
            ) {
                item(key = "header") {
                    FintrackHomeHeader(
                        userName = state.userName,
                        isDarkTheme = isDarkTheme,
                        hasUnreadNotifications = state.hasUnreadNotifications,
                        onToggleTheme = onToggleTheme,
                        onNotificationsClick = onOpenNotifications,
                        onProfileClick = onOpenProfile,
                        modifier = Modifier.padding(horizontal = FinUpSpacing.screenHorizontal),
                    )
                }

                item(key = "balance") {
                    BalanceTitle(
                        balanceCents = summary.balanceCents,
                        isVisible = state.isBalanceVisible,
                        onToggleVisibility = onToggleBalance,
                        modifier = Modifier.padding(horizontal = FinUpSpacing.screenHorizontal),
                    )
                }

                // InsightCard real baseado nos dados do mês atual vs mês anterior
                summary.monthlyInsight?.let { insight ->
                    item(key = "insight") {
                        val hasPrevious = insight.previousMonthExpenseCents > 0L
                        val changeInt = abs(insight.expenseChangePercent).toInt()
                        val isWarning = hasPrevious && insight.expenseChangePercent > 10.0
                        val title = when {
                            isWarning -> "Atenção aos gastos"
                            insight.savingsRatePercent >= 20 -> "Muito bem!"
                            else -> "Resumo do mês"
                        }
                        val description = when {
                            hasPrevious && insight.expenseChangePercent > 0 ->
                                "Seus gastos subiram $changeInt% em relação ao mês anterior."
                            hasPrevious && insight.expenseChangePercent < 0 ->
                                "Você gastou $changeInt% menos do que no mês anterior."
                            insight.currentMonthIncomeCents > 0 ->
                                "Você poupou ${insight.savingsRatePercent}% das entradas deste mês."
                            else ->
                                "Continue registrando para acompanhar seu comparativo mensal."
                        }
                        InsightCard(
                            title = title,
                            description = description,
                            actionLabel = "Ver estatísticas",
                            progress = (insight.savingsRatePercent / 100f).coerceIn(0f, 1f),
                            ringLabel = "${insight.savingsRatePercent}%",
                            isWarning = isWarning,
                            onActionClick = onOpenStats,
                            modifier = Modifier.padding(horizontal = FinUpSpacing.screenHorizontal),
                        )
                    }
                }

                // Carrossel horizontal de contas (derivado dos bancos reais nas transações)
                if (summary.accounts.isNotEmpty()) {
                    item(key = "accounts") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = FinUpSpacing.screenHorizontal),
                            horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                        ) {
                            items(summary.accounts, key = { it.bankName }) { account ->
                                AccountCard(
                                    bankName = account.bankName,
                                    balanceCents = account.balanceCents,
                                    isVisible = state.isBalanceVisible,
                                    onClick = onOpenStatement,
                                )
                            }
                        }
                    }
                }

                item(key = "quick-actions") {
                    QuickActions(
                        actions = listOf(
                            QuickActionItem("Extrato", Icons.AutoMirrored.Outlined.ReceiptLong, onOpenStatement),
                            QuickActionItem("Stats", Icons.Outlined.BarChart, onOpenStats),
                            QuickActionItem("Metas", Icons.Outlined.TrackChanges, onOpenGoals),
                            QuickActionItem("Bancos", Icons.Outlined.AccountBalance, onOpenBanks),
                            QuickActionItem("Alertas", Icons.Outlined.Notifications, onOpenNotifications),
                            QuickActionItem("Perfil", Icons.Outlined.Person, onOpenProfile),
                        ),
                        modifier = Modifier.padding(horizontal = FinUpSpacing.screenHorizontal),
                    )
                }

                // Histórico recente com abas e "Ver tudo"
                item(key = "history") {
                    Column(
                        modifier = Modifier.padding(horizontal = FinUpSpacing.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Histórico recente",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Ver tudo",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primary,
                                modifier = Modifier.clickable(onClick = onOpenStatement),
                            )
                        }
                        SegmentedTabs(
                            tabs = HomeHistoryTab.entries,
                            selected = historyTab,
                            label = { it.label },
                            onSelect = { historyTab = it },
                        )
                        if (filteredRecent.isEmpty()) {
                            FinanceEmptyState(
                                title = "Nenhuma movimentação",
                                description = "Registre um lançamento ou ative as notificações bancárias.",
                                actionLabel = "Adicionar",
                                onAction = onAddTransaction,
                            )
                        } else {
                            FinUpCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(horizontal = FinUpSpacing.cardPadding, vertical = FinUpSpacing.xs),
                                ) {
                                    filteredRecent.forEachIndexed { index, tx ->
                                        TransactionItem(
                                            transaction = TransactionUiModel(
                                                id = tx.id,
                                                description = tx.title,
                                                category = tx.subtitle,
                                                amount = abs(tx.amountCents) / 100.0,
                                                date = if (tx.timestamp > 0L) tx.timestamp.toTimePtBr() else "",
                                                type = if (tx.amountCents >= 0) UiTransactionType.INCOME else UiTransactionType.EXPENSE,
                                            ),
                                            onClick = { onEditTransaction(tx.id) },
                                        )
                                        if (index < filteredRecent.lastIndex) {
                                            HorizontalDivider(color = colors.surfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // BudgetCard (mapeado para Metas reais do usuário)
                item(key = "goals-summary") {
                    val savedText = if (state.isBalanceVisible) state.totalGoalSavedCents.toBrl() else "R$ ••••"
                    val targetText = if (state.isBalanceVisible) state.totalGoalTargetCents.toBrl() else "R$ ••••"
                    val subtitle = when (state.activeGoalsCount) {
                        0 -> "Crie sua primeira meta financeira"
                        1 -> "1 meta ativa"
                        else -> "${state.activeGoalsCount} metas ativas"
                    }
                    BudgetCard(
                        title = "Metas",
                        savedLabel = if (state.activeGoalsCount > 0) "$savedText / $targetText" else "Nenhuma meta ainda",
                        subtitle = subtitle,
                        progress = state.goalProgress,
                        ringLabel = "${state.goalPercent}%",
                        onSeeAllClick = onOpenGoals,
                        modifier = Modifier.padding(horizontal = FinUpSpacing.screenHorizontal),
                    )
                }

                // LineChartCard (Receitas vs Despesas dos últimos 7 dias)
                item(key = "chart") {
                    LineChartCard(
                        points = chartPoints,
                        isVisible = state.isBalanceVisible,
                        title = "Últimos 7 dias",
                        subtitle = state.dateLabel,
                        modifier = Modifier.padding(horizontal = FinUpSpacing.screenHorizontal),
                    )
                }
            }
        }
    }
}

private val previewState = HomeUiState(
    isLoading = false,
    userName = "Mariana Costa",
    hasUnreadNotifications = true,
    totalGoalSavedCents = 250_000L,
    totalGoalTargetCents = 1_000_000L,
    activeGoalsCount = 3,
    dateLabel = "2 jul 2026",
    monthLabel = "Julho",
    summary = HomeSummary(
        balanceCents = 240_845,
        balanceVariationPercent = 12.4,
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
        weeklyIncome = listOf(
            DailyExpense("Qui", 0),
            DailyExpense("Sex", 120_000),
            DailyExpense("Sáb", 0),
            DailyExpense("Dom", 0),
            DailyExpense("Seg", 50_000),
            DailyExpense("Ter", 0),
            DailyExpense("Qua", 85_000),
        ),
        accounts = listOf(
            AccountSummary("Nubank", 145_000, 8),
            AccountSummary("Inter", 68_450, 4),
            AccountSummary("Itaú", 27_395, 2),
        ),
        monthlyInsight = MonthlyInsight(
            currentMonthExpenseCents = 342_050,
            previousMonthExpenseCents = 390_000,
            currentMonthIncomeCents = 685_000,
            expenseChangePercent = -12.3,
            savingsRatePercent = 50,
        ),
        recentTransactions = listOf(
            HomeTransaction("1", "Mercado Vila", "Nubank · Alimentação", -8_990, HomeTransactionCategory.GROCERIES),
            HomeTransaction("2", "Pix recebido", "Inter · Transferência", 125_000, HomeTransactionCategory.TRANSFER),
            HomeTransaction("3", "Spotify", "Nubank · Assinatura", -2_190, HomeTransactionCategory.SUBSCRIPTION),
        ),
    ),
)

@Preview(name = "Home Escuro", widthDp = 375, heightDp = 812)
@Composable
private fun HomeDarkPreview() {
    FinUpTheme(darkTheme = true) {
        HomeScreen(previewState, true, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Home Claro", widthDp = 375, heightDp = 812)
@Composable
private fun HomeLightPreview() {
    FinUpTheme(darkTheme = false) {
        HomeScreen(previewState, false, {}, {}, {}, {}, {}, {}, {})
    }
}
