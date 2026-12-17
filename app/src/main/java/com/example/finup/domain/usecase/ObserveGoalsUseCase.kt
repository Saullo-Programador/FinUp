package com.example.finup.domain.usecase

import com.example.finup.domain.model.Goal
import com.example.finup.domain.repository.GoalRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveGoalsUseCase @Inject constructor(
    private val repository: GoalRepository,
) {
    operator fun invoke(): Flow<List<Goal>> = repository.observeGoals()
}
