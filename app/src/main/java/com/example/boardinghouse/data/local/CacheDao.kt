package com.example.boardinghouse.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CacheDao {
    @Query("SELECT * FROM cache_items ORDER BY cachedAtEpochMillis DESC")
    fun observeAll(): Flow<List<CacheItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CacheItem)

    @Query("DELETE FROM cache_items WHERE cacheKey = :key")
    suspend fun delete(key: String)
}
