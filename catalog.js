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
  // Sword
  ['MAIN_SWORD', 'Espada larga', 'Lymhurst', { METALBAR: 16, LEATHER: 8 }],
  ['2H_CLAYMORE', 'Claymore', 'Lymhurst', { METALBAR: 20, LEATHER: 12 }],
  ['2H_DUALSWORD', 'Espadas duplas', 'Lymhurst', { METALBAR: 20, LEATHER: 12 }],
  // Axe
  ['MAIN_AXE', 'Machado de batalha', 'Martlock', { METALBAR: 16, PLANKS: 8 }],
  ['2H_AXE', 'Grande machado', 'Martlock', { METALBAR: 20, PLANKS: 12 }],
  ['2H_HALBERD', 'Alabarda', 'Martlock', { PLANKS: 20, METALBAR: 12 }],
  // Mace
  ['MAIN_MACE', 'Maça', 'Thetford', { METALBAR: 16, CLOTH: 8 }],
  ['2H_MACE', 'Maça pesada', 'Thetford', { METALBAR: 20, CLOTH: 12 }],
  ['2H_FLAIL', 'Mangual', 'Thetford', { METALBAR: 20, CLOTH: 12 }],
  // Hammer
  ['MAIN_HAMMER', 'Martelo', 'Fort Sterling', { METALBAR: 24 }],
  ['2H_POLEHAMMER', 'Martelo de haste', 'Fort Sterling', { METALBAR: 20, CLOTH: 12 }],
  ['2H_HAMMER', 'Grande martelo', 'Fort Sterling', { METALBAR: 20, CLOTH: 12 }],
  // Spear
  ['MAIN_SPEAR', 'Lança', 'Fort Sterling', { PLANKS: 16, METALBAR: 8 }],
  ['2H_SPEAR', 'Pique', 'Fort Sterling', { PLANKS: 20, METALBAR: 12 }],
  ['2H_GLAIVE', 'Glaive', 'Fort Sterling', { PLANKS: 12, METALBAR: 20 }],
  // Dagger
  ['MAIN_DAGGER', 'Adaga', 'Bridgewatch', { METALBAR: 12, LEATHER: 12 }],
  ['2H_DAGGERPAIR', 'Par de adagas', 'Bridgewatch', { METALBAR: 16, LEATHER: 16 }],
  ['2H_CLAWPAIR', 'Garras', 'Bridgewatch', { METALBAR: 12, LEATHER: 20 }],
  // Quarterstaff
  ['2H_QUARTERSTAFF', 'Bordão', 'Martlock', { METALBAR: 12, LEATHER: 20 }],
  ['2H_IRONCLADEDSTAFF', 'Bordão revestido de ferro', 'Martlock', { METALBAR: 12, LEATHER: 20 }],
  ['2H_DOUBLEBLADEDSTAFF', 'Bordão de lâmina dupla', 'Martlock', { METALBAR: 12, LEATHER: 20 }],
  // Bow
  ['2H_BOW', 'Arco', 'Lymhurst', { PLANKS: 32 }],
  ['2H_WARBOW', 'Arco de guerra', 'Lymhurst', { PLANKS: 32 }],
  ['2H_LONGBOW', 'Arco longo', 'Lymhurst', { PLANKS: 32 }],
  // Crossbow
  ['2H_CROSSBOW', 'Besta', 'Bridgewatch', { PLANKS: 20, METALBAR: 12 }],
  ['2H_CROSSBOWLARGE', 'Besta pesada', 'Bridgewatch', { PLANKS: 20, METALBAR: 12 }],
  ['MAIN_1HCROSSBOW', 'Besta leve', 'Bridgewatch', { PLANKS: 16, METALBAR: 8 }],
  // Fire staff
  ['MAIN_FIRESTAFF', 'Cajado de fogo', 'Thetford', { PLANKS: 16, METALBAR: 8 }],
  ['2H_FIRESTAFF', 'Grande cajado de fogo', 'Thetford', { PLANKS: 20, METALBAR: 12 }],
  ['2H_INFERNOSTAFF', 'Cajado infernal', 'Thetford', { PLANKS: 20, METALBAR: 12 }],
  // Frost staff
  ['MAIN_FROSTSTAFF', 'Cajado de gelo', 'Martlock', { PLANKS: 16, METALBAR: 8 }],
  ['2H_FROSTSTAFF', 'Grande cajado de gelo', 'Martlock', { PLANKS: 20, METALBAR: 12 }],
  ['2H_GLACIALSTAFF', 'Cajado glacial', 'Martlock', { PLANKS: 20, METALBAR: 12 }],
  // Arcane staff
  ['MAIN_ARCANESTAFF', 'Cajado arcano', 'Lymhurst', { PLANKS: 16, METALBAR: 8 }],
  ['2H_ARCANESTAFF', 'Grande cajado arcano', 'Lymhurst', { PLANKS: 20, METALBAR: 12 }],
  ['2H_ENIGMATICSTAFF', 'Cajado enigmático', 'Lymhurst', { PLANKS: 20, METALBAR: 12 }],
  // Holy staff
  ['MAIN_HOLYSTAFF', 'Cajado sagrado', 'Fort Sterling', { PLANKS: 16, CLOTH: 8 }],
  ['2H_HOLYSTAFF', 'Grande cajado sagrado', 'Fort Sterling', { PLANKS: 20, CLOTH: 12 }],
  ['2H_DIVINESTAFF', 'Cajado divino', 'Fort Sterling', { PLANKS: 20, CLOTH: 12 }],
  // Nature staff
  ['MAIN_NATURESTAFF', 'Cajado da natureza', 'Thetford', { PLANKS: 16, CLOTH: 8 }],
  ['2H_NATURESTAFF', 'Grande cajado da natureza', 'Thetford', { PLANKS: 20, CLOTH: 12 }],
  ['2H_WILDSTAFF', 'Cajado selvagem', 'Thetford', { PLANKS: 20, CLOTH: 12 }],
  // Cursed staff
  ['MAIN_CURSEDSTAFF', 'Cajado amaldiçoado', 'Bridgewatch', { PLANKS: 16, METALBAR: 8 }],
  ['2H_CURSEDSTAFF', 'Grande cajado amaldiçoado', 'Bridgewatch', { PLANKS: 20, METALBAR: 12 }],
  ['2H_DEMONICSTAFF', 'Cajado demoníaco', 'Bridgewatch', { PLANKS: 20, METALBAR: 12 }],
];
// Artifact variants have no materials: they also need an artifact, so they are not craftable here.
const ARMORS = [
  // Head, plate
  ['HEAD_PLATE_SET1', 'Elmo de soldado', 'Fort Sterling', { METALBAR: 8 }],
  ['HEAD_PLATE_SET2', 'Elmo de cavaleiro', 'Fort Sterling', { METALBAR: 8 }],
  ['HEAD_PLATE_SET3', 'Elmo de guardião', 'Fort Sterling', { METALBAR: 8 }],
  ['HEAD_PLATE_UNDEAD', 'Elmo de guarda-túmulos', 'Fort Sterling'],
  ['HEAD_PLATE_HELL', 'Elmo de demónio', 'Fort Sterling'],
  ['HEAD_PLATE_KEEPER', 'Elmo de juiz', 'Fort Sterling'],
  // Head, leather
  ['HEAD_LEATHER_SET1', 'Capuz de mercenário', 'Lymhurst', { LEATHER: 8 }],
  ['HEAD_LEATHER_SET2', 'Capuz de caçador', 'Lymhurst', { LEATHER: 8 }],
  ['HEAD_LEATHER_SET3', 'Capuz de assassino', 'Lymhurst', { LEATHER: 8 }],
  ['HEAD_LEATHER_MORGANA', 'Capuz de espreitador', 'Lymhurst'],
  ['HEAD_LEATHER_HELL', 'Capuz infernal', 'Lymhurst'],
  ['HEAD_LEATHER_UNDEAD', 'Capuz de espectro', 'Lymhurst'],
  // Head, cloth
  ['HEAD_CLOTH_SET1', 'Capuz de erudito', 'Thetford', { CLOTH: 8 }],
  ['HEAD_CLOTH_SET2', 'Capuz de clérigo', 'Thetford', { CLOTH: 8 }],
  ['HEAD_CLOTH_SET3', 'Capuz de mago', 'Thetford', { CLOTH: 8 }],
  ['HEAD_CLOTH_KEEPER', 'Capuz de druida', 'Thetford'],
  ['HEAD_CLOTH_HELL', 'Capuz de demonista', 'Thetford'],
  ['HEAD_CLOTH_MORGANA', 'Capuz de cultista', 'Thetford'],
  // Armor, plate
  ['ARMOR_PLATE_SET1', 'Armadura de soldado', 'Bridgewatch', { METALBAR: 16 }],
  ['ARMOR_PLATE_SET2', 'Armadura de cavaleiro', 'Bridgewatch', { METALBAR: 16 }],
  ['ARMOR_PLATE_SET3', 'Armadura de guardião', 'Bridgewatch', { METALBAR: 16 }],
  ['ARMOR_PLATE_UNDEAD', 'Armadura de guarda-túmulos', 'Bridgewatch'],
  ['ARMOR_PLATE_HELL', 'Armadura de demónio', 'Bridgewatch'],
  ['ARMOR_PLATE_KEEPER', 'Armadura de juiz', 'Bridgewatch'],
  // Armor, leather
  ['ARMOR_LEATHER_SET1', 'Casaco de mercenário', 'Thetford', { LEATHER: 16 }],
  ['ARMOR_LEATHER_SET2', 'Casaco de caçador', 'Thetford', { LEATHER: 16 }],
  ['ARMOR_LEATHER_SET3', 'Casaco de assassino', 'Thetford', { LEATHER: 16 }],
  ['ARMOR_LEATHER_MORGANA', 'Casaco de espreitador', 'Thetford'],
  ['ARMOR_LEATHER_HELL', 'Casaco infernal', 'Thetford'],
  ['ARMOR_LEATHER_UNDEAD', 'Casaco de espectro', 'Thetford'],
  // Armor, cloth
  ['ARMOR_CLOTH_SET1', 'Robe de erudito', 'Fort Sterling', { CLOTH: 16 }],
  ['ARMOR_CLOTH_SET2', 'Robe de clérigo', 'Fort Sterling', { CLOTH: 16 }],
  ['ARMOR_CLOTH_SET3', 'Robe de mago', 'Fort Sterling', { CLOTH: 16 }],
  ['ARMOR_CLOTH_KEEPER', 'Robe de druida', 'Fort Sterling'],
  ['ARMOR_CLOTH_HELL', 'Robe de demonista', 'Fort Sterling'],
  ['ARMOR_CLOTH_MORGANA', 'Robe de cultista', 'Fort Sterling'],
  // Shoes, plate
  ['SHOES_PLATE_SET1', 'Botas de soldado', 'Martlock', { METALBAR: 8 }],
  ['SHOES_PLATE_SET2', 'Botas de cavaleiro', 'Martlock', { METALBAR: 8 }],
  ['SHOES_PLATE_SET3', 'Botas de guardião', 'Martlock', { METALBAR: 8 }],
  ['SHOES_PLATE_UNDEAD', 'Botas de guarda-túmulos', 'Martlock'],
  ['SHOES_PLATE_HELL', 'Botas de demónio', 'Martlock'],
  ['SHOES_PLATE_KEEPER', 'Botas de juiz', 'Martlock'],
  // Shoes, leather
  ['SHOES_LEATHER_SET1', 'Sapatos de mercenário', 'Lymhurst', { LEATHER: 8 }],
  ['SHOES_LEATHER_SET2', 'Sapatos de caçador', 'Lymhurst', { LEATHER: 8 }],
  ['SHOES_LEATHER_SET3', 'Sapatos de assassino', 'Lymhurst', { LEATHER: 8 }],
  ['SHOES_LEATHER_MORGANA', 'Sapatos de espreitador', 'Lymhurst'],
  ['SHOES_LEATHER_HELL', 'Sapatos infernal', 'Lymhurst'],
  ['SHOES_LEATHER_UNDEAD', 'Sapatos de espectro', 'Lymhurst'],
  // Shoes, cloth
  ['SHOES_CLOTH_SET1', 'Sandálias de erudito', 'Bridgewatch', { CLOTH: 8 }],
  ['SHOES_CLOTH_SET2', 'Sandálias de clérigo', 'Bridgewatch', { CLOTH: 8 }],
  ['SHOES_CLOTH_SET3', 'Sandálias de mago', 'Bridgewatch', { CLOTH: 8 }],
  ['SHOES_CLOTH_KEEPER', 'Sandálias de druida', 'Bridgewatch'],
  ['SHOES_CLOTH_HELL', 'Sandálias de demonista', 'Bridgewatch'],
  ['SHOES_CLOTH_MORGANA', 'Sandálias de cultista', 'Bridgewatch'],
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
