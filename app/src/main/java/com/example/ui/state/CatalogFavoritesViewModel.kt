package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.AlbionCatalog
import com.example.data.local.FavoriteItemEntity
import com.example.data.repository.AlbionRepository
import com.example.data.repository.RepoResult
import com.example.domain.model.AlbionItem
import com.example.domain.model.AlbionServer
import com.example.domain.model.CityMarketQuote
import com.example.domain.model.ItemCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
  val searchQuery: String = "",
  val selectedCategory: ItemCategory? = null,
  val selectedTier: Int = 4,
  val filteredItems: List<AlbionItem> = AlbionCatalog.items,
)

data class FavoriteWithBestQuote(
  val entity: FavoriteItemEntity,
  val bestBuyQuote: CityMarketQuote?,
  val bestSellQuote: CityMarketQuote?,
)

data class FavoritesUiState(
  val items: List<FavoriteWithBestQuote> = emptyList(),
  val isLoadingPrices: Boolean = false,
  val errorMessagePt: String? = null,
)

class CatalogFavoritesViewModel(
  private val repository: AlbionRepository,
) : ViewModel() {

  val selectedServer: StateFlow<AlbionServer> = repository.selectedServerFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AlbionServer.AMERICAS)

  val favorites: StateFlow<List<FavoriteItemEntity>> = repository.favoritesFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _catalogState = MutableStateFlow(CatalogUiState())
  val catalogState: StateFlow<CatalogUiState> = _catalogState.asStateFlow()

  private val _favoritesState = MutableStateFlow(FavoritesUiState())
  val favoritesState: StateFlow<FavoritesUiState> = _favoritesState.asStateFlow()

  private val _liveQuotesMap = MutableStateFlow<Map<String, List<CityMarketQuote>>>(emptyMap())
  private var refreshJob: Job? = null

  init {
    viewModelScope.launch {
      combine(favorites, _liveQuotesMap) { favs, quotesMap ->
        favs.map { entity ->
          val quotes = quotesMap[entity.fullItemId].orEmpty()
          FavoriteWithBestQuote(
            entity = entity,
            bestBuyQuote = quotes.filter { it.hasSellOrder }.minByOrNull { it.sellPriceMin },
            bestSellQuote = quotes.filter { it.hasSellOrder }.maxByOrNull { it.sellPriceMin },
          )
        }
      }.collect { enriched ->
        _favoritesState.update { it.copy(items = enriched) }
      }
    }

    viewModelScope.launch {
      combine(selectedServer, favorites) { server, favs -> server to favs }
        .distinctUntilChanged()
        .collect { (server, favs) ->
          if (favs.isNotEmpty()) {
            refreshFavoritePrices(server, favs)
          } else {
            _liveQuotesMap.value = emptyMap()
            _favoritesState.update { it.copy(isLoadingPrices = false, errorMessagePt = null) }
          }
        }
    }
  }

  fun onCatalogSearchChanged(query: String) {
    _catalogState.update { state ->
      state.copy(
        searchQuery = query,
        filteredItems = AlbionCatalog.search(query, state.selectedCategory),
      )
    }
  }

  fun onCatalogCategorySelected(category: ItemCategory?) {
    _catalogState.update { state ->
      state.copy(
        selectedCategory = category,
        filteredItems = AlbionCatalog.search(state.searchQuery, category),
      )
    }
  }

  fun onCatalogTierSelected(tier: Int) {
    _catalogState.update { it.copy(selectedTier = tier.coerceIn(3, 8)) }
  }

  fun toggleCatalogFavorite(item: AlbionItem, tier: Int) {
    val clampedTier = tier.coerceIn(item.minTier, item.maxTier)
    val fullId = item.buildFullId(clampedTier, 0)
    val isCurrentlyFav = favorites.value.any { it.fullItemId == fullId }
    viewModelScope.launch {
      repository.toggleFavorite(
        fullItemId = fullId,
        baseId = item.baseId,
        displayNamePt = AlbionCatalog.displayNamePt(item, clampedTier, 0),
        category = item.category,
        tier = clampedTier,
        enchantment = 0,
        quality = 1,
        currentlyFavorite = isCurrentlyFav,
      )
    }
  }

  fun removeFavorite(fullItemId: String) {
    viewModelScope.launch { repository.removeFavorite(fullItemId) }
  }

  fun refreshFavoritesNow() {
    val favs = favorites.value
    if (favs.isNotEmpty()) {
      refreshFavoritePrices(selectedServer.value, favs)
    }
  }

  private fun refreshFavoritePrices(server: AlbionServer, favs: List<FavoriteItemEntity>) {
    refreshJob?.cancel()
    refreshJob = viewModelScope.launch {
      _favoritesState.update { it.copy(isLoadingPrices = true, errorMessagePt = null) }
      when (
        val res = repository.fetchBatchPrices(
          server = server,
          itemIds = favs.map { it.fullItemId },
          qualities = "1",
        )
      ) {
        is RepoResult.Success -> {
          _liveQuotesMap.value = res.data
          _favoritesState.update { it.copy(isLoadingPrices = false, errorMessagePt = null) }
        }
        is RepoResult.Error -> {
          _favoritesState.update {
            it.copy(isLoadingPrices = false, errorMessagePt = res.messagePt)
          }
        }
      }
    }
  }
}
