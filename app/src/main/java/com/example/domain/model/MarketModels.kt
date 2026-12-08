package com.example.domain.model

enum class DataFreshness(val labelPt: String) {
  FRESH("Atualizado"),
  RECENT("Recente"),
  STALE("Desatualizado"),
  UNAVAILABLE("Indisponível"),
}

data class CityMarketQuote(
  val city: AlbionCity,
  val sellPriceMin: Long,
  val sellPriceMinDateIso: String?,
  val sellUpdatedAtMillis: Long? = null,
  val sellAgeMinutes: Long?,
  val buyPriceMax: Long,
  val buyPriceMaxDateIso: String?,
  val buyUpdatedAtMillis: Long? = null,
  val buyAgeMinutes: Long?,
  val freshness: DataFreshness,
) {
  val hasSellOrder: Boolean get() = sellPriceMin > 0L
  val hasBuyOrder: Boolean get() = buyPriceMax > 0L
  val hasAnyData: Boolean get() = hasSellOrder || hasBuyOrder
}

data class PriceHistoryPoint(
  val timestampIso: String,
  val avgPrice: Long,
  val itemCount: Long,
)

data class ItemMarketComparison(
  val fullItemId: String,
  val displayNamePt: String,
  val quality: Int,
  val server: AlbionServer,
  val quotes: List<CityMarketQuote>,
  val bestBuyQuote: CityMarketQuote?,
  val bestSellQuote: CityMarketQuote?,
  val fetchedAtMillis: Long,
  val isFromCache: Boolean = false,
  val historyPoints: List<PriceHistoryPoint> = emptyList(),
)

data class ArbitrageOpportunity(
  val fullItemId: String,
  val displayNamePt: String,
  val category: ItemCategory,
  val quality: Int,
  val buyCity: AlbionCity,
  val sellCity: AlbionCity,
  val buyPrice: Long,
  val sellPrice: Long,
  val taxAmount: Long,
  val netProfit: Long,
  val roiPercent: Double,
  val buyFreshness: DataFreshness,
  val sellFreshness: DataFreshness,
  val buyAgeMinutes: Long?,
  val sellAgeMinutes: Long?,
) {
  val hasStaleData: Boolean
    get() = buyFreshness == DataFreshness.STALE || sellFreshness == DataFreshness.STALE
}

data class GoldPriceInfo(
  val priceSilver: Long,
  val timestampIso: String,
  val ageMinutes: Long?,
)
