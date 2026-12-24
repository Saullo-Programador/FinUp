package com.example.finup.presentation.statistics

import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.model.UserProfile
import com.example.finup.domain.usecase.GetNotificationsUseCase
import com.example.finup.domain.usecase.GetTransactionsUseCase
import com.example.finup.domain.usecase.ObserveProfileUseCase
import com.example.finup.testing.FakeNotificationRepository
import com.example.finup.testing.FakeProfileRepository
import com.example.finup.testing.FakeTransactionRepository
import com.example.finup.testing.MainDispatcherRule
import com.example.finup.testing.observeWith
import com.example.finup.testing.testNotification
import com.example.finup.testing.testTransaction
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StatisticsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `calcula totais conta dados de perfil e notificao nao lida`() = runTest {
        val today = LocalDate.now(ZoneId.systemDefault())
            .atTime(12, 0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val old = today - 2L * 365L * 24L * 60L * 60L * 1000L
        val txRepo = FakeTransactionRepository(
            listOf(
                testTransaction(
                    "t1",
                    amountCents = 10_000L,
                    type = TransactionType.INCOME,
                    merchant = "Empresa",
                    bankName = "Nubank",
                    timestamp = today,
                ),
                testTransaction(
                    "t2",
                    amountCents = 2_500L,
                    type = TransactionType.EXPENSE,
                    merchant = "Mercado",
                    bankName = "Inter",
                    timestamp = today,
                ),
                testTransaction(
                    "antiga",
                    amountCents = 99_999L,
                    type = TransactionType.EXPENSE,
                    merchant = "Antigo",
                    timestamp = old,
                ),
            )
        )
        val profileRepo = FakeProfileRepository(UserProfile("Ana", "ana@email.com"))
        val notifRepo = FakeNotificationRepository(listOf(testNotification(isRead = false)))
        val viewModel = createViewModel(txRepo, profileRepo, notifRepo)
        val state = viewModel.uiState.observeWith(mainDispatcherRule.testDispatcher)

        try {
            assertFalse(state.value.isLoading)
            assertEquals("Ana", state.value.userName)
            assertTrue(state.value.hasUnreadNotifications)
            assertEquals(10_000L, state.value.incomeCents)
            assertEquals(2_500L, state.value.expenseCents)
            assertEquals(7_500L, state.value.balanceCents)
            assertEquals(2, state.value.accounts.size)
            assertEquals(4, state.value.chartPoints.size)

            viewModel.selectPeriod(StatsPeriod.DAY)
            assertEquals(7_500L, state.value.balanceCents)
            assertEquals(4, state.value.chartPoints.size)

            viewModel.updateQuery("Mercado")
            assertEquals(0L, state.value.incomeCents)
            assertEquals(2_500L, state.value.expenseCents)
            assertEquals(1, state.value.accounts.size)
            assertEquals("Inter", state.value.accounts.single().bankName)
        } finally {
            state.close()
        }
    }

    @Test
    fun `periodo semana e ano geram pontos de grafico e consideram leitura`() = runTest {
        val today = LocalDate.now(ZoneId.systemDefault())
            .atTime(10, 0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val txRepo = FakeTransactionRepository(listOf(testTransaction(timestamp = today)))
        val notifRepo = FakeNotificationRepository(listOf(testNotification(isRead = true)))
        val viewModel = createViewModel(txRepo, FakeProfileRepository(), notifRepo)
        val state = viewModel.uiState.observeWith(mainDispatcherRule.testDispatcher)

        try {
            assertFalse(state.value.hasUnreadNotifications)

            viewModel.selectPeriod(StatsPeriod.WEEK)
            assertEquals(7, state.value.chartPoints.size)

            viewModel.selectPeriod(StatsPeriod.YEAR)
            assertEquals(6, state.value.chartPoints.size)
            assertEquals(1000L, state.value.expenseCents)
        } finally {
            state.close()
        }
    }

    private fun createViewModel(
        txRepo: FakeTransactionRepository,
        profileRepo: FakeProfileRepository,
        notifRepo: FakeNotificationRepository,
    ) = StatisticsViewModel(
        getTransactionsUseCase = GetTransactionsUseCase(txRepo),
        observeProfileUseCase = ObserveProfileUseCase(profileRepo),
        getNotificationsUseCase = GetNotificationsUseCase(notifRepo),
    )
}
