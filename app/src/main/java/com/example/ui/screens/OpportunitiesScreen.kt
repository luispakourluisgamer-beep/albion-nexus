package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.ArbitrageOpportunity
import com.example.ui.components.AlbionItemIcon
import com.example.ui.components.CityBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.FreshnessBadge
import com.example.ui.components.StaleOrCacheBanner
import com.example.ui.components.medievalCornerAccents
import com.example.ui.state.OpportunitiesContentState
import com.example.ui.state.OpportunitiesUiState
import com.example.ui.state.OpportunityScope
import com.example.ui.state.OpportunitySort
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.ForgeGold
import com.example.ui.theme.ForgeGoldContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusBlue
import com.example.ui.theme.NexusBlueContainer
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ProfitEmerald
import com.example.ui.theme.ProfitEmeraldContainer
import com.example.ui.theme.RoyalSteel
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextSecondary
import com.example.ui.util.SilverFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunitiesScreen(
  uiState: OpportunitiesUiState,
  onSelectScope: (OpportunityScope) -> Unit,
  onSelectTier: (Int) -> Unit,
  onTogglePremium: (Boolean) -> Unit,
  onToggleHideStale: (Boolean) -> Unit,
  onSelectSort: (OpportunitySort) -> Unit,
  onRefresh: () -> Unit,
  onInspectInMarket: (String) -> Unit,
  onSimulateInCalculator: (ArbitrageOpportunity) -> Unit,
) {
  PullToRefreshBox(
    isRefreshing = uiState.contentState is OpportunitiesContentState.Loading,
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
            text = "Oportunidades de Arbitragem",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Diferenças reais entre cidades já descontando taxas de mercado.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.testTag("opportunities_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "Atualizar oportunidades",
            tint = ForgeGold,
          )
        }
      }
    }

    // Filters Card
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = RoyalSteel),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Scope Chips
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            OpportunityScope.entries.forEach { scope ->
              FilterChip(
                selected = uiState.scope == scope,
                onClick = { onSelectScope(scope) },
                label = { Text(scope.labelPt) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = NexusBlueContainer,
                  selectedLabelColor = ForgeGold,
                ),
              )
            }
          }

          // Tier & Sort Chips
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (uiState.scope != OpportunityScope.CONSUMABLES && uiState.scope != OpportunityScope.FAVORITES) {
              (4..8).forEach { tier ->
                FilterChip(
                  selected = uiState.tier == tier,
                  onClick = { onSelectTier(tier) },
                  label = { Text("T$tier") },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ForgeGoldContainer,
                    selectedLabelColor = ForgeGold,
                  ),
                )
              }
              Spacer(modifier = Modifier.width(6.dp))
            }
            OpportunitySort.entries.forEach { sort ->
              FilterChip(
                selected = uiState.sortBy == sort,
                onClick = { onSelectSort(sort) },
                label = { Text(sort.labelPt) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = NexusBlueContainer,
                  selectedLabelColor = ArcaneCyan,
                ),
              )
            }
          }

          // Toggles
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Conta Premium (taxa 4% + 2,5%)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = if (uiState.isPremium) "Ativo: 6,5% total na venda" else "Sem Premium: 10,5% total na venda",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
            }
            Switch(
              checked = uiState.isPremium,
              onCheckedChange = onTogglePremium,
              colors = SwitchDefaults.colors(checkedThumbColor = ForgeGold, checkedTrackColor = NexusBlueContainer),
              modifier = Modifier.testTag("opportunities_premium_switch"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Ocultar dados desatualizados (> 24h)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Recomendado para evitar preços antigos da API",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
            }
            Switch(
              checked = uiState.hideStaleOver24h,
              onCheckedChange = onToggleHideStale,
              colors = SwitchDefaults.colors(checkedThumbColor = ProfitEmerald, checkedTrackColor = ProfitEmeraldContainer),
              modifier = Modifier.testTag("opportunities_hide_stale_switch"),
            )
          }
        }
      }
    }

    when (val content = uiState.contentState) {
      OpportunitiesContentState.Loading -> {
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
                text = "Escaneando spreads reais entre as 6 cidades...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            }
          }
        }
      }
      is OpportunitiesContentState.Error -> {
        item {
          ErrorBannerCard(messagePt = content.messagePt, onRetry = onRefresh)
        }
      }
      is OpportunitiesContentState.Success -> {
        if (!uiState.hideStaleOver24h && content.items.any { it.hasStaleData }) {
          item {
            StaleOrCacheBanner(
              text = "Algumas rotas exibidas usam cotações com mais de 24h. Confirme no mercado antes de transportar.",
              isWarning = true,
            )
          }
        }
        if (content.items.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.AutoMirrored.Rounded.TrendingUp,
              titlePt = "Nenhuma oportunidade lucrativa encontrada",
              subtitlePt = if (uiState.scope == OpportunityScope.FAVORITES) {
                "Salve itens nos Favoritos ou troque o filtro para escanear outras categorias."
              } else {
                "Não há spreads líquidos positivos para os filtros e dados recentes atuais neste servidor."
              },
              actionLabelPt = "Reescanear",
              onAction = onRefresh,
            )
          }
        } else {
          items(content.items, key = { "${it.fullItemId}_${it.buyCity}_${it.sellCity}" }) { opp ->
            OpportunityCard(
              opportunity = opp,
              onInspect = { onInspectInMarket(opp.fullItemId) },
              onSimulate = { onSimulateInCalculator(opp) },
            )
          }
        }
      }
    }
    }
  }
}

