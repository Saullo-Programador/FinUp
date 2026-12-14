package com.example.finup.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.components.drawWaves
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl
import java.util.Locale
import kotlin.math.abs

@Composable
fun BalanceCard(
    balanceCents: Long,
    variationPercent: Double,
    isVisible: Boolean,
    onToggleVisibility: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.hero)
            .drawBehind { drawWaves(colors.heroAccent) }
            .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Saldo disponível",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onHeroMuted,
            )
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (isVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    contentDescription = if (isVisible) "Ocultar valores" else "Mostrar valores",
                    tint = colors.onHero,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Text(
            text = if (isVisible) balanceCents.toBrl() else "R$ ••••••",
            style = MaterialTheme.typography.displaySmall,
            color = colors.onHero,
        )
        Spacer(Modifier.height(12.dp))
        VariationBadge(variationPercent)
    }
}

@Composable
private fun VariationBadge(percent: Double) {
    val colors = FinUpThemeExtras.colors
    val value = String.format(Locale.forLanguageTag("pt-BR"), "%.1f", abs(percent))

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .background(colors.onHero.copy(alpha = 0.12f), RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (percent >= 0) Icons.AutoMirrored.Outlined.TrendingUp
                else Icons.AutoMirrored.Outlined.TrendingDown,
                contentDescription = null,
                tint = colors.heroAccent,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = "${if (percent >= 0) "+" else "−"} $value%",
                style = MaterialTheme.typography.labelMedium,
                color = colors.heroAccent,
            )
        }
        Text("vs. mês anterior", style = MaterialTheme.typography.labelMedium, color = colors.onHeroMuted)
    }
}
