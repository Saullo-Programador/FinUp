package com.example.finup.di

import com.example.finup.data.repository.BankRepositoryImpl
import com.example.finup.data.repository.AuthRepositoryImpl
import com.example.finup.data.repository.CategoryRepositoryImpl
import com.example.finup.data.repository.GoalRepositoryImpl
import com.example.finup.data.repository.NotificationRepositoryImpl
import com.example.finup.data.repository.ProfileRepositoryImpl
import com.example.finup.data.repository.SettingsRepositoryImpl
import com.example.finup.data.repository.TransactionRepositoryImpl
import com.example.finup.domain.repository.AuthRepository
import com.example.finup.domain.repository.BankRepository
import com.example.finup.domain.repository.CategoryRepository
import com.example.finup.domain.repository.GoalRepository
import com.example.finup.domain.repository.NotificationRepository
import com.example.finup.domain.repository.ProfileRepository
import com.example.finup.domain.repository.SettingsRepository
import com.example.finup.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        implementation: NotificationRepositoryImpl
    ): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindBankRepository(
        implementation: BankRepositoryImpl
    ): BankRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        implementation: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        implementation: CategoryRepositoryImpl
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindGoalRepository(
        implementation: GoalRepositoryImpl
    ): GoalRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        implementation: SettingsRepositoryImpl
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        implementation: ProfileRepositoryImpl
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        implementation: AuthRepositoryImpl
    ): AuthRepository
}
