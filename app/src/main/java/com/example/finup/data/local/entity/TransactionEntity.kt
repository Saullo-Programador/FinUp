package com.example.finup.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["sourceNotificationId"], unique = true)
    ]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val sourceNotificationId: String,
    val bankName: String,
    val packageName: String,
    val amountCents: Long,
    val type: String,
    val merchant: String,
    val description: String,
    val timestamp: Long,
    val rawTitle: String,
    val rawContent: String
)
