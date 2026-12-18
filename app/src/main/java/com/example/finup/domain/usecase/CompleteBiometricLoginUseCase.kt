package com.example.finup.domain.usecase

import com.example.finup.domain.repository.AuthRepository
import javax.inject.Inject

class CompleteBiometricLoginUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke() {
        if (!repository.hasAccount()) error("Nenhuma conta cadastrada")
        repository.setLoggedIn(true)
    }
}
