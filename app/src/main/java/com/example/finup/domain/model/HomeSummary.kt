package com.example.finup.domain.model

data class HomeSummary(
    val balanceCents: Long,
    val balanceVariationPercent: Double,
    val incomeCents: Long,
    val expenseCents: Long,
    val weeklyExpenses: List<DailyExpense>,
    val recentTransactions: List<HomeTransaction>,
    val weeklyIncome: List<DailyExpense> = emptyList(),
    val accounts: List<AccountSummary> = emptyList(),
    val monthlyInsight: MonthlyInsight? = null,
)

data class DailyExpense(
    val dayLabel: String,
    val amountCents: Long,
)

data class AccountSummary(
    val bankName: String,
    val balanceCents: Long,
    val transactionCount: Int,
)

data class MonthlyInsight(
    val currentMonthExpenseCents: Long,
    val previousMonthExpenseCents: Long,
    val currentMonthIncomeCents: Long,
    val expenseChangePercent: Double,
    val savingsRatePercent: Int,
)

data class HomeTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    /** Negativo = despesa, positivo = receita. */
    val amountCents: Long,
    val category: HomeTransactionCategory,
    val timestamp: Long = 0L,
)

enum class HomeTransactionCategory { GROCERIES, TRANSFER, SUBSCRIPTION, OTHER }
