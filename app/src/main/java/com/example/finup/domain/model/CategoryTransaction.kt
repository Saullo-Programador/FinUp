package com.example.finup.domain.model

/**
 * Categoria criada pelo usuário para classificar transações.
 *
 * O domínio guarda apenas chaves estáveis de ícone/cor: a resolução visual
 * (ImageVector/Color) fica na camada de apresentação.
 */
data class CategoryTransaction(
    val id: String,
    val name: String,
    val type: TransactionType,
    val iconKey: CategoryIconKey,
    val colorHex: String,
    val timestamp: Long = System.currentTimeMillis(),
)

enum class CategoryIconKey(val key: String) {
    CATEGORY("category"),
    FOOD("restaurant"),
    TRANSPORT("directions_car"),
    HOME("home"),
    HEALTH("medical_services"),
    EDUCATION("school"),
    LEISURE("sports_esports"),
    SHOPPING("shopping_bag"),
    SALARY("payments"),
    INVESTMENT("show_chart"),
    TRANSFER("swap_horiz"),
    SUBSCRIPTION("subscriptions");

    companion object {
        fun from(key: String): CategoryIconKey =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: CATEGORY
    }
}

object CategoryPalette {
    const val GREEN = "#006C4C"
    const val TEAL = "#4B635A"
    const val GOLD = "#775A00"
    const val RED = "#BA1A1A"
    const val PURPLE = "#7A4E9E"
    const val ORANGE = "#B0661F"
    const val BLUE = "#3F6B8F"
    const val PINK = "#B0577C"
}

val defaultCategories: List<CategoryTransaction> = listOf(
    CategoryTransaction("default-salary", "Salário", TransactionType.INCOME, CategoryIconKey.SALARY, CategoryPalette.GREEN, 0),
    CategoryTransaction("default-freelance", "Freelance", TransactionType.INCOME, CategoryIconKey.CATEGORY, CategoryPalette.TEAL, 0),
    CategoryTransaction("default-investments", "Investimentos", TransactionType.INCOME, CategoryIconKey.INVESTMENT, CategoryPalette.GOLD, 0),
    CategoryTransaction("default-transfer-in", "Transferência", TransactionType.INCOME, CategoryIconKey.TRANSFER, CategoryPalette.BLUE, 0),
    CategoryTransaction("default-other-in", "Outros", TransactionType.INCOME, CategoryIconKey.CATEGORY, CategoryPalette.PURPLE, 0),
    CategoryTransaction("default-food", "Alimentação", TransactionType.EXPENSE, CategoryIconKey.FOOD, CategoryPalette.ORANGE, 0),
    CategoryTransaction("default-transport", "Transporte", TransactionType.EXPENSE, CategoryIconKey.TRANSPORT, CategoryPalette.BLUE, 0),
    CategoryTransaction("default-home", "Moradia", TransactionType.EXPENSE, CategoryIconKey.HOME, CategoryPalette.RED, 0),
    CategoryTransaction("default-subscription", "Assinatura", TransactionType.EXPENSE, CategoryIconKey.SUBSCRIPTION, CategoryPalette.PURPLE, 0),
    CategoryTransaction("default-leisure", "Lazer", TransactionType.EXPENSE, CategoryIconKey.LEISURE, CategoryPalette.PINK, 0),
    CategoryTransaction("default-shopping", "Compras", TransactionType.EXPENSE, CategoryIconKey.SHOPPING, CategoryPalette.GOLD, 0),
    CategoryTransaction("default-other-out", "Outros", TransactionType.EXPENSE, CategoryIconKey.CATEGORY, CategoryPalette.TEAL, 0),
)
