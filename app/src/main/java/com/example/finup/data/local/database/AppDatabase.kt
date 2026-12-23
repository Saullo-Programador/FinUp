package com.example.finup.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.finup.data.local.entity.AppSettingsEntity
import com.example.finup.data.local.entity.CategoryEntity
import com.example.finup.data.local.entity.GoalEntity
import com.example.finup.data.local.entity.NotificationEntity
import com.example.finup.data.local.entity.TransactionEntity
import com.example.finup.data.local.entity.UserAccountEntity
import com.example.finup.data.local.entity.UserProfileEntity

@Database(
    entities = [
        NotificationEntity::class,
        TransactionEntity::class,
        CategoryEntity::class,
        GoalEntity::class,
        AppSettingsEntity::class,
        UserProfileEntity::class,
        UserAccountEntity::class,
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun notificationDao(): NotificationDao
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun goalDao(): GoalDao
    abstract fun settingsDao(): SettingsDao
    abstract fun profileDao(): ProfileDao
    abstract fun authDao(): AuthDao

    companion object {
        const val NAME = "finup.db"

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS categories (
                        id TEXT NOT NULL,
                        category_type TEXT NOT NULL,
                        name TEXT NOT NULL,
                        icon_key TEXT NOT NULL,
                        color_hex TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_categories_timestamp ON categories(timestamp)")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_categories_name_category_type ON categories(name, category_type)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS goals (
                        id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        icon_key TEXT NOT NULL,
                        deadline_epoch_day INTEGER,
                        saved_cents INTEGER NOT NULL,
                        target_cents INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_goals_created_at ON goals(created_at)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS app_settings (
                        id INTEGER NOT NULL,
                        darkTheme INTEGER,
                        goalReminders INTEGER NOT NULL,
                        weeklySummary INTEGER NOT NULL,
                        biometricLock INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS user_profile (
                        id INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        email TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS user_account (
                        id INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        username TEXT NOT NULL,
                        email TEXT NOT NULL,
                        passwordHash TEXT NOT NULL,
                        passwordSalt TEXT NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE notifications ADD COLUMN isRead INTEGER NOT NULL DEFAULT 0"
                )
            }
        }
    }
}
