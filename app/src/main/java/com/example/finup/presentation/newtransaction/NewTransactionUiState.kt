package com.example.finup.presentation.newtransaction

import com.example.finup.domain.model.CategoryIconKey
import com.example.finup.domain.model.CategoryPalette
import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.domain.model.PaymentMethod
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.model.defaultCategories
import java.time.LocalDate

data class NewTransactionUiState(
    val type: TransactionType = TransactionType.INCOME,
    val amountCents: Long = 0,
    val description: String = "",
    val date: LocalDate = LocalDate.now(),
    val category: CategoryTransaction? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.PIX,
    val installments: Int = 1,
    val account: String? = null,
    val notes: String = "",
    val savedCategories: List<CategoryTransaction> = emptyList(),
    val isCategorySheetVisible: Boolean = false,
    val newCategory: NewCategoryDraft = NewCategoryDraft(),
    val errors: FormErrors = FormErrors(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isEdit: Boolean = false,
) {
    /** Categorias padrão + categorias criadas, filtradas pelo tipo da transação. */
    val availableCategories: List<CategoryTransaction>
        get() = (defaultCategories + savedCategories).filter { it.type == type }

    val accounts: List<String> get() = listOf("Conta corrente", "Poupança", "Carteira")

    val canInstall: Boolean get() = paymentMethod == PaymentMethod.CREDIT
}

data class NewCategoryDraft(
    val name: String = "",
    val iconKey: CategoryIconKey = CategoryIconKey.CATEGORY,
    val colorHex: String = CategoryPalette.GREEN,
    val type: TransactionType = TransactionType.INCOME,
    val nameError: String? = null,
    val isSaving: Boolean = false,
)

data class FormErrors(
    val amount: String? = null,
    val description: String? = null,
    val category: String? = null,
    val account: String? = null,
) {
    val hasAny: Boolean
        get() = listOf(amount, description, category, account).any { it != null }
}
