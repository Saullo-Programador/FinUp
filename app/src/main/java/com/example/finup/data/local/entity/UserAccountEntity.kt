package com.example.finup.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_account")
data class UserAccountEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val name: String,
    val username: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
