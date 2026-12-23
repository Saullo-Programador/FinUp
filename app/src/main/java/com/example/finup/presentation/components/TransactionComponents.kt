package com.example.finup.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.core.TransactionType
import com.example.finup.presentation.core.TransactionUiModel
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import java.text.NumberFormat
import java.util.Locale

private fun formatCurrency(value: Double): String {
    return NumberFormat.getCurrencyInstance(
        Locale.forLanguageTag("pt-BR")
    ).format(value).replace('\u00A0', ' ')
}

/**
 * TransactionItem do redesign: caixa de ícone 40 · título e subtítulo · valor e hora à direita.
 * Receita em `primary` com "+"; gasto em `textPrimary` com "-".
 */
@Composable
fun TransactionItem(
    transaction: TransactionUiModel,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: () -> Unit = {},
) {
    val colors = FinUpThemeExtras.colors
    val isIncome = transaction.type == TransactionType.INCOME

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(FinUpRadii.item))
            .background(if (isSelected) colors.chip else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = FinUpSpacing.sm, horizontal = FinUpSpacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FtIconBox(
            icon = if (isIncome) Icons.Outlined.SouthWest else Icons.Outlined.NorthEast,
            contentDescription = if (isIncome) "Receita" else "Despesa",
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = transaction.description,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = transaction.category,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "${if (isIncome) "+" else "-"}${formatCurrency(transaction.amount)}",
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = if (isIncome) colors.primary else colors.textPrimary,
                maxLines = 1,
            )
            Text(
                text = transaction.date,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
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
        verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xs),
        contentPadding = PaddingValues(vertical = FinUpSpacing.xs)
    ) {
        items(items = transactions, key = { it.id }) { transaction ->
            TransactionItem(
                transaction = transaction,
                onClick = { onTransactionClick(transaction) }
            )
        }
    }
}

@Preview(name = "TransactionItem Escuro", showBackground = true)
@Composable
private fun TransactionItemDarkPreview() {
    FinUpTheme(darkTheme = true) {
        Column(
            Modifier
                .background(FinUpThemeExtras.colors.surface)
                .padding(FinUpSpacing.md),
        ) {
            TransactionItem(
                TransactionUiModel("1", "Salário", "Nubank · Pix recebido", 5000.0, "09:15", TransactionType.INCOME),
            )
            TransactionItem(
                TransactionUiModel("2", "Supermercado", "Inter · Compra no débito", 250.50, "18:40", TransactionType.EXPENSE),
            )
        }
    }
}
