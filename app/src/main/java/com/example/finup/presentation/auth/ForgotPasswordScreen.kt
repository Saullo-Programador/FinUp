package com.example.finup.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.finup.presentation.theme.FinUpTheme
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.presentation.auth.components.AuthBrandHeader
import com.example.finup.presentation.auth.components.AuthCard
import com.example.finup.presentation.auth.components.AuthErrorText
import com.example.finup.presentation.auth.components.AuthPasswordField
import com.example.finup.presentation.auth.components.AuthPrimaryButton
import com.example.finup.presentation.components.FinUpInputField
import com.example.finup.presentation.components.TextLinkButton
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun ForgotPasswordRoute(
    onRecovered: () -> Unit,
    onBack: () -> Unit,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSuccess) { if (state.isSuccess) onRecovered() }

    ForgotPasswordScreen(
        state = state,
        onUsernameChange = viewModel::onUsernameChange,
        onEmailChange = viewModel::onEmailChange,
        onNewPasswordChange = viewModel::onNewPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onSubmit = viewModel::submit,
        onBack = onBack,
    )
}

@Composable
fun ForgotPasswordScreen(
    state: ForgotPasswordUiState,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Scaffold(modifier = modifier, containerColor = colors.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AuthBrandHeader(
                title = "Recuperar senha",
                subtitle = "Como o app é offline, confirme seu usuário e e-mail cadastrados para definir uma nova senha.",
            )
            Spacer(Modifier.height(24.dp))
            AuthCard {
                FinUpInputField("Usuário", state.username, onUsernameChange, "Seu usuário", Icons.Outlined.Person)
                FinUpInputField("E-mail cadastrado", state.email, onEmailChange, "voce@exemplo.com", Icons.Outlined.Email)
                AuthPasswordField("Nova senha", state.newPassword, onNewPasswordChange, Icons.Outlined.Lock, "Mínimo 6 caracteres")
                AuthPasswordField("Confirmar nova senha", state.confirmPassword, onConfirmPasswordChange, Icons.Outlined.Lock, "Repita a senha")
                AuthErrorText(state.error)
                AuthPrimaryButton(
                    text = if (state.isLoading) "Salvando..." else "Redefinir senha",
                    onClick = onSubmit,
                    enabled = !state.isLoading,
                )
            }
            Spacer(Modifier.height(12.dp))
            TextLinkButton(
                text = "Voltar para o login",
                onClick = onBack,
                color = colors.textSecondary,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ForgotPasswordScreenPreview() {
    FinUpTheme {
        ForgotPasswordScreen(
            state = ForgotPasswordUiState(
                username = "usuario_exemplo",
                email = "usuario@exemplo.com",
            ),
            onUsernameChange = {},
            onEmailChange = {},
            onNewPasswordChange = {},
            onConfirmPasswordChange = {},
            onSubmit = {},
            onBack = {},
        )
    }
}
