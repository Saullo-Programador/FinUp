package com.example.finup.presentation.statement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.usecase.GetTransactionsUseCase
import com.example.finup.domain.usecase.SyncTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class StatementViewModel @Inject constructor(
    getTransactionsUseCase: GetTransactionsUseCase,
    private val syncTransactionsUseCase: SyncTransactionsUseCase
) : ViewModel() {

    val uiState: StateFlow<StatementUiState> = getTransactionsUseCase()
        .map { transactions -> StatementUiState(transactions = transactions, isLoading = false) }
        .onStart { emit(StatementUiState(isLoading = true)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatementUiState()
        )

    init {
        viewModelScope.launch {
            runCatching { syncTransactionsUseCase() }
        }
    }
}
