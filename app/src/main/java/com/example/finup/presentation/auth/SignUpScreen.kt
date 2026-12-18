package com.example.finup.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.presentation.auth.components.AuthBrandHeader
import com.example.finup.presentation.auth.components.AuthCard
import com.example.finup.presentation.auth.components.AuthErrorText
import com.example.finup.presentation.auth.components.AuthPasswordField
import com.example.finup.presentation.auth.components.AuthPrimaryButton
import com.example.finup.presentation.components.FinUpTextField
import com.example.finup.presentation.components.FormField
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun SignUpRoute(
    onSignedUp: () -> Unit,
    onGoSignIn: () -> Unit,
    viewModel: SignUpViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSuccess) { if (state.isSuccess) onSignedUp() }

    SignUpScreen(
        state = state,
        onNameChange = viewModel::onNameChange,
        onUsernameChange = viewModel::onUsernameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onSignUp = viewModel::signUp,
        onGoSignIn = onGoSignIn,
    )
}

@Composable
fun SignUpScreen(
    state: SignUpUiState,
    onNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSignUp: () -> Unit,
    onGoSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Scaffold(modifier = modifier, containerColor = colors.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AuthBrandHeader(
                title = "Crie sua conta",
                subtitle = "Sua conta fica salva apenas neste dispositivo.",
            )
            Spacer(Modifier.height(24.dp))
            AuthCard {
                FormField(label = "Nome") {
                    FinUpTextField(state.name, onNameChange, "Seu nome", Icons.Outlined.Person)
                }
                FormField(label = "Usuário") {
                    FinUpTextField(state.username, onUsernameChange, "Ex.: mariana", Icons.Outlined.Person)
                }
                FormField(label = "E-mail") {
                    FinUpTextField(state.email, onEmailChange, "voce@exemplo.com", Icons.Outlined.Email)
                }
                AuthPasswordField("Senha", state.password, onPasswordChange, Icons.Outlined.Lock, "Mínimo 6 caracteres")
                AuthPasswordField("Confirmar senha", state.confirmPassword, onConfirmPasswordChange, Icons.Outlined.Lock, "Repita a senha")
                AuthErrorText(state.error)
                Spacer(Modifier.height(6.dp))
                AuthPrimaryButton(
                    text = if (state.isLoading) "Criando conta..." else "Criar conta",
                    onClick = onSignUp,
                    enabled = !state.isLoading,
                )
            }
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onGoSignIn) {
                Text("Já tenho conta? Entrar", color = colors.textSecondary)
            }
        }
    }
}

@Preview(name = "Claro", widthDp = 360, heightDp = 800)
@Composable
private fun SignUpScreenLightPreview() {
    FinUpTheme(darkTheme = false) {
        SignUpScreen(
            state = SignUpUiState(
                name = "Mariana Silva",
                username = "mariana",
                email = "mariana@exemplo.com",
            ),
            onNameChange = {},
            onUsernameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onSignUp = {},
            onGoSignIn = {},
        )
    }
}

@Preview(name = "Escuro", widthDp = 360, heightDp = 800)
@Composable
private fun SignUpScreenDarkPreview() {
    FinUpTheme(darkTheme = true) {
        SignUpScreen(
            state = SignUpUiState(
                name = "Mariana Silva",
                username = "mariana",
                email = "mariana@exemplo.com",
            ),
            onNameChange = {},
            onUsernameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onSignUp = {},
            onGoSignIn = {},
        )
    }
}
