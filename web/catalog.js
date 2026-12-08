export const ALBION_SERVERS = [
  {
    id: 'AMERICAS',
    displayName: 'Americas',
    regionTag: 'US / SA',
    hostPrefix: 'west',
    baseUrl: 'https://west.albion-online-data.com',
  },
  {
    id: 'EUROPE',
    displayName: 'Europe',
    regionTag: 'EU',
    hostPrefix: 'europe',
    baseUrl: 'https://europe.albion-online-data.com',
  },
  {
    id: 'ASIA',
    displayName: 'Asia',
    regionTag: 'SEA',
    hostPrefix: 'east',
    baseUrl: 'https://east.albion-online-data.com',
  },
];

export const ALBION_CITIES = [
  {
    id: 'BRIDGEWATCH',
    apiName: 'Bridgewatch',
    displayName: 'Bridgewatch',
    shortCode: 'BW',
    color: '#E5A93C',
    craftBonusPt: 'Pedra, Bestas, Adagas, Maldição',
  },
  {
    id: 'MARTLOCK',
    apiName: 'Martlock',
    displayName: 'Martlock',
    shortCode: 'ML',
    color: '#3B82F6',
    craftBonusPt: 'Couro, Machados, Cajados Gelo/Natureza',
  },
  {
    id: 'THETFORD',
    apiName: 'Thetford',
    displayName: 'Thetford',
    shortCode: 'TF',
    color: '#A855F7',
    craftBonusPt: 'Minério, Maças, Cajados de Fogo',
  },
  {
    id: 'FORT_STERLING',
    apiName: 'Fort Sterling',
    displayName: 'Fort Sterling',
    shortCode: 'FS',
    color: '#38BDF8',
    craftBonusPt: 'Madeira, Martelos, Lanças, Sagrado',
  },
  {
    id: 'LYMHURST',
    apiName: 'Lymhurst',
    displayName: 'Lymhurst',
    shortCode: 'LH',
    color: '#22C55E',
    craftBonusPt: 'Fibra, Espadas, Arcos, Cajados Arcanos',
  },
  {
    id: 'CAERLEON',
    apiName: 'Caerleon',
    displayName: 'Caerleon',
    shortCode: 'CL',
    color: '#EF4444',
    craftBonusPt: 'Alimentos, Poções, Ferramentas',
  },
];

export const ITEM_CATEGORIES = {
  WEAPONS: { id: 'WEAPONS', labelPt: 'Armas' },
  ARMORS: { id: 'ARMORS', labelPt: 'Armaduras' },
  RESOURCES: { id: 'RESOURCES', labelPt: 'Recursos' },
  CONSUMABLES: { id: 'CONSUMABLES', labelPt: 'Consumíveis' },
};

export const TIER_NAMES_PT = {
  2: 'Iniciante (T2)',
  3: 'Novato (T3)',
  4: 'Adepto (T4)',
  5: 'Perito (T5)',
  6: 'Mestre (T6)',
  7: 'Grão-Mestre (T7)',
  8: 'Ancião (T8)',
};

export const TIER_SHORT_NAMES_PT = {
  2: 'do Iniciante',
  3: 'do Novato',
  4: 'do Adepto',
  5: 'do Perito',
  6: 'do Mestre',
  7: 'do Grão-Mestre',
  8: 'do Ancião',
};

export const QUALITY_NAMES_PT = {
  1: 'Normal',
  2: 'Bom',
  3: 'Excepcional',
  4: 'Excelente',
  5: 'Obra-Prima',
};

function refiningRecipe(rawBaseId, refinedBaseId, bonusCity) {
  return {
    ingredients: [
      { materialBaseId: rawBaseId, quantity: 2, usesSameTier: true },
      { materialBaseId: refinedBaseId, quantity: 1, usesSameTier: false },
    ],
    outputQuantity: 1,
    nutritionPerCraft: 18,
    bonusCity,
  };
}

function item(def) {
  return {
    defaultTier: 4,
    minTier: 4,
    maxTier: 8,
    supportsEnchantment: true,
    supportsQuality: true,
    craftingRecipe: null,
    ...def,
  };
}

