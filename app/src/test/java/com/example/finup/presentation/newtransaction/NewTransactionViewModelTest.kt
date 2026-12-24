package com.example.finup.presentation.newtransaction

import com.example.finup.domain.model.CategoryIconKey
import com.example.finup.domain.model.PaymentMethod
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.model.defaultCategories
import com.example.finup.domain.usecase.GetTransactionByIdUseCase
import com.example.finup.domain.usecase.ObserveCategoriesUseCase
import com.example.finup.domain.usecase.SaveCategoryUseCase
import com.example.finup.domain.usecase.SaveManualTransactionUseCase
import com.example.finup.domain.usecase.UpdateTransactionUseCase
import com.example.finup.domain.usecase.RemoveNotificationUseCase
import com.example.finup.testing.FakeCategoryRepository
import com.example.finup.testing.FakeNotificationRepository
import com.example.finup.testing.FakeTransactionRepository
import com.example.finup.testing.MainDispatcherRule
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NewTransactionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        txRepo: FakeTransactionRepository = FakeTransactionRepository(),
        categoryRepo: FakeCategoryRepository = FakeCategoryRepository(),
    ): NewTransactionViewModel {
        val notifRepo = FakeNotificationRepository()
        return NewTransactionViewModel(
            saveManualTransactionUseCase = SaveManualTransactionUseCase(txRepo),
            updateTransactionUseCase = UpdateTransactionUseCase(
                txRepo,
                RemoveNotificationUseCase(notifRepo),
            ),
            getTransactionByIdUseCase = GetTransactionByIdUseCase(txRepo),
            observeCategoriesUseCase = ObserveCategoriesUseCase(categoryRepo),
            saveCategoryUseCase = SaveCategoryUseCase(categoryRepo),
        )
    }

    @Test
    fun `save exibe erros de campos obrigatorios`() = runTest {
        val txRepo = FakeTransactionRepository()
        val viewModel = createViewModel(txRepo)

        viewModel.save()

        val errors = viewModel.uiState.value.errors
        assertEquals("Informe um valor", errors.amount)
        assertEquals("Informe a descrição", errors.description)
        assertEquals("Selecione a categoria", errors.category)
        assertEquals("Selecione a conta", errors.account)
        assertTrue(errors.hasAny)
        assertTrue(txRepo.items.isEmpty())
    }

    @Test
    fun `save cria transacao manual com campos preenchidos`() = runTest {
        val txRepo = FakeTransactionRepository()
        val viewModel = createViewModel(txRepo)
        val date = LocalDate.of(2026, 12, 20)
        val category = defaultCategories.first { it.type == TransactionType.EXPENSE }

        viewModel.onTypeChange(TransactionType.EXPENSE)
        viewModel.onAmountChange(4590L)
        viewModel.onDescriptionChange("  Mercado  ")
        viewModel.onDateChange(date)
        viewModel.onCategoryChange(category)
        viewModel.onPaymentMethodChange(PaymentMethod.CREDIT)
        viewModel.onInstallmentsChange(3)
        viewModel.onAccountChange("Carteira")
        viewModel.onNotesChange("  compra do mês  ")
        viewModel.save()

        assertTrue(viewModel.uiState.value.isSaved)
        val saved = txRepo.items.values.single()
        assertEquals(TransactionType.EXPENSE, saved.type)
        assertEquals(4590L, saved.amountCents)
        assertEquals("Mercado", saved.merchant)
        assertEquals("Carteira", saved.bankName)
        assertTrue(saved.description.contains("Crédito 3x"))
        assertTrue(saved.description.contains("compra do mês"))
    }

    @Test
    fun `onTypeChange limpa categoria e onPaymentMethodChange reseta parcelas`() = runTest {
        val viewModel = createViewModel()
        val expenseCategory = defaultCategories.first { it.type == TransactionType.EXPENSE }

        viewModel.onTypeChange(TransactionType.EXPENSE)
        viewModel.onCategoryChange(expenseCategory)
        viewModel.onPaymentMethodChange(PaymentMethod.CREDIT)
        viewModel.onInstallmentsChange(4)

        assertEquals(4, viewModel.uiState.value.installments)

        viewModel.onPaymentMethodChange(PaymentMethod.PIX)
        assertEquals(1, viewModel.uiState.value.installments)

        viewModel.onTypeChange(TransactionType.INCOME)
        assertNull(viewModel.uiState.value.category)
        assertEquals(TransactionType.INCOME, viewModel.uiState.value.newCategory.type)
    }

    @Test
    fun `createCategory valida nome vazio e duplicidade`() = runTest {
        val categoryRepo = FakeCategoryRepository()
        val viewModel = createViewModel(categoryRepo = categoryRepo)

        viewModel.onOpenCategorySheet()
        viewModel.onNewCategoryTypeChange(TransactionType.EXPENSE)
        viewModel.createCategory()
        assertEquals("Informe o nome da categoria", viewModel.uiState.value.newCategory.nameError)

        viewModel.onNewCategoryNameChange("Alimentação")
        viewModel.createCategory()
        assertEquals("Já existe uma categoria com esse nome", viewModel.uiState.value.newCategory.nameError)
        assertTrue(categoryRepo.saved.isEmpty())

        viewModel.onNewCategoryNameChange("  Pets  ")
        viewModel.onNewCategoryIconChange(CategoryIconKey.CATEGORY)
        viewModel.createCategory()

        val created = categoryRepo.saved.single()
        assertEquals("Pets", created.name)
        assertTrue(created.id.startsWith("custom-"))
        assertEquals(created, viewModel.uiState.value.category)
        assertFalse(viewModel.uiState.value.isCategorySheetVisible)
    }

    @Test
    fun `loadTransaction preenche estado para edicao`() = runTest {
        val txRepo = FakeTransactionRepository(
            listOf(
                com.example.finup.testing.testTransaction(
                    id = "tx-edit",
                    amountCents = 9990L,
                    type = TransactionType.EXPENSE,
                    merchant = "Padaria",
                    description = "Alimentação · Crédito 2x",
                    bankName = "Carteira",
                )
            )
        )
        val viewModel = createViewModel(txRepo = txRepo)

        viewModel.loadTransaction("tx-edit")

        val state = viewModel.uiState.value
        assertTrue(state.isEdit)
        assertEquals(9990L, state.amountCents)
        assertEquals("Padaria", state.description)
        assertEquals(PaymentMethod.CREDIT, state.paymentMethod)
        assertEquals(2, state.installments)
        assertEquals("Carteira", state.account)
        assertEquals("Alimentação", state.category?.name)
    }
}
