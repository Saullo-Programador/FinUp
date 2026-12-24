package com.example.finup.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.authSessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "auth_session"
)

data class AuthSessionPrefs(
    val isLoggedIn: Boolean = false,
    val lastUsername: String = "",
)

/**
 * O estado de login vive apenas na memória do processo (@Singleton): ao fechar
 * o app totalmente ou ao ser encerrado pelo sistema, ele volta a false e o login
 * é solicitado novamente. Persiste apenas o último usuário, usado para preencher
 * o campo e permitir o login por biometria quando habilitado.
 */
@Singleton
class AuthSessionDataStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val loggedIn = MutableStateFlow(false)

    private val lastUsername: Flow<String> = context.authSessionDataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { prefs -> prefs[LAST_USERNAME] ?: "" }

    val session: Flow<AuthSessionPrefs> = combine(lastUsername, loggedIn) { username, isLoggedIn ->
        AuthSessionPrefs(
            isLoggedIn = isLoggedIn,
            lastUsername = username,
        )
    }

    fun setLoggedIn(value: Boolean) {
        loggedIn.value = value
    }

    suspend fun setLastUsername(value: String) {
        context.authSessionDataStore.edit { it[LAST_USERNAME] = value }
    }

    fun clearSession() {
        loggedIn.value = false
    }

    suspend fun clearAll() {
        loggedIn.value = false
        context.authSessionDataStore.edit { it.clear() }
    }

    private companion object {
        val LAST_USERNAME = stringPreferencesKey("last_username")
    }
}
