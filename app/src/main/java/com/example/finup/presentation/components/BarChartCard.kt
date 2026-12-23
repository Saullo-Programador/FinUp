package com.example.finup.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpThemeExtras

data class BarChartEntry(val label: String, val valueCents: Long, val colorRole: BarColorRole = BarColorRole.NEUTRAL)
enum class BarColorRole { GOOD, WARNING, DANGER, NEUTRAL }

@Composable
fun BarChartCard(
    title: String,
    entries: List<BarChartEntry>,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    val max = entries.maxOfOrNull { it.valueCents }?.coerceAtLeast(1L) ?: 1L
    FinUpCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(FinUpSpacing.cardPaddingLarge),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.md),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            if (entries.isEmpty()) {
                Text("Sem dados para exibir.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    entries.forEach { entry ->
                        val ratio = (entry.valueCents.toFloat() / max.toFloat()).coerceIn(0f, 1f)
                        val barColor = when (entry.colorRole) {
                            BarColorRole.GOOD -> colors.primary
                            BarColorRole.WARNING -> colors.warning
                            BarColorRole.DANGER -> colors.info
                            BarColorRole.NEUTRAL -> colors.surfaceVariant
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height((110.dp * ratio).coerceAtLeast(4.dp))
                                    .clip(RoundedCornerShape(topStart = FinUpRadii.item, topEnd = FinUpRadii.item))
                                    .background(barColor),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(entry.label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary, maxLines = 1)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.md)) {
                    LegendDot(color = colors.primary, label = "Dentro")
                    LegendDot(color = colors.warning, label = "Atenção")
                    LegendDot(color = colors.info, label = "Acima")
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    val colors = FinUpThemeExtras.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
    }
}


