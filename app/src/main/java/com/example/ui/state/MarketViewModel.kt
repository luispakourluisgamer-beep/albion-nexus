package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.AlbionCatalog
import com.example.data.repository.AlbionRepository
import com.example.data.repository.RepoResult
import com.example.domain.model.AlbionItem
import com.example.domain.model.AlbionServer
import com.example.domain.model.GoldPriceInfo
import com.example.domain.model.ItemCategory
import com.example.domain.model.ItemMarketComparison
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface MarketComparisonState {
  data object Idle : MarketComparisonState
  data object Loading : MarketComparisonState
  data class Success(val comparison: ItemMarketComparison) : MarketComparisonState
  data class Error(val messagePt: String) : MarketComparisonState
}

data class MarketUiState(
  val searchQuery: String = "",
  val selectedTier: Int = 4,
  val selectedEnchantment: Int = 0,
  val selectedQuality: Int = 1,
  val selectedCatalogItem: AlbionItem = AlbionCatalog.items.first { it.baseId == "T4_BAG" },
  val activeFullItemId: String = "T4_BAG",
  val activeDisplayNamePt: String = AlbionCatalog.resolveDisplayNamePt("T4_BAG"),
  val suggestions: List<AlbionItem> = AlbionCatalog.items.take(8),
  val comparisonState: MarketComparisonState = MarketComparisonState.Loading,
  val goldPrice: GoldPriceInfo? = null,
  val goldLoading: Boolean = false,
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MarketViewModel(
  private val repository: AlbionRepository,
) : ViewModel() {

  val selectedServer: StateFlow<AlbionServer> = repository.selectedServerFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AlbionServer.AMERICAS)

  private val _uiState = MutableStateFlow(MarketUiState())
  val uiState: StateFlow<MarketUiState> = _uiState.asStateFlow()

  val isActiveItemFavorite: StateFlow<Boolean> = _uiState
    .flatMapLatest { state -> repository.observeIsFavorite(state.activeFullItemId) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

  private var fetchJob: Job? = null
  private var goldJob: Job? = null

  init {
    viewModelScope.launch {
      selectedServer.collect { server ->
        loadGoldPrice(server)
        fetchCurrentItemPrices(server)
      }
    }
  }

  fun onServerSelected(server: AlbionServer) {
    viewModelScope.launch {
      repository.setServer(server)
    }
  }

  fun onSearchQueryChanged(query: String) {
    val matches = if (query.isBlank()) {
      AlbionCatalog.items.take(10)
    } else {
      AlbionCatalog.search(query).take(20)
    }
    _uiState.update { it.copy(searchQuery = query, suggestions = matches) }
  }

  fun selectCatalogItem(item: AlbionItem, tier: Int? = null, enchantment: Int? = null) {
    val resolvedTier = (tier ?: _uiState.value.selectedTier).coerceIn(item.minTier, item.maxTier)
    val resolvedEnch = if (item.supportsEnchantment) {
      (enchantment ?: _uiState.value.selectedEnchantment).coerceIn(0, 3)
    } else {
      0
    }
    val resolvedQuality = if (item.supportsQuality) _uiState.value.selectedQuality else 1
    val fullId = item.buildFullId(resolvedTier, resolvedEnch)
    val displayName = AlbionCatalog.displayNamePt(item, resolvedTier, resolvedEnch)

    _uiState.update {
      it.copy(
        selectedCatalogItem = item,
        selectedTier = resolvedTier,
        selectedEnchantment = resolvedEnch,
        selectedQuality = resolvedQuality,
        activeFullItemId = fullId,
        activeDisplayNamePt = displayName,
      )
    }
    fetchCurrentItemPrices(selectedServer.value)
  }

  fun lookupCustomItemId(rawId: String) {
    val cleanId = rawId.trim().uppercase()
    if (cleanId.isBlank()) return
    val catalogMatch = AlbionCatalog.findByFullId(cleanId)
    val tierFromId = Regex("^T(\\d)_").find(cleanId)?.groupValues?.getOrNull(1)?.toIntOrNull()
    val enchFromId = cleanId.substringAfter("@", "0").toIntOrNull() ?: 0

    _uiState.update { state ->
      state.copy(
        selectedCatalogItem = catalogMatch ?: state.selectedCatalogItem,
        selectedTier = tierFromId ?: state.selectedTier,
        selectedEnchantment = enchFromId.coerceIn(0, 3),
        activeFullItemId = cleanId,
        activeDisplayNamePt = AlbionCatalog.resolveDisplayNamePt(cleanId),
      )
    }
    fetchCurrentItemPrices(selectedServer.value)
  }

  fun selectTier(tier: Int) {
    val item = _uiState.value.selectedCatalogItem
    val clamped = tier.coerceIn(item.minTier, item.maxTier)
    selectCatalogItem(item, tier = clamped, enchantment = _uiState.value.selectedEnchantment)
  }

  fun selectEnchantment(ench: Int) {
    val item = _uiState.value.selectedCatalogItem
    selectCatalogItem(item, tier = _uiState.value.selectedTier, enchantment = ench)
  }

  fun selectQuality(quality: Int) {
    val item = _uiState.value.selectedCatalogItem
    val safeQuality = if (item.supportsQuality) quality.coerceIn(1, 5) else 1
    _uiState.update { it.copy(selectedQuality = safeQuality) }
    fetchCurrentItemPrices(selectedServer.value)
  }

  fun refreshCurrent() {
    loadGoldPrice(selectedServer.value)
    fetchCurrentItemPrices(selectedServer.value)
  }

  fun toggleFavoriteActiveItem() {
    val state = _uiState.value
    val catalogMatch = AlbionCatalog.findByFullId(state.activeFullItemId)
    viewModelScope.launch {
      repository.toggleFavorite(
        fullItemId = state.activeFullItemId,
        baseId = catalogMatch?.baseId ?: state.activeFullItemId,
        displayNamePt = state.activeDisplayNamePt,
        category = catalogMatch?.category ?: ItemCategory.WEAPONS,
        tier = state.selectedTier,
        enchantment = state.selectedEnchantment,
        quality = state.selectedQuality,
        currentlyFavorite = isActiveItemFavorite.value,
      )
    }
  }

  private fun fetchCurrentItemPrices(server: AlbionServer) {
    val state = _uiState.value
    fetchJob?.cancel()
    fetchJob = viewModelScope.launch {
      _uiState.update { it.copy(comparisonState = MarketComparisonState.Loading) }
      when (
        val res = repository.fetchItemMarketComparison(
          server = server,
          fullItemId = state.activeFullItemId,
          displayNamePt = state.activeDisplayNamePt,
          quality = state.selectedQuality,
          includeHistory = true,
        )
      ) {
        is RepoResult.Success -> {
          _uiState.update { it.copy(comparisonState = MarketComparisonState.Success(res.data)) }
        }
        is RepoResult.Error -> {
          _uiState.update { it.copy(comparisonState = MarketComparisonState.Error(res.messagePt)) }
        }
      }
    }
  }

  private fun loadGoldPrice(server: AlbionServer) {
    goldJob?.cancel()
    goldJob = viewModelScope.launch {
      _uiState.update { it.copy(goldLoading = true) }
      when (val res = repository.fetchGoldPrice(server)) {
        is RepoResult.Success -> _uiState.update { it.copy(goldPrice = res.data, goldLoading = false) }
        is RepoResult.Error -> _uiState.update { it.copy(goldPrice = null, goldLoading = false) }
      }
    }
  }
}
