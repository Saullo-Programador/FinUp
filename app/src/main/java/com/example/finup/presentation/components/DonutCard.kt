package com.example.finup.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpThemeExtras

data class DonutSlice(val label: String, val valueCents: Long, val color: Color)

@Composable
fun DonutCard(
    title: String,
    slices: List<DonutSlice>,
    totalLabel: String,
    totalValue: String,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp,
) {
    val colors = FinUpThemeExtras.colors
    val total = slices.sumOf { it.valueCents }.coerceAtLeast(1L)

    FinUpCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(FinUpSpacing.cardPaddingLarge),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.md),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            if (slices.isEmpty()) {
                Text("Sem dados no período.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.md),
                ) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
                        Canvas(modifier = Modifier.size(size)) {
                            var start = -90f
                            val stroke = 22.dp.toPx()
                            val diameter = this.size.minDimension - stroke
                            val topLeft = Offset((this.size.width - diameter) / 2f, (this.size.height - diameter) / 2f)
                            slices.forEach { slice ->
                                val sweep = (slice.valueCents.toFloat() / total) * 360f
                                drawArc(
                                    color = slice.color,
                                    startAngle = start,
                                    sweepAngle = sweep.coerceAtLeast(0f),
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = Size(diameter, diameter),
                                    style = Stroke(width = stroke, cap = StrokeCap.Butt),
                                )
                                start += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(totalLabel, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Text(totalValue, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        slices.take(5).forEach { slice ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(Modifier.size(8.dp)) { drawCircle(slice.color) }
                                Spacer(Modifier.width(8.dp))
                                Text(slice.label, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary, modifier = Modifier.weight(1f))
                                Text(
                                    "${((slice.valueCents.toDouble() / total) * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
