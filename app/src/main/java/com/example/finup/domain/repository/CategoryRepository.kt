package com.example.finup.domain.repository

import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    /** Observa as categorias salvas; quando [type] é informado, filtra por receita/despesa. */
    fun observeCategories(type: TransactionType? = null): Flow<List<CategoryTransaction>>

    suspend fun save(category: CategoryTransaction)

    suspend fun remove(id: String)

    suspend fun clear()
}
