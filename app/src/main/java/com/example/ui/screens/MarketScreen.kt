package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.AlbionCatalog
import com.example.domain.model.AlbionItem
import com.example.domain.model.CityMarketQuote
import com.example.domain.model.DataFreshness
import com.example.domain.model.ItemMarketComparison
import com.example.ui.components.AlbionItemIcon
import com.example.ui.components.CityBadge
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.FreshnessBadge
import com.example.ui.components.MonoPriceText
import com.example.ui.components.PriceHistoryChartCard
import com.example.ui.components.StaleOrCacheBanner
import com.example.ui.components.medievalCornerAccents
import com.example.ui.state.MarketComparisonState
import com.example.ui.state.MarketUiState
import com.example.ui.theme.ForgeGold
import com.example.ui.theme.ForgeGoldContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusBlue
import com.example.ui.theme.NexusBlueContainer
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ProfitEmerald
import com.example.ui.theme.ProfitEmeraldContainer
import com.example.ui.theme.RoyalSteel
import com.example.ui.theme.RoyalSteelElevated
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.util.SilverFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketScreen(
  uiState: MarketUiState,
  isFavorite: Boolean,
  onSearchChanged: (String) -> Unit,
  onSelectSuggestion: (AlbionItem) -> Unit,
  onLookupCustomId: (String) -> Unit,
  onSelectTier: (Int) -> Unit,
  onSelectEnchantment: (Int) -> Unit,
  onSelectQuality: (Int) -> Unit,
  onToggleFavorite: () -> Unit,
  onRefresh: () -> Unit,
  onSendToProfitCalculator: (String, String, Long, Long) -> Unit,
  onSendToCrafting: (AlbionItem, Int, Int) -> Unit,
) {
  val focusManager = LocalFocusManager.current
  val selectedItem = uiState.selectedCatalogItem
  val isRefreshing = uiState.comparisonState is MarketComparisonState.Loading
  val starScale by animateFloatAsState(
    targetValue = if (isFavorite) 1.18f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "market_star_scale",
  )

  PullToRefreshBox(
    isRefreshing = isRefreshing,
    onRefresh = onRefresh,
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianAbyss),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Atmospheric Guild Header Banner
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(116.dp)
            .clip(RoundedCornerShape(16.dp))
            .medievalCornerAccents(ForgeGold.copy(alpha = 0.55f), bracketLengthDp = 14f),
        ) {
        Image(
          painter = painterResource(id = R.drawable.img_nexus_banner),
          contentDescription = "Painel de mercado Albion Nexus",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.horizontalGradient(
                listOf(
                  ObsidianAbyss.copy(alpha = 0.92f),
                  ObsidianAbyss.copy(alpha = 0.65f),
                  ObsidianAbyss.copy(alpha = 0.45f),
                )
              )
            )
            .padding(16.dp),
        ) {
          Column(
            modifier = Modifier.align(Alignment.CenterStart),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Mercado das Cidades Reais",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Compare preços reais de venda e compra em Bridgewatch, Martlock, Thetford, Fort Sterling, Lymhurst e Caerleon.",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    // Search Bar + Direct ID Lookup
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = onSearchChanged,
          placeholder = {
            Text("Buscar item (ex: Bolsa, Espada, Minério ou T6_ORE)")
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = "Pesquisar",
              tint = NexusBlue,
            )
          },
          trailingIcon = {
            if (uiState.searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchChanged("") }) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Limpar busca",
                  tint = TextSecondary,
                )
              }
            }
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
          keyboardActions = KeyboardActions(
            onSearch = {
              focusManager.clearFocus()
              val first = uiState.suggestions.firstOrNull()
              if (uiState.searchQuery.contains("_")) {
                onLookupCustomId(uiState.searchQuery)
              } else if (first != null) {
                onSelectSuggestion(first)
              }
            }
          ),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NexusBlue,
            unfocusedBorderColor = SubtleBorder,
            focusedContainerColor = RoyalSteel,
            unfocusedContainerColor = RoyalSteel,
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("market_search_input"),
        )

        val trimmed = uiState.searchQuery.trim()
        if (trimmed.length >= 4 && trimmed.contains("_")) {
          OutlinedButton(
            onClick = {
              focusManager.clearFocus()
              onLookupCustomId(trimmed)
            },
            border = BorderStroke(1.dp, ForgeGold.copy(alpha = 0.6f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("lookup_custom_id_button"),
          ) {
            Text(
              text = "Consultar ID exato na API: ${trimmed.uppercase()}",
              color = ForgeGold,
            )
          }
        }

        // Quick Suggestion Pills
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(uiState.suggestions, key = { it.baseId }) { item ->
            val isSelected = item.baseId == selectedItem.baseId
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isSelected) NexusBlueContainer else RoyalSteel,
              border = BorderStroke(
                width = 1.dp,
                color = if (isSelected) ForgeGold else SubtleBorder,
              ),
              modifier = Modifier
                .testTag("market_suggestion_${item.baseId.lowercase()}")
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                  focusManager.clearFocus()
                  onSelectSuggestion(item)
                },
            ) {
              Text(
                text = item.namePt,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) ForgeGold else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
              )
            }
          }
        }
      }
    }

    // Active Item Header + Tier / Enchantment / Quality Controls
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = RoyalSteel),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier
          .fillMaxWidth()
          .animateContentSize(spring(dampingRatio = Spring.DampingRatioNoBouncy)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AlbionItemIcon(
              fullItemId = uiState.activeFullItemId,
              contentDescription = uiState.activeDisplayNamePt,
              quality = uiState.selectedQuality,
              size = 56.dp,
              tierHint = uiState.selectedTier,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = uiState.activeDisplayNamePt,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = uiState.activeFullItemId,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
            }
            IconButton(
              onClick = onToggleFavorite,
              modifier = Modifier
                .scale(starScale)
                .testTag("market_favorite_toggle"),
            ) {
              Icon(
                imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = if (isFavorite) "Remover dos favoritos" else "Salvar nos favoritos",
                tint = if (isFavorite) ForgeGold else TextSecondary,
              )
            }
            IconButton(
              onClick = onRefresh,
              modifier = Modifier.testTag("market_refresh_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Atualizar preços",
                tint = NexusBlue,
              )
            }
          }

          // Tier Selector
          if (selectedItem.minTier < selectedItem.maxTier) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Tier:",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
              )
              for (t in selectedItem.minTier..selectedItem.maxTier) {
                FilterChip(
                  selected = uiState.selectedTier == t,
                  onClick = { onSelectTier(t) },
                  label = { Text("T$t") },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NexusBlueContainer,
                    selectedLabelColor = ForgeGold,
                  ),
                )
              }
            }
          }

          // Enchantment & Quality Selectors
          if (selectedItem.supportsEnchantment || selectedItem.supportsQuality) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (selectedItem.supportsEnchantment) {
                Text(
                  text = "Encant.:",
                  style = MaterialTheme.typography.labelMedium,
                  color = TextSecondary,
                )
                (0..3).forEach { ench ->
                  FilterChip(
                    selected = uiState.selectedEnchantment == ench,
                    onClick = { onSelectEnchantment(ench) },
                    label = { Text(".$ench") },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = ForgeGoldContainer,
                      selectedLabelColor = ForgeGold,
                    ),
                  )
                }
              }
              if (selectedItem.supportsQuality) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Qual.:",
                  style = MaterialTheme.typography.labelMedium,
                  color = TextSecondary,
                )
                (1..5).forEach { q ->
                  FilterChip(
                    selected = uiState.selectedQuality == q,
                    onClick = { onSelectQuality(q) },
                    label = { Text(AlbionCatalog.qualityNamesPt[q] ?: "Q$q") },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = NexusBlueContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                  )
                }
              }
            }
          }
        }
      }
    }

    // Market Comparison Results
    when (val state = uiState.comparisonState) {
      MarketComparisonState.Idle -> Unit
      MarketComparisonState.Loading -> {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = RoyalSteel),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(
                color = ForgeGold,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = "Consultando Albion Online Data Project...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            }
          }
        }
      }
      is MarketComparisonState.Error -> {
        item {
          ErrorBannerCard(
            messagePt = state.messagePt,
            onRetry = onRefresh,
          )
        }
      }
      is MarketComparisonState.Success -> {
        val comp = state.comparison
        item {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = RoyalSteel,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Última consulta (${comp.server.displayName}):",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
              )
              Text(
                text = SilverFormatter.formatDateTime(comp.fetchedAtMillis),
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = ForgeGold,
                modifier = Modifier.testTag("market_last_fetch_datetime"),
              )
            }
          }
        }

        if (comp.isFromCache) {
          item {
            StaleOrCacheBanner(
              text = "Sem conexão no momento: exibindo último registro salvo em ${SilverFormatter.formatDateTime(comp.fetchedAtMillis)}.",
              isWarning = true,
            )
          }
        }

        val allUnavailable = comp.quotes.none { it.hasAnyData }
        val hasAnyStale = comp.quotes.any { it.freshness == DataFreshness.STALE }
        if (allUnavailable) {
          item {
            StaleOrCacheBanner(
              text = "Não há informações disponíveis na API Albion Online Data Project para este item e qualidade no servidor ${comp.server.displayName}.",
              isWarning = true,
            )
          }
        } else if (hasAnyStale) {
          item {
            StaleOrCacheBanner(
              text = "Indicador de dados antigos: algumas cidades possuem registros com mais de 24h. Confira a data e hora em cada cidade.",
              isWarning = true,
            )
          }
        }

        // Best Buy / Best Sell Summary + Quick Actions
        if (comp.bestBuyQuote != null && comp.bestSellQuote != null) {
          item {
            BestSpreadSummaryCard(
              comparison = comp,
              canCraft = selectedItem.craftingRecipe != null,
              onSendToProfit = {
                onSendToProfitCalculator(
                  comp.displayNamePt,
                  "${comp.bestBuyQuote.city.displayName} -> ${comp.bestSellQuote.city.displayName}",
                  comp.bestBuyQuote.sellPriceMin,
                  comp.bestSellQuote.sellPriceMin,
                )
              },
              onSendToCrafting = {
                onSendToCrafting(selectedItem, uiState.selectedTier, uiState.selectedEnchantment)
              },
            )
          }
        }

        // 6-City Cards
        items(comp.quotes, key = { it.city.apiName }) { quote ->
          CityMarketQuoteRow(
            quote = quote,
            isBestBuy = comp.bestBuyQuote?.city == quote.city && quote.hasSellOrder,
            isBestSell = comp.bestSellQuote?.city == quote.city && quote.hasSellOrder,
          )
        }

        // Price History Chart
        if (comp.historyPoints.size >= 2) {
          item {
            PriceHistoryChartCard(points = comp.historyPoints)
          }
        }
      }
    }
    }
  }
}

