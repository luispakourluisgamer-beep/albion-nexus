package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [FavoriteItemEntity::class, MarketCacheEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class AlbionDatabase : RoomDatabase() {
  abstract fun favoriteDao(): FavoriteDao
  abstract fun marketCacheDao(): MarketCacheDao

  companion object {
    @Volatile
    private var INSTANCE: AlbionDatabase? = null

    fun getInstance(context: Context): AlbionDatabase =
      INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AlbionDatabase::class.java,
          "albion_nexus.db",
        ).build().also { INSTANCE = it }
      }
  }
}
