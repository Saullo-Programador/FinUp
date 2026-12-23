package com.example.finup.presentation.splash

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.presentation.components.FinUpBrandImage
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private data class OnboardingPage(
    val title: String,
    val description: String,
    val button: String,
)

private val onboardingPages = listOf(
    OnboardingPage(
        title = "Controle suas finanças",
        description = "Acompanhe saldo, receitas e gastos em um só lugar, com clareza.",
        button = "Próximo",
    ),
    OnboardingPage(
        title = "Registre em segundos",
        description = "Adicione lançamentos e veja seu histórico organizado por data.",
        button = "Próximo",
    ),
    OnboardingPage(
        title = "Alcance suas metas",
        description = "Defina objetivos e acompanhe seu progresso no seu ritmo.",
        button = "Começar",
    ),
)

@Composable
fun SplashRoute(
    onGoHome: () -> Unit,
    onGoSignIn: () -> Unit,
    onGoSignUp: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    var destination by remember { mutableStateOf<(() -> Unit)?>(null) }

    LaunchedEffect(session) {
        val current = session ?: return@LaunchedEffect
        delay(500.milliseconds)
        destination = when {
            !current.hasAccount -> onGoSignUp
            current.isLoggedIn -> onGoHome
            else -> onGoSignIn
        }
    }

    val current = session
    val isFirstRun = current?.hasAccount == false
    if (isFirstRun) {
        OnboardingScreen(
            onFinish = { (destination ?: onGoSignUp)() },
        )
    } else {
        SplashScreen()
        // Quando destino resolver (usuário já tem conta), navega automaticamente.
        LaunchedEffect(destination) {
            destination?.invoke()
        }
    }
}

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    var page by rememberSaveable { mutableIntStateOf(0) }
    val current = onboardingPages[page]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = FinUpSpacing.screenHorizontal),
    ) {
        TextButton(
            onClick = onFinish,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = FinUpSpacing.md),
        ) {
            Text("Pular", color = colors.textSecondary, style = MaterialTheme.typography.labelLarge)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 72.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FinUpBrandImage(modifier = Modifier.size(width = 140.dp, height = 76.dp))

            Spacer(Modifier.weight(1f))

            // Ilustração central (círculo em degradê laranja→azul) — decorativa, sem dado falso
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(colors.warning, colors.info)
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(colors.background.copy(alpha = 0.18f)),
                )
            }

            Spacer(Modifier.height(FinUpSpacing.xxl))

            AnimatedContent(
                targetState = page,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "onboarding-page",
            ) { index ->
                val p = onboardingPages[index]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = p.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(FinUpSpacing.sm))
                    Text(
                        text = p.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = FinUpSpacing.md),
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                onboardingPages.indices.forEach { i ->
                    val active = i == page
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (active) 20.dp else 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (active) colors.primary else colors.surfaceVariant),
                    )
                }
            }

            Spacer(Modifier.height(FinUpSpacing.xl))

            Button(
                onClick = {
                    if (page < onboardingPages.lastIndex) page++ else onFinish()
                },
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(48.dp),
                shape = RoundedCornerShape(FinUpRadii.button),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ),
            ) {
                Text(current.button, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val colors = FinUpThemeExtras.colors
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.92f) }

    LaunchedEffect(Unit) {
        launch { alpha.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing)) }
        launch { scale.animateTo(1f, animationSpec = tween(600, easing = FastOutSlowInEasing)) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    this.alpha = alpha.value
                    scaleX = scale.value
                    scaleY = scale.value
                },
        ) {
            FinUpBrandImage(
                modifier = Modifier.size(width = 248.dp, height = 136.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Seu controle financeiro, no seu dispositivo.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = colors.primary,
                trackColor = colors.surfaceVariant,
                strokeWidth = 3.dp,
            )
        }
    }
}

@Preview(name = "Onboarding Escuro", widthDp = 360, heightDp = 800)
@Composable
private fun OnboardingDarkPreview() {
    FinUpTheme(darkTheme = true) { OnboardingScreen(onFinish = {}) }
}

@Preview(name = "Onboarding Claro", widthDp = 360, heightDp = 800)
@Composable
private fun OnboardingLightPreview() {
    FinUpTheme(darkTheme = false) { OnboardingScreen(onFinish = {}) }
}

@Preview(name = "Splash Escuro", widthDp = 360, heightDp = 800)
@Composable
private fun SplashDarkPreview() {
    FinUpTheme(darkTheme = true) { SplashScreen() }
}
