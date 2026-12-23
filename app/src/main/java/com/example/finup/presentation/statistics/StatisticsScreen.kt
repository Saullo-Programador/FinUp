package com.example.finup.presentation.statistics

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.AccountSummary
import com.example.finup.presentation.components.FinUpBottomBar
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinUpDestination
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.FintrackHomeHeader
import com.example.finup.presentation.components.FtIconBox
import com.example.finup.presentation.components.LineChartCard
import com.example.finup.presentation.components.LineChartPoint
import com.example.finup.presentation.components.SearchField
import com.example.finup.presentation.components.SegmentedTabs
import com.example.finup.presentation.components.StatCard
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl

@Composable
fun StatisticsRoute(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onAddTransaction: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateGoals: () -> Unit,
    onNavigateSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenStatement: () -> Unit,
    viewModel: StatisticsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StatisticsScreen(
        state = state,
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        onPeriodSelect = viewModel::selectPeriod,
        onQueryChange = viewModel::updateQuery,
        onAddTransaction = onAddTransaction,
        onNavigateHome = onNavigateHome,
        onNavigateGoals = onNavigateGoals,
        onNavigateSettings = onNavigateSettings,
        onOpenNotifications = onOpenNotifications,
        onOpenStatement = onOpenStatement,
    )
}

@Composable
fun StatisticsScreen(
    state: StatisticsUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onPeriodSelect: (StatsPeriod) -> Unit,
    onQueryChange: (String) -> Unit,
    onAddTransaction: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateGoals: () -> Unit,
    onNavigateSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenStatement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Scaffold(
        modifier = modifier,
        containerColor = colors.background,
        bottomBar = {
            FinUpBottomBar(
                selected = FinUpDestination.STATS,
                onSelect = {
                    when (it) {
                        FinUpDestination.HOME -> onNavigateHome()
                        FinUpDestination.STATS -> Unit
                        FinUpDestination.GOALS -> onNavigateGoals()
                        FinUpDestination.MORE -> onNavigateSettings()
                    }
                },
                onAddClick = onAddTransaction,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = FinUpSpacing.screenHorizontal,
                top = FinUpSpacing.md,
                end = FinUpSpacing.screenHorizontal,
                bottom = FinUpSpacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sectionGap),
        ) {
            item(key = "header") {
                FintrackHomeHeader(
                    userName = state.userName,
                    isDarkTheme = isDarkTheme,
                    hasUnreadNotifications = state.hasUnreadNotifications,
                    onToggleTheme = onToggleTheme,
                    onNotificationsClick = onOpenNotifications,
                )
            }

            item(key = "search") {
                SearchField(
                    query = state.query,
                    onQueryChange = onQueryChange,
                )
            }

            item(key = "tabs") {
                SegmentedTabs(
                    tabs = StatsPeriod.entries,
                    selected = state.selectedPeriod,
                    label = { it.label },
                    onSelect = onPeriodSelect,
                )
            }

            item(key = "chart") {
                LineChartCard(
                    points = state.chartPoints,
                    isVisible = true,
                    title = "Evolução · ${state.selectedPeriod.label}",
                )
            }

            item(key = "stats") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                ) {
                    StatCard(
                        label = "Receitas",
                        valueCents = state.incomeCents,
                        isIncome = true,
                        isVisible = true,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = "Despesas",
                        valueCents = state.expenseCents,
                        isIncome = false,
                        isVisible = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item(key = "balance") {
                FinUpCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(FinUpSpacing.cardPaddingLarge),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Saldo do período", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            Text(
                                text = state.balanceCents.toBrl(),
                                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                color = if (state.balanceCents >= 0) colors.primary else colors.warning,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "Ver extrato",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary,
                            modifier = Modifier.clickable(onClick = onOpenStatement),
                        )
                    }
                }
            }

            item(key = "accounts") {
                Column(verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xs)) {
                    Text(
                        text = "Por conta / banco",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                    )
                    if (state.accounts.isEmpty()) {
                        FinanceEmptyState(
                            title = "Sem movimentações no período",
                            description = "Altere o filtro acima ou registre um novo lançamento.",
                        )
                    } else {
                        FinUpCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(
                                    horizontal = FinUpSpacing.cardPadding,
                                    vertical = FinUpSpacing.xs,
                                ),
                            ) {
                                state.accounts.forEachIndexed { idx, account ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(onClick = onOpenStatement)
                                            .padding(vertical = FinUpSpacing.sm),
                                        horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        FtIconBox(icon = Icons.Outlined.AccountBalance, contentDescription = account.bankName)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = account.bankName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = if (account.transactionCount == 1) "1 lançamento" else "${account.transactionCount} lançamentos",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.textSecondary,
                                            )
                                        }
                                        Text(
                                            text = account.balanceCents.toBrl(),
                                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = if (account.balanceCents >= 0) colors.primary else colors.textPrimary,
                                        )
                                    }
                                    if (idx < state.accounts.lastIndex) {
                                        HorizontalDivider(color = colors.surfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Stats Escuro", widthDp = 375, heightDp = 812)
@Composable
private fun StatsDarkPreview() {
    FinUpTheme(darkTheme = true) {
        StatisticsScreen(
            state = StatisticsUiState(
                isLoading = false,
                userName = "Mariana Costa",
                hasUnreadNotifications = true,
                incomeCents = 685_000,
                expenseCents = 342_050,
                balanceCents = 342_950,
                chartPoints = listOf(
                    LineChartPoint("S1", 120_000, 80_000),
                    LineChartPoint("S2", 210_000, 95_000),
                    LineChartPoint("S3", 180_000, 72_000),
                    LineChartPoint("S4", 175_000, 95_050),
                ),
                accounts = listOf(
                    AccountSummary("Nubank", 210_000, 7),
                    AccountSummary("Inter", 132_950, 3),
                ),
            ),
            isDarkTheme = true,
            onToggleTheme = {},
            onPeriodSelect = {},
            onQueryChange = {},
            onAddTransaction = {},
            onNavigateHome = {},
            onNavigateGoals = {},
            onNavigateSettings = {},
            onOpenNotifications = {},
            onOpenStatement = {},
        )
    }
}