export const CATALOG_ITEMS = [
  // ARMAS - ESPADAS
  item({
    baseId: 'T4_MAIN_SWORD',
    namePt: 'Espada Larga',
    category: 'WEAPONS',
    subCategoryPt: 'Espadas',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_METALBAR', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_LEATHER', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'LYMHURST',
    },
  }),
  item({
    baseId: 'T4_2H_CLAYMORE',
    namePt: 'Montante',
    category: 'WEAPONS',
    subCategoryPt: 'Espadas',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_METALBAR', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_LEATHER', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'LYMHURST',
    },
  }),
  item({
    baseId: 'T4_2H_DUALSWORD',
    namePt: 'Espadas Duplas',
    category: 'WEAPONS',
    subCategoryPt: 'Espadas',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_METALBAR', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_LEATHER', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'LYMHURST',
    },
  }),
  item({
    baseId: 'T4_MAIN_SCIMITAR_MORGANA',
    namePt: 'Cimitarra',
    category: 'WEAPONS',
    subCategoryPt: 'Espadas',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_METALBAR', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_LEATHER', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'LYMHURST',
    },
  }),

  // ARMAS - MACHADOS
  item({
    baseId: 'T4_MAIN_AXE',
    namePt: 'Machado de Guerra',
    category: 'WEAPONS',
    subCategoryPt: 'Machados',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_METALBAR', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_PLANKS', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'MARTLOCK',
    },
  }),
  item({
    baseId: 'T4_2H_AXE',
    namePt: 'Machadão',
    category: 'WEAPONS',
    subCategoryPt: 'Machados',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_METALBAR', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_PLANKS', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'MARTLOCK',
    },
  }),
  item({
    baseId: 'T4_2H_HALBERD',
    namePt: 'Alabarda',
    category: 'WEAPONS',
    subCategoryPt: 'Machados',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'MARTLOCK',
    },
  }),

  // ARMAS - ARCOS
  item({
    baseId: 'T4_2H_BOW',
    namePt: 'Arco',
    category: 'WEAPONS',
    subCategoryPt: 'Arcos',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_PLANKS', quantity: 32, usesSameTier: true }],
      bonusCity: 'LYMHURST',
    },
  }),
  item({
    baseId: 'T4_2H_WARBOW',
    namePt: 'Arco de Guerra',
    category: 'WEAPONS',
    subCategoryPt: 'Arcos',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_PLANKS', quantity: 32, usesSameTier: true }],
      bonusCity: 'LYMHURST',
    },
  }),
  item({
    baseId: 'T4_2H_LONGBOW',
    namePt: 'Arco Longo',
    category: 'WEAPONS',
    subCategoryPt: 'Arcos',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_PLANKS', quantity: 32, usesSameTier: true }],
      bonusCity: 'LYMHURST',
    },
  }),

  // ARMAS - BESTAS
  item({
    baseId: 'T4_MAIN_1HCROSSBOW',
    namePt: 'Besta Leve',
    category: 'WEAPONS',
    subCategoryPt: 'Bestas',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'BRIDGEWATCH',
    },
  }),
  item({
    baseId: 'T4_2H_CROSSBOW',
    namePt: 'Besta Pesada',
    category: 'WEAPONS',
    subCategoryPt: 'Bestas',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'BRIDGEWATCH',
    },
  }),

  // ARMAS - ADAGAS
  item({
    baseId: 'T4_MAIN_DAGGER',
    namePt: 'Adaga',
    category: 'WEAPONS',
    subCategoryPt: 'Adagas',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_LEATHER', quantity: 12, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'BRIDGEWATCH',
    },
  }),
  item({
    baseId: 'T4_2H_DAGGERPAIR',
    namePt: 'Adagas Duplas',
    category: 'WEAPONS',
    subCategoryPt: 'Adagas',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_LEATHER', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 16, usesSameTier: true },
      ],
      bonusCity: 'BRIDGEWATCH',
    },
  }),

  // ARMAS - LANÇAS E MARTELOS
  item({
    baseId: 'T4_MAIN_SPEAR',
    namePt: 'Lança',
    category: 'WEAPONS',
    subCategoryPt: 'Lanças',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'FORT_STERLING',
    },
  }),
  item({
    baseId: 'T4_2H_HAMMER',
    namePt: 'Martelo Pesado',
    category: 'WEAPONS',
    subCategoryPt: 'Martelos',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_METALBAR', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_CLOTH', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'FORT_STERLING',
    },
  }),

  // ARMAS - CAJADOS
  item({
    baseId: 'T4_MAIN_FIRESTAFF',
    namePt: 'Cajado de Fogo',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados Mágicos',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'THETFORD',
    },
  }),
  item({
    baseId: 'T4_MAIN_FROSTSTAFF',
    namePt: 'Cajado de Gelo',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados Mágicos',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'MARTLOCK',
    },
  }),
  item({
    baseId: 'T4_MAIN_HOLYSTAFF',
    namePt: 'Cajado Sagrado',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados de Cura',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_CLOTH', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'FORT_STERLING',
    },
  }),
  item({
    baseId: 'T4_MAIN_NATURESTAFF',
    namePt: 'Cajado da Natureza',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados de Cura',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_CLOTH', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'MARTLOCK',
    },
  }),
  item({
    baseId: 'T4_MAIN_CURSEDSTAFF',
    namePt: 'Cajado Amaldiçoado',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados Mágicos',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'BRIDGEWATCH',
    },
  }),
  item({
    baseId: 'T4_MAIN_ARCANESTAFF',
    namePt: 'Cajado Arcano',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados Mágicos',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 16, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 8, usesSameTier: true },
      ],
      bonusCity: 'LYMHURST',
    },
  }),

  // ARMADURAS & ACESSÓRIOS
  item({
    baseId: 'T4_BAG',
    namePt: 'Bolsa',
    category: 'ARMORS',
    subCategoryPt: 'Bolsas e Capas',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_CLOTH', quantity: 8, usesSameTier: true },
        { materialBaseId: 'T4_LEATHER', quantity: 8, usesSameTier: true },
      ],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_CAPE',
    namePt: 'Capa',
    category: 'ARMORS',
    subCategoryPt: 'Bolsas e Capas',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_CLOTH', quantity: 4, usesSameTier: true },
        { materialBaseId: 'T4_LEATHER', quantity: 4, usesSameTier: true },
      ],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_OFF_SHIELD',
    namePt: 'Escudo',
    category: 'ARMORS',
    subCategoryPt: 'Mão Secundária',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 4, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 4, usesSameTier: true },
      ],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_OFF_TORCH',
    namePt: 'Tocha',
    category: 'ARMORS',
    subCategoryPt: 'Mão Secundária',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 4, usesSameTier: true },
        { materialBaseId: 'T4_CLOTH', quantity: 4, usesSameTier: true },
      ],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_HEAD_PLATE_SET1',
    namePt: 'Elmo de Soldado',
    category: 'ARMORS',
    subCategoryPt: 'Placa',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_METALBAR', quantity: 8, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_ARMOR_PLATE_SET1',
    namePt: 'Armadura de Soldado',
    category: 'ARMORS',
    subCategoryPt: 'Placa',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_METALBAR', quantity: 16, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_SHOES_PLATE_SET1',
    namePt: 'Botas de Soldado',
    category: 'ARMORS',
    subCategoryPt: 'Placa',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_METALBAR', quantity: 8, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_ARMOR_PLATE_SET3',
    namePt: 'Armadura de Guardião',
    category: 'ARMORS',
    subCategoryPt: 'Placa',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_METALBAR', quantity: 16, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_HEAD_LEATHER_SET1',
    namePt: 'Capuz de Mercenário',
    category: 'ARMORS',
    subCategoryPt: 'Couro',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_LEATHER', quantity: 8, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_ARMOR_LEATHER_SET1',
    namePt: 'Casaco de Mercenário',
    category: 'ARMORS',
    subCategoryPt: 'Couro',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_LEATHER', quantity: 16, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_HEAD_LEATHER_SET2',
    namePt: 'Capuz de Caçador',
    category: 'ARMORS',
    subCategoryPt: 'Couro',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_LEATHER', quantity: 8, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_ARMOR_LEATHER_SET2',
    namePt: 'Casaco de Caçador',
    category: 'ARMORS',
    subCategoryPt: 'Couro',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_LEATHER', quantity: 16, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_SHOES_LEATHER_SET2',
    namePt: 'Sapatos de Caçador',
    category: 'ARMORS',
    subCategoryPt: 'Couro',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_LEATHER', quantity: 8, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_ARMOR_LEATHER_SET3',
    namePt: 'Casaco de Assassino',
    category: 'ARMORS',
    subCategoryPt: 'Couro',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_LEATHER', quantity: 16, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_HEAD_CLOTH_SET1',
    namePt: 'Capote de Erudito',
    category: 'ARMORS',
    subCategoryPt: 'Tecido',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_CLOTH', quantity: 8, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_ARMOR_CLOTH_SET2',
    namePt: 'Robe de Clérigo',
    category: 'ARMORS',
    subCategoryPt: 'Tecido',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_CLOTH', quantity: 16, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_SHOES_CLOTH_SET2',
    namePt: 'Sandálias de Clérigo',
    category: 'ARMORS',
    subCategoryPt: 'Tecido',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_CLOTH', quantity: 8, usesSameTier: true }],
      bonusCity: null,
    },
  }),
  item({
    baseId: 'T4_ARMOR_CLOTH_SET3',
    namePt: 'Robe de Mago',
    category: 'ARMORS',
    subCategoryPt: 'Tecido',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_CLOTH', quantity: 16, usesSameTier: true }],
      bonusCity: null,
    },
  }),

  // RECURSOS
  item({
    baseId: 'T4_ORE',
    namePt: 'Minério',
    category: 'RESOURCES',
    subCategoryPt: 'Bruto',
    minTier: 3,
    supportsQuality: false,
  }),
  item({
    baseId: 'T4_METALBAR',
    namePt: 'Barra de Metal',
    category: 'RESOURCES',
    subCategoryPt: 'Refinado',
    minTier: 3,
    supportsQuality: false,
    craftingRecipe: refiningRecipe('T4_ORE', 'T4_METALBAR', 'THETFORD'),
  }),
  item({
    baseId: 'T4_WOOD',
    namePt: 'Tronco',
    category: 'RESOURCES',
    subCategoryPt: 'Bruto',
    minTier: 3,
    supportsQuality: false,
  }),
  item({
    baseId: 'T4_PLANKS',
    namePt: 'Tábuas',
    category: 'RESOURCES',
    subCategoryPt: 'Refinado',
    minTier: 3,
    supportsQuality: false,
    craftingRecipe: refiningRecipe('T4_WOOD', 'T4_PLANKS', 'FORT_STERLING'),
  }),
  item({
    baseId: 'T4_FIBER',
    namePt: 'Fibra',
    category: 'RESOURCES',
    subCategoryPt: 'Bruto',
    minTier: 3,
    supportsQuality: false,
  }),
  item({
    baseId: 'T4_CLOTH',
    namePt: 'Tecido',
    category: 'RESOURCES',
    subCategoryPt: 'Refinado',
    minTier: 3,
    supportsQuality: false,
    craftingRecipe: refiningRecipe('T4_FIBER', 'T4_CLOTH', 'LYMHURST'),
  }),
  item({
    baseId: 'T4_HIDE',
    namePt: 'Pelego',
    category: 'RESOURCES',
    subCategoryPt: 'Bruto',
    minTier: 3,
    supportsQuality: false,
  }),
  item({
    baseId: 'T4_LEATHER',
    namePt: 'Couro',
    category: 'RESOURCES',
    subCategoryPt: 'Refinado',
    minTier: 3,
    supportsQuality: false,
    craftingRecipe: refiningRecipe('T4_HIDE', 'T4_LEATHER', 'MARTLOCK'),
  }),
  item({
    baseId: 'T4_ROCK',
    namePt: 'Pedra',
    category: 'RESOURCES',
    subCategoryPt: 'Bruto',
    minTier: 3,
    supportsEnchantment: false,
    supportsQuality: false,
  }),
  item({
    baseId: 'T4_STONEBLOCK',
    namePt: 'Bloco de Pedra',
    category: 'RESOURCES',
    subCategoryPt: 'Refinado',
    minTier: 3,
    supportsEnchantment: false,
    supportsQuality: false,
    craftingRecipe: refiningRecipe('T4_ROCK', 'T4_STONEBLOCK', 'BRIDGEWATCH'),
  }),

  // CONSUMÍVEIS
  item({
    baseId: 'T6_POTION_HEAL',
    namePt: 'Poção de Cura Maior',
    category: 'CONSUMABLES',
    subCategoryPt: 'Poções',
    defaultTier: 6,
    minTier: 6,
    maxTier: 6,
    supportsQuality: false,
  }),
  item({
    baseId: 'T4_POTION_HEAL',
    namePt: 'Poção de Cura',
    category: 'CONSUMABLES',
    subCategoryPt: 'Poções',
    defaultTier: 4,
    minTier: 4,
    maxTier: 4,
    supportsQuality: false,
  }),
];

