package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.AlbionCatalog
import com.example.data.local.FavoriteItemEntity
import com.example.data.repository.AlbionRepository
import com.example.data.repository.RepoResult
import com.example.domain.model.AlbionItem
import com.example.domain.model.AlbionServer
import com.example.domain.model.ArbitrageOpportunity
import com.example.domain.model.ItemCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class OpportunityScope(val labelPt: String) {
  POPULAR("Destaques"),
  RESOURCES("Recursos"),
  GEAR("Equipamentos"),
  CONSUMABLES("Consumíveis"),
  FAVORITES("Favoritos"),
}

enum class OpportunitySort(val labelPt: String) {
  PROFIT("Maior Lucro"),
  ROI("Maior ROI %"),
}

sealed interface OpportunitiesContentState {
  data object Loading : OpportunitiesContentState
  data class Success(
    val items: List<ArbitrageOpportunity>,
    val scannedAtMillis: Long,
  ) : OpportunitiesContentState
  data class Error(val messagePt: String) : OpportunitiesContentState
}

data class OpportunitiesUiState(
  val scope: OpportunityScope = OpportunityScope.POPULAR,
  val tier: Int = 5,
  val buyFromSellOrder: Boolean = true,
  val sellToBuyOrder: Boolean = false,
  val isPremium: Boolean = true,
  val hideStaleOver24h: Boolean = true,
  val sortBy: OpportunitySort = OpportunitySort.PROFIT,
  val contentState: OpportunitiesContentState = OpportunitiesContentState.Loading,
)

class OpportunitiesViewModel(
  private val repository: AlbionRepository,
) : ViewModel() {

  val selectedServer: StateFlow<AlbionServer> = repository.selectedServerFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AlbionServer.AMERICAS)

  private val favorites: StateFlow<List<FavoriteItemEntity>> = repository.favoritesFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _uiState = MutableStateFlow(OpportunitiesUiState())
  val uiState: StateFlow<OpportunitiesUiState> = _uiState.asStateFlow()

  private var scanJob: Job? = null

  init {
    viewModelScope.launch {
      val savedPremium = repository.isPremiumFlow.first()
      val savedHideStale = repository.hideStaleFlow.first()
      _uiState.update { it.copy(isPremium = savedPremium, hideStaleOver24h = savedHideStale) }

      selectedServer.collect {
        scanNow()
      }
    }
  }

  fun setScope(scope: OpportunityScope) {
    _uiState.update { it.copy(scope = scope) }
    scanNow()
  }

  fun setTier(tier: Int) {
    _uiState.update { it.copy(tier = tier.coerceIn(4, 8)) }
    scanNow()
  }

  fun setBuyFromSellOrder(value: Boolean) {
    _uiState.update { it.copy(buyFromSellOrder = value) }
    scanNow()
  }

  fun setSellToBuyOrder(value: Boolean) {
    _uiState.update { it.copy(sellToBuyOrder = value) }
    scanNow()
  }

  fun togglePremium(isPremium: Boolean) {
    _uiState.update { it.copy(isPremium = isPremium) }
    viewModelScope.launch { repository.setPremium(isPremium) }
    scanNow()
  }

  fun toggleHideStale(hideStale: Boolean) {
    _uiState.update { it.copy(hideStaleOver24h = hideStale) }
    viewModelScope.launch { repository.setHideStaleOpportunities(hideStale) }
    scanNow()
  }

  fun setSortBy(sort: OpportunitySort) {
    _uiState.update { state ->
      val current = state.contentState
      val updatedContent = if (current is OpportunitiesContentState.Success) {
        current.copy(items = applySort(current.items, sort))
      } else {
        current
      }
      state.copy(sortBy = sort, contentState = updatedContent)
    }
  }

  fun scanNow() {
    val state = _uiState.value
    val server = selectedServer.value
    scanJob?.cancel()
    scanJob = viewModelScope.launch {
      _uiState.update { it.copy(contentState = OpportunitiesContentState.Loading) }

      val candidates: List<Pair<String, AlbionItem>> = buildCandidates(state.scope, state.tier)
      if (candidates.isEmpty()) {
        _uiState.update {
          it.copy(
            contentState = OpportunitiesContentState.Success(
              items = emptyList(),
              scannedAtMillis = System.currentTimeMillis(),
            )
          )
        }
        return@launch
      }

      when (
        val res = repository.scanOpportunities(
          server = server,
          candidateItems = candidates,
          quality = 1,
          buyInstantFromSellOrder = state.buyFromSellOrder,
          sellInstantToBuyOrder = state.sellToBuyOrder,
          isPremium = state.isPremium,
          includeSetupFeeOnSellOrder = true,
          hideStaleOver24h = state.hideStaleOver24h,
        )
      ) {
        is RepoResult.Success -> {
          val sorted = applySort(res.data, _uiState.value.sortBy)
          _uiState.update {
            it.copy(
              contentState = OpportunitiesContentState.Success(
                items = sorted,
                scannedAtMillis = System.currentTimeMillis(),
              )
            )
          }
        }
        is RepoResult.Error -> {
          _uiState.update {
            it.copy(contentState = OpportunitiesContentState.Error(res.messagePt))
          }
        }
      }
    }
  }

  private fun buildCandidates(scope: OpportunityScope, tier: Int): List<Pair<String, AlbionItem>> {
    return when (scope) {
      OpportunityScope.POPULAR -> {
        val gearAndBags = AlbionCatalog.items
          .filter { it.category == ItemCategory.WEAPONS || it.category == ItemCategory.ARMORS }
          .take(12)
          .map { it.buildFullId(tier, 0) to it }
        val resources = AlbionCatalog.items
          .filter { it.category == ItemCategory.RESOURCES && it.subCategoryPt == "Refinado" }
          .map { it.buildFullId(tier, 0) to it }
        val consumables = AlbionCatalog.items
          .filter { it.category == ItemCategory.CONSUMABLES }
          .take(6)
          .map { it.buildFullId(it.defaultTier, 0) to it }
        (gearAndBags + resources + consumables).distinctBy { it.first }
      }
      OpportunityScope.RESOURCES -> {
        AlbionCatalog.items
          .filter { it.category == ItemCategory.RESOURCES }
          .map { it.buildFullId(tier, 0) to it }
      }
      OpportunityScope.GEAR -> {
        AlbionCatalog.items
          .filter { it.category == ItemCategory.WEAPONS || it.category == ItemCategory.ARMORS }
          .take(24)
          .map { it.buildFullId(tier, 0) to it }
      }
      OpportunityScope.CONSUMABLES -> {
        AlbionCatalog.items
          .filter { it.category == ItemCategory.CONSUMABLES }
          .map { it.buildFullId(it.defaultTier, 0) to it }
      }
      OpportunityScope.FAVORITES -> {
        favorites.value.mapNotNull { fav ->
          val item = AlbionCatalog.findByBaseId(fav.baseId) ?: AlbionCatalog.findByFullId(fav.fullItemId)
          item?.let { fav.fullItemId to it }
        }
      }
    }
  }

  private fun applySort(
    list: List<ArbitrageOpportunity>,
    sort: OpportunitySort,
  ): List<ArbitrageOpportunity> = when (sort) {
    OpportunitySort.PROFIT -> list.sortedByDescending { it.netProfit }
    OpportunitySort.ROI -> list.sortedByDescending { it.roiPercent }
  }
}
