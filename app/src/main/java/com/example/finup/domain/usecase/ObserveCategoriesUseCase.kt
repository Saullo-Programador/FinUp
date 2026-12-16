package com.example.finup.domain.usecase

import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository,
) {
    operator fun invoke(type: TransactionType): Flow<List<CategoryTransaction>> =
        repository.observeCategories(type)
}
