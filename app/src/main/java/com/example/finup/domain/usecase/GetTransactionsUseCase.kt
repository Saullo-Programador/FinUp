package com.example.finup.domain.usecase

import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.repository.TransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(): Flow<List<FinancialTransaction>> =
        transactionRepository.observeTransactions()
}
