package com.example.finup.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

private val ptBr: Locale = Locale.forLanguageTag("pt-BR")

/** Valores são guardados em centavos (Long) para não haver erro de arredondamento. */
fun Long.toBrl(): String {
    val formatted = NumberFormat.getCurrencyInstance(ptBr)
        .format(abs(this) / 100.0)
        .replace('\u00A0', ' ')
    return if (this < 0) "− $formatted" else formatted
}

fun Long.toSignedBrl(): String = if (this > 0) "+ ${toBrl()}" else toBrl()