@Composable
private fun BestSpreadSummaryCard(
  comparison: ItemMarketComparison,
  canCraft: Boolean,
  onSendToProfit: () -> Unit,
  onSendToCrafting: () -> Unit,
) {
  val bestBuy = comparison.bestBuyQuote ?: return
  val bestSell = comparison.bestSellQuote ?: return
  val rawSpread = (bestSell.sellPriceMin - bestBuy.sellPriceMin).coerceAtLeast(0L)

  Card(
    colors = CardDefaults.cardColors(containerColor = RoyalSteelElevated),
    border = BorderStroke(1.dp, ForgeGold.copy(alpha = 0.45f)),
    modifier = Modifier
      .fillMaxWidth()
      .medievalCornerAccents(ForgeGold.copy(alpha = 0.6f), bracketLengthDp = 12f),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Menor Preço (Compra)",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          Spacer(modifier = Modifier.height(2.dp))
          CityBadge(city = bestBuy.city)
          Spacer(modifier = Modifier.height(4.dp))
          MonoPriceText(
            amount = bestBuy.sellPriceMin,
            color = ProfitEmerald,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "Maior Preço (Venda)",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          Spacer(modifier = Modifier.height(2.dp))
          CityBadge(city = bestSell.city)
          Spacer(modifier = Modifier.height(4.dp))
          MonoPriceText(
            amount = bestSell.sellPriceMin,
            color = ForgeGold,
          )
        }
      }

      if (bestBuy.city != bestSell.city && rawSpread > 0L) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = ProfitEmeraldContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Diferença bruta entre cidades: ${SilverFormatter.formatSilverWithUnit(rawSpread)}",
            style = MaterialTheme.typography.labelLarge,
            color = ProfitEmerald,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onSendToProfit,
          colors = ButtonDefaults.buttonColors(containerColor = NexusBlue),
          modifier = Modifier
            .weight(1f)
            .testTag("market_to_profit_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Calculate,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Calcular Lucro")
        }
        if (canCraft) {
          OutlinedButton(
            onClick = onSendToCrafting,
            border = BorderStroke(1.dp, ForgeGold.copy(alpha = 0.65f)),
            modifier = Modifier
              .weight(1f)
              .testTag("market_to_crafting_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Build,
              contentDescription = null,
              tint = ForgeGold,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Crafting", color = ForgeGold)
          }
        }
      }
    }
  }
}

