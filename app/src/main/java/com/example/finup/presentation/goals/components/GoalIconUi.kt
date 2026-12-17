package com.example.finup.presentation.goals.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.finup.domain.model.GoalIcon
import com.example.finup.presentation.theme.FinUpThemeExtras

fun GoalIcon.toImageVector(): ImageVector = when (this) {
    GoalIcon.STAR -> Icons.Outlined.StarBorder
    GoalIcon.SHIELD -> Icons.Outlined.Shield
    GoalIcon.TRAVEL -> Icons.Outlined.TravelExplore
    GoalIcon.WALLET -> Icons.Outlined.Savings
    GoalIcon.LAPTOP -> Icons.Outlined.Laptop
    GoalIcon.CAR -> Icons.Outlined.DirectionsCar
}

val GoalIcon.label: String
    get() = when (this) {
        GoalIcon.STAR -> "Geral"
        GoalIcon.SHIELD -> "Reserva"
        GoalIcon.TRAVEL -> "Viagem"
        GoalIcon.WALLET -> "Economia"
        GoalIcon.LAPTOP -> "Tecnologia"
        GoalIcon.CAR -> "Carro"
    }

@Composable
fun GoalIcon.palette(): Pair<Color, Color> {
    val colors = FinUpThemeExtras.colors
    return when (this) {
        GoalIcon.STAR -> colors.brand to colors.chip
        GoalIcon.SHIELD -> colors.income to colors.incomeContainer
        GoalIcon.TRAVEL -> colors.purple to colors.purpleContainer
        GoalIcon.WALLET -> colors.warning to colors.warningContainer
        GoalIcon.LAPTOP -> Color(0xFF3F6B8F) to Color(0xFFE3EDF5)
        GoalIcon.CAR -> colors.expense to colors.expenseContainer
    }
}
