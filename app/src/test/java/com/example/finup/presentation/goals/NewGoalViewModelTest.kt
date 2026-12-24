package com.example.finup.presentation.goals

import com.example.finup.domain.model.GoalIcon
import com.example.finup.domain.usecase.SaveGoalUseCase
import com.example.finup.testing.FakeGoalRepository
import com.example.finup.testing.MainDispatcherRule
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NewGoalViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `save exibe erros quando nome ou valor sao invalidos`() = runTest {
        val repo = FakeGoalRepository()
        val viewModel = NewGoalViewModel(SaveGoalUseCase(repo))

        viewModel.save()

        assertEquals("Informe o nome da meta", viewModel.uiState.value.nameError)
        assertEquals("Informe o valor da meta", viewModel.uiState.value.targetError)
        assertTrue(repo.saved.isEmpty())

        viewModel.onNameChange("Viagem")
        viewModel.onTargetChange(5000)
        viewModel.save()

        assertNull(viewModel.uiState.value.nameError)
        assertNull(viewModel.uiState.value.targetError)
        assertEquals(1, repo.saved.size)
    }

    @Test
    fun `save persiste meta com nome trimado e valor minimo zero`() = runTest {
        val repo = FakeGoalRepository()
        val viewModel = NewGoalViewModel(SaveGoalUseCase(repo))
        val deadline = LocalDate.of(2026, 12, 31)

        viewModel.onNameChange("  Viagem  ")
        viewModel.onTargetChange(100_000L)
        viewModel.onSavedChange(-500L)
        viewModel.onDeadlineChange(deadline)
        viewModel.onIconChange(GoalIcon.TRAVEL)
        viewModel.save()

        val saved = repo.saved.single()
        assertTrue(saved.id.startsWith("goal-"))
        assertEquals("Viagem", saved.name)
        assertEquals(0L, saved.savedCents)
        assertEquals(100_000L, saved.targetCents)
        assertEquals(deadline, saved.deadline)
        assertEquals(GoalIcon.TRAVEL, saved.icon)
        assertTrue(viewModel.uiState.value.isSaved)
        assertFalse(viewModel.uiState.value.isSaving)

        // Não salva duas vezes
        viewModel.save()
        assertEquals(1, repo.saved.size)
    }
}
