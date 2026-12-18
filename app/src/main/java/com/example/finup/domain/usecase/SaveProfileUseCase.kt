package com.example.finup.domain.usecase

import com.example.finup.domain.model.UserProfile
import com.example.finup.domain.repository.ProfileRepository
import javax.inject.Inject

class SaveProfileUseCase @Inject constructor(
    private val repository: ProfileRepository,
) {
    suspend operator fun invoke(profile: UserProfile) {
        require(profile.name.isNotBlank()) { "Informe seu nome" }
        repository.save(profile)
    }
}
