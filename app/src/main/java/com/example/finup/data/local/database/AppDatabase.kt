package com.example.finup.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.finup.data.local.entity.NotificationEntity

@Database(
    entities = [NotificationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun notificationDao(): NotificationDao

    companion object {
        const val NAME = "finup.db"
    }
}
