package com.example.finup.domain.bank

import com.example.finup.domain.model.BankApp
import java.text.Normalizer
import java.util.Locale

/**
 * Catálogo de bancos/instituições financeiras suportadas pelo FinUp.
 *
 * O FinUp só captura notificações de aplicativos listados aqui. O casamento é
 * feito primeiro pelo pacote Android e, como fallback, por palavras-chave do
 * pacote/nome do aplicativo (para cobrir variações de versão dos apps).
 */
object BankCatalog {

    private val MARKS_REGEX = "\\p{Mn}+".toRegex()

    private val GENERIC_PACKAGE_TOKENS = listOf("banco", "bank")

    private val GENERIC_LABEL_REGEX = Regex("(^|\\W)(banco|bank|banking)(\\W|$)")

    data class Entry(
        val bank: BankApp,
        val keywords: List<String>
    )

    private fun entry(name: String, packageName: String, vararg keywords: String) =
        Entry(
            bank = BankApp(packageName = packageName, name = name),
            keywords = keywords.map { normalize(it) }
        )

    val entries: List<Entry> = listOf(
        entry("Nubank", "com.nu.production", "nubank", "nu bank"),
        entry("Itaú", "com.itau", "itau"),
        entry("Itaú Empresas", "com.itau.empresas", "itau empresas"),
        entry("Iti", "com.itau.iti", "iti"),
        entry("iti Itaú", "com.itau.itaucard", "itaucard"),
        entry("Bradesco", "com.bradesco", "bradesco"),
        entry("Next", "com.bradesco.next", "next"),
        entry("Santander", "com.santander.app", "santander"),
        entry("Caixa", "br.com.gabba.Caixa", "caixa"),
        entry("Caixa Tem", "br.gov.caixa.tem", "caixa tem"),
        entry("Banco do Brasil", "br.com.bb.android", "banco do brasil", "bb"),
        entry("Inter", "br.com.intermedium", "inter", "intermedium"),
        entry("C6 Bank", "com.c6bank.app", "c6 bank", "c6bank"),
        entry("PicPay", "com.picpay", "picpay"),
        entry("Mercado Pago", "com.mercadopago.wallet", "mercado pago", "mercadopago"),
        entry("PagBank", "br.com.uol.ps.myaccount", "pagbank", "pagseguro"),
        entry("Sicredi", "br.com.sicredi.wayaapp", "sicredi"),
        entry("Sicoob", "br.com.sicoob.sicoobmobile", "sicoob"),
        entry("BTG Pactual", "com.btg.pactual", "btg pactual", "btg"),
        entry("XP Investimentos", "com.xpinvest.xp", "xp investimentos", "xpinvest", "xp"),
        entry("Neon", "br.com.neon", "neon"),
        entry("Cora", "br.com.cora", "cora"),
        entry("Banco Original", "br.com.original.bank", "banco original"),
        entry("Safra", "com.safra", "safra"),
        entry("Banrisul", "br.com.banrisul", "banrisul"),
        entry("BRB", "br.com.brb", "brb"),
        entry("Agibank", "br.com.agibank", "agibank"),
        entry("Revolut", "com.revolut.revolut", "revolut"),
        entry("Wise", "com.transferwise.wiseapp", "wise", "transferwise"),
        entry("Nomad", "com.nomad.banco", "nomad"),
        entry("Will Bank", "br.com.willbank", "will bank", "willbank"),
        entry("Banco Pan", "br.com.bancopan", "banco pan", "bancopan"),
        entry("InfinitePay", "com.cloudwalk.infinitepay", "infinitepay"),
        entry("RecargaPay", "com.recargapay.wallet", "recargapay"),
        entry("Digio", "com.digio", "digio"),
        entry("Ame", "com.ame.digital", "ame digital"),
        entry("PayPal", "com.paypal.android.p2pmobile", "paypal"),
        entry("BV", "com.bv", "banco bv", "bv financeira"),
        entry("Unicred", "br.com.unicred", "unicred"),
        entry("Cresol", "br.com.cresol", "cresol"),
        entry("Daycoval", "br.com.daycoval", "daycoval"),
        entry("Sofisa", "br.com.sofisa", "sofisa"),
        entry("Paraná Banco", "br.com.paranabanco", "parana banco"),
        entry("Creditas", "br.com.creditas", "creditas"),
        entry("Modal", "br.com.modal", "modal bank", "banco modal"),
        entry("Rico", "br.com.rico", "rico investimentos"),
        entry("Genial", "br.com.genial", "genial investimentos"),
        entry("Banco do Nordeste", "br.com.bnb", "banco do nordeste"),
        entry("Stone", "co.stone.banking", "stone"),
        entry("Ton", "br.com.stone.ton", "ton"),
        entry("Mercantil", "br.com.mercantil", "mercantil"),
        entry("Banco BS2", "com.bancobs2.bs2", "bs2"),
        entry("Superdigital", "br.com.santander.superdigital", "superdigital"),
        entry("Avenue", "com.avenue.avenueapp", "avenue"),
        entry("Binance", "com.binance.dev", "binance"),
        entry("99Pay", "com.taxis99", "99pay"),
        entry("MagaluPay", "com.luizalabs.magalu.pay", "magalupay"),
        entry("Asaas", "com.asaas.app", "asaas"),
        entry("Iti Itaucard", "br.com.itaucard.activity", "itaucard"),
        entry("Google Pay", "com.google.android.apps.walletnfcrel", "google pay", "gpay"),
        entry("Nubank PJ", "com.nu.production.pj", "nubank pj")
    )

