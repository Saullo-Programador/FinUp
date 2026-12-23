package com.example.finup.presentation.home

import com.example.finup.domain.model.HomeSummary

data class HomeUiState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val hasUnreadNotifications: Boolean = false,
    val totalGoalSavedCents: Long = 0L,
    val totalGoalTargetCents: Long = 0L,
    val activeGoalsCount: Int = 0,
    val dateLabel: String = "",
    val monthLabel: String = "",
    val isBalanceVisible: Boolean = true,
    val summary: HomeSummary? = null,
) {
    val goalProgress: Float
        get() = if (totalGoalTargetCents <= 0L) 0f else (totalGoalSavedCents.toFloat() / totalGoalTargetCents).coerceIn(0f, 1f)
    val goalPercent: Int get() = (goalProgress * 100).toInt()
}
