package com.example.finup.presentation.goals.components

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.Goal
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FtIconBox
import com.example.finup.presentation.components.ProgressRing
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl
import com.example.finup.util.toShortPtBr

/** GoalCard no padrão Orçamentos do redesign: ícone + nome/prazo + valor e anel à direita. */
@Composable
fun GoalCard(goal: Goal, modifier: Modifier = Modifier) {
    val colors = FinUpThemeExtras.colors
    val isCompleted = goal.progress >= 1f
    val remainingCents = (goal.targetCents - goal.savedCents).coerceAtLeast(0L)
    val ringColor = if (goal.progress < 0.25f && goal.deadline != null) colors.warning else colors.primary

    FinUpCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinUpSpacing.cardPadding),
            horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FtIconBox(
                icon = goal.icon.toImageVector(),
                contentDescription = goal.name,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = goal.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${goal.savedCents.toBrl()} / ${goal.targetCents.toBrl()}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.textPrimary,
                    maxLines = 1,
                )
                Text(
                    text = when {
                        isCompleted -> "Meta concluída"
                        goal.deadline != null -> "Faltam ${remainingCents.toBrl()} · até ${goal.deadline.toShortPtBr()}"
                        else -> "Faltam ${remainingCents.toBrl()}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCompleted) colors.primary else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            ProgressRing(
                progress = goal.progress,
                centerLabel = "${goal.percent}%",
                size = 56.dp,
                color = ringColor,
            )
        }
    }
}
