package com.example.finup.domain.usecase

import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.HomeTransactionCategory
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.repository.TransactionRepository
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GetHomeSummaryUseCaseTest {

    @Test
    fun `resume calcula saldo totais e transacoes recentes`() = runBlocking {
        val today = LocalDate.now(ZoneId.systemDefault()).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val txRepo = FakeTxRepo(
            listOf(
                tx("1", 10000, TransactionType.INCOME, "Salário", "Pix recebido", today),
                tx("2", 2500, TransactionType.EXPENSE, "Mercado", "Compra no cartão", today),
                tx("3", 1000, TransactionType.EXPENSE, "Netflix", "Assinatura mensal", today),
            )
        )
        val useCase = GetHomeSummaryUseCase(txRepo)

        val summary = useCase().first()

        assertEquals(6500L, summary.balanceCents)
        assertEquals(10000L, summary.incomeCents)
        assertEquals(3500L, summary.expenseCents)
        assertEquals(3, summary.recentTransactions.size)
        assertEquals(10000L, summary.recentTransactions[0].amountCents)
        assertEquals(-2500L, summary.recentTransactions[1].amountCents)
        assertEquals(HomeTransactionCategory.SUBSCRIPTION, summary.recentTransactions[2].category)
        assertEquals(7, summary.weeklyExpenses.size)
    }

    private fun tx(
        id: String,
        amountCents: Long,
        type: TransactionType,
        merchant: String,
        description: String,
        timestamp: Long,
    ) = FinancialTransaction(
        id = id,
        sourceNotificationId = id,
        bankName = "Banco",
        packageName = "pkg",
        amountCents = amountCents,
        type = type,
        merchant = merchant,
        description = description,
        timestamp = timestamp,
        rawTitle = "",
        rawContent = "",
    )

    private class FakeTxRepo(items: List<FinancialTransaction>) : TransactionRepository {
        private val flow = MutableStateFlow(items)
        override fun observeTransactions(): Flow<List<FinancialTransaction>> = flow
        override suspend fun getById(id: String): FinancialTransaction? = flow.value.firstOrNull { it.id == id }
        override suspend fun upsert(transaction: FinancialTransaction) {}
        override suspend fun upsertAll(transactions: List<FinancialTransaction>) {}
        override suspend fun deleteById(id: String) {}
        override suspend fun clear() {}
    }
}
