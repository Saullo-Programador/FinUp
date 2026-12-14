package com.example.finup.domain.model

/**
 * Transação financeira extraída de uma notificação bancária.
 *
 * @property id identificador estável (derivado da notificação) para upsert idempotente.
 * @property sourceNotificationId id da notificação que originou a transação.
 * @property bankName nome do banco.
 * @property packageName pacote do app do banco.
 * @property amountCents valor em centavos (sempre positivo).
 * @property type entrada ou saída.
 * @property merchant estabelecimento/contraparte/descrição curta.
 * @property description descrição legível (ex.: "Pix recebido").
 * @property timestamp momento do evento (ms desde epoch).
 * @property rawTitle título original da notificação.
 * @property rawContent conteúdo original da notificação.
 */
data class FinancialTransaction(
    val id: String,
    val sourceNotificationId: String,
    val bankName: String,
    val packageName: String,
    val amountCents: Long,
    val type: TransactionType,
    val merchant: String,
    val description: String,
    val timestamp: Long,
    val rawTitle: String,
    val rawContent: String
)

enum class TransactionType {
    INCOME,
    EXPENSE
}
