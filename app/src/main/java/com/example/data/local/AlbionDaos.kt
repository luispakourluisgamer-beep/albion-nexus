package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
  @Query("SELECT * FROM favorite_items ORDER BY addedAtMillis DESC")
  fun observeAll(): Flow<List<FavoriteItemEntity>>

  @Query("SELECT EXISTS(SELECT 1 FROM favorite_items WHERE fullItemId = :fullItemId)")
  fun observeIsFavorite(fullItemId: String): Flow<Boolean>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: FavoriteItemEntity)

  @Query("DELETE FROM favorite_items WHERE fullItemId = :fullItemId")
  suspend fun deleteById(fullItemId: String)
}

@Dao
interface MarketCacheDao {
  @Query(
    "SELECT * FROM market_cache WHERE serverId = :serverId AND fullItemId = :fullItemId AND quality = :quality"
  )
  suspend fun getCachedItemQuotes(
    serverId: String,
    fullItemId: String,
    quality: Int,
  ): List<MarketCacheEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(entries: List<MarketCacheEntity>)
}
