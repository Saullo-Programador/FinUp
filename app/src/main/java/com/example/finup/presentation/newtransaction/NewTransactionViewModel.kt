package com.example.finup.presentation.newtransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.CategoryIconKey
import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.NewTransaction
import com.example.finup.domain.model.PaymentMethod
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.model.defaultCategories
import com.example.finup.domain.usecase.GetTransactionByIdUseCase
import com.example.finup.domain.usecase.ObserveCategoriesUseCase
import com.example.finup.domain.usecase.SaveCategoryUseCase
import com.example.finup.domain.usecase.SaveManualTransactionUseCase
import com.example.finup.domain.usecase.UpdateTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NewTransactionViewModel @Inject constructor(
    private val saveManualTransactionUseCase: SaveManualTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val getTransactionByIdUseCase: GetTransactionByIdUseCase,
    observeCategoriesUseCase: ObserveCategoriesUseCase,
    private val saveCategoryUseCase: SaveCategoryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewTransactionUiState())
    val uiState = _uiState.asStateFlow()

    private var editingTransaction: FinancialTransaction? = null

    init {
        viewModelScope.launch {
            _uiState
                .map { it.type }
                .distinctUntilChanged()
                .flatMapLatest { type -> observeCategoriesUseCase(type) }
                .collect { categories ->
                    _uiState.update { it.copy(savedCategories = categories) }
                }
        }
    }

    /** Carrega uma transação existente para edição. */
    fun loadTransaction(id: String) {
        if (editingTransaction?.id == id) return
        viewModelScope.launch {
            val transaction = getTransactionByIdUseCase(id) ?: return@launch
            editingTransaction = transaction
            val savedCategories = _uiState.value.savedCategories
            val allCategories = defaultCategories + savedCategories

            val categoryName = transaction.description
                .split(" · ")
                .firstOrNull()
                ?.takeIf { it.isNotBlank() }
            val category = allCategories.firstOrNull {
                it.name.equals(categoryName, ignoreCase = true) && it.type == transaction.type
            } ?: allCategories.firstOrNull { it.type == transaction.type }

            val details = transaction.description
            val paymentMethod = when {
                details.contains("Crédito", ignoreCase = true) -> PaymentMethod.CREDIT
                details.contains("Débito", ignoreCase = true) -> PaymentMethod.DEBIT
                details.contains("Dinheiro", ignoreCase = true) -> PaymentMethod.CASH
                else -> PaymentMethod.PIX
            }
            val installments = Regex("(\\d+)x", RegexOption.IGNORE_CASE)
                .find(details)
                ?.groupValues
                ?.get(1)
                ?.toIntOrNull()
                ?.coerceAtLeast(1)
                ?: 1
            val account = _uiState.value.accounts
                .firstOrNull { it.equals(transaction.bankName, ignoreCase = true) }
                ?: _uiState.value.accounts.first()

            _uiState.value = NewTransactionUiState(
                isEdit = true,
                type = transaction.type,
                amountCents = transaction.amountCents,
                description = transaction.merchant.ifBlank { transaction.description },
                date = Instant.ofEpochMilli(transaction.timestamp)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate(),
                category = category,
                paymentMethod = paymentMethod,
                installments = installments,
                account = account,
                savedCategories = savedCategories,
            )
        }
    }

    fun onTypeChange(type: TransactionType) = _uiState.update {
        if (it.type == type) it else it.copy(
            type = type,
            category = null,
            errors = it.errors.copy(category = null),
            newCategory = NewCategoryDraft(type = type),
        )
    }

    fun onAmountChange(cents: Long) = _uiState.update {
        it.copy(amountCents = cents, errors = it.errors.copy(amount = null))
    }

    fun onDescriptionChange(value: String) = _uiState.update {
        it.copy(description = value, errors = it.errors.copy(description = null))
    }

    fun onDateChange(date: LocalDate) = _uiState.update { it.copy(date = date) }

    fun onCategoryChange(category: CategoryTransaction) = _uiState.update {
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

    fun onOpenCategorySheet() = _uiState.update {
        it.copy(
            isCategorySheetVisible = true,
            newCategory = NewCategoryDraft(type = it.type),
        )
    }

    fun onCloseCategorySheet() = _uiState.update {
        it.copy(
            isCategorySheetVisible = false,
            newCategory = NewCategoryDraft(type = it.type),
        )
    }

    fun onNewCategoryNameChange(value: String) = _uiState.update {
        it.copy(newCategory = it.newCategory.copy(name = value, nameError = null))
    }

    fun onNewCategoryIconChange(iconKey: CategoryIconKey) = _uiState.update {
        it.copy(newCategory = it.newCategory.copy(iconKey = iconKey))
    }

    fun onNewCategoryColorChange(colorHex: String) = _uiState.update {
        it.copy(newCategory = it.newCategory.copy(colorHex = colorHex))
    }

    fun onNewCategoryTypeChange(type: TransactionType) = _uiState.update {
        it.copy(newCategory = it.newCategory.copy(type = type, nameError = null))
    }

    fun createCategory() {
        val state = _uiState.value
        if (state.newCategory.isSaving) return

        val name = state.newCategory.name.trim()
        val categoriesOfChosenType = (defaultCategories + state.savedCategories)
            .filter { it.type == state.newCategory.type }
        val error = when {
            name.isBlank() -> "Informe o nome da categoria"
            categoriesOfChosenType.any { it.name.equals(name, ignoreCase = true) } ->
                "Já existe uma categoria com esse nome"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(newCategory = it.newCategory.copy(nameError = error)) }
            return
        }

        val category = CategoryTransaction(
            id = "custom-${UUID.randomUUID()}",
            name = name,
            type = state.newCategory.type,
            iconKey = state.newCategory.iconKey,
            colorHex = state.newCategory.colorHex,
        )
        _uiState.update { it.copy(newCategory = it.newCategory.copy(isSaving = true, nameError = null)) }

        viewModelScope.launch {
            runCatching { saveCategoryUseCase(category) }
                .onSuccess {
                    _uiState.update { current ->
                        current.copy(
                            type = category.type,
                            category = category,
                            errors = current.errors.copy(category = null),
                            savedCategories = if (current.type == category.type) {
                                current.savedCategories + category
                            } else {
                                current.savedCategories
                            },
                            isCategorySheetVisible = false,
                            newCategory = NewCategoryDraft(type = category.type),
                        )
                    }
                }
                .onFailure {
                    _uiState.update { current ->
                        current.copy(
                            newCategory = current.newCategory.copy(
                                isSaving = false,
                                nameError = "Não foi possível salvar a categoria",
                            ),
                        )
                    }
                }
        }
    }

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

        val changes = NewTransaction(
            type = state.type,
            amountCents = state.amountCents,
            description = state.description.trim(),
            date = state.date,
            category = state.category!!.name,
            paymentMethod = state.paymentMethod,
            installments = state.installments,
            account = state.account!!,
            notes = state.notes.trim(),
        )

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            runCatching {
                val original = editingTransaction
                if (original != null) {
                    updateTransactionUseCase(original, changes)
                } else {
                    saveManualTransactionUseCase(changes)
                }
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            }.onFailure {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun reset() {
        editingTransaction = null
        _uiState.value = NewTransactionUiState()
    }
}
