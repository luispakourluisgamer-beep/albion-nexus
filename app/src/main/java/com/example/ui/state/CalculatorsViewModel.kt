package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.AlbionCatalog
import com.example.data.repository.AlbionRepository
import com.example.data.repository.RepoResult
import com.example.domain.model.AlbionCity
import com.example.domain.model.AlbionItem
import com.example.domain.model.AlbionServer
import com.example.domain.model.DataFreshness
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.roundToLong

enum class CalculatorTab(val labelPt: String) {
  PROFIT("Calculadora de Lucro"),
  CRAFTING("Crafting"),
}

data class ProfitCalculatorUiState(
  val linkedItemName: String? = null,
  val linkedRouteLabel: String? = null,
  val buyPriceInput: String = "",
  val sellPriceInput: String = "",
  val quantityInput: String = "1",
  val extraCostInput: String = "0",
  val isPremium: Boolean = true,
  val isSellOrder: Boolean = true,
  val isBuyOrder: Boolean = false,
  val customTaxOverrideInput: String = "",
) {
  val buyUnit: Long get() = buyPriceInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
  val sellUnit: Long get() = sellPriceInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
  val quantity: Long get() = (quantityInput.filter { it.isDigit() }.toLongOrNull() ?: 1L).coerceAtLeast(1L)
  val extraCost: Long get() = extraCostInput.filter { it.isDigit() }.toLongOrNull() ?: 0L

  val sellMarketTaxPercent: Double
    get() {
      val override = customTaxOverrideInput.replace(',', '.').toDoubleOrNull()
      if (override != null && override >= 0.0) return override
      val base = if (isPremium) 4.0 else 8.0
      val setup = if (isSellOrder) 2.5 else 0.0
      return base + setup
    }

  val buySetupFeePercent: Double get() = if (isBuyOrder) 2.5 else 0.0

  val grossPurchaseCost: Long get() = buyUnit * quantity
  val buySetupFeeAmount: Long get() = (grossPurchaseCost * buySetupFeePercent / 100.0).roundToLong()
  val totalInvestment: Long get() = grossPurchaseCost + buySetupFeeAmount + extraCost
  val grossRevenue: Long get() = sellUnit * quantity
  val totalSellTaxAmount: Long get() = (grossRevenue * sellMarketTaxPercent / 100.0).roundToLong()
  val totalTaxes: Long get() = buySetupFeeAmount + totalSellTaxAmount
  val netProfit: Long get() = grossRevenue - totalSellTaxAmount - totalInvestment
  val roiPercent: Double
    get() = if (totalInvestment > 0L) (netProfit.toDouble() / totalInvestment.toDouble()) * 100.0 else 0.0
  val netMarginPercent: Double
    get() = if (grossRevenue > 0L) (netProfit.toDouble() / grossRevenue.toDouble()) * 100.0 else 0.0
  val breakEvenSellUnit: Long
    get() {
      val factor = 1.0 - (sellMarketTaxPercent / 100.0)
      if (factor <= 0.0 || quantity <= 0L) return 0L
      return ceil((totalInvestment.toDouble() / quantity.toDouble()) / factor).roundToLong()
    }
}

data class CraftingMaterialLine(
  val materialFullId: String,
  val materialNamePt: String,
  val baseQuantityPerUnit: Int,
  val effectiveQuantityTotal: Double,
  val apiUnitPrice: Long,
  val apiFreshness: DataFreshness,
  val apiAgeMinutes: Long?,
  val manualPriceInput: String,
) {
  val effectiveUnitPrice: Long
    get() {
      val manual = manualPriceInput.filter { it.isDigit() }.toLongOrNull()
      return manual ?: apiUnitPrice
    }

  val hasValidPrice: Boolean get() = effectiveUnitPrice > 0L
  val subtotalCost: Long get() = (effectiveUnitPrice * effectiveQuantityTotal).roundToLong()
}

