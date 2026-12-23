package com.example.finup.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val LightColorScheme = lightColorScheme(
    primary = FtLightPrimary,
    onPrimary = FtLightOnPrimary,
    primaryContainer = FtLightIconBox,
    onPrimaryContainer = FtLightOnIconBox,
    secondary = FtLightPrimary,
    onSecondary = FtLightOnPrimary,
    secondaryContainer = FtLightSurfaceVariant,
    onSecondaryContainer = FtLightTextPrimary,
    tertiary = FtLightInfo,
    onTertiary = FtLightOnPrimary,
    tertiaryContainer = FtLightSurfaceVariant,
    onTertiaryContainer = FtLightTextPrimary,
    error = FtLightWarning,
    onError = FtLightOnPrimary,
    errorContainer = FtLightSurfaceVariant,
    onErrorContainer = FtLightWarning,
    background = FtLightBackground,
    onBackground = FtLightTextPrimary,
    surface = FtLightSurface,
    onSurface = FtLightTextPrimary,
    surfaceVariant = FtLightSurfaceVariant,
    onSurfaceVariant = FtLightTextSecondary,
    surfaceContainerLowest = FtLightSurface,
    surfaceContainerLow = FtLightSurface,
    surfaceContainer = FtLightSurface,
    surfaceContainerHigh = FtLightSurfaceVariant,
    surfaceContainerHighest = FtLightSurfaceVariant,
    outline = FtLightSurfaceVariant,
    outlineVariant = FtLightSurfaceVariant,
    scrim = FinNeutral0,
)

private val DarkColorScheme = darkColorScheme(
    primary = FtDarkPrimary,
    onPrimary = FtDarkOnPrimary,
    primaryContainer = FtDarkIconBox,
    onPrimaryContainer = FtDarkOnIconBox,
    secondary = FtDarkPrimary,
    onSecondary = FtDarkOnPrimary,
    secondaryContainer = FtDarkSurfaceVariant,
    onSecondaryContainer = FtDarkTextPrimary,
    tertiary = FtDarkInfo,
    onTertiary = FtDarkOnPrimary,
    tertiaryContainer = FtDarkSurfaceVariant,
    onTertiaryContainer = FtDarkTextPrimary,
    error = FtDarkWarning,
    onError = FtDarkOnPrimary,
    errorContainer = FtDarkSurfaceVariant,
    onErrorContainer = FtDarkWarning,
    background = FtDarkBackground,
    onBackground = FtDarkTextPrimary,
    surface = FtDarkSurface,
    onSurface = FtDarkTextPrimary,
    surfaceVariant = FtDarkSurfaceVariant,
    onSurfaceVariant = FtDarkTextSecondary,
    surfaceContainerLowest = FtDarkBackground,
    surfaceContainerLow = FtDarkSurface,
    surfaceContainer = FtDarkSurface,
    surfaceContainerHigh = FtDarkSurfaceVariant,
    surfaceContainerHighest = FtDarkSurfaceVariant,
    outline = FtDarkSurfaceVariant,
    outlineVariant = FtDarkSurfaceVariant,
    scrim = FinNeutral0,
)

private val FinUpShapes = Shapes(
    small = RoundedCornerShape(FinUpRadii.item),
    medium = RoundedCornerShape(FinUpRadii.input),
    large = RoundedCornerShape(FinUpRadii.card),
    extraLarge = RoundedCornerShape(FinUpRadii.card),
)

@Composable
fun FinUpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkFinUpColors else LightFinUpColors

    CompositionLocalProvider(LocalFinUpColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = FinUpShapes,
            content = content,
        )
    }
}

/** Acesso centralizado aos tokens semânticos do FinUp. */
object FinUpThemeExtras {
    val colors: FinUpColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFinUpColors.current
}