@Composable
private fun CityMarketQuoteRow(
  quote: CityMarketQuote,
  isBestBuy: Boolean,
  isBestSell: Boolean,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = RoyalSteel),
    border = BorderStroke(
      width = if (isBestBuy || isBestSell) 1.5.dp else 1.dp,
      color = when {
        isBestBuy -> ProfitEmerald.copy(alpha = 0.6f)
        isBestSell -> ForgeGold.copy(alpha = 0.6f)
        else -> SubtleBorder
      },
    ),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("city_quote_${quote.city.shortCode.lowercase()}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CityBadge(city = quote.city)
          if (isBestBuy) {
            Surface(shape = RoundedCornerShape(6.dp), color = ProfitEmeraldContainer) {
              Text(
                text = "Mais Barato",
                style = MaterialTheme.typography.labelSmall,
                color = ProfitEmerald,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          } else if (isBestSell) {
            Surface(shape = RoundedCornerShape(6.dp), color = ForgeGoldContainer) {
              Text(
                text = "Maior Venda",
                style = MaterialTheme.typography.labelSmall,
                color = ForgeGold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
        FreshnessBadge(
          freshness = quote.freshness,
          ageMinutes = quote.sellAgeMinutes ?: quote.buyAgeMinutes,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Ordem de Venda (Mín.)",
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
          )
          Spacer(modifier = Modifier.height(2.dp))
          if (quote.hasSellOrder) {
            Text(
              text = SilverFormatter.formatSilverWithUnit(quote.sellPriceMin),
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.SemiBold,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = SilverFormatter.formatAgeWithDateTime(quote.sellAgeMinutes, quote.sellUpdatedAtMillis),
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          } else {
            Text(
              text = "Sem informações",
              style = MaterialTheme.typography.bodyMedium,
              color = TextMuted,
            )
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.End,
        ) {
          Text(
            text = "Ordem de Compra (Máx.)",
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
          )
          Spacer(modifier = Modifier.height(2.dp))
          if (quote.hasBuyOrder) {
            Text(
              text = SilverFormatter.formatSilverWithUnit(quote.buyPriceMax),
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.SemiBold,
              style = MaterialTheme.typography.titleSmall,
              color = ForgeGold,
            )
            Text(
              text = SilverFormatter.formatAgeWithDateTime(quote.buyAgeMinutes, quote.buyUpdatedAtMillis),
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          } else {
            Text(
              text = "Sem informações",
              style = MaterialTheme.typography.bodyMedium,
              color = TextMuted,
            )
          }
        }
      }
    }
  }
}
