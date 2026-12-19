package com.example.finup.domain.repository

import com.example.finup.domain.model.AuthSession
import com.example.finup.domain.model.UserAccount
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeSession(): Flow<AuthSession>
    suspend fun hasAccount(): Boolean
    suspend fun getAccount(): UserAccount?
    suspend fun verifyPassword(password: String): Boolean
    suspend fun register(name: String, username: String, email: String, password: String)
    suspend fun signIn(username: String, password: String): UserAccount
    suspend fun resetPassword(username: String, email: String, newPassword: String)
    suspend fun setLoggedIn(loggedIn: Boolean)
    suspend fun logout()
}
