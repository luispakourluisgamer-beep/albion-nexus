package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.ForgeGold
import com.example.ui.theme.ForgeGoldBright
import com.example.ui.theme.ForgeGoldContainer
import com.example.ui.theme.NexusBlue
import com.example.ui.theme.NexusBlueBright
import com.example.ui.theme.NexusBlueContainer
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.RoyalSteel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Original forged medieval-arcane crest emblem for ALBION NEXUS.
 * Combines an octagonal obsidian shield, beveled golden trim, sapphire runic diamond,
 * and crossed forge-compass blades without copying any official game artwork.
 */
@Composable
fun NexusCrestEmblem(
  size: Dp,
  modifier: Modifier = Modifier,
  animateGlow: Boolean = false,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "crest_glow")
  val runeRotation by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 18000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "rune_rotation",
  )

  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = minOf(w, h) * 0.46f

    // Subtle radial arcane aura
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          NexusBlue.copy(alpha = 0.28f),
          ForgeGold.copy(alpha = 0.08f),
          Color.Transparent,
        ),
        center = Offset(cx, cy),
        radius = r * 1.25f,
      ),
      radius = r * 1.25f,
      center = Offset(cx, cy),
    )

    if (animateGlow) {
      rotate(degrees = runeRotation, pivot = Offset(cx, cy)) {
        drawCircle(
          color = ForgeGold.copy(alpha = 0.22f),
          radius = r * 1.06f,
          center = Offset(cx, cy),
          style = Stroke(width = w * 0.014f),
        )
        for (angle in 0 until 360 step 45) {
          rotate(degrees = angle.toFloat(), pivot = Offset(cx, cy)) {
            drawLine(
              color = ArcaneCyan.copy(alpha = 0.45f),
              start = Offset(cx, cy - r * 1.02f),
              end = Offset(cx, cy - r * 1.12f),
              strokeWidth = w * 0.018f,
              cap = StrokeCap.Round,
            )
          }
        }
      }
    }

    // Outer forged octagonal shield
    val shield = Path().apply {
      moveTo(cx, cy - r)
      lineTo(cx + r * 0.72f, cy - r * 0.62f)
      lineTo(cx + r * 0.88f, cy + r * 0.06f)
      lineTo(cx + r * 0.54f, cy + r * 0.72f)
      lineTo(cx, cy + r)
      lineTo(cx - r * 0.54f, cy + r * 0.72f)
      lineTo(cx - r * 0.88f, cy + r * 0.06f)
      lineTo(cx - r * 0.72f, cy - r * 0.62f)
      close()
    }

    drawPath(
      path = shield,
      brush = Brush.linearGradient(
        colors = listOf(RoyalSteel, ObsidianAbyss, NexusBlueContainer),
        start = Offset(0f, 0f),
        end = Offset(w, h),
      ),
    )
    drawPath(
      path = shield,
      brush = Brush.linearGradient(
        colors = listOf(ForgeGoldBright, ForgeGold, Color(0xFF9A6717)),
        start = Offset(0f, 0f),
        end = Offset(w, h),
      ),
      style = Stroke(width = w * 0.045f, join = StrokeJoin.Round),
    )

    // Crossed forge compass lines
    val barW = w * 0.032f
    drawLine(
      color = ForgeGold.copy(alpha = 0.65f),
      start = Offset(cx - r * 0.56f, cy),
      end = Offset(cx + r * 0.56f, cy),
      strokeWidth = barW,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = ForgeGold.copy(alpha = 0.65f),
      start = Offset(cx, cy - r * 0.68f),
      end = Offset(cx, cy + r * 0.68f),
      strokeWidth = barW,
      cap = StrokeCap.Round,
    )

    // Sapphire Nexus inner diamond
    val innerDiamond = Path().apply {
      moveTo(cx, cy - r * 0.56f)
      lineTo(cx + r * 0.44f, cy)
      lineTo(cx, cy + r * 0.56f)
      lineTo(cx - r * 0.44f, cy)
      close()
    }
    drawPath(
      path = innerDiamond,
      brush = Brush.linearGradient(
        colors = listOf(ArcaneCyan, NexusBlue, NexusBlueContainer),
        start = Offset(cx, cy - r * 0.5f),
        end = Offset(cx, cy + r * 0.5f),
      ),
    )
    drawPath(
      path = innerDiamond,
      color = ForgeGoldBright,
      style = Stroke(width = w * 0.028f, join = StrokeJoin.Miter),
    )

    // Central golden forge core
    val core = Path().apply {
      moveTo(cx, cy - r * 0.22f)
      lineTo(cx + r * 0.18f, cy)
      lineTo(cx, cy + r * 0.22f)
      lineTo(cx - r * 0.18f, cy)
      close()
    }
    drawPath(path = core, color = ForgeGoldBright)
  }
}

