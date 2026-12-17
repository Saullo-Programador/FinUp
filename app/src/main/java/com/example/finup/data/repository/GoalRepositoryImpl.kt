package com.example.finup.data.repository

import com.example.finup.data.local.database.GoalDao
import com.example.finup.data.mapper.toDomain
import com.example.finup.data.mapper.toEntity
import com.example.finup.domain.model.Goal
import com.example.finup.domain.repository.GoalRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class GoalRepositoryImpl @Inject constructor(
    private val goalDao: GoalDao,
) : GoalRepository {

    override fun observeGoals(): Flow<List<Goal>> =
        goalDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun save(goal: Goal) {
        goalDao.upsert(goal.toEntity())
    }

    override suspend fun delete(id: String) {
        goalDao.deleteById(id)
    }
}
