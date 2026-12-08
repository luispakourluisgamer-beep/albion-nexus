package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.state.ProfitCalculatorUiState
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.ForgeGold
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

@Composable
fun ProfitCalculatorContent(
  state: ProfitCalculatorUiState,
  onBuyPriceChange: (String) -> Unit,
  onSellPriceChange: (String) -> Unit,
  onQuantityChange: (String) -> Unit,
  onExtraCostChange: (String) -> Unit,
  onCustomTaxChange: (String) -> Unit,
  onTogglePremium: (Boolean) -> Unit,
  onToggleSellOrder: (Boolean) -> Unit,
  onToggleBuyOrder: (Boolean) -> Unit,
  onClear: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (state.linkedItemName != null) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = NexusBlueContainer,
        border = BorderStroke(1.dp, NexusBlue.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = state.linkedItemName,
              style = MaterialTheme.typography.titleSmall,
              color = ForgeGold,
            )
            if (state.linkedRouteLabel != null) {
              Text(
                text = state.linkedRouteLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
          IconButton(onClick = onClear) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Limpar item vinculado",
              tint = TextSecondary,
            )
          }
        }
      }
    }

    // Inputs Card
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
          text = "Dados da Operação",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          NumericSilverField(
            value = state.buyPriceInput,
            onValueChange = onBuyPriceChange,
            label = "Preço de Compra",
            modifier = Modifier
              .weight(1f)
              .testTag("profit_buy_price_input"),
          )
          NumericSilverField(
            value = state.sellPriceInput,
            onValueChange = onSellPriceChange,
            label = "Preço de Venda",
            modifier = Modifier
              .weight(1f)
              .testTag("profit_sell_price_input"),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          NumericSilverField(
            value = state.quantityInput,
            onValueChange = onQuantityChange,
            label = "Quantidade",
            modifier = Modifier
              .weight(1f)
              .testTag("profit_quantity_input"),
          )
          NumericSilverField(
            value = state.extraCostInput,
            onValueChange = onExtraCostChange,
            label = "Frete / Extras",
            modifier = Modifier
              .weight(1f)
              .testTag("profit_extra_cost_input"),
          )
        }

        HorizontalDivider(color = SubtleBorder)

        ToggleRow(
          title = "Conta Premium",
          subtitle = if (state.isPremium) "Taxa de mercado: 4%" else "Taxa de mercado: 8%",
          checked = state.isPremium,
          onCheckedChange = onTogglePremium,
          tag = "profit_premium_switch",
        )
        ToggleRow(
          title = "Vender via Ordem de Venda",
          subtitle = if (state.isSellOrder) "+2,5% taxa de listagem" else "Venda direta (0% listagem)",
          checked = state.isSellOrder,
          onCheckedChange = onToggleSellOrder,
          tag = "profit_sell_order_switch",
        )
        ToggleRow(
          title = "Comprar via Ordem de Compra",
          subtitle = if (state.isBuyOrder) "+2,5% taxa de listagem na compra" else "Compra direta (0% listagem)",
          checked = state.isBuyOrder,
          onCheckedChange = onToggleBuyOrder,
          tag = "profit_buy_order_switch",
        )

        OutlinedTextField(
          value = state.customTaxOverrideInput,
          onValueChange = onCustomTaxChange,
          label = { Text("Taxa de venda manual % (opcional)") },
          placeholder = { Text("Atual automático: ${SilverFormatter.formatPercent(state.sellMarketTaxPercent)}") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NexusBlue,
            unfocusedBorderColor = SubtleBorder,
            focusedContainerColor = ObsidianAbyss.copy(alpha = 0.45f),
            unfocusedContainerColor = ObsidianAbyss.copy(alpha = 0.45f),
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("profit_custom_tax_input"),
        )
      }
    }

    // Results Card
    val isProfitable = state.netProfit >= 0L
    val resultColor = when {
      state.sellUnit == 0L && state.buyUnit == 0L -> TextSecondary
      isProfitable -> ProfitEmerald
      else -> LossCrimson
    }
    val resultBg = when {
      state.sellUnit == 0L && state.buyUnit == 0L -> RoyalSteelElevated
      isProfitable -> ProfitEmeraldContainer
      else -> LossCrimsonContainer
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = RoyalSteelElevated),
      border = BorderStroke(1.5.dp, resultColor.copy(alpha = 0.55f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Resultado Financeiro",
          style = MaterialTheme.typography.titleMedium,
          color = ForgeGold,
        )

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = resultBg,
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
                text = "Lucro Líquido",
                style = MaterialTheme.typography.labelLarge,
                color = resultColor,
              )
              Text(
                text = SilverFormatter.formatSilverWithUnit(state.netProfit),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall,
                color = resultColor,
                modifier = Modifier.testTag("profit_net_result_text"),
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "ROI",
                style = MaterialTheme.typography.labelLarge,
                color = resultColor,
              )
              Text(
                text = SilverFormatter.formatSignedPercent(state.roiPercent),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall,
                color = resultColor,
                modifier = Modifier.testTag("profit_roi_result_text"),
              )
            }
          }
        }

        MetricLine("Investimento Total", SilverFormatter.formatSilverWithUnit(state.totalInvestment), MaterialTheme.colorScheme.onSurface)
        MetricLine("Receita Bruta", SilverFormatter.formatSilverWithUnit(state.grossRevenue), ForgeGold)
        MetricLine(
          "Taxas Totais (${SilverFormatter.formatPercent(state.sellMarketTaxPercent)} venda)",
          "-${SilverFormatter.formatSilverWithUnit(state.totalTaxes)}",
          LossCrimson,
        )
        MetricLine("Margem Líquida", SilverFormatter.formatPercent(state.netMarginPercent), ArcaneCyan)
        MetricLine("Ponto de Equilíbrio (por unid.)", SilverFormatter.formatSilverWithUnit(state.breakEvenSellUnit), TextSecondary)

        Spacer(modifier = Modifier.height(2.dp))
        OutlinedButton(
          onClick = onClear,
          border = BorderStroke(1.dp, SubtleBorder),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("profit_reset_button"),
        ) {
          Text("Limpar Campos", color = TextSecondary)
        }
      }
    }
  }
}

@Composable
private fun NumericSilverField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    colors = OutlinedTextFieldDefaults.colors(
      focusedBorderColor = NexusBlue,
      unfocusedBorderColor = SubtleBorder,
      focusedContainerColor = ObsidianAbyss.copy(alpha = 0.45f),
      unfocusedContainerColor = ObsidianAbyss.copy(alpha = 0.45f),
    ),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  )
}

@Composable
private fun ToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted,
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(checkedThumbColor = ForgeGold, checkedTrackColor = NexusBlueContainer),
      modifier = Modifier.testTag(tag),
    )
  }
}

@Composable
private fun MetricLine(
  label: String,
  value: String,
  valueColor: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
    )
    Text(
      text = value,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      style = MaterialTheme.typography.bodyMedium,
      color = valueColor,
    )
  }
}
