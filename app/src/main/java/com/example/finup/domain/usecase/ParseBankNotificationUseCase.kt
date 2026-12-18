package com.example.finup.domain.usecase

import com.example.finup.domain.model.AppNotification
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.TransactionType
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToLong

/**
 * Extrai uma transação financeira estruturada a partir do texto de uma notificação bancária.
 *
 * Regras conservadoras: só retorna transação quando há valor monetário E uma direção
 * (entrada/saída) identificável. Notificações ambíguas (saldo, limite, fatura fechada,
 * promoções) são ignoradas.
 */
class ParseBankNotificationUseCase @Inject constructor() {

    operator fun invoke(notification: AppNotification): FinancialTransaction? {
        val text = listOf(notification.title, notification.content)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .trim()
        if (text.isBlank()) return null

        val normalized = normalize(text)
        if (isAmbiguous(normalized)) return null

        val amountCents = extractAmountCents(text) ?: return null
        if (amountCents <= 0L) return null

        val type = detectType(normalized) ?: return null
        val merchant = extractMerchant(notification, text, normalized, type)
        val description = buildDescription(notification, normalized, type)

        return FinancialTransaction(
            id = notification.id,
            sourceNotificationId = notification.id,
            bankName = notification.bankName,
            packageName = notification.packageName,
            amountCents = amountCents,
            type = type,
            merchant = merchant,
            description = description,
            timestamp = notification.timestamp,
            rawTitle = notification.title,
            rawContent = notification.content
        )
    }

    private fun detectType(normalized: String): TransactionType? {
        val incomeScore = INCOME_PATTERNS.count { it.containsMatchIn(normalized) }
        val expenseScore = EXPENSE_PATTERNS.count { it.containsMatchIn(normalized) }

        // Padrões específicos de Pix têm prioridade (evitam "pix" genérico confundir).
        val hasPixReceived = PIX_RECEIVED.containsMatchIn(normalized)
        val hasPixSent = PIX_SENT.containsMatchIn(normalized)
        if (hasPixReceived && !hasPixSent) return TransactionType.INCOME
        if (hasPixSent && !hasPixReceived) return TransactionType.EXPENSE

        return when {
            incomeScore > 0 && expenseScore == 0 -> TransactionType.INCOME
            expenseScore > 0 && incomeScore == 0 -> TransactionType.EXPENSE
            incomeScore > expenseScore -> TransactionType.INCOME
            expenseScore > incomeScore -> TransactionType.EXPENSE
            else -> null
        }
    }

    private fun extractAmountCents(text: String): Long? {
        val match = AMOUNT_REGEX.find(text) ?: return null
        val raw = match.groupValues[1].trim()
        if (raw.isEmpty()) return null

        // Formatos aceitos: 1.234,56 | 1234,56 | 1234.56 | 1,234.56 | 1234
        val normalizedNumber = when {
            raw.contains(',') && raw.contains('.') -> {
                if (raw.lastIndexOf(',') > raw.lastIndexOf('.')) {
                    // pt-BR: 1.234,56
                    raw.replace(".", "").replace(',', '.')
                } else {
                    // en-US: 1,234.56
                    raw.replace(",", "")
                }
            }
            raw.contains(',') -> raw.replace(".", "").replace(',', '.')
            raw.contains('.') -> {
                // Pode ser milhar (1.234) ou decimal (12.34). Trata como decimal
                // quando há exatamente 2 casas; caso contrário, como milhar.
                val parts = raw.split('.')
                if (parts.size == 2 && parts[1].length == 2) raw else raw.replace(".", "")
            }
            else -> raw
        }

        val value = normalizedNumber.toDoubleOrNull() ?: return null
        if (!value.isFinite() || value <= 0.0) return null
        return (value * 100.0).roundToLong()
    }

    private fun extractMerchant(
        notification: AppNotification,
        originalText: String,
        normalized: String,
        type: TransactionType
    ): String {
        val candidates = MERCHANT_PATTERNS.mapNotNull { pattern ->
            pattern.find(originalText)?.groupValues?.getOrNull(1)?.cleanMerchant()
        }
        val merchant = candidates.firstOrNull { candidate ->
            val candidateNorm = normalize(candidate)
            candidate.isNotBlank() &&
                !isGenericMerchant(candidateNorm) &&
                !hasAmountArtifact(candidateNorm)
        }
        if (!merchant.isNullOrBlank()) return merchant

        // Fallback: usa o título quando ele não for só o nome do banco/gênero.
        val title = notification.title.cleanMerchant()
        val titleNorm = normalize(title)
        if (title.isNotBlank() &&
            !titleNorm.equals(normalize(notification.bankName), ignoreCase = true) &&
            !isGenericMerchant(titleNorm)
        ) {
            return title
        }

        return notification.bankName
    }

    private fun buildDescription(
        notification: AppNotification,
        normalized: String,
        type: TransactionType
    ): String {
        val label = when {
            PIX_RECEIVED.containsMatchIn(normalized) -> "Pix recebido"
            PIX_SENT.containsMatchIn(normalized) -> "Pix enviado"
            normalized.contains("compra") -> "Compra"
            normalized.contains("boleto") -> "Pagamento de boleto"
            normalized.contains("fatura") -> "Pagamento de fatura"
            normalized.contains("transferencia") && type == TransactionType.INCOME -> "Transferência recebida"
            normalized.contains("transferencia") -> "Transferência enviada"
            normalized.contains("deposito") -> "Depósito"
            normalized.contains("salario") -> "Salário"
            normalized.contains("estorno") -> "Estorno"
            normalized.contains("reembolso") -> "Reembolso"
            normalized.contains("saque") -> "Saque"
            normalized.contains("debito") -> "Débito"
            normalized.contains("credito") -> "Crédito"
            normalized.contains("pagamento") -> "Pagamento"
            type == TransactionType.INCOME -> "Entrada"
            else -> "Saída"
        }

        val title = notification.title.trim()
        return if (title.isNotBlank() && !normalize(title).equals(normalize(label), true)) {
            title
        } else {
            label
        }
    }

