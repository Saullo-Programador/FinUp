package com.example.finup.domain.usecase

import com.example.finup.domain.model.AppNotification
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.NewTransaction
import com.example.finup.domain.model.PaymentMethod
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.repository.NotificationRepository
import com.example.finup.domain.repository.TransactionRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionUseCasesTest {

    @Test
    fun `save manual cria transacao com id manual e descricao montada`() = runBlocking {
        val txRepo = FakeTransactionRepository()
        val useCase = SaveManualTransactionUseCase(txRepo)

        useCase(
            NewTransaction(
                type = TransactionType.EXPENSE,
                amountCents = 2590,
                description = "Mercado",
                date = LocalDate.of(2026, 12, 19),
                category = "Alimentação",
                paymentMethod = PaymentMethod.CREDIT,
                installments = 3,
                account = "Conta corrente",
                notes = "semana",
            )
        )

        val saved = txRepo.items.values.single()
        assertTrue(saved.id.startsWith("manual-"))
        assertEquals(saved.id, saved.sourceNotificationId)
        assertEquals("manual", saved.packageName)
        assertEquals("Conta corrente", saved.bankName)
        assertEquals(2590L, saved.amountCents)
        assertEquals(TransactionType.EXPENSE, saved.type)
        assertEquals("Mercado", saved.merchant)
        assertEquals("Alimentação · Crédito 3x · semana", saved.description)
        assertTrue(saved.timestamp > 0L)
    }

    @Test
    fun `update preserva id e banco original para transacao de notificacao`() = runBlocking {
        val txRepo = FakeTransactionRepository()
        val notifRepo = FakeNotificationRepository()
        val useCase = UpdateTransactionUseCase(txRepo, RemoveNotificationUseCase(notifRepo))
        val original = FinancialTransaction(
            id = "notif-1",
            sourceNotificationId = "notif-1",
            bankName = "Inter",
            packageName = "br.com.intermedium",
            amountCents = 9000,
            type = TransactionType.EXPENSE,
            merchant = "Inter",
            description = "Pagamento de fatura",
            timestamp = 1000L,
            rawTitle = "Pagamento de fatura",
            rawContent = "raw",
        )
        txRepo.upsert(original)
        notifRepo.save(notification("notif-1"))

        useCase(
            original = original,
            changes = NewTransaction(
                type = TransactionType.INCOME,
                amountCents = 12000,
                description = "Inter ajustado",
                date = LocalDate.of(2026, 12, 20),
                category = "Outros",
                paymentMethod = PaymentMethod.PIX,
                installments = 1,
                account = "Conta corrente",
                notes = "ajuste",
            )
        )

        val updated = txRepo.items.values.single()
        assertEquals("notif-1", updated.id)
        assertEquals("Inter", updated.bankName) // preserva banco original
        assertEquals("br.com.intermedium", updated.packageName)
        assertEquals(12000L, updated.amountCents)
        assertEquals(TransactionType.INCOME, updated.type)
        assertEquals("Inter ajustado", updated.merchant)
        assertEquals("Outros · Pix · ajuste", updated.description)
        assertNull(notifRepo.items["notif-1"]) // remove origem para não ressuscitar
    }

    @Test
    fun `update usa conta escolhida para transacao manual`() = runBlocking {
        val txRepo = FakeTransactionRepository()
        val notifRepo = FakeNotificationRepository()
        val useCase = UpdateTransactionUseCase(txRepo, RemoveNotificationUseCase(notifRepo))
        val original = FinancialTransaction(
            id = "manual-1",
            sourceNotificationId = "manual-1",
            bankName = "Conta corrente",
            packageName = "manual",
            amountCents = 1000,
            type = TransactionType.EXPENSE,
            merchant = "Cafe",
            description = "Alimentação · Pix",
            timestamp = 1000L,
            rawTitle = "Cafe",
            rawContent = "",
        )

        useCase(
            original = original,
            changes = NewTransaction(
                type = TransactionType.EXPENSE,
                amountCents = 1500,
                description = "Cafe",
                date = LocalDate.of(2026, 12, 19),
                category = "Alimentação",
                paymentMethod = PaymentMethod.DEBIT,
                installments = 1,
                account = "Carteira",
                notes = "",
            )
        )

        val updated = txRepo.items.values.single()
        assertEquals("Carteira", updated.bankName)
        assertEquals("Alimentação · Débito", updated.description)
    }

    @Test
    fun `delete remove transacao e notificacao de origem`() = runBlocking {
        val txRepo = FakeTransactionRepository()
        val notifRepo = FakeNotificationRepository()
        val useCase = DeleteTransactionUseCase(txRepo, RemoveNotificationUseCase(notifRepo))
        val tx = FinancialTransaction(
            id = "notif-2",
            sourceNotificationId = "notif-2",
            bankName = "Inter",
            packageName = "br.com.intermedium",
            amountCents = 9000,
            type = TransactionType.EXPENSE,
            merchant = "Inter",
            description = "Pagamento de fatura",
            timestamp = 1000L,
            rawTitle = "t",
            rawContent = "c",
        )
        txRepo.upsert(tx)
        notifRepo.save(notification("notif-2"))

        useCase(tx)

        assertTrue(txRepo.items.isEmpty())
        assertNull(notifRepo.items["notif-2"])
    }

    @Test
    fun `sync cria transacoes a partir das notificacoes salvas`() = runBlocking {
        val txRepo = FakeTransactionRepository()
        val notifRepo = FakeNotificationRepository()
        val useCase = SyncTransactionsUseCase(
            notificationRepository = notifRepo,
            transactionRepository = txRepo,
            parseBankNotificationUseCase = ParseBankNotificationUseCase(),
        )
        notifRepo.save(
            AppNotification(
                id = "n1",
                packageName = "com.nu.production",
                bankName = "Nubank",
                title = "Pix recebido",
                content = "Você recebeu um Pix de R$ 50,00 de MARIA.",
                timestamp = 100L,
            )
        )

        useCase()

        val saved = txRepo.items.values.single()
        assertEquals("n1", saved.id)
        assertEquals(TransactionType.INCOME, saved.type)
        assertEquals(5000L, saved.amountCents)
    }

    @Test
    fun `sync nao recria transacao quando notificacao de origem foi removida`() = runBlocking {
        val txRepo = FakeTransactionRepository()
        val notifRepo = FakeNotificationRepository()
        val sync = SyncTransactionsUseCase(notifRepo, txRepo, ParseBankNotificationUseCase())
        notifRepo.save(
            AppNotification(
                id = "n1",
                packageName = "com.nu.production",
                bankName = "Nubank",
                title = "Pix recebido",
                content = "Você recebeu um Pix de R$ 50,00 de MARIA.",
                timestamp = 100L,
            )
        )
        sync()
        val saved = txRepo.items.values.single()

        // simula exclusão pelo usuário: remove transação e notificação de origem
        DeleteTransactionUseCase(txRepo, RemoveNotificationUseCase(notifRepo))(saved)
        sync()

        assertTrue(txRepo.items.isEmpty())
    }

    private fun notification(id: String) = AppNotification(
        id = id,
        packageName = "pkg",
        bankName = "Banco",
        title = "t",
        content = "c",
        timestamp = 0L,
    )
}

