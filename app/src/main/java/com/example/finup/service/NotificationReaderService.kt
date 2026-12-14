package com.example.finup.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.finup.domain.bank.BankCatalog
import com.example.finup.domain.model.AppNotification
import com.example.finup.domain.usecase.FilterNotificationsUseCase
import com.example.finup.domain.usecase.GetSelectedBanksUseCase
import com.example.finup.domain.usecase.PruneNotificationsUseCase
import com.example.finup.domain.usecase.RemoveNotificationUseCase
import com.example.finup.domain.usecase.SaveNotificationUseCase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Escuta as notificações do sistema e persiste **apenas** as que vieram de
 * aplicativos bancários habilitados.
 */
@AndroidEntryPoint
class NotificationReaderService : NotificationListenerService() {

    @Inject
    lateinit var filterNotificationsUseCase: FilterNotificationsUseCase

    @Inject
    lateinit var getSelectedBanksUseCase: GetSelectedBanksUseCase

    @Inject
    lateinit var saveNotificationUseCase: SaveNotificationUseCase

    @Inject
    lateinit var removeNotificationUseCase: RemoveNotificationUseCase

    @Inject
    lateinit var pruneNotificationsUseCase: PruneNotificationsUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * Cache síncrono da seleção de bancos, necessário porque
     * `onNotificationPosted` não é uma função suspensa.
     */
    @Volatile
    private var enabledBankPackages: Set<String> = BankCatalog.allPackageNames

    private var selectionJob: Job? = null

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d(TAG, "Serviço de notificações conectado")

        observeSelectedBanks()

        serviceScope.launch {
            runCatching { pruneNotificationsUseCase() }
                .onFailure { Log.e(TAG, "Falha ao limpar histórico antigo", it) }
        }

        // Notificações que já estavam ativas quando o serviço conectou.
        activeNotifications?.forEach(::processNotification)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        super.onNotificationPosted(sbn)
        processNotification(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        super.onNotificationRemoved(sbn)

        serviceScope.launch {
            runCatching { removeNotificationUseCase(sbn.key) }
                .onFailure { Log.e(TAG, "Falha ao remover notificação", it) }
        }
    }

    override fun onDestroy() {
        selectionJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun observeSelectedBanks() {
        if (selectionJob?.isActive == true) return

        selectionJob = serviceScope.launch {
            getSelectedBanksUseCase().collect { packages ->
                enabledBankPackages = packages
            }
        }
    }

    private fun processNotification(sbn: StatusBarNotification) {
        try {
            if (!shouldConsider(sbn)) return

            val appLabel = resolveAppLabel(sbn.packageName)
            val bank = filterNotificationsUseCase(
                packageName = sbn.packageName,
                appLabel = appLabel,
                enabledBankPackages = enabledBankPackages
            ) ?: return

            val title = notificationTitle(sbn.notification)
            val content = notificationContent(sbn.notification)

            if (title.isBlank() && content.isBlank()) return

            val notification = AppNotification(
                id = sbn.key,
                packageName = sbn.packageName,
                bankName = bank.name,
                title = title,
                content = content,
                timestamp = sbn.postTime
            )

            serviceScope.launch {
                runCatching { saveNotificationUseCase(notification) }
                    .onSuccess {
                        Log.d(TAG, "${bank.name}: $title | $content")
                    }
                    .onFailure {
                        Log.e(TAG, "Falha ao salvar notificação", it)
                    }
            }
        } catch (exception: Exception) {
            Log.e(TAG, "Erro ao processar notificação", exception)
        }
    }

    /**
     * Descarta apenas o que claramente não é uma notificação bancária útil:
     * o próprio FinUp e serviços em primeiro plano. Resumos de grupo e
     * notificações contínuas são mantidos porque alguns bancos publicam a
     * informação de pagamento/recebimento apenas nesse formato.
     */
    private fun shouldConsider(sbn: StatusBarNotification): Boolean {
        if (sbn.packageName == packageName) return false

        val notification = sbn.notification ?: return false
        val flags = notification.flags
        if (flags and Notification.FLAG_FOREGROUND_SERVICE != 0) return false

        return true
    }

    private fun notificationTitle(notification: Notification?): String {
        val extras = notification?.extras ?: return String()
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)
            ?.toString()?.trim().orEmpty()
        if (title.isNotBlank()) return title

        // Algumas notificações trazem o nome/título em campos alternativos.
        return extras.getCharSequence(Notification.EXTRA_TITLE_BIG)
            ?.toString()?.trim().orEmpty()
            .ifBlank {
                extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)
                    ?.toString()?.trim().orEmpty()
            }
    }

    private fun notificationContent(notification: Notification?): String {
        val extras = notification?.extras ?: return String()

        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)
            ?.toString()?.trim().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)
            ?.toString()?.trim().orEmpty()
        val summaryText = extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT)
            ?.toString()?.trim().orEmpty()
        val textLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotEmpty) }
            ?.joinToString(" • ")
            .orEmpty()

        // Prefere o texto mais completo; evita duplicar quando bigText == text.
        val candidates = listOf(bigText, textLines, text, summaryText, subText)
        val primary = candidates.firstOrNull { it.isNotBlank() }.orEmpty()
        val secondary = candidates.firstOrNull {
            it.isNotBlank() && !primary.contains(it, ignoreCase = true) && !it.contains(primary, ignoreCase = true)
        }.orEmpty()

        return when {
            primary.isBlank() -> String()
            secondary.isBlank() -> primary
            else -> "$primary — $secondary"
        }
    }

    private fun resolveAppLabel(packageName: String): String = try {
        val appInfo = packageManager.getApplicationInfo(packageName, 0)
        packageManager.getApplicationLabel(appInfo).toString()
    } catch (exception: Exception) {
        packageName
    }

    private companion object {
        const val TAG = "NotificationReader"
    }
}
