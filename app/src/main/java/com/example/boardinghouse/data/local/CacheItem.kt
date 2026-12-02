package com.example.boardinghouse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cache_items")
data class CacheItem(
    @PrimaryKey val cacheKey: String,
    val payload: String,
    val cachedAtEpochMillis: Long
)
