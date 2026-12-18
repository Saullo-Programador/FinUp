package com.example.finup.domain.usecase

import com.example.finup.domain.model.AppNotification
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.repository.NotificationRepository
import com.example.finup.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Guarda uma notificação bancária, tenta extrair uma transação financeira
 * (valor/tipo/estabelecimento) e aplica a política de retenção do histórico.
 */
class SaveNotificationUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val transactionRepository: TransactionRepository,
    private val parseBankNotificationUseCase: ParseBankNotificationUseCase
) {

    suspend operator fun invoke(notification: AppNotification): FinancialTransaction? {
        notificationRepository.save(notification)

        val transaction = parseBankNotificationUseCase(notification)
        if (transaction != null) {
            transactionRepository.upsert(transaction)
        }

        notificationRepository.prune(
            cutoffTimestamp = notification.timestamp - RETENTION_MILLIS,
            maxItems = MAX_STORED_NOTIFICATIONS
        )
        return transaction
    }

    companion object {
        /** Histórico de 30 dias. */
        private const val RETENTION_MILLIS = 30L * 24 * 60 * 60 * 1000

        /** Limite rígido para o banco local não crescer indefinidamente. */
        const val MAX_STORED_NOTIFICATIONS = 500
    }
}
