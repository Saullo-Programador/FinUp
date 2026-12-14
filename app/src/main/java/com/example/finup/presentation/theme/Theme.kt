package com.example.finup.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext

/**
 * Esquema claro do FinUp.
 */
private val LightColorScheme = lightColorScheme(
    primary = FinGreen40,
    onPrimary = FinNeutral100,
    primaryContainer = FinGreen90,
    onPrimaryContainer = FinGreen10,

    secondary = FinTeal40,
    onSecondary = FinNeutral100,
    secondaryContainer = FinTeal90,
    onSecondaryContainer = FinTeal10,

    tertiary = FinGold40,
    onTertiary = FinNeutral100,
    tertiaryContainer = FinGold90,
    onTertiaryContainer = FinGold10,

    error = FinRed40,
    onError = FinNeutral100,
    errorContainer = FinRed90,
    onErrorContainer = FinRed10,

    background = FinLightSurface,
    onBackground = FinNeutral10,
    surface = FinLightSurface,
    onSurface = FinNeutral10,
    surfaceVariant = FinNeutralVariant90,
    onSurfaceVariant = FinNeutralVariant30,

    surfaceDim = FinLightSurfaceDim,
    surfaceBright = FinLightSurface,
    surfaceContainerLowest = FinNeutral100,
    surfaceContainerLow = FinLightSurfaceContainerLow,
    surfaceContainer = FinLightSurfaceContainer,
    surfaceContainerHigh = FinLightSurfaceContainerHigh,
    surfaceContainerHighest = FinLightSurfaceContainerHighest,

    outline = FinNeutralVariant50,
    outlineVariant = FinNeutralVariant80,
    inverseSurface = FinNeutral20,
    inverseOnSurface = FinNeutral95,
    inversePrimary = FinGreen80,
    scrim = FinNeutral0
)

/**
 * Esquema escuro do FinUp.
 */
private val DarkColorScheme = darkColorScheme(
    primary = FinGreen80,
    onPrimary = FinGreen10,
    primaryContainer = FinGreen30,
    onPrimaryContainer = FinGreen90,

    secondary = FinTeal80,
    onSecondary = FinTeal10,
    secondaryContainer = FinTeal30,
    onSecondaryContainer = FinTeal90,

    tertiary = FinGold80,
    onTertiary = FinGold10,
    tertiaryContainer = FinGold30,
    onTertiaryContainer = FinGold90,

    error = FinRed80,
    onError = FinRed10,
    errorContainer = FinRed30,
    onErrorContainer = FinRed90,

    background = FinDarkSurface,
    onBackground = FinNeutral90,
    surface = FinDarkSurface,
    onSurface = FinNeutral90,
    surfaceVariant = FinNeutralVariant30,
    onSurfaceVariant = FinNeutralVariant80,

    surfaceDim = FinDarkSurface,
    surfaceBright = FinDarkSurfaceBright,
    surfaceContainerLowest = FinNeutral6,
    surfaceContainerLow = FinDarkSurfaceContainerLow,
    surfaceContainer = FinDarkSurfaceContainer,
    surfaceContainerHigh = FinDarkSurfaceContainerHigh,
    surfaceContainerHighest = FinDarkSurfaceContainerHighest,

    outline = FinNeutralVariant60,
    outlineVariant = FinNeutralVariant30,
    inverseSurface = FinNeutral90,
    inverseOnSurface = FinNeutral20,
    inversePrimary = FinGreen40,
    scrim = FinNeutral0
)

@Composable
fun FinUpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // A marca FinUp usa paleta fixa por padrão para preservar identidade.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val extendedColors = if (darkTheme) DarkFinUpColors else LightFinUpColors

    CompositionLocalProvider(LocalFinUpColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

/** Acesso às cores semânticas extras do FinUp (hero, borda, chip etc.). */
object FinUpThemeExtras {
    val colors: FinUpColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFinUpColors.current
}
