package com.example.finup.domain.usecase

import com.example.finup.domain.repository.BankRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/**
 * Emite os pacotes dos bancos habilitados (usado pelo serviço de captura).
 */
class GetSelectedBanksUseCase @Inject constructor(
    private val bankRepository: BankRepository
) {

    operator fun invoke(): Flow<Set<String>> =
        bankRepository.observeEnabledBankPackages()
}
