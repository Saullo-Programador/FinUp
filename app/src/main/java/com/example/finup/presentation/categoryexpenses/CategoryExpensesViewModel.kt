package com.example.finup.presentation.categoryexpenses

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
import javax.inject.Inject
import com.example.finup.domain.model.TransactionType

data class CategoryExpenseItem(
    val name: String,
    val colorHex: String,
    val totalCents: Long,
)

data class CategoryExpensesUiState(
    val isLoading: Boolean = true,
    val monthLabel: String = "",
    val totalExpenseCents: Long = 0L,
    val categories: List<CategoryExpenseItem> = emptyList(),
)

@HiltViewModel
class CategoryExpensesViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
) : ViewModel() {
    val uiState: StateFlow<CategoryExpensesUiState> = transactionRepository.observeTransactions()
        .map { txs -> buildState(txs) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoryExpensesUiState())

    private fun buildState(txs: List<FinancialTransaction>): CategoryExpensesUiState {
        val now = LocalDate.now()
        val zone = ZoneId.systemDefault()
        val monthTx = txs.filter {
            val d = Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate()
            d.year == now.year && d.month == now.month && it.type == TransactionType.EXPENSE
        }
        val grouped = monthTx.groupBy { it.description.ifBlank { "Outros" } }
            .map { (name, list) ->
                CategoryExpenseItem(
                    name = name,
                    colorHex = "",
                    totalCents = list.sumOf { kotlin.math.abs(it.amountCents) },
                )
            }
            .sortedByDescending { it.totalCents }
        val monthLabel = now.month.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.forLanguageTag("pt-BR"))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.forLanguageTag("pt-BR")) else it.toString() } + " " + now.year
        return CategoryExpensesUiState(
            isLoading = false,
            monthLabel = monthLabel,
            totalExpenseCents = grouped.sumOf { it.totalCents },
            categories = grouped,
        )
    }
}
