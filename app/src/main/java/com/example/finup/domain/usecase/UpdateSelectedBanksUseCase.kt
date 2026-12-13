package com.example.finup.domain.usecase

import com.example.finup.domain.repository.BankRepository
import javax.inject.Inject

/**
 * Liga/desliga o monitoramento de um banco específico.
 */
class UpdateSelectedBanksUseCase @Inject constructor(
    private val bankRepository: BankRepository
) {

    suspend operator fun invoke(packageName: String, enabled: Boolean) {
        bankRepository.updateEnabledBank(packageName, enabled)
    }
}
