package com.example.finup.presentation.goals

import com.example.finup.domain.model.Goal
import com.example.finup.domain.model.GoalIcon
import com.example.finup.domain.usecase.ObserveGoalsUseCase
import com.example.finup.testing.FakeGoalRepository
import com.example.finup.testing.MainDispatcherRule
import com.example.finup.testing.observeWith
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GoalsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `uiState expoe metas e total economizado`() {
        val goals = listOf(
            Goal("g1", "Viagem", GoalIcon.TRAVEL, LocalDate.of(2026, 12, 31), 20_000L, 100_000L),
            Goal("g2", "Reserva", GoalIcon.SHIELD, null, 5_000L, 10_000L),
        )
        val viewModel = GoalsViewModel(ObserveGoalsUseCase(FakeGoalRepository(goals)))
        val state = viewModel.uiState.observeWith(mainDispatcherRule.testDispatcher)

        try {
            assertFalse(state.value.isLoading)
            assertEquals(goals, state.value.goals)
            assertEquals(25_000L, state.value.totalSavedCents)
            assertTrue(GoalsUiState().isLoading)
            assertEquals(0L, GoalsUiState().totalSavedCents)
        } finally {
            state.close()
        }
    }
}
