package com.example.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.di.AppContainer
import com.example.ui.components.AlbionSplashOverlay
import com.example.ui.components.NexusTopBar
import com.example.ui.components.ServerSelectorBottomSheet
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.ItemsCatalogScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.OpportunitiesScreen
import com.example.ui.state.CalculatorsViewModel
import com.example.ui.state.CatalogFavoritesViewModel
import com.example.ui.state.MarketViewModel
import com.example.ui.state.OpportunitiesViewModel
import com.example.ui.theme.ForgeGold
import com.example.ui.theme.ForgeGoldBright
import com.example.ui.theme.NexusBlue
import com.example.ui.theme.NexusBlueContainer
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.SlateVault
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextSecondary

sealed class NexusDestination(
  val route: String,
  val labelPt: String,
  val icon: ImageVector,
  val testTag: String,
) {
  data object Market : NexusDestination("market", "Mercado", Icons.Rounded.Storefront, "nav_market")
  data object Opportunities : NexusDestination("opportunities", "Ofertas", Icons.AutoMirrored.Rounded.TrendingUp, "nav_opportunities")
  data object Calculators : NexusDestination("calculators", "Calcular", Icons.Rounded.Calculate, "nav_calculators")
  data object Items : NexusDestination("items", "Itens", Icons.Rounded.Category, "nav_items")
  data object Favorites : NexusDestination("favorites", "Favoritos", Icons.Rounded.Star, "nav_favorites")

  companion object {
    val bottomTabs = listOf(Market, Opportunities, Calculators, Items, Favorites)
  }
}

