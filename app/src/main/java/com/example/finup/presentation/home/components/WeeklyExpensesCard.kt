package com.example.finup.presentation.home.components

import androidx.compose.foundation.background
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
private val ChartHeight = 66.dp
private val AxisWidth = 40.dp

@Composable
fun WeeklyExpensesCard(
    expenses: List<DailyExpense>,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors

    FinUpCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Gastos da semana", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text(
                        text = if (isVisible) expenses.sumOf { it.amountCents }.toBrl() else "R$ ••••",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                }
                Text(
                    text = "Últimos 7 dias",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.brand,
                    modifier = Modifier
                        .background(colors.chip, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            BarChart(expenses, isVisible)
        }
    }
}

@Composable
private fun BarChart(expenses: List<DailyExpense>, isVisible: Boolean) {
    val colors = FinUpThemeExtras.colors
    val highest = expenses.maxOfOrNull { it.amountCents } ?: 0L
    // A escala cresce se algum dia passar de R$ 360.
    val axisMax = maxOf(AXIS_MAX_CENTS, highest)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.width(AxisWidth),
                        )
                        HorizontalDivider(color = colors.border)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = AxisWidth, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                expenses.forEach { expense ->
                    val description = if (isVisible) {
                        "${expense.dayLabel}: ${expense.amountCents.toBrl()}"
                    } else {
                        "${expense.dayLabel}: valor oculto"
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clearAndSetSemantics { contentDescription = description },
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        val fraction = if (axisMax == 0L) 0f else expense.amountCents.toFloat() / axisMax
                        Box(
                            Modifier
                                .width(18.dp)
                                .fillMaxHeight(fraction.coerceIn(0f, 1f))
                                .background(
                                    color = if (expense.amountCents == highest && highest > 0) colors.brand else colors.chartBar,
                                    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp),
                                ),
                        )
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(start = AxisWidth)) {
            expenses.forEach { expense ->
                val isHighest = expense.amountCents == highest && highest > 0
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = expense.dayLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isHighest) colors.brand else colors.textSecondary,
                        fontWeight = if (isHighest) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
