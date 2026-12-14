package com.example.finup.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.finup.data.local.entity.NotificationEntity
import com.example.finup.data.local.entity.TransactionEntity

@Database(
    entities = [NotificationEntity::class, TransactionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun notificationDao(): NotificationDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        const val NAME = "finup.db"
    }
}
