package com.example.finup.data.repository

import com.example.finup.data.local.database.NotificationDao
import com.example.finup.data.mapper.toDomain
import com.example.finup.data.mapper.toEntity
import com.example.finup.domain.model.AppNotification
import com.example.finup.domain.repository.NotificationRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val notificationDao: NotificationDao
) : NotificationRepository {

    override fun observeNotifications(): Flow<List<AppNotification>> =
        notificationDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun save(notification: AppNotification) {
        notificationDao.upsert(notification.toEntity())
    }

    override suspend fun markAsRead(id: String) {
        notificationDao.markAsRead(id)
    }

    override suspend fun markAllAsRead() {
        notificationDao.markAllAsRead()
    }

    override suspend fun remove(id: String) {
        notificationDao.deleteById(id)
    }

    override suspend fun clear() {
        notificationDao.clear()
    }

    override suspend fun prune(cutoffTimestamp: Long, maxItems: Int) {
        notificationDao.deleteOlderThan(cutoffTimestamp)
        notificationDao.trimTo(maxItems)
    }
}
