package com.example.finup.presentation.core

enum class TransactionType(
    val label: String
) {
    INCOME("Receita"),
    EXPENSE("Despesa")
}

enum class PaymentMethod(
    val label: String
) {
    PIX("Pix"),
    CREDIT_CARD("Cartão de crédito"),
    DEBIT_CARD("Cartão de débito"),
    CASH("Dinheiro"),
    BANK_TRANSFER("Transferência"),
    BOLETO("Boleto")
}

enum class FinanceMessageType {
    SUCCESS,
    ERROR,
    WARNING,
    INFO
}

data class TransactionUiModel(
    val id: String,
    val description: String,
    val category: String,
    val amount: Double,
    val date: String,
    val type: TransactionType
)

data class FinanceCategory(
    val id: String,
    val name: String
)

val defaultFinanceCategories = listOf(
    FinanceCategory("food", "Alimentação"),
    FinanceCategory("transport", "Transporte"),
    FinanceCategory("home", "Moradia"),
    FinanceCategory("health", "Saúde"),
    FinanceCategory("education", "Educação"),
    FinanceCategory("leisure", "Lazer"),
    FinanceCategory("shopping", "Compras"),
    FinanceCategory("salary", "Salário"),
    FinanceCategory("investment", "Investimentos"),
    FinanceCategory("other", "Outros")
)
