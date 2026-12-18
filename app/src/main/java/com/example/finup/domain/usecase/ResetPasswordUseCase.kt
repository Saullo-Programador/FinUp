package com.example.finup.domain.usecase

import com.example.finup.domain.repository.AuthRepository
import javax.inject.Inject

class ResetPasswordUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(username: String, email: String, newPassword: String) {
        repository.resetPassword(username, email, newPassword)
    }
}
