package com.example.finup.util

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * Utilitários de acesso ao serviço de escuta de notificações.
 */
object NotificationPermissionHelper {

    fun isNotificationAccessGranted(context: Context): Boolean =
        context.packageName in
            NotificationManagerCompat.getEnabledListenerPackages(context)

    fun openNotificationAccessSettings(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
