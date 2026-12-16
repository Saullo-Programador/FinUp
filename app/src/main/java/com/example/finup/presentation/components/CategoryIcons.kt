package com.example.finup.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.finup.domain.model.CategoryIconKey
import com.example.finup.presentation.core.FinanceCategory

/**
 * Ícone associado a cada categoria financeira.
 *
 * A categoria permanece como dado puro (sem dependência de Compose); a
 * representação visual é resolvida aqui, na camada de apresentação.
 */
val FinanceCategory.icon: ImageVector
    get() = when (id) {
        "food" -> Icons.Rounded.Restaurant
        "transport" -> Icons.Rounded.DirectionsCar
        "home" -> Icons.Rounded.Home
        "health" -> Icons.Rounded.MedicalServices
        "education" -> Icons.Rounded.School
        "leisure" -> Icons.Rounded.SportsEsports
        "shopping" -> Icons.Rounded.ShoppingBag
        "salary" -> Icons.Rounded.Payments
        "investment" -> Icons.AutoMirrored.Rounded.ShowChart
        else -> Icons.Rounded.Category
    }

/** Ícone correspondente à chave salva na categoria criada pelo usuário. */
val CategoryIconKey.icon: ImageVector
    get() = when (this) {
        CategoryIconKey.CATEGORY -> Icons.Rounded.Category
        CategoryIconKey.FOOD -> Icons.Rounded.Restaurant
        CategoryIconKey.TRANSPORT -> Icons.Rounded.DirectionsCar
        CategoryIconKey.HOME -> Icons.Rounded.Home
        CategoryIconKey.HEALTH -> Icons.Rounded.MedicalServices
        CategoryIconKey.EDUCATION -> Icons.Rounded.School
        CategoryIconKey.LEISURE -> Icons.Rounded.SportsEsports
        CategoryIconKey.SHOPPING -> Icons.Outlined.ShoppingCart
        CategoryIconKey.SALARY -> Icons.Rounded.Payments
        CategoryIconKey.INVESTMENT -> Icons.AutoMirrored.Rounded.ShowChart
        CategoryIconKey.TRANSFER -> Icons.Outlined.SwapHoriz
        CategoryIconKey.SUBSCRIPTION -> Icons.Outlined.Subscriptions
    }
