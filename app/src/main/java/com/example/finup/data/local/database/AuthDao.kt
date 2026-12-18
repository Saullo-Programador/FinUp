package com.example.finup.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.finup.data.local.entity.UserAccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AuthDao {
    @Query("SELECT * FROM user_account WHERE id = :id")
    fun observe(id: Int = UserAccountEntity.SINGLETON_ID): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_account WHERE id = :id")
    suspend fun get(id: Int = UserAccountEntity.SINGLETON_ID): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: UserAccountEntity)

    @Query("DELETE FROM user_account")
    suspend fun clear()
}
