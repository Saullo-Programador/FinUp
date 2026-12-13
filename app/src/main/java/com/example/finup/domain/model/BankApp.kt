package com.example.finup.domain.model

/**
 * Aplicativo bancário conhecido pelo FinUp.
 *
 * @property packageName pacote Android do aplicativo do banco.
 * @property name nome de exibição do banco.
 * @property enabled indica se as notificações desse banco estão sendo monitoradas.
 */
data class BankApp(
    val packageName: String,
    val name: String,
    val enabled: Boolean = true
)
