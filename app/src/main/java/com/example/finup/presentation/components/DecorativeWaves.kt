package com.example.finup.presentation.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Linhas decorativas dos cards em destaque (Home, Metas, Perfil e Nova transação). */
fun DrawScope.drawWaves(color: Color) {
    val stroke = Stroke(width = 1.dp.toPx())
    val w = size.width
    val h = size.height

    repeat(9) { i ->
        val shift = i * 5.dp.toPx()

        drawOval(
            color = color.copy(alpha = 0.18f),
            topLeft = Offset(w * 0.56f + shift * 1.6f, -h * 0.55f),
            size = Size(w * 0.16f, h * 1.05f),
            style = stroke,
        )

        val path = Path().apply {
            moveTo(w * 0.48f, h * 0.42f + shift)
            cubicTo(
                w * 0.68f, h * 0.30f + shift,
                w * 0.78f, h * 0.90f + shift,
                w, h * 0.55f + shift,
            )
        }
        drawPath(path, color.copy(alpha = 0.22f), style = stroke)
    }
}
