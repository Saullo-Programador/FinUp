package com.example.finup.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
) {
    val colors = FinUpThemeExtras.colors
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FinUpCard(modifier = Modifier.weight(1f)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBadge(
                        icon = Icons.Outlined.SouthWest,
                        tint = colors.income,
                        container = colors.incomeContainer,
                    )
                    Text(
                        "Entradas",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                Text(
                    text = if (isVisible) incomeCents.toBrl() else "R$ ••••",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )
            }
        }
        FinUpCard(modifier = Modifier.weight(1f)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBadge(
                        icon = Icons.Outlined.NorthEast,
                        tint = colors.expense,
                        container = colors.expenseContainer,
                    )
                    Text(
                        "Saídas",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                Text(
                    text = if (isVisible) expenseCents.toBrl() else "R$ ••••",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )
            }
        }
    }
}
