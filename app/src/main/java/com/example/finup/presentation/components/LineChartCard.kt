package com.example.finup.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl

data class LineChartPoint(
    val label: String,
    val primaryCents: Long,
    val secondaryCents: Long,
)

/**
 * LineChartCard do redesign: duas curvas suaves (roxa = receitas, laranja = despesas)
 * com preenchimento em degradê, eixo Y à esquerda e período destacado.
 */
@Composable
fun LineChartCard(
    points: List<LineChartPoint>,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    title: String = "Fluxo financeiro",
    subtitle: String? = null,
    primaryLegend: String = "Receitas",
    secondaryLegend: String = "Despesas",
) {
    val colors = FinUpThemeExtras.colors
    var selectedIndex by remember(points) { mutableStateOf<Int?>(null) }
    val activePoint = selectedIndex?.let { points.getOrNull(it) }
    val maxCents = remember(points) {
        points.maxOfOrNull { maxOf(it.primaryCents, it.secondaryCents) }?.coerceAtLeast(100_00L) ?: 100_00L
    }

    FinUpCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinUpSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = activePoint?.let { "$title · ${it.label}" } ?: title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                    )
                    if (subtitle != null && activePoint == null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                        )
                    } else if (activePoint != null && isVisible) {
                        Text(
                            text = "+${activePoint.primaryCents.toBrl()}  ·  -${activePoint.secondaryCents.toBrl()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.textSecondary,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm)) {
                    LegendDot(color = colors.primary, label = primaryLegend)
                    LegendDot(color = colors.warning, label = secondaryLegend)
                }
            }

            if (points.isEmpty()) {
                Text(
                    text = "Sem dados suficientes para exibir o gráfico.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(vertical = FinUpSpacing.xl),
                )
            } else {
                val safePoints = if (points.size == 1) listOf(points.first(), points.first()) else points
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Eixo Y à esquerda
                    Column(
                        modifier = Modifier
                            .width(44.dp)
                            .height(132.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        listOf(maxCents, maxCents / 2, 0L).forEach { tick ->
                            Text(
                                text = if (isVisible) compactBrl(tick) else "••",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.textSecondary,
                                maxLines = 1,
                            )
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(132.dp),
                    ) {
                        val w = size.width
                        val h = size.height
                        val stepX = w / (safePoints.size - 1).coerceAtLeast(1)

                        // Guias horizontais
                        listOf(0f, 0.5f, 1f).forEach { f ->
                            drawLine(
                                color = colors.surfaceVariant,
                                start = Offset(0f, h * f),
                                end = Offset(w, h * f),
                                strokeWidth = 1.dp.toPx(),
                            )
                        }

                        // Curva secundária (despesas / laranja)
                        drawSmoothArea(
                            values = safePoints.map { it.secondaryCents.toFloat() / maxCents.toFloat() },
                            color = colors.warning,
                            width = w,
                            height = h,
                            stepX = stepX,
                        )
                        // Curva primária (receitas / roxa)
                        drawSmoothArea(
                            values = safePoints.map { it.primaryCents.toFloat() / maxCents.toFloat() },
                            color = colors.primary,
                            width = w,
                            height = h,
                            stepX = stepX,
                        )

                        // Destaque do período selecionado
                        val highlightIdx = selectedIndex ?: safePoints.lastIndex
                        if (highlightIdx in safePoints.indices) {
                            val x = stepX * highlightIdx
                            val py = h * (1f - (safePoints[highlightIdx].primaryCents.toFloat() / maxCents.toFloat()).coerceIn(0f, 1f))
                            val sy = h * (1f - (safePoints[highlightIdx].secondaryCents.toFloat() / maxCents.toFloat()).coerceIn(0f, 1f))
                            drawLine(
                                color = colors.surfaceVariant,
                                start = Offset(x, 0f),
                                end = Offset(x, h),
                                strokeWidth = 1.dp.toPx(),
                            )
                            drawCircle(color = colors.warning, radius = 4.dp.toPx(), center = Offset(x, sy))
                            drawCircle(color = colors.primary, radius = 4.dp.toPx(), center = Offset(x, py))
                        }
                    }
                }

                // Rótulos do eixo X clicáveis
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 44.dp),
                ) {
                    points.forEachIndexed { idx, point ->
                        val isActive = idx == (selectedIndex ?: points.lastIndex)
                        val interaction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(interactionSource = interaction, indication = null) {
                                    selectedIndex = if (selectedIndex == idx) null else idx
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = point.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                color = if (isActive) colors.primary else colors.textSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothArea(
    values: List<Float>,
    color: Color,
    width: Float,
    height: Float,
    stepX: Float,
) {
    if (values.size < 2) return
    val coords = values.mapIndexed { idx, value ->
        Offset(stepX * idx, height * (1f - value.coerceIn(0f, 1f)))
    }
    val linePath = Path().apply {
        moveTo(coords.first().x, coords.first().y)
        for (i in 0 until coords.lastIndex) {
            val p0 = coords[i]
            val p1 = coords[i + 1]
            val midX = (p0.x + p1.x) / 2f
            cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
        }
    }
    val fillPath = Path().apply {
        addPath(linePath)
        lineTo(width, height)
        lineTo(0f, height)
        close()
    }
    drawPath(
        path = fillPath,
        brush = Brush.verticalGradient(
            colors = listOf(color.copy(alpha = 0.25f), color.copy(alpha = 0f)),
        ),
    )
    drawPath(
        path = linePath,
        color = color,
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
    )
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val colors = FinUpThemeExtras.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
    }
}

private fun compactBrl(cents: Long): String {
    val value = cents / 100
    return if (value >= 1000) "${value / 1000}k" else "$value"
}

@Preview(name = "LineChartCard Escuro", showBackground = true)
@Composable
private fun LineChartDarkPreview() {
    FinUpTheme(darkTheme = true) {
        Box(Modifier.background(FinUpThemeExtras.colors.background).padding(FinUpSpacing.md)) {
            LineChartCard(
                points = listOf(
                    LineChartPoint("Seg", 40_000, 15_000),
                    LineChartPoint("Ter", 12_000, 28_000),
                    LineChartPoint("Qua", 80_000, 22_000),
                    LineChartPoint("Qui", 30_000, 19_000),
                    LineChartPoint("Sex", 65_000, 44_000),
                    LineChartPoint("Sáb", 10_000, 32_000),
                    LineChartPoint("Dom", 25_000, 14_000),
                ),
                isVisible = true,
            )
        }
    }
}
