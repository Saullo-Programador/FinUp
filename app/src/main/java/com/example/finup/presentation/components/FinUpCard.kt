package com.example.finup.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSizes
import com.example.finup.presentation.theme.FinUpThemeExtras

/**
 * Card plano sem sombras (camadas separadas por contraste background × surface).
 */
@Composable
fun FinUpCard(
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.cardColors(containerColor = FinUpThemeExtras.colors.surface),
    border: BorderStroke? = null,
    shape: Shape = RoundedCornerShape(FinUpRadii.card),
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = shape,
        colors = colors,
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content,
    )
}

/** Caixa quadrada arredondada de ícone (40dp, raio 12dp, iconBox/onIconBox). */
@Composable
fun FtIconBox(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = FinUpSizes.iconBox,
    iconSize: Dp = 20.dp,
    containerColor: Color = FinUpThemeExtras.colors.iconBox,
    contentColor: Color = FinUpThemeExtras.colors.onIconBox,
    contentDescription: String? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(containerColor, RoundedCornerShape(FinUpRadii.iconBox)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(iconSize),
        )
    }
}
