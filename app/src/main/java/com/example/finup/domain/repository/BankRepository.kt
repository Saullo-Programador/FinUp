package com.example.finup.domain.repository

import com.example.finup.domain.model.BankApp
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acesso aos bancos conhecidos e às preferências de monitoramento.
 */
interface BankRepository {

    /**
     * Bancos suportados pelo FinUp (catálogo fixo, independente de estarem instalados).
     */
    fun getAvailableBanks(): List<BankApp>

    /**
     * Pacotes de bancos habilitados. Emite o catálogo completo enquanto o usuário
     * nunca tiver alterado a seleção.
     */
    fun observeEnabledBankPackages(): Flow<Set<String>>

    suspend fun updateEnabledBank(packageName: String, enabled: Boolean)
}
