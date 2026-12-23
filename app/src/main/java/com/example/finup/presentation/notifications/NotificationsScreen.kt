package com.example.finup.presentation.notifications

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.AppNotification
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.FintrackNotificationCard
import com.example.finup.presentation.components.FtIconBox
import com.example.finup.presentation.components.PrimaryButton
import com.example.finup.presentation.components.ScreenHeader
import com.example.finup.presentation.components.SecondaryButtonComponent
import com.example.finup.presentation.components.TextLinkButton
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.NotificationPermissionHelper
import com.example.finup.util.toShortDatePtBr
import com.example.finup.util.toTimePtBr

@Composable
fun NotificationsScreen(
    onOpenBanks: () -> Unit,
    onOpenStatement: () -> Unit,
    onBack: () -> Unit = {},
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    NotificationsScreen(
        uiState = uiState,
        onClearHistory = viewModel::clearHistory,
        onMarkAsRead = viewModel::markAsRead,
        onMarkAllAsRead = viewModel::markAllAsRead,
        onOpenBanks = onOpenBanks,
        onOpenStatement = onOpenStatement,
        onBack = onBack,
    )
}

@Composable
fun NotificationsScreen(
    uiState: NotificationsUiState,
    onClearHistory: () -> Unit,
    onOpenBanks: () -> Unit,
    onOpenStatement: () -> Unit,
    onBack: () -> Unit = {},
    onMarkAsRead: (String) -> Unit = {},
    onMarkAllAsRead: () -> Unit = {},
) {
    val context = LocalContext.current
    val colors = FinUpThemeExtras.colors
    val hasUnread = uiState.notifications.any { !it.isRead }

    var hasNotificationAccess by remember {
        mutableStateOf(NotificationPermissionHelper.isNotificationAccessGranted(context))
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasNotificationAccess =
            NotificationPermissionHelper.isNotificationAccessGranted(context)
        if (hasNotificationAccess) {
            NotificationPermissionHelper.requestListenerRebind(context)
        }
    }

    Scaffold(containerColor = colors.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = FinUpSpacing.screenHorizontal, vertical = FinUpSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sectionGap),
        ) {
            ScreenHeader(
                title = "Notificações",
                onBack = onBack,
                action = if (hasUnread) {
                    {
                        Text(
                            text = "Marcar todas como lidas",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            modifier = Modifier
                                .clickable(onClick = onMarkAllAsRead)
                                .padding(horizontal = FinUpSpacing.xs, vertical = FinUpSpacing.xs),
                        )
                    }
                } else {
                    null
                },
            )

            if (hasNotificationAccess) {
                FinUpCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(FinUpSpacing.cardPadding),
                        horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FtIconBox(
                            icon = Icons.Outlined.VerifiedUser,
                            containerColor = colors.chip,
                            contentColor = colors.primary,
                            contentDescription = "Acesso ativo",
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Acesso ativo", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                            Text(
                                "Capturando apenas notificações de bancos habilitados.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            } else {
                FinUpCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = colors.warningContainer),
                ) {
                    Column(
                        modifier = Modifier.padding(FinUpSpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FtIconBox(
                                icon = Icons.Outlined.NotificationsOff,
                                containerColor = colors.surface,
                                contentColor = colors.warning,
                                contentDescription = "Permissão necessária",
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Permissão necessária", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                                Text(
                                    "Ative para registrar gastos automaticamente.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                        PrimaryButton(
                            text = "Habilitar acesso",
                            onClick = { NotificationPermissionHelper.openNotificationAccessSettings(context) },
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.md)) {
                TextLinkButton("Ver extrato", onClick = onOpenStatement, color = colors.primary)
                TextLinkButton("Bancos", onClick = onOpenBanks, color = colors.primary)
                TextLinkButton(
                    "Xiaomi autostart",
                    onClick = { NotificationPermissionHelper.openAutostartSettings(context) },
                    color = colors.textSecondary,
                )
            }

            when {
                uiState.isLoading -> Unit
                uiState.notifications.isEmpty() -> {
                    FinanceEmptyState(
                        title = "Nenhuma notificação",
                        description = "Ative o acesso e escolha seus bancos para receber alertas aqui.",
                        icon = Icons.Outlined.NotificationsActive,
                        actionLabel = "Escolher bancos",
                        onAction = onOpenBanks,
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = FinUpSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                    ) {
                        items(uiState.notifications, key = { it.id }) { notification ->
                            FintrackNotificationCard(
                                title = notification.title.ifBlank { "Sem título" },
                                message = notification.content.ifBlank { "Sem conteúdo disponível" },
                                bankName = notification.bankName,
                                dateTimeLabel = "${notification.timestamp.toShortDatePtBr()} | ${notification.timestamp.toTimePtBr()}",
                                isUnread = !notification.isRead,
                                onClick = { onMarkAsRead(notification.id) },
                            )
                        }
                    }

                    SecondaryButtonComponent(
                        text = "Limpar histórico",
                        onClick = onClearHistory,
                        border = BorderStroke(1.dp, colors.surfaceVariant),
                    )
                }
            }
        }
    }
}

private val sampleNotifications = listOf(
    AppNotification("1", "com.nu.production", "Nubank", "Compra aprovada", "Compra de R$ 45,90 no Supermercado Silva", System.currentTimeMillis() - 3600000, isRead = false),
    AppNotification("2", "br.com.inter.app", "Banco Inter", "Pix recebido", "Você recebeu um Pix de R$ 150,00 de João Santos", System.currentTimeMillis() - 7200000, isRead = true),
)

@Preview(name = "Notifications Escuro", widthDp = 375, heightDp = 812)
@Composable
private fun NotificationsDarkPreview() {
    FinUpTheme(darkTheme = true) {
        NotificationsScreen(NotificationsUiState(sampleNotifications, false), {}, {}, {})
    }
}
