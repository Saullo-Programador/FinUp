package com.example.finup.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.finup.R

/**
 * Logo oficial do FinUp.
 *
 * Usa a imagem escura no tema claro e a imagem clara no tema escuro.
 *
 * Arquivos em `app/src/main/res/drawable-nodpi/`:
 * - `logo_finup_dark_trans.png`
 * - `logo_finup_light.png`
 */
@Composable
fun FinUpBrandImage(
    modifier: Modifier = Modifier,
    contentDescription: String? = "FinUp",
    preferLightInDarkTheme: Boolean = true,
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val logoRes = if (preferLightInDarkTheme && isDarkTheme) {
        R.drawable.logo_finup_dark_trans
    } else {
        R.drawable.logo_finup_light
    }

    Image(
        painter = painterResource(logoRes),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}
