package com.example.finup.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.AccountSummary
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.usecase.GetNotificationsUseCase
import com.example.finup.domain.usecase.GetTransactionsUseCase
import com.example.finup.domain.usecase.ObserveProfileUseCase
import com.example.finup.presentation.components.LineChartPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class StatsPeriod(val label: String) {
    DAY("Dia"),
    WEEK("Semana"),
    MONTH("Mês"),
    YEAR("Ano"),
}

data class StatisticsUiState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val hasUnreadNotifications: Boolean = false,
    val selectedPeriod: StatsPeriod = StatsPeriod.MONTH,
    val query: String = "",
    val incomeCents: Long = 0L,
    val expenseCents: Long = 0L,
    val balanceCents: Long = 0L,
    val chartPoints: List<LineChartPoint> = emptyList(),
    val accounts: List<AccountSummary> = emptyList(),
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    getTransactionsUseCase: GetTransactionsUseCase,
    observeProfileUseCase: ObserveProfileUseCase,
    getNotificationsUseCase: GetNotificationsUseCase,
) : ViewModel() {

    private val ptBr = Locale.forLanguageTag("pt-BR")
    private val selectedPeriod = MutableStateFlow(StatsPeriod.MONTH)
    private val query = MutableStateFlow("")

    val uiState = combine(
        getTransactionsUseCase(),
        observeProfileUseCase(),
        getNotificationsUseCase(),
        selectedPeriod,
        query,
    ) { transactions, profile, notifications, period, search ->
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val term = search.trim()

        val filteredByQuery = if (term.isEmpty()) transactions else transactions.filter {
            it.bankName.contains(term, ignoreCase = true) ||
                it.merchant.contains(term, ignoreCase = true) ||
                it.description.contains(term, ignoreCase = true)
        }

        val periodTransactions = filteredByQuery.filter { tx ->
            val date = tx.localDate(zone)
            when (period) {
                StatsPeriod.DAY -> date == today
                StatsPeriod.WEEK -> !date.isBefore(today.minusDays(6)) && !date.isAfter(today)
                StatsPeriod.MONTH -> YearMonth.from(date) == YearMonth.from(today)
                StatsPeriod.YEAR -> date.year == today.year
            }
        }

        val income = periodTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }
        val expense = periodTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }

        val accounts = periodTransactions
            .groupBy { it.bankName.ifBlank { "Geral" } }
            .map { (bank, items) ->
                val bIn = items.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }
                val bOut = items.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }
                AccountSummary(bankName = bank, balanceCents = bIn - bOut, transactionCount = items.size)
            }
            .sortedByDescending { abs(it.balanceCents) }

        StatisticsUiState(
            isLoading = false,
            userName = profile.name,
            hasUnreadNotifications = notifications.any { !it.isRead },
            selectedPeriod = period,
            query = search,
            incomeCents = income,
            expenseCents = expense,
            balanceCents = income - expense,
            chartPoints = buildPoints(filteredByQuery, period, today, zone),
            accounts = accounts,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatisticsUiState())

    fun selectPeriod(period: StatsPeriod) = selectedPeriod.update { period }
    fun updateQuery(value: String) = query.update { value }

    private fun buildPoints(
        transactions: List<FinancialTransaction>,
        period: StatsPeriod,
        today: LocalDate,
        zone: ZoneId,
    ): List<LineChartPoint> = when (period) {
        StatsPeriod.DAY -> {
            val todayTx = transactions.filter { it.localDate(zone) == today }
            val buckets = listOf(0..5, 6..11, 12..17, 18..23)
            val labels = listOf("0h", "6h", "12h", "18h")
            buckets.mapIndexed { idx, hours ->
                val inBucket = todayTx.filter {
                    Instant.ofEpochMilli(it.timestamp).atZone(zone).hour in hours
                }
                LineChartPoint(
                    label = labels[idx],
                    primaryCents = inBucket.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents },
                    secondaryCents = inBucket.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents },
                )
            }
        }
        StatsPeriod.WEEK -> {
            (6 downTo 0).map { offset ->
                val day = today.minusDays(offset.toLong())
                val dayTx = transactions.filter { it.localDate(zone) == day }
                LineChartPoint(
                    label = day.dayOfWeek.getDisplayName(TextStyle.SHORT, ptBr).replace(".", "").take(3),
                    primaryCents = dayTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents },
                    secondaryCents = dayTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents },
                )
            }
        }
        StatsPeriod.MONTH -> {
            val currentMonth = YearMonth.from(today)
            val monthTx = transactions.filter { YearMonth.from(it.localDate(zone)) == currentMonth }
            listOf(1..7, 8..14, 15..21, 22..currentMonth.lengthOfMonth()).mapIndexed { idx, range ->
                val inWeek = monthTx.filter { it.localDate(zone).dayOfMonth in range }
                LineChartPoint(
                    label = "S${idx + 1}",
                    primaryCents = inWeek.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents },
                    secondaryCents = inWeek.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents },
                )
            }
        }
        StatsPeriod.YEAR -> {
            (5 downTo 0).map { offset ->
                val ym = YearMonth.from(today).minusMonths(offset.toLong())
                val ymTx = transactions.filter { YearMonth.from(it.localDate(zone)) == ym }
                LineChartPoint(
                    label = ym.month.getDisplayName(TextStyle.SHORT, ptBr).replace(".", "").take(3),
                    primaryCents = ymTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents },
                    secondaryCents = ymTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents },
                )
            }
        }
    }

    private fun FinancialTransaction.localDate(zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
}
