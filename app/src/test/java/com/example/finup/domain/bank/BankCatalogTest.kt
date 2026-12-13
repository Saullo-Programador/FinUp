package com.example.finup.domain.bank

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BankCatalogTest {

    @Test
    fun `identifica banco pelo pacote exato`() {
        val bank = BankCatalog.resolve("com.nu.production", "Nubank")

        assertEquals("Nubank", bank?.name)
    }

    @Test
    fun `identifica banco pelo nome do app mesmo com pacote desconhecido`() {
        val bank = BankCatalog.resolve("com.pacote.desconhecido", "Itaú")

        assertEquals("Itaú", bank?.name)
    }

    @Test
    fun `identifica banco generico fora do catalogo`() {
        val bank = BankCatalog.resolve("br.com.novobanco.app", "Novo Banco Digital")

        assertNotNull(bank)
        assertEquals("br.com.novobanco.app", bank?.packageName)
    }

    @Test
    fun `ignora aplicativos que nao sao de banco`() {
        assertNull(BankCatalog.resolve("com.whatsapp", "WhatsApp"))
        assertNull(BankCatalog.resolve("com.instagram.android", "Instagram"))
        assertNull(BankCatalog.resolve("com.spotify.music", "Spotify"))
    }

    @Test
    fun `reconhece siglas de bancos pelo nome`() {
        assertEquals("Banco do Brasil", BankCatalog.resolve("com.outro.app", "BB")?.name)
        assertEquals("XP Investimentos", BankCatalog.resolve("com.outro.app", "XP")?.name)
    }
}
