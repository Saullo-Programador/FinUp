package com.example.finup.domain.model

/**
 * Notificação bancária capturada do sistema.
 *
 * @property id chave única da notificação no status bar (evita duplicidades).
 * @property packageName pacote do aplicativo do banco que emitiu a notificação.
 * @property bankName nome legível do banco (ex.: "Nubank").
 * @property title título da notificação.
 * @property content texto/conteúdo da notificação.
 * @property timestamp momento em que a notificação foi postada.
 */
data class AppNotification(
    val id: String,
    val packageName: String,
    val bankName: String,
    val title: String,
    val content: String,
    val timestamp: Long,
    val isRead: Boolean = false,
)
