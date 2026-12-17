package com.example.finup.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val name: String,
    val email: String,
    val phone: String = "",
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
