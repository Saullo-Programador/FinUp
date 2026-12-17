package com.example.finup.domain.model

data class AppSettings(
    val darkTheme: Boolean? = null,
    val goalReminders: Boolean = true,
    val weeklySummary: Boolean = true,
    val biometricLock: Boolean = false,
)
