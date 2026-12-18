package com.example.finup.domain.usecase

import com.example.finup.domain.model.UserProfile
import com.example.finup.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveProfileUseCase @Inject constructor(
    private val repository: ProfileRepository,
) {
    operator fun invoke(): Flow<UserProfile> = repository.observeProfile()
}
