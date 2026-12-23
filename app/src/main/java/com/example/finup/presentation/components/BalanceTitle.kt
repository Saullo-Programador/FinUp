package com.example.finup.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.finup.presentation.theme.FinUpSizes
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl

/** "Saldo" + valor grande (32sp) em `primary`. */
@Composable
fun BalanceTitle(
    balanceCents: Long,
    isVisible: Boolean,
    onToggleVisibility: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Saldo",
) {
    val colors = FinUpThemeExtras.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xxs)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            Text(
                text = if (isVisible) balanceCents.toBrl() else "R$ ••••••",
                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                color = colors.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(
            onClick = onToggleVisibility,
            modifier = Modifier.size(FinUpSizes.touchMin),
        ) {
            Icon(
                imageVector = if (isVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                contentDescription = if (isVisible) "Ocultar valores" else "Mostrar valores",
                tint = colors.textSecondary,
                modifier = Modifier.size(FinUpSizes.icon),
            )
        }
    }
}

@Preview(name = "BalanceTitle Escuro", showBackground = true)
@Composable
private fun BalanceTitleDarkPreview() {
    FinUpTheme(darkTheme = true) {
        Column(Modifier.background(FinUpThemeExtras.colors.background).padding(FinUpSpacing.xl)) {
            BalanceTitle(240_845L, true, {})
        }
    }
}

@Preview(name = "BalanceTitle Claro", showBackground = true)
@Composable
private fun BalanceTitleLightPreview() {
    FinUpTheme(darkTheme = false) {
        Column(Modifier.background(FinUpThemeExtras.colors.background).padding(FinUpSpacing.xl)) {
            BalanceTitle(240_845L, true, {})
        }
    }
}
