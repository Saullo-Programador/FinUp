package com.example.finup.presentation.notifications

import com.example.finup.domain.model.AppNotification

data class NotificationsUiState(
    val notifications: List<AppNotification> = emptyList(),
    val isLoading: Boolean = true
)
