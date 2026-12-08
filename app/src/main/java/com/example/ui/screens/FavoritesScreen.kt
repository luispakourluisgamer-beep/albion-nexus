package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.AlbionItemIcon
import com.example.ui.components.CityBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.FreshnessBadge
import com.example.ui.components.medievalCornerAccents
import com.example.ui.state.FavoritesUiState
import com.example.ui.theme.ForgeGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.NexusBlue
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ProfitEmerald
import com.example.ui.theme.RoyalSteel
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.util.SilverFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
  uiState: FavoritesUiState,
  onRefresh: () -> Unit,
  onOpenItemInMarket: (String) -> Unit,
  onRemoveFavorite: (String) -> Unit,
  onExploreCatalog: () -> Unit,
) {
  PullToRefreshBox(
    isRefreshing = uiState.isLoadingPrices,
    onRefresh = onRefresh,
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianAbyss),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Itens Favoritos",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Acompanhe seus itens salvos com preços reais ao vivo.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
        if (uiState.items.isNotEmpty()) {
          IconButton(
            onClick = onRefresh,
            modifier = Modifier.testTag("favorites_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "Atualizar favoritos",
              tint = ForgeGold,
            )
          }
        }
      }
    }

    if (uiState.isLoadingPrices) {
      item {
        LinearProgressIndicator(
          color = ForgeGold,
          trackColor = RoyalSteel,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }

    if (uiState.errorMessagePt != null) {
      item {
        ErrorBannerCard(
          messagePt = uiState.errorMessagePt,
          onRetry = onRefresh,
        )
      }
    }

    if (uiState.items.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Rounded.StarOutline,
          titlePt = "Nenhum favorito salvo",
          subtitlePt = "Toque na estrela em qualquer item no Mercado ou no Catálogo de Itens para salvá-lo aqui.",
          actionLabelPt = "Explorar Catálogo",
          onAction = onExploreCatalog,
        )
      }
    } else {
      items(uiState.items, key = { it.entity.fullItemId }) { itemWithQuote ->
        val entity = itemWithQuote.entity
        val bestBuy = itemWithQuote.bestBuyQuote
        val bestSell = itemWithQuote.bestSellQuote

        Card(
          colors = CardDefaults.cardColors(containerColor = RoyalSteel),
          border = BorderStroke(1.dp, SubtleBorder),
          modifier = Modifier
            .fillMaxWidth()
            .medievalCornerAccents(ForgeGold.copy(alpha = 0.4f), bracketLengthDp = 10f)
            .testTag("favorite_card_${entity.fullItemId.lowercase()}")
            .clickable { onOpenItemInMarket(entity.fullItemId) },
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              AlbionItemIcon(
                fullItemId = entity.fullItemId,
                contentDescription = entity.displayNamePt,
                quality = entity.quality,
                size = 50.dp,
                tierHint = entity.tier,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = entity.displayNamePt,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = entity.fullItemId,
                  style = MaterialTheme.typography.labelSmall,
                  color = TextSecondary,
                )
              }
              IconButton(
                onClick = { onRemoveFavorite(entity.fullItemId) },
                modifier = Modifier.testTag("remove_favorite_${entity.fullItemId.lowercase()}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = "Remover favorito",
                  tint = LossCrimson,
                )
              }
            }

            if (bestBuy != null) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "Menor Venda",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    CityBadge(city = bestBuy.city, compact = true)
                    Text(
                      text = SilverFormatter.formatSilverWithUnit(bestBuy.sellPriceMin),
                      fontFamily = JetBrainsMonoFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      style = MaterialTheme.typography.bodyMedium,
                      color = ProfitEmerald,
                    )
                  }
                }
                if (bestSell != null && bestSell.city != bestBuy.city) {
                  Column(horizontalAlignment = Alignment.End) {
                    Text(
                      text = "Maior Venda",
                      style = MaterialTheme.typography.labelMedium,
                      color = TextMuted,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(
                        text = SilverFormatter.formatSilverWithUnit(bestSell.sellPriceMin),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForgeGold,
                      )
                      CityBadge(city = bestSell.city, compact = true)
                    }
                  }
                }
              }
              FreshnessBadge(
                freshness = bestBuy.freshness,
                ageMinutes = bestBuy.sellAgeMinutes,
              )
            } else if (!uiState.isLoadingPrices) {
              Text(
                text = "Preço indisponível no momento neste servidor",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
              )
            }
          }
        }
      }
    }
    }
  }
}
