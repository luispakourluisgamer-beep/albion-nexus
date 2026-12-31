export const SERVERS = {
  Americas: 'https://west.albion-online-data.com',
  Europe: 'https://europe.albion-online-data.com',
  Asia: 'https://east.albion-online-data.com'
};
export const CITIES = ['Bridgewatch', 'Martlock', 'Thetford', 'Fort Sterling', 'Lymhurst', 'Caerleon'];
export const CATEGORIES = { weapon: 'Armas', armor: 'Armaduras', raw: 'Recursos brutos', refined: 'Recursos refinados', consumable: 'Consumíveis' };

// [raw id, raw name, refined id, refined name, bonus city, max refined enchant]
const RESOURCES = [
  ['ORE', 'Minério', 'METALBAR', 'Barra de metal', 'Thetford', 4],
  ['WOOD', 'Madeira', 'PLANKS', 'Tábuas', 'Fort Sterling', 4],
  ['HIDE', 'Pele', 'LEATHER', 'Couro', 'Martlock', 4],
  ['FIBER', 'Fibra', 'CLOTH', 'Tecido', 'Lymhurst', 4],
  ['ROCK', 'Pedra', 'STONEBLOCK', 'Bloco de pedra', 'Bridgewatch', 0]
];

// [id, name, bonus city, materials per item]
const WEAPONS = [
  ['MAIN_SWORD', 'Espada larga', 'Lymhurst', { METALBAR: 16, LEATHER: 8 }],
  ['2H_CLAYMORE', 'Claymore', 'Lymhurst', { METALBAR: 20, LEATHER: 12 }],
  ['MAIN_AXE', 'Machado de batalha', 'Martlock', { METALBAR: 16, PLANKS: 8 }],
  ['MAIN_MACE', 'Maça', 'Thetford', { METALBAR: 16, CLOTH: 8 }],
  ['MAIN_HAMMER', 'Martelo', 'Fort Sterling', { METALBAR: 24 }],
  ['MAIN_SPEAR', 'Lança', 'Fort Sterling', { PLANKS: 16, METALBAR: 8 }],
  ['MAIN_DAGGER', 'Adaga', 'Bridgewatch', { METALBAR: 12, LEATHER: 12 }],
  ['2H_BOW', 'Arco', 'Lymhurst', { PLANKS: 32 }],
  ['2H_CROSSBOW', 'Besta', 'Bridgewatch', { PLANKS: 20, METALBAR: 12 }],
  ['2H_QUARTERSTAFF', 'Bastão', 'Martlock', { METALBAR: 12, LEATHER: 20 }],
  ['MAIN_FIRESTAFF', 'Cajado de fogo', 'Thetford', { PLANKS: 16, METALBAR: 8 }],
  ['MAIN_FROSTSTAFF', 'Cajado de gelo', 'Martlock', { PLANKS: 16, METALBAR: 8 }],
  ['MAIN_ARCANESTAFF', 'Cajado arcano', 'Lymhurst', { PLANKS: 16, METALBAR: 8 }],
  ['MAIN_HOLYSTAFF', 'Cajado sagrado', 'Fort Sterling', { PLANKS: 16, CLOTH: 8 }],
  ['MAIN_NATURESTAFF', 'Cajado da natureza', 'Thetford', { PLANKS: 16, CLOTH: 8 }],
  ['MAIN_CURSEDSTAFF', 'Cajado amaldiçoado', 'Bridgewatch', { PLANKS: 16, METALBAR: 8 }]
];
const ARMORS = [
  ['HEAD_PLATE_SET1', 'Elmo de soldado', 'Fort Sterling', { METALBAR: 8 }],
  ['ARMOR_PLATE_SET1', 'Armadura de soldado', 'Bridgewatch', { METALBAR: 16 }],
  ['SHOES_PLATE_SET1', 'Botas de soldado', 'Martlock', { METALBAR: 8 }],
  ['HEAD_LEATHER_SET1', 'Capuz de mercenário', 'Lymhurst', { LEATHER: 8 }],
  ['ARMOR_LEATHER_SET1', 'Casaco de mercenário', 'Thetford', { LEATHER: 16 }],
  ['SHOES_LEATHER_SET1', 'Sapatos de mercenário', 'Lymhurst', { LEATHER: 8 }],
  ['HEAD_CLOTH_SET1', 'Capuz de erudito', 'Thetford', { CLOTH: 8 }],
  ['ARMOR_CLOTH_SET1', 'Robe de erudito', 'Fort Sterling', { CLOTH: 16 }],
  ['SHOES_CLOTH_SET1', 'Sandálias de erudito', 'Bridgewatch', { CLOTH: 8 }]
];
// [tier, id, name]
const CONSUMABLES = [
  [4, 'POTION_HEAL', 'Poção de cura'],
  [6, 'POTION_HEAL', 'Poção de cura maior'],
  [4, 'POTION_ENERGY', 'Poção de energia'],
  [6, 'POTION_ENERGY', 'Poção de energia maior'],
  [7, 'MEAL_OMELETTE', 'Omelete'],
  [8, 'MEAL_STEW', 'Guisado']
];

const gear = (category) => ([id, name, bonus, materials]) => ({ key: id, name, category, bonus, materials, maxEnchant: 4, quality: true });

export const ITEMS = [
  ...WEAPONS.map(gear('weapon')),
  ...ARMORS.map(gear('armor')),
  ...RESOURCES.flatMap(([raw, rawName, ref, refName, bonus, maxEnchant]) => [
    { key: raw, name: rawName, category: 'raw', bonus: null, maxEnchant: raw === 'ROCK' ? 3 : 4, resource: true },
    { key: ref, name: refName, category: 'refined', bonus, maxEnchant, resource: true, raw }
  ]),
  ...CONSUMABLES.map(([tier, key, name]) => ({ key, name, category: 'consumable', tier, bonus: null, maxEnchant: 3 }))
];

export function itemId(item, tier, enchant) {
  const base = `T${tier}_${item.key}`;
  if (!enchant) return base;
  return item.resource ? `${base}_LEVEL${enchant}@${enchant}` : `${base}@${enchant}`;
}

export const iconUrl = (id, quality = 1) => `https://render.albiononline.com/v1/item/${id}.png?quality=${quality}`;

const RAW_PER_REFINE = { 4: 2, 5: 3, 6: 4, 7: 5, 8: 5 };
const byKey = (key) => ITEMS.find((item) => item.key === key);

export function recipeFor(item, tier, enchant) {
  if (item.category === 'refined') {
    const previousEnchant = tier === 4 ? 0 : enchant;
    return [
      { id: itemId(byKey(item.raw), tier, enchant), name: `${byKey(item.raw).name} T${tier}`, qty: RAW_PER_REFINE[tier] },
      { id: itemId(item, tier - 1, previousEnchant), name: `${item.name} T${tier - 1}`, qty: 1 }
    ];
  }
  if (!item.materials) return null;
  return Object.entries(item.materials).map(([key, qty]) => ({
    id: itemId(byKey(key), tier, enchant), name: `${byKey(key).name} T${tier}`, qty
  }));
}
