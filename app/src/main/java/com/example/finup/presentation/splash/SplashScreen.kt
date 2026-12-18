package com.example.finup.presentation.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.presentation.components.FinUpBrandImage
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SplashRoute(
    onGoHome: () -> Unit,
    onGoSignIn: () -> Unit,
    onGoSignUp: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val session by viewModel.session.collectAsStateWithLifecycle()

    LaunchedEffect(session) {
        val current = session ?: return@LaunchedEffect
        delay(700.milliseconds) // pequeno respiro para a splash
        when {
            !current.hasAccount -> onGoSignUp()
            current.isLoggedIn -> onGoHome()
            else -> onGoSignIn()
        }
    }

    SplashScreen()
}

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val colors = FinUpThemeExtras.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,

        ) {
            FinUpBrandImage(
                modifier = Modifier.size(width = 260.dp, height = 146.dp),
            )
//            Text(
//                "Seu controle financeiro, no seu dispositivo.",
//                style = MaterialTheme.typography.bodyMedium,
//                color = colors.textSecondary,
//            )
//            Spacer(Modifier.height(14.dp))
            CircularProgressIndicator(color = colors.brand)
        }
    }
}

@Preview(name = "Claro", widthDp = 360, heightDp = 800)
@Composable
private fun SplashLightPreview() {
    FinUpTheme(darkTheme = false) {
        SplashScreen()
    }
}

@Preview(name = "Escuro", widthDp = 360, heightDp = 800)
@Composable
private fun SplashDarkPreview() {
    FinUpTheme(darkTheme = true) {
        SplashScreen()
    }
}
