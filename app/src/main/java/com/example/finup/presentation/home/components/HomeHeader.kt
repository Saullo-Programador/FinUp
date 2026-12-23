package com.example.finup.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.components.IconBadge
import com.example.finup.presentation.components.PillButton
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun HomeHeader(
    dateLabel: String,
    monthLabel: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconBadge(
                    icon = Icons.AutoMirrored.Outlined.TrendingUp,
                    tint = colors.onHero,
                    container = colors.hero,
                    size = 30.dp,
                )
                Text("FinUp.", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
            }
            PillButton(
                text = if (isDarkTheme) "Escuro" else "Claro",
                icon = if (isDarkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                onClick = onToggleTheme,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
                Text("Visão geral", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
            }
            PillButton(
                text = monthLabel,
                icon = Icons.Outlined.CalendarToday,
                onClick = onMonthClick,
                containerColor = colors.chip,
                contentColor = colors.brand,
                borderColor = colors.chip,
            )
        }
    }
}
