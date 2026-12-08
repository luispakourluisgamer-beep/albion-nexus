package com.example.domain.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CityBridgewatch
import com.example.ui.theme.CityCaerleon
import com.example.ui.theme.CityFortSterling
import com.example.ui.theme.CityLymhurst
import com.example.ui.theme.CityMartlock
import com.example.ui.theme.CityThetford

enum class AlbionCity(
  val apiName: String,
  val displayName: String,
  val shortCode: String,
  val accentColor: Color,
  val craftBonusPt: String,
) {
  BRIDGEWATCH(
    apiName = "Bridgewatch",
    displayName = "Bridgewatch",
    shortCode = "BW",
    accentColor = CityBridgewatch,
    craftBonusPt = "Pedra, Bestas, Adagas, Maldição",
  ),
  MARTLOCK(
    apiName = "Martlock",
    displayName = "Martlock",
    shortCode = "ML",
    accentColor = CityMartlock,
    craftBonusPt = "Couro, Machados, Cajados Gelo/Natureza",
  ),
  THETFORD(
    apiName = "Thetford",
    displayName = "Thetford",
    shortCode = "TF",
    accentColor = CityThetford,
    craftBonusPt = "Minério, Maças, Cajados de Fogo",
  ),
  FORT_STERLING(
    apiName = "Fort Sterling",
    displayName = "Fort Sterling",
    shortCode = "FS",
    accentColor = CityFortSterling,
    craftBonusPt = "Madeira, Martelos, Lanças, Sagrado",
  ),
  LYMHURST(
    apiName = "Lymhurst",
    displayName = "Lymhurst",
    shortCode = "LH",
    accentColor = CityLymhurst,
    craftBonusPt = "Fibra, Espadas, Arcos, Cajados Arcanos",
  ),
  CAERLEON(
    apiName = "Caerleon",
    displayName = "Caerleon",
    shortCode = "CL",
    accentColor = CityCaerleon,
    craftBonusPt = "Alimentos, Poções, Ferramentas",
  );

  companion object {
    val allApiLocationsParam: String = entries.joinToString(",") { it.apiName }

    fun fromApiName(name: String): AlbionCity? =
      entries.firstOrNull { it.apiName.equals(name, ignoreCase = true) }
  }
}
