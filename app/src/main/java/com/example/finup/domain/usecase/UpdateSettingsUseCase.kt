package com.example.finup.domain.usecase

import com.example.finup.domain.model.AppSettings
import com.example.finup.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateSettingsUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(transform: (AppSettings) -> AppSettings) {
        repository.update(transform)
    }
}
