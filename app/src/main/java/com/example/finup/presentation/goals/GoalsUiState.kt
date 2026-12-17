package com.example.finup.presentation.goals

import com.example.finup.domain.model.Goal

data class GoalsUiState(
    val isLoading: Boolean = true,
    val goals: List<Goal> = emptyList(),
) {
    val totalSavedCents: Long get() = goals.sumOf { it.savedCents }
}
