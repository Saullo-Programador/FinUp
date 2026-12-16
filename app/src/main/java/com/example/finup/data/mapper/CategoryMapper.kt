package com.example.finup.data.mapper

import com.example.finup.data.local.entity.CategoryEntity
import com.example.finup.domain.model.CategoryIconKey
import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.domain.model.TransactionType

fun CategoryEntity.toDomain(): CategoryTransaction = CategoryTransaction(
    id = id,
    name = name,
    type = runCatching { TransactionType.valueOf(type) }
        .getOrDefault(TransactionType.EXPENSE),
    iconKey = CategoryIconKey.from(iconKey),
    colorHex = colorHex,
    timestamp = timestamp,
)

fun CategoryTransaction.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    type = type.name,
    name = name,
    iconKey = iconKey.key,
    colorHex = colorHex,
    timestamp = timestamp,
)
