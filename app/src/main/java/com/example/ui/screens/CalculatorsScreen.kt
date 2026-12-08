package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.AlbionCity
import com.example.domain.model.AlbionItem
import com.example.ui.state.CalculatorTab
import com.example.ui.state.CraftingUiState
import com.example.ui.state.ProfitCalculatorUiState
import com.example.ui.theme.ForgeGold
import com.example.ui.theme.NexusBlue
import com.example.ui.theme.NexusBlueContainer
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.RoyalSteel
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextSecondary

@Composable
fun CalculatorsScreen(
  activeTab: CalculatorTab,
  profitState: ProfitCalculatorUiState,
  craftingState: CraftingUiState,
  onSelectTab: (CalculatorTab) -> Unit,
  onProfitBuyPriceChange: (String) -> Unit,
  onProfitSellPriceChange: (String) -> Unit,
  onProfitQuantityChange: (String) -> Unit,
  onProfitExtraCostChange: (String) -> Unit,
  onProfitCustomTaxChange: (String) -> Unit,
  onProfitTogglePremium: (Boolean) -> Unit,
  onProfitToggleSellOrder: (Boolean) -> Unit,
  onProfitToggleBuyOrder: (Boolean) -> Unit,
  onProfitClear: () -> Unit,
  onCraftSelectItem: (AlbionItem) -> Unit,
  onCraftSelectTier: (Int) -> Unit,
  onCraftSelectEnchantment: (Int) -> Unit,
  onCraftSelectCity: (AlbionCity) -> Unit,
  onCraftUpdateQuantity: (String) -> Unit,
  onCraftUpdateReturnRate: (Double) -> Unit,
  onCraftUpdateStationFee: (String) -> Unit,
  onCraftUpdateManualMaterialPrice: (String, String) -> Unit,
  onCraftUpdateManualOutputPrice: (String) -> Unit,
  onCraftTogglePremium: (Boolean) -> Unit,
  onCraftToggleSellOrderTax: (Boolean) -> Unit,
  onCraftRefreshPrices: () -> Unit,
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianAbyss),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = if (activeTab == CalculatorTab.PROFIT) "Calculadora de Lucro" else "Calculadora de Crafting",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = RoyalSteel,
          border = BorderStroke(1.dp, SubtleBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CalculatorTab.entries.forEach { tab ->
              val selected = tab == activeTab
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) NexusBlueContainer else RoyalSteel,
                border = if (selected) BorderStroke(1.dp, NexusBlue.copy(alpha = 0.6f)) else null,
                modifier = Modifier
                  .weight(1f)
                  .testTag("calculator_tab_${tab.name.lowercase()}")
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onSelectTab(tab) },
              ) {
                Text(
                  text = tab.labelPt,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  color = if (selected) ForgeGold else TextSecondary,
                  textAlign = TextAlign.Center,
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 11.dp, horizontal = 8.dp),
                )
              }
            }
          }
        }
      }
    }

    item {
      when (activeTab) {
        CalculatorTab.PROFIT -> ProfitCalculatorContent(
          state = profitState,
          onBuyPriceChange = onProfitBuyPriceChange,
          onSellPriceChange = onProfitSellPriceChange,
          onQuantityChange = onProfitQuantityChange,
          onExtraCostChange = onProfitExtraCostChange,
          onCustomTaxChange = onProfitCustomTaxChange,
          onTogglePremium = onProfitTogglePremium,
          onToggleSellOrder = onProfitToggleSellOrder,
          onToggleBuyOrder = onProfitToggleBuyOrder,
          onClear = onProfitClear,
        )
        CalculatorTab.CRAFTING -> CraftingCalculatorContent(
          state = craftingState,
          onSelectItem = onCraftSelectItem,
          onSelectTier = onCraftSelectTier,
          onSelectEnchantment = onCraftSelectEnchantment,
          onSelectCity = onCraftSelectCity,
          onUpdateQuantity = onCraftUpdateQuantity,
          onUpdateReturnRate = onCraftUpdateReturnRate,
          onUpdateStationFee = onCraftUpdateStationFee,
          onUpdateManualMaterialPrice = onCraftUpdateManualMaterialPrice,
          onUpdateManualOutputPrice = onCraftUpdateManualOutputPrice,
          onTogglePremium = onCraftTogglePremium,
          onToggleSellOrderTax = onCraftToggleSellOrderTax,
          onRefreshPrices = onCraftRefreshPrices,
        )
      }
    }
  }
}
