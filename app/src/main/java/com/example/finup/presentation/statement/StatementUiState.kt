package com.example.finup.presentation.statement

import com.example.finup.domain.model.FinancialTransaction

data class StatementUiState(
    val transactions: List<FinancialTransaction> = emptyList(),
    val isLoading: Boolean = true
) {
    val totalIncomeCents: Long get() = transactions
        .filter { it.type == com.example.finup.domain.model.TransactionType.INCOME }
        .sumOf { it.amountCents }

    val totalExpenseCents: Long get() = transactions
        .filter { it.type == com.example.finup.domain.model.TransactionType.EXPENSE }
        .sumOf { it.amountCents }

    val balanceCents: Long get() = totalIncomeCents - totalExpenseCents
}
