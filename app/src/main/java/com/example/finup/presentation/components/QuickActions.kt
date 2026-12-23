package com.example.finup.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSizes
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

data class QuickActionItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/**
 * QuickActions do redesign: card com 4 ícones e "+"; expande para grade de 4 colunas com rótulos.
 */
@Composable
fun QuickActions(
    actions: List<QuickActionItem>,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    var expanded by rememberSaveable { mutableStateOf(false) }

    FinUpCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinUpSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                actions.take(4).forEach { item ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(FinUpRadii.item))
                            .clickable(onClick = item.onClick)
                            .padding(vertical = FinUpSpacing.xs),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xxs),
                    ) {
                        FtIconBox(
                            icon = item.icon,
                            contentDescription = item.label,
                            containerColor = colors.surfaceVariant,
                            contentColor = colors.textPrimary,
                            size = FinUpSizes.iconBox,
                        )
                        if (expanded) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(FinUpSizes.touchMin)
                        .clip(RoundedCornerShape(FinUpRadii.iconBox))
                        .clickable { expanded = !expanded },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.Close else Icons.Outlined.Add,
                        contentDescription = if (expanded) "Recolher atalhos" else "Expandir atalhos",
                        tint = colors.primary,
                        modifier = Modifier.size(FinUpSizes.icon),
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded && actions.size > 4,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xs)) {
                    actions.drop(4).chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.xs),
                        ) {
                            rowItems.forEach { item ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(FinUpRadii.item))
                                        .clickable(onClick = item.onClick)
                                        .padding(vertical = FinUpSpacing.xs),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xxs),
                                ) {
                                    FtIconBox(
                                        icon = item.icon,
                                        contentDescription = item.label,
                                        containerColor = colors.surfaceVariant,
                                        contentColor = colors.textPrimary,
                                        size = FinUpSizes.iconBox,
                                    )
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            repeat((4 - rowItems.size).coerceAtLeast(0)) {
                                Box(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "QuickActions Escuro", showBackground = true)
@Composable
private fun QuickActionsDarkPreview() {
    FinUpTheme(darkTheme = true) {
        Box(Modifier.background(FinUpThemeExtras.colors.background).padding(FinUpSpacing.xl)) {
            QuickActions(
                listOf(
                    QuickActionItem("Extrato", Icons.AutoMirrored.Outlined.ReceiptLong) {},
                    QuickActionItem("Metas", Icons.Outlined.TrackChanges) {},
                    QuickActionItem("Bancos", Icons.Outlined.AccountBalance) {},
                    QuickActionItem("Stats", Icons.Outlined.BarChart) {},
                    QuickActionItem("Alertas", Icons.Outlined.Notifications) {},
                    QuickActionItem("Perfil", Icons.Outlined.Person) {},
                )
            )
        }
    }
}
