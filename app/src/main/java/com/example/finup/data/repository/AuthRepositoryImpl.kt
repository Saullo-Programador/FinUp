package com.example.finup.data.repository

import com.example.finup.data.local.database.AuthDao
import com.example.finup.data.local.datastore.AuthSessionDataStore
import com.example.finup.data.local.entity.UserAccountEntity
import com.example.finup.data.local.security.PasswordHasher
import com.example.finup.domain.model.AuthSession
import com.example.finup.domain.model.UserAccount
import com.example.finup.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authDao: AuthDao,
    private val sessionDataStore: AuthSessionDataStore,
) : AuthRepository {

    override fun observeSession(): Flow<AuthSession> =
        combine(authDao.observe(), sessionDataStore.session) { account, prefs ->
            AuthSession(
                hasAccount = account != null,
                isLoggedIn = prefs.isLoggedIn && account != null,
                username = account?.username ?: prefs.lastUsername,
            )
        }

    override suspend fun hasAccount(): Boolean = authDao.get() != null

    override suspend fun getAccount(): UserAccount? = authDao.get()?.toDomain()

    override suspend fun verifyPassword(password: String): Boolean {
        val account = authDao.get() ?: return false
        return PasswordHasher.verify(password, account.passwordSalt, account.passwordHash)
    }

    override suspend fun register(name: String, username: String, email: String, password: String) {
        val normalizedUsername = username.trim().lowercase()
        val normalizedEmail = email.trim().lowercase()
        require(name.isNotBlank()) { "Informe seu nome" }
        require(normalizedUsername.length >= 3) { "O usuário deve ter pelo menos 3 caracteres" }
        require(normalizedEmail.contains("@")) { "Informe um e-mail válido" }
        require(password.length >= 6) { "A senha deve ter pelo menos 6 caracteres" }

        val salt = PasswordHasher.generateSalt()
        authDao.upsert(
            UserAccountEntity(
                name = name.trim(),
                username = normalizedUsername,
                email = normalizedEmail,
                passwordHash = PasswordHasher.hash(password, salt),
                passwordSalt = salt,
            )
        )
        sessionDataStore.setLastUsername(normalizedUsername)
        sessionDataStore.setLoggedIn(true)
    }

    override suspend fun signIn(username: String, password: String): UserAccount {
        val account = authDao.get() ?: error("Nenhuma conta cadastrada")
        val normalizedUsername = username.trim().lowercase()
        require(account.username == normalizedUsername) { "Usuário ou senha inválidos" }
        require(PasswordHasher.verify(password, account.passwordSalt, account.passwordHash)) {
            "Usuário ou senha inválidos"
        }
        sessionDataStore.setLastUsername(account.username)
        sessionDataStore.setLoggedIn(true)
        return account.toDomain()
    }

    override suspend fun resetPassword(username: String, email: String, newPassword: String) {
        val account = authDao.get() ?: error("Nenhuma conta cadastrada")
        val normalizedUsername = username.trim().lowercase()
        val normalizedEmail = email.trim().lowercase()
        require(account.username == normalizedUsername && account.email == normalizedEmail) {
            "Usuário ou e-mail não conferem"
        }
        require(newPassword.length >= 6) { "A nova senha deve ter pelo menos 6 caracteres" }
        val salt = PasswordHasher.generateSalt()
        authDao.upsert(
            account.copy(
                passwordHash = PasswordHasher.hash(newPassword, salt),
                passwordSalt = salt,
            )
        )
        sessionDataStore.setLastUsername(account.username)
        sessionDataStore.setLoggedIn(true)
    }

    override suspend fun setLoggedIn(loggedIn: Boolean) {
        sessionDataStore.setLoggedIn(loggedIn)
    }

    override suspend fun logout() {
        sessionDataStore.clearSession()
    }

    private fun UserAccountEntity.toDomain() = UserAccount(
        id = id,
        name = name,
        username = username,
        email = email,
    )
}