@Composable
private fun OpportunityCard(
  opportunity: ArbitrageOpportunity,
  onInspect: () -> Unit,
  onSimulate: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = RoyalSteel),
    border = BorderStroke(1.dp, ProfitEmerald.copy(alpha = 0.4f)),
    modifier = Modifier
      .fillMaxWidth()
      .animateContentSize(spring())
      .medievalCornerAccents(ForgeGold.copy(alpha = 0.45f), bracketLengthDp = 10f)
      .testTag("opportunity_card_${opportunity.fullItemId.lowercase()}"),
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
          fullItemId = opportunity.fullItemId,
          contentDescription = opportunity.displayNamePt,
          quality = opportunity.quality,
          size = 48.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = opportunity.displayNamePt,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${opportunity.category.labelPt} • ${opportunity.fullItemId}",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = ProfitEmeraldContainer,
        ) {
          Text(
            text = SilverFormatter.formatSignedPercent(opportunity.roiPercent),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
            color = ProfitEmerald,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      // Buy -> Sell Route Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          CityBadge(city = opportunity.buyCity)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = SilverFormatter.formatSilverWithUnit(opportunity.buyPrice),
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FreshnessBadge(
            freshness = opportunity.buyFreshness,
            ageMinutes = opportunity.buyAgeMinutes,
          )
        }

        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = "Vender em",
          tint = ForgeGold,
        )

        Column(horizontalAlignment = Alignment.End) {
          CityBadge(city = opportunity.sellCity)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = SilverFormatter.formatSilverWithUnit(opportunity.sellPrice),
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            color = ForgeGold,
          )
          FreshnessBadge(
            freshness = opportunity.sellFreshness,
            ageMinutes = opportunity.sellAgeMinutes,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = ObsidianAbyss.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Taxas: -${SilverFormatter.formatSilver(opportunity.taxAmount)}",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          Text(
            text = "Lucro Líq.: +${SilverFormatter.formatSilverWithUnit(opportunity.netProfit)}",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
            color = ProfitEmerald,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onInspect,
          border = BorderStroke(1.dp, SubtleBorder),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.Storefront,
            contentDescription = null,
            tint = NexusBlue,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Ver Mercado", color = MaterialTheme.colorScheme.onSurface)
        }
        Button(
          onClick = onSimulate,
          colors = ButtonDefaults.buttonColors(containerColor = NexusBlue),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.Calculate,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Simular")
        }
      }
    }
  }
}
