package com.example.finup.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val darkTheme: Boolean? = null,
    val goalReminders: Boolean = true,
    val weeklySummary: Boolean = true,
    val biometricLock: Boolean = false,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
