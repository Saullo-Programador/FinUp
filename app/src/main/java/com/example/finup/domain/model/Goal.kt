package com.example.finup.domain.model

import java.time.LocalDate

enum class GoalIcon { STAR, SHIELD, TRAVEL, WALLET, LAPTOP, CAR }

data class Goal(
    val id: String,
    val name: String,
    val icon: GoalIcon,
    val deadline: LocalDate?,
    val savedCents: Long,
    val targetCents: Long,
) {
    val progress: Float
        get() = if (targetCents <= 0) 0f else (savedCents.toFloat() / targetCents).coerceIn(0f, 1f)

    val percent: Int get() = (progress * 100).toInt()
}

data class NewGoal(
    val name: String,
    val targetCents: Long,
    val deadline: LocalDate?,
    val savedCents: Long,
    val icon: GoalIcon,
)