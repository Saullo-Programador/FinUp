package com.example.finup.domain.usecase

import com.example.finup.domain.model.UserAccount
import com.example.finup.domain.repository.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(username: String, password: String): UserAccount =
        repository.signIn(username, password)
}
