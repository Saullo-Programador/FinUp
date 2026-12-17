package com.example.finup.data.repository

import com.example.finup.data.local.database.SettingsDao
import com.example.finup.data.local.entity.AppSettingsEntity
import com.example.finup.domain.model.AppSettings
import com.example.finup.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDao: SettingsDao,
) : SettingsRepository {

    override fun observeSettings(): Flow<AppSettings> =
        settingsDao.observe().map { entity ->
            entity?.let {
                AppSettings(
                    darkTheme = it.darkTheme,
                    goalReminders = it.goalReminders,
                    weeklySummary = it.weeklySummary,
                    biometricLock = it.biometricLock,
                )
            } ?: AppSettings()
        }

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        val current = observeSettings().first()
        val updated = transform(current)
        settingsDao.upsert(
            AppSettingsEntity(
                darkTheme = updated.darkTheme,
                goalReminders = updated.goalReminders,
                weeklySummary = updated.weeklySummary,
                biometricLock = updated.biometricLock,
            )
        )
    }
}