@Composable
fun AlbionNexusWordmark(
  fontSize: TextUnit = 16.sp,
  letterSpacing: TextUnit = 1.4.sp,
  modifier: Modifier = Modifier,
) {
  val styled = remember(fontSize, letterSpacing) {
    buildAnnotatedString {
      withStyle(
        SpanStyle(
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
        )
      ) {
        append("ALBION ")
      }
      withStyle(
        SpanStyle(
          color = ForgeGoldBright,
          fontWeight = FontWeight.Bold,
        )
      ) {
        append("NEXUS")
      }
    }
  }

  Text(
    text = styled,
    fontFamily = CinzelFontFamily,
    fontSize = fontSize,
    letterSpacing = letterSpacing,
    modifier = modifier,
  )
}

@Composable
fun MedievalDivider(
  modifier: Modifier = Modifier,
  widthFraction: Float = 0.55f,
) {
  Row(
    modifier = modifier.fillMaxWidth(widthFraction),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier
        .weight(1f)
        .height(1.dp)
        .background(
          Brush.horizontalGradient(
            listOf(Color.Transparent, ForgeGold.copy(alpha = 0.75f))
          )
        )
    )
    Box(
      modifier = Modifier
        .padding(horizontal = 8.dp)
        .size(7.dp)
        .drawBehind {
          val p = Path().apply {
            moveTo(size.width / 2f, 0f)
            lineTo(size.width, size.height / 2f)
            lineTo(size.width / 2f, size.height)
            lineTo(0f, size.height / 2f)
            close()
          }
          drawPath(p, color = ForgeGoldBright)
        }
    )
    Box(
      modifier = Modifier
        .weight(1f)
        .height(1.dp)
        .background(
          Brush.horizontalGradient(
            listOf(ForgeGold.copy(alpha = 0.75f), Color.Transparent)
          )
        )
    )
  }
}

/**
 * Subtle forged corner brackets inspired by medieval brass ledger plates.
 */
fun Modifier.medievalCornerAccents(
  cornerColor: Color = ForgeGold.copy(alpha = 0.5f),
  bracketLengthDp: Float = 12f,
): Modifier = this.drawBehind {
  val len = bracketLengthDp.dp.toPx()
  val stroke = 1.4.dp.toPx()
  val pad = 1.dp.toPx()

  // Top-left
  drawLine(cornerColor, Offset(pad, pad), Offset(pad + len, pad), strokeWidth = stroke)
  drawLine(cornerColor, Offset(pad, pad), Offset(pad, pad + len), strokeWidth = stroke)

  // Top-right
  drawLine(cornerColor, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), strokeWidth = stroke)
  drawLine(cornerColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), strokeWidth = stroke)

  // Bottom-left
  drawLine(cornerColor, Offset(pad, size.height - pad), Offset(pad + len, size.height - pad), strokeWidth = stroke)
  drawLine(cornerColor, Offset(pad, size.height - pad), Offset(pad, size.height - pad - len), strokeWidth = stroke)

  // Bottom-right
  drawLine(cornerColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), strokeWidth = stroke)
  drawLine(cornerColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), strokeWidth = stroke)
}

@Composable
fun AlbionSplashOverlay(
  visible: Boolean,
  onDismiss: () -> Unit,
) {
  var revealStarted by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    revealStarted = true
    delay(1550L)
    onDismiss()
  }

  val emblemScale by animateFloatAsState(
    targetValue = if (revealStarted) 1f else 0.72f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow,
    ),
    label = "splash_emblem_scale",
  )

  val contentAlpha by animateFloatAsState(
    targetValue = if (revealStarted) 1f else 0f,
    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
    label = "splash_alpha",
  )

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(150)),
    exit = fadeOut(tween(420)) + scaleOut(targetScale = 1.04f, animationSpec = tween(420)),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(ObsidianAbyss)
        .testTag("albion_splash_screen")
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_nexus_banner),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxSize()
          .alpha(0.32f),
      )

      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.radialGradient(
              colors = listOf(
                NexusBlueContainer.copy(alpha = 0.55f),
                ObsidianAbyss.copy(alpha = 0.90f),
                ObsidianAbyss,
              ),
              radius = 950f,
            )
          )
      )

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
          .padding(horizontal = 32.dp)
          .alpha(contentAlpha),
      ) {
        NexusCrestEmblem(
          size = 112.dp,
          animateGlow = true,
          modifier = Modifier.scale(emblemScale),
        )

        Spacer(modifier = Modifier.height(22.dp))

        AlbionNexusWordmark(
          fontSize = 30.sp,
          letterSpacing = 3.sp,
        )

        Spacer(modifier = Modifier.height(10.dp))

        MedievalDivider(widthFraction = 0.68f)

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = "CRÔNICAS DE MERCADO & FORJA",
          fontFamily = CinzelFontFamily,
          fontSize = 12.sp,
          letterSpacing = 1.8.sp,
          color = TextSecondary,
        )

        Spacer(modifier = Modifier.height(34.dp))

        LinearProgressIndicator(
          color = ForgeGoldBright,
          trackColor = ForgeGoldContainer,
          modifier = Modifier
            .width(160.dp)
            .height(3.dp)
            .clip(RoundedCornerShape(2.dp)),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "Sincronizando mercados reais...",
          style = MaterialTheme.typography.bodySmall,
          color = NexusBlueBright,
        )
      }
    }
  }
}
