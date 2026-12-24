package com.example.finup.presentation.statement

import com.example.finup.domain.usecase.DeleteTransactionUseCase
import com.example.finup.domain.usecase.GetTransactionsUseCase
import com.example.finup.domain.usecase.ParseBankNotificationUseCase
import com.example.finup.domain.usecase.RemoveNotificationUseCase
import com.example.finup.domain.usecase.SyncTransactionsUseCase
import com.example.finup.testing.FakeNotificationRepository
import com.example.finup.testing.FakeTransactionRepository
import com.example.finup.testing.MainDispatcherRule
import com.example.finup.testing.observeWith
import com.example.finup.testing.testNotification
import com.example.finup.testing.testTransaction
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StatementViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `selecao alterna e confirma exclusao da transacao e notificacao de origem`() = runTest {
        val tx = testTransaction("n1")
        val txRepo = FakeTransactionRepository(listOf(tx))
        val notifRepo = FakeNotificationRepository(listOf(testNotification("n1")))
        val viewModel = createViewModel(txRepo, notifRepo)
        val state = viewModel.uiState.observeWith(mainDispatcherRule.testDispatcher)

        try {
            viewModel.onTransactionClick(tx)
            assertEquals("n1", state.value.selectedTransaction?.id)

            viewModel.onRequestDelete()
            assertTrue(state.value.isDeleteConfirmVisible)

            viewModel.onCancelDelete()
            assertFalse(state.value.isDeleteConfirmVisible)

            viewModel.onRequestDelete()
            viewModel.onConfirmDelete()

            assertTrue(txRepo.items.isEmpty())
            assertNull(notifRepo.items["n1"])
            assertNull(state.value.selectedTransaction)
        } finally {
            state.close()
        }
    }

    @Test
    fun `clicar na mesma transacao novamente fecha a selecao`() = runTest {
        val tx = testTransaction()
        val viewModel = createViewModel(FakeTransactionRepository(listOf(tx)), FakeNotificationRepository())
        val state = viewModel.uiState.observeWith(mainDispatcherRule.testDispatcher)

        try {
            viewModel.onTransactionClick(tx)
            assertEquals(tx, state.value.selectedTransaction)

            viewModel.onTransactionClick(tx)
            assertNull(state.value.selectedTransaction)
        } finally {
            state.close()
        }
    }

    @Test
    fun `init sincroniza notificacoes pendentes em transacoes`() = runTest {
        val txRepo = FakeTransactionRepository()
        val notifRepo = FakeNotificationRepository(listOf(testNotification("pendente")))
        createViewModel(txRepo, notifRepo)

        assertEquals(5000L, txRepo.items["pendente"]?.amountCents)
    }

    private fun createViewModel(
        txRepo: FakeTransactionRepository,
        notifRepo: FakeNotificationRepository,
    ) = StatementViewModel(
        getTransactionsUseCase = GetTransactionsUseCase(txRepo),
        deleteTransactionUseCase = DeleteTransactionUseCase(
            txRepo,
            RemoveNotificationUseCase(notifRepo),
        ),
        syncTransactionsUseCase = SyncTransactionsUseCase(
            notifRepo,
            txRepo,
            ParseBankNotificationUseCase(),
        ),
    )
}
