package com.example.finup.presentation.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Tokens de espaçamento do redesign Fintrack (base 8dp). */
object FinUpSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val cardPadding = 16.dp
    val cardPaddingLarge = 20.dp
    val screenHorizontal = 24.dp
    val sectionGap = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

/** Tokens de raio de canto do redesign Fintrack. */
object FinUpRadii {
    val item = 10.dp
    val input = 12.dp
    val button = 12.dp
    val iconBox = 12.dp
    val card = 16.dp
    val pill = 50.dp
}

/** Tokens de dimensão padrão do redesign Fintrack. */
object FinUpSizes {
    val avatar = 32.dp
    val iconBox = 40.dp
    val icon = 24.dp
    val iconSmall = 18.dp
    val inputHeight = 46.dp
    val buttonHeight = 48.dp
    val touchMin = 48.dp
    val fab = 52.dp
    val bottomBarHeight = 68.dp
}

/** Paleta de categorias (iguais nos temas claro e escuro). */
object FinUpCategoryColors {
    val Red = Color(0xFFE63B1F)
    val Orange = Color(0xFFF26419)
    val Green = Color(0xFF10A800)
    val Cyan = Color(0xFF12A8C4)
    val Pink = Color(0xFFE8489B)

    val all: List<Color> = listOf(Red, Orange, Green, Cyan, Pink)
}
