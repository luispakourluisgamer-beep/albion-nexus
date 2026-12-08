package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.catalog.AlbionCatalog
import com.example.domain.model.AlbionItem
import com.example.domain.model.ItemCategory
import com.example.ui.components.AlbionItemIcon
import com.example.ui.components.EmptyStateCard
import com.example.ui.state.CatalogUiState
import com.example.ui.theme.ForgeGold
import com.example.ui.theme.ForgeGoldContainer
import com.example.ui.theme.NexusBlue
import com.example.ui.theme.NexusBlueContainer
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.RoyalSteel
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextSecondary

@Composable
fun ItemsCatalogScreen(
  uiState: CatalogUiState,
  favoriteIds: Set<String>,
  onSearchChanged: (String) -> Unit,
  onSelectCategory: (ItemCategory?) -> Unit,
  onSelectTier: (Int) -> Unit,
  onToggleFavorite: (AlbionItem, Int) -> Unit,
  onInspectInMarket: (AlbionItem, Int) -> Unit,
  onOpenInCrafting: (AlbionItem, Int) -> Unit,
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianAbyss),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Catálogo de Itens",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Armas, armaduras, recursos e consumíveis do Albion Online.",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
      }
    }

    item {
      OutlinedTextField(
        value = uiState.searchQuery,
        onValueChange = onSearchChanged,
        placeholder = { Text("Filtrar catálogo (ex: Cajado, Couro, Ensopado)") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Buscar", tint = NexusBlue) },
        trailingIcon = {
          if (uiState.searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChanged("") }) {
              Icon(Icons.Rounded.Close, contentDescription = "Limpar", tint = TextSecondary)
            }
          }
        },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = NexusBlue,
          unfocusedBorderColor = SubtleBorder,
          focusedContainerColor = RoyalSteel,
          unfocusedContainerColor = RoyalSteel,
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("catalog_search_input"),
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FilterChip(
            selected = uiState.selectedCategory == null,
            onClick = { onSelectCategory(null) },
            label = { Text("Todos") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NexusBlueContainer,
              selectedLabelColor = ForgeGold,
            ),
          )
          ItemCategory.entries.forEach { cat ->
            FilterChip(
              selected = uiState.selectedCategory == cat,
              onClick = { onSelectCategory(cat) },
              label = { Text(cat.labelPt) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = NexusBlueContainer,
                selectedLabelColor = ForgeGold,
              ),
              modifier = Modifier.testTag("catalog_category_${cat.id.lowercase()}"),
            )
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Tier padrão:",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          (3..8).forEach { t ->
            FilterChip(
              selected = uiState.selectedTier == t,
              onClick = { onSelectTier(t) },
              label = { Text("T$t") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ForgeGoldContainer,
                selectedLabelColor = ForgeGold,
              ),
            )
          }
        }
      }
    }

    if (uiState.filteredItems.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Rounded.Category,
          titlePt = "Nenhum item encontrado",
          subtitlePt = "Tente outro termo ou limpe os filtros de categoria.",
          actionLabelPt = "Limpar Filtros",
          onAction = {
            onSearchChanged("")
            onSelectCategory(null)
          },
        )
      }
    } else {
      items(uiState.filteredItems, key = { it.baseId }) { item ->
        val effectiveTier = uiState.selectedTier.coerceIn(item.minTier, item.maxTier)
        val fullId = item.buildFullId(effectiveTier, 0)
        val isFav = favoriteIds.contains(fullId)

        Card(
          colors = CardDefaults.cardColors(containerColor = RoyalSteel),
          border = BorderStroke(1.dp, SubtleBorder),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("catalog_item_${item.baseId.lowercase()}")
            .clickable { onInspectInMarket(item, effectiveTier) },
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AlbionItemIcon(
              fullItemId = fullId,
              contentDescription = AlbionCatalog.displayNamePt(item, effectiveTier, 0),
              size = 50.dp,
              tierHint = effectiveTier,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = AlbionCatalog.displayNamePt(item, effectiveTier, 0),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = NexusBlueContainer,
                ) {
                  Text(
                    text = "${item.category.labelPt} • ${item.subCategoryPt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
            }

            if (item.craftingRecipe != null) {
              IconButton(
                onClick = { onOpenInCrafting(item, effectiveTier) },
                modifier = Modifier.testTag("catalog_craft_${item.baseId.lowercase()}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Build,
                  contentDescription = "Abrir no Crafting",
                  tint = ForgeGold,
                  modifier = Modifier.size(20.dp),
                )
              }
            }

            IconButton(
              onClick = { onInspectInMarket(item, effectiveTier) },
            ) {
              Icon(
                imageVector = Icons.Rounded.Storefront,
                contentDescription = "Ver preços no mercado",
                tint = NexusBlue,
                modifier = Modifier.size(20.dp),
              )
            }

            val favScale by androidx.compose.animation.core.animateFloatAsState(
              targetValue = if (isFav) 1.18f else 1f,
              animationSpec = androidx.compose.animation.core.spring(
                dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
              ),
              label = "catalog_fav_scale",
            )
            IconButton(
              onClick = { onToggleFavorite(item, effectiveTier) },
              modifier = Modifier
                .scale(favScale)
                .testTag("catalog_fav_${item.baseId.lowercase()}"),
            ) {
              Icon(
                imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = if (isFav) "Remover favorito" else "Salvar favorito",
                tint = if (isFav) ForgeGold else TextSecondary,
              )
            }
          }
        }
      }
    }
  }
}