export function clamp(val, min, max) {
  return Math.min(Math.max(val, min), max);
}

export function findByBaseId(baseId) {
  return CATALOG_ITEMS.find((entry) => entry.baseId === baseId) || null;
}

export function buildFullId(baseId, tier = 4, enchantment = 0) {
  const normalizedBase = String(baseId || '').replace(/^T\d+_/, '');
  const t = clamp(Number(tier) || 4, 2, 8);
  const e = clamp(Number(enchantment) || 0, 0, 4);
  const suffix = e > 0 ? `@${e}` : '';
  return `T${t}_${normalizedBase}${suffix}`;
}

export function findByFullId(fullId) {
  if (!fullId) return null;
  const clean = String(fullId).split('@')[0];
  const baseNormalized = clean.replace(/^T\d+_/, '');
  return (
    CATALOG_ITEMS.find(
      (entry) => entry.baseId === clean || entry.baseId.replace(/^T\d+_/, '') === baseNormalized
    ) || null
  );
}

export function displayNamePt(entryOrBaseId, tier = 4, enchantment = 0) {
  const entry = typeof entryOrBaseId === 'string' ? findByBaseId(entryOrBaseId) : entryOrBaseId;
  const baseName = entry?.namePt || String(entryOrBaseId || '');
  const tierShort = TIER_SHORT_NAMES_PT[tier] || `T${tier}`;
  const enchSuffix = enchantment > 0 ? ` .${enchantment}` : '';
  return `${baseName} ${tierShort}${enchSuffix}`.trim();
}

export function resolveDisplayNamePt(fullIdOrEntry, tier = 4, enchantment = 0) {
  return displayNamePt(fullIdOrEntry, tier, enchantment);
}

export function renderIconUrl(itemId, quality = 1) {
  const q = clamp(Number(quality) || 1, 1, 5);
  return `https://render.albiononline.com/v1/item/${encodeURIComponent(itemId)}.png?quality=${q}`;
}

export function getCraftableItems() {
  return CATALOG_ITEMS.filter((entry) => Boolean(entry.craftingRecipe));
}

export function resolveIngredientsForCraft(entry, tier = 4, enchantment = 0) {
  if (!entry?.craftingRecipe?.ingredients) return [];
  return entry.craftingRecipe.ingredients.map((ing) => {
    const ingTier = ing.usesSameTier ? tier : 4;
    const ingEnch = ing.usesSameTier ? enchantment : 0;
    const matItem = findByBaseId(ing.materialBaseId);
    return {
      ...ing,
      tier: ingTier,
      enchantment: ingEnch,
      fullId: buildFullId(ing.materialBaseId, ingTier, ingEnch),
      namePt: displayNamePt(matItem || ing.materialBaseId, ingTier, ingEnch),
    };
  });
}
