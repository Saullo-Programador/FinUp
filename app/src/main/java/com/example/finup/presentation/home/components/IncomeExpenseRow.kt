package com.example.finup.presentation.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.IconBadge
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl

@Composable
fun IncomeExpenseRow(
    incomeCents: Long,
    expenseCents: Long,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = FinUpThemeExtras.colors
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SummaryMetricCard(
            label = "Entradas",
            amountCents = incomeCents,
            isVisible = isVisible,
            icon = Icons.Outlined.SouthWest,
            tint = colors.income,
            container = colors.incomeContainer,
            onClick = onClick,
            modifier = Modifier.weight(1f),
        )
        SummaryMetricCard(
            label = "Saídas",
            amountCents = expenseCents,
            isVisible = isVisible,
            icon = Icons.Outlined.NorthEast,
            tint = colors.expense,
            container = colors.expenseContainer,
            onClick = onClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    amountCents: Long,
    isVisible: Boolean,
    icon: ImageVector,
    tint: Color,
    container: Color,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    FinUpCard(modifier = modifier) {
        val content: @Composable () -> Unit = {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconBadge(icon = icon, tint = tint, container = container, size = 34.dp)
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                        maxLines = 1,
                    )
                }
                AnimatedContent(
                    targetState = isVisible,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "metricVisibility",
                ) { visible ->
                    Text(
                        text = if (visible) amountCents.toBrl() else "R$ ••••",
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (onClick != null) {
            Surface(onClick = onClick, color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
                content()
            }
        } else {
            content()
        }
    }
}
