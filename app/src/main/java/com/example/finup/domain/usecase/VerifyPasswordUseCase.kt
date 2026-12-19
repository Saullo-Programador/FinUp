package com.example.finup.domain.usecase

import com.example.finup.domain.repository.AuthRepository
import javax.inject.Inject

/** Confirma a senha local sem alterar o estado de login. */
class VerifyPasswordUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(password: String): Boolean = repository.verifyPassword(password)
}
