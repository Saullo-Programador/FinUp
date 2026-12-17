package com.example.finup.domain.repository

import com.example.finup.domain.model.Goal
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    fun observeGoals(): Flow<List<Goal>>
    suspend fun save(goal: Goal)
    suspend fun delete(id: String)
}
