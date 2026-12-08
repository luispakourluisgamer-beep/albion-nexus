package com.example.domain.model

enum class AlbionServer(
  val id: String,
  val displayName: String,
  val regionTag: String,
  val baseUrl: String,
) {
  AMERICAS(
    id = "AMERICAS",
    displayName = "Americas",
    regionTag = "US / SA",
    baseUrl = "https://west.albion-online-data.com/",
  ),
  EUROPE(
    id = "EUROPE",
    displayName = "Europe",
    regionTag = "EU",
    baseUrl = "https://europe.albion-online-data.com/",
  ),
  ASIA(
    id = "ASIA",
    displayName = "Asia",
    regionTag = "SEA",
    baseUrl = "https://east.albion-online-data.com/",
  );

  companion object {
    fun fromId(id: String?): AlbionServer =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AMERICAS
  }
}
