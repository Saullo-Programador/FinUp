package com.example.finup.presentation.monthlybudget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.presentation.components.BarChartCard
import com.example.finup.presentation.components.BarChartEntry
import com.example.finup.presentation.components.BarColorRole
import com.example.finup.presentation.components.DonutCard
import com.example.finup.presentation.components.DonutSlice
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.LineChartCard
import com.example.finup.presentation.components.LineChartPoint
import com.example.finup.presentation.components.ProgressLine
import com.example.finup.presentation.components.ScreenHeader
import com.example.finup.presentation.theme.FinUpCategoryColors
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.presentation.theme.toFinUpColor
import com.example.finup.util.toBrl

@Composable
fun MonthlyBudgetRoute(
    onBack: () -> Unit,
    viewModel: MonthlyBudgetViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MonthlyBudgetScreen(state = state, onBack = onBack)
}

@Composable
fun MonthlyBudgetScreen(
    state: MonthlyBudgetUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    val palette = FinUpCategoryColors.all
    val slices = state.categories.mapIndexed { index, item ->
        val color = if (item.colorHex.isNotBlank()) item.colorHex.toFinUpColor() else palette[index % palette.size]
        DonutSlice(label = item.name, valueCents = item.totalCents, color = color)
    }
    val points = state.months.map { LineChartPoint(label = it.label, primaryCents = it.incomeCents, secondaryCents = it.expenseCents) }
    val barEntries = state.months.map { m ->
        val role = when {
            m.incomeCents <= 0L && m.expenseCents <= 0L -> BarColorRole.NEUTRAL
            m.incomeCents <= 0L -> BarColorRole.DANGER
            m.expenseCents <= m.incomeCents * 0.7 -> BarColorRole.GOOD
            m.expenseCents <= m.incomeCents -> BarColorRole.WARNING
            else -> BarColorRole.DANGER
        }
        BarChartEntry(label = m.label, valueCents = m.expenseCents, colorRole = role)
    }
    val progress = if (state.incomeCents > 0) (state.spentCents.toFloat() / state.incomeCents.toFloat()).coerceIn(0f, 1f) else 0f
    val percent = if (state.incomeCents > 0) ((state.spentCents.toDouble() / state.incomeCents.toDouble()) * 100).toInt() else 0

    Scaffold(modifier = modifier, containerColor = colors.background) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(
                start = FinUpSpacing.screenHorizontal,
                end = FinUpSpacing.screenHorizontal,
                top = FinUpSpacing.sm,
                bottom = FinUpSpacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sectionGap),
        ) {
            item { ScreenHeader(title = "Orçamento mensal", onBack = onBack) }
            item {
                Text(state.monthLabel, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
            item {
                FinUpCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(FinUpSpacing.cardPaddingLarge),
                        verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                    ) {
                        Text("Resumo do mês", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        ProgressLine(
                            label = "Gasto: ${state.spentCents.toBrl()} / Receita: ${state.incomeCents.toBrl()}",
                            percent = percent,
                            progress = progress,
                        )
                        if (state.incomeCents == 0L && state.spentCents == 0L) {
                            Text(
                                "Sem movimentações neste mês ainda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
            item {
                LineChartCard(
                    title = "Receita x Gasto (6 meses)",
                    subtitle = "Valores reais das suas transações",
                    points = points,
                    isVisible = true,
                )
            }
            item {
                BarChartCard(
                    title = "Gastos nos últimos 6 meses",
                    entries = barEntries,
                )
            }
            item {
                DonutCard(
                    title = "Despesas por categoria",
                    slices = slices,
                    totalLabel = "Gasto",
                    totalValue = state.spentCents.toBrl(),
                )
            }
            if (state.categories.isEmpty() && !state.isLoading) {
                item {
                    FinanceEmptyState(
                        title = "Sem despesas neste mês",
                        description = "Registre gastos para ver a distribuição por categoria.",
                    )
                }
            }
        }
    }
}

private val sampleMonthlyBudgetMonths = listOf(
    MonthTotal("Jul", 280000L, 600000L),
    MonthTotal("Ago", 310000L, 620000L),
    MonthTotal("Set", 295000L, 600000L),
    MonthTotal("Out", 330000L, 640000L),
    MonthTotal("Nov", 320000L, 630000L),
    MonthTotal("Dez", 345000L, 650000L),
)

private val sampleBudgetCategories = listOf(
    BudgetCategory("Alimentação", "#FF5733", 150000L),
    BudgetCategory("Moradia", "#33FF57", 120000L),
    BudgetCategory("Transporte", "#3357FF", 75000L),
)

@Preview(name = "MonthlyBudget Escuro", widthDp = 375, heightDp = 812)
@Composable
private fun MonthlyBudgetDarkPreview() {
    com.example.finup.presentation.theme.FinUpTheme(darkTheme = true) {
        MonthlyBudgetScreen(
            state = MonthlyBudgetUiState(
                isLoading = false,
                monthLabel = "Dezembro 2026",
                spentCents = 345000L,
                incomeCents = 650000L,
                months = sampleMonthlyBudgetMonths,
                categories = sampleBudgetCategories,
            ),
            onBack = {},
        )
    }
}

@Preview(name = "MonthlyBudget Claro", widthDp = 375, heightDp = 812)
@Composable
private fun MonthlyBudgetLightPreview() {
    com.example.finup.presentation.theme.FinUpTheme(darkTheme = false) {
        MonthlyBudgetScreen(
            state = MonthlyBudgetUiState(
                isLoading = false,
                monthLabel = "Dezembro 2026",
                spentCents = 345000L,
                incomeCents = 650000L,
                months = sampleMonthlyBudgetMonths,
                categories = sampleBudgetCategories,
            ),
            onBack = {},
        )
    }
}
