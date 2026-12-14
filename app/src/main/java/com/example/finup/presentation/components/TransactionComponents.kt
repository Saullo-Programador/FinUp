package com.example.finup.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.core.TransactionType
import com.example.finup.presentation.core.TransactionUiModel
import com.example.finup.presentation.theme.FinUpTheme
import java.text.NumberFormat
import java.util.Locale

private fun formatCurrency(value: Double): String {
    return NumberFormat.getCurrencyInstance(
        Locale.forLanguageTag("pt-BR")
    ).format(value)
}

@Composable
fun TransactionItem(
    transaction: TransactionUiModel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val isIncome = transaction.type == TransactionType.INCOME

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (isIncome) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isIncome) {
                        Icons.Rounded.ArrowUpward
                    } else {
                        Icons.Rounded.ArrowDownward
                    },
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = if (isIncome) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    }
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${transaction.category} • ${transaction.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.width(8.dp))

            Text(
                text = "${if (isIncome) "+" else "-"}${formatCurrency(transaction.amount)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                color = if (isIncome)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun TransactionList(
    transactions: List<TransactionUiModel>,
    modifier: Modifier = Modifier,
    onTransactionClick: (TransactionUiModel) -> Unit = {}
) {
    if (transactions.isEmpty()) {
        FinanceEmptyState(
            title = "Nenhuma transação",
            description = "Suas movimentações financeiras aparecerão aqui.",
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(
            items = transactions,
            key = { it.id }
        ) { transaction ->
            TransactionItem(
                transaction = transaction,
                onClick = { onTransactionClick(transaction) }
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun TransactionPreview() {
    FinUpTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TransactionItem(
                transaction = TransactionUiModel(
                    id = "1",
                    description = "Salário",
                    category = "Salário",
                    amount = 5000.0,
                    date = "10/12/2026",
                    type = TransactionType.INCOME
                ),
                onClick = {}
            )
            TransactionItem(
                transaction = TransactionUiModel(
                    id = "2",
                    description = "Supermercado",
                    category = "Alimentação",
                    amount = 250.50,
                    date = "12/12/2026",
                    type = TransactionType.EXPENSE
                ),
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionListPreview() {
    FinUpTheme {
        TransactionList(
            transactions = listOf(
                TransactionUiModel(
                    id = "1",
                    description = "Salário",
                    category = "Salário",
                    amount = 5000.0,
                    date = "10/12/2026",
                    type = TransactionType.INCOME
                ),
                TransactionUiModel(
                    id = "2",
                    description = "Supermercado",
                    category = "Alimentação",
                    amount = 250.50,
                    date = "12/12/2026",
                    type = TransactionType.EXPENSE
                )
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}
