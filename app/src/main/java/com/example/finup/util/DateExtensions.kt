package com.example.finup.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr: Locale = Locale.forLanguageTag("pt-BR")

fun LocalDate.toShortPtBr(): String =
    format(DateTimeFormatter.ofPattern("d 'de' MMM 'de' yyyy", ptBr))
