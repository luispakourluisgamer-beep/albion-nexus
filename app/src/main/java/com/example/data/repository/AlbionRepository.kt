package com.example.data.repository

import com.example.data.catalog.AlbionCatalog
import com.example.data.local.FavoriteDao
import com.example.data.local.FavoriteItemEntity
import com.example.data.local.MarketCacheDao
import com.example.data.local.MarketCacheEntity
import com.example.data.local.ServerPreferences
import com.example.data.remote.AlbionNetworkClient
import com.example.data.remote.MarketPriceDto
import com.example.domain.model.AlbionCity
import com.example.domain.model.AlbionItem
import com.example.domain.model.AlbionServer
import com.example.domain.model.ArbitrageOpportunity
import com.example.domain.model.CityMarketQuote
import com.example.domain.model.DataFreshness
import com.example.domain.model.GoldPriceInfo
import com.example.domain.model.ItemCategory
import com.example.domain.model.ItemMarketComparison
import com.example.domain.model.PriceHistoryPoint
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

sealed class RepoResult<out T> {
  data class Success<T>(val data: T) : RepoResult<T>()
  data class Error(val messagePt: String, val cause: Throwable? = null) : RepoResult<Nothing>()
}

class AlbionRepository(
  private val networkClient: AlbionNetworkClient,
  private val favoriteDao: FavoriteDao,
  private val marketCacheDao: MarketCacheDao,
  private val preferences: ServerPreferences,
) {
  val selectedServerFlow: Flow<AlbionServer> = preferences.selectedServer
  val isPremiumFlow: Flow<Boolean> = preferences.isPremium
  val hideStaleFlow: Flow<Boolean> = preferences.hideStaleOpportunities
  val favoritesFlow: Flow<List<FavoriteItemEntity>> = favoriteDao.observeAll()

  fun observeIsFavorite(fullItemId: String): Flow<Boolean> =
    favoriteDao.observeIsFavorite(fullItemId)

  suspend fun setServer(server: AlbionServer) = preferences.setServer(server)
  suspend fun setPremium(isPremium: Boolean) = preferences.setPremium(isPremium)
  suspend fun setHideStaleOpportunities(hideStale: Boolean) =
    preferences.setHideStaleOpportunities(hideStale)

  suspend fun toggleFavorite(
    fullItemId: String,
    baseId: String,
    displayNamePt: String,
    category: ItemCategory,
    tier: Int,
    enchantment: Int,
    quality: Int,
    currentlyFavorite: Boolean,
  ) {
    if (currentlyFavorite) {
      favoriteDao.deleteById(fullItemId)
    } else {
      favoriteDao.upsert(
        FavoriteItemEntity(
          fullItemId = fullItemId,
          baseId = baseId,
          displayNamePt = displayNamePt,
          categoryName = category.name,
          tier = tier,
          enchantment = enchantment,
          quality = quality,
        )
      )
    }
  }

  suspend fun removeFavorite(fullItemId: String) = favoriteDao.deleteById(fullItemId)

  suspend fun fetchGoldPrice(server: AlbionServer): RepoResult<GoldPriceInfo?> {
    return try {
      val list = networkClient.apiFor(server).getGoldPrices(count = 1)
      val first = list.firstOrNull()
      if (first == null || first.price <= 0L) {
        RepoResult.Success(null)
      } else {
        val ageMin = parseAgeMinutes(first.timestamp)
        RepoResult.Success(
          GoldPriceInfo(
            priceSilver = first.price,
            timestampIso = first.timestamp,
            ageMinutes = ageMin,
          )
        )
      }
    } catch (t: Throwable) {
      RepoResult.Error("Falha ao obter cotação do Ouro.", t)
    }
  }

  suspend fun fetchItemMarketComparison(
    server: AlbionServer,
    fullItemId: String,
    displayNamePt: String,
    quality: Int,
    includeHistory: Boolean = true,
  ): RepoResult<ItemMarketComparison> {
    val api = networkClient.apiFor(server)
    val now = System.currentTimeMillis()
    return try {
      val dtos = api.getCurrentPrices(
        items = fullItemId,
        locations = AlbionCity.allApiLocationsParam,
        qualities = quality.toString(),
      )

      val byCity = dtos.groupBy { it.city.lowercase() }.mapValues { (_, list) ->
        selectBestCityDto(list)
      }
      val quotes = AlbionCity.entries.map { city ->
        val dto = byCity[city.apiName.lowercase()]
        buildQuote(city, dto, now)
      }

      // Persist snapshot to local Room cache for transparent offline fallback
      val cacheEntries = quotes.map { q ->
        MarketCacheEntity(
          serverId = server.id,
          fullItemId = fullItemId,
          quality = quality,
          cityApiName = q.city.apiName,
          sellPriceMin = q.sellPriceMin,
          sellPriceMinDateIso = q.sellPriceMinDateIso,
          buyPriceMax = q.buyPriceMax,
          buyPriceMaxDateIso = q.buyPriceMaxDateIso,
          cachedAtMillis = now,
        )
      }
      marketCacheDao.upsertAll(cacheEntries)

      val history = if (includeHistory) {
        runCatching {
          val histList = api.getPriceHistory(
            item = fullItemId,
            locations = AlbionCity.allApiLocationsParam,
            qualities = quality.toString(),
            timeScale = 24,
          )
          aggregateHistoryPoints(histList.flatMap { it.data })
        }.getOrDefault(emptyList())
      } else {
        emptyList()
      }

      val bestBuy = quotes.filter { it.hasSellOrder }.minByOrNull { it.sellPriceMin }
      val bestSell = quotes.filter { it.hasSellOrder }.maxByOrNull { it.sellPriceMin }

      RepoResult.Success(
        ItemMarketComparison(
          fullItemId = fullItemId,
          displayNamePt = displayNamePt,
          quality = quality,
          server = server,
          quotes = quotes,
          bestBuyQuote = bestBuy,
          bestSellQuote = bestSell,
          fetchedAtMillis = now,
          isFromCache = false,
          historyPoints = history,
        )
      )
    } catch (t: Throwable) {
      // Fall back transparently to cached real API data if present
      val cached = marketCacheDao.getCachedItemQuotes(server.id, fullItemId, quality)
      if (cached.isNotEmpty()) {
        val cachedTime = cached.maxOf { it.cachedAtMillis }
        val byCity = cached.associateBy { it.cityApiName.lowercase() }
        val quotes = AlbionCity.entries.map { city ->
          val c = byCity[city.apiName.lowercase()]
          if (c == null) {
            unavailableQuote(city)
          } else {
            val sellMillis = parseUtcDateMillis(c.sellPriceMinDateIso)
            val buyMillis = parseUtcDateMillis(c.buyPriceMaxDateIso)
            val sellAge = sellMillis?.let { ((now - it) / 60_000L).coerceAtLeast(0L) }
            val buyAge = buyMillis?.let { ((now - it) / 60_000L).coerceAtLeast(0L) }
            CityMarketQuote(
              city = city,
              sellPriceMin = c.sellPriceMin,
              sellPriceMinDateIso = c.sellPriceMinDateIso,
              sellUpdatedAtMillis = sellMillis,
              sellAgeMinutes = sellAge,
              buyPriceMax = c.buyPriceMax,
              buyPriceMaxDateIso = c.buyPriceMaxDateIso,
              buyUpdatedAtMillis = buyMillis,
              buyAgeMinutes = buyAge,
              freshness = computeFreshness(
                hasSell = c.sellPriceMin > 0L,
                hasBuy = c.buyPriceMax > 0L,
                sellAgeMin = sellAge,
                buyAgeMin = buyAge,
              ),
            )
          }
        }
        val bestBuy = quotes.filter { it.hasSellOrder }.minByOrNull { it.sellPriceMin }
        val bestSell = quotes.filter { it.hasSellOrder }.maxByOrNull { it.sellPriceMin }
        RepoResult.Success(
          ItemMarketComparison(
            fullItemId = fullItemId,
            displayNamePt = displayNamePt,
            quality = quality,
            server = server,
            quotes = quotes,
            bestBuyQuote = bestBuy,
            bestSellQuote = bestSell,
            fetchedAtMillis = cachedTime,
            isFromCache = true,
            historyPoints = emptyList(),
          )
        )
      } else {
        RepoResult.Error(
          describeNetworkError(t),
          t,
        )
      }
    }
  }

  suspend fun fetchBatchPrices(
    server: AlbionServer,
    itemIds: List<String>,
    qualities: String = "1",
  ): RepoResult<Map<String, List<CityMarketQuote>>> {
    if (itemIds.isEmpty()) return RepoResult.Success(emptyMap())
    val now = System.currentTimeMillis()
    return try {
      val api = networkClient.apiFor(server)
      val allDtos = mutableListOf<MarketPriceDto>()
      // Chunk requests to keep URL lengths well below server limits
      itemIds.distinct().chunked(25).forEach { chunk ->
        val res = api.getCurrentPrices(
          items = chunk.joinToString(","),
          locations = AlbionCity.allApiLocationsParam,
          qualities = qualities,
        )
        allDtos.addAll(res)
      }

      val grouped = allDtos.groupBy { it.itemId }
      val result = itemIds.distinct().associateWith { itemId ->
        val byCity = (grouped[itemId] ?: emptyList())
          .groupBy { it.city.lowercase() }
          .mapValues { (_, list) -> selectBestCityDto(list) }
        AlbionCity.entries.map { city ->
          buildQuote(city, byCity[city.apiName.lowercase()], now)
        }
      }
      RepoResult.Success(result)
    } catch (t: Throwable) {
      RepoResult.Error(
        describeNetworkError(t),
        t,
      )
    }
  }

  suspend fun scanOpportunities(
    server: AlbionServer,
    candidateItems: List<Pair<String, AlbionItem>>,
    quality: Int = 1,
    buyInstantFromSellOrder: Boolean = true,
    sellInstantToBuyOrder: Boolean = false,
    isPremium: Boolean = true,
    includeSetupFeeOnSellOrder: Boolean = true,
    hideStaleOver24h: Boolean = true,
  ): RepoResult<List<ArbitrageOpportunity>> {
    val ids = candidateItems.map { it.first }.distinct()
    val batch = fetchBatchPrices(server, ids, qualities = quality.toString())
    return when (batch) {
      is RepoResult.Error -> batch
      is RepoResult.Success -> {
        val taxPercent = computeEffectiveSellTaxPercent(
          isPremium = isPremium,
          isSellOrder = !sellInstantToBuyOrder,
          includeSetupFee = includeSetupFeeOnSellOrder,
        )
        val itemMap = candidateItems.toMap()
        val opportunities = mutableListOf<ArbitrageOpportunity>()

        batch.data.forEach { (fullId, quotes) ->
          val catalogItem = itemMap[fullId] ?: return@forEach
          val displayName = AlbionCatalog.resolveDisplayNamePt(fullId)

          for (buyQuote in quotes) {
            val buyPrice = if (buyInstantFromSellOrder) buyQuote.sellPriceMin else buyQuote.buyPriceMax
            val buyAge = if (buyInstantFromSellOrder) buyQuote.sellAgeMinutes else buyQuote.buyAgeMinutes
            if (buyPrice <= 0L) continue
            val buyFresh = freshnessFromAge(buyAge)
            if (hideStaleOver24h && buyFresh == DataFreshness.STALE) continue

            for (sellQuote in quotes) {
              if (sellQuote.city == buyQuote.city) continue
              val sellPrice = if (sellInstantToBuyOrder) sellQuote.buyPriceMax else sellQuote.sellPriceMin
              val sellAge = if (sellInstantToBuyOrder) sellQuote.buyAgeMinutes else sellQuote.sellAgeMinutes
              if (sellPrice <= 0L) continue
              val sellFresh = freshnessFromAge(sellAge)
              if (hideStaleOver24h && sellFresh == DataFreshness.STALE) continue

              val taxAmount = (sellPrice * taxPercent / 100.0).roundToLong()
              val buyFee = if (!buyInstantFromSellOrder) (buyPrice * 0.025).roundToLong() else 0L
              val netProfit = sellPrice - taxAmount - buyPrice - buyFee
              val totalInvestment = buyPrice + buyFee

              if (netProfit > 0L && totalInvestment > 0L) {
                val roi = (netProfit.toDouble() / totalInvestment.toDouble()) * 100.0
                opportunities.add(
                  ArbitrageOpportunity(
                    fullItemId = fullId,
                    displayNamePt = displayName,
                    category = catalogItem.category,
                    quality = quality,
                    buyCity = buyQuote.city,
                    sellCity = sellQuote.city,
                    buyPrice = buyPrice,
                    sellPrice = sellPrice,
                    taxAmount = taxAmount + buyFee,
                    netProfit = netProfit,
                    roiPercent = roi,
                    buyFreshness = buyFresh,
                    sellFreshness = sellFresh,
                    buyAgeMinutes = buyAge,
                    sellAgeMinutes = sellAge,
                  )
                )
              }
            }
          }
        }

        // Keep top best route per item so list stays diverse and actionable
        val bestPerItem = opportunities
          .groupBy { it.fullItemId }
          .mapNotNull { (_, routes) -> routes.maxByOrNull { it.netProfit } }
          .sortedByDescending { it.netProfit }

        RepoResult.Success(bestPerItem)
      }
    }
  }

  private fun selectBestCityDto(list: List<MarketPriceDto>): MarketPriceDto? =
    list.maxByOrNull { dto ->
      val priceBonus = if (dto.sellPriceMin > 0L || dto.buyPriceMax > 0L) 1 else 0
      val latestMillis = maxOf(
        parseUtcDateMillis(dto.sellPriceMinDate) ?: 0L,
        parseUtcDateMillis(dto.buyPriceMaxDate) ?: 0L,
      )
      priceBonus * 10_000_000_000_000L + latestMillis
    }

  private fun buildQuote(
    city: AlbionCity,
    dto: MarketPriceDto?,
    nowMillis: Long,
  ): CityMarketQuote {
    if (dto == null) return unavailableQuote(city)
    val validSell = dto.sellPriceMin > 0L
    val validBuy = dto.buyPriceMax > 0L
    val sellMillis = if (validSell) parseUtcDateMillis(dto.sellPriceMinDate) else null
    val buyMillis = if (validBuy) parseUtcDateMillis(dto.buyPriceMaxDate) else null
    val sellAge = sellMillis?.let { ((nowMillis - it) / 60_000L).coerceAtLeast(0L) }
    val buyAge = buyMillis?.let { ((nowMillis - it) / 60_000L).coerceAtLeast(0L) }
    return CityMarketQuote(
      city = city,
      sellPriceMin = if (validSell) dto.sellPriceMin else 0L,
      sellPriceMinDateIso = if (validSell) dto.sellPriceMinDate else null,
      sellUpdatedAtMillis = sellMillis,
      sellAgeMinutes = sellAge,
      buyPriceMax = if (validBuy) dto.buyPriceMax else 0L,
      buyPriceMaxDateIso = if (validBuy) dto.buyPriceMaxDate else null,
      buyUpdatedAtMillis = buyMillis,
      buyAgeMinutes = buyAge,
      freshness = computeFreshness(validSell, validBuy, sellAge, buyAge),
    )
  }

  private fun unavailableQuote(city: AlbionCity): CityMarketQuote = CityMarketQuote(
    city = city,
    sellPriceMin = 0L,
    sellPriceMinDateIso = null,
    sellUpdatedAtMillis = null,
    sellAgeMinutes = null,
    buyPriceMax = 0L,
    buyPriceMaxDateIso = null,
    buyUpdatedAtMillis = null,
    buyAgeMinutes = null,
    freshness = DataFreshness.UNAVAILABLE,
  )

  private fun aggregateHistoryPoints(
    points: List<com.example.data.remote.HistoryDataPointDto>,
  ): List<PriceHistoryPoint> {
    return points
      .filter { it.avgPrice > 0L && it.timestamp.isNotBlank() }
      .groupBy { it.timestamp.take(13) } // group by hour bucket across cities
      .toSortedMap()
      .entries
      .toList()
      .takeLast(24)
      .map { (_, bucket) ->
        val totalCount = bucket.sumOf { it.itemCount.coerceAtLeast(1L) }
        val weightedAvg = bucket.sumOf { it.avgPrice * it.itemCount.coerceAtLeast(1L) } / totalCount
        PriceHistoryPoint(
          timestampIso = bucket.first().timestamp,
          avgPrice = weightedAvg,
          itemCount = bucket.sumOf { it.itemCount },
        )
      }
  }

  companion object {
    fun computeEffectiveSellTaxPercent(
      isPremium: Boolean,
      isSellOrder: Boolean,
      includeSetupFee: Boolean,
    ): Double {
      val marketTax = if (isPremium) 4.0 else 8.0
      val setupFee = if (isSellOrder && includeSetupFee) 2.5 else 0.0
      return marketTax + setupFee
    }

    fun describeNetworkError(t: Throwable): String = when (t) {
      is HttpException -> when (t.code()) {
        429 -> "Limite de requisições da API Albion Data atingido (HTTP 429). Aguarde alguns segundos e tente novamente."
        404 -> "Item não encontrado na API Albion Online Data Project (HTTP 404)."
        in 500..599 -> "O servidor do Albion Online Data Project está temporariamente indisponível (HTTP ${t.code()})."
        else -> "Erro ao consultar a API Albion Online Data Project (HTTP ${t.code()})."
      }
      is SocketTimeoutException ->
        "Tempo limite esgotado ao aguardar resposta do Albion Online Data Project. Tente novamente."
      is IOException ->
        "Sem conexão com a internet ou falha de rede ao acessar o Albion Online Data Project."
      else ->
        "Erro inesperado ao consultar os dados reais da API Albion Data."
    }

    fun parseUtcDateMillis(isoDate: String?): Long? {
      if (isoDate.isNullOrBlank() || isoDate.startsWith("0001")) return null
      val normalized = isoDate.trim().let {
        if (it.endsWith("Z")) it else "${it}Z"
      }
      val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss",
      )
      for (pattern in patterns) {
        try {
          val sdf = SimpleDateFormat(pattern, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
          }
          val parsed = sdf.parse(normalized) ?: continue
          return parsed.time
        } catch (_: Exception) {
          // try next format
        }
      }
      return null
    }

    fun parseAgeMinutes(isoDate: String?, nowMillis: Long = System.currentTimeMillis()): Long? {
      val millis = parseUtcDateMillis(isoDate) ?: return null
      return ((nowMillis - millis) / 60_000L).coerceAtLeast(0L)
    }

    fun freshnessFromAge(ageMinutes: Long?): DataFreshness = when {
      ageMinutes == null -> DataFreshness.UNAVAILABLE
      ageMinutes <= 120L -> DataFreshness.FRESH
      ageMinutes <= 1440L -> DataFreshness.RECENT
      else -> DataFreshness.STALE
    }

    fun computeFreshness(
      hasSell: Boolean,
      hasBuy: Boolean,
      sellAgeMin: Long?,
      buyAgeMin: Long?,
    ): DataFreshness {
      if (!hasSell && !hasBuy) return DataFreshness.UNAVAILABLE
      val bestAge = listOfNotNull(
        if (hasSell) sellAgeMin else null,
        if (hasBuy) buyAgeMin else null,
      ).minOrNull()
      return freshnessFromAge(bestAge)
    }
  }
}
