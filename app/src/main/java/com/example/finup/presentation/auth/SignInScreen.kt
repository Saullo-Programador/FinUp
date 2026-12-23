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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.presentation.auth.components.AuthBrandHeader
import com.example.finup.presentation.auth.components.AuthCard
import com.example.finup.presentation.auth.components.AuthErrorText
import com.example.finup.presentation.auth.components.AuthPasswordField
import com.example.finup.presentation.auth.components.AuthPrimaryButton
import com.example.finup.presentation.auth.components.AuthSecondaryButton
import com.example.finup.presentation.components.FinUpInputField
import com.example.finup.presentation.components.TextLinkButton
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.BiometricHelper

@Composable
fun SignInRoute(
    onSignedIn: () -> Unit,
    onGoSignUp: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: SignInViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    LaunchedEffect(session?.username) {
        session?.username?.takeIf { it.isNotBlank() }?.let(viewModel::prefillUsername)
    }
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onSignedIn()
    }

    val canUseBiometric = session?.hasAccount == true &&
        settings.biometricLock &&
        BiometricHelper.canAuthenticate(context)

    SignInScreen(
        state = state,
        canUseBiometric = canUseBiometric,
        showBiometricHint = session?.hasAccount == true,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSignIn = viewModel::signIn,
        onBiometricClick = {
            if (activity != null) {
                BiometricHelper.authenticate(
                    activity = activity,
                    onSuccess = viewModel::onBiometricSuccess,
                    onError = { /* silencioso; usuário pode usar senha */ }
                )
            }
        },
        onGoSignUp = onGoSignUp,
        onForgotPassword = onForgotPassword,
    )
}

@Composable
fun SignInScreen(
    state: SignInUiState,
    canUseBiometric: Boolean,
    showBiometricHint: Boolean,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onBiometricClick: () -> Unit,
    onGoSignUp: () -> Unit,
    onForgotPassword: () -> Unit,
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
                title = "Bem-vindo de volta!",
                subtitle = "Entre com seu usuário e senha para acessar suas finanças.",
            )
            Spacer(Modifier.height(24.dp))
            AuthCard {
                FinUpInputField(
                    label = "Usuário",
                    value = state.username,
                    onValueChange = onUsernameChange,
                    placeholder = "Seu usuário",
                    icon = Icons.Outlined.Person,
                )
                AuthPasswordField(
                    label = "Senha",
                    value = state.password,
                    onValueChange = onPasswordChange,
                    icon = Icons.Outlined.Lock,
                    placeholder = "Sua senha",
                )
                AuthErrorText(state.error)
                AuthPrimaryButton(
                    text = if (state.isLoading) "Entrando..." else "Entrar",
                    onClick = onSignIn,
                    enabled = !state.isLoading,
                )
                if (canUseBiometric && showBiometricHint) {
                    AuthSecondaryButton(text = "Entrar com biometria", onClick = onBiometricClick)
                }
                TextLinkButton(
                    text = "Esqueci a senha",
                    onClick = onForgotPassword,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
            Spacer(Modifier.height(12.dp))
            TextLinkButton(
                text = "Não tem conta? Criar conta",
                onClick = onGoSignUp,
                color = colors.textSecondary,
            )
        }
    }
}

@Preview(name = "Claro", widthDp = 360, heightDp = 800)
@Composable
private fun SignInScreenLightPreview() {
    FinUpTheme(darkTheme = false) {
        SignInScreen(
            state = SignInUiState(username = "mariana"),
            canUseBiometric = true,
            showBiometricHint = true,
            onUsernameChange = {},
            onPasswordChange = {},
            onSignIn = {},
            onBiometricClick = {},
            onGoSignUp = {},
            onForgotPassword = {},
        )
    }
}

@Preview(name = "Escuro", widthDp = 360, heightDp = 800)
@Composable
private fun SignInScreenDarkPreview() {
    FinUpTheme(darkTheme = true) {
        SignInScreen(
            state = SignInUiState(username = "mariana"),
            canUseBiometric = true,
            showBiometricHint = true,
            onUsernameChange = {},
            onPasswordChange = {},
            onSignIn = {},
            onBiometricClick = {},
            onGoSignUp = {},
            onForgotPassword = {},
        )
    }
}
