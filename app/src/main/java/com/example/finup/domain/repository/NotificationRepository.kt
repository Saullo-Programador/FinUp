package com.example.finup.domain.repository

import com.example.finup.domain.model.AppNotification
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de persistência das notificações bancárias.
 */
interface NotificationRepository {

    fun observeNotifications(): Flow<List<AppNotification>>

    suspend fun save(notification: AppNotification)

    suspend fun markAsRead(id: String)

    suspend fun markAllAsRead()

    suspend fun remove(id: String)

    suspend fun clear()

    /**
     * Remove notificações mais antigas que [cutoffTimestamp] e mantém no máximo
     * [maxItems] registros, evitando que o banco local cresça indefinidamente.
     */
    suspend fun prune(cutoffTimestamp: Long, maxItems: Int)
}
