package com.example.fwc_2026.di

import android.content.Context
import com.example.fwc_2026.data.local.AppDatabase
import com.example.fwc_2026.data.local.DatabaseSeedPreferences
import com.example.fwc_2026.data.repository.StickerRepositoryImpl
import com.example.fwc_2026.domain.repository.StickerRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindStickerRepository(
        impl: StickerRepositoryImpl
    ): StickerRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideDatabaseSeedPreferences(@ApplicationContext context: Context): DatabaseSeedPreferences {
        return DatabaseSeedPreferences(context)
    }
}
