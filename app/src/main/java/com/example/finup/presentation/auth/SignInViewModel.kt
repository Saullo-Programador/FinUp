package com.example.finup.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.usecase.CompleteBiometricLoginUseCase
import com.example.finup.domain.usecase.ObserveAuthSessionUseCase
import com.example.finup.domain.usecase.ObserveSettingsUseCase
import com.example.finup.domain.usecase.SignInUseCase
import com.example.finup.domain.model.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SignInUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
)

@HiltViewModel
class SignInViewModel @Inject constructor(
    observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    observeSettingsUseCase: ObserveSettingsUseCase,
    private val signInUseCase: SignInUseCase,
    private val completeBiometricLoginUseCase: CompleteBiometricLoginUseCase,
) : ViewModel() {

    val session = observeAuthSessionUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val settings = observeSettingsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState = _uiState.asStateFlow()

    fun prefillUsername(username: String) {
        _uiState.update { state ->
            if (state.username.isBlank()) state.copy(username = username) else state
        }
    }

    fun onUsernameChange(value: String) = _uiState.update { it.copy(username = value, error = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun signIn() {
        val state = _uiState.value
        if (state.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            runCatching { signInUseCase(state.username, state.password) }
                .onSuccess { _uiState.update { it.copy(isLoading = false, isSuccess = true) } }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Não foi possível entrar")
                    }
                }
        }
    }

    fun onBiometricSuccess() {
        viewModelScope.launch {
            runCatching { completeBiometricLoginUseCase() }
                .onSuccess { _uiState.update { it.copy(isSuccess = true) } }
                .onFailure { e -> _uiState.update { it.copy(error = e.message ?: "Falha na biometria") } }
        }
    }
}
