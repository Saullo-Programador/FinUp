package com.example.finup.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * Tokens brutos de cor do FinUp — base Fintrack (tema escuro + roxo).
 * Os papéis do Material 3 ficam em Theme.kt e os tokens semânticos em FinUpColors.kt.
 */

// --------------------------------------------------------- Tema Escuro (referência Fintrack)
val FtDarkBackground = Color(0xFF141414)
val FtDarkSurface = Color(0xFF262626)
val FtDarkSurfaceVariant = Color(0xFF3A3A3A)
val FtDarkPrimary = Color(0xFFA78BFA)
val FtDarkOnPrimary = Color(0xFF141414)
val FtDarkTextPrimary = Color(0xFFF5F5F5)
val FtDarkTextSecondary = Color(0xFF9A9A9A)
val FtDarkIconBox = Color(0xFFF5F5F5)
val FtDarkOnIconBox = Color(0xFF141414)
val FtDarkWarning = Color(0xFFF26419)
val FtDarkInfo = Color(0xFF468EF3)

// --------------------------------------------------------- Tema Claro (derivado)
val FtLightBackground = Color(0xFFF5F5F8)
val FtLightSurface = Color(0xFFFFFFFF)
val FtLightSurfaceVariant = Color(0xFFE5E4EC)
val FtLightPrimary = Color(0xFF6D28D9)
val FtLightOnPrimary = Color(0xFFFFFFFF)
val FtLightTextPrimary = Color(0xFF17161C)
val FtLightTextSecondary = Color(0xFF5F5D6B)
val FtLightIconBox = Color(0xFFEDE9FE)
val FtLightOnIconBox = Color(0xFF4C1D95)
val FtLightWarning = Color(0xFFC2470A)
val FtLightInfo = Color(0xFF1D5FD1)

// --------------------------------------------------------- Aliases de compatibilidade
val FinGreen10 = Color(0xFF141414)
val FinGreen30 = FtLightPrimary
val FinGreen40 = FtLightPrimary
val FinGreen80 = FtDarkPrimary
val FinGreen90 = FtLightIconBox

val FinRed40 = FtLightWarning
val FinRed80 = FtDarkWarning
val FinRed90 = Color(0xFFFEE8DC)

val FinGold40 = FtLightWarning
val FinGold80 = FtDarkWarning

val FinNeutral0 = Color(0xFF000000)
val FinNeutral100 = Color(0xFFFFFFFF)
