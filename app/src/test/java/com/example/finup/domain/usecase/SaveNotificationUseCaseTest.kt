package com.example.finup.domain.usecase

import com.example.finup.domain.model.TransactionType
import com.example.finup.testing.FakeNotificationRepository
import com.example.finup.testing.FakeTransactionRepository
import com.example.finup.testing.testNotification
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveNotificationUseCaseTest {

    private val thirtyDaysMillis = 30L * 24 * 60 * 60 * 1000

    @Test
    fun `salva notificacao e cria transacao quando o texto e interpretavel`() = runTest {
        val notifRepo = FakeNotificationRepository()
        val txRepo = FakeTransactionRepository()
        val useCase = SaveNotificationUseCase(notifRepo, txRepo, ParseBankNotificationUseCase())

        val transaction = useCase(testNotification())

        assertNotNull(transaction)
        assertEquals(5000L, transaction!!.amountCents)
        assertEquals(TransactionType.INCOME, transaction.type)
        assertNotNull(txRepo.items[transaction.id])
        assertNotNull(notifRepo.items["notif-1"])
    }

    @Test
    fun `salva notificacao ambigua sem criar transacao`() = runTest {
        val notifRepo = FakeNotificationRepository()
        val txRepo = FakeTransactionRepository()
        val useCase = SaveNotificationUseCase(notifRepo, txRepo, ParseBankNotificationUseCase())

        val transaction = useCase(
            testNotification(
                id = "saldo",
                title = "Saldo disponível",
                content = "Seu saldo atual é de R$ 1.234,56.",
            )
        )

        assertNull(transaction)
        assertTrue(txRepo.items.isEmpty())
        assertNotNull(notifRepo.items["saldo"])
    }

    @Test
    fun `aplica retencao de 30 dias e limite de 500 notificacoes`() = runTest {
        val timestamp = 1_800_000_000_000L
        val notifRepo = FakeNotificationRepository()
        val txRepo = FakeTransactionRepository()
        val useCase = SaveNotificationUseCase(notifRepo, txRepo, ParseBankNotificationUseCase())

        useCase(testNotification(timestamp = timestamp))

        assertEquals(
            (timestamp - thirtyDaysMillis) to SaveNotificationUseCase.MAX_STORED_NOTIFICATIONS,
            notifRepo.lastPrune,
        )
        assertEquals(500, SaveNotificationUseCase.MAX_STORED_NOTIFICATIONS)
    }

    @Test
    fun `remove notificacoes mais antigas que a janela de retencao`() = runTest {
        val recent = 1_800_000_000_000L
        val old = recent - thirtyDaysMillis - 1L
        val notifRepo = FakeNotificationRepository(
            initial = listOf(testNotification("antiga", timestamp = old)),
        )
        val useCase = SaveNotificationUseCase(
            notifRepo,
            FakeTransactionRepository(),
            ParseBankNotificationUseCase(),
        )

        useCase(testNotification("recente", timestamp = recent))

        assertNull(notifRepo.items["antiga"])
        assertNotNull(notifRepo.items["recente"])
    }
}
