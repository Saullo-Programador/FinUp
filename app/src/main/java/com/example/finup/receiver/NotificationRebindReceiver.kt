package com.example.finup.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.finup.util.NotificationPermissionHelper

/**
 * Em ROMs como MIUI, o listener pode ser desconectado quando o app é atualizado
 * ou o dispositivo reinicia, mesmo com a permissão ainda marcada como ativa.
 * Este receiver religa o serviço para que as notificações voltem a ser lidas.
 */
class NotificationRebindReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                NotificationPermissionHelper.requestListenerRebind(context.applicationContext)
            }
        }
    }
}
