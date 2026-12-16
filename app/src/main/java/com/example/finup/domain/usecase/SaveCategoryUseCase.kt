package com.example.finup.domain.usecase

import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.domain.repository.CategoryRepository
import javax.inject.Inject

class SaveCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository,
) {
    suspend operator fun invoke(category: CategoryTransaction) {
        require(category.name.isNotBlank()) { "Informe o nome da categoria" }
        repository.save(category)
    }
}
