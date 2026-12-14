package com.example.finup.domain.model

data class HomeSummary(
    val balanceCents: Long,
    val balanceVariationPercent: Double,
    val incomeCents: Long,
    val expenseCents: Long,
    val weeklyExpenses: List<DailyExpense>,
    val recentTransactions: List<HomeTransaction>,
)

data class DailyExpense(
    val dayLabel: String,
    val amountCents: Long,
)

data class HomeTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    /** Negativo = despesa, positivo = receita. */
    val amountCents: Long,
    val category: HomeTransactionCategory,
)

enum class HomeTransactionCategory { GROCERIES, TRANSFER, SUBSCRIPTION, OTHER }
