package com.example.finup.domain.usecase

import com.example.finup.domain.model.Goal
import com.example.finup.domain.repository.GoalRepository
import javax.inject.Inject

class SaveGoalUseCase @Inject constructor(
    private val repository: GoalRepository,
) {
    suspend operator fun invoke(goal: Goal) {
        require(goal.name.isNotBlank()) { "Informe o nome da meta" }
        require(goal.targetCents > 0) { "Informe o valor da meta" }
        repository.save(goal)
    }
}
