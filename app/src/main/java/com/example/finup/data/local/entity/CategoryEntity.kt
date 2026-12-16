package com.example.finup.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["name", "category_type"], unique = true),
    ],
)
data class CategoryEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "category_type") val type: String,
    val name: String,
    @ColumnInfo(name = "icon_key") val iconKey: String,
    @ColumnInfo(name = "color_hex") val colorHex: String,
    val timestamp: Long,
)
