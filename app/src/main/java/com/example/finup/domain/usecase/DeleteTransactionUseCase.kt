package com.example.finup.domain.usecase

import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Remove a transação do extrato. A notificação de origem também é removida
 * para que a sincronização não recrie a transação apagada.
 */
class DeleteTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val removeNotificationUseCase: RemoveNotificationUseCase,
) {
    suspend operator fun invoke(transaction: FinancialTransaction) {
        transactionRepository.deleteById(transaction.id)
        if (transaction.sourceNotificationId.isNotBlank()) {
            removeNotificationUseCase(transaction.sourceNotificationId)
        }
    }
}
