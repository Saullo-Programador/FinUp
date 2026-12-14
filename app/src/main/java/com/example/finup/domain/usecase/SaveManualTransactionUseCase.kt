package com.example.finup.domain.usecase

import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.NewTransaction
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.repository.TransactionRepository
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject

class SaveManualTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(transaction: NewTransaction) {
        val id = "manual-${UUID.randomUUID()}"
        val timestamp = transaction.date
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val description = buildString {
            append(transaction.category)
            append(" · ")
            append(transaction.paymentMethod.label)
            if (transaction.installments > 1) append(" ${transaction.installments}x")
            if (transaction.notes.isNotBlank()) {
                append(" · ")
                append(transaction.notes)
            }
        }

        transactionRepository.upsert(
            FinancialTransaction(
                id = id,
                sourceNotificationId = id,
                bankName = transaction.account,
                packageName = "manual",
                amountCents = transaction.amountCents,
                type = transaction.type,
                merchant = transaction.description,
                description = description,
                timestamp = timestamp,
                rawTitle = transaction.description,
                rawContent = transaction.notes,
            )
        )
    }
}
