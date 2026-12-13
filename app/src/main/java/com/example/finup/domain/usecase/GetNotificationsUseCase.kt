package com.example.finup.domain.usecase

import com.example.finup.domain.model.AppNotification
import com.example.finup.domain.repository.NotificationRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetNotificationsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {

    operator fun invoke(): Flow<List<AppNotification>> =
        notificationRepository.observeNotifications()
}
