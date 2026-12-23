package com.example.finup.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.HomeTransaction
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.TextLinkButton
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun RecentActivitySection(
    transactions: List<HomeTransaction>,
    isVisible: Boolean,
    onOpenStatement: () -> Unit,
    modifier: Modifier = Modifier,
    onTransactionClick: ((String) -> Unit)? = null,
    onAddTransaction: (() -> Unit)? = null,
) {
    val colors = FinUpThemeExtras.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Atividade recente", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
            TextLinkButton(
                text = "Ver extrato",
                onClick = onOpenStatement,
                trailingIcon = Icons.AutoMirrored.Outlined.ArrowForward,
                color = colors.brand,
                textStyle = MaterialTheme.typography.labelLarge,
                iconSize = 16.dp,
            )
        }

        if (transactions.isEmpty()) {
            FinanceEmptyState(
                title = "Nenhuma movimentação ainda",
                description = "Registre sua primeira entrada ou saída para acompanhar seu saldo.",
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                actionLabel = if (onAddTransaction != null) "Nova transação" else null,
                onAction = onAddTransaction,
            )
        } else {
            FinUpCard(Modifier.fillMaxWidth()) {
                transactions.forEachIndexed { index, transaction ->
                    RecentTransactionItem(
                        transaction = transaction,
                        isVisible = isVisible,
                        onClick = onTransactionClick?.let { callback -> { callback(transaction.id) } },
                    )
                    if (index < transactions.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 66.dp, end = 14.dp),
                            color = colors.border,
                        )
                    }
                }
            }
        }
    }
}
