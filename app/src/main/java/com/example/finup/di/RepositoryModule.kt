package com.example.finup.di

import com.example.finup.data.repository.BankRepositoryImpl
import com.example.finup.data.repository.NotificationRepositoryImpl
import com.example.finup.domain.repository.BankRepository
import com.example.finup.domain.repository.NotificationRepository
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
}
