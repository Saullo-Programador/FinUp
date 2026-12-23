package com.example.finup.presentation.accountdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AccountDetailUiState(
    val bankName: String = "",
    val transactions: List<FinancialTransaction> = emptyList(),
    val balanceCents: Long = 0L,
    val isLoading: Boolean = true,
)

@HiltViewModel
class AccountDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    transactionRepository: TransactionRepository,
) : ViewModel() {
    private val bankName: String = savedStateHandle.get<String>("bankName").orEmpty()

    val uiState: StateFlow<AccountDetailUiState> = transactionRepository.observeTransactions()
        .map { all ->
            val filtered = all.filter { it.bankName.equals(bankName, ignoreCase = true) }
                .sortedByDescending { it.timestamp }
            val balance = filtered.sumOf {
                if (it.type == com.example.finup.domain.model.TransactionType.INCOME) it.amountCents else -it.amountCents
            }
            AccountDetailUiState(
                bankName = bankName,
                transactions = filtered,
                balanceCents = balance,
                isLoading = false,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountDetailUiState(bankName = bankName))
}
