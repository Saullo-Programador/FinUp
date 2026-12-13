package com.example.finup.data.repository

import com.example.finup.data.local.datastore.BankPreferencesDataStore
import com.example.finup.domain.bank.BankCatalog
import com.example.finup.domain.model.BankApp
import com.example.finup.domain.repository.BankRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class BankRepositoryImpl @Inject constructor(
    private val bankPreferencesDataStore: BankPreferencesDataStore
) : BankRepository {

    override fun getAvailableBanks(): List<BankApp> =
        BankCatalog.banks

    override fun observeEnabledBankPackages(): Flow<Set<String>> =
        bankPreferencesDataStore.enabledBankPackages

    override suspend fun updateEnabledBank(packageName: String, enabled: Boolean) {
        bankPreferencesDataStore.updateBankEnabled(packageName, enabled)
    }
}
