package com.example.finup.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpSizes
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

/**
 * Cabeçalho principal do redesign: avatar 32 + nome à esquerda;
 * ícones de alternância de tema e notificação (com ponto laranja) à direita.
 */
@Composable
fun FintrackHomeHeader(
    userName: String,
    isDarkTheme: Boolean,
    hasUnreadNotifications: Boolean,
    onToggleTheme: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    val displayName = userName.trim().ifBlank { "FinUp" }
    val initial = displayName.firstOrNull()?.uppercase() ?: "F"

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(CircleShape),
            horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(FinUpSizes.avatar)
                    .clip(CircleShape)
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimary,
                )
            }
            Text(
                text = displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.size(FinUpSizes.touchMin),
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = if (isDarkTheme) "Usar tema claro" else "Usar tema escuro",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(FinUpSizes.icon),
                )
            }
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.size(FinUpSizes.touchMin),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = if (hasUnreadNotifications) "Notificações não lidas" else "Notificações",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(FinUpSizes.icon),
                    )
                    if (hasUnreadNotifications) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colors.warning),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Cabeçalho de telas internas: voltar + título pequeno à esquerda; ação opcional à direita.
 */
@Composable
fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = FinUpThemeExtras.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.xxs),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(FinUpSizes.touchMin),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Voltar",
                tint = colors.textPrimary,
                modifier = Modifier.size(FinUpSizes.icon),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (action != null) {
            action()
        }
    }
}

@Preview(name = "Header Escuro", showBackground = true)
@Composable
private fun FintrackHeadersDarkPreview() {
    FinUpTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(FinUpThemeExtras.colors.background)
                .padding(FinUpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.md),
        ) {
            FintrackHomeHeader("Mariana Costa", true, true, {}, {})
            ScreenHeader("Histórico", onBack = {})
        }
    }
}

@Preview(name = "Header Claro", showBackground = true)
@Composable
private fun FintrackHeadersLightPreview() {
    FinUpTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .background(FinUpThemeExtras.colors.background)
                .padding(FinUpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.md),
        ) {
            FintrackHomeHeader("Mariana Costa", false, true, {}, {})
            ScreenHeader("Histórico", onBack = {})
        }
    }
}