    val banks: List<BankApp> = entries.map { it.bank }

    val allPackageNames: Set<String> = banks.map { it.packageName }.toSet()

    private val byPackage: Map<String, BankApp> =
        banks.associateBy { it.packageName.lowercase(Locale.ROOT) }

    /**
     * Resolve o banco pelo pacote exato (rápido), por prefixo de pacote conhecido,
     * por palavras-chave do pacote/nome do app ou, por último, por termos
     * genéricos de banco.
     */
    fun resolve(packageName: String, appLabel: String): BankApp? {
        val normalizedPackage = packageName.lowercase(Locale.ROOT)

        byPackage[normalizedPackage]?.let { return it }

        // Variações do mesmo app (flavors/sufixos como .debug, .br, etc.).
        banks.firstOrNull { known ->
            val knownPackage = known.packageName.lowercase(Locale.ROOT)
            normalizedPackage.startsWith("$knownPackage.") ||
                knownPackage.startsWith("$normalizedPackage.")
        }?.let { return it }

        val normalizedLabel = normalize(appLabel)

        val catalogMatch = entries
            .firstOrNull { entry ->
                entry.keywords.any { keyword ->
                    matchesPackage(normalizedPackage, keyword) ||
                        matchesLabel(normalizedLabel, keyword)
                }
            }
            ?.bank

        return catalogMatch ?: resolveGenericBank(
            packageName = packageName,
            appLabel = appLabel,
            normalizedLabel = normalizedLabel
        )
    }

    fun isBankPackage(packageName: String, appLabel: String): Boolean =
        resolve(packageName, appLabel) != null

    /**
     * Bancos que não estão no catálogo (apps novos/regionais) ainda são capturados
     * quando o pacote ou o nome do app deixa claro que é uma instituição bancária.
     */
    private fun resolveGenericBank(
        packageName: String,
        appLabel: String,
        normalizedLabel: String
    ): BankApp? {
        val fromPackage = packageName.split('.').any { segment ->
            GENERIC_PACKAGE_TOKENS.any { token -> segment.contains(token) }
        }
        val fromLabel = GENERIC_LABEL_REGEX.containsMatchIn(normalizedLabel)

        return if (fromPackage || fromLabel) {
            BankApp(
                packageName = packageName,
                name = appLabel.ifBlank { packageName }
            )
        } else {
            null
        }
    }

    private fun matchesPackage(packageName: String, keyword: String): Boolean =
        packageName.split('.').any { segment ->
            segment == keyword || (keyword.length >= 4 && segment.contains(keyword))
        }

    private fun matchesLabel(label: String, keyword: String): Boolean =
        if (keyword.length <= 3) {
            label == keyword
        } else {
            label.contains(keyword)
        }

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(MARKS_REGEX, "")
            .trim()
}
