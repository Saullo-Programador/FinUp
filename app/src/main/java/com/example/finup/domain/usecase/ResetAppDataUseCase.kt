package com.example.finup.domain.usecase

import com.example.finup.data.local.database.AppDatabase
import com.example.finup.data.local.datastore.AuthSessionDataStore
import com.example.finup.data.local.datastore.BankPreferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Apaga todos os dados locais do FinUp: conta, transações, notificações,
 * categorias, metas, perfil, configurações e preferências de banco/sessão.
 */
class ResetAppDataUseCase @Inject constructor(
    private val database: AppDatabase,
    private val authSessionDataStore: AuthSessionDataStore,
    private val bankPreferencesDataStore: BankPreferencesDataStore,
) {
    suspend operator fun invoke() = withContext(Dispatchers.IO) {
        database.clearAllTables()
        authSessionDataStore.clearAll()
        bankPreferencesDataStore.clear()
    }
}