@Composable
fun AlbionNexusApp(container: AppContainer) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val haptics = LocalHapticFeedback.current

  val marketVm: MarketViewModel = viewModel(factory = container.viewModelFactory)
  val opportunitiesVm: OpportunitiesViewModel = viewModel(factory = container.viewModelFactory)
  val calculatorsVm: CalculatorsViewModel = viewModel(factory = container.viewModelFactory)
  val catalogFavVm: CatalogFavoritesViewModel = viewModel(factory = container.viewModelFactory)

  val selectedServer by marketVm.selectedServer.collectAsStateWithLifecycle()
  val marketState by marketVm.uiState.collectAsStateWithLifecycle()
  val isMarketItemFav by marketVm.isActiveItemFavorite.collectAsStateWithLifecycle()
  val opportunitiesState by opportunitiesVm.uiState.collectAsStateWithLifecycle()
  val activeCalcTab by calculatorsVm.activeTab.collectAsStateWithLifecycle()
  val profitState by calculatorsVm.profitState.collectAsStateWithLifecycle()
  val craftingState by calculatorsVm.craftingState.collectAsStateWithLifecycle()
  val catalogState by catalogFavVm.catalogState.collectAsStateWithLifecycle()
  val favoritesState by catalogFavVm.favoritesState.collectAsStateWithLifecycle()
  val favorites by catalogFavVm.favorites.collectAsStateWithLifecycle()

  var showServerSheet by remember { mutableStateOf(false) }
  var showSplash by rememberSaveable { mutableStateOf(true) }

  fun navigateToTab(route: String) {
    if (currentRoute != route) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useSideRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = ObsidianAbyss,
      topBar = {
        Column(modifier = Modifier.statusBarsPadding()) {
          NexusTopBar(
            selectedServer = selectedServer,
            goldPrice = marketState.goldPrice,
            onOpenServerPicker = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              showServerSheet = true
            },
          )
        }
      },
      bottomBar = {
        if (!useSideRail) {
          ModernNexusBottomBar(
            currentRoute = currentRoute,
            favoritesCount = favorites.size,
            onSelectTab = { navigateToTab(it.route) },
          )
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useSideRail) {
          ModernNexusNavigationRail(
            currentRoute = currentRoute,
            favoritesCount = favorites.size,
            onSelectTab = { navigateToTab(it.route) },
          )
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          contentAlignment = Alignment.TopCenter,
        ) {
          NavHost(
            navController = navController,
            startDestination = NexusDestination.Market.route,
            modifier = Modifier
              .fillMaxHeight()
              .fillMaxWidth()
              .widthIn(max = 880.dp),
            enterTransition = {
              fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 28 }
            },
            exitTransition = {
              fadeOut(tween(180))
            },
          popEnterTransition = {
            fadeIn(tween(220))
          },
          popExitTransition = {
            fadeOut(tween(160))
          },
        ) {
          composable(NexusDestination.Market.route) {
            MarketScreen(
              uiState = marketState,
              isFavorite = isMarketItemFav,
              onSearchChanged = marketVm::onSearchQueryChanged,
              onSelectSuggestion = { item -> marketVm.selectCatalogItem(item) },
              onLookupCustomId = marketVm::lookupCustomItemId,
              onSelectTier = marketVm::selectTier,
              onSelectEnchantment = marketVm::selectEnchantment,
              onSelectQuality = marketVm::selectQuality,
              onToggleFavorite = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                marketVm.toggleFavoriteActiveItem()
              },
              onRefresh = marketVm::refreshCurrent,
              onSendToProfitCalculator = { name, routeLabel, buy, sell ->
                calculatorsVm.prefillProfitCalculator(name, routeLabel, buy, sell)
                navigateToTab(NexusDestination.Calculators.route)
              },
              onSendToCrafting = { item, tier, ench ->
                calculatorsVm.openItemInCrafting(item, tier, ench)
                navigateToTab(NexusDestination.Calculators.route)
              },
            )
          }

          composable(NexusDestination.Opportunities.route) {
            OpportunitiesScreen(
              uiState = opportunitiesState,
              onSelectScope = opportunitiesVm::setScope,
              onSelectTier = opportunitiesVm::setTier,
              onTogglePremium = opportunitiesVm::togglePremium,
              onToggleHideStale = opportunitiesVm::toggleHideStale,
              onSelectSort = opportunitiesVm::setSortBy,
              onRefresh = opportunitiesVm::scanNow,
              onInspectInMarket = { fullId ->
                marketVm.lookupCustomItemId(fullId)
                navigateToTab(NexusDestination.Market.route)
              },
              onSimulateInCalculator = { opp ->
                calculatorsVm.prefillProfitCalculator(
                  itemName = opp.displayNamePt,
                  routeLabel = "${opp.buyCity.displayName} -> ${opp.sellCity.displayName}",
                  buyPrice = opp.buyPrice,
                  sellPrice = opp.sellPrice,
                )
                navigateToTab(NexusDestination.Calculators.route)
              },
            )
          }

          composable(NexusDestination.Calculators.route) {
            CalculatorsScreen(
              activeTab = activeCalcTab,
              profitState = profitState,
              craftingState = craftingState,
              onSelectTab = calculatorsVm::selectTab,
              onProfitBuyPriceChange = calculatorsVm::updateBuyPrice,
              onProfitSellPriceChange = calculatorsVm::updateSellPrice,
              onProfitQuantityChange = calculatorsVm::updateQuantity,
              onProfitExtraCostChange = calculatorsVm::updateExtraCost,
              onProfitCustomTaxChange = calculatorsVm::updateCustomTax,
              onProfitTogglePremium = calculatorsVm::setProfitPremium,
              onProfitToggleSellOrder = calculatorsVm::setProfitSellOrder,
              onProfitToggleBuyOrder = calculatorsVm::setProfitBuyOrder,
              onProfitClear = calculatorsVm::clearProfitItem,
              onCraftSelectItem = calculatorsVm::selectCraftItem,
              onCraftSelectTier = calculatorsVm::selectCraftTier,
              onCraftSelectEnchantment = calculatorsVm::selectCraftEnchantment,
              onCraftSelectCity = calculatorsVm::selectCraftCity,
              onCraftUpdateQuantity = calculatorsVm::updateCraftQuantity,
              onCraftUpdateReturnRate = calculatorsVm::updateReturnRate,
              onCraftUpdateStationFee = calculatorsVm::updateStationFee,
              onCraftUpdateManualMaterialPrice = calculatorsVm::updateManualMaterialPrice,
              onCraftUpdateManualOutputPrice = calculatorsVm::updateManualOutputPrice,
              onCraftTogglePremium = calculatorsVm::setCraftingPremium,
              onCraftToggleSellOrderTax = calculatorsVm::setCraftingSellOrderTax,
              onCraftRefreshPrices = calculatorsVm::fetchCraftingPrices,
            )
          }

          composable(NexusDestination.Items.route) {
            ItemsCatalogScreen(
              uiState = catalogState,
              favoriteIds = favorites.map { it.fullItemId }.toSet(),
              onSearchChanged = catalogFavVm::onCatalogSearchChanged,
              onSelectCategory = catalogFavVm::onCatalogCategorySelected,
              onSelectTier = catalogFavVm::onCatalogTierSelected,
              onToggleFavorite = { item, tier ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                catalogFavVm.toggleCatalogFavorite(item, tier)
              },
              onInspectInMarket = { item, tier ->
                marketVm.selectCatalogItem(item, tier = tier, enchantment = 0)
                navigateToTab(NexusDestination.Market.route)
              },
              onOpenInCrafting = { item, tier ->
                calculatorsVm.openItemInCrafting(item, tier, 0)
                navigateToTab(NexusDestination.Calculators.route)
              },
            )
          }

          composable(NexusDestination.Favorites.route) {
            FavoritesScreen(
              uiState = favoritesState,
              onRefresh = catalogFavVm::refreshFavoritesNow,
              onOpenItemInMarket = { fullId ->
                marketVm.lookupCustomItemId(fullId)
                navigateToTab(NexusDestination.Market.route)
              },
              onRemoveFavorite = catalogFavVm::removeFavorite,
              onExploreCatalog = { navigateToTab(NexusDestination.Items.route) },
            )
          }
        }
        }
      }
    }

    AlbionSplashOverlay(
      visible = showSplash,
      onDismiss = { showSplash = false },
    )
  }

  if (showServerSheet) {
    ServerSelectorBottomSheet(
      selectedServer = selectedServer,
      onSelectServer = { server ->
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        marketVm.onServerSelected(server)
      },
      onDismiss = { showServerSheet = false },
    )
  }
}

