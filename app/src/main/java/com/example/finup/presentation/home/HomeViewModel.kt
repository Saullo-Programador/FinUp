package com.example.finup.presentation.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.usecase.GetHomeSummaryUseCase
import com.example.finup.domain.usecase.GetNotificationsUseCase
import com.example.finup.domain.usecase.ObserveGoalsUseCase
import com.example.finup.domain.usecase.ObserveProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class HomeViewModel @Inject constructor(
    getHomeSummaryUseCase: GetHomeSummaryUseCase,
    observeProfileUseCase: ObserveProfileUseCase,
    observeGoalsUseCase: ObserveGoalsUseCase,
    getNotificationsUseCase: GetNotificationsUseCase,
) : ViewModel() {

    private val balanceVisible = MutableStateFlow(true)
    private val ptBr = Locale.forLanguageTag("pt-BR")

    private val dateLabel = LocalDate.now()
        .format(DateTimeFormatter.ofPattern("d MMM yyyy", ptBr))
        .replace(".", "")

    private val monthLabel = LocalDate.now()
        .format(DateTimeFormatter.ofPattern("MMMM", ptBr))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(ptBr) else it.toString() }

    val uiState = combine(
        getHomeSummaryUseCase(),
        observeProfileUseCase(),
        observeGoalsUseCase(),
        getNotificationsUseCase(),
        balanceVisible,
    ) { summary, profile, goals, notifications, visible ->
        HomeUiState(
            isLoading = false,
            userName = profile.name,
            hasUnreadNotifications = notifications.any { !it.isRead },
            totalGoalSavedCents = goals.sumOf { it.savedCents },
            totalGoalTargetCents = goals.sumOf { it.targetCents },
            activeGoalsCount = goals.size,
            dateLabel = dateLabel,
            monthLabel = monthLabel,
            isBalanceVisible = visible,
            summary = summary,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun toggleBalanceVisibility() = balanceVisible.update { !it }
}
