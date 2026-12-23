package com.example.finup.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.usecase.ClearNotificationsUseCase
import com.example.finup.domain.usecase.GetNotificationsUseCase
import com.example.finup.domain.usecase.MarkNotificationsReadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    getNotificationsUseCase: GetNotificationsUseCase,
    private val clearNotificationsUseCase: ClearNotificationsUseCase,
    private val markNotificationsReadUseCase: MarkNotificationsReadUseCase,
) : ViewModel() {

    val uiState: StateFlow<NotificationsUiState> = getNotificationsUseCase()
        .map { notifications ->
            NotificationsUiState(notifications = notifications, isLoading = false)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NotificationsUiState()
        )

    fun markAsRead(id: String) {
        viewModelScope.launch { markNotificationsReadUseCase.markOne(id) }
    }

    fun markAllAsRead() {
        viewModelScope.launch { markNotificationsReadUseCase.markAll() }
    }

    fun clearHistory() {
        viewModelScope.launch { clearNotificationsUseCase() }
    }
}
