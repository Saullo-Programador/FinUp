package com.example.finup.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PATTERN = "dd/MM/yyyy HH:mm"

fun formatTimestamp(timestamp: Long, locale: Locale = Locale.getDefault()): String =
    SimpleDateFormat(PATTERN, locale).format(Date(timestamp))
