package com.example.finup.di

import android.content.Context
import com.example.finup.data.local.datastore.BankPreferencesDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideBankPreferencesDataStore(
        @ApplicationContext context: Context
    ): BankPreferencesDataStore = BankPreferencesDataStore(context)
}
