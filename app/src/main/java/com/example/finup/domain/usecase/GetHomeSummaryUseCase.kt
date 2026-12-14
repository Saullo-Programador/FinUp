package com.example.finup.domain.usecase

import com.example.finup.domain.model.DailyExpense
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.HomeSummary
import com.example.finup.domain.model.HomeTransaction
import com.example.finup.domain.model.HomeTransactionCategory
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.repository.TransactionRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetHomeSummaryUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(): Flow<HomeSummary> {
        return transactionRepository.observeTransactions().map { transactions ->
            val income = transactions
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amountCents }
            val expense = transactions
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amountCents }

            HomeSummary(
                balanceCents = income - expense,
                balanceVariationPercent = 0.0,
                incomeCents = income,
                expenseCents = expense,
                weeklyExpenses = buildWeeklyExpenses(transactions),
                recentTransactions = transactions.take(5).map { it.toHomeTransaction() }
            )
        }
    }

    private fun buildWeeklyExpenses(transactions: List<FinancialTransaction>): List<DailyExpense> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
        val expenseByDay = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate() }
            .mapValues { (_, items) -> items.sumOf { it.amountCents } }

        return days.map { day ->
            DailyExpense(
                dayLabel = day.dayOfWeek
                    .getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("pt-BR"))
                    .replace(".", "")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.forLanguageTag("pt-BR")) else it.toString() },
                amountCents = expenseByDay[day] ?: 0L
            )
        }
    }

    private fun FinancialTransaction.toHomeTransaction(): HomeTransaction {
        val signedAmount = when (type) {
            TransactionType.INCOME -> amountCents
            TransactionType.EXPENSE -> -amountCents
        }
        val subtitle = listOf(bankName, description)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        val category = when {
            type == TransactionType.INCOME -> HomeTransactionCategory.TRANSFER
            description.contains("assinatura", ignoreCase = true) -> HomeTransactionCategory.SUBSCRIPTION
            description.contains("mercado", ignoreCase = true) ||
                description.contains("aliment", ignoreCase = true) -> HomeTransactionCategory.GROCERIES
            else -> HomeTransactionCategory.OTHER
        }
        return HomeTransaction(
            id = id,
            title = merchant.ifBlank { description.ifBlank { bankName } },
            subtitle = subtitle,
            amountCents = signedAmount,
            category = category
        )
    }
}
