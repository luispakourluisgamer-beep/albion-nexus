package com.example

import com.example.data.catalog.AlbionCatalog
import com.example.data.repository.AlbionRepository
import com.example.domain.model.AlbionCity
import com.example.domain.model.AlbionServer
import com.example.domain.model.DataFreshness
import com.example.ui.state.ProfitCalculatorUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlbionNexusCoreTest {

  @Test
  fun catalogBuildsCorrectItemAndResourceIds() {
    val sword = AlbionCatalog.findByBaseId("T4_MAIN_SWORD")!!
    assertEquals("T6_MAIN_SWORD@2", sword.buildFullId(tier = 6, enchantment = 2))

    val ore = AlbionCatalog.findByBaseId("T4_ORE")!!
    assertEquals("T5_ORE_LEVEL1@1", ore.buildFullId(tier = 5, enchantment = 1))

    val bar = AlbionCatalog.findByBaseId("T4_METALBAR")!!
    val t6Ingredients = AlbionCatalog.resolveIngredientsForCraft(bar, tier = 6, enchantment = 0)
    assertEquals(listOf("T6_ORE" to 4, "T5_METALBAR" to 1), t6Ingredients)
  }

  @Test
  fun repositoryDetectsUnavailableAndStaleTimestamps() {
    assertNull(AlbionRepository.parseAgeMinutes("0001-01-01T00:00:00"))
    assertEquals(DataFreshness.UNAVAILABLE, AlbionRepository.freshnessFromAge(null))

    val now = 1_700_000_000_000L
    // 30 minutes ago
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US).apply {
      timeZone = java.util.TimeZone.getTimeZone("UTC")
    }
    val thirtyMinAgo = sdf.format(java.util.Date(now - 30 * 60_000L))
    val ageFresh = AlbionRepository.parseAgeMinutes(thirtyMinAgo, now)
    assertEquals(30L, ageFresh)
    assertEquals(DataFreshness.FRESH, AlbionRepository.freshnessFromAge(ageFresh))

    // 48 hours ago -> STALE
    val twoDaysAgo = sdf.format(java.util.Date(now - 48 * 60 * 60_000L))
    val ageStale = AlbionRepository.parseAgeMinutes(twoDaysAgo, now)
    assertEquals(2880L, ageStale)
    assertEquals(DataFreshness.STALE, AlbionRepository.freshnessFromAge(ageStale))
  }

  @Test
  fun profitCalculatorComputesNetProfitTaxAndRoi() {
    val state = ProfitCalculatorUiState(
      buyPriceInput = "10000",
      sellPriceInput = "12000",
      quantityInput = "10",
      extraCostInput = "0",
      isPremium = true,
      isSellOrder = true,
      isBuyOrder = false,
    )
    // Investment = 100,000; Gross revenue = 120,000; Sell tax = 6.5% = 7,800; Net profit = 12,200; ROI = 12.2%
    assertEquals(100_000L, state.totalInvestment)
    assertEquals(120_000L, state.grossRevenue)
    assertEquals(7_800L, state.totalTaxes)
    assertEquals(12_200L, state.netProfit)
    assertEquals(12.2, state.roiPercent, 0.01)
    assertTrue(state.breakEvenSellUnit in 10_695L..10_696L)
  }

  @Test
  fun serverRegionsAndSixCitiesAreConfigured() {
    assertEquals("https://west.albion-online-data.com/", AlbionServer.AMERICAS.baseUrl)
    assertEquals("https://europe.albion-online-data.com/", AlbionServer.EUROPE.baseUrl)
    assertEquals("https://east.albion-online-data.com/", AlbionServer.ASIA.baseUrl)

    val cities = AlbionCity.entries.map { it.apiName }
    assertEquals(
      listOf("Bridgewatch", "Martlock", "Thetford", "Fort Sterling", "Lymhurst", "Caerleon"),
      cities,
    )
  }

  @Test
  fun networkErrorsMapToClearPortugueseMessages() {
    val timeoutMsg = AlbionRepository.describeNetworkError(java.net.SocketTimeoutException("timeout"))
    assertTrue(timeoutMsg.contains("Tempo limite", ignoreCase = true))

    val ioMsg = AlbionRepository.describeNetworkError(java.io.IOException("no route"))
    assertTrue(ioMsg.contains("conexão", ignoreCase = true))

    val parsed = AlbionRepository.parseUtcDateMillis("2026-12-08T12:30:00")
    assertTrue(parsed != null && parsed > 0L)
  }
}
