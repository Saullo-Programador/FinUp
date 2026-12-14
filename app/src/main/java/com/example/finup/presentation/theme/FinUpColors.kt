package com.example.finup.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Cores semânticas do FinUp além dos papéis padrão do Material 3. */
@Immutable
data class FinUpColors(
    val background: Color,
    val surface: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val brand: Color,
    val brandStrong: Color,
    val onBrand: Color,
    val hero: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val heroAccent: Color,
    val chip: Color,
    val chartBar: Color,
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val purple: Color,
    val purpleContainer: Color,
)

val LightFinUpColors = FinUpColors(
    background = FinLightSurface,
    surface = FinNeutral100,
    border = FinNeutralVariant90,
    textPrimary = FinNeutral10,
    textSecondary = FinNeutralVariant50,
    brand = FinGreen40,
    brandStrong = FinGreen30,
    onBrand = FinNeutral100,
    hero = FinGreen30,
    onHero = FinNeutral100,
    onHeroMuted = Color(0xFFC3D8CB),
    heroAccent = FinGreen80,
    chip = FinTeal90,
    chartBar = FinTeal80,
    income = FinGreen40,
    incomeContainer = FinGreen90,
    expense = FinRed40,
    expenseContainer = FinRed90,
    warning = FinGold40,
    warningContainer = FinGold90,
    purple = Color(0xFF7A4E9E),
    purpleContainer = Color(0xFFF0E8F6),
)

val DarkFinUpColors = FinUpColors(
    background = FinDarkSurface,
    surface = FinDarkSurfaceContainer,
    border = FinNeutralVariant30,
    textPrimary = FinNeutral90,
    textSecondary = FinNeutralVariant60,
    brand = FinGreen80,
    brandStrong = FinGreen90,
    onBrand = FinGreen10,
    hero = Color(0xFF18442F),
    onHero = FinNeutral100,
    onHeroMuted = Color(0xFFB7CFC0),
    heroAccent = FinGreen80,
    chip = FinTeal30,
    chartBar = Color(0xFF3F6B52),
    income = FinGreen80,
    incomeContainer = Color(0xFF1D3528),
    expense = FinRed80,
    expenseContainer = Color(0xFF3B231E),
    warning = FinGold80,
    warningContainer = Color(0xFF3A2C1C),
    purple = Color(0xFFC39BE2),
    purpleContainer = Color(0xFF2E2438),
)

val LocalFinUpColors = staticCompositionLocalOf { LightFinUpColors }
