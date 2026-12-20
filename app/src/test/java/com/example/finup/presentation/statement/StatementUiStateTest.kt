package com.example.finup.presentation.statement

import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class StatementUiStateTest {

    @Test
    fun `calcula entradas saidas e saldo`() {
        val state = StatementUiState(
            transactions = listOf(
                tx("1", 1500, TransactionType.INCOME),
                tx("2", 250, TransactionType.EXPENSE),
                tx("3", 300, TransactionType.EXPENSE),
            ),
            isLoading = false,
        )

        assertEquals(1500L, state.totalIncomeCents)
        assertEquals(550L, state.totalExpenseCents)
        assertEquals(950L, state.balanceCents)
    }

    @Test
    fun `estado vazio tem totais zerados`() {
        val state = StatementUiState()

        assertEquals(0L, state.totalIncomeCents)
        assertEquals(0L, state.totalExpenseCents)
        assertEquals(0L, state.balanceCents)
    }

    private fun tx(id: String, amountCents: Long, type: TransactionType) = FinancialTransaction(
        id = id,
        sourceNotificationId = "n-$id",
        bankName = "Banco",
        packageName = "pkg",
        amountCents = amountCents,
        type = type,
        merchant = "Loja",
        description = "desc",
        timestamp = 0L,
        rawTitle = "",
        rawContent = "",
    )
}
