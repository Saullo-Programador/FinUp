package com.example.finup.domain.usecase

import com.example.finup.domain.model.AccountSummary
import com.example.finup.domain.model.DailyExpense
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.HomeSummary
import com.example.finup.domain.model.HomeTransaction
import com.example.finup.domain.model.HomeTransactionCategory
import com.example.finup.domain.model.MonthlyInsight
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.repository.TransactionRepository
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetHomeSummaryUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    private val ptBr = Locale.forLanguageTag("pt-BR")

    operator fun invoke(): Flow<HomeSummary> {
        return transactionRepository.observeTransactions().map { transactions ->
            val income = transactions
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amountCents }
            val expense = transactions
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amountCents }

            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val currentMonth = YearMonth.from(today)
            val previousMonth = currentMonth.minusMonths(1)

            val currentMonthTx = transactions.filter { YearMonth.from(it.toLocalDate(zone)) == currentMonth }
            val previousMonthTx = transactions.filter { YearMonth.from(it.toLocalDate(zone)) == previousMonth }

            val currentIncome = currentMonthTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }
            val currentExpense = currentMonthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }
            val previousExpense = previousMonthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }
            val currentNet = currentIncome - currentExpense
            val previousNet = previousMonthTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents } - previousExpense

            val variationPercent = if (previousNet != 0L) {
                ((currentNet - previousNet).toDouble() / abs(previousNet).toDouble()) * 100.0
            } else {
                0.0
            }

            val expenseChangePercent = if (previousExpense > 0L) {
                ((currentExpense - previousExpense).toDouble() / previousExpense.toDouble()) * 100.0
            } else {
                0.0
            }

            val savingsRatePercent = if (currentIncome > 0L) {
                (((currentIncome - currentExpense).coerceAtLeast(0L)).toDouble() / currentIncome.toDouble() * 100.0).toInt()
            } else {
                0
            }

            val accounts = transactions
                .groupBy { it.bankName.ifBlank { "Geral" } }
                .map { (bank, items) ->
                    val bankIncome = items.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }
                    val bankExpense = items.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }
                    AccountSummary(
                        bankName = bank,
                        balanceCents = bankIncome - bankExpense,
                        transactionCount = items.size,
                    )
                }
                .sortedByDescending { abs(it.balanceCents) }

            HomeSummary(
                balanceCents = income - expense,
                balanceVariationPercent = variationPercent,
                incomeCents = income,
                expenseCents = expense,
                weeklyExpenses = buildWeeklySeries(transactions, TransactionType.EXPENSE, today, zone),
                weeklyIncome = buildWeeklySeries(transactions, TransactionType.INCOME, today, zone),
                recentTransactions = transactions.take(10).map { it.toHomeTransaction() },
                accounts = accounts,
                monthlyInsight = if (transactions.isNotEmpty()) {
                    MonthlyInsight(
                        currentMonthExpenseCents = currentExpense,
                        previousMonthExpenseCents = previousExpense,
                        currentMonthIncomeCents = currentIncome,
                        expenseChangePercent = expenseChangePercent,
                        savingsRatePercent = savingsRatePercent,
                    )
                } else {
                    null
                },
            )
        }
    }

    private fun buildWeeklySeries(
        transactions: List<FinancialTransaction>,
        type: TransactionType,
        today: LocalDate,
        zone: ZoneId,
    ): List<DailyExpense> {
        val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
        val totalsByDay = transactions
            .filter { it.type == type }
            .groupBy { it.toLocalDate(zone) }
            .mapValues { (_, items) -> items.sumOf { it.amountCents } }

        return days.map { day ->
            DailyExpense(
                dayLabel = day.dayOfWeek
                    .getDisplayName(TextStyle.SHORT, ptBr)
                    .replace(".", "")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(ptBr) else it.toString() },
                amountCents = totalsByDay[day] ?: 0L,
            )
        }
    }

    private fun FinancialTransaction.toLocalDate(zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()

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
            category = category,
            timestamp = timestamp,
        )
    }
}
