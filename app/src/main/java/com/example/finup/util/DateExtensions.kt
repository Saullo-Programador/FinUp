package com.example.finup.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr: Locale = Locale.forLanguageTag("pt-BR")
private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", ptBr)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", ptBr)

/** Formato de data do redesign: ex. "2 jul 2026". */
fun LocalDate.toShortPtBr(): String =
    format(shortDateFormatter).replace(".", "")

fun Long.toShortDatePtBr(): String =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate().toShortPtBr()

fun Long.toTimePtBr(): String =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalTime().format(timeFormatter)

fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()