data class CraftingUiState(
  val selectedItem: AlbionItem = AlbionCatalog.craftableItems.first { it.baseId == "T4_BAG" },
  val tier: Int = 4,
  val enchantment: Int = 0,
  val city: AlbionCity = AlbionCity.MARTLOCK,
  val quantityInput: String = "10",
  val returnRatePercent: Double = 15.2,
  val stationFeePerCraftInput: String = "350",
  val isPremium: Boolean = true,
  val includeSellOrderTax: Boolean = true,
  val materials: List<CraftingMaterialLine> = emptyList(),
  val outputApiPrice: Long = 0L,
  val outputFreshness: DataFreshness = DataFreshness.UNAVAILABLE,
  val outputAgeMinutes: Long? = null,
  val manualOutputPriceInput: String = "",
  val isLoadingPrices: Boolean = false,
  val errorMessagePt: String? = null,
) {
  val fullItemId: String get() = selectedItem.buildFullId(tier, enchantment)
  val displayNamePt: String get() = AlbionCatalog.displayNamePt(selectedItem, tier, enchantment)
  val quantity: Int get() = (quantityInput.filter { it.isDigit() }.toIntOrNull() ?: 1).coerceIn(1, 9999)
  val stationFeePerCraft: Long get() = stationFeePerCraftInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
  val totalStationFee: Long get() = stationFeePerCraft * quantity

  val allMaterialsPriced: Boolean get() = materials.isNotEmpty() && materials.all { it.hasValidPrice }
  val totalMaterialsCost: Long get() = materials.sumOf { it.subtotalCost }
  val totalCraftCost: Long get() = totalMaterialsCost + totalStationFee
  val costPerUnit: Long get() = if (quantity > 0) (totalCraftCost.toDouble() / quantity).roundToLong() else 0L

  val effectiveOutputUnitPrice: Long
    get() = manualOutputPriceInput.filter { it.isDigit() }.toLongOrNull() ?: outputApiPrice

  val hasOutputPrice: Boolean get() = effectiveOutputUnitPrice > 0L

  val sellTaxPercent: Double
    get() = AlbionRepository.computeEffectiveSellTaxPercent(
      isPremium = isPremium,
      isSellOrder = includeSellOrderTax,
      includeSetupFee = true,
    )

  val grossRevenue: Long get() = effectiveOutputUnitPrice * quantity
  val sellTaxAmount: Long get() = (grossRevenue * sellTaxPercent / 100.0).roundToLong()
  val estimatedNetProfit: Long get() = grossRevenue - sellTaxAmount - totalCraftCost
  val estimatedRoiPercent: Double
    get() = if (totalCraftCost > 0L) (estimatedNetProfit.toDouble() / totalCraftCost.toDouble()) * 100.0 else 0.0
}

