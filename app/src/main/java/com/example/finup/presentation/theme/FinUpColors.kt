package com.example.finup.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Tokens semânticos obrigatórios do redesign Fintrack + aliases usados por
 * componentes enquanto migram para o novo padrão visual.
 */
@Immutable
data class FinUpColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val iconBox: Color,
    val onIconBox: Color,
    val warning: Color,
    val info: Color,
    // Derivados / compatibilidade sem sombras
    val border: Color,
    val surfaceSubtle: Color,
    val brand: Color,
    val brandStrong: Color,
    val onBrand: Color,
    val hero: Color,
    val heroGradientEnd: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val heroAccent: Color,
    val heroError: Color,
    val chip: Color,
    val chartBar: Color,
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val warningContainer: Color,
    val infoContainer: Color,
    val purple: Color,
    val purpleContainer: Color,
    val isDark: Boolean,
)

val LightFinUpColors = FinUpColors(
    background = FtLightBackground,
    surface = FtLightSurface,
    surfaceVariant = FtLightSurfaceVariant,
    primary = FtLightPrimary,
    onPrimary = FtLightOnPrimary,
    textPrimary = FtLightTextPrimary,
    textSecondary = FtLightTextSecondary,
    iconBox = FtLightIconBox,
    onIconBox = FtLightOnIconBox,
    warning = FtLightWarning,
    info = FtLightInfo,
    border = FtLightSurfaceVariant,
    surfaceSubtle = FtLightSurfaceVariant,
    brand = FtLightPrimary,
    brandStrong = FtLightPrimary,
    onBrand = FtLightOnPrimary,
    hero = FtLightPrimary,
    heroGradientEnd = FtLightPrimary,
    onHero = FtLightOnPrimary,
    onHeroMuted = Color(0xFFE9D5FF),
    heroAccent = FtLightIconBox,
    heroError = Color(0xFFFFD6C2),
    chip = FtLightIconBox,
    chartBar = FtLightSurfaceVariant,
    income = FtLightPrimary,
    incomeContainer = FtLightIconBox,
    expense = FtLightWarning,
    expenseContainer = Color(0xFFFDECE4),
    warningContainer = Color(0xFFFDECE4),
    infoContainer = Color(0xFFE6EFFC),
    purple = FtLightPrimary,
    purpleContainer = FtLightIconBox,
    isDark = false,
)

val DarkFinUpColors = FinUpColors(
    background = FtDarkBackground,
    surface = FtDarkSurface,
    surfaceVariant = FtDarkSurfaceVariant,
    primary = FtDarkPrimary,
    onPrimary = FtDarkOnPrimary,
    textPrimary = FtDarkTextPrimary,
    textSecondary = FtDarkTextSecondary,
    iconBox = FtDarkIconBox,
    onIconBox = FtDarkOnIconBox,
    warning = FtDarkWarning,
    info = FtDarkInfo,
    border = FtDarkSurfaceVariant,
    surfaceSubtle = FtDarkSurfaceVariant,
    brand = FtDarkPrimary,
    brandStrong = FtDarkPrimary,
    onBrand = FtDarkOnPrimary,
    hero = FtDarkSurface,
    heroGradientEnd = FtDarkSurface,
    onHero = FtDarkTextPrimary,
    onHeroMuted = FtDarkTextSecondary,
    heroAccent = FtDarkPrimary,
    heroError = FtDarkWarning,
    chip = Color(0xFF2F2842),
    chartBar = FtDarkSurfaceVariant,
    income = FtDarkPrimary,
    incomeContainer = Color(0xFF2F2842),
    expense = FtDarkWarning,
    expenseContainer = Color(0xFF3A2418),
    warningContainer = Color(0xFF3A2418),
    infoContainer = Color(0xFF1A2A42),
    purple = FtDarkPrimary,
    purpleContainer = Color(0xFF2F2842),
    isDark = true,
)

val LocalFinUpColors = staticCompositionLocalOf { DarkFinUpColors }

/** Converte o hex persistido na categoria (#RRGGBB ou #AARRGGBB) em Color. */
fun String.toFinUpColor(): Color {
    val value = removePrefix("#")
    val argb = if (value.length == 6) "FF$value" else value
    return runCatching { Color(argb.toLong(16)) }.getOrDefault(FinUpCategoryColors.Cyan)
}
