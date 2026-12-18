package com.example.finup.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.example.finup.service.NotificationReaderService

/**
 * Utilitários de acesso ao serviço de escuta de notificações.
 */
object NotificationPermissionHelper {

    private const val TAG = "NotificationAccess"

    fun isNotificationAccessGranted(context: Context): Boolean =
        context.packageName in
            NotificationManagerCompat.getEnabledListenerPackages(context)

    /**
     * Em ROMs como MIUI o sistema pode marcar o listener como habilitado, mas
     * não mantê-lo conectado. Este método força o sistema a religar o serviço.
     */
    fun requestListenerRebind(context: Context) {
        if (!isNotificationAccessGranted(context)) {
            Log.w(TAG, "Acesso às notificações não concedido; rebind ignorado")
            return
        }

        val component = ComponentName(context, NotificationReaderService::class.java)
        runCatching { NotificationListenerService.requestRebind(component) }
            .onSuccess { Log.d(TAG, "requestRebind enviado: ${component.flattenToString()}") }
            .onFailure { Log.e(TAG, "Falha ao fazer rebind do listener", it) }
    }

    fun openNotificationAccessSettings(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    /**
     * MIUI/HyperOS bloqueia o bind do listener quando o app não tem autostart.
     * Abre a tela própria da Xiaomi, com fallback para os detalhes do app.
     */
    fun openAutostartSettings(context: Context) {
        val candidates = listOf(
            Intent().setComponent(
                ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
            ),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:${context.packageName}"))
        )

        candidates.forEach { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (context.packageManager.resolveActivity(intent, 0) != null) {
                context.startActivity(intent)
                return
            }
        }
    }
}
