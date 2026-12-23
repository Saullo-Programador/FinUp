package com.example.finup.presentation.monthlybudget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import com.example.finup.domain.model.TransactionType
import kotlin.math.abs

data class MonthTotal(val label: String, val expenseCents: Long, val incomeCents: Long)
data class BudgetCategory(val name: String, val colorHex: String, val totalCents: Long)

data class MonthlyBudgetUiState(
    val isLoading: Boolean = true,
    val monthLabel: String = "",
    val spentCents: Long = 0L,
    val incomeCents: Long = 0L,
    val months: List<MonthTotal> = emptyList(),
    val categories: List<BudgetCategory> = emptyList(),
)

@HiltViewModel
class MonthlyBudgetViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
) : ViewModel() {
    val uiState: StateFlow<MonthlyBudgetUiState> = transactionRepository.observeTransactions()
        .map { build(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MonthlyBudgetUiState())

    private fun build(txs: List<FinancialTransaction>): MonthlyBudgetUiState {
        val zone = ZoneId.systemDefault()
        val now = LocalDate.now()
        val locale = Locale.forLanguageTag("pt-BR")
        val monthTx = txs.filter {
            val d = Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate()
            d.year == now.year && d.month == now.month
        }
        val spent = monthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }
        val income = monthTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }

        val months = (5 downTo 0).map { offset ->
            val m = now.minusMonths(offset.toLong())
            val mTx = txs.filter {
                val d = Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate()
                d.year == m.year && d.month == m.month
            }
            MonthTotal(
                label = m.month.getDisplayName(TextStyle.SHORT, locale).replace(".", "").replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() },
                expenseCents = mTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents },
                incomeCents = mTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents },
            )
        }

        val categories = monthTx.filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.description.ifBlank { "Outros" } }
            .map { (name, list) -> BudgetCategory(name, "", list.sumOf { it.amountCents }) }
            .sortedByDescending { it.totalCents }

        val monthLabel = now.month.getDisplayName(TextStyle.FULL, locale)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() } + " " + now.year

        return MonthlyBudgetUiState(
            isLoading = false,
            monthLabel = monthLabel,
            spentCents = spent,
            incomeCents = income,
            months = months,
            categories = categories,
        )
    }
}
