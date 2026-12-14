package com.example.finup.domain.usecase

import com.example.finup.domain.model.AppNotification
import com.example.finup.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParseBankNotificationUseCaseTest {

    private val parser = ParseBankNotificationUseCase()

    @Test
    fun `extrai pix recebido como entrada`() {
        val tx = parser(
            notification(
                title = "Pix recebido",
                content = "Você recebeu um Pix de R$ 150,00 de MARIA SILVA."
            )
        )

        requireNotNull(tx)
        assertEquals(TransactionType.INCOME, tx.type)
        assertEquals(15000L, tx.amountCents)
        assertTrue(tx.description.contains("Pix recebido", ignoreCase = true))
    }

    @Test
    fun `extrai pix enviado como saida`() {
        val tx = parser(
            notification(
                title = "Pix enviado",
                content = "Você enviou R$ 35,90 para JOAO."
            )
        )

        requireNotNull(tx)
        assertEquals(TransactionType.EXPENSE, tx.type)
        assertEquals(3590L, tx.amountCents)
    }

    @Test
    fun `extrai compra aprovada como saida`() {
        val tx = parser(
            notification(
                title = "Compra aprovada",
                content = "Compra de R$ 79,99 aprovada no MERCADO CENTRAL."
            )
        )

        requireNotNull(tx)
        assertEquals(TransactionType.EXPENSE, tx.type)
        assertEquals(7999L, tx.amountCents)
    }

    @Test
    fun `ignora notificacao de saldo sem transacao`() {
        val tx = parser(
            notification(
                title = "Saldo disponível",
                content = "Seu saldo atual é de R$ 1.234,56."
            )
        )

        assertNull(tx)
    }

    private fun notification(title: String, content: String) = AppNotification(
        id = "1",
        packageName = "com.nu.production",
        bankName = "Nubank",
        title = title,
        content = content,
        timestamp = 1_700_000_000_000L
    )
}
