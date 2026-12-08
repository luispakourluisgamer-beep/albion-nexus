package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.catalog.AlbionCatalog
import com.example.domain.model.AlbionCity
import com.example.domain.model.AlbionItem
import com.example.domain.model.DataFreshness
import com.example.ui.components.AlbionItemIcon
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.FreshnessBadge
import com.example.ui.components.StaleOrCacheBanner
import com.example.ui.state.CraftingUiState
import com.example.ui.theme.ForgeGold
import com.example.ui.theme.ForgeGoldContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonContainer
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
import java.util.Locale

@Composable
fun CraftingCalculatorContent(
  state: CraftingUiState,
  onSelectItem: (AlbionItem) -> Unit,
  onSelectTier: (Int) -> Unit,
  onSelectEnchantment: (Int) -> Unit,
  onSelectCity: (AlbionCity) -> Unit,
  onUpdateQuantity: (String) -> Unit,
  onUpdateReturnRate: (Double) -> Unit,
  onUpdateStationFee: (String) -> Unit,
  onUpdateManualMaterialPrice: (String, String) -> Unit,
  onUpdateManualOutputPrice: (String) -> Unit,
  onTogglePremium: (Boolean) -> Unit,
  onToggleSellOrderTax: (Boolean) -> Unit,
  onRefreshPrices: () -> Unit,
) {
  var showItemPicker by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Recipe Selector Card
    Card(
      colors = CardDefaults.cardColors(containerColor = RoyalSteel),
      border = BorderStroke(1.dp, SubtleBorder),
      modifier = Modifier.fillMaxWidth(),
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
            fullItemId = state.fullItemId,
            contentDescription = state.displayNamePt,
            size = 52.dp,
            tierHint = state.tier,
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = state.displayNamePt,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${state.selectedItem.subCategoryPt} • ${state.fullItemId}",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
            val bonusCity = state.selectedItem.craftingRecipe?.bonusCity
            if (bonusCity != null) {
              Text(
                text = "Bônus de fabricação: ${bonusCity.displayName}",
                style = MaterialTheme.typography.labelSmall,
                color = ForgeGold,
              )
            }
          }
          IconButton(onClick = onRefreshPrices) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "Atualizar preços dos materiais",
              tint = NexusBlue,
            )
          }
        }

        OutlinedButton(
          onClick = { showItemPicker = true },
          border = BorderStroke(1.dp, ForgeGold.copy(alpha = 0.6f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("crafting_pick_item_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SwapHoriz,
            contentDescription = null,
            tint = ForgeGold,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Trocar Item / Receita", color = ForgeGold)
        }

        // Tier + Enchantment Chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          for (t in state.selectedItem.minTier..state.selectedItem.maxTier) {
            FilterChip(
              selected = state.tier == t,
              onClick = { onSelectTier(t) },
              label = { Text("T$t") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = NexusBlueContainer,
                selectedLabelColor = ForgeGold,
              ),
            )
          }
          if (state.selectedItem.supportsEnchantment) {
            Spacer(modifier = Modifier.width(6.dp))
            (0..3).forEach { ench ->
              FilterChip(
                selected = state.enchantment == ench,
                onClick = { onSelectEnchantment(ench) },
                label = { Text(".$ench") },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ForgeGoldContainer,
                  selectedLabelColor = ForgeGold,
                ),
              )
            }
          }
        }

        // City Reference Picker
        Text(
          text = "Cidade de Referência (Preços API)",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          AlbionCity.entries.forEach { city ->
            val isBonus = state.selectedItem.craftingRecipe?.bonusCity == city
            FilterChip(
              selected = state.city == city,
              onClick = { onSelectCity(city) },
              label = {
                Text(if (isBonus) "${city.displayName} ★" else city.displayName)
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = city.accentColor.copy(alpha = 0.22f),
                selectedLabelColor = city.accentColor,
              ),
            )
          }
        }
      }
    }

    // Crafting Parameters Card (Quantity, RRR, Station Fee)
    Card(
      colors = CardDefaults.cardColors(containerColor = RoyalSteel),
      border = BorderStroke(1.dp, SubtleBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Parâmetros de Fabricação",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = state.quantityInput,
            onValueChange = onUpdateQuantity,
            label = { Text("Quantidade") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexusBlue,
              unfocusedBorderColor = SubtleBorder,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("crafting_quantity_input"),
          )
          OutlinedTextField(
            value = state.stationFeePerCraftInput,
            onValueChange = onUpdateStationFee,
            label = { Text("Taxa Estação / un.") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexusBlue,
              unfocusedBorderColor = SubtleBorder,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("crafting_station_fee_input"),
          )
        }

        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Taxa de Retorno de Recursos (RRR)",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = SilverFormatter.formatPercent(state.returnRatePercent),
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              color = ForgeGold,
            )
          }
          Slider(
            value = state.returnRatePercent.toFloat(),
            onValueChange = { onUpdateReturnRate(it.toDouble()) },
            valueRange = 0f..50f,
            colors = SliderDefaults.colors(
              thumbColor = ForgeGold,
              activeTrackColor = NexusBlue,
            ),
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(
              0.0 to "0%",
              15.2 to "15,2% Cidade",
              24.8 to "24,8% Bônus",
              36.7 to "36,7% Foco",
              47.9 to "47,9% Bônus+Foco",
            ).forEach { (preset, label) ->
              FilterChip(
                selected = kotlin.math.abs(state.returnRatePercent - preset) < 0.2,
                onClick = { onUpdateReturnRate(preset) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = NexusBlueContainer,
                  selectedLabelColor = ForgeGold,
                ),
              )
            }
          }
        }
      }
    }

    if (state.isLoadingPrices) {
      LinearProgressIndicator(
        color = ForgeGold,
        trackColor = RoyalSteel,
        modifier = Modifier.fillMaxWidth(),
      )
    }

    if (state.errorMessagePt != null) {
      ErrorBannerCard(
        messagePt = state.errorMessagePt,
        onRetry = onRefreshPrices,
      )
    }

    // Materials Breakdown
    Card(
      colors = CardDefaults.cardColors(containerColor = RoyalSteel),
      border = BorderStroke(1.dp, SubtleBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Materiais Necessários (${state.quantity}x)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )

        state.materials.forEach { mat ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ObsidianAbyss.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                AlbionItemIcon(
                  fullItemId = mat.materialFullId,
                  contentDescription = mat.materialNamePt,
                  size = 42.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = mat.materialNamePt,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "${mat.baseQuantityPerUnit}/un • Efetivo: ${String.format(Locale("pt", "BR"), "%.1f", mat.effectiveQuantityTotal)} un",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                  )
                }
                FreshnessBadge(
                  freshness = mat.apiFreshness,
                  ageMinutes = mat.apiAgeMinutes,
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = if (mat.apiUnitPrice > 0L) {
                      "API (${state.city.shortCode}): ${SilverFormatter.formatSilverWithUnit(mat.apiUnitPrice)}"
                    } else {
                      "Preço API indisponível"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (mat.apiUnitPrice > 0L) TextSecondary else TextMuted,
                  )
                  if (mat.hasValidPrice) {
                    Text(
                      text = "Subtotal: ${SilverFormatter.formatSilverWithUnit(mat.subtotalCost)}",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      style = MaterialTheme.typography.labelMedium,
                      color = ForgeGold,
                    )
                  }
                }

                OutlinedTextField(
                  value = mat.manualPriceInput,
                  onValueChange = { onUpdateManualMaterialPrice(mat.materialFullId, it) },
                  label = { Text("Manual") },
                  placeholder = { Text(if (mat.apiUnitPrice > 0L) mat.apiUnitPrice.toString() else "prata") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NexusBlue,
                    unfocusedBorderColor = SubtleBorder,
                  ),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.width(120.dp),
                )
              }
            }
          }
        }
      }
    }

    // Crafting Cost & Profit Summary
    Card(
      colors = CardDefaults.cardColors(containerColor = RoyalSteelElevated),
      border = BorderStroke(1.dp, ForgeGold.copy(alpha = 0.5f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Resumo de Custos e Venda",
          style = MaterialTheme.typography.titleMedium,
          color = ForgeGold,
        )

        if (!state.allMaterialsPriced) {
          StaleOrCacheBanner(
            text = "Um ou mais materiais estão sem preço na API para ${state.city.displayName}. Preencha manualmente acima para calcular o custo completo.",
            isWarning = true,
          )
        }

        SummaryRow("Custo dos Materiais", SilverFormatter.formatSilverWithUnit(state.totalMaterialsCost))
        SummaryRow("Taxa da Estação (${state.quantity}x)", SilverFormatter.formatSilverWithUnit(state.totalStationFee))
        HorizontalDivider(color = SubtleBorder)
        SummaryRow(
          "Custo Total de Fabricação",
          SilverFormatter.formatSilverWithUnit(state.totalCraftCost),
          highlightColor = MaterialTheme.colorScheme.onSurface,
        )
        SummaryRow(
          "Custo Médio por Unidade",
          SilverFormatter.formatSilverWithUnit(state.costPerUnit),
          highlightColor = ForgeGold,
        )

        HorizontalDivider(color = SubtleBorder)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Venda do Item Pronto (${state.city.shortCode})",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            FreshnessBadge(
              freshness = state.outputFreshness,
              ageMinutes = state.outputAgeMinutes,
            )
          }
          OutlinedTextField(
            value = state.manualOutputPriceInput,
            onValueChange = onUpdateManualOutputPrice,
            label = { Text("Preço un.") },
            placeholder = {
              Text(if (state.outputApiPrice > 0L) state.outputApiPrice.toString() else "Indisp.")
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexusBlue,
              unfocusedBorderColor = SubtleBorder,
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.width(136.dp),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (state.isPremium) "Premium (4% + 2,5%)" else "Sem Premium (8% + 2,5%)",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          Switch(
            checked = state.isPremium,
            onCheckedChange = onTogglePremium,
            colors = SwitchDefaults.colors(checkedThumbColor = ForgeGold, checkedTrackColor = NexusBlueContainer),
          )
        }

        if (state.hasOutputPrice && state.allMaterialsPriced) {
          val profit = state.estimatedNetProfit
          val isPositive = profit >= 0L
          val fg = if (isPositive) ProfitEmerald else LossCrimson
          val bg = if (isPositive) ProfitEmeraldContainer else LossCrimsonContainer
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = bg,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "Lucro Líquido Estimado",
                  style = MaterialTheme.typography.labelMedium,
                  color = fg,
                )
                Text(
                  text = SilverFormatter.formatSilverWithUnit(profit),
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.titleLarge,
                  color = fg,
                  modifier = Modifier.testTag("crafting_profit_result"),
                )
              }
              Text(
                text = SilverFormatter.formatSignedPercent(state.estimatedRoiPercent),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                color = fg,
              )
            }
          }
        } else {
          Text(
            text = if (!state.hasOutputPrice) {
              "Preço de venda indisponível na API para ${state.city.displayName}. Informe um preço unitário acima para estimar o lucro."
            } else {
              "Informe os preços faltantes dos materiais para estimar o lucro líquido."
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
          )
        }
      }
    }
  }

  if (showItemPicker) {
    CraftRecipePickerBottomSheet(
      onSelect = {
        onSelectItem(it)
        showItemPicker = false
      },
      onDismiss = { showItemPicker = false },
    )
  }
}

