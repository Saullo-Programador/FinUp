package com.example.finup.presentation.home

import com.example.finup.domain.model.HomeSummary

data class HomeUiState(
    val isLoading: Boolean = true,
    val dateLabel: String = "",
    val monthLabel: String = "",
    val isBalanceVisible: Boolean = true,
    val summary: HomeSummary? = null,
)
