package com.example.finup.data.mapper

import com.example.finup.data.local.entity.TransactionEntity
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.TransactionType

fun TransactionEntity.toDomain(): FinancialTransaction = FinancialTransaction(
    id = id,
    sourceNotificationId = sourceNotificationId,
    bankName = bankName,
    packageName = packageName,
    amountCents = amountCents,
    type = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.EXPENSE),
    merchant = merchant,
    description = description,
    timestamp = timestamp,
    rawTitle = rawTitle,
    rawContent = rawContent
)

fun FinancialTransaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    sourceNotificationId = sourceNotificationId,
    bankName = bankName,
    packageName = packageName,
    amountCents = amountCents,
    type = type.name,
    merchant = merchant,
    description = description,
    timestamp = timestamp,
    rawTitle = rawTitle,
    rawContent = rawContent
)
