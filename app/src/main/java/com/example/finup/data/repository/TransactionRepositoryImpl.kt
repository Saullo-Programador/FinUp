package com.example.finup.data.repository

import com.example.finup.data.local.database.TransactionDao
import com.example.finup.data.mapper.toDomain
import com.example.finup.data.mapper.toEntity
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.repository.TransactionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override fun observeTransactions(): Flow<List<FinancialTransaction>> =
        transactionDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(id: String): FinancialTransaction? =
        transactionDao.getById(id)?.toDomain()

    override suspend fun upsert(transaction: FinancialTransaction) {
        transactionDao.upsert(transaction.toEntity())
    }

    override suspend fun deleteById(id: String) {
        transactionDao.deleteById(id)
    }

    override suspend fun upsertAll(transactions: List<FinancialTransaction>) {
        if (transactions.isEmpty()) return
        transactionDao.upsertAll(transactions.map { it.toEntity() })
    }

    override suspend fun clear() {
        transactionDao.clear()
    }
}
