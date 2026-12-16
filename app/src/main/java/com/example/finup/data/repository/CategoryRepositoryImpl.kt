package com.example.finup.data.repository

import com.example.finup.data.local.database.CategoryDao
import com.example.finup.data.mapper.toDomain
import com.example.finup.data.mapper.toEntity
import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
) : CategoryRepository {

    override fun observeCategories(type: TransactionType?): Flow<List<CategoryTransaction>> {
        val source = if (type == null) {
            categoryDao.observeAll()
        } else {
            categoryDao.observeByType(type.name)
        }
        return source.map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun save(category: CategoryTransaction) {
        categoryDao.upsert(category.toEntity())
    }

    override suspend fun remove(id: String) {
        categoryDao.deleteById(id)
    }

    override suspend fun clear() {
        categoryDao.clear()
    }
}
