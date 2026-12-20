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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.TransactionType
import com.example.finup.presentation.components.ButtonComponent
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.TextLinkButton
import com.example.finup.presentation.components.TransactionItem
import com.example.finup.presentation.core.TransactionUiModel
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.formatTimestamp
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.tooling.preview.Preview
import com.example.finup.presentation.core.TransactionType as UiTransactionType

@Composable
fun StatementScreen(
    onBack: () -> Unit,
    onEditTransaction: (String) -> Unit,
    viewModel: StatementViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StatementScreen(
        state = state,
        onBack = onBack,
        onTransactionClick = viewModel::onTransactionClick,
        onDismissSelection = viewModel::onDismissSelection,
        onEditTransaction = onEditTransaction,
        onRequestDelete = viewModel::onRequestDelete,
        onCancelDelete = viewModel::onCancelDelete,
        onConfirmDelete = viewModel::onConfirmDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementScreen(
    state: StatementUiState,
    onBack: () -> Unit,
    onTransactionClick: (FinancialTransaction) -> Unit = {},
    onDismissSelection: () -> Unit = {},
    onEditTransaction: (String) -> Unit = {},
    onRequestDelete: () -> Unit = {},
    onCancelDelete: () -> Unit = {},
    onConfirmDelete: () -> Unit = {},
) {
    val colors = FinUpThemeExtras.colors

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
                    TextLinkButton(text = "Voltar", onClick = onBack)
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
                    val isSelected = state.selectedTransaction?.id == transaction.id
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TransactionItem(
                            transaction = transaction.toUiModel(),
                            onClick = { onTransactionClick(transaction) }
                        )
                        if (isSelected) {
                            TransactionActions(
                                isDeleting = state.isDeleting,
                                error = state.error,
                                onEdit = { onEditTransaction(transaction.id) },
                                onDelete = onRequestDelete,
                                onDismiss = onDismissSelection,
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (state.isDeleteConfirmVisible) {
        AlertDialog(
            onDismissRequest = { if (!state.isDeleting) onCancelDelete() },
            title = { Text("Apagar transação?", color = colors.textPrimary) },
            text = {
                Text(
                    "A transação selecionada e a notificação que a originou serão removidas. " +
                        "Essa ação não pode ser desfeita.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            },
            confirmButton = {
                ButtonComponent(
                    text = if (state.isDeleting) "Apagando..." else "Apagar",
                    onClick = onConfirmDelete,
                    enabled = !state.isDeleting,
                    fillWidth = false,
                    height = 44.dp,
                    textStyle = MaterialTheme.typography.labelLarge,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.expense,
                        contentColor = colors.onBrand,
                    ),
                )
            },
            dismissButton = {
                TextLinkButton(text = "Cancelar", onClick = onCancelDelete, enabled = !state.isDeleting)
            },
        )
    }
}

@Composable
private fun TransactionActions(
    isDeleting: Boolean,
    error: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = FinUpThemeExtras.colors
    FinUpCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ButtonComponent(
                    text = "Editar",
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    enabled = !isDeleting,
                    icon = Icons.Outlined.Edit,
                    height = 44.dp,
                    fillWidth = false,
                    textStyle = MaterialTheme.typography.labelLarge,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.brand,
                        contentColor = colors.onBrand,
                    ),
                )
                ButtonComponent(
                    text = if (isDeleting) "Apagando..." else "Apagar",
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    enabled = !isDeleting,
                    icon = Icons.Outlined.Delete,
                    height = 44.dp,
                    fillWidth = false,
                    textStyle = MaterialTheme.typography.labelLarge,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.expense,
                        contentColor = colors.onBrand,
                    ),
                )
            }
            if (error != null) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.expense,
                )
            }
            TextLinkButton(
                text = "Ocultar opções",
                onClick = onDismiss,
                enabled = !isDeleting,
            )
        }
    }
}

@Composable
private fun SummaryCard(
    incomeCents: Long,
    expenseCents: Long,
    balanceCents: Long
) {
    FinUpCard(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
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

private val sampleTransactions = listOf(
    FinancialTransaction(
        id = "1",
        sourceNotificationId = "notif_1",
        bankName = "Nubank",
        packageName = "com.nubank",
        amountCents = 15000,
        type = TransactionType.INCOME,
        merchant = "Pix de João",
        description = "Pix recebido",
        timestamp = System.currentTimeMillis() - 3600000,
        rawTitle = "Pix recebido",
        rawContent = "Você recebeu um Pix de R$ 150,00 de João"
    ),
    FinancialTransaction(
        id = "2",
        sourceNotificationId = "notif_2",
        bankName = "Itaú",
        packageName = "com.itau",
        amountCents = 4590,
        type = TransactionType.EXPENSE,
        merchant = "Supermercado Silva",
        description = "Compra no cartão",
        timestamp = System.currentTimeMillis() - 86400000,
        rawTitle = "Compra realizada",
        rawContent = "Compra Aprovada no Supermercado Silva R$ 45,90"
    )
)

@Preview(name = "Claro", widthDp = 360, heightDp = 800)
@Composable
private fun StatementScreenLightPreview() {
    FinUpTheme(darkTheme = false) {
        StatementScreen(
            state = StatementUiState(
                transactions = sampleTransactions,
                isLoading = false,
                selectedTransaction = sampleTransactions.first(),
            ),
            onBack = {}
        )
    }
}

@Preview(name = "Escuro", widthDp = 360, heightDp = 800)
@Composable
private fun StatementScreenDarkPreview() {
    FinUpTheme(darkTheme = true) {
        StatementScreen(
            state = StatementUiState(
                transactions = sampleTransactions,
                isLoading = false
            ),
            onBack = {}
        )
    }
}
