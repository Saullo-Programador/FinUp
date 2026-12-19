package com.example.finup.presentation.statement

import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.TransactionType

data class StatementUiState(
    val transactions: List<FinancialTransaction> = emptyList(),
    val isLoading: Boolean = true,
    val selectedTransaction: FinancialTransaction? = null,
    val isDeleteConfirmVisible: Boolean = false,
    val isDeleting: Boolean = false,
    val error: String? = null,
) {
    val totalIncomeCents: Long get() = transactions
        .filter { it.type == TransactionType.INCOME }
        .sumOf { it.amountCents }

    val totalExpenseCents: Long get() = transactions
        .filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amountCents }

    val balanceCents: Long get() = totalIncomeCents - totalExpenseCents
}
