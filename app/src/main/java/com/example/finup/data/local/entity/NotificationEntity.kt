package com.example.finup.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["timestamp"])]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val packageName: String,
    val bankName: String,
    val title: String,
    val content: String,
    val timestamp: Long,
    val isRead: Boolean = false,
)
