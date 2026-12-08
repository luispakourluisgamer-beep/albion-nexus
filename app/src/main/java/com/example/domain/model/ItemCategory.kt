package com.example.domain.model

enum class ItemCategory(
  val id: String,
  val labelPt: String,
) {
  WEAPONS("WEAPONS", "Armas"),
  ARMORS("ARMORS", "Armaduras"),
  RESOURCES("RESOURCES", "Recursos"),
  CONSUMABLES("CONSUMABLES", "Consumíveis"),
}

data class RecipeIngredient(
  val materialBaseId: String,
  val quantity: Int,
  val usesSameTier: Boolean = true,
  val fixedTier: Int? = null,
  val isArtifact: Boolean = false,
)

data class CraftingRecipe(
  val ingredients: List<RecipeIngredient>,
  val outputQuantity: Int = 1,
  val nutritionPerCraft: Int = 144,
  val bonusCity: AlbionCity? = null,
)

data class AlbionItem(
  val baseId: String,
  val namePt: String,
  val category: ItemCategory,
  val subCategoryPt: String,
  val defaultTier: Int = 4,
  val minTier: Int = 4,
  val maxTier: Int = 8,
  val supportsEnchantment: Boolean = true,
  val supportsQuality: Boolean = true,
  val craftingRecipe: CraftingRecipe? = null,
) {
  fun buildFullId(tier: Int = defaultTier, enchantment: Int = 0): String {
    val safeTier = tier.coerceIn(minTier, maxTier)
    val baseWithTier = if (baseId.matches(Regex("^T\\d_.*"))) {
      "T${safeTier}_${baseId.substring(3)}"
    } else {
      baseId
    }
    return if (supportsEnchantment && enchantment in 1..3) {
      if (category == ItemCategory.RESOURCES) {
        "${baseWithTier}_LEVEL${enchantment}@${enchantment}"
      } else {
        "${baseWithTier}@${enchantment}"
      }
    } else {
      baseWithTier
    }
  }
}
