package com.example.finup.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.AppSettings
import com.example.finup.domain.usecase.LogoutUseCase
import com.example.finup.domain.usecase.ObserveSettingsUseCase
import com.example.finup.domain.usecase.ResetAppDataUseCase
import com.example.finup.domain.usecase.UpdateSettingsUseCase
import com.example.finup.domain.usecase.VerifyPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResetDataUiState(
    val isDialogVisible: Boolean = false,
    val password: String = "",
    val passwordVisible: Boolean = false,
    val error: String? = null,
    val isResetting: Boolean = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val verifyPasswordUseCase: VerifyPasswordUseCase,
    private val resetAppDataUseCase: ResetAppDataUseCase,
) : ViewModel() {

    val settings = observeSettingsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    private val _resetState = MutableStateFlow(ResetDataUiState())
    val resetState: StateFlow<ResetDataUiState> = _resetState.asStateFlow()

    fun onDarkThemeChange(value: Boolean) = update { it.copy(darkTheme = value) }

    fun onThemePreferenceChange(value: Boolean?) = update { it.copy(darkTheme = value) }

    fun onGoalRemindersChange(value: Boolean) = update { it.copy(goalReminders = value) }

    fun onWeeklySummaryChange(value: Boolean) = update { it.copy(weeklySummary = value) }

    fun onBiometricChange(value: Boolean) = update { it.copy(biometricLock = value) }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onDone()
        }
    }

    fun showResetDialog() {
        _resetState.value = ResetDataUiState(isDialogVisible = true)
    }

    fun hideResetDialog() {
        if (_resetState.value.isResetting) return
        _resetState.value = ResetDataUiState()
    }

    fun onResetPasswordChange(value: String) {
        _resetState.value = _resetState.value.copy(password = value, error = null)
    }

    fun onResetPasswordVisibleChange() {
        _resetState.value = _resetState.value.copy(passwordVisible = !_resetState.value.passwordVisible)
    }

    fun resetWithPassword(onSuccess: () -> Unit) {
        val current = _resetState.value
        if (current.isResetting || current.password.isBlank()) {
            _resetState.value = current.copy(error = "Informe sua senha para confirmar")
            return
        }
        viewModelScope.launch {
            _resetState.value = current.copy(isResetting = true, error = null)
            val valid = verifyPasswordUseCase(current.password)
            if (!valid) {
                _resetState.value = current.copy(isResetting = false, error = "Senha incorreta")
                return@launch
            }
            resetAppDataUseCase()
            _resetState.value = ResetDataUiState()
            onSuccess()
        }
    }

    fun resetWithBiometrics(onSuccess: () -> Unit) {
        val current = _resetState.value
        if (current.isResetting) return
        viewModelScope.launch {
            _resetState.value = current.copy(isResetting = true, error = null)
            resetAppDataUseCase()
            _resetState.value = ResetDataUiState()
            onSuccess()
        }
    }

    private fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { updateSettingsUseCase(transform) }
    }
}
