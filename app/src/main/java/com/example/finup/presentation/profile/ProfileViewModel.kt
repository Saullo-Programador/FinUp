package com.example.finup.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.UserProfile
import com.example.finup.domain.usecase.ObserveProfileUseCase
import com.example.finup.domain.usecase.SaveProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeProfileUseCase: ObserveProfileUseCase,
    private val saveProfileUseCase: SaveProfileUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeProfileUseCase()
            .onEach { profile ->
                _uiState.update { state ->
                    if (state.isEditing) {
                        state.copy(profile = profile)
                    } else {
                        state.copy(
                            profile = profile,
                            draftName = profile.name,
                            draftEmail = profile.email,
                            draftPhone = profile.phone,
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onEditClick() = _uiState.update { state ->
        state.copy(
            isEditing = true,
            draftName = state.profile.name,
            draftEmail = state.profile.email,
            draftPhone = state.profile.phone,
            error = null,
        )
    }

    fun onDismissEdit() = _uiState.update { it.copy(isEditing = false, error = null) }

    fun onNameChange(value: String) = _uiState.update { it.copy(draftName = value, error = null) }

    fun onEmailChange(value: String) = _uiState.update { it.copy(draftEmail = value, error = null) }

    fun onPhoneChange(value: String) = _uiState.update { it.copy(draftPhone = value, error = null) }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return

        val error = when {
            state.draftName.isBlank() -> "Informe seu nome"
            state.draftEmail.isNotBlank() && !state.draftEmail.contains("@") -> "Informe um e-mail válido"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }

        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            runCatching {
                saveProfileUseCase(
                    UserProfile(
                        name = state.draftName,
                        email = state.draftEmail,
                        phone = state.draftPhone,
                    )
                )
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, isEditing = false) }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = throwable.message ?: "Não foi possível salvar os dados",
                    )
                }
            }
        }
    }
}
