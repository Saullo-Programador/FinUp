package com.example.finup.domain.usecase

import com.example.finup.domain.model.Goal
import com.example.finup.domain.model.GoalIcon
import com.example.finup.domain.model.TransactionType
import com.example.finup.testing.FakeCategoryRepository
import com.example.finup.testing.FakeGoalRepository
import com.example.finup.testing.FakeProfileRepository
import com.example.finup.testing.FakeSettingsRepository
import com.example.finup.testing.FakeTransactionRepository
import com.example.finup.testing.testTransaction
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class DomainValidationUseCasesTest {

    @Test
    fun `saveGoal valida nome e valor e persiste meta`() = runTest {
        val repo = FakeGoalRepository()
        val useCase = SaveGoalUseCase(repo)

        assertValidationError("Informe o nome da meta") {
            useCase(goal(name = "  ", targetCents = 1000))
        }
        assertValidationError("Informe o valor da meta") {
            useCase(goal(name = "Viagem", targetCents = 0))
        }
        assertTrue(repo.saved.isEmpty())

        val valid = goal(name = "Viagem", targetCents = 100_000, savedCents = 25_000)
        useCase(valid)

        assertEquals(listOf(valid), repo.saved)
    }

    @Test
    fun `goal calcula progresso limitado a cem por cento`() {
        assertEquals(0.5f, goal(savedCents = 500, targetCents = 1000).progress)
        assertEquals(50, goal(savedCents = 500, targetCents = 1000).percent)
        assertEquals(1f, goal(savedCents = 2000, targetCents = 1000).progress)
        assertEquals(0f, goal(savedCents = 1000, targetCents = 0).progress)
    }

    @Test
    fun `saveCategory valida nome e persiste categoria`() = runTest {
        val repo = FakeCategoryRepository()
        val useCase = SaveCategoryUseCase(repo)

        assertValidationError("Informe o nome da categoria") {
            useCase(
                com.example.finup.domain.model.CategoryTransaction(
                    id = "c1",
                    name = " ",
                    type = TransactionType.EXPENSE,
                    iconKey = com.example.finup.domain.model.CategoryIconKey.CATEGORY,
                    colorHex = "#000000",
                )
            )
        }
        assertTrue(repo.saved.isEmpty())

        useCase(
            com.example.finup.domain.model.CategoryTransaction(
                id = "c1",
                name = " Pets ",
                type = TransactionType.EXPENSE,
                iconKey = com.example.finup.domain.model.CategoryIconKey.CATEGORY,
                colorHex = "#000000",
            )
        )
        assertEquals(" Pets ", repo.saved.single().name)
    }

    @Test
    fun `saveProfile valida nome e persiste perfil`() = runTest {
        val repo = FakeProfileRepository()
        val useCase = SaveProfileUseCase(repo)

        assertValidationError("Informe seu nome") {
            useCase(com.example.finup.domain.model.UserProfile(" ", "a@b.com"))
        }
        assertTrue(repo.saved.isEmpty())

        val profile = com.example.finup.domain.model.UserProfile("Ana", "ana@email.com", "11999999999")
        useCase(profile)
        assertEquals(listOf(profile), repo.saved)
        assertTrue(ObserveProfileUseCase(repo)().first().hasData)
    }

    @Test
    fun `updateSettings e observeSettings refletem alteracoes`() = runTest {
        val repo = FakeSettingsRepository()
        val update = UpdateSettingsUseCase(repo)
        val observe = ObserveSettingsUseCase(repo)()

        assertFalse(observe.first().darkTheme ?: false)
        assertFalse(observe.first().biometricLock)

        update { it.copy(darkTheme = true, biometricLock = true) }

        val settings = observe.first()
        assertTrue(settings.darkTheme == true)
        assertTrue(settings.biometricLock)
        assertEquals(1, repo.updateCount)
    }

    @Test
    fun `observeGoals e observeCategories filtram os dados`() = runTest {
        val goals = listOf(goal(name = "Viagem", targetCents = 1000))
        val goalRepo = FakeGoalRepository(goals)
        val categoryRepo = FakeCategoryRepository(
            initial = listOf(
                com.example.finup.domain.model.CategoryTransaction(
                    id = "in",
                    name = "Salário",
                    type = TransactionType.INCOME,
                    iconKey = com.example.finup.domain.model.CategoryIconKey.SALARY,
                    colorHex = "#006C4C",
                ),
                com.example.finup.domain.model.CategoryTransaction(
                    id = "out",
                    name = "Mercado",
                    type = TransactionType.EXPENSE,
                    iconKey = com.example.finup.domain.model.CategoryIconKey.FOOD,
                    colorHex = "#B0661F",
                ),
            )
        )

        assertEquals(goals, ObserveGoalsUseCase(goalRepo)().first())
        assertEquals(
            listOf("Mercado"),
            ObserveCategoriesUseCase(categoryRepo)(TransactionType.EXPENSE).first().map { it.name },
        )
        assertEquals(
            listOf("Salário"),
            ObserveCategoriesUseCase(categoryRepo)(TransactionType.INCOME).first().map { it.name },
        )
    }

    @Test
    fun `getTransactions e getTransactionById consultam o repositorio`() = runTest {
        val tx = testTransaction("tx-42", amountCents = 4200)
        val repo = FakeTransactionRepository(listOf(tx))

        assertEquals(listOf(tx), GetTransactionsUseCase(repo)().first())
        assertEquals(tx, GetTransactionByIdUseCase(repo)("tx-42"))
        assertNull(GetTransactionByIdUseCase(repo)("inexistente"))
    }

    private fun goal(
        name: String = "Meta",
        targetCents: Long = 1000,
        savedCents: Long = 0,
    ) = Goal(
        id = "goal-1",
        name = name,
        icon = GoalIcon.STAR,
        deadline = LocalDate.of(2026, 12, 31),
        savedCents = savedCents,
        targetCents = targetCents,
    )
}

private inline fun assertValidationError(expected: String, block: () -> Unit) {
    try {
        block()
        fail("Esperava IllegalArgumentException: $expected")
    } catch (e: IllegalArgumentException) {
        assertEquals(expected, e.message)
    }
}
