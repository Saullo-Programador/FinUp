package com.example.finup.domain.usecase

import com.example.finup.domain.repository.NotificationRepository
import com.example.finup.domain.repository.TransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Reprocessa as notificações já salvas para gerar transações que ainda não
 * existem (útil após atualizar o parser ou na primeira execução desta versão).
 */
class SyncTransactionsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val transactionRepository: TransactionRepository,
    private val parseBankNotificationUseCase: ParseBankNotificationUseCase
) {
    suspend operator fun invoke() {
        val notifications = notificationRepository.observeNotifications().first()
        val transactions = notifications.mapNotNull { parseBankNotificationUseCase(it) }
        transactionRepository.upsertAll(transactions)
    }
}
