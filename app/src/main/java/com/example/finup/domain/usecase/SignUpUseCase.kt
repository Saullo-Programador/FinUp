package com.example.finup.domain.usecase

import com.example.finup.domain.repository.AuthRepository
import javax.inject.Inject

class SignUpUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(name: String, username: String, email: String, password: String) {
        repository.register(name, username, email, password)
    }
}
