package com.example.finup.domain.usecase

import com.example.finup.domain.model.AuthSession
import com.example.finup.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAuthSessionUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    operator fun invoke(): Flow<AuthSession> = repository.observeSession()
}