class CalculatorsViewModel(
  private val repository: AlbionRepository,
) : ViewModel() {

  val selectedServer: StateFlow<AlbionServer> = repository.selectedServerFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AlbionServer.AMERICAS)

  private val _activeTab = MutableStateFlow(CalculatorTab.PROFIT)
  val activeTab: StateFlow<CalculatorTab> = _activeTab.asStateFlow()

  private val _profitState = MutableStateFlow(ProfitCalculatorUiState())
  val profitState: StateFlow<ProfitCalculatorUiState> = _profitState.asStateFlow()

  private val _craftingState = MutableStateFlow(CraftingUiState())
  val craftingState: StateFlow<CraftingUiState> = _craftingState.asStateFlow()

  private var craftingFetchJob: Job? = null

  init {
    viewModelScope.launch {
      selectedServer.collect {
        fetchCraftingPrices()
      }
    }
  }

  fun selectTab(tab: CalculatorTab) {
    _activeTab.value = tab
  }

  fun prefillProfitCalculator(
    itemName: String,
    routeLabel: String,
    buyPrice: Long,
    sellPrice: Long,
  ) {
    _profitState.update {
      it.copy(
        linkedItemName = itemName,
        linkedRouteLabel = routeLabel,
        buyPriceInput = if (buyPrice > 0L) buyPrice.toString() else "",
        sellPriceInput = if (sellPrice > 0L) sellPrice.toString() else "",
      )
    }
    _activeTab.value = CalculatorTab.PROFIT
  }

  fun openItemInCrafting(item: AlbionItem, tier: Int, enchantment: Int) {
    val safeTier = tier.coerceIn(item.minTier, item.maxTier)
    val safeEnch = if (item.supportsEnchantment) enchantment.coerceIn(0, 3) else 0
    val defaultCity = item.craftingRecipe?.bonusCity ?: _craftingState.value.city
    _craftingState.update {
      it.copy(
        selectedItem = item,
        tier = safeTier,
        enchantment = safeEnch,
        city = defaultCity,
        manualOutputPriceInput = "",
      )
    }
    _activeTab.value = CalculatorTab.CRAFTING
    fetchCraftingPrices()
  }

  // --- Profit Calculator Actions ---
  fun updateBuyPrice(v: String) = _profitState.update { it.copy(buyPriceInput = v.filter { ch -> ch.isDigit() }) }
  fun updateSellPrice(v: String) = _profitState.update { it.copy(sellPriceInput = v.filter { ch -> ch.isDigit() }) }
  fun updateQuantity(v: String) = _profitState.update { it.copy(quantityInput = v.filter { ch -> ch.isDigit() }) }
  fun updateExtraCost(v: String) = _profitState.update { it.copy(extraCostInput = v.filter { ch -> ch.isDigit() }) }
  fun updateCustomTax(v: String) = _profitState.update { it.copy(customTaxOverrideInput = v) }
  fun setProfitPremium(v: Boolean) = _profitState.update { it.copy(isPremium = v) }
  fun setProfitSellOrder(v: Boolean) = _profitState.update { it.copy(isSellOrder = v) }
  fun setProfitBuyOrder(v: Boolean) = _profitState.update { it.copy(isBuyOrder = v) }
  fun clearProfitItem() = _profitState.update {
    ProfitCalculatorUiState(isPremium = it.isPremium)
  }

  // --- Crafting Actions ---
  fun selectCraftItem(item: AlbionItem) {
    val clampedTier = _craftingState.value.tier.coerceIn(item.minTier, item.maxTier)
    val clampedEnch = if (item.supportsEnchantment) _craftingState.value.enchantment else 0
    val defaultCity = item.craftingRecipe?.bonusCity ?: _craftingState.value.city
    _craftingState.update {
      it.copy(
        selectedItem = item,
        tier = clampedTier,
        enchantment = clampedEnch,
        city = defaultCity,
        manualOutputPriceInput = "",
      )
    }
    fetchCraftingPrices()
  }

  fun selectCraftTier(tier: Int) {
    val item = _craftingState.value.selectedItem
    _craftingState.update {
      it.copy(tier = tier.coerceIn(item.minTier, item.maxTier), manualOutputPriceInput = "")
    }
    fetchCraftingPrices()
  }

  fun selectCraftEnchantment(ench: Int) {
    val item = _craftingState.value.selectedItem
    val safe = if (item.supportsEnchantment) ench.coerceIn(0, 3) else 0
    _craftingState.update { it.copy(enchantment = safe, manualOutputPriceInput = "") }
    fetchCraftingPrices()
  }

  fun selectCraftCity(city: AlbionCity) {
    _craftingState.update { it.copy(city = city, manualOutputPriceInput = "") }
    fetchCraftingPrices()
  }

  fun updateCraftQuantity(v: String) {
    val digits = v.filter { it.isDigit() }
    _craftingState.update { state ->
      val updatedState = state.copy(quantityInput = digits)
      updatedState.copy(materials = recalculateEffectiveQuantities(updatedState))
    }
  }

  fun updateReturnRate(rrr: Double) {
    val clamped = rrr.coerceIn(0.0, 55.0)
    _craftingState.update { state ->
      val updatedState = state.copy(returnRatePercent = clamped)
      updatedState.copy(materials = recalculateEffectiveQuantities(updatedState))
    }
  }

  fun updateStationFee(v: String) {
    _craftingState.update { it.copy(stationFeePerCraftInput = v.filter { ch -> ch.isDigit() }) }
  }

  fun updateManualMaterialPrice(materialFullId: String, priceStr: String) {
    val digits = priceStr.filter { it.isDigit() }
    _craftingState.update { state ->
      state.copy(
        materials = state.materials.map { line ->
          if (line.materialFullId == materialFullId) line.copy(manualPriceInput = digits) else line
        }
      )
    }
  }

  fun updateManualOutputPrice(priceStr: String) {
    _craftingState.update { it.copy(manualOutputPriceInput = priceStr.filter { ch -> ch.isDigit() }) }
  }

  fun setCraftingPremium(isPremium: Boolean) {
    _craftingState.update { it.copy(isPremium = isPremium) }
  }

  fun setCraftingSellOrderTax(include: Boolean) {
    _craftingState.update { it.copy(includeSellOrderTax = include) }
  }

  fun fetchCraftingPrices() {
    val state = _craftingState.value
    val server = selectedServer.value
    val ingredients = AlbionCatalog.resolveIngredientsForCraft(
      item = state.selectedItem,
      tier = state.tier,
      enchantment = state.enchantment,
    )
    val outputId = state.fullItemId
    val allIds = (ingredients.map { it.first } + outputId).distinct()

    craftingFetchJob?.cancel()
    craftingFetchJob = viewModelScope.launch {
      _craftingState.update { it.copy(isLoadingPrices = true, errorMessagePt = null) }

      when (val res = repository.fetchBatchPrices(server, allIds, qualities = "1")) {
        is RepoResult.Error -> {
          val fallbackLines = buildMaterialLines(ingredients, emptyMap(), _craftingState.value)
          _craftingState.update {
            it.copy(
              isLoadingPrices = false,
              errorMessagePt = res.messagePt,
              materials = fallbackLines,
              outputApiPrice = 0L,
              outputFreshness = DataFreshness.UNAVAILABLE,
              outputAgeMinutes = null,
            )
          }
        }
        is RepoResult.Success -> {
          val latestState = _craftingState.value
          val outputQuote = res.data[outputId]?.firstOrNull { it.city == latestState.city }
          val lines = buildMaterialLines(ingredients, res.data, latestState)

          _craftingState.update {
            it.copy(
              isLoadingPrices = false,
              errorMessagePt = null,
              materials = lines,
              outputApiPrice = outputQuote?.sellPriceMin ?: 0L,
              outputFreshness = outputQuote?.freshness ?: DataFreshness.UNAVAILABLE,
              outputAgeMinutes = outputQuote?.sellAgeMinutes,
            )
          }
        }
      }
    }
  }

  private fun buildMaterialLines(
    ingredients: List<Pair<String, Int>>,
    priceMap: Map<String, List<com.example.domain.model.CityMarketQuote>>,
    state: CraftingUiState,
  ): List<CraftingMaterialLine> {
    val existingManual = state.materials.associate { it.materialFullId to it.manualPriceInput }
    val rrrMultiplier = (1.0 - state.returnRatePercent / 100.0).coerceAtLeast(0.0)
    return ingredients.map { (matId, perUnitQty) ->
      val quote = priceMap[matId]?.firstOrNull { it.city == state.city }
      CraftingMaterialLine(
        materialFullId = matId,
        materialNamePt = AlbionCatalog.resolveDisplayNamePt(matId),
        baseQuantityPerUnit = perUnitQty,
        effectiveQuantityTotal = perUnitQty * state.quantity * rrrMultiplier,
        apiUnitPrice = quote?.sellPriceMin ?: 0L,
        apiFreshness = quote?.freshness ?: DataFreshness.UNAVAILABLE,
        apiAgeMinutes = quote?.sellAgeMinutes,
        manualPriceInput = existingManual[matId].orEmpty(),
      )
    }
  }

  private fun recalculateEffectiveQuantities(state: CraftingUiState): List<CraftingMaterialLine> {
    val rrrMultiplier = (1.0 - state.returnRatePercent / 100.0).coerceAtLeast(0.0)
    return state.materials.map { line ->
      line.copy(effectiveQuantityTotal = line.baseQuantityPerUnit * state.quantity * rrrMultiplier)
    }
  }
}
