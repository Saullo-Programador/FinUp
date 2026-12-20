package com.example.finup.presentation.settings

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.finup.presentation.settings.components.ResetDataDialog
import com.example.finup.presentation.theme.FinUpTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ResetDataDialogUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun mostraCamposEConfirmaComSenha() {
        var confirmations = 0

        composeRule.setContent {
            FinUpTheme {
                ResetDataDialog(
                    password = "123456",
                    passwordVisible = false,
                    error = null,
                    isResetting = false,
                    canUseBiometric = true,
                    onPasswordChange = {},
                    onTogglePasswordVisible = {},
                    onDismiss = {},
                    onConfirmPassword = { confirmations++ },
                    onConfirmBiometric = {},
                )
            }
        }

        composeRule.onNodeWithText("Apagar todos os dados").assertIsDisplayed()
        composeRule.onNodeWithText("Confirme sua senha").assertIsDisplayed()
        composeRule.onNodeWithText("Usar biometria").assertIsDisplayed()
        composeRule.onNodeWithText("Apagar dados").performClick()
        composeRule.runOnIdle { assertEquals(1, confirmations) }
    }
}
