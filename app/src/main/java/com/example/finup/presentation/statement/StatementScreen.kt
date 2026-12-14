package com.example.finup.presentation.statement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.TransactionType
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.TransactionItem
import com.example.finup.presentation.core.TransactionUiModel
import com.example.finup.util.formatTimestamp
import java.text.NumberFormat
import java.util.Locale
import com.example.finup.presentation.core.TransactionType as UiTransactionType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementScreen(
    onBack: () -> Unit,
    viewModel: StatementViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Extrato") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary
                ),
                navigationIcon = {
                    TextButton(
                        onClick = onBack,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Voltar")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            item {
                SummaryCard(
                    incomeCents = state.totalIncomeCents,
                    expenseCents = state.totalExpenseCents,
                    balanceCents = state.balanceCents
                )
            }

            if (state.transactions.isEmpty() && !state.isLoading) {
                item {
                    FinanceEmptyState(
                        title = "Nenhuma transação identificada",
                        description = "Quando chegar uma notificação bancária com valor (Pix, compra, pagamento etc.), ela aparecerá aqui como entrada ou saída."
                    )
                }
            } else {
                items(state.transactions, key = { it.id }) { transaction ->
                    TransactionItem(transaction = transaction.toUiModel())
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SummaryCard(
    incomeCents: Long,
    expenseCents: Long,
    balanceCents: Long
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Resumo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SummaryColumn(label = "Entradas", value = formatCents(incomeCents), color = MaterialTheme.colorScheme.primary)
                SummaryColumn(label = "Saídas", value = formatCents(expenseCents), color = MaterialTheme.colorScheme.error)
                SummaryColumn(label = "Saldo", value = formatCents(balanceCents), color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun SummaryColumn(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
    }
}

private fun FinancialTransaction.toUiModel(): TransactionUiModel {
    return TransactionUiModel(
        id = id,
        description = merchant.ifBlank { description },
        category = "$bankName • $description",
        amount = amountCents / 100.0,
        date = formatTimestamp(timestamp),
        type = type.toUi()
    )
}

private fun TransactionType.toUi(): UiTransactionType = when (this) {
    TransactionType.INCOME -> UiTransactionType.INCOME
    TransactionType.EXPENSE -> UiTransactionType.EXPENSE
}

private fun formatCents(cents: Long): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
    return format.format(cents / 100.0)
}

// formatTimestamp vem de com.example.finup.util.formatTimestamp
