package com.example.finup.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.HomeTransaction
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun RecentActivitySection(
    transactions: List<HomeTransaction>,
    isVisible: Boolean,
    onOpenStatement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Atividade recente", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
            TextButton(onClick = onOpenStatement) {
                Text("Ver extrato", style = MaterialTheme.typography.labelLarge, color = colors.brand)
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.padding(start = 4.dp).size(16.dp),
                    tint = colors.brand,
                )
            }
        }

        FinUpCard(Modifier.fillMaxWidth()) {
            if (transactions.isEmpty()) {
                Text(
                    text = "Nenhuma movimentação ainda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(16.dp),
                )
            } else {
                transactions.forEachIndexed { index, transaction ->
                    RecentTransactionItem(transaction, isVisible)
                    if (index < transactions.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            color = colors.border,
                        )
                    }
                }
            }
        }
    }
}
