package com.example.finup.presentation.newtransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.NewTransaction
import com.example.finup.domain.model.PaymentMethod
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.usecase.SaveManualTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class NewTransactionViewModel @Inject constructor(
    private val saveManualTransactionUseCase: SaveManualTransactionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewTransactionUiState())
    val uiState = _uiState.asStateFlow()

    fun onTypeChange(type: TransactionType) = _uiState.update {
        if (it.type == type) it else it.copy(type = type, category = null)
    }

    fun onAmountChange(cents: Long) = _uiState.update {
        it.copy(amountCents = cents, errors = it.errors.copy(amount = null))
    }

    fun onDescriptionChange(value: String) = _uiState.update {
        it.copy(description = value, errors = it.errors.copy(description = null))
    }

    fun onDateChange(date: LocalDate) = _uiState.update { it.copy(date = date) }

    fun onCategoryChange(category: String) = _uiState.update {
        it.copy(category = category, errors = it.errors.copy(category = null))
    }

    fun onPaymentMethodChange(method: PaymentMethod) = _uiState.update {
        it.copy(
            paymentMethod = method,
            installments = if (method == PaymentMethod.CREDIT) it.installments else 1,
        )
    }

    fun onInstallmentsChange(value: Int) = _uiState.update { it.copy(installments = value) }

    fun onAccountChange(account: String) = _uiState.update {
        it.copy(account = account, errors = it.errors.copy(account = null))
    }

    fun onNotesChange(value: String) = _uiState.update { it.copy(notes = value) }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isSaved) return

        val errors = FormErrors(
            amount = "Informe um valor".takeIf { state.amountCents <= 0 },
            description = "Informe a descrição".takeIf { state.description.isBlank() },
            category = "Selecione a categoria".takeIf { state.category == null },
            account = "Selecione a conta".takeIf { state.account == null },
        )
        if (errors.hasAny) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            runCatching {
                saveManualTransactionUseCase(
                    NewTransaction(
                        type = state.type,
                        amountCents = state.amountCents,
                        description = state.description.trim(),
                        date = state.date,
                        category = state.category!!,
                        paymentMethod = state.paymentMethod,
                        installments = state.installments,
                        account = state.account!!,
                        notes = state.notes.trim(),
                    ),
                )
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            }.onFailure {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun reset() {
        _uiState.value = NewTransactionUiState()
    }
}
