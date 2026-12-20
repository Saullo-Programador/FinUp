package com.example.finup.presentation.statement

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.TransactionType
import com.example.finup.presentation.theme.FinUpTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StatementScreenUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun clicarTransacao_mostraAcoesEditarEApagar() {
        val tx = tx("1", "Mercado")

        composeRule.setContent {
            FinUpTheme {
                StatementScreen(
                    state = StatementUiState(transactions = listOf(tx), isLoading = false),
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Mercado").performClick()
        composeRule.onNodeWithText("Editar").assertIsDisplayed()
        composeRule.onNodeWithText("Apagar").assertIsDisplayed()
    }

    @Test
    fun apagar_pedeConfirmacao_eConfirmaCallback() {
        val tx = tx("1", "Mercado")
        var deletes = 0

        composeRule.setContent {
            FinUpTheme {
                StatementScreen(
                    state = StatementUiState(
                        transactions = listOf(tx),
                        isLoading = false,
                        selectedTransaction = null,
                        isDeleteConfirmVisible = true,
                    ),
                    onBack = {},
                    onConfirmDelete = { deletes++ },
                )
            }
        }

        composeRule.onNodeWithText("Apagar transação?").assertIsDisplayed()
        composeRule.onNodeWithText("Apagar").performClick()
        composeRule.runOnIdle { assertEquals(1, deletes) }
    }

    private fun tx(id: String, merchant: String) = FinancialTransaction(
        id = id,
        sourceNotificationId = "n-$id",
        bankName = "Inter",
        packageName = "br.com.intermedium",
        amountCents = 1234,
        type = TransactionType.EXPENSE,
        merchant = merchant,
        description = "Compra no cartão",
        timestamp = 0L,
        rawTitle = "",
        rawContent = "",
    )
}
