package com.example.finup.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSizes
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

/** FormRow do redesign: linha `surface`, ícone, texto/placeholder e seta ">" opcional. */
@Composable
fun FormRow(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    isPlaceholder: Boolean = false,
    showChevron: Boolean = true,
    enabled: Boolean = true,
    error: String? = null,
) {
    val colors = FinUpThemeExtras.colors
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xxs)) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(FinUpRadii.input),
            color = colors.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = FinUpSizes.inputHeight)
                    .padding(horizontal = FinUpSpacing.md, vertical = FinUpSpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (error != null) colors.warning else colors.textSecondary,
                    modifier = Modifier.size(FinUpSizes.iconSmall),
                )
                Column(modifier = Modifier.weight(1f)) {
                    if (label != null) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                        )
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isPlaceholder || !enabled) colors.textSecondary else colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (showChevron) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(FinUpSizes.iconSmall),
                    )
                }
            }
        }
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.labelSmall,
                color = colors.warning,
                modifier = Modifier.padding(start = FinUpSpacing.xs),
            )
        }
    }
}

/** MenuTile do redesign: usado na grade 2 colunas do menu "Mais". */
@Composable
fun MenuTile(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = FinUpThemeExtras.colors.onIconBox,
    iconContainer: Color = FinUpThemeExtras.colors.iconBox,
    titleColor: Color = FinUpThemeExtras.colors.textPrimary,
) {
    val colors = FinUpThemeExtras.colors
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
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
                icon = icon,
                contentDescription = title,
                containerColor = iconContainer,
                contentColor = iconTint,
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** NotificationCard do redesign: ícone circular laranja, título, data | hora, mensagem, ponto de não lida. */
@Composable
fun FintrackNotificationCard(
    title: String,
    message: String,
    bankName: String,
    dateTimeLabel: String,
    isUnread: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(FinUpRadii.card),
        color = colors.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinUpSpacing.cardPadding),
            horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(FinUpSizes.iconBox)
                    .clip(CircleShape)
                    .background(colors.warningContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = bankName,
                    tint = colors.warning,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xxs)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (isUnread) {
                        Box(
                            modifier = Modifier
                                .padding(start = FinUpSpacing.xs)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colors.warning),
                        )
                    }
                }
                Text(
                    text = "$bankName  |  $dateTimeLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** TransactionGroup do redesign: card por data com linha horizontal e itens separados por divisores. */
@Composable
fun TransactionGroupCard(
    dateLabel: String,
    itemCount: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = FinUpThemeExtras.colors
    FinUpCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FinUpSpacing.cardPadding, vertical = FinUpSpacing.sm),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = FinUpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
            ) {
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textSecondary,
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = colors.surfaceVariant,
                )
                Text(
                    text = if (itemCount == 1) "1 item" else "$itemCount itens",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
            }
            content()
        }
    }
}

@Preview(name = "Rows & Tiles Escuro", showBackground = true)
@Composable
private fun RowsTilesDarkPreview() {
    FinUpTheme(darkTheme = true) {
        Column(
            Modifier.background(FinUpThemeExtras.colors.background).padding(FinUpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
        ) {
            FormRow(Icons.Outlined.AccountBalance, "Nubank", {}, label = "Conta")
            Row(horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm)) {
                MenuTile(Icons.Outlined.Person, "Perfil", "Seus dados pessoais", {}, Modifier.weight(1f))
                MenuTile(Icons.Outlined.AccountBalance, "Bancos", "Apps monitorados", {}, Modifier.weight(1f))
            }
            FintrackNotificationCard("Pix recebido", "Você recebeu R$ 150,00 de João.", "Nubank", "2 jul 2026 | 14:20", true, {})
        }
    }
}
