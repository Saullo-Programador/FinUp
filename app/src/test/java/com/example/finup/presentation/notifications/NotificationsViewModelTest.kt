package com.example.finup.presentation.notifications

import com.example.finup.domain.usecase.ClearNotificationsUseCase
import com.example.finup.domain.usecase.GetNotificationsUseCase
import com.example.finup.domain.usecase.MarkNotificationsReadUseCase
import com.example.finup.testing.FakeNotificationRepository
import com.example.finup.testing.MainDispatcherRule
import com.example.finup.testing.observeWith
import com.example.finup.testing.testNotification
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NotificationsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `uiState reflete notificacoes do repositorio`() = runTest {
        val repo = FakeNotificationRepository(
            initial = listOf(testNotification("n1"), testNotification("n2")),
        )
        val viewModel = createViewModel(repo)
        val state = viewModel.uiState.observeWith(mainDispatcherRule.testDispatcher)

        try {
            assertFalse(state.value.isLoading)
            assertEquals(2, state.value.notifications.size)
        } finally {
            state.close()
        }
    }

    @Test
    fun `markAsRead markAllAsRead e clearHistory delegam ao repositorio`() = runTest {
        val repo = FakeNotificationRepository(
            initial = listOf(testNotification("n1"), testNotification("n2")),
        )
        val viewModel = createViewModel(repo)
        val state = viewModel.uiState.observeWith(mainDispatcherRule.testDispatcher)

        try {
            viewModel.markAsRead("n1")
            assertTrue(repo.items["n1"]!!.isRead)
            assertFalse(repo.items["n2"]!!.isRead)

            viewModel.markAllAsRead()
            assertTrue(repo.items.values.all { it.isRead })

            viewModel.clearHistory()
            assertTrue(state.value.notifications.isEmpty())
        } finally {
            state.close()
        }
    }

    private fun createViewModel(repo: FakeNotificationRepository) = NotificationsViewModel(
        getNotificationsUseCase = GetNotificationsUseCase(repo),
        clearNotificationsUseCase = ClearNotificationsUseCase(repo),
        markNotificationsReadUseCase = MarkNotificationsReadUseCase(repo),
    )
}
