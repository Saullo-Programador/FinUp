package com.example.finup.domain.repository

import com.example.finup.domain.model.FinancialTransaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeTransactions(): Flow<List<FinancialTransaction>>
    suspend fun getById(id: String): FinancialTransaction?
    suspend fun upsert(transaction: FinancialTransaction)
    suspend fun deleteById(id: String)
    suspend fun upsertAll(transactions: List<FinancialTransaction>)
    suspend fun clear()
}
