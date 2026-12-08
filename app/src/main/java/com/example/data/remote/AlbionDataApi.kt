package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface AlbionDataApi {
  @GET("api/v2/stats/prices/{items}.json")
  suspend fun getCurrentPrices(
    @Path("items") items: String,
    @Query("locations") locations: String,
    @Query("qualities") qualities: String? = null,
  ): List<MarketPriceDto>

  @GET("api/v2/stats/history/{item}.json")
  suspend fun getPriceHistory(
    @Path("item") item: String,
    @Query("locations") locations: String,
    @Query("qualities") qualities: String? = null,
    @Query("time-scale") timeScale: Int = 24,
  ): List<HistoryResponseDto>

  @GET("api/v2/stats/gold.json")
  suspend fun getGoldPrices(
    @Query("count") count: Int = 1,
  ): List<GoldPriceDto>
}
