package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.AlbionCatalog
import com.example.data.local.AlbionDatabase
import com.example.data.local.ServerPreferences
import com.example.data.remote.AlbionNetworkClient
import com.example.data.repository.AlbionRepository
import com.example.data.repository.RepoResult
import com.example.domain.model.AlbionCity
import com.example.domain.model.AlbionServer
import com.example.domain.model.DataFreshness
import com.example.ui.util.SilverFormatter
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AlbionMarketIntegrationTest {

  private lateinit var db: AlbionDatabase
  private lateinit var repository: AlbionRepository
  private lateinit var networkClient: AlbionNetworkClient

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, AlbionDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    networkClient = AlbionNetworkClient()
    repository = AlbionRepository(
      networkClient = networkClient,
      favoriteDao = db.favoriteDao(),
      marketCacheDao = db.marketCacheDao(),
      preferences = ServerPreferences(context),
    )
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun testRealApiT4BagBridgewatchAmericas() = runBlocking {
    val server = AlbionServer.AMERICAS
    val itemId = "T4_BAG"
    val quality = 1

    // 1. Raw Retrofit call directly to west.albion-online-data.com for T4_BAG in Bridgewatch
    val rawApiResult = runCatching {
      networkClient.apiFor(server).getCurrentPrices(
        items = itemId,
        locations = AlbionCity.BRIDGEWATCH.apiName,
        qualities = quality.toString(),
      )
    }

    // 2. Full Repository call across the 6 cities
    val repoResult = repository.fetchItemMarketComparison(
      server = server,
      fullItemId = itemId,
      displayNamePt = AlbionCatalog.resolveDisplayNamePt(itemId),
      quality = quality,
      includeHistory = false,
    )

    println("=== ALBION NEXUS TESTE DE MERCADO ===")
    println("Servidor: ${server.displayName} (${server.baseUrl})")
    println("Item: $itemId (${AlbionCatalog.resolveDisplayNamePt(itemId)}) | Qualidade: $quality")

    if (rawApiResult.isSuccess) {
      val dtos = rawApiResult.getOrThrow()
      println("RAW_API_STATUS=OK | registros=${dtos.size}")
      dtos.forEach { dto ->
        println(
          "RAW_DTO city=${dto.city} sell_min=${dto.sellPriceMin} sell_date=${dto.sellPriceMinDate} " +
            "buy_max=${dto.buyPriceMax} buy_date=${dto.buyPriceMaxDate}"
        )
      }
    } else {
      println("RAW_API_STATUS=ERROR | ${rawApiResult.exceptionOrNull()?.javaClass?.simpleName}: ${rawApiResult.exceptionOrNull()?.message}")
    }

    when (repoResult) {
      is RepoResult.Success -> {
        val comp = repoResult.data
        assertEquals(6, comp.quotes.size)
        val bw = comp.quotes.first { it.city == AlbionCity.BRIDGEWATCH }
        println("REPO_STATUS=SUCCESS | fromCache=${comp.isFromCache} | fetchedAt=${SilverFormatter.formatDateTime(comp.fetchedAtMillis)}")
        println(
          "BRIDGEWATCH sellMin=${bw.sellPriceMin} sellDateIso=${bw.sellPriceMinDateIso} " +
            "sellLocal=${SilverFormatter.formatAgeWithDateTime(bw.sellAgeMinutes, bw.sellUpdatedAtMillis)} | " +
            "buyMax=${bw.buyPriceMax} buyDateIso=${bw.buyPriceMaxDateIso} " +
            "buyLocal=${SilverFormatter.formatAgeWithDateTime(bw.buyAgeMinutes, bw.buyUpdatedAtMillis)} | " +
            "freshness=${bw.freshness}"
        )
        assertNotNull(bw)
        if (bw.hasAnyData) {
          assertTrue(bw.freshness != DataFreshness.UNAVAILABLE)
        }
      }
      is RepoResult.Error -> {
        println("REPO_STATUS=ERROR | ${repoResult.messagePt}")
        // Even if container lacks outbound internet, error message must be localized and non-empty
        assertTrue(repoResult.messagePt.isNotBlank())
      }
    }
  }
}
