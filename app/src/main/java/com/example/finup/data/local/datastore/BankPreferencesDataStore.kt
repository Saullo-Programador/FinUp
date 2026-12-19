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
 * Armazenamos apenas os pacotes DESABILITADOS. Isso significa que:
 * - por padrão (sem preferência salva) todos os bancos são monitorados;
 * - bancos novos adicionados ao catálogo passam a ser monitorados automaticamente;
 * - o usuário só precisa mexer se quiser desativar um banco específico.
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
            // Migração suave: se a chave antiga (lista de habilitados) existir,
            // respeitamos-a; caso contrário usamos o modelo novo (desabilitados).
            val legacyEnabled = preferences[LEGACY_ENABLED_BANK_PACKAGES]
            if (legacyEnabled != null) {
                legacyEnabled
            } else {
                val disabled = preferences[DISABLED_BANK_PACKAGES] ?: emptySet()
                BankCatalog.allPackageNames - disabled
            }
        }

    suspend fun updateBankEnabled(packageName: String, enabled: Boolean) {
        context.bankPreferences.edit { preferences ->
            // Ao gravar, migramos para o modelo novo baseado em desabilitados.
            val disabled = preferences[DISABLED_BANK_PACKAGES]
                ?: preferences[LEGACY_ENABLED_BANK_PACKAGES]?.let { legacy ->
                    BankCatalog.allPackageNames - legacy
                }
                ?: emptySet()

            preferences[DISABLED_BANK_PACKAGES] = if (enabled) {
                disabled - packageName
            } else {
                disabled + packageName
            }
            // Remove a chave legada para não conflitar em leituras futuras.
            preferences.remove(LEGACY_ENABLED_BANK_PACKAGES)
        }
    }

    suspend fun clear() {
        context.bankPreferences.edit { it.clear() }
    }

    private companion object {
        val DISABLED_BANK_PACKAGES = stringSetPreferencesKey("disabled_bank_packages")
        val LEGACY_ENABLED_BANK_PACKAGES = stringSetPreferencesKey("enabled_bank_packages")
    }
}
