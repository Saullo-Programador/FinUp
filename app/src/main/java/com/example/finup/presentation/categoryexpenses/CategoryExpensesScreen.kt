package com.example.finup.presentation.categoryexpenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.presentation.components.DonutCard
import com.example.finup.presentation.components.DonutSlice
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.ScreenHeader
import com.example.finup.presentation.theme.FinUpCategoryColors
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.presentation.theme.toFinUpColor
import com.example.finup.util.toBrl

@Composable
fun CategoryExpensesRoute(
    onBack: () -> Unit,
    viewModel: CategoryExpensesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CategoryExpensesScreen(state = state, onBack = onBack)
}

@Composable
fun CategoryExpensesScreen(
    state: CategoryExpensesUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    val palette = FinUpCategoryColors.all
    val slices = state.categories.mapIndexed { index, item ->
        val color = if (item.colorHex.isNotBlank()) item.colorHex.toFinUpColor() else palette[index % palette.size]
        DonutSlice(label = item.name, valueCents = item.totalCents, color = color)
    }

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
            item { ScreenHeader(title = "Despesas por categoria", onBack = onBack) }
            item {
                Text(state.monthLabel, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
            item {
                DonutCard(
                    title = "Despesas do mês",
                    slices = slices,
                    totalLabel = "Total",
                    totalValue = state.totalExpenseCents.toBrl(),
                )
            }
            if (state.categories.isEmpty() && !state.isLoading) {
                item {
                    FinanceEmptyState(
                        title = "Sem despesas neste mês",
                        description = "Quando você registrar gastos, eles aparecerão aqui por categoria.",
                    )
                }
            } else {
                item {
                    FinUpCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(FinUpSpacing.cardPadding)) {
                            state.categories.forEachIndexed { index, item ->
                                val color = if (item.colorHex.isNotBlank()) item.colorHex.toFinUpColor() else palette[index % palette.size]
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                                ) {
                                    androidx.compose.foundation.Canvas(modifier = Modifier.padding(top = 2.dp).size(10.dp)) {
                                        drawCircle(color)
                                    }
                                    Text(item.name, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary, modifier = Modifier.weight(1f))
                                    Text(item.totalCents.toBrl(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                }
                                if (index < state.categories.lastIndex) {
                                    androidx.compose.material3.HorizontalDivider(color = colors.surfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


