package com.example.finup.presentation.statement

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.TransactionType
import com.example.finup.presentation.components.ButtonComponent
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.ScreenHeader
import com.example.finup.presentation.components.SearchField
import com.example.finup.presentation.components.SegmentedTabs
import com.example.finup.presentation.components.TextLinkButton
import com.example.finup.presentation.components.TransactionGroupCard
import com.example.finup.presentation.components.TransactionItem
import com.example.finup.presentation.core.TransactionType as UiTransactionType
import com.example.finup.presentation.core.TransactionUiModel
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toLocalDate
import com.example.finup.util.toShortPtBr
import com.example.finup.util.toTimePtBr

private enum class StatementFilter(val label: String) {
    ALL("Tudo"),
    EXPENSE("Gastos"),
    INCOME("Receitas"),
}

@Composable
fun StatementScreen(
    onBack: () -> Unit,
    onEditTransaction: (String) -> Unit,
    onAddTransaction: () -> Unit = {},
    onNavigateHome: () -> Unit = onBack,
    onNavigateStats: () -> Unit = {},
    onNavigateGoals: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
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
        onAddTransaction = onAddTransaction,
    )
}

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
    onAddTransaction: () -> Unit = {},
) {
    val colors = FinUpThemeExtras.colors
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf(StatementFilter.ALL) }

    val groupedTransactions = remember(state.transactions, searchQuery, activeFilter) {
        val query = searchQuery.trim()
        state.transactions
            .filter { tx ->
                val matchesFilter = when (activeFilter) {
                    StatementFilter.ALL -> true
                    StatementFilter.INCOME -> tx.type == TransactionType.INCOME
                    StatementFilter.EXPENSE -> tx.type == TransactionType.EXPENSE
                }
                val matchesQuery = query.isEmpty() ||
                    tx.merchant.contains(query, ignoreCase = true) ||
                    tx.description.contains(query, ignoreCase = true) ||
                    tx.bankName.contains(query, ignoreCase = true)
                matchesFilter && matchesQuery
            }
            .groupBy { it.timestamp.toLocalDate() }
            .entries
            .sortedByDescending { it.key }
    }

    Scaffold(
        containerColor = colors.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = FinUpSpacing.screenHorizontal,
                top = FinUpSpacing.xs,
                end = FinUpSpacing.screenHorizontal,
                bottom = FinUpSpacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sectionGap),
        ) {
            item(key = "header") {
                ScreenHeader(
                    title = "Histórico",
                    onBack = onBack,
                )
            }

            item(key = "search") {
                SearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                )
            }

            item(key = "tabs") {
                SegmentedTabs(
                    tabs = StatementFilter.entries,
                    selected = activeFilter,
                    label = { it.label },
                    onSelect = { activeFilter = it },
                )
            }

            if (state.transactions.isEmpty() && !state.isLoading) {
                item(key = "empty") {
                    FinanceEmptyState(
                        title = "Nenhuma transação identificada",
                        description = "Quando chegar uma notificação bancária com valor (Pix, compra, pagamento etc.), ela aparecerá aqui.",
                        actionLabel = "Adicionar lançamento",
                        onAction = onAddTransaction,
                    )
                }
            } else if (groupedTransactions.isEmpty() && !state.isLoading) {
                item(key = "no-results") {
                    FinanceEmptyState(
                        title = "Nenhum resultado encontrado",
                        description = "Tente outro termo de busca ou limpe os filtros.",
                        icon = Icons.Outlined.SearchOff,
                        actionLabel = "Limpar filtros",
                        onAction = {
                            searchQuery = ""
                            activeFilter = StatementFilter.ALL
                        },
                    )
                }
            } else {
                items(groupedTransactions, key = { it.key.toEpochDay() }) { (date, transactions) ->
                    TransactionGroupCard(
                        dateLabel = date.toShortPtBr(),
                        itemCount = transactions.size,
                    ) {
                        transactions.forEachIndexed { index, transaction ->
                            val isSelected = state.selectedTransaction?.id == transaction.id
                            Column(verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xs)) {
                                TransactionItem(
                                    transaction = transaction.toUiModel(),
                                    isSelected = isSelected,
                                    onClick = { onTransactionClick(transaction) },
                                )
                                AnimatedVisibility(
                                    visible = isSelected,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut(),
                                ) {
                                    TransactionActions(
                                        isDeleting = state.isDeleting,
                                        error = state.error,
                                        onEdit = { onEditTransaction(transaction.id) },
                                        onDelete = onRequestDelete,
                                        onDismiss = onDismissSelection,
                                    )
                                }
                            }
                            if (index < transactions.lastIndex) {
                                HorizontalDivider(color = colors.surfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isDeleteConfirmVisible) {
        AlertDialog(
            onDismissRequest = { if (!state.isDeleting) onCancelDelete() },
            containerColor = colors.surface,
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
                        containerColor = colors.warning,
                        contentColor = colors.onPrimary,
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
    FinUpCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = FinUpSpacing.xs),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = colors.background),
    ) {
        Column(
            modifier = Modifier.padding(FinUpSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xs),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.xs)) {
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
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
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
                        containerColor = colors.warningContainer,
                        contentColor = colors.warning,
                    ),
                )
            }
            if (error != null) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.warning,
                )
            }
            TextLinkButton(
                text = "Ocultar opções",
                onClick = onDismiss,
                enabled = !isDeleting,
                color = colors.textSecondary,
            )
        }
    }
}

private fun FinancialTransaction.toUiModel(): TransactionUiModel {
    return TransactionUiModel(
        id = id,
        description = merchant.ifBlank { description },
        category = "$bankName · $description",
        amount = amountCents / 100.0,
        date = timestamp.toTimePtBr(),
        type = when (type) {
            TransactionType.INCOME -> UiTransactionType.INCOME
            TransactionType.EXPENSE -> UiTransactionType.EXPENSE
        },
    )
}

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

@Preview(name = "Statement Escuro", widthDp = 375, heightDp = 812)
@Composable
private fun StatementDarkPreview() {
    FinUpTheme(darkTheme = true) {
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

@Preview(name = "Statement Claro", widthDp = 375, heightDp = 812)
@Composable
private fun StatementLightPreview() {
    FinUpTheme(darkTheme = false) {
        StatementScreen(
            state = StatementUiState(
                transactions = sampleTransactions,
                isLoading = false,
            ),
            onBack = {}
        )
    }
}
