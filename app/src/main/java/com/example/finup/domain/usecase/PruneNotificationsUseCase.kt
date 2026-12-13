package com.example.finup.domain.usecase

import com.example.finup.domain.repository.NotificationRepository
import javax.inject.Inject

/**
 * Aplica a retenção do histórico. Executado ao conectar o serviço de captura.
 */
class PruneNotificationsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {

    suspend operator fun invoke() {
        notificationRepository.prune(
            cutoffTimestamp = System.currentTimeMillis() - RETENTION_MILLIS,
            maxItems = SaveNotificationUseCase.MAX_STORED_NOTIFICATIONS
        )
    }

    private companion object {
        const val RETENTION_MILLIS = 30L * 24 * 60 * 60 * 1000
    }
}
