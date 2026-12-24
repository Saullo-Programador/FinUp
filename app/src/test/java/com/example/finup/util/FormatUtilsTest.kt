package com.example.finup.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun `toBrl formata centavos sem sinal negativo e com sinal negativo`() {
        assertEquals("R$ 12,34", 1234L.toBrl())
        assertEquals("R$ 1.234,56", 123456L.toBrl())
        assertEquals("− R$ 12,34", (-1234L).toBrl())
        assertEquals("R$ 0,00", 0L.toBrl())
    }

    @Test
    fun `toSignedBrl adiciona sinal de mais apenas para valores positivos`() {
        assertEquals("+ R$ 12,34", 1234L.toSignedBrl())
        assertEquals("− R$ 12,34", (-1234L).toSignedBrl())
        assertEquals("R$ 0,00", 0L.toSignedBrl())
    }

    @Test
    fun `formatTimestamp usa padrao dd MM yyyy HH mm`() {
        val timestamp = LocalDate.of(2026, 12, 23)
            .atTime(14, 5)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        assertEquals("23/12/2026 14:05", formatTimestamp(timestamp, Locale.forLanguageTag("pt-BR")))
    }

    @Test
    fun `extensoes de data convertem epoch millis para data e hora locais`() {
        val date = LocalDate.of(2026, 7, 2)
        val timestamp = date.atTime(9, 30)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        assertEquals("2 jul 2026", date.toShortPtBr())
        assertEquals("2 jul 2026", timestamp.toShortDatePtBr())
        assertEquals("09:30", timestamp.toTimePtBr())
        assertEquals(date, timestamp.toLocalDate())
        assertEquals(date, LocalDate.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault()))
    }
}
