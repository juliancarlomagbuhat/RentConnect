package com.example.boardinghouse.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CacheItem::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cacheDao(): CacheDao
}
