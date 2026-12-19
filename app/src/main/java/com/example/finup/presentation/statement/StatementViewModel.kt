package com.example.finup.presentation.statement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.usecase.DeleteTransactionUseCase
import com.example.finup.domain.usecase.GetTransactionsUseCase
import com.example.finup.domain.usecase.SyncTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private data class StatementInteraction(
    val selectedTransactionId: String? = null,
    val isDeleteConfirmVisible: Boolean = false,
    val isDeleting: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class StatementViewModel @Inject constructor(
    getTransactionsUseCase: GetTransactionsUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val syncTransactionsUseCase: SyncTransactionsUseCase,
) : ViewModel() {

    private val _interaction = MutableStateFlow(StatementInteraction())

    val uiState: StateFlow<StatementUiState> = combine(
        getTransactionsUseCase()
            .map { transactions -> transactions to false }
            .onStart { emit(emptyList<FinancialTransaction>() to true) },
        _interaction,
    ) { (transactions, isLoading), interaction ->
        StatementUiState(
            transactions = transactions,
            isLoading = isLoading,
            selectedTransaction = transactions.firstOrNull { it.id == interaction.selectedTransactionId },
            isDeleteConfirmVisible = interaction.isDeleteConfirmVisible,
            isDeleting = interaction.isDeleting,
            error = interaction.error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatementUiState()
    )

    init {
        viewModelScope.launch {
            runCatching { syncTransactionsUseCase() }
        }
    }

    fun onTransactionClick(transaction: FinancialTransaction) {
        _interaction.update { current ->
            if (current.selectedTransactionId == transaction.id) {
                StatementInteraction()
            } else {
                StatementInteraction(selectedTransactionId = transaction.id)
            }
        }
    }

    fun onDismissSelection() {
        _interaction.value = StatementInteraction()
    }

    fun onRequestDelete() {
        if (_interaction.value.selectedTransactionId == null) return
        _interaction.update { it.copy(isDeleteConfirmVisible = true, error = null) }
    }

    fun onCancelDelete() {
        _interaction.update { it.copy(isDeleteConfirmVisible = false) }
    }

    fun onConfirmDelete() {
        val interaction = _interaction.value
        val transaction = uiState.value.transactions
            .firstOrNull { it.id == interaction.selectedTransactionId }
            ?: return
        if (interaction.isDeleting) return

        viewModelScope.launch {
            _interaction.update { it.copy(isDeleting = true, isDeleteConfirmVisible = true, error = null) }
            runCatching { deleteTransactionUseCase(transaction) }
                .onSuccess { _interaction.value = StatementInteraction() }
                .onFailure {
                    _interaction.update {
                        it.copy(
                            isDeleting = false,
                            error = "Não foi possível apagar a transação",
                        )
                    }
                }
        }
    }
}
