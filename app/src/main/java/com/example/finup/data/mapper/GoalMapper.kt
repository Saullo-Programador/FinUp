package com.example.finup.data.mapper

import com.example.finup.data.local.entity.GoalEntity
import com.example.finup.domain.model.Goal
import com.example.finup.domain.model.GoalIcon
import java.time.LocalDate

fun GoalEntity.toDomain(): Goal = Goal(
    id = id,
    name = name,
    icon = runCatching { GoalIcon.valueOf(iconKey) }.getOrDefault(GoalIcon.STAR),
    deadline = deadlineEpochDay?.let(LocalDate::ofEpochDay),
    savedCents = savedCents,
    targetCents = targetCents,
)

fun Goal.toEntity(createdAt: Long = System.currentTimeMillis()): GoalEntity = GoalEntity(
    id = id,
    name = name,
    iconKey = icon.name,
    deadlineEpochDay = deadline?.toEpochDay(),
    savedCents = savedCents,
    targetCents = targetCents,
    createdAt = createdAt,
)
