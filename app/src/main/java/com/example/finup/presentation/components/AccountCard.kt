package com.example.finup.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl

/**
 * AccountCard do redesign: caixa de ícone clara no topo, valor e nome da conta embaixo.
 * Pensado para carrossel horizontal.
 */
@Composable
fun AccountCard(
    bankName: String,
    balanceCents: Long,
    isVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Surface(
        onClick = onClick,
        modifier = modifier.width(156.dp),
        shape = RoundedCornerShape(FinUpRadii.card),
        color = colors.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinUpSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
        ) {
            FtIconBox(
                icon = Icons.Outlined.AccountBalance,
                contentDescription = bankName,
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isVisible) balanceCents.toBrl() else "R$ ••••",
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = bankName,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(name = "AccountCard Escuro", showBackground = true)
@Composable
private fun AccountCardDarkPreview() {
    FinUpTheme(darkTheme = true) {
        Box(Modifier.background(FinUpThemeExtras.colors.background).padding(FinUpSpacing.xl)) {
            AccountCard("Nubank", 145_000L, true, {})
        }
    }
}
