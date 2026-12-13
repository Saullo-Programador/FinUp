package com.example.finup.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.finup.domain.bank.BankCatalog
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.bankPreferences: DataStore<Preferences> by preferencesDataStore(
    name = "bank_preferences"
)

/**
 * Preferências de quais bancos devem ter notificações capturadas.
 *
 * Quando o usuário nunca alterou a seleção, todos os bancos do catálogo são
 * considerados habilitados.
 */
class BankPreferencesDataStore(
    private val context: Context
) {

    val enabledBankPackages: Flow<Set<String>> = context.bankPreferences.data
        .catch { throwable ->
            if (throwable is IOException) {
                emit(emptyPreferences())
            } else {
                throw throwable
            }
        }
        .map { preferences ->
            preferences[ENABLED_BANK_PACKAGES] ?: BankCatalog.allPackageNames
        }

    suspend fun updateBankEnabled(packageName: String, enabled: Boolean) {
        context.bankPreferences.edit { preferences ->
            val current = preferences[ENABLED_BANK_PACKAGES] ?: BankCatalog.allPackageNames
            preferences[ENABLED_BANK_PACKAGES] = if (enabled) {
                current + packageName
            } else {
                current - packageName
            }
        }
    }

    private companion object {
        val ENABLED_BANK_PACKAGES = stringSetPreferencesKey("enabled_bank_packages")
    }
}