@Composable
private fun ModernNexusBottomBar(
  currentRoute: String?,
  favoritesCount: Int,
  onSelectTab: (NexusDestination) -> Unit,
) {
  Surface(
    color = SlateVault,
    tonalElevation = 6.dp,
    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding(),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.5.dp)
          .background(
            Brush.horizontalGradient(
              listOf(
                Color.Transparent,
                NexusBlue.copy(alpha = 0.65f),
                ForgeGold.copy(alpha = 0.8f),
                NexusBlue.copy(alpha = 0.65f),
                Color.Transparent,
              )
            )
          )
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        NexusDestination.bottomTabs.forEach { dest ->
          val selected = currentRoute == dest.route
          val itemScale by animateFloatAsState(
            targetValue = if (selected) 1.08f else 1f,
            animationSpec = spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMedium,
            ),
            label = "nav_scale_${dest.route}",
          )
          val pillColor by animateColorAsState(
            targetValue = if (selected) NexusBlueContainer else Color.Transparent,
            animationSpec = tween(220),
            label = "nav_pill_${dest.route}",
          )
          val contentColor by animateColorAsState(
            targetValue = if (selected) ForgeGoldBright else TextSecondary,
            animationSpec = tween(200),
            label = "nav_fg_${dest.route}",
          )
          val interactionSource = remember { MutableInteractionSource() }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag(dest.testTag)
              .clip(RoundedCornerShape(14.dp))
              .background(pillColor)
              .then(
                if (selected) {
                  Modifier.border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                      listOf(ForgeGold.copy(alpha = 0.65f), NexusBlue.copy(alpha = 0.35f))
                    ),
                    shape = RoundedCornerShape(14.dp),
                  )
                } else {
                  Modifier
                }
              )
              .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = ForgeGold),
                onClick = { onSelectTab(dest) },
              )
              .padding(vertical = 7.dp, horizontal = 4.dp),
          ) {
            Box(modifier = Modifier.scale(itemScale)) {
              if (dest == NexusDestination.Favorites && favoritesCount > 0) {
                BadgedBox(
                  badge = {
                    Badge(
                      containerColor = ForgeGold,
                      contentColor = ObsidianAbyss,
                    ) {
                      Text(favoritesCount.toString())
                    }
                  }
                ) {
                  Icon(
                    imageVector = dest.icon,
                    contentDescription = dest.labelPt,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                  )
                }
              } else {
                Icon(
                  imageVector = dest.icon,
                  contentDescription = dest.labelPt,
                  tint = contentColor,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = dest.labelPt,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color = contentColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ModernNexusNavigationRail(
  currentRoute: String?,
  favoritesCount: Int,
  onSelectTab: (NexusDestination) -> Unit,
) {
  Surface(
    color = SlateVault,
    tonalElevation = 4.dp,
    modifier = Modifier
      .fillMaxHeight()
      .width(88.dp),
  ) {
    Row(modifier = Modifier.fillMaxHeight()) {
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .navigationBarsPadding()
          .padding(vertical = 16.dp, horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        NexusDestination.bottomTabs.forEach { dest ->
          val selected = currentRoute == dest.route
          val itemScale by animateFloatAsState(
            targetValue = if (selected) 1.06f else 1f,
            animationSpec = spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMedium,
            ),
            label = "rail_scale_${dest.route}",
          )
          val pillColor by animateColorAsState(
            targetValue = if (selected) NexusBlueContainer else Color.Transparent,
            animationSpec = tween(220),
            label = "rail_pill_${dest.route}",
          )
          val contentColor by animateColorAsState(
            targetValue = if (selected) ForgeGoldBright else TextSecondary,
            animationSpec = tween(200),
            label = "rail_fg_${dest.route}",
          )
          val interactionSource = remember { MutableInteractionSource() }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("${dest.testTag}_rail")
              .clip(RoundedCornerShape(14.dp))
              .background(pillColor)
              .then(
                if (selected) {
                  Modifier.border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                      listOf(ForgeGold.copy(alpha = 0.65f), NexusBlue.copy(alpha = 0.35f))
                    ),
                    shape = RoundedCornerShape(14.dp),
                  )
                } else {
                  Modifier
                }
              )
              .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = ForgeGold),
                onClick = { onSelectTab(dest) },
              )
              .padding(vertical = 10.dp, horizontal = 4.dp),
          ) {
            Box(modifier = Modifier.scale(itemScale)) {
              if (dest == NexusDestination.Favorites && favoritesCount > 0) {
                BadgedBox(
                  badge = {
                    Badge(
                      containerColor = ForgeGold,
                      contentColor = ObsidianAbyss,
                    ) {
                      Text(favoritesCount.toString())
                    }
                  }
                ) {
                  Icon(
                    imageVector = dest.icon,
                    contentDescription = dest.labelPt,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                  )
                }
              } else {
                Icon(
                  imageVector = dest.icon,
                  contentDescription = dest.labelPt,
                  tint = contentColor,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = dest.labelPt,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color = contentColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Box(
        modifier = Modifier
          .width(1.dp)
          .fillMaxHeight()
          .background(SubtleBorder.copy(alpha = 0.65f))
      )
    }
  }
}
