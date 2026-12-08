package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MarketPriceDto(
  @Json(name = "item_id") val itemId: String = "",
  @Json(name = "city") val city: String = "",
  @Json(name = "quality") val quality: Int = 1,
  @Json(name = "sell_price_min") val sellPriceMin: Long = 0L,
  @Json(name = "sell_price_min_date") val sellPriceMinDate: String? = null,
  @Json(name = "sell_price_max") val sellPriceMax: Long = 0L,
  @Json(name = "sell_price_max_date") val sellPriceMaxDate: String? = null,
  @Json(name = "buy_price_max") val buyPriceMax: Long = 0L,
  @Json(name = "buy_price_max_date") val buyPriceMaxDate: String? = null,
  @Json(name = "buy_price_min") val buyPriceMin: Long = 0L,
  @Json(name = "buy_price_min_date") val buyPriceMinDate: String? = null,
)

@JsonClass(generateAdapter = true)
data class HistoryDataPointDto(
  @Json(name = "item_count") val itemCount: Long = 0L,
  @Json(name = "avg_price") val avgPrice: Long = 0L,
  @Json(name = "timestamp") val timestamp: String = "",
)

@JsonClass(generateAdapter = true)
data class HistoryResponseDto(
  @Json(name = "location") val location: String = "",
  @Json(name = "item_id") val itemId: String = "",
  @Json(name = "quality") val quality: Int = 1,
  @Json(name = "data") val data: List<HistoryDataPointDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class GoldPriceDto(
  @Json(name = "price") val price: Long = 0L,
  @Json(name = "timestamp") val timestamp: String = "",
)
