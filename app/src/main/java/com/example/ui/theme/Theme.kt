package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AlbionDarkColorScheme = darkColorScheme(
  primary = NexusBlue,
  onPrimary = Color.White,
  primaryContainer = NexusBlueContainer,
  onPrimaryContainer = OnNexusBlueContainer,
  secondary = ForgeGold,
  onSecondary = Color(0xFF1A1200),
  secondaryContainer = ForgeGoldContainer,
  onSecondaryContainer = OnForgeGoldContainer,
  tertiary = ArcaneCyan,
  onTertiary = Color(0xFF041E26),
  tertiaryContainer = ArcaneCyanContainer,
  onTertiaryContainer = Color(0xFFCFFAFE),
  background = ObsidianAbyss,
  onBackground = TextPrimary,
  surface = SlateVault,
  onSurface = TextPrimary,
  surfaceVariant = RoyalSteel,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = ObsidianAbyss,
  surfaceContainerLow = SlateVault,
  surfaceContainer = RoyalSteel,
  surfaceContainerHigh = RoyalSteelElevated,
  surfaceContainerHighest = Color(0xFF283752),
  outline = SubtleBorder,
  outlineVariant = Color(0xFF1F2B42),
  error = LossCrimson,
  onError = Color.White,
  errorContainer = LossCrimsonContainer,
  onErrorContainer = Color(0xFFFEE2E2),
)

val AlbionShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun AlbionNexusTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = AlbionDarkColorScheme,
    typography = AlbionTypography,
    shapes = AlbionShapes,
    content = content,
  )
}
