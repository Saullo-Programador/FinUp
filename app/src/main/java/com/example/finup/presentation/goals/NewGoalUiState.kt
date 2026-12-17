package com.example.finup.presentation.goals

import com.example.finup.domain.model.GoalIcon
import java.time.LocalDate

data class NewGoalUiState(
    val name: String = "",
    val targetCents: Long = 0,
    val deadline: LocalDate? = null,
    val savedCents: Long = 0,
    val icon: GoalIcon = GoalIcon.STAR,
    val nameError: String? = null,
    val targetError: String? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
)
