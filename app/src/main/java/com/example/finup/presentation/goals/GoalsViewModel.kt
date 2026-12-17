package com.example.finup.presentation.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.usecase.ObserveGoalsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class GoalsViewModel @Inject constructor(
    observeGoalsUseCase: ObserveGoalsUseCase,
) : ViewModel() {

    val uiState = observeGoalsUseCase()
        .map { GoalsUiState(isLoading = false, goals = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalsUiState())
}
