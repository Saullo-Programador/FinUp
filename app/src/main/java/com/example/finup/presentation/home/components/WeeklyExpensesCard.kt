package com.example.finup.presentation.home.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.DailyExpense
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl

private const val AXIS_MAX_CENTS = 36_000L
private val ChartHeight = 84.dp
private val AxisWidth = 48.dp

@Composable
fun WeeklyExpensesCard(
    expenses: List<DailyExpense>,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val selectedExpense = selectedIndex?.let { expenses.getOrNull(it) }
    val totalCents = expenses.sumOf { it.amountCents }

    FinUpCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (selectedExpense != null) "Gasto em ${selectedExpense.dayLabel}" else "Gastos da semana",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = if (isVisible) {
                            (selectedExpense?.amountCents ?: totalCents).toBrl()
                        } else {
                            "R$ ••••"
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.textPrimary,
                    )
                }
                Text(
                    text = if (selectedExpense != null) "Ver total" else "Últimos 7 dias",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.brand,
                    modifier = Modifier
                        .background(colors.chip, RoundedCornerShape(50))
                        .clickable(enabled = selectedExpense != null) { selectedIndex = null }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            if (totalCents == 0L) {
                Text(
                    text = "Nenhum gasto registrado nos últimos 7 dias.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            BarChart(
                expenses = expenses,
                isVisible = isVisible,
                selectedIndex = selectedIndex,
                onSelect = { index ->
                    selectedIndex = if (selectedIndex == index) null else index
                },
            )
        }
    }
}

@Composable
private fun BarChart(
    expenses: List<DailyExpense>,
    isVisible: Boolean,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
) {
    val colors = FinUpThemeExtras.colors
    val highest = expenses.maxOfOrNull { it.amountCents } ?: 0L
    // A escala cresce se algum dia passar de R$ 360.
    val axisMax = maxOf(AXIS_MAX_CENTS, highest)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().height(ChartHeight + 14.dp)) {
            // Linhas de grade e rótulos do eixo Y
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                for (step in 3 downTo 0) {
                    Row(
                        modifier = Modifier.height(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isVisible) "R$ ${axisMax / 100 * step / 3}" else "R$ ••",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.textSecondary,
                            modifier = Modifier.width(AxisWidth),
                            maxLines = 1,
                        )
                        HorizontalDivider(color = colors.border.copy(alpha = 0.7f))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = AxisWidth, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                expenses.forEachIndexed { index, expense ->
                    val isSelected = selectedIndex == index
                    val isHighest = expense.amountCents == highest && highest > 0
                    val targetFraction = if (axisMax == 0L) 0f else (expense.amountCents.toFloat() / axisMax).coerceIn(0f, 1f)
                    val animatedFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = tween(durationMillis = 480, delayMillis = index * 35, easing = FastOutSlowInEasing),
                        label = "barHeight",
                    )
                    val barColor by animateColorAsState(
                        targetValue = when {
                            isSelected -> colors.brandStrong
                            selectedIndex != null -> colors.chartBar.copy(alpha = 0.55f)
                            isHighest -> colors.brand
                            expense.amountCents > 0 -> colors.chartBar
                            else -> colors.border.copy(alpha = 0.5f)
                        },
                        animationSpec = tween(180),
                        label = "barColor",
                    )
                    val description = if (isVisible) {
                        "${expense.dayLabel}: ${expense.amountCents.toBrl()}"
                    } else {
                        "${expense.dayLabel}: valor oculto"
                    }
                    val interactionSource = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                            ) { onSelect(index) }
                            .clearAndSetSemantics { contentDescription = description },
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            Modifier
                                .width(20.dp)
                                .fillMaxHeight(if (expense.amountCents > 0) animatedFraction.coerceAtLeast(0.04f) else 0.03f)
                                .background(
                                    color = barColor,
                                    shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp),
                                ),
                        )
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(start = AxisWidth)) {
            expenses.forEachIndexed { index, expense ->
                val isSelected = selectedIndex == index
                val isHighest = expense.amountCents == highest && highest > 0
                val emphasize = isSelected || (selectedIndex == null && isHighest)
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = expense.dayLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (emphasize) colors.brand else colors.textSecondary,
                        fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
