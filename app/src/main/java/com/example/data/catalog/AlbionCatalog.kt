package com.example.data.catalog

import com.example.domain.model.AlbionCity
import com.example.domain.model.AlbionItem
import com.example.domain.model.CraftingRecipe
import com.example.domain.model.ItemCategory
import com.example.domain.model.RecipeIngredient

object AlbionCatalog {

  val tierNamesPt: Map<Int, String> = mapOf(
    2 to "Iniciante (T2)",
    3 to "Novato (T3)",
    4 to "Adepto (T4)",
    5 to "Perito (T5)",
    6 to "Mestre (T6)",
    7 to "Grão-Mestre (T7)",
    8 to "Ancião (T8)",
  )

  val tierShortNamesPt: Map<Int, String> = mapOf(
    2 to "do Iniciante",
    3 to "do Novato",
    4 to "do Adepto",
    5 to "do Perito",
    6 to "do Mestre",
    7 to "do Grão-Mestre",
    8 to "do Ancião",
  )

  val qualityNamesPt: Map<Int, String> = mapOf(
    1 to "Normal",
    2 to "Bom",
    3 to "Excepcional",
    4 to "Excelente",
    5 to "Obra-Prima",
  )

  val items: List<AlbionItem> = listOf(
    // ========================
    // ARMAS (WEAPONS)
    // ========================
    AlbionItem(
      baseId = "T4_MAIN_SWORD",
      namePt = "Espada Larga",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Espadas",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_METALBAR", 16),
          RecipeIngredient("T4_LEATHER", 8),
        ),
        bonusCity = AlbionCity.LYMHURST,
      ),
    ),
    AlbionItem(
      baseId = "T4_2H_CLAYMORE",
      namePt = "Montante",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Espadas",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_METALBAR", 20),
          RecipeIngredient("T4_LEATHER", 12),
        ),
        bonusCity = AlbionCity.LYMHURST,
      ),
    ),
    AlbionItem(
      baseId = "T4_2H_DUALSWORD",
      namePt = "Espadas Duplas",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Espadas",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_METALBAR", 20),
          RecipeIngredient("T4_LEATHER", 12),
        ),
        bonusCity = AlbionCity.LYMHURST,
      ),
    ),
    AlbionItem(
      baseId = "T4_MAIN_AXE",
      namePt = "Machado de Guerra",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Machados",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_METALBAR", 16),
          RecipeIngredient("T4_PLANKS", 8),
        ),
        bonusCity = AlbionCity.MARTLOCK,
      ),
    ),
    AlbionItem(
      baseId = "T4_2H_AXE",
      namePt = "Machadão",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Machados",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_METALBAR", 20),
          RecipeIngredient("T4_PLANKS", 12),
        ),
        bonusCity = AlbionCity.MARTLOCK,
      ),
    ),
    AlbionItem(
      baseId = "T4_2H_HALBERD",
      namePt = "Alabarda",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Machados",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 20),
          RecipeIngredient("T4_METALBAR", 12),
        ),
        bonusCity = AlbionCity.MARTLOCK,
      ),
    ),
    AlbionItem(
      baseId = "T4_2H_BOW",
      namePt = "Arco",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Arcos",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 32),
        ),
        bonusCity = AlbionCity.LYMHURST,
      ),
    ),
    AlbionItem(
      baseId = "T4_2H_WARBOW",
      namePt = "Arco de Guerra",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Arcos",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 32),
        ),
        bonusCity = AlbionCity.LYMHURST,
      ),
    ),
    AlbionItem(
      baseId = "T4_2H_LONGBOW",
      namePt = "Arco Longo",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Arcos",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 32),
        ),
        bonusCity = AlbionCity.LYMHURST,
      ),
    ),
    AlbionItem(
      baseId = "T4_MAIN_1HCROSSBOW",
      namePt = "Besta Leve",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Bestas",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 16),
          RecipeIngredient("T4_METALBAR", 8),
        ),
        bonusCity = AlbionCity.BRIDGEWATCH,
      ),
    ),
    AlbionItem(
      baseId = "T4_2H_CROSSBOW",
      namePt = "Besta Pesada",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Bestas",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 20),
          RecipeIngredient("T4_METALBAR", 12),
        ),
        bonusCity = AlbionCity.BRIDGEWATCH,
      ),
    ),
    AlbionItem(
      baseId = "T4_MAIN_DAGGER",
      namePt = "Adaga",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Adagas",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_LEATHER", 12),
          RecipeIngredient("T4_METALBAR", 12),
        ),
        bonusCity = AlbionCity.BRIDGEWATCH,
      ),
    ),
    AlbionItem(
      baseId = "T4_2H_DAGGERPAIR",
      namePt = "Adagas Duplas",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Adagas",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_LEATHER", 16),
          RecipeIngredient("T4_METALBAR", 16),
        ),
        bonusCity = AlbionCity.BRIDGEWATCH,
      ),
    ),
    AlbionItem(
      baseId = "T4_MAIN_SPEAR",
      namePt = "Lança",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Lanças",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 16),
          RecipeIngredient("T4_METALBAR", 8),
        ),
        bonusCity = AlbionCity.FORT_STERLING,
      ),
    ),
    AlbionItem(
      baseId = "T4_2H_HAMMER",
      namePt = "Martelo Pesado",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Martelos",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_METALBAR", 20),
          RecipeIngredient("T4_CLOTH", 12),
        ),
        bonusCity = AlbionCity.FORT_STERLING,
      ),
    ),
    AlbionItem(
      baseId = "T4_MAIN_FIRESTAFF",
      namePt = "Cajado de Fogo",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Cajados Mágicos",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 16),
          RecipeIngredient("T4_METALBAR", 8),
        ),
        bonusCity = AlbionCity.THETFORD,
      ),
    ),
    AlbionItem(
      baseId = "T4_MAIN_FROSTSTAFF",
      namePt = "Cajado de Gelo",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Cajados Mágicos",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 16),
          RecipeIngredient("T4_METALBAR", 8),
        ),
        bonusCity = AlbionCity.MARTLOCK,
      ),
    ),
    AlbionItem(
      baseId = "T4_MAIN_HOLYSTAFF",
      namePt = "Cajado Sagrado",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Cajados de Cura",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 16),
          RecipeIngredient("T4_CLOTH", 8),
        ),
        bonusCity = AlbionCity.FORT_STERLING,
      ),
    ),
    AlbionItem(
      baseId = "T4_MAIN_NATURESTAFF",
      namePt = "Cajado da Natureza",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Cajados de Cura",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 16),
          RecipeIngredient("T4_CLOTH", 8),
        ),
        bonusCity = AlbionCity.MARTLOCK,
      ),
    ),
    AlbionItem(
      baseId = "T4_MAIN_CURSEDSTAFF",
      namePt = "Cajado Amaldiçoado",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Cajados Mágicos",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 16),
          RecipeIngredient("T4_METALBAR", 8),
        ),
        bonusCity = AlbionCity.BRIDGEWATCH,
      ),
    ),
    AlbionItem(
      baseId = "T4_MAIN_ARCANESTAFF",
      namePt = "Cajado Arcano",
      category = ItemCategory.WEAPONS,
      subCategoryPt = "Cajados Mágicos",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 16),
          RecipeIngredient("T4_METALBAR", 8),
        ),
        bonusCity = AlbionCity.LYMHURST,
      ),
    ),

    // ========================
    // ARMADURAS & ACESSÓRIOS (ARMORS)
    // ========================
    AlbionItem(
      baseId = "T4_BAG",
      namePt = "Bolsa",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Bolsas e Capas",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_CLOTH", 8),
          RecipeIngredient("T4_LEATHER", 8),
        ),
      ),
    ),
    AlbionItem(
      baseId = "T4_CAPE",
      namePt = "Capa",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Bolsas e Capas",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_CLOTH", 4),
          RecipeIngredient("T4_LEATHER", 4),
        ),
      ),
    ),
    AlbionItem(
      baseId = "T4_OFF_SHIELD",
      namePt = "Escudo",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Mão Secundária",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 4),
          RecipeIngredient("T4_METALBAR", 4),
        ),
      ),
    ),
    AlbionItem(
      baseId = "T4_OFF_TORCH",
      namePt = "Tocha",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Mão Secundária",
      craftingRecipe = CraftingRecipe(
        ingredients = listOf(
          RecipeIngredient("T4_PLANKS", 4),
          RecipeIngredient("T4_CLOTH", 4),
        ),
      ),
    ),
    AlbionItem(
      baseId = "T4_HEAD_PLATE_SET1",
      namePt = "Elmo de Soldado",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Placa",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_METALBAR", 8))),
    ),
    AlbionItem(
      baseId = "T4_ARMOR_PLATE_SET1",
      namePt = "Armadura de Soldado",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Placa",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_METALBAR", 16))),
    ),
    AlbionItem(
      baseId = "T4_SHOES_PLATE_SET1",
      namePt = "Botas de Soldado",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Placa",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_METALBAR", 8))),
    ),
    AlbionItem(
      baseId = "T4_ARMOR_PLATE_SET3",
      namePt = "Armadura de Guardião",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Placa",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_METALBAR", 16))),
    ),
    AlbionItem(
      baseId = "T4_HEAD_LEATHER_SET1",
      namePt = "Capuz de Mercenário",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Couro",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_LEATHER", 8))),
    ),
    AlbionItem(
      baseId = "T4_ARMOR_LEATHER_SET1",
      namePt = "Casaco de Mercenário",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Couro",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_LEATHER", 16))),
    ),
    AlbionItem(
      baseId = "T4_HEAD_LEATHER_SET2",
      namePt = "Capuz de Caçador",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Couro",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_LEATHER", 8))),
    ),
    AlbionItem(
      baseId = "T4_ARMOR_LEATHER_SET2",
      namePt = "Casaco de Caçador",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Couro",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_LEATHER", 16))),
    ),
    AlbionItem(
      baseId = "T4_SHOES_LEATHER_SET2",
      namePt = "Sapatos de Caçador",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Couro",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_LEATHER", 8))),
    ),
    AlbionItem(
      baseId = "T4_ARMOR_LEATHER_SET3",
      namePt = "Casaco de Assassino",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Couro",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_LEATHER", 16))),
    ),
    AlbionItem(
      baseId = "T4_HEAD_CLOTH_SET1",
      namePt = "Capote de Erudito",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Tecido",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_CLOTH", 8))),
    ),
    AlbionItem(
      baseId = "T4_ARMOR_CLOTH_SET2",
      namePt = "Robe de Clérigo",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Tecido",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_CLOTH", 16))),
    ),
    AlbionItem(
      baseId = "T4_SHOES_CLOTH_SET2",
      namePt = "Sandálias de Clérigo",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Tecido",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_CLOTH", 8))),
    ),
    AlbionItem(
      baseId = "T4_ARMOR_CLOTH_SET3",
      namePt = "Robe de Mago",
      category = ItemCategory.ARMORS,
      subCategoryPt = "Tecido",
      craftingRecipe = CraftingRecipe(listOf(RecipeIngredient("T4_CLOTH", 16))),
    ),

    // ========================
    // RECURSOS (RESOURCES)
    // ========================
    AlbionItem(
      baseId = "T4_ORE",
      namePt = "Minério",
      category = ItemCategory.RESOURCES,
      subCategoryPt = "Bruto",
      minTier = 3,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T4_METALBAR",
      namePt = "Barra de Metal",
      category = ItemCategory.RESOURCES,
      subCategoryPt = "Refinado",
      minTier = 3,
      supportsQuality = false,
      craftingRecipe = refiningRecipe(rawBaseId = "T4_ORE", refinedBaseId = "T4_METALBAR", bonusCity = AlbionCity.THETFORD),
    ),
    AlbionItem(
      baseId = "T4_WOOD",
      namePt = "Tronco",
      category = ItemCategory.RESOURCES,
      subCategoryPt = "Bruto",
      minTier = 3,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T4_PLANKS",
      namePt = "Tábuas",
      category = ItemCategory.RESOURCES,
      subCategoryPt = "Refinado",
      minTier = 3,
      supportsQuality = false,
      craftingRecipe = refiningRecipe(rawBaseId = "T4_WOOD", refinedBaseId = "T4_PLANKS", bonusCity = AlbionCity.FORT_STERLING),
    ),
    AlbionItem(
      baseId = "T4_FIBER",
      namePt = "Fibra",
      category = ItemCategory.RESOURCES,
      subCategoryPt = "Bruto",
      minTier = 3,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T4_CLOTH",
      namePt = "Tecido",
      category = ItemCategory.RESOURCES,
      subCategoryPt = "Refinado",
      minTier = 3,
      supportsQuality = false,
      craftingRecipe = refiningRecipe(rawBaseId = "T4_FIBER", refinedBaseId = "T4_CLOTH", bonusCity = AlbionCity.LYMHURST),
    ),
    AlbionItem(
      baseId = "T4_HIDE",
      namePt = "Pelego",
      category = ItemCategory.RESOURCES,
      subCategoryPt = "Bruto",
      minTier = 3,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T4_LEATHER",
      namePt = "Couro",
      category = ItemCategory.RESOURCES,
      subCategoryPt = "Refinado",
      minTier = 3,
      supportsQuality = false,
      craftingRecipe = refiningRecipe(rawBaseId = "T4_HIDE", refinedBaseId = "T4_LEATHER", bonusCity = AlbionCity.MARTLOCK),
    ),
    AlbionItem(
      baseId = "T4_ROCK",
      namePt = "Pedra",
      category = ItemCategory.RESOURCES,
      subCategoryPt = "Bruto",
      minTier = 3,
      supportsEnchantment = false,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T4_STONEBLOCK",
      namePt = "Bloco de Pedra",
      category = ItemCategory.RESOURCES,
      subCategoryPt = "Refinado",
      minTier = 3,
      supportsEnchantment = false,
      supportsQuality = false,
      craftingRecipe = refiningRecipe(rawBaseId = "T4_ROCK", refinedBaseId = "T4_STONEBLOCK", bonusCity = AlbionCity.BRIDGEWATCH),
    ),

    // ========================
    // CONSUMÍVEIS (CONSUMABLES)
    // ========================
    AlbionItem(
      baseId = "T6_POTION_HEAL",
      namePt = "Poção de Cura Maior",
      category = ItemCategory.CONSUMABLES,
      subCategoryPt = "Poções",
      defaultTier = 6,
      minTier = 6,
      maxTier = 6,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T4_POTION_HEAL",
      namePt = "Poção de Cura",
      category = ItemCategory.CONSUMABLES,
      subCategoryPt = "Poções",
      defaultTier = 4,
      minTier = 4,
      maxTier = 4,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T6_POTION_ENERGY",
      namePt = "Poção de Energia Maior",
      category = ItemCategory.CONSUMABLES,
      subCategoryPt = "Poções",
      defaultTier = 6,
      minTier = 6,
      maxTier = 6,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T7_POTION_STONESKIN",
      namePt = "Poção de Resistência",
      category = ItemCategory.CONSUMABLES,
      subCategoryPt = "Poções",
      defaultTier = 7,
      minTier = 7,
      maxTier = 7,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T8_POTION_COOLDOWN",
      namePt = "Poção Venenosa Maior",
      category = ItemCategory.CONSUMABLES,
      subCategoryPt = "Poções",
      defaultTier = 8,
      minTier = 8,
      maxTier = 8,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T8_MEAL_STEW",
      namePt = "Ensopado de Carne",
      category = ItemCategory.CONSUMABLES,
      subCategoryPt = "Alimentos",
      defaultTier = 8,
      minTier = 8,
      maxTier = 8,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T7_MEAL_OMELETTE",
      namePt = "Omelete de Porco",
      category = ItemCategory.CONSUMABLES,
      subCategoryPt = "Alimentos",
      defaultTier = 7,
      minTier = 7,
      maxTier = 7,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T7_MEAL_PIE",
      namePt = "Torta de Porco",
      category = ItemCategory.CONSUMABLES,
      subCategoryPt = "Alimentos",
      defaultTier = 7,
      minTier = 7,
      maxTier = 7,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T8_MEAL_SANDWICH",
      namePt = "Sanduíche de Carne",
      category = ItemCategory.CONSUMABLES,
      subCategoryPt = "Alimentos",
      defaultTier = 8,
      minTier = 8,
      maxTier = 8,
      supportsQuality = false,
    ),
    AlbionItem(
      baseId = "T5_MEAL_SOUP",
      namePt = "Sopa de Repolho",
      category = ItemCategory.CONSUMABLES,
      subCategoryPt = "Alimentos",
      defaultTier = 5,
      minTier = 5,
      maxTier = 5,
      supportsQuality = false,
    ),
  )

  private fun refiningRecipe(
    rawBaseId: String,
    refinedBaseId: String,
    bonusCity: AlbionCity,
  ): CraftingRecipe = CraftingRecipe(
    ingredients = listOf(
      RecipeIngredient(materialBaseId = rawBaseId, quantity = 2, usesSameTier = true),
      RecipeIngredient(materialBaseId = refinedBaseId, quantity = 1, usesSameTier = false),
    ),
    outputQuantity = 1,
    nutritionPerCraft = 18,
    bonusCity = bonusCity,
  )

  fun rawCountForRefiningTier(tier: Int): Int = when (tier) {
    2 -> 1
    3, 4 -> 2
    5 -> 3
    6 -> 4
    else -> 5
  }

  fun resolveIngredientsForCraft(
    item: AlbionItem,
    tier: Int,
    enchantment: Int,
  ): List<Pair<String, Int>> {
    val recipe = item.craftingRecipe ?: return emptyList()
    val isRefining = item.category == ItemCategory.RESOURCES && item.subCategoryPt == "Refinado"

    return recipe.ingredients.mapIndexed { idx, ing ->
      val matItem = findByBaseId(ing.materialBaseId)
      val targetTier = if (ing.usesSameTier) tier else (ing.fixedTier ?: (tier - 1).coerceAtLeast(2))
      val qty = if (isRefining && idx == 0) rawCountForRefiningTier(tier) else ing.quantity
      val matFullId = when {
        matItem != null -> matItem.buildFullId(targetTier, enchantment)
        else -> {
          val suffix = if (ing.materialBaseId.matches(Regex("^T\\d_.*"))) ing.materialBaseId.substring(3) else ing.materialBaseId
          if (enchantment in 1..3) "T${targetTier}_${suffix}_LEVEL${enchantment}@${enchantment}" else "T${targetTier}_${suffix}"
        }
      }
      matFullId to qty
    }
  }

  fun findByBaseId(baseId: String): AlbionItem? =
    items.firstOrNull { it.baseId.equals(baseId, ignoreCase = true) }

  fun findByFullId(fullId: String): AlbionItem? {
    val normalized = fullId.substringBefore("@").replace(Regex("_LEVEL\\d+$"), "")
    val withoutTier = normalized.replace(Regex("^T\\d_"), "")
    return items.firstOrNull {
      it.baseId.equals(normalized, ignoreCase = true) ||
        it.baseId.replace(Regex("^T\\d_"), "").equals(withoutTier, ignoreCase = true)
    }
  }

  fun displayNamePt(item: AlbionItem, tier: Int, enchantment: Int): String {
    val tierSuffix = tierShortNamesPt[tier] ?: "T$tier"
    val enchSuffix = if (item.supportsEnchantment && enchantment in 1..3) " .$enchantment" else ""
    return "${item.namePt} $tierSuffix$enchSuffix"
  }

  fun resolveDisplayNamePt(fullItemId: String): String {
    val cleanId = fullItemId.trim().uppercase()
    val matched = findByFullId(cleanId) ?: return cleanId
    val tierMatch = Regex("^T(\\d)_").find(cleanId)
    val tier = tierMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: matched.defaultTier
    val ench = cleanId.substringAfter("@", "0").toIntOrNull() ?: 0
    return displayNamePt(matched, tier, ench)
  }

  fun renderIconUrl(fullItemId: String, quality: Int = 1): String {
    val safeQuality = quality.coerceIn(1, 5)
    return "https://render.albiononline.com/v1/item/$fullItemId.png?quality=$safeQuality&size=128"
  }

  fun search(query: String, category: ItemCategory? = null): List<AlbionItem> {
    val q = query.trim().lowercase()
    return items.filter { item ->
      val catMatch = category == null || item.category == category
      val textMatch = q.isEmpty() ||
        item.namePt.lowercase().contains(q) ||
        item.subCategoryPt.lowercase().contains(q) ||
        item.baseId.lowercase().contains(q)
      catMatch && textMatch
    }
  }

  val craftableItems: List<AlbionItem>
    get() = items.filter { it.craftingRecipe != null }
}
