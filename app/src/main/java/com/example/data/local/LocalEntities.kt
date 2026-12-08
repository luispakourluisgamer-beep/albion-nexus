package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_items")
data class FavoriteItemEntity(
  @PrimaryKey val fullItemId: String,
  val baseId: String,
  val displayNamePt: String,
  val categoryName: String,
  val tier: Int,
  val enchantment: Int,
  val quality: Int,
  val addedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "market_cache",
  primaryKeys = ["serverId", "fullItemId", "quality", "cityApiName"],
)
data class MarketCacheEntity(
  val serverId: String,
  val fullItemId: String,
  val quality: Int,
  val cityApiName: String,
  val sellPriceMin: Long,
  val sellPriceMinDateIso: String?,
  val buyPriceMax: Long,
  val buyPriceMaxDateIso: String?,
  val cachedAtMillis: Long,
)
