package com.example.finup.di

import android.content.Context
import androidx.room.Room
import com.example.finup.data.local.database.AppDatabase
import com.example.finup.data.local.database.AuthDao
import com.example.finup.data.local.database.CategoryDao
import com.example.finup.data.local.database.GoalDao
import com.example.finup.data.local.database.NotificationDao
import com.example.finup.data.local.database.ProfileDao
import com.example.finup.data.local.database.SettingsDao
import com.example.finup.data.local.database.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        AppDatabase.NAME
    )
        .addMigrations(
            AppDatabase.MIGRATION_2_3,
            AppDatabase.MIGRATION_3_4,
            AppDatabase.MIGRATION_4_5,
            AppDatabase.MIGRATION_5_6,
            AppDatabase.MIGRATION_6_7,
        )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    @Provides
    fun provideNotificationDao(database: AppDatabase): NotificationDao =
        database.notificationDao()

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao =
        database.transactionDao()

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao =
        database.categoryDao()

    @Provides
    fun provideGoalDao(database: AppDatabase): GoalDao =
        database.goalDao()

    @Provides
    fun provideSettingsDao(database: AppDatabase): SettingsDao =
        database.settingsDao()

    @Provides
    fun provideProfileDao(database: AppDatabase): ProfileDao =
        database.profileDao()

    @Provides
    fun provideAuthDao(database: AppDatabase): AuthDao =
        database.authDao()
}