@Composable
private fun SummaryRow(
  label: String,
  value: String,
  highlightColor: androidx.compose.ui.graphics.Color = TextSecondary,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    Text(
      text = value,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      style = MaterialTheme.typography.bodyMedium,
      color = highlightColor,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CraftRecipePickerBottomSheet(
  onSelect: (AlbionItem) -> Unit,
  onDismiss: () -> Unit,
) {
  var search by remember { mutableStateOf("") }
  val recipes = remember(search) {
    val q = search.trim().lowercase()
    AlbionCatalog.craftableItems.filter {
      q.isEmpty() || it.namePt.lowercase().contains(q) || it.subCategoryPt.lowercase().contains(q)
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 520.dp)
        .padding(horizontal = 16.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Escolher Receita de Crafting",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      OutlinedTextField(
        value = search,
        onValueChange = { search = it },
        placeholder = { Text("Filtrar receita (ex: Espada, Bolsa, Barra)") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NexusBlue) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(recipes, key = { it.baseId }) { item ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = RoyalSteel,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { onSelect(item) },
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              AlbionItemIcon(
                fullItemId = item.buildFullId(item.defaultTier, 0),
                contentDescription = item.namePt,
                size = 44.dp,
                tierHint = item.defaultTier,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.namePt,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${item.category.labelPt} • ${item.subCategoryPt}",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextSecondary,
                )
              }
            }
          }
        }
      }
    }
  }
}
