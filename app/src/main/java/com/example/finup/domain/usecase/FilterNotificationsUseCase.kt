package com.example.finup.domain.usecase

import com.example.finup.domain.bank.BankCatalog
import com.example.finup.domain.model.BankApp
import javax.inject.Inject

/**
 * Decide se uma notificação veio de um banco monitorado.
 *
 * Retorna o [BankApp] correspondente (usado para exibir o nome do banco) ou
 * `null` quando o pacote não é de banco ou está desabilitado pelo usuário.
 */
class FilterNotificationsUseCase @Inject constructor() {

    operator fun invoke(
        packageName: String,
        appLabel: String,
        enabledBankPackages: Set<String>
    ): BankApp? {
        val bank = BankCatalog.resolve(packageName, appLabel) ?: return null

        // Bancos fora do catálogo não aparecem na seleção e são permitidos por padrão.
        val isUserConfigurable = bank.packageName in BankCatalog.allPackageNames

        return bank.takeIf {
            !isUserConfigurable || it.packageName in enabledBankPackages
        }
    }
}
