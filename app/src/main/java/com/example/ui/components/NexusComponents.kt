package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.catalog.AlbionCatalog
import com.example.domain.model.AlbionCity
import com.example.domain.model.AlbionServer
import com.example.domain.model.DataFreshness
import com.example.domain.model.GoldPriceInfo
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.ForgeGold
import com.example.ui.theme.ForgeGoldContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonContainer
import com.example.ui.theme.NexusBlue
import com.example.ui.theme.NexusBlueContainer
import com.example.ui.theme.ProfitEmerald
import com.example.ui.theme.ProfitEmeraldContainer
import com.example.ui.theme.RoyalSteel
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.Tier3Color
import com.example.ui.theme.Tier4Color
import com.example.ui.theme.Tier5Color
import com.example.ui.theme.Tier6Color
import com.example.ui.theme.Tier7Color
import com.example.ui.theme.Tier8Color
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.util.SilverFormatter

@Composable
fun NexusTopBar(
  selectedServer: AlbionServer,
  goldPrice: GoldPriceInfo?,
  onOpenServerPicker: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          NexusCrestEmblem(size = 38.dp)
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            AlbionNexusWordmark(
              fontSize = 16.sp,
              letterSpacing = 1.2.sp,
            )
            if (goldPrice != null) {
              Text(
                text = "Ouro: ${SilverFormatter.formatSilver(goldPrice.priceSilver)} prata",
                style = MaterialTheme.typography.labelSmall,
                color = ForgeGold,
              )
            } else {
              Text(
                text = "Mercados Reais • Ao Vivo",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(20.dp),
          color = NexusBlueContainer,
          border = BorderStroke(1.dp, ForgeGold.copy(alpha = 0.45f)),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("server_selector_button")
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenServerPicker),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Public,
              contentDescription = "Servidor selecionado",
              tint = NexusBlue,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = selectedServer.displayName,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowDown,
              contentDescription = "Trocar servidor",
              tint = ForgeGold,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(
            Brush.horizontalGradient(
              listOf(
                Color.Transparent,
                NexusBlue.copy(alpha = 0.55f),
                ForgeGold.copy(alpha = 0.7f),
                NexusBlue.copy(alpha = 0.55f),
                Color.Transparent,
              )
            )
          )
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerSelectorBottomSheet(
  selectedServer: AlbionServer,
  onSelectServer: (AlbionServer) -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Selecionar Servidor",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "Os preços e cálculos são buscados diretamente no endpoint regional oficial do Albion Online Data Project.",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
      Spacer(modifier = Modifier.height(4.dp))
      AlbionServer.entries.forEach { server ->
        val isSelected = server == selectedServer
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (isSelected) NexusBlueContainer else RoyalSteel,
          border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) ForgeGold else SubtleBorder,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("server_option_${server.id.lowercase()}")
            .clip(RoundedCornerShape(14.dp))
            .clickable {
              onSelectServer(server)
              onDismiss()
            },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = server.displayName,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = ForgeGoldContainer,
                ) {
                  Text(
                    text = server.regionTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeGold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = server.baseUrl.removePrefix("https://").removeSuffix("/"),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
            }
            if (isSelected) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Servidor ativo",
                tint = ForgeGold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun AlbionItemIcon(
  fullItemId: String,
  contentDescription: String,
  quality: Int = 1,
  size: Dp = 52.dp,
  tierHint: Int? = null,
) {
  val tier = tierHint ?: Regex("^T(\\d)_").find(fullItemId)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 4
  val tierColor = when (tier) {
    3 -> Tier3Color
    4 -> Tier4Color
    5 -> Tier5Color
    6 -> Tier6Color
    7 -> Tier7Color
    8 -> Tier8Color
    else -> ForgeGold
  }
  val enchant = fullItemId.substringAfter("@", "0").toIntOrNull() ?: 0
  val borderColor = when (enchant) {
    1 -> ProfitEmerald
    2 -> ArcaneCyan
    3 -> Color(0xFFA855F7)
    else -> tierColor.copy(alpha = 0.5f)
  }

  Box(
    modifier = Modifier
      .size(size)
      .clip(RoundedCornerShape(12.dp))
      .background(RoyalSteel)
      .border(1.5.dp, borderColor, RoundedCornerShape(12.dp)),
    contentAlignment = Alignment.Center,
  ) {
    SubcomposeAsyncImage(
      model = ImageRequest.Builder(LocalContext.current)
        .data(AlbionCatalog.renderIconUrl(fullItemId, quality))
        .crossfade(true)
        .build(),
      contentDescription = contentDescription,
      contentScale = ContentScale.Fit,
      modifier = Modifier
        .size(size - 6.dp)
        .padding(2.dp),
      loading = {
        Icon(
          imageVector = Icons.Rounded.Inventory2,
          contentDescription = null,
          tint = tierColor.copy(alpha = 0.55f),
          modifier = Modifier.size(size * 0.45f),
        )
      },
      error = {
        Icon(
          imageVector = Icons.Rounded.Inventory2,
          contentDescription = null,
          tint = tierColor,
          modifier = Modifier.size(size * 0.48f),
        )
      },
    )
    Box(
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(3.dp)
        .clip(RoundedCornerShape(4.dp))
        .background(Color(0xCC090D16))
        .padding(horizontal = 4.dp, vertical = 1.dp),
    ) {
      Text(
        text = if (enchant > 0) "T$tier.$enchant" else "T$tier",
        style = MaterialTheme.typography.labelSmall,
        color = tierColor,
      )
    }
  }
}

@Composable
fun FreshnessBadge(
  freshness: DataFreshness,
  ageMinutes: Long?,
  modifier: Modifier = Modifier,
) {
  val (bg, fg, label) = when (freshness) {
    DataFreshness.FRESH -> Triple(
      ProfitEmeraldContainer,
      ProfitEmerald,
      SilverFormatter.formatAgeMinutes(ageMinutes),
    )
    DataFreshness.RECENT -> Triple(
      NexusBlueContainer,
      ArcaneCyan,
      SilverFormatter.formatAgeMinutes(ageMinutes),
    )
    DataFreshness.STALE -> Triple(
      WarningAmberContainer,
      WarningAmber,
      "Dados antigos • ${SilverFormatter.formatAgeMinutes(ageMinutes)}",
    )
    DataFreshness.UNAVAILABLE -> Triple(
      RoyalSteel,
      TextMuted,
      "Sem informações",
    )
  }

  Surface(
    shape = RoundedCornerShape(6.dp),
    color = bg,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(fg),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun CityBadge(
  city: AlbionCity,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = city.accentColor.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, city.accentColor.copy(alpha = 0.45f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(7.dp)
          .clip(CircleShape)
          .background(city.accentColor),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = if (compact) city.shortCode else city.displayName,
        style = MaterialTheme.typography.labelMedium,
        color = city.accentColor,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
fun MonoPriceText(
  amount: Long?,
  color: Color = MaterialTheme.colorScheme.onSurface,
  suffix: String = "",
  unavailableText: String = "Indisponível",
) {
  if (amount == null || amount <= 0L) {
    Text(
      text = unavailableText,
      style = MaterialTheme.typography.bodyMedium,
      color = TextMuted,
    )
  } else {
    Text(
      text = "${SilverFormatter.formatSilver(amount)}$suffix",
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      style = MaterialTheme.typography.titleSmall,
      color = color,
    )
  }
}

@Composable
fun ErrorBannerCard(
  messagePt: String,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = LossCrimsonContainer),
    border = BorderStroke(1.dp, LossCrimson.copy(alpha = 0.5f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.CloudOff,
          contentDescription = "Erro de conexão",
          tint = LossCrimson,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = messagePt,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
      }
      Button(
        onClick = onRetry,
        colors = ButtonDefaults.buttonColors(containerColor = NexusBlue),
        modifier = Modifier.testTag("retry_api_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Tentar novamente")
      }
    }
  }
}

@Composable
fun StaleOrCacheBanner(
  text: String,
  isWarning: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val bg = if (isWarning) WarningAmberContainer else NexusBlueContainer
  val fg = if (isWarning) WarningAmber else ArcaneCyan
  val icon = if (isWarning) Icons.Rounded.WarningAmber else Icons.Rounded.Schedule
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = fg,
      )
    }
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  titlePt: String,
  subtitlePt: String,
  actionLabelPt: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = RoyalSteel),
    border = BorderStroke(1.dp, SubtleBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .background(NexusBlueContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = ForgeGold,
          modifier = Modifier.size(28.dp),
        )
      }
      Text(
        text = titlePt,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitlePt,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
      if (actionLabelPt != null && onAction != null) {
        Spacer(modifier = Modifier.height(4.dp))
        Button(
          onClick = onAction,
          colors = ButtonDefaults.buttonColors(containerColor = NexusBlue),
        ) {
          Text(actionLabelPt)
        }
      }
    }
  }
}
