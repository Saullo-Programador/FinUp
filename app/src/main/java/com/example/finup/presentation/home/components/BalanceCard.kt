package com.example.finup.presentation.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.outlined.Remove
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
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
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(colors.hero, colors.heroGradientEnd)
                )
            )
            .drawBehind { drawWaves(colors.heroAccent) }
            .padding(start = 20.dp, end = 10.dp, top = 8.dp, bottom = 18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Saldo disponível",
                style = MaterialTheme.typography.labelLarge,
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

        AnimatedContent(
            targetState = isVisible,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "balanceVisibility",
        ) { visible ->
            Text(
                text = if (visible) balanceCents.toBrl() else "R$ ••••••",
                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                color = colors.onHero,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(14.dp))
        VariationBadge(variationPercent, isVisible)
    }
}

@Composable
private fun VariationBadge(percent: Double, isVisible: Boolean) {
    val colors = FinUpThemeExtras.colors
    val value = String.format(Locale.forLanguageTag("pt-BR"), "%.1f", abs(percent))
    val isNeutral = abs(percent) < 0.05
    val isPositive = percent > 0.05
    val badgeColor = when {
        !isVisible || isNeutral -> colors.onHeroMuted
        isPositive -> Color(0xFF8CF0BD)
        else -> colors.heroError
    }
    val icon = when {
        isNeutral -> Icons.Outlined.Remove
        isPositive -> Icons.AutoMirrored.Outlined.TrendingUp
        else -> Icons.AutoMirrored.Outlined.TrendingDown
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .background(colors.onHero.copy(alpha = 0.14f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = when {
                    !isVisible -> "••%"
                    isNeutral -> "0,0%"
                    isPositive -> "+$value%"
                    else -> "−$value%"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = badgeColor,
            )
        }
        Text(
            text = if (isNeutral) "saldo consolidado" else "vs. mês anterior",
            style = MaterialTheme.typography.labelMedium,
            color = colors.onHeroMuted,
        )
    }
}
