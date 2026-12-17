package com.example.finup.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "goals",
    indices = [Index(value = ["created_at"])]
)
data class GoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "icon_key") val iconKey: String,
    @ColumnInfo(name = "deadline_epoch_day") val deadlineEpochDay: Long?,
    @ColumnInfo(name = "saved_cents") val savedCents: Long,
    @ColumnInfo(name = "target_cents") val targetCents: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)
