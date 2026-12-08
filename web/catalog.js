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
  // ARMAS — ESPADAS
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
  item({
    baseId: 'T4_2H_CLEAVER_HELL',
    namePt: 'Faca de Açougueiro',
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
    baseId: 'T4_2H_DUALSCIMITAR_UNDEAD',
    namePt: 'Lâminas Galantes',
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
    baseId: 'T4_2H_CLAYMORE_AVALON',
    namePt: 'Talhador de Rei',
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

  // ARMAS — MACHADOS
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
  item({
    baseId: 'T4_2H_SCYTHE_HELL',
    namePt: 'Foice Infernal',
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
  item({
    baseId: 'T4_2H_DUALAXE_KEEPER',
    namePt: 'Machados de Urso',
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
    baseId: 'T4_2H_AXE_AVALON',
    namePt: 'Quebra-Reinos',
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

  // ARMAS — ARCOS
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
  item({
    baseId: 'T4_2H_BOW_KEEPER',
    namePt: 'Arco Sussurrante',
    category: 'WEAPONS',
    subCategoryPt: 'Arcos',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_PLANKS', quantity: 32, usesSameTier: true }],
      bonusCity: 'LYMHURST',
    },
  }),
  item({
    baseId: 'T4_2H_BOW_HELL',
    namePt: 'Arco Wailing',
    category: 'WEAPONS',
    subCategoryPt: 'Arcos',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_PLANKS', quantity: 32, usesSameTier: true }],
      bonusCity: 'LYMHURST',
    },
  }),
  item({
    baseId: 'T4_2H_BOW_AVALON',
    namePt: 'Arco de Mistwalker',
    category: 'WEAPONS',
    subCategoryPt: 'Arcos',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_PLANKS', quantity: 32, usesSameTier: true }],
      bonusCity: 'LYMHURST',
    },
  }),

  // ARMAS — BESTAS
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
  item({
    baseId: 'T4_2H_REPEATINGCROSSBOW_UNDEAD',
    namePt: 'Besta de Repetição',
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
  item({
    baseId: 'T4_2H_DUALCROSSBOW_HELL',
    namePt: 'Canos Infernais',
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

  // ARMAS — ADAGAS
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
  item({
    baseId: 'T4_2H_CLAWS',
    namePt: 'Garras',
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
  item({
    baseId: 'T4_MAIN_RAPIER_MORGANA',
    namePt: 'Sanguinária',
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

  // ARMAS — LANÇAS E MARTELOS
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
    baseId: 'T4_2H_SPEAR',
    namePt: 'Pique',
    category: 'WEAPONS',
    subCategoryPt: 'Lanças',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'FORT_STERLING',
    },
  }),
  item({
    baseId: 'T4_2H_GLAIVE',
    namePt: 'Glaive',
    category: 'WEAPONS',
    subCategoryPt: 'Lanças',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'FORT_STERLING',
    },
  }),
  item({
    baseId: 'T4_2H_TRIDENT_UNDEAD',
    namePt: 'Tridente da Trindade',
    category: 'WEAPONS',
    subCategoryPt: 'Lanças',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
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
  item({
    baseId: 'T4_2H_POLEHAMMER',
    namePt: 'Martelo de Haste',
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
  item({
    baseId: 'T4_2H_RAM_KEEPER',
    namePt: 'Martelo de Forja',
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

  // ARMAS — CAJADOS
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
    baseId: 'T4_2H_FIRESTAFF',
    namePt: 'Grande Cajado de Fogo',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados Mágicos',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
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
    baseId: 'T4_2H_FROSTSTAFF',
    namePt: 'Grande Cajado de Gelo',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados Mágicos',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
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
    baseId: 'T4_2H_HOLYSTAFF',
    namePt: 'Grande Cajado Sagrado',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados de Cura',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_CLOTH', quantity: 12, usesSameTier: true },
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
    baseId: 'T4_2H_NATURESTAFF',
    namePt: 'Grande Cajado da Natureza',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados de Cura',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_CLOTH', quantity: 12, usesSameTier: true },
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
        { materialBaseId: 'T4_METALBAR', quexport const ALBION_SERVERS = [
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
  // ARMAS — ESPADAS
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
  item({
    baseId: 'T4_2H_CLEAVER_HELL',
    namePt: 'Faca de Açougueiro',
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
    baseId: 'T4_2H_DUALSCIMITAR_UNDEAD',
    namePt: 'Lâminas Galantes',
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
    baseId: 'T4_2H_CLAYMORE_AVALON',
    namePt: 'Talhador de Rei',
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

  // ARMAS — MACHADOS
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
  item({
    baseId: 'T4_2H_SCYTHE_HELL',
    namePt: 'Foice Infernal',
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
  item({
    baseId: 'T4_2H_DUALAXE_KEEPER',
    namePt: 'Machados de Urso',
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
    baseId: 'T4_2H_AXE_AVALON',
    namePt: 'Quebra-Reinos',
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

  // ARMAS — ARCOS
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
  item({
    baseId: 'T4_2H_BOW_KEEPER',
    namePt: 'Arco Sussurrante',
    category: 'WEAPONS',
    subCategoryPt: 'Arcos',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_PLANKS', quantity: 32, usesSameTier: true }],
      bonusCity: 'LYMHURST',
    },
  }),
  item({
    baseId: 'T4_2H_BOW_HELL',
    namePt: 'Arco Wailing',
    category: 'WEAPONS',
    subCategoryPt: 'Arcos',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_PLANKS', quantity: 32, usesSameTier: true }],
      bonusCity: 'LYMHURST',
    },
  }),
  item({
    baseId: 'T4_2H_BOW_AVALON',
    namePt: 'Arco de Mistwalker',
    category: 'WEAPONS',
    subCategoryPt: 'Arcos',
    craftingRecipe: {
      ingredients: [{ materialBaseId: 'T4_PLANKS', quantity: 32, usesSameTier: true }],
      bonusCity: 'LYMHURST',
    },
  }),

  // ARMAS — BESTAS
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
  item({
    baseId: 'T4_2H_REPEATINGCROSSBOW_UNDEAD',
    namePt: 'Besta de Repetição',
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
  item({
    baseId: 'T4_2H_DUALCROSSBOW_HELL',
    namePt: 'Canos Infernais',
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

  // ARMAS — ADAGAS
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
  item({
    baseId: 'T4_2H_CLAWS',
    namePt: 'Garras',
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
  item({
    baseId: 'T4_MAIN_RAPIER_MORGANA',
    namePt: 'Sanguinária',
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

  // ARMAS — LANÇAS E MARTELOS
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
    baseId: 'T4_2H_SPEAR',
    namePt: 'Pique',
    category: 'WEAPONS',
    subCategoryPt: 'Lanças',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'FORT_STERLING',
    },
  }),
  item({
    baseId: 'T4_2H_GLAIVE',
    namePt: 'Glaive',
    category: 'WEAPONS',
    subCategoryPt: 'Lanças',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
      ],
      bonusCity: 'FORT_STERLING',
    },
  }),
  item({
    baseId: 'T4_2H_TRIDENT_UNDEAD',
    namePt: 'Tridente da Trindade',
    category: 'WEAPONS',
    subCategoryPt: 'Lanças',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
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
  item({
    baseId: 'T4_2H_POLEHAMMER',
    namePt: 'Martelo de Haste',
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
  item({
    baseId: 'T4_2H_RAM_KEEPER',
    namePt: 'Martelo de Forja',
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

  // ARMAS — CAJADOS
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
    baseId: 'T4_2H_FIRESTAFF',
    namePt: 'Grande Cajado de Fogo',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados Mágicos',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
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
    baseId: 'T4_2H_FROSTSTAFF',
    namePt: 'Grande Cajado de Gelo',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados Mágicos',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_METALBAR', quantity: 12, usesSameTier: true },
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
    baseId: 'T4_2H_HOLYSTAFF',
    namePt: 'Grande Cajado Sagrado',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados de Cura',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_CLOTH', quantity: 12, usesSameTier: true },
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
    baseId: 'T4_2H_NATURESTAFF',
    namePt: 'Grande Cajado da Natureza',
    category: 'WEAPONS',
    subCategoryPt: 'Cajados de Cura',
    craftingRecipe: {
      ingredients: [
        { materialBaseId: 'T4_PLANKS', quantity: 20, usesSameTier: true },
        { materialBaseId: 'T4_CLOTH', quantity: 12, usesSameTier: true },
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
        { materialBaseId: 'T4_METALBAR', qu
