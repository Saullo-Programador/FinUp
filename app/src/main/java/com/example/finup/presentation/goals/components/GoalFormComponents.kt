package com.example.finup.presentation.goals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.GoalIcon
import com.example.finup.presentation.components.ButtonComponent
import com.example.finup.presentation.theme.FinUpThemeExtras

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalIconPicker(
    options: List<GoalIcon>,
    selected: GoalIcon,
    onSelect: (GoalIcon) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        maxItemsInEachRow = 3,
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val (tint, container) = option.palette()
            Surface(
                onClick = { onSelect(option) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) container else colors.surfaceSubtle.copy(alpha = 0.5f),
                border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) tint else colors.border),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(option.toImageVector(), contentDescription = option.label, tint = tint, modifier = Modifier.size(22.dp))
                    Text(option.label, style = MaterialTheme.typography.labelMedium, color = if (isSelected) tint else colors.textSecondary, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = FinUpThemeExtras.colors
    ButtonComponent(
        text = text,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        icon = icon,
        iconSize = 18.dp,
        textStyle = MaterialTheme.typography.titleSmall,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = colors.hero,
            contentColor = colors.onHero,
        ),
    )
}