private class FakeTransactionRepository : TransactionRepository {
    val items = linkedMapOf<String, FinancialTransaction>()
    private val flow = MutableStateFlow<List<FinancialTransaction>>(emptyList())

    override fun observeTransactions(): Flow<List<FinancialTransaction>> = flow

    override suspend fun getById(id: String): FinancialTransaction? = items[id]

    override suspend fun upsert(transaction: FinancialTransaction) {
        items[transaction.id] = transaction
        flow.value = items.values.toList()
    }

    override suspend fun upsertAll(transactions: List<FinancialTransaction>) {
        transactions.forEach { items[it.id] = it }
        flow.value = items.values.toList()
    }

    override suspend fun deleteById(id: String) {
        items.remove(id)
        flow.value = items.values.toList()
    }

    override suspend fun clear() {
        items.clear()
        flow.value = emptyList()
    }
}

private class FakeNotificationRepository : NotificationRepository {
    val items = linkedMapOf<String, AppNotification>()
    private val flow = MutableStateFlow<List<AppNotification>>(emptyList())

    override fun observeNotifications(): Flow<List<AppNotification>> = flow

    override suspend fun save(notification: AppNotification) {
        items[notification.id] = notification
        flow.value = items.values.toList()
    }

    override suspend fun markAsRead(id: String) {
        TODO("Not yet implemented")
    }

    override suspend fun markAllAsRead() {
        TODO("Not yet implemented")
    }

    override suspend fun remove(id: String) {
        items.remove(id)
        flow.value = items.values.toList()
    }

    override suspend fun clear() {
        items.clear()
        flow.value = emptyList()
    }

    override suspend fun prune(cutoffTimestamp: Long, maxItems: Int) {
        val pruned = items.values
            .filter { it.timestamp >= cutoffTimestamp }
            .sortedByDescending { it.timestamp }
            .take(maxItems)
        items.clear()
        pruned.forEach { items[it.id] = it }
        flow.value = items.values.toList()
    }
}
