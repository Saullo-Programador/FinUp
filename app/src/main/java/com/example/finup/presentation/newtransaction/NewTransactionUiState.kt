package com.example.finup.presentation.newtransaction

import com.example.finup.domain.model.PaymentMethod
import com.example.finup.domain.model.TransactionType
import java.time.LocalDate

data class NewTransactionUiState(
    val type: TransactionType = TransactionType.INCOME,
    val amountCents: Long = 0,
    val description: String = "",
    val date: LocalDate = LocalDate.now(),
    val category: String? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.PIX,
    val installments: Int = 1,
    val account: String? = null,
    val notes: String = "",
    val errors: FormErrors = FormErrors(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
) {
    val categories: List<String>
        get() = when (type) {
            TransactionType.INCOME -> listOf("Salário", "Freelance", "Investimentos", "Transferência", "Outros")
            TransactionType.EXPENSE -> listOf("Alimentação", "Transporte", "Moradia", "Assinatura", "Lazer", "Outros")
        }

    val accounts: List<String> get() = listOf("Conta corrente", "Poupança", "Carteira")

    val canInstall: Boolean get() = paymentMethod == PaymentMethod.CREDIT
}

data class FormErrors(
    val amount: String? = null,
    val description: String? = null,
    val category: String? = null,
    val account: String? = null,
) {
    val hasAny: Boolean
        get() = listOf(amount, description, category, account).any { it != null }
}
