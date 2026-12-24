package com.example.finup.domain.usecase

import com.example.finup.testing.FakeBankRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BankUseCasesTest {

    @Test
    fun `getBanks combina catalogo com bancos habilitados`() = runTest {
        val repo = FakeBankRepository(initialEnabled = setOf("com.nu.production"))
        val useCase = GetBanksUseCase(repo)

        val banks = useCase().first()

        assertEquals(3, banks.size)
        assertTrue(banks.first { it.packageName == "com.nu.production" }.enabled)
        assertFalse(banks.first { it.packageName == "br.com.intermedium" }.enabled)
    }

    @Test
    fun `getBanks reage a mudancas na selecao`() = runTest {
        val repo = FakeBankRepository()
        val useCase = GetBanksUseCase(repo)
        val update = UpdateSelectedBanksUseCase(repo)

        assertFalse(useCase().first().first().enabled)

        update("com.nu.production", true)

        assertTrue(useCase().first().first().enabled)
    }

    @Test
    fun `getSelectedBanks emite os pacotes habilitados`() = runTest {
        val repo = FakeBankRepository(
            initialEnabled = setOf("com.nu.production", "br.com.intermedium"),
        )

        val selected = GetSelectedBanksUseCase(repo)().first()

        assertEquals(setOf("com.nu.production", "br.com.intermedium"), selected)
    }

    @Test
    fun `updateSelectedBanks liga e desliga monitoramento de um banco`() = runTest {
        val repo = FakeBankRepository()
        val useCase = UpdateSelectedBanksUseCase(repo)
        val selected = GetSelectedBanksUseCase(repo)

        useCase("com.nu.production", true)
        assertEquals(setOf("com.nu.production"), selected().first())

        useCase("br.com.intermedium", true)
        assertEquals(setOf("com.nu.production", "br.com.intermedium"), selected().first())

        useCase("com.nu.production", false)
        assertEquals(setOf("br.com.intermedium"), selected().first())
    }
}
