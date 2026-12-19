package com.example.finup.presentation.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.AppNotification
import com.example.finup.presentation.components.ButtonComponent
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.SecondaryButtonComponent
import com.example.finup.presentation.components.TextLinkButton
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.util.NotificationPermissionHelper
import com.example.finup.util.formatTimestamp

@Composable
fun NotificationsScreen(
    onOpenBanks: () -> Unit,
    onOpenStatement: () -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    NotificationsScreen(
        uiState = uiState,
        onClearHistory = viewModel::clearHistory,
        onOpenBanks = onOpenBanks,
        onOpenStatement = onOpenStatement
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    uiState: NotificationsUiState,
    onClearHistory: () -> Unit,
    onOpenBanks: () -> Unit,
    onOpenStatement: () -> Unit,
) {
    val context = LocalContext.current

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FinUp") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    actionIconContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    TextLinkButton(text = "Extrato", onClick = onOpenStatement)
                    TextLinkButton(text = "Bancos", onClick = onOpenBanks)
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (hasNotificationAccess) {
                Text(
                    text = "Acesso às notificações ativo. Apenas notificações de bancos são capturadas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                ButtonComponent(
                    text = "Habilitar acesso às notificações",
                    onClick = {
                        NotificationPermissionHelper.openNotificationAccessSettings(context)
                    },
                )
            }

            TextLinkButton(
                text = "Xiaomi: ativar inicialização automática",
                onClick = { NotificationPermissionHelper.openAutostartSettings(context) },
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notificações bancárias",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = uiState.notifications.size.toString(),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading -> Unit

                uiState.notifications.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nenhuma notificação bancária capturada.\n" +
                                "Ative o acesso e selecione seus bancos.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = uiState.notifications,
                            key = { it.id }
                        ) { notification ->
                            NotificationCard(notification)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    SecondaryButtonComponent(
                        text = "Limpar histórico",
                        onClick = onClearHistory,
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(notification: AppNotification) {
    FinUpCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = notification.bankName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = notification.title.ifBlank { "Sem título" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = notification.content.ifBlank { "Sem conteúdo disponível" },
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = formatTimestamp(notification.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

private val sampleNotifications = listOf(
    AppNotification(
        id = "1",
        packageName = "com.nu.production",
        bankName = "Nubank",
        title = "Compra aprovada",
        content = "Compra de R$ 45,90 no Supermercado Silva",
        timestamp = System.currentTimeMillis() - 3600000
    ),
    AppNotification(
        id = "2",
        packageName = "br.com.inter.app",
        bankName = "Banco Inter",
        title = "Pix recebido",
        content = "Você recebeu um Pix de R$ 150,00 de João Santos",
        timestamp = System.currentTimeMillis() - 7200000
    ),
    AppNotification(
        id = "3",
        packageName = "com.itau",
        bankName = "Itaú",
        title = "Transferência realizada",
        content = "Transferência de R$ 200,00 realizada com sucesso",
        timestamp = System.currentTimeMillis() - 86400000
    )
)

@Preview(name = "Claro", widthDp = 360, heightDp = 800)
@Composable
private fun NotificationsScreenLightPreview() {
    FinUpTheme(darkTheme = false) {
        NotificationsScreen(
            uiState = NotificationsUiState(
                notifications = sampleNotifications,
                isLoading = false
            ),
            onClearHistory = {},
            onOpenBanks = {},
            onOpenStatement = {}
        )
    }
}

@Preview(name = "Escuro", widthDp = 360, heightDp = 800)
@Composable
private fun NotificationsScreenDarkPreview() {
    FinUpTheme(darkTheme = true) {
        NotificationsScreen(
            uiState = NotificationsUiState(
                notifications = sampleNotifications,
                isLoading = false
            ),
            onClearHistory = {},
            onOpenBanks = {},
            onOpenStatement = {}
        )
    }
}
