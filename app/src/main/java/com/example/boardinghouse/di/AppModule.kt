package com.example.boardinghouse.di

import android.content.Context
import androidx.room.Room
import com.example.boardinghouse.data.local.AppDatabase
import com.example.boardinghouse.data.local.CacheDao
import com.example.boardinghouse.data.local.PreferencesStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "boarding-house.db").build()

    @Provides
    fun provideCacheDao(database: AppDatabase): CacheDao = database.cacheDao()

    @Provides
    @Singleton
    fun providePreferencesStore(@ApplicationContext context: Context) = PreferencesStore(context)
}
