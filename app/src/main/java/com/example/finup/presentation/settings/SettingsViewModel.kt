package com.example.finup.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.AppSettings
import com.example.finup.domain.usecase.LogoutUseCase
import com.example.finup.domain.usecase.ObserveSettingsUseCase
import com.example.finup.domain.usecase.UpdateSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    val settings = observeSettingsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun onDarkThemeChange(value: Boolean) = update { it.copy(darkTheme = value) }

    fun onGoalRemindersChange(value: Boolean) = update { it.copy(goalReminders = value) }

    fun onWeeklySummaryChange(value: Boolean) = update { it.copy(weeklySummary = value) }

    fun onBiometricChange(value: Boolean) = update { it.copy(biometricLock = value) }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onDone()
        }
    }

    private fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { updateSettingsUseCase(transform) }
    }
}
