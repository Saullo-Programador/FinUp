package com.example.finup.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl

/** StatCard do redesign: ícone circular com seta, rótulo, valor e variação %. */
@Composable
fun StatCard(
    label: String,
    valueCents: Long,
    isIncome: Boolean,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    variationLabel: String? = null,
) {
    val colors = FinUpThemeExtras.colors
    val accent = if (isIncome) colors.primary else colors.warning
    val container = if (isIncome) colors.chip else colors.warningContainer

    FinUpCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinUpSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xs),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.xs),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(container),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isIncome) Icons.Outlined.SouthWest else Icons.Outlined.NorthEast,
                        contentDescription = label,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                )
            }
            Text(
                text = if (isVisible) valueCents.toBrl() else "R$ ••••",
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (variationLabel != null) {
                Text(
                    text = variationLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = accent,
                    maxLines = 1,
                )
            }
        }
    }
}

/** ProgressLine do redesign: "Gasto: X / Y" + porcentagem e barra em `primary`. */
@Composable
fun ProgressLine(
    label: String,
    percent: Int,
    progress: Float,
    modifier: Modifier = Modifier,
    isWarning: Boolean = false,
) {
    val colors = FinUpThemeExtras.colors
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = if (isWarning) colors.warning else colors.primary,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(FinUpRadii.pill))
                .background(colors.surfaceVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(FinUpRadii.pill))
                    .background(if (isWarning) colors.warning else colors.primary),
            )
        }
    }
}

/** BudgetCard do redesign: título + "Ver tudo", valor/limite, anel à direita e legenda. */
@Composable
fun BudgetCard(
    title: String,
    savedLabel: String,
    subtitle: String,
    progress: Float,
    ringLabel: String,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    FinUpCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinUpSpacing.cardPaddingLarge),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                )
                Text(
                    text = "Ver tudo",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary,
                    modifier = Modifier.clickable(onClick = onSeeAllClick),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xxs),
                ) {
                    Text(
                        text = savedLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
                ProgressRing(
                    progress = progress,
                    centerLabel = ringLabel,
                    size = 60.dp,
                )
            }
        }
    }
}

@Preview(name = "Stat & Budget Escuro", showBackground = true)
@Composable
private fun StatBudgetDarkPreview() {
    FinUpTheme(darkTheme = true) {
        Column(
            Modifier.background(FinUpThemeExtras.colors.background).padding(FinUpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.md),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm)) {
                StatCard("Receitas", 685_000L, true, true, Modifier.weight(1f), "+12% este mês")
                StatCard("Despesas", 342_050L, false, true, Modifier.weight(1f), "-4% este mês")
            }
            BudgetCard("Metas", "R$ 2.500,00 / R$ 10.000,00", "3 metas ativas", 0.25f, "25%", {})
            ProgressLine("Guardado: R$ 2.500,00 / R$ 10.000,00", 25, 0.25f)
        }
    }
}
