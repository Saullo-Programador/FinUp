package com.example.finup.domain.usecase

import com.example.finup.domain.repository.NotificationRepository
import javax.inject.Inject

class ClearNotificationsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {

    suspend operator fun invoke() {
        notificationRepository.clear()
    }
}