    private fun isAmbiguous(normalized: String): Boolean {
        // "Estamos processando..." não é uma transação concluída, mesmo contendo
        // palavras como "pagamento" e "fatura".
        if (PROCESSING_PATTERNS.any { it.containsMatchIn(normalized) }) return true

        val hasTransactionSignal = (INCOME_PATTERNS + EXPENSE_PATTERNS).any { it.containsMatchIn(normalized) }
        if (hasTransactionSignal) return false
        return AMBIGUOUS_PATTERNS.any { it.containsMatchIn(normalized) }
    }

    private fun isGenericMerchant(normalized: String): Boolean =
        normalized.isBlank() || GENERIC_MERCHANT_TERMS.any { normalized == it || normalized.startsWith("$it ") }

    /** Evita que trechos como "no valor de R$ 90,00" virem o nome do estabelecimento. */
    private fun hasAmountArtifact(normalized: String): Boolean =
        normalized == "r" ||
            normalized.contains("r$") ||
            normalized.contains("valor de r") ||
            normalized.endsWith(" de r")

    private fun String.cleanMerchant(): String =
        trim()
            .trimEnd('.', ',', ';', ':', '-', '—')
            .replace(WHITESPACE_REGEX, " ")
            .take(80)

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(MARKS_REGEX, "")
            .replace(WHITESPACE_REGEX, " ")
            .trim()

    private companion object {
        val MARKS_REGEX = "\\p{Mn}+".toRegex()
        val WHITESPACE_REGEX = "\\s+".toRegex()

        val AMOUNT_REGEX = Regex("""R\$\s*([0-9]{1,3}(?:[.\s][0-9]{3})*(?:,[0-9]{2})|[0-9]+(?:,[0-9]{2})|[0-9]+(?:\.[0-9]{2})?)""")

        val PIX_RECEIVED = Regex("""\b(pix\s+recebido|recebeu\s+um\s+pix|pix\s+recebida|recebido\s+via\s+pix)\b""")
        val PIX_SENT = Regex("""\b(pix\s+enviado|pix\s+realizado|enviou\s+um\s+pix|pix\s+efetuado|pagou\s+um\s+pix)\b""")

        val INCOME_PATTERNS = listOf(
            PIX_RECEIVED,
            Regex("""\b(recebeu|recebido|recebida|recebemos)\b"""),
            Regex("""\b(transferencia\s+recebida|transf\.\s+recebida|ted\s+recebida|doc\s+recebido)\b"""),
            Regex("""\b(deposito|depositado)\b"""),
            Regex("""\b(salario|provento)\b"""),
            Regex("""\b(estorno|estornada|estornado)\b"""),
            Regex("""\b(reembolso|reembolsado)\b"""),
            Regex("""\b(rendimento|rendeu)\b"""),
            Regex("""\b(cashback)\b"""),
            Regex("""\b(entrada\s+de|entrou)\b"""),
            Regex("""\b(credito\s+recebido|creditado)\b""")
        )

        val EXPENSE_PATTERNS = listOf(
            PIX_SENT,
            Regex("""\b(compra|comprou)\b"""),
            Regex("""\b(pagamento|pagou|pago)\b"""),
            Regex("""\b(debito|debitado)\b"""),
            Regex("""\b(transferencia\s+enviada|transf\.\s+enviada|ted\s+enviada)\b"""),
            Regex("""\b(enviado|enviada)\b"""),
            Regex("""\b(boleto)\b"""),
            Regex("""\b(fatura)\b"""),
            Regex("""\b(saque|sacou)\b"""),
            Regex("""\b(cobranca|cobrado)\b"""),
            Regex("""\b(assinatura)\b""")
        )

        val PROCESSING_PATTERNS = listOf(
            Regex("""\b(estamos processando|em processamento|processando o valor|te avisamos|avisaremos)\b""")
        )

        val AMBIGUOUS_PATTERNS = listOf(
            Regex("""\b(saldo\s+disponivel|seu\s+saldo|saldo\s+atual|saldo\s+da\s+conta)\b"""),
            Regex("""\b(limite\s+disponivel|limite\s+do\s+cartao)\b"""),
            Regex("""\b(fatura\s+fechada|fatura\s+disponivel|venceu)\b"""),
            Regex("""\b(oferta|promocao|desconto\s+especial|convite)\b"""),
            Regex("""\b(seguranca|senha|token|codigo)\b""")
        )

        val MERCHANT_PATTERNS = listOf(
            Regex("""\b(?:compra\s+(?:aprovada\s+)?(?:em|no|na)|aprovada\s+(?:em|no|na))\s+([A-Za-z0-9À-ÿ\s\.\-&]{2,60})""", RegexOption.IGNORE_CASE),
            Regex("""\b(?:para|p/)\s+([A-Za-z0-9À-ÿ\s\.\-&]{2,60})""", RegexOption.IGNORE_CASE),
            Regex("""\b(?:de|recebido\s+de)\s+([A-Za-z0-9À-ÿ\s\.\-&]{2,60})""", RegexOption.IGNORE_CASE),
            Regex("""\b(?:em|no|na)\s+([A-Za-z0-9À-ÿ\s\.\-&]{2,60})""", RegexOption.IGNORE_CASE)
        )

        val GENERIC_MERCHANT_TERMS = setOf(
            "pix", "pagamento", "transferencia", "compra", "debito", "credito",
            "boleto", "fatura", "seu", "sua", "conta", "cartao"
        )
    }
}
