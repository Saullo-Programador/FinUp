package com.example.finup.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

/**
 * InsightCard do redesign: título, frase comparativa, link roxo; à direita,
 * anel de progresso com valor no centro.
 */
@Composable
fun InsightCard(
    title: String,
    description: String,
    actionLabel: String,
    progress: Float,
    ringLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    isWarning: Boolean = false,
) {
    val colors = FinUpThemeExtras.colors
    FinUpCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinUpSpacing.cardPaddingLarge),
            horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xxs),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary,
                    modifier = Modifier
                        .padding(top = FinUpSpacing.xxs)
                        .clickable(onClick = onActionClick),
                )
            }
            ProgressRing(
                progress = progress,
                centerLabel = ringLabel,
                size = 64.dp,
                color = if (isWarning) colors.warning else colors.primary,
            )
        }
    }
}

@Preview(name = "InsightCard Escuro", showBackground = true)
@Composable
private fun InsightCardDarkPreview() {
    FinUpTheme(darkTheme = true) {
        Box(Modifier.background(FinUpThemeExtras.colors.background).padding(FinUpSpacing.xl)) {
            InsightCard(
                title = "Muito bem!",
                description = "Você poupou 32% da sua renda neste mês.",
                actionLabel = "Ver estatísticas",
                progress = 0.32f,
                ringLabel = "32%",
                onActionClick = {},
            )
        }
    }
}
