package com.example.finup.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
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

@Singleton
class AuthSessionDataStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    val session: Flow<AuthSessionPrefs> = context.authSessionDataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { prefs ->
            AuthSessionPrefs(
                isLoggedIn = prefs[IS_LOGGED_IN] ?: false,
                lastUsername = prefs[LAST_USERNAME] ?: "",
            )
        }

    suspend fun setLoggedIn(value: Boolean) {
        context.authSessionDataStore.edit { it[IS_LOGGED_IN] = value }
    }

    suspend fun setLastUsername(value: String) {
        context.authSessionDataStore.edit { it[LAST_USERNAME] = value }
    }

    suspend fun clearSession() {
        context.authSessionDataStore.edit {
            it[IS_LOGGED_IN] = false
        }
    }

    suspend fun clearAll() {
        context.authSessionDataStore.edit { it.clear() }
    }

    private companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val LAST_USERNAME = stringPreferencesKey("last_username")
    }
}
