package com.example.finup.domain.model

import java.time.LocalDate

enum class PaymentMethod(val label: String) {
    PIX("Pix"),
    CREDIT("Crédito"),
    DEBIT("Débito"),
    CASH("Dinheiro"),
}

data class NewTransaction(
    val type: TransactionType,
    val amountCents: Long,
    val description: String,
    val date: LocalDate,
    val category: String,
    val paymentMethod: PaymentMethod,
    val installments: Int,
    val account: String,
    val notes: String,
)
