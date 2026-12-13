package com.example.finup.domain.usecase

import com.example.finup.domain.model.BankApp
import com.example.finup.domain.repository.BankRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Lista o catálogo de bancos já com o estado de monitoramento (ligado/desligado).
 */
class GetBanksUseCase @Inject constructor(
    private val bankRepository: BankRepository
) {

    operator fun invoke(): Flow<List<BankApp>> =
        bankRepository.observeEnabledBankPackages().map { enabledPackages ->
            bankRepository.getAvailableBanks().map { bank ->
                bank.copy(enabled = bank.packageName in enabledPackages)
            }
        }
}
