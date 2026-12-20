package com.example.finup.domain.usecase

import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.NewTransaction
import com.example.finup.domain.repository.TransactionRepository
import java.time.ZoneId
import javax.inject.Inject

/**
 * Atualiza uma transação existente preservando seu identificador.
 *
 * A notificação de origem é removida para que [SyncTransactionsUseCase] não
 * restaure os dados originais na próxima sincronização.
 */
class UpdateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val removeNotificationUseCase: RemoveNotificationUseCase,
) {
    suspend operator fun invoke(
        original: FinancialTransaction,
        changes: NewTransaction,
    ) {
        val timestamp = changes.date
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val description = buildString {
            append(changes.category.trim())
            append(" · ")
            append(changes.paymentMethod.label)
            if (changes.installments > 1) append(" ${changes.installments}x")
            if (changes.notes.isNotBlank()) {
                append(" · ")
                append(changes.notes.trim())
            }
        }

        val isManual = original.packageName == "manual"
        transactionRepository.upsert(
            original.copy(
                bankName = if (isManual) changes.account.trim() else original.bankName,
                amountCents = changes.amountCents,
                type = changes.type,
                merchant = changes.description.trim(),
                description = description,
                timestamp = timestamp,
            )
        )

        if (original.sourceNotificationId.isNotBlank()) {
            removeNotificationUseCase(original.sourceNotificationId)
        }
    }
}
