package com.example.finup.presentation.goals.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.Goal
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.IconBadge
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl
import com.example.finup.util.toShortPtBr

@Composable
fun GoalCard(goal: Goal, modifier: Modifier = Modifier) {
    val colors = FinUpThemeExtras.colors
    val (tint, container) = goal.icon.palette()

    FinUpCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconBadge(icon = goal.icon.toImageVector(), tint = tint, container = container, size = 36.dp)
                Column(Modifier.weight(1f)) {
                    Text(goal.name, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                    Text(
                        text = goal.deadline?.let { "Até ${it.toShortPtBr()}" } ?: "Sem prazo",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
                Text(
                    text = "${goal.percent}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.brand,
                    modifier = Modifier
                        .background(colors.chip, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            GoalProgressBar(goal.progress)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "${goal.savedCents.toBrl()} guardados",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
                Text(
                    "Meta ${goal.targetCents.toBrl()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun GoalProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val colors = FinUpThemeExtras.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(colors.border),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.brand),
        )
    }
}
