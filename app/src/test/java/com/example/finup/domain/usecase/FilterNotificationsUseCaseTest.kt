package com.example.finup.domain.usecase

import com.example.finup.domain.bank.BankCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FilterNotificationsUseCaseTest {

    private val useCase = FilterNotificationsUseCase()

    @Test
    fun `aceita notificacao de banco habilitado`() {
        val bank = useCase(
            packageName = "com.nu.production",
            appLabel = "Nubank",
            enabledBankPackages = BankCatalog.allPackageNames
        )

        assertEquals("Nubank", bank?.name)
    }

    @Test
    fun `rejeita banco desabilitado pelo usuario`() {
        val bank = useCase(
            packageName = "com.nu.production",
            appLabel = "Nubank",
            enabledBankPackages = BankCatalog.allPackageNames - "com.nu.production"
        )

        assertNull(bank)
    }

    @Test
    fun `rejeita notificacao de app que nao e banco`() {
        val bank = useCase(
            packageName = "com.whatsapp",
            appLabel = "WhatsApp",
            enabledBankPackages = BankCatalog.allPackageNames
        )

        assertNull(bank)
    }

    @Test
    fun `aceita banco fora do catalogo`() {
        val bank = useCase(
            packageName = "br.com.banco.regional",
            appLabel = "Banco Regional",
            enabledBankPackages = emptySet()
        )

        assertNotNull(bank)
    }
}
