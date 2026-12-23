package com.example.finup.domain.usecase

import com.example.finup.domain.repository.NotificationRepository
import javax.inject.Inject

class MarkNotificationsReadUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
) {
    suspend fun markOne(id: String) = notificationRepository.markAsRead(id)
    suspend fun markAll() = notificationRepository.markAllAsRead()
}
