package com.example.finup.presentation.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.Goal
import com.example.finup.domain.model.GoalIcon
import com.example.finup.domain.usecase.SaveGoalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class NewGoalViewModel @Inject constructor(
    private val saveGoalUseCase: SaveGoalUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewGoalUiState())
    val uiState = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update {
        it.copy(name = value, nameError = null)
    }

    fun onTargetChange(cents: Long) = _uiState.update {
        it.copy(targetCents = cents, targetError = null)
    }

    fun onDeadlineChange(date: LocalDate) = _uiState.update { it.copy(deadline = date) }

    fun onSavedChange(cents: Long) = _uiState.update { it.copy(savedCents = cents) }

    fun onIconChange(icon: GoalIcon) = _uiState.update { it.copy(icon = icon) }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isSaved) return

        val nameError = if (state.name.isBlank()) "Informe o nome da meta" else null
        val targetError = if (state.targetCents <= 0) "Informe o valor da meta" else null
        if (nameError != null || targetError != null) {
            _uiState.update { it.copy(nameError = nameError, targetError = targetError) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            runCatching {
                saveGoalUseCase(
                    Goal(
                        id = "goal-${UUID.randomUUID()}",
                        name = state.name.trim(),
                        icon = state.icon,
                        deadline = state.deadline,
                        savedCents = state.savedCents.coerceAtLeast(0),
                        targetCents = state.targetCents,
                    )
                )
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            }.onFailure {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }
}
