package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.model.PriceHistoryPoint
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.ForgeGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusBlue
import com.example.ui.theme.RoyalSteel
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextSecondary
import com.example.ui.util.SilverFormatter

@Composable
fun PriceHistoryChartCard(
  points: List<PriceHistoryPoint>,
  modifier: Modifier = Modifier,
) {
  if (points.size < 2) return
  val minPrice = points.minOf { it.avgPrice }
  val maxPrice = points.maxOf { it.avgPrice }
  val latestPrice = points.last().avgPrice

  Card(
    colors = CardDefaults.cardColors(containerColor = RoyalSteel),
    border = BorderStroke(1.dp, SubtleBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Histórico Médio (Últimas 24h)",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${SilverFormatter.formatCompactSilver(latestPrice)} prata",
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.labelLarge,
          color = ForgeGold,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(92.dp),
      ) {
        val w = size.width
        val h = size.height
        val range = (maxPrice - minPrice).coerceAtLeast(1L).toFloat()
        val padY = 8f
        val usableH = h - padY * 2f

        val coords = points.mapIndexed { idx, pt ->
          val x = if (points.size == 1) w / 2f else (idx.toFloat() / (points.size - 1)) * w
          val norm = (pt.avgPrice - minPrice).toFloat() / range
          val y = h - padY - (norm * usableH)
          Offset(x, y)
        }

        val fillPath = Path().apply {
          moveTo(coords.first().x, h)
          coords.forEach { lineTo(it.x, it.y) }
          lineTo(coords.last().x, h)
          close()
        }
        drawPath(
          path = fillPath,
          brush = Brush.verticalGradient(
            listOf(NexusBlue.copy(alpha = 0.35f), Color.Transparent)
          ),
        )

        val linePath = Path().apply {
          moveTo(coords.first().x, coords.first().y)
          coords.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(
          path = linePath,
          color = ArcaneCyan,
          style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        coords.lastOrNull()?.let { lastPt ->
          drawCircle(color = ForgeGold, radius = 6f, center = lastPt)
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Mín: ${SilverFormatter.formatSilver(minPrice)}",
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
        Text(
          text = "Máx: ${SilverFormatter.formatSilver(maxPrice)}",
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
      }
    }
  }
}
