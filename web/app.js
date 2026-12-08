import {
  ALBION_CITIES,
  ALBION_SERVERS,
  CATALOG_ITEMS,
  ITEM_CATEGORIES,
  QUALITY_NAMES_PT,
  TIER_NAMES_PT,
  buildFullId,
  clamp,
  displayNamePt,
  findByBaseId,
  findByFullId,
  getCraftableItems,
  renderIconUrl,
  resolveDisplayNamePt,
  resolveIngredientsForCraft,
} from './catalog.js';

const STORAGE_KEYS = {
  server: 'albion_nexus_server_v1',
  favorites: 'albion_nexus_favorites_v1',
  cache: 'albion_nexus_market_cache_v1',
  premium: 'albion_nexus_premium_v1',
  hideStale: 'albion_nexus_hide_stale_v1',
};

const numberFmt = new Intl.NumberFormat('pt-BR');

function formatSilver(value) {
  if (!Number.isFinite(value) || value <= 0) return 'Sem dados';
  return `${numberFmt.format(Math.round(value))} pratas`;
}

function formatSignedSilver(value) {
  const n = Math.round(value);
  const prefix = n > 0 ? '+' : '';
  return `${prefix}${numberFmt.format(n)} pratas`;
}

function escapeHtml(str) {
  return String(str ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function parseUtcDateMillis(isoDate) {
  if (!isoDate || typeof isoDate !== 'string' || isoDate.startsWith('0001')) return null;
  const trimmed = isoDate.trim();
  const normalized = trimmed.endsWith('Z') || /[+-]\d{2}:?\d{2}$/.test(trimmed) ? trimmed : `${trimmed}Z`;
  const ms = Date.parse(normalized);
  return Number.isFinite(ms) && ms > 0 ? ms : null;
}

function formatDateTimePt(millis) {
  if (!millis) return 'Sem data';
  const d = new Date(millis);
  const pad = (n) => String(n).padStart(2, '0');
  return `${pad(d.getDate())}/${pad(d.getMonth() + 1)}/${d.getFullYear()} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

function formatAgePt(ageMinutes) {
  if (ageMinutes == null || !Number.isFinite(ageMinutes)) return 'Sem registro';
  if (ageMinutes < 1) return 'agora mesmo';
  if (ageMinutes < 60) return `há ${Math.floor(ageMinutes)} min`;
  const hours = Math.floor(ageMinutes / 60);
  if (hours < 24) return `há ${hours}h`;
  const days = Math.floor(hours / 24);
  return `há ${days}d`;
}

function freshnessFromAge(ageMinutes) {
  if (ageMinutes == null) return 'UNAVAILABLE';
  if (ageMinutes <= 120) return 'FRESH';
  if (ageMinutes <= 1440) return 'RECENT';
  return 'STALE';
}

function computeFreshness(hasSell, hasBuy, sellAge, buyAge) {
  if (!hasSell && !hasBuy) return 'UNAVAILABLE';
  const ages = [];
  if (hasSell && sellAge != null) ages.push(sellAge);
  if (hasBuy && buyAge != null) ages.push(buyAge);
  if (ages.length === 0) return 'UNAVAILABLE';
  return freshnessFromAge(Math.min(...ages));
}

function freshnessBadgeHtml(freshness) {
  switch (freshness) {
    case 'FRESH':
      return '<span class="badge badge-fresh">Atualizado</span>';
    case 'RECENT':
      return '<span class="badge badge-recent">Recente</span>';
    case 'STALE':
      return '<span class="badge badge-stale">Dados antigos (&gt;24h)</span>';
    default:
      return '<span class="badge badge-unavailable">Sem informações</span>';
  }
}

function computeEffectiveSellTaxPercent(isPremium, isSellOrder, includeSetupFee = true) {
  const base = isPremium ? 4.0 : 8.0;
  const setup = isSellOrder && includeSetupFee ? 2.5 : 0.0;
  return base + setup;
}

// =========================================================================
// AODP API Client (Same-origin Proxy first -> Direct Host fallback)
// =========================================================================
async function fetchAodpJson(server, apiPath) {
  const proxyUrl = `/api/aodp/${server.hostPrefix}/${apiPath}`;
  const directUrl = `${server.baseUrl}/${apiPath}`;
  const urlsToTry = window.location.protocol === 'file:' ? [directUrl] : [proxyUrl, directUrl];

  let lastError = null;
  for (const url of urlsToTry) {
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 14000);
    try {
      const res = await fetch(url, {
        method: 'GET',
        headers: { Accept: 'application/json' },
        signal: controller.signal,
      });
      clearTimeout(timeout);

      if (!res.ok) {
        const err = new Error(`HTTP ${res.status}`);
        err.status = res.status;
        // If proxy route does not exist (404/405 on static host like GitHub Pages/local), try direct AODP
        if (url === proxyUrl && (res.status === 404 || res.status === 405)) {
          lastError = err;
          continue;
        }
        throw err;
      }

      const contentType = res.headers.get('content-type') || '';
      if (url === proxyUrl && contentType.includes('text/html')) {
        // Static SPA fallback returned index.html instead of JSON -> fall through to directUrl
        continue;
      }

      return await res.json();
    } catch (err) {
      clearTimeout(timeout);
      lastError = err;
      if (url === proxyUrl) continue;
    }
  }

  throw lastError || new Error('Falha de rede');
}

function describeFetchError(err) {
  if (!navigator.onLine) {
    return 'Você está offline. Conecte-se à internet para consultar preços ao vivo do Albion Online Data Project.';
  }
  if (err?.name === 'AbortError') {
    return 'Tempo limite esgotado ao aguardar resposta do Albion Online Data Project. Tente novamente.';
  }
  if (err?.status === 429) {
    return 'Limite de requisições da API Albion Data atingido (HTTP 429). Aguarde alguns segundos e tente novamente.';
  }
  if (err?.status === 404) {
    return 'Item não encontrado na API Albion Online Data Project (HTTP 404).';
  }
  if (err?.status >= 500) {
    return `O servidor do Albion Online Data Project está temporariamente indisponível (HTTP ${err.status}).`;
  }
  return 'Não foi possível conectar diretamente à API Albion Online Data Project neste navegador (rede ou bloqueio CORS em hospedagem estática sem proxy /api/aodp).';
}

function selectBestCityDto(list) {
  if (!list || list.length === 0) return null;
  let best = null;
  let bestScore = -1;
  for (const dto of list) {
    const sell = Number(dto.sell_price_min || 0);
    const buy = Number(dto.buy_price_max || 0);
    const priceBonus = sell > 0 || buy > 0 ? 1 : 0;
    const latestMillis = Math.max(
      parseUtcDateMillis(dto.sell_price_min_date) || 0,
      parseUtcDateMillis(dto.buy_price_max_date) || 0
    );
    const score = priceBonus * 10_000_000_000_000 + latestMillis;
    if (score > bestScore) {
      bestScore = score;
      best = dto;
    }
  }
  return best;
}

function buildQuote(city, dto, nowMillis) {
  if (!dto) {
    return {
      city,
      sellPriceMin: 0,
      sellPriceMinDateIso: null,
      sellUpdatedAtMillis: null,
      sellAgeMinutes: null,
      buyPriceMax: 0,
      buyPriceMaxDateIso: null,
      buyUpdatedAtMillis: null,
      buyAgeMinutes: null,
      freshness: 'UNAVAILABLE',
    };
  }
  const sellPrice = Number(dto.sell_price_min || 0);
  const buyPrice = Number(dto.buy_price_max || 0);
  const validSell = sellPrice > 0;
  const validBuy = buyPrice > 0;
  const sellMillis = validSell ? parseUtcDateMillis(dto.sell_price_min_date) : null;
  const buyMillis = validBuy ? parseUtcDateMillis(dto.buy_price_max_date) : null;
  const sellAge = sellMillis != null ? Math.max(0, Math.floor((nowMillis - sellMillis) / 60000)) : null;
  const buyAge = buyMillis != null ? Math.max(0, Math.floor((nowMillis - buyMillis) / 60000)) : null;
  return {
    city,
    sellPriceMin: validSell ? sellPrice : 0,
    sellPriceMinDateIso: validSell ? dto.sell_price_min_date : null,
    sellUpdatedAtMillis: sellMillis,
    sellAgeMinutes: sellAge,
    buyPriceMax: validBuy ? buyPrice : 0,
    buyPriceMaxDateIso: validBuy ? dto.buy_price_max_date : null,
    buyUpdatedAtMillis: buyMillis,
    buyAgeMinutes: buyAge,
    freshness: computeFreshness(validSell, validBuy, sellAge, buyAge),
  };
}

function aggregateHistoryPoints(historyResponses) {
  const buckets = new Map();
  for (const citySeries of historyResponses || []) {
    for (const pt of citySeries.data || []) {
      const avg = Number(pt.avg_price || 0);
      const count = Math.max(1, Number(pt.item_count || 1));
      if (avg <= 0 || !pt.timestamp) continue;
      const key = pt.timestamp.slice(0, 13);
      if (!buckets.has(key)) buckets.set(key, []);
      buckets.get(key).push({ timestamp: pt.timestamp, avgPrice: avg, itemCount: count });
    }
  }
  return Array.from(buckets.entries())
    .sort((a, b) => a[0].localeCompare(b[0]))
    .slice(-24)
    .map(([, list]) => {
      const totalCount = list.reduce((acc, x) => acc + x.itemCount, 0);
      const weightedAvg = Math.round(
        list.reduce((acc, x) => acc + x.avgPrice * x.itemCount, 0) / Math.max(1, totalCount)
      );
      return {
        timestampIso: list[0].timestamp,
        avgPrice: weightedAvg,
        itemCount: totalCount,
      };
    });
}

// =========================================================================
// Persistence Helpers (Server, Favorites, Offline Snapshot Cache)
// =========================================================================
function loadJsonStorage(key, fallback) {
  try {
    const raw = localStorage.getItem(key);
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
}

function saveJsonStorage(key, value) {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // ignore quota errors
  }
}

function getCacheKey(serverId, fullItemId, quality) {
  return `${serverId}::${fullItemId}::${quality}`;
}

function saveMarketSnapshot(serverId, fullItemId, quality, comparison) {
  const all = loadJsonStorage(STORAGE_KEYS.cache, {});
  all[getCacheKey(serverId, fullItemId, quality)] = {
    savedAtMillis: comparison.fetchedAtMillis,
    quotesRaw: comparison.quotes.map((q) => ({
      cityId: q.city.id,
      sellPriceMin: q.sellPriceMin,
      sellPriceMinDateIso: q.sellPriceMinDateIso,
      buyPriceMax: q.buyPriceMax,
      buyPriceMaxDateIso: q.buyPriceMaxDateIso,
    })),
  };
  // Keep cache bounded to 40 recent lookups
  const keys = Object.keys(all);
  if (keys.length > 40) {
    keys.sort((a, b) => (all[a].savedAtMillis || 0) - (all[b].savedAtMillis || 0));
    delete all[keys[0]];
  }
  saveJsonStorage(STORAGE_KEYS.cache, all);
}

function loadMarketSnapshot(server, fullItemId, displayName, quality) {
  const all = loadJsonStorage(STORAGE_KEYS.cache, {});
  const entry = all[getCacheKey(server.id, fullItemId, quality)];
  if (!entry) return null;
  const now = Date.now();
  const quotes = ALBION_CITIES.map((city) => {
    const r = (entry.quotesRaw || []).find((x) => x.cityId === city.id);
    if (!r) return buildQuote(city, null, now);
    return buildQuote(
      city,
      {
        sell_price_min: r.sellPriceMin,
        sell_price_min_date: r.sellPriceMinDateIso,
        buy_price_max: r.buyPriceMax,
        buy_price_max_date: r.buyPriceMaxDateIso,
      },
      now
    );
  });
  const sellQuotes = quotes.filter((q) => q.sellPriceMin > 0);
  const bestBuyQuote = sellQuotes.length ? [...sellQuotes].sort((a, b) => a.sellPriceMin - b.sellPriceMin)[0] : null;
  const bestSellQuote = sellQuotes.length ? [...sellQuotes].sort((a, b) => b.sellPriceMin - a.sellPriceMin)[0] : null;
  return {
    fullItemId,
    displayNamePt: displayName,
    quality,
    server,
    quotes,
    bestBuyQuote,
    bestSellQuote,
    fetchedAtMillis: entry.savedAtMillis,
    isFromCache: true,
    historyPoints: [],
  };
}

// =========================================================================
// Application Store
// =========================================================================
const defaultBag = findByBaseId('T4_BAG') || CATALOG_ITEMS[0];

const state = {
  activeTab: 'market',
  server: ALBION_SERVERS.find((s) => s.id === loadJsonStorage(STORAGE_KEYS.server, 'AMERICAS')) || ALBION_SERVERS[0],
  goldPrice: null,
  favorites: loadJsonStorage(STORAGE_KEYS.favorites, []),

  market: {
    searchQuery: '',
    selectedItem: defaultBag,
    customItemId: null,
    tier: 4,
    enchantment: 0,
    quality: 1,
    loading: false,
    error: null,
    data: null,
  },

  opportunities: {
    scope: 'POPULAR',
    tier: 5,
    isPremium: loadJsonStorage(STORAGE_KEYS.premium, true),
    hideStaleOver24h: loadJsonStorage(STORAGE_KEYS.hideStale, true),
    sortBy: 'PROFIT',
    loading: false,
    error: null,
    items: [],
    scannedAtMillis: null,
  },

  calculators: {
    activeSubTab: 'PROFIT',
    profit: {
      linkedItemName: null,
      linkedRouteLabel: null,
      buyPrice: '',
      sellPrice: '',
      quantity: '1',
      extraCost: '0',
      isPremium: true,
      isSellOrder: true,
      isBuyOrder: false,
      customTax: '',
    },
    crafting: {
      selectedItem: defaultBag,
      tier: 4,
      enchantment: 0,
      city: ALBION_CITIES[1], // Martlock
      quantity: '10',
      returnRate: 15.2,
      stationFee: '350',
      isPremium: true,
      includeSellOrderTax: true,
      materials: [],
      outputApiPrice: 0,
      outputFreshness: 'UNAVAILABLE',
      outputAgeMinutes: null,
      manualOutputPrice: '',
      loading: false,
      error: null,
    },
  },

  catalog: {
    searchQuery: '',
    category: 'ALL',
    tier: 4,
  },

  favoritesView: {
    loading: false,
    error: null,
    liveSummary: {}, // fullItemId -> { bestBuyPrice, bestBuyCity, bestSellPrice, bestSellCity, freshness }
  },
};

// =========================================================================
// Data Fetching Operations
// =========================================================================
async function refreshGoldPrice() {
  try {
    const data = await fetchAodpJson(state.server, 'api/v2/stats/gold.json?count=1');
    const first = Array.isArray(data) ? data[0] : null;
    if (first && Number(first.price) > 0) {
      const ms = parseUtcDateMillis(first.timestamp);
      state.goldPrice = {
        priceSilver: Number(first.price),
        ageMinutes: ms ? Math.max(0, Math.floor((Date.now() - ms) / 60000)) : null,
      };
    } else {
      state.goldPrice = null;
    }
  } catch {
    state.goldPrice = null;
  }
  renderTopBar();
}

function getActiveMarketItemInfo() {
  const m = state.market;
  if (m.customItemId) {
    return {
      fullItemId: m.customItemId,
      displayNamePt: resolveDisplayNamePt(m.customItemId),
      catalogItem: findByFullId(m.customItemId),
      tier: Number((m.customItemId.match(/^T(\d)_/) || [])[1]) || 4,
      enchantment: m.customItemId.includes('@') ? Number(m.customItemId.split('@')[1]) || 0 : 0,
    };
  }
  const fullId = buildFullId(m.selectedItem, m.tier, m.enchantment);
  return {
    fullItemId: fullId,
    displayNamePt: displayNamePt(m.selectedItem, m.tier, m.enchantment),
    catalogItem: m.selectedItem,
    tier: m.tier,
    enchantment: m.enchantment,
  };
}

async function fetchMarketComparison() {
  const info = getActiveMarketItemInfo();
  const quality = state.market.quality;
  const server = state.server;
  const locations = ALBION_CITIES.map((c) => c.apiName).join(',');

  state.market.loading = true;
  state.market.error = null;
  renderMarketTab();

  try {
    const encodedLocations = encodeURIComponent(locations);
    const pricesPath = `api/v2/stats/prices/${encodeURIComponent(info.fullItemId)}.json?locations=${encodedLocations}&qualities=${quality}`;
    const historyPath = `api/v2/stats/history/${encodeURIComponent(info.fullItemId)}.json?locations=${encodedLocations}&qualities=${quality}&time-scale=24`;

    const [dtos, historyRes] = await Promise.all([
      fetchAodpJson(server, pricesPath),
      fetchAodpJson(server, historyPath).catch(() => []),
    ]);

    const now = Date.now();
    const grouped = new Map();
    for (const dto of Array.isArray(dtos) ? dtos : []) {
      const k = (dto.city || '').toLowerCase();
      if (!grouped.has(k)) grouped.set(k, []);
      grouped.get(k).push(dto);
    }

    const quotes = ALBION_CITIES.map((city) => {
      const bestDto = selectBestCityDto(grouped.get(city.apiName.toLowerCase()));
      return buildQuote(city, bestDto, now);
    });

    const sellQuotes = quotes.filter((q) => q.sellPriceMin > 0);
    const bestBuyQuote = sellQuotes.length ? [...sellQuotes].sort((a, b) => a.sellPriceMin - b.sellPriceMin)[0] : null;
    const bestSellQuote = sellQuotes.length ? [...sellQuotes].sort((a, b) => b.sellPriceMin - a.sellPriceMin)[0] : null;

    const comparison = {
      fullItemId: info.fullItemId,
      displayNamePt: info.displayNamePt,
      quality,
      server,
      quotes,
      bestBuyQuote,
      bestSellQuote,
      fetchedAtMillis: now,
      isFromCache: false,
      historyPoints: aggregateHistoryPoints(historyRes),
    };

    saveMarketSnapshot(server.id, info.fullItemId, quality, comparison);
    state.market.data = comparison;
    state.market.loading = false;
    state.market.error = null;
  } catch (err) {
    const cached = loadMarketSnapshot(server, info.fullItemId, info.displayNamePt, quality);
    state.market.loading = false;
    if (cached) {
      state.market.data = cached;
      state.market.error = null;
    } else {
      state.market.data = null;
      state.market.error = describeFetchError(err);
    }
  }

  renderMarketTab();
}

async function fetchBatchPrices(server, itemIds, quality = 1) {
  const uniqueIds = [...new Set(itemIds)];
  if (uniqueIds.length === 0) return {};
  const locations = encodeURIComponent(ALBION_CITIES.map((c) => c.apiName).join(','));
  const allDtos = [];

  for (let i = 0; i < uniqueIds.length; i += 25) {
    const chunk = uniqueIds.slice(i, i + 25).map(encodeURIComponent).join(',');
    const path = `api/v2/stats/prices/${chunk}.json?locations=${locations}&qualities=${quality}`;
    const res = await fetchAodpJson(server, path);
    if (Array.isArray(res)) allDtos.push(...res);
  }

  const now = Date.now();
  const byItem = new Map();
  for (const dto of allDtos) {
    const id = dto.item_id;
    if (!byItem.has(id)) byItem.set(id, []);
    byItem.get(id).push(dto);
  }

  const result = {};
  for (const id of uniqueIds) {
    const list = byItem.get(id) || [];
    const byCity = new Map();
    for (const dto of list) {
      const key = (dto.city || '').toLowerCase();
      if (!byCity.has(key)) byCity.set(key, []);
      byCity.get(key).push(dto);
    }
    result[id] = ALBION_CITIES.map((city) => buildQuote(city, selectBestCityDto(byCity.get(city.apiName.toLowerCase())), now));
  }
  return result;
}

function buildOpportunityCandidates(scope, tier) {
  if (scope === 'POPULAR') {
    const gear = CATALOG_ITEMS.filter((i) => i.category === 'WEAPONS' || i.category === 'ARMORS')
      .slice(0, 12)
      .map((i) => ({ fullId: buildFullId(i, tier, 0), item: i }));
    const res = CATALOG_ITEMS.filter((i) => i.category === 'RESOURCES' && i.subCategoryPt === 'Refinado')
      .map((i) => ({ fullId: buildFullId(i, tier, 0), item: i }));
    const cons = CATALOG_ITEMS.filter((i) => i.category === 'CONSUMABLES')
      .slice(0, 6)
      .map((i) => ({ fullId: buildFullId(i, i.defaultTier, 0), item: i }));
    const seen = new Set();
    return [...gear, ...res, ...cons].filter((c) => (seen.has(c.fullId) ? false : seen.add(c.fullId)));
  }
  if (scope === 'RESOURCES') {
    return CATALOG_ITEMS.filter((i) => i.category === 'RESOURCES').map((i) => ({
      fullId: buildFullId(i, tier, 0),
      item: i,
    }));
  }
  if (scope === 'GEAR') {
    return CATALOG_ITEMS.filter((i) => i.category === 'WEAPONS' || i.category === 'ARMORS')
      .slice(0, 24)
      .map((i) => ({ fullId: buildFullId(i, tier, 0), item: i }));
  }
  if (scope === 'CONSUMABLES') {
    return CATALOG_ITEMS.filter((i) => i.category === 'CONSUMABLES').map((i) => ({
      fullId: buildFullId(i, i.defaultTier, 0),
      item: i,
    }));
  }
  // FAVORITES
  return state.favorites
    .map((f) => {
      const found = findByBaseId(f.baseId) || findByFullId(f.fullItemId);
      return found ? { fullId: f.fullItemId, item: found } : null;
    })
    .filter(Boolean);
}

async function scanOpportunities() {
  const opp = state.opportunities;
  const candidates = buildOpportunityCandidates(opp.scope, opp.tier);
  if (candidates.length === 0) {
    opp.loading = false;
    opp.error = null;
    opp.items = [];
    opp.scannedAtMillis = Date.now();
    renderOpportunitiesTab();
    return;
  }

  opp.loading = true;
  opp.error = null;
  renderOpportunitiesTab();

  try {
    const ids = candidates.map((c) => c.fullId);
    const batch = await fetchBatchPrices(state.server, ids, 1);
    const taxPercent = computeEffectiveSellTaxPercent(opp.isPremium, true, true);
    const bestPerItem = [];

    for (const { fullId, item } of candidates) {
      const quotes = batch[fullId] || [];
      let bestRoute = null;

      for (const buyQ of quotes) {
        if (buyQ.sellPriceMin <= 0) continue;
        const buyFresh = freshnessFromAge(buyQ.sellAgeMinutes);
        if (opp.hideStaleOver24h && buyFresh === 'STALE') continue;

        for (const sellQ of quotes) {
          if (sellQ.city.id === buyQ.city.id || sellQ.sellPriceMin <= 0) continue;
          const sellFresh = freshnessFromAge(sellQ.sellAgeMinutes);
          if (opp.hideStaleOver24h && sellFresh === 'STALE') continue;

          const taxAmount = Math.round((sellQ.sellPriceMin * taxPercent) / 100);
          const netProfit = sellQ.sellPriceMin - taxAmount - buyQ.sellPriceMin;
          if (netProfit <= 0) continue;

          const roiPercent = (netProfit / buyQ.sellPriceMin) * 100;
          if (!bestRoute || netProfit > bestRoute.netProfit) {
            bestRoute = {
              fullItemId: fullId,
              displayNamePt: resolveDisplayNamePt(fullId),
              category: item.category,
              buyCity: buyQ.city,
              sellCity: sellQ.city,
              buyPrice: buyQ.sellPriceMin,
              sellPrice: sellQ.sellPriceMin,
              taxAmount,
              netProfit,
              roiPercent,
              buyFreshness: buyFresh,
              sellFreshness: sellFresh,
              buyAgeMinutes: buyQ.sellAgeMinutes,
              sellAgeMinutes: sellQ.sellAgeMinutes,
            };
          }
        }
      }
      if (bestRoute) bestPerItem.push(bestRoute);
    }

    opp.items = sortOpportunities(bestPerItem, opp.sortBy);
    opp.scannedAtMillis = Date.now();
    opp.loading = false;
    opp.error = null;
  } catch (err) {
    opp.loading = false;
    opp.error = describeFetchError(err);
  }

  renderOpportunitiesTab();
}

function sortOpportunities(list, sortBy) {
  return [...list].sort((a, b) => (sortBy === 'ROI' ? b.roiPercent - a.roiPercent : b.netProfit - a.netProfit));
}

async function fetchCraftingPrices() {
  const c = state.calculators.crafting;
  const ingredients = resolveIngredientsForCraft(c.selectedItem, c.tier, c.enchantment);
  const outputId = buildFullId(c.selectedItem, c.tier, c.enchantment);
  const allIds = [...new Set([...ingredients.map((i) => i.materialFullId), outputId])];

  c.loading = true;
  c.error = null;
  renderCalculatorsTab();

  const existingManual = new Map(c.materials.map((m) => [m.materialFullId, m.manualPrice]));

  try {
    const batch = await fetchBatchPrices(state.server, allIds, 1);
    const outQuote = (batch[outputId] || []).find((q) => q.city.id === c.city.id);

    c.materials = ingredients.map((ing) => {
      const q = (batch[ing.materialFullId] || []).find((x) => x.city.id === c.city.id);
      return {
        materialFullId: ing.materialFullId,
        materialNamePt: ing.materialNamePt,
        baseQuantityPerUnit: ing.quantity,
        apiUnitPrice: q?.sellPriceMin || 0,
        apiFreshness: q?.freshness || 'UNAVAILABLE',
        apiAgeMinutes: q?.sellAgeMinutes ?? null,
        manualPrice: existingManual.get(ing.materialFullId) || '',
      };
    });
    c.outputApiPrice = outQuote?.sellPriceMin || 0;
    c.outputFreshness = outQuote?.freshness || 'UNAVAILABLE';
    c.outputAgeMinutes = outQuote?.sellAgeMinutes ?? null;
    c.loading = false;
    c.error = null;
  } catch (err) {
    c.materials = ingredients.map((ing) => ({
      materialFullId: ing.materialFullId,
      materialNamePt: ing.materialNamePt,
      baseQuantityPerUnit: ing.quantity,
      apiUnitPrice: 0,
      apiFreshness: 'UNAVAILABLE',
      apiAgeMinutes: null,
      manualPrice: existingManual.get(ing.materialFullId) || '',
    }));
    c.outputApiPrice = 0;
    c.outputFreshness = 'UNAVAILABLE';
    c.outputAgeMinutes = null;
    c.loading = false;
    c.error = describeFetchError(err);
  }

  renderCalculatorsTab();
}

async function refreshFavoritesPrices() {
  const fv = state.favoritesView;
  if (state.favorites.length === 0) {
    fv.loading = false;
    fv.error = null;
    fv.liveSummary = {};
    renderFavoritesTab();
    return;
  }

  fv.loading = true;
  fv.error = null;
  renderFavoritesTab();

  try {
    const ids = state.favorites.map((f) => f.fullItemId);
    const batch = await fetchBatchPrices(state.server, ids, 1);
    const summary = {};
    for (const id of ids) {
      const quotes = batch[id] || [];
      const sells = quotes.filter((q) => q.sellPriceMin > 0).sort((a, b) => a.sellPriceMin - b.sellPriceMin);
      const buys = quotes.filter((q) => q.buyPriceMax > 0).sort((a, b) => b.buyPriceMax - a.buyPriceMax);
      summary[id] = {
        bestSellQuote: sells[0] || null,
        bestBuyQuote: buys[0] || null,
      };
    }
    fv.liveSummary = summary;
    fv.loading = false;
    fv.error = null;
  } catch (err) {
    fv.loading = false;
    fv.error = describeFetchError(err);
  }
  renderFavoritesTab();
}

// =========================================================================
// Favorites Actions
// =========================================================================
function isFavoriteId(fullItemId) {
  return state.favorites.some((f) => f.fullItemId === fullItemId);
}

function toggleFavorite({ fullItemId, baseId, displayNamePt, category, tier, enchantment, quality = 1 }) {
  const exists = isFavoriteId(fullItemId);
  if (exists) {
    state.favorites = state.favorites.filter((f) => f.fullItemId !== fullItemId);
    showToast(`${displayNamePt} removido dos favoritos.`);
  } else {
    state.favorites = [
      {
        fullItemId,
        baseId,
        displayNamePt,
        category,
        tier,
        enchantment,
        quality,
        addedAt: Date.now(),
      },
      ...state.favorites,
    ];
    showToast(`${displayNamePt} salvo nos favoritos.`);
  }
  saveJsonStorage(STORAGE_KEYS.favorites, state.favorites);
  updateFavBadges();
  renderMarketTab();
  renderItemsTab();
  renderFavoritesTab();
}

function updateFavBadges() {
  const count = state.favorites.length;
  for (const id of ['fav-badge-rail', 'fav-badge-bottom']) {
    const el = document.getElementById(id);
    if (!el) continue;
    el.textContent = String(count);
    el.classList.toggle('hidden', count === 0);
  }
}

// =========================================================================
// Navigation & UI Helpers
// =========================================================================
function switchTab(tab) {
  state.activeTab = tab;
  document.querySelectorAll('.nav-btn').forEach((btn) => {
    btn.classList.toggle('active', btn.dataset.tab === tab);
  });
  document.querySelectorAll('.tab-panel').forEach((panel) => {
    panel.classList.toggle('active', panel.id === `tab-${tab}`);
  });

  if (tab === 'opportunities' && state.opportunities.scannedAtMillis === null && !state.opportunities.loading) {
    scanOpportunities();
  } else if (tab === 'calculators' && state.calculators.crafting.materials.length === 0 && !state.calculators.crafting.loading) {
    fetchCraftingPrices();
  } else if (tab === 'favorites') {
    refreshFavoritesPrices();
  }
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

let toastTimer = null;
function showToast(msg) {
  const el = document.getElementById('nexus-toast');
  if (!el) return;
  el.textContent = msg;
  el.classList.remove('hidden');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.add('hidden'), 2600);
}

function openModal(id) {
  document.getElementById(id)?.classList.remove('hidden');
}

function closeModal(id) {
  document.getElementById(id)?.classList.add('hidden');
}

// =========================================================================
// Rendering: Topbar & Server Modal
// =========================================================================
function renderTopBar() {
  document.getElementById('server-pill-name').textContent = state.server.displayName;
  document.getElementById('server-pill-tag').textContent = state.server.regionTag;
  const goldEl = document.getElementById('gold-price-value');
  if (state.goldPrice) {
    goldEl.textContent = `${numberFmt.format(state.goldPrice.priceSilver)} pratas`;
  } else {
    goldEl.textContent = 'Indisponível';
  }
}

function renderServerModal() {
  const list = document.getElementById('server-options-list');
  list.innerHTML = ALBION_SERVERS.map((srv) => {
    const active = srv.id === state.server.id;
    return `
      <button type="button" class="server-option ${active ? 'active' : ''}" data-select-server="${srv.id}">
        <div>
          <div style="font-weight:700;font-size:0.95rem">${escapeHtml(srv.displayName)} <span class="server-tag">${escapeHtml(srv.regionTag)}</span></div>
          <div class="mono" style="font-size:0.74rem;color:var(--text-secondary);margin-top:4px">${escapeHtml(srv.hostPrefix)}.albion-online-data.com</div>
        </div>
        <span style="font-weight:700;color:${active ? 'var(--gold-bright)' : 'var(--text-muted)'}">${active ? 'Ativo' : 'Selecionar'}</span>
      </button>
    `;
  }).join('');
}

// =========================================================================
// Rendering: TAB 1 — MERCADO
// =========================================================================
function getMarketSuggestions(query) {
  const q = query.trim().toLowerCase();
  if (!q) return [];
  return CATALOG_ITEMS.filter(
    (it) =>
      it.namePt.toLowerCase().includes(q) ||
      it.subCategoryPt.toLowerCase().includes(q) ||
      it.baseId.toLowerCase().includes(q)
  ).slice(0, 6);
}

function renderMarketSuggestionsHtml(query) {
  const suggestions = getMarketSuggestions(query);
  if (suggestions.length === 0) return '';
  return `<div class="suggestions-list">
    ${suggestions
      .map(
        (it) => `
        <button type="button" class="suggestion-item" data-pick-item="${escapeHtml(it.baseId)}">
          <img class="item-thumb" src="${renderIconUrl(buildFullId(it, it.defaultTier, 0), 1)}" alt="" loading="lazy" onerror="this.style.opacity='0.25'" />
          <div>
            <div style="font-weight:700;font-size:0.85rem">${escapeHtml(it.namePt)}</div>
            <div style="font-size:0.72rem;color:var(--text-secondary)">${escapeHtml(it.subCategoryPt)} · ${escapeHtml(it.baseId)}</div>
          </div>
        </button>
      `
      )
      .join('')}
  </div>`;
}

function updateMarketSearchSuggestionsUi() {
  const q = state.market.searchQuery;
  const looksLikeCustomId = /^T\d_[A-Z0-9_]+(@[1-3])?$/i.test(q.trim());
  const btnSlot = document.getElementById('market-lookup-btn-slot');
  if (btnSlot) {
    btnSlot.innerHTML = looksLikeCustomId
      ? `<button type="button" class="btn btn-gold btn-sm" id="market-lookup-id-btn">Consultar ID</button>`
      : '';
  }
  const sugSlot = document.getElementById('market-suggestions-slot');
  if (sugSlot) {
    sugSlot.innerHTML = renderMarketSuggestionsHtml(q);
  }
}

function renderMarketTab() {
  const container = document.getElementById('market-view');
  const m = state.market;
  const info = getActiveMarketItemInfo();
  const isFav = isFavoriteId(info.fullItemId);
  const looksLikeCustomId = /^T\d_[A-Z0-9_]+(@[1-3])?$/i.test(m.searchQuery.trim());

  const tierChips = [];
  const minT = info.catalogItem ? info.catalogItem.minTier : 4;
  const maxT = info.catalogItem ? info.catalogItem.maxTier : 8;
  for (let t = minT; t <= maxT; t++) {
    tierChips.push(`<button type="button" class="chip ${info.tier === t && !m.customItemId ? 'active' : ''}" data-market-tier="${t}">T${t}</button>`);
  }

  const supportsEnch = info.catalogItem ? info.catalogItem.supportsEnchantment : true;
  const enchChips = supportsEnch
    ? [0, 1, 2, 3]
        .map(
          (e) =>
            `<button type="button" class="chip ${info.enchantment === e && !m.customItemId ? 'active' : ''}" data-market-ench="${e}">.${e}</button>`
        )
        .join('')
    : '';

  const supportsQual = info.catalogItem ? info.catalogItem.supportsQuality : true;
  const qualChips = supportsQual
    ? [1, 2, 3, 4, 5]
        .map(
          (qual) =>
            `<button type="button" class="chip ${m.quality === qual ? 'active' : ''}" data-market-qual="${qual}">${escapeHtml(QUALITY_NAMES_PT[qual])}</button>`
        )
        .join('')
    : '';

  let resultsHtml = '';
  if (m.loading) {
    resultsHtml = `
      <div class="stack">
        <div class="skeleton"></div>
        <div class="quotes-grid">${'<div class="skeleton"></div>'.repeat(6)}</div>
      </div>
    `;
  } else if (m.error) {
    resultsHtml = `
      <div class="alert-banner alert-error">
        <strong>Falha ao consultar API Albion Online Data Project</strong>
        <div style="margin-top:6px">${escapeHtml(m.error)}</div>
        <div style="margin-top:10px">
          <button type="button" class="btn btn-outline btn-sm" id="market-retry-btn">Tentar novamente</button>
        </div>
      </div>
    `;
  } else if (m.data) {
    const d = m.data;
    const anyQuoteHasData = d.quotes.some((qt) => qt.sellPriceMin > 0 || qt.buyPriceMax > 0);
    const cacheNotice = d.isFromCache
      ? `<div class="alert-banner alert-warning">Exibindo snapshot em cache local de <strong>${escapeHtml(formatDateTimePt(d.fetchedAtMillis))}</strong> (${escapeHtml(d.server.displayName)}). Conecte-se para atualizar ao vivo.</div>`
      : '';
    const emptyNotice = !anyQuoteHasData
      ? `<div class="alert-banner alert-warning">A API oficial respondeu sem ordens registradas para <strong>${escapeHtml(d.fullItemId)}</strong> no servidor <strong>${escapeHtml(d.server.displayName)}</strong>. Nenhum preço foi inventado.</div>`
      : '';

    const spread =
      d.bestBuyQuote && d.bestSellQuote && d.bestSellQuote.sellPriceMin > d.bestBuyQuote.sellPriceMin
        ? d.bestSellQuote.sellPriceMin - d.bestBuyQuote.sellPriceMin
        : 0;

    const kpisHtml = `
      <div class="kpi-grid">
        <div class="kpi-box">
          <div class="kpi-label">Menor Preço de Venda</div>
          <div class="kpi-value text-profit">${d.bestBuyQuote ? escapeHtml(formatSilver(d.bestBuyQuote.sellPriceMin)) : 'Sem informações'}</div>
          <div class="kpi-sub">${d.bestBuyQuote ? escapeHtml(d.bestBuyQuote.city.displayName) : 'Nenhuma cidade'}</div>
        </div>
        <div class="kpi-box">
          <div class="kpi-label">Maior Preço de Venda</div>
          <div class="kpi-value text-gold">${d.bestSellQuote ? escapeHtml(formatSilver(d.bestSellQuote.sellPriceMin)) : 'Sem informações'}</div>
          <div class="kpi-sub">${d.bestSellQuote ? escapeHtml(d.bestSellQuote.city.displayName) : 'Nenhuma cidade'}</div>
        </div>
        <div class="kpi-box">
          <div class="kpi-label">Diferença Bruta (Spread)</div>
          <div class="kpi-value text-blue">${spread > 0 ? escapeHtml(formatSilver(spread)) : 'Sem spread'}</div>
          <div class="kpi-sub">Atualizado ${escapeHtml(formatDateTimePt(d.fetchedAtMillis))}</div>
        </div>
      </div>
    `;

    const actionButtonsHtml = `
      <div class="chip-row">
        ${
          d.bestBuyQuote && d.bestSellQuote
            ? `<button type="button" class="btn btn-gold btn-sm" id="market-to-profit-btn">Simular Lucro (${escapeHtml(d.bestBuyQuote.city.shortCode)} → ${escapeHtml(d.bestSellQuote.city.shortCode)})</button>`
            : ''
        }
        ${
          info.catalogItem?.craftingRecipe
            ? `<button type="button" class="btn btn-outline btn-sm" id="market-to-craft-btn">Abrir no Crafting</button>`
            : ''
        }
      </div>
    `;

    const quotesHtml = `
      <div class="quotes-grid">
        ${d.quotes
          .map((qt) => {
            const sellDateStr = qt.sellUpdatedAtMillis
              ? `${formatDateTimePt(qt.sellUpdatedAtMillis)} (${formatAgePt(qt.sellAgeMinutes)})`
              : 'Sem data';
            const buyDateStr = qt.buyUpdatedAtMillis
              ? `${formatDateTimePt(qt.buyUpdatedAtMillis)} (${formatAgePt(qt.buyAgeMinutes)})`
              : 'Sem data';
            return `
              <article class="city-card" style="--city-color:${qt.city.color}">
                <div class="city-card-top">
                  <div class="city-name-wrap">
                    <span class="city-code">${escapeHtml(qt.city.shortCode)}</span>
                    <span>${escapeHtml(qt.city.displayName)}</span>
                  </div>
                  ${freshnessBadgeHtml(qt.freshness)}
                </div>
                <div class="quote-prices-row">
                  <div class="quote-col">
                    <div class="quote-col-label">Venda Mínima (Sell Order)</div>
                    <div class="quote-col-price ${qt.sellPriceMin > 0 ? 'text-gold' : 'text-muted'}">${qt.sellPriceMin > 0 ? escapeHtml(formatSilver(qt.sellPriceMin)) : 'Sem informações'}</div>
                    <div class="quote-col-date">${escapeHtml(sellDateStr)}</div>
                  </div>
                  <div class="quote-col">
                    <div class="quote-col-label">Compra Máxima (Buy Order)</div>
                    <div class="quote-col-price ${qt.buyPriceMax > 0 ? 'text-blue' : 'text-muted'}">${qt.buyPriceMax > 0 ? escapeHtml(formatSilver(qt.buyPriceMax)) : 'Sem informações'}</div>
                    <div class="quote-col-date">${escapeHtml(buyDateStr)}</div>
                  </div>
                </div>
              </article>
            `;
          })
          .join('')}
      </div>
    `;

    const chartCardHtml =
      d.historyPoints && d.historyPoints.length > 1
        ? `
          <div class="nexus-card">
            <div class="section-header" style="margin-bottom:8px">
              <div>
                <h3 class="section-title" style="font-size:0.96rem">Histórico Recente de Preços (24h)</h3>
                <p class="section-subtitle">Média ponderada real nas 6 cidades · ${d.historyPoints.length} pontos</p>
              </div>
            </div>
            <div class="chart-canvas-wrap">
              <canvas id="market-history-canvas"></canvas>
            </div>
          </div>
        `
        : '';

    resultsHtml = `${cacheNotice}${emptyNotice}${kpisHtml}${actionButtonsHtml}${quotesHtml}${chartCardHtml}`;
  }

  container.innerHTML = `
    <div class="stack">
      <div class="medieval-card stack">
        <div class="section-header">
          <div>
            <h2 class="section-title">Comparador de Mercado Real</h2>
            <p class="section-subtitle">Preços ao vivo em Bridgewatch, Martlock, Thetford, Fort Sterling, Lymhurst e Caerleon</p>
          </div>
          <button type="button" class="btn btn-primary btn-sm" id="market-refresh-btn">Atualizar API</button>
        </div>

        <div class="search-bar-row">
          <input id="market-search-input" type="search" class="nexus-input" value="${escapeHtml(m.searchQuery)}" placeholder="Pesquisar item em português ou ID oficial (ex: T4_BAG, Bolsa, Espada)..." />
          <span id="market-lookup-btn-slot">${looksLikeCustomId ? `<button type="button" class="btn btn-gold btn-sm" id="market-lookup-id-btn">Consultar ID</button>` : ''}</span>
        </div>

        <div id="market-suggestions-slot">${renderMarketSuggestionsHtml(m.searchQuery)}</div>

        <div class="item-hero">
          <div class="item-hero-left">
            <img class="item-thumb item-thumb-lg" src="${renderIconUrl(info.fullItemId, m.quality)}" alt="${escapeHtml(info.displayNamePt)}" onerror="this.style.opacity='0.25'" />
            <div>
              <div style="font-family:var(--font-heading);font-weight:700;font-size:1.08rem">${escapeHtml(info.displayNamePt)}</div>
              <span class="item-id-badge">${escapeHtml(info.fullItemId)} · ${escapeHtml(state.server.displayName)}</span>
            </div>
          </div>
          <button type="button" class="btn ${isFav ? 'btn-gold' : 'btn-outline'} btn-sm" id="market-fav-btn">
            ${isFav ? '★ Favoritado' : '☆ Favoritar'}
          </button>
        </div>

        <div class="stack" style="gap:8px">
          <div class="chip-row">${tierChips.join('')}</div>
          ${enchChips ? `<div class="chip-row"><span style="font-size:0.75rem;color:var(--text-secondary);align-self:center">Encantamento:</span>${enchChips}</div>` : ''}
          ${qualChips ? `<div class="chip-row"><span style="font-size:0.75rem;color:var(--text-secondary);align-self:center">Qualidade:</span>${qualChips}</div>` : ''}
        </div>
      </div>

      ${resultsHtml}
    </div>
  `;

  if (m.data?.historyPoints?.length > 1) {
    drawHistorySparkline(m.data.historyPoints);
  }
}

function drawHistorySparkline(points) {
  const canvas = document.getElementById('market-history-canvas');
  if (!canvas) return;
  const rect = canvas.parentElement.getBoundingClientRect();
  const dpr = window.devicePixelRatio || 1;
  const w = Math.max(280, rect.width);
  const h = 156;
  canvas.width = w * dpr;
  canvas.height = h * dpr;
  const ctx = canvas.getContext('2d');
  ctx.scale(dpr, dpr);

  const prices = points.map((p) => p.avgPrice);
  const minP = Math.min(...prices);
  const maxP = Math.max(...prices);
  const span = Math.max(1, maxP - minP);

  const padL = 12;
  const padR = 12;
  const padT = 22;
  const padB = 26;
  const plotW = w - padL - padR;
  const plotH = h - padT - padB;

  const coords = points.map((pt, idx) => {
    const x = padL + (idx / Math.max(1, points.length - 1)) * plotW;
    const y = padT + (1 - (pt.avgPrice - minP) / span) * plotH;
    return { x, y, pt };
  });

  // Grid line
  ctx.strokeStyle = 'rgba(42, 57, 85, 0.55)';
  ctx.lineWidth = 1;
  ctx.beginPath();
  ctx.moveTo(padL, padT + plotH / 2);
  ctx.lineTo(w - padR, padT + plotH / 2);
  ctx.stroke();

  // Area fill
  const grad = ctx.createLinearGradient(0, padT, 0, h - padB);
  grad.addColorStop(0, 'rgba(59, 130, 246, 0.36)');
  grad.addColorStop(1, 'rgba(59, 130, 246, 0.0)');
  ctx.beginPath();
  ctx.moveTo(coords[0].x, h - padB);
  coords.forEach((c) => ctx.lineTo(c.x, c.y));
  ctx.lineTo(coords[coords.length - 1].x, h - padB);
  ctx.closePath();
  ctx.fillStyle = grad;
  ctx.fill();

  // Line
  ctx.beginPath();
  coords.forEach((c, idx) => (idx === 0 ? ctx.moveTo(c.x, c.y) : ctx.lineTo(c.x, c.y)));
  ctx.strokeStyle = '#60A5FA';
  ctx.lineWidth = 2.4;
  ctx.stroke();

  // Endpoints & labels
  ctx.fillStyle = '#FBBF24';
  const last = coords[coords.length - 1];
  ctx.beginPath();
  ctx.arc(last.x, last.y, 4, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = '#94A3B8';
  ctx.font = '11px "JetBrains Mono", monospace';
  ctx.fillText(`Mín: ${numberFmt.format(minP)}`, padL, h - 6);
  const maxText = `Máx: ${numberFmt.format(maxP)}`;
  const maxTextW = ctx.measureText(maxText).width;
  ctx.fillText(maxText, w - padR - maxTextW, 13);
}

// =========================================================================
// Rendering: TAB 2 — OPORTUNIDADES
// =========================================================================
function renderOpportunitiesTab() {
  const container = document.getElementById('opportunities-view');
  const opp = state.opportunities;

  const scopes = [
    ['POPULAR', 'Destaques'],
    ['RESOURCES', 'Recursos'],
    ['GEAR', 'Equipamentos'],
    ['CONSUMABLES', 'Consumíveis'],
    ['FAVORITES', 'Favoritos'],
  ];

  let bodyHtml = '';
  if (opp.loading) {
    bodyHtml = `<div class="cards-grid">${'<div class="skeleton" style="height:132px"></div>'.repeat(6)}</div>`;
  } else if (opp.error) {
    bodyHtml = `
      <div class="alert-banner alert-error">
        <strong>Erro ao varrer oportunidades reais</strong>
        <div style="margin-top:6px">${escapeHtml(opp.error)}</div>
        <button type="button" class="btn btn-outline btn-sm" style="margin-top:10px" id="opp-scan-btn">Tentar novamente</button>
      </div>
    `;
  } else if (opp.items.length === 0) {
    bodyHtml = `
      <div class="alert-banner alert-info">
        Nenhuma oportunidade lucrativa com dados válidos encontrada neste filtro no servidor <strong>${escapeHtml(state.server.displayName)}</strong>. Experimente outro Tier, desmarcar "Ocultar &gt;24h" ou mudar a categoria.
      </div>
    `;
  } else {
    bodyHtml = `
      <div class="cards-grid">
        ${opp.items
          .map(
            (o) => `
            <article class="nexus-card stack" style="gap:10px">
              <div style="display:flex;align-items:center;justify-content:space-between;gap:10px">
                <div style="display:flex;align-items:center;gap:10px;min-width:0">
                  <img class="item-thumb" src="${renderIconUrl(o.fullItemId, 1)}" alt="" loading="lazy" />
                  <div style="min-width:0">
                    <div style="font-weight:700;font-size:0.94rem;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${escapeHtml(o.displayNamePt)}</div>
                    <div class="mono" style="font-size:0.72rem;color:var(--cyan)">${escapeHtml(o.fullItemId)}</div>
                  </div>
                </div>
                <div style="text-align:right;flex-shrink:0">
                  <div class="mono text-profit" style="font-weight:700;font-size:0.98rem">${escapeHtml(formatSignedSilver(o.netProfit))}</div>
                  <div class="mono text-gold" style="font-size:0.74rem">ROI ${o.roiPercent.toFixed(1)}%</div>
                </div>
              </div>

              <div class="quote-prices-row">
                <div class="quote-col" style="border-left:3px solid ${o.buyCity.color}">
                  <div class="quote-col-label">Comprar em ${escapeHtml(o.buyCity.displayName)}</div>
                  <div class="quote-col-price">${escapeHtml(formatSilver(o.buyPrice))}</div>
                  <div class="quote-col-date">${escapeHtml(formatAgePt(o.buyAgeMinutes))}</div>
                </div>
                <div class="quote-col" style="border-left:3px solid ${o.sellCity.color}">
                  <div class="quote-col-label">Vender em ${escapeHtml(o.sellCity.displayName)}</div>
                  <div class="quote-col-price text-gold">${escapeHtml(formatSilver(o.sellPrice))}</div>
                  <div class="quote-col-date">${escapeHtml(formatAgePt(o.sellAgeMinutes))}</div>
                </div>
              </div>

              <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;flex-wrap:wrap">
                <span style="font-size:0.74rem;color:var(--text-secondary)">Taxa: ${escapeHtml(formatSilver(o.taxAmount))}</span>
                <div style="display:flex;gap:8px">
                  <button type="button" class="btn btn-outline btn-sm" data-opp-market="${escapeHtml(o.fullItemId)}">Ver Mercado</button>
                  <button type="button" class="btn btn-gold btn-sm" data-opp-sim="${escapeHtml(o.fullItemId)}">Simular</button>
                </div>
              </div>
            </article>
          `
          )
          .join('')}
      </div>
    `;
  }

  container.innerHTML = `
    <div class="stack">
      <div class="medieval-card stack">
        <div class="section-header">
          <div>
            <h2 class="section-title">Scanner de Oportunidades entre Cidades</h2>
            <p class="section-subtitle">Compara preços reais de venda entre as 6 cidades já descontando imposto de mercado</p>
          </div>
          <button type="button" class="btn btn-primary btn-sm" id="opp-refresh-btn">Varrer Agora</button>
        </div>

        <div class="chip-row">
          ${scopes
            .map(([id, label]) => `<button type="button" class="chip ${opp.scope === id ? 'active' : ''}" data-opp-scope="${id}">${label}</button>`)
            .join('')}
        </div>

        ${
          opp.scope !== 'CONSUMABLES' && opp.scope !== 'FAVORITES'
            ? `<div class="chip-row">
                <span style="font-size:0.76rem;color:var(--text-secondary);align-self:center">Tier:</span>
                ${[4, 5, 6, 7, 8]
                  .map((t) => `<button type="button" class="chip ${opp.tier === t ? 'active' : ''}" data-opp-tier="${t}">T${t}</button>`)
                  .join('')}
              </div>`
            : ''
        }

        <div class="chip-row">
          <label class="toggle-pill"><input type="checkbox" id="opp-premium-toggle" ${opp.isPremium ? 'checked' : ''} /> Premium (Taxa 4% + 2.5%)</label>
          <label class="toggle-pill"><input type="checkbox" id="opp-stale-toggle" ${opp.hideStaleOver24h ? 'checked' : ''} /> Ocultar dados &gt; 24h</label>
          <button type="button" class="chip ${opp.sortBy === 'PROFIT' ? 'active' : ''}" data-opp-sort="PROFIT">Maior Lucro</button>
          <button type="button" class="chip ${opp.sortBy === 'ROI' ? 'active' : ''}" data-opp-sort="ROI">Maior ROI %</button>
        </div>

        ${opp.scannedAtMillis ? `<div style="font-size:0.75rem;color:var(--text-muted)">Última varredura real: ${escapeHtml(formatDateTimePt(opp.scannedAtMillis))} · ${opp.items.length} rotas lucrativas</div>` : ''}
      </div>

      ${bodyHtml}
    </div>
  `;
}

// =========================================================================
// Rendering: TAB 3 — CALCULADORAS (LUCRO + CRAFTING)
// =========================================================================
function renderCalculatorsTab() {
  const container = document.getElementById('calculators-view');
  const sub = state.calculators.activeSubTab;

  container.innerHTML = `
    <div class="stack">
      <div class="segmented-control">
        <button type="button" class="segmented-btn ${sub === 'PROFIT' ? 'active' : ''}" data-calc-sub="PROFIT">Calculadora de Lucro</button>
        <button type="button" class="segmented-btn ${sub === 'CRAFTING' ? 'active' : ''}" data-calc-sub="CRAFTING">Crafting &amp; Refino</button>
      </div>
      ${sub === 'PROFIT' ? renderProfitHtml() : renderCraftingHtml()}
    </div>
  `;
}

function computeProfitMetrics() {
  const p = state.calculators.profit;
  const buyUnit = Number(String(p.buyPrice).replace(/\D/g, '')) || 0;
  const sellUnit = Number(String(p.sellPrice).replace(/\D/g, '')) || 0;
  const qty = Math.max(1, Number(String(p.quantity).replace(/\D/g, '')) || 1);
  const extra = Number(String(p.extraCost).replace(/\D/g, '')) || 0;

  const parsedCustom = parseFloat(String(p.customTax).replace(',', '.'));
  const sellTaxPct =
    Number.isFinite(parsedCustom) && parsedCustom >= 0
      ? parsedCustom
      : computeEffectiveSellTaxPercent(p.isPremium, p.isSellOrder, true);
  const buyFeePct = p.isBuyOrder ? 2.5 : 0.0;

  const grossBuy = buyUnit * qty;
  const buyFee = Math.round((grossBuy * buyFeePct) / 100);
  const totalInv = grossBuy + buyFee + extra;
  const grossRev = sellUnit * qty;
  const sellTax = Math.round((grossRev * sellTaxPct) / 100);
  const totalTaxes = buyFee + sellTax;
  const netProfit = grossRev - sellTax - totalInv;
  const roi = totalInv > 0 ? (netProfit / totalInv) * 100 : 0;
  const margin = grossRev > 0 ? (netProfit / grossRev) * 100 : 0;
  const breakEvenFactor = 1 - sellTaxPct / 100;
  const breakEven = breakEvenFactor > 0 && qty > 0 ? Math.ceil(totalInv / qty / breakEvenFactor) : 0;
  return { p, sellTaxPct, totalInv, totalTaxes, netProfit, roi, margin, breakEven };
}

function renderProfitKpisHtml(metrics) {
  const { p, sellTaxPct, totalInv, totalTaxes, netProfit, roi, margin, breakEven } = metrics;
  return `
    <div class="kpi-grid">
      <div class="kpi-box">
        <div class="kpi-label">Investimento Total</div>
        <div class="kpi-value">${numberFmt.format(totalInv)} pratas</div>
        <div class="kpi-sub">Compra + taxa compra + extras</div>
      </div>
      <div class="kpi-box">
        <div class="kpi-label">Impostos &amp; Taxas</div>
        <div class="kpi-value text-gold">${numberFmt.format(totalTaxes)} pratas</div>
        <div class="kpi-sub">Venda ${sellTaxPct.toFixed(1)}%${p.isBuyOrder ? ' · Compra 2.5%' : ''}</div>
      </div>
      <div class="kpi-box">
        <div class="kpi-label">Lucro Líquido</div>
        <div class="kpi-value ${netProfit >= 0 ? 'text-profit' : 'text-loss'}">${escapeHtml(formatSignedSilver(netProfit))}</div>
        <div class="kpi-sub">Margem líquida: ${margin.toFixed(1)}%</div>
      </div>
      <div class="kpi-box">
        <div class="kpi-label">ROI / Ponto de Equilíbrio</div>
        <div class="kpi-value ${roi >= 0 ? 'text-profit' : 'text-loss'}">${roi.toFixed(1)}%</div>
        <div class="kpi-sub">Venda mín. p/ empatar: ${numberFmt.format(breakEven)}</div>
      </div>
    </div>
  `;
}

function updateProfitLive() {
  const metrics = computeProfitMetrics();
  const taxHint = document.getElementById('profit-tax-hint');
  if (taxHint) taxHint.textContent = `Taxa Personalizada (%) — opcional (atual: ${metrics.sellTaxPct.toFixed(1)}%)`;
  const kpiSlot = document.getElementById('profit-kpis-slot');
  if (kpiSlot) kpiSlot.innerHTML = renderProfitKpisHtml(metrics);
}

function renderProfitHtml() {
  const metrics = computeProfitMetrics();
  const { p, sellTaxPct } = metrics;

  return `
    <div class="stack">
      <div class="medieval-card stack">
        <div class="section-header">
          <div>
            <h2 class="section-title">Calculadora de Lucro e ROI</h2>
            <p class="section-subtitle">${
              p.linkedItemName
                ? `Simulando: ${escapeHtml(p.linkedItemName)} (${escapeHtml(p.linkedRouteLabel || '')})`
                : 'Calcule investimento total, taxas oficiais do mercado, lucro líquido e ROI'
            }</p>
          </div>
          ${p.linkedItemName ? `<button type="button" class="btn btn-outline btn-sm" id="profit-clear-btn">Limpar</button>` : ''}
        </div>

        <div class="form-grid">
          <label class="field-group">
            <span class="field-label">Preço de Compra Unitário (pratas)</span>
            <input id="profit-buy" type="number" inputmode="numeric" min="0" class="nexus-input mono" value="${escapeHtml(p.buyPrice)}" placeholder="Ex: 3341" />
          </label>
          <label class="field-group">
            <span class="field-label">Preço de Venda Unitário (pratas)</span>
            <input id="profit-sell" type="number" inputmode="numeric" min="0" class="nexus-input mono" value="${escapeHtml(p.sellPrice)}" placeholder="Ex: 4850" />
          </label>
          <label class="field-group">
            <span class="field-label">Quantidade</span>
            <input id="profit-qty" type="number" inputmode="numeric" min="1" class="nexus-input mono" value="${escapeHtml(p.quantity)}" />
          </label>
          <label class="field-group">
            <span class="field-label">Custo Extra / Transporte (pratas)</span>
            <input id="profit-extra" type="number" inputmode="numeric" min="0" class="nexus-input mono" value="${escapeHtml(p.extraCost)}" />
          </label>
        </div>

        <div class="chip-row">
          <label class="toggle-pill"><input type="checkbox" id="profit-premium" ${p.isPremium ? 'checked' : ''} /> Premium (4% vs 8%)</label>
          <label class="toggle-pill"><input type="checkbox" id="profit-sell-order" ${p.isSellOrder ? 'checked' : ''} /> Ordem de Venda (+2.5%)</label>
          <label class="toggle-pill"><input type="checkbox" id="profit-buy-order" ${p.isBuyOrder ? 'checked' : ''} /> Ordem de Compra (+2.5%)</label>
        </div>

        <label class="field-group" style="max-width:280px">
          <span id="profit-tax-hint" class="field-label">Taxa Personalizada (%) — opcional (atual: ${sellTaxPct.toFixed(1)}%)</span>
          <input id="profit-custom-tax" type="text" inputmode="decimal" class="nexus-input mono" value="${escapeHtml(p.customTax)}" placeholder="Deixe vazio para padrão" />
        </label>
      </div>

      <div id="profit-kpis-slot">${renderProfitKpisHtml(metrics)}</div>
    </div>
  `;
}

function computeCraftingMetrics() {
  const c = state.calculators.crafting;
  const qty = clamp(Number(String(c.quantity).replace(/\D/g, '')) || 1, 1, 9999);
  const stationFee = Number(String(c.stationFee).replace(/\D/g, '')) || 0;
  const rrrMult = Math.max(0, 1 - c.returnRate / 100);

  const materialsComputed = c.materials.map((m) => {
    const manualNum = m.manualPrice !== '' ? Number(String(m.manualPrice).replace(/\D/g, '')) : null;
    const effUnit = manualNum !== null && Number.isFinite(manualNum) ? manualNum : m.apiUnitPrice;
    const effTotalQty = m.baseQuantityPerUnit * qty * rrrMult;
    const subtotal = Math.round(effUnit * effTotalQty);
    return { ...m, effUnit, effTotalQty, subtotal, isManual: manualNum !== null };
  });

  const totalMatCost = materialsComputed.reduce((acc, m) => acc + m.subtotal, 0);
  const totalStation = stationFee * qty;
  const totalCraftCost = totalMatCost + totalStation;
  const costPerUnit = Math.round(totalCraftCost / qty);

  const manualOutNum = c.manualOutputPrice !== '' ? Number(String(c.manualOutputPrice).replace(/\D/g, '')) : null;
  const effOutputPrice = manualOutNum !== null && Number.isFinite(manualOutNum) ? manualOutNum : c.outputApiPrice;
  const sellTaxPct = computeEffectiveSellTaxPercent(c.isPremium, c.includeSellOrderTax, true);
  const grossRev = effOutputPrice * qty;
  const sellTaxAmt = Math.round((grossRev * sellTaxPct) / 100);
  const estProfit = grossRev - sellTaxAmt - totalCraftCost;
  const estRoi = totalCraftCost > 0 ? (estProfit / totalCraftCost) * 100 : 0;
  const allPriced = materialsComputed.length > 0 && materialsComputed.every((m) => m.effUnit > 0);

  return {
    c,
    materialsComputed,
    totalCraftCost,
    costPerUnit,
    effOutputPrice,
    sellTaxPct,
    estProfit,
    estRoi,
    allPriced,
  };
}

function renderCraftingKpisHtml(metrics) {
  const { totalCraftCost, costPerUnit, effOutputPrice, sellTaxPct, estProfit, estRoi } = metrics;
  return `
    <div class="kpi-grid">
      <div class="kpi-box">
        <div class="kpi-label">Custo Materiais + Bancada</div>
        <div class="kpi-value">${numberFmt.format(totalCraftCost)} pratas</div>
        <div class="kpi-sub">Custo unitário: ${numberFmt.format(costPerUnit)}</div>
      </div>
      <div class="kpi-box">
        <div class="kpi-label">Lucro Estimado</div>
        <div class="kpi-value ${effOutputPrice > 0 ? (estProfit >= 0 ? 'text-profit' : 'text-loss') : 'text-muted'}">${effOutputPrice > 0 ? escapeHtml(formatSignedSilver(estProfit)) : 'Aguardando preço'}</div>
        <div class="kpi-sub">${effOutputPrice > 0 ? `ROI: ${estRoi.toFixed(1)}% · Taxa ${sellTaxPct.toFixed(1)}%` : 'Informe o preço de venda'}</div>
      </div>
    </div>
  `;
}

function updateCraftingLive() {
  const metrics = computeCraftingMetrics();
  const rrrEl = document.getElementById('craft-rrr-value');
  if (rrrEl) rrrEl.textContent = `${metrics.c.returnRate.toFixed(1)}%`;

  const badgeSlot = document.getElementById('craft-priced-badge-slot');
  if (badgeSlot) {
    badgeSlot.innerHTML = !metrics.allPriced
      ? '<span class="badge badge-stale">Faltam preços — informe manualmente</span>'
      : '<span class="badge badge-fresh">Materiais precificados</span>';
  }

  for (const m of metrics.materialsComputed) {
    const qtyEl = document.querySelector(`[data-craft-mat-qty="${CSS.escape(m.materialFullId)}"]`);
    if (qtyEl) qtyEl.textContent = m.effTotalQty.toFixed(1);
    const subEl = document.querySelector(`[data-craft-mat-sub="${CSS.escape(m.materialFullId)}"]`);
    if (subEl) subEl.textContent = m.subtotal > 0 ? formatSilver(m.subtotal) : '—';
    const srcEl = document.querySelector(`[data-craft-mat-src="${CSS.escape(m.materialFullId)}"]`);
    if (srcEl) srcEl.textContent = m.isManual ? 'Manual' : m.apiUnitPrice > 0 ? formatAgePt(m.apiAgeMinutes) : 'Sem preço';
  }

  const kpiSlot = document.getElementById('craft-kpis-slot');
  if (kpiSlot) kpiSlot.innerHTML = renderCraftingKpisHtml(metrics);
}

function renderCraftingHtml() {
  const metrics = computeCraftingMetrics();
  const { c, materialsComputed, allPriced } = metrics;
  const fullId = buildFullId(c.selectedItem, c.tier, c.enchantment);
  const namePt = displayNamePt(c.selectedItem, c.tier, c.enchantment);

  const tierChips = [];
  for (let t = c.selectedItem.minTier; t <= c.selectedItem.maxTier; t++) {
    tierChips.push(`<button type="button" class="chip ${c.tier === t ? 'active' : ''}" data-craft-tier="${t}">T${t}</button>`);
  }

  return `
    <div class="stack">
      <div class="medieval-card stack">
        <div class="section-header">
          <div style="display:flex;align-items:center;gap:12px">
            <img class="item-thumb item-thumb-lg" src="${renderIconUrl(fullId, 1)}" alt="${escapeHtml(namePt)}" onerror="this.style.opacity='0.25'" />
            <div>
              <h2 class="section-title">${escapeHtml(namePt)}</h2>
              <p class="section-subtitle mono" style="color:var(--cyan)">${escapeHtml(fullId)}</p>
            </div>
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap">
            <button type="button" class="btn btn-outline btn-sm" id="craft-open-picker-btn">Trocar Receita</button>
            <button type="button" class="btn btn-primary btn-sm" id="craft-refresh-btn">${c.loading ? 'Consultando...' : 'Atualizar Preços'}</button>
          </div>
        </div>

        <div class="chip-row">${tierChips.join('')}</div>

        ${
          c.selectedItem.supportsEnchantment
            ? `<div class="chip-row">
                <span style="font-size:0.76rem;color:var(--text-secondary);align-self:center">Encantamento:</span>
                ${[0, 1, 2, 3].map((e) => `<button type="button" class="chip ${c.enchantment === e ? 'active' : ''}" data-craft-ench="${e}">.${e}</button>`).join('')}
              </div>`
            : ''
        }

        <div class="stack" style="gap:6px">
          <span class="field-label">Cidade da Bancada (★ indica bônus de produção)</span>
          <div class="chip-row">
            ${ALBION_CITIES.map((city) => {
              const hasBonus = c.selectedItem.craftingRecipe?.bonusCity === city.id;
              return `<button type="button" class="chip ${c.city.id === city.id ? 'active' : ''}" data-craft-city="${city.id}">${hasBonus ? '★ ' : ''}${escapeHtml(city.displayName)}</button>`;
            }).join('')}
          </div>
        </div>

        <div class="form-grid">
          <label class="field-group">
            <span class="field-label">Quantidade a Fabricar</span>
            <input id="craft-qty" type="number" inputmode="numeric" min="1" max="9999" class="nexus-input mono" value="${escapeHtml(c.quantity)}" />
          </label>
          <label class="field-group">
            <span class="field-label">Taxa da Estação por Unidade (pratas)</span>
            <input id="craft-station-fee" type="number" inputmode="numeric" min="0" class="nexus-input mono" value="${escapeHtml(c.stationFee)}" />
          </label>
        </div>

        <div class="field-group">
          <div style="display:flex;justify-content:space-between;align-items:center">
            <span class="field-label">Taxa de Retorno de Recursos (RRR)</span>
            <strong id="craft-rrr-value" class="mono text-gold">${c.returnRate.toFixed(1)}%</strong>
          </div>
          <input id="craft-rrr-slider" type="range" min="0" max="55" step="0.1" value="${c.returnRate}" style="accent-color:var(--gold-bright)" />
          <div class="chip-row">
            <button type="button" class="chip" data-craft-rrr="15.2">15.2% Sem bônus</button>
            <button type="button" class="chip" data-craft-rrr="24.8">24.8% Cidade bônus</button>
            <button type="button" class="chip" data-craft-rrr="47.9">47.9% Bônus + Foco</button>
          </div>
        </div>

        <div class="chip-row">
          <label class="toggle-pill"><input type="checkbox" id="craft-premium" ${c.isPremium ? 'checked' : ''} /> Premium (4%)</label>
          <label class="toggle-pill"><input type="checkbox" id="craft-sell-order" ${c.includeSellOrderTax ? 'checked' : ''} /> Ordem de venda (+2.5%)</label>
        </div>
      </div>

      ${c.error ? `<div class="alert-banner alert-error">${escapeHtml(c.error)}</div>` : ''}

      <div class="nexus-card stack">
        <div class="section-header">
          <h3 class="section-title" style="font-size:1rem">Materiais Necessários (${escapeHtml(c.city.displayName)})</h3>
          <span id="craft-priced-badge-slot">${!allPriced ? '<span class="badge badge-stale">Faltam preços — informe manualmente</span>' : '<span class="badge badge-fresh">Materiais precificados</span>'}</span>
        </div>

        ${materialsComputed
          .map(
            (m) => `
            <div class="material-row">
              <div style="display:flex;align-items:center;gap:10px;min-width:200px;flex:1">
                <img class="item-thumb" src="${renderIconUrl(m.materialFullId, 1)}" alt="" loading="lazy" onerror="this.style.opacity='0.25'" />
                <div>
                  <div style="font-weight:700;font-size:0.88rem">${escapeHtml(m.materialNamePt)}</div>
                  <div style="font-size:0.75rem;color:var(--text-secondary)">
                    ${m.baseQuantityPerUnit}x/un · Efetivo: <strong class="mono text-gold" data-craft-mat-qty="${escapeHtml(m.materialFullId)}">${m.effTotalQty.toFixed(1)}</strong> ·
                    API: ${m.apiUnitPrice > 0 ? escapeHtml(formatSilver(m.apiUnitPrice)) : 'Sem informações'}
                  </div>
                </div>
              </div>
              <div style="display:flex;align-items:center;gap:10px">
                <input type="number" inputmode="numeric" min="0" class="nexus-input material-price-input" data-craft-mat-input="${escapeHtml(m.materialFullId)}" value="${escapeHtml(m.manualPrice)}" placeholder="${m.apiUnitPrice > 0 ? String(m.apiUnitPrice) : 'Preço manual'}" />
                <div style="min-width:110px;text-align:right">
                  <div class="mono" style="font-weight:700;font-size:0.86rem" data-craft-mat-sub="${escapeHtml(m.materialFullId)}">${m.subtotal > 0 ? escapeHtml(formatSilver(m.subtotal)) : '—'}</div>
                  <div style="font-size:0.68rem;color:var(--text-muted)" data-craft-mat-src="${escapeHtml(m.materialFullId)}">${m.isManual ? 'Manual' : m.apiUnitPrice > 0 ? formatAgePt(m.apiAgeMinutes) : 'Sem preço'}</div>
                </div>
              </div>
            </div>
          `
          )
          .join('')}
      </div>

      <div class="nexus-card stack">
        <div class="section-header">
          <div>
            <h3 class="section-title" style="font-size:1rem">Preço de Venda do Item Final</h3>
            <p class="section-subtitle">API em ${escapeHtml(c.city.displayName)}: ${c.outputApiPrice > 0 ? `${escapeHtml(formatSilver(c.outputApiPrice))} (${escapeHtml(formatAgePt(c.outputAgeMinutes))})` : 'Sem informações na API'}</p>
          </div>
          <input id="craft-output-manual" type="number" inputmode="numeric" min="0" class="nexus-input material-price-input" value="${escapeHtml(c.manualOutputPrice)}" placeholder="${c.outputApiPrice > 0 ? String(c.outputApiPrice) : 'Preço venda'}" />
        </div>

        <div id="craft-kpis-slot">${renderCraftingKpisHtml(metrics)}</div>
      </div>
    </div>
  `;
}

function renderRecipeModal() {
  const query = (document.getElementById('recipe-modal-search')?.value || '').trim().toLowerCase();
  const list = getCraftableItems().filter(
    (it) => !query || it.namePt.toLowerCase().includes(query) || it.baseId.toLowerCase().includes(query)
  );
  const el = document.getElementById('recipe-modal-list');
  el.innerHTML = list
    .map(
      (it) => `
      <button type="button" class="server-option" data-pick-craft-recipe="${escapeHtml(it.baseId)}">
        <div style="display:flex;align-items:center;gap:10px">
          <img class="item-thumb" src="${renderIconUrl(buildFullId(it, it.defaultTier, 0), 1)}" alt="" loading="lazy" />
          <div>
            <div style="font-weight:700">${escapeHtml(it.namePt)}</div>
            <div style="font-size:0.75rem;color:var(--text-secondary)">${escapeHtml(it.subCategoryPt)} · ${escapeHtml(it.baseId)}</div>
          </div>
        </div>
        <span class="chip">${ITEM_CATEGORIES[it.category]?.labelPt || ''}</span>
      </button>
    `
    )
    .join('');
}

// =========================================================================
// Rendering: TAB 4 — CATÁLOGO DE ITENS
// =========================================================================
function getFilteredCatalogItems() {
  const cat = state.catalog;
  const q = cat.searchQuery.trim().toLowerCase();
  return CATALOG_ITEMS.filter((it) => {
    const catOk = cat.category === 'ALL' || it.category === cat.category;
    const textOk = !q || it.namePt.toLowerCase().includes(q) || it.subCategoryPt.toLowerCase().includes(q) || it.baseId.toLowerCase().includes(q);
    return catOk && textOk;
  });
}

function renderCatalogGridHtml(filtered) {
  const cat = state.catalog;
  if (filtered.length === 0) {
    return `<div class="alert-banner alert-info">Nenhum item encontrado para "${escapeHtml(cat.searchQuery)}".</div>`;
  }
  return `
    <div class="cards-grid">
      ${filtered
        .map((it) => {
          const effTier = clamp(cat.tier, it.minTier, it.maxTier);
          const fullId = buildFullId(it, effTier, 0);
          const namePt = displayNamePt(it, effTier, 0);
          const fav = isFavoriteId(fullId);
          return `
            <article class="nexus-card stack" style="gap:10px">
              <div style="display:flex;align-items:center;justify-content:space-between;gap:10px">
                <div style="display:flex;align-items:center;gap:10px;min-width:0">
                  <img class="item-thumb" src="${renderIconUrl(fullId, 1)}" alt="" loading="lazy" onerror="this.style.opacity='0.25'" />
                  <div style="min-width:0">
                    <div style="font-weight:700;font-size:0.94rem">${escapeHtml(namePt)}</div>
                    <div style="font-size:0.75rem;color:var(--text-secondary)">${escapeHtml(ITEM_CATEGORIES[it.category]?.labelPt)} · ${escapeHtml(it.subCategoryPt)}</div>
                    <div class="mono" style="font-size:0.7rem;color:var(--cyan)">${escapeHtml(fullId)}</div>
                  </div>
                </div>
                <button type="button" class="btn ${fav ? 'btn-gold' : 'btn-outline'} btn-sm" data-cat-fav="${escapeHtml(it.baseId)}|${effTier}">
                  ${fav ? '★' : '☆'}
                </button>
              </div>
              <div style="display:flex;gap:8px;flex-wrap:wrap">
                <button type="button" class="btn btn-primary btn-sm" data-cat-market="${escapeHtml(it.baseId)}|${effTier}">Ver Preços</button>
                ${
                  it.craftingRecipe
                    ? `<button type="button" class="btn btn-outline btn-sm" data-cat-craft="${escapeHtml(it.baseId)}|${effTier}">Crafting</button>`
                    : ''
                }
              </div>
            </article>
          `;
        })
        .join('')}
    </div>
  `;
}

function updateCatalogGridOnly() {
  const filtered = getFilteredCatalogItems();
  const countEl = document.getElementById('catalog-count-subtitle');
  if (countEl) countEl.textContent = `${filtered.length} itens encontrados · Armas, Armaduras, Recursos e Consumíveis`;
  const gridSlot = document.getElementById('catalog-grid-slot');
  if (gridSlot) gridSlot.innerHTML = renderCatalogGridHtml(filtered);
}

function renderItemsTab() {
  const container = document.getElementById('items-view');
  const cat = state.catalog;
  const filtered = getFilteredCatalogItems();

  container.innerHTML = `
    <div class="stack">
      <div class="medieval-card stack">
        <div>
          <h2 class="section-title">Catálogo de Itens de Albion</h2>
          <p id="catalog-count-subtitle" class="section-subtitle">${filtered.length} itens encontrados · Armas, Armaduras, Recursos e Consumíveis</p>
        </div>

        <input id="catalog-search-input" type="search" class="nexus-input" value="${escapeHtml(cat.searchQuery)}" placeholder="Filtrar catálogo por nome, subcategoria ou ID..." />

        <div class="chip-row">
          <button type="button" class="chip ${cat.category === 'ALL' ? 'active' : ''}" data-cat-filter="ALL">Todos</button>
          ${Object.values(ITEM_CATEGORIES)
            .map((c) => `<button type="button" class="chip ${cat.category === c.id ? 'active' : ''}" data-cat-filter="${c.id}">${escapeHtml(c.labelPt)}</button>`)
            .join('')}
        </div>

        <div class="chip-row">
          <span style="font-size:0.76rem;color:var(--text-secondary);align-self:center">Visualizar Tier:</span>
          ${[3, 4, 5, 6, 7, 8]
            .map((t) => `<button type="button" class="chip ${cat.tier === t ? 'active' : ''}" data-cat-tier="${t}">${escapeHtml(TIER_NAMES_PT[t])}</button>`)
            .join('')}
        </div>
      </div>

      <div id="catalog-grid-slot">${renderCatalogGridHtml(filtered)}</div>
    </div>
  `;
}

// =========================================================================
// Rendering: TAB 5 — FAVORITOS
// =========================================================================
function renderFavoritesTab() {
  const container = document.getElementById('favorites-view');
  const favs = state.favorites;
  const fv = state.favoritesView;

  let bodyHtml = '';
  if (favs.length === 0) {
    bodyHtml = `
      <div class="nexus-card stack" style="align-items:center;text-align:center;padding:28px 18px">
        <div style="font-size:2rem;color:var(--gold-bright)">☆</div>
        <h3 class="section-title">Nenhum item salvo ainda</h3>
        <p class="section-subtitle">Favorite itens no Mercado ou no Catálogo para acompanhar os menores preços ao vivo entre cidades.</p>
        <button type="button" class="btn btn-gold" id="fav-explore-btn">Explorar Catálogo</button>
      </div>
    `;
  } else {
    bodyHtml = `
      ${fv.error ? `<div class="alert-banner alert-error">${escapeHtml(fv.error)}</div>` : ''}
      <div class="cards-grid">
        ${favs
          .map((f) => {
            const sum = fv.liveSummary[f.fullItemId];
            const bestSell = sum?.bestSellQuote;
            const bestBuy = sum?.bestBuyQuote;
            return `
              <article class="nexus-card stack" style="gap:10px">
                <div style="display:flex;align-items:center;justify-content:space-between;gap:10px">
                  <div style="display:flex;align-items:center;gap:10px;min-width:0">
                    <img class="item-thumb" src="${renderIconUrl(f.fullItemId, f.quality || 1)}" alt="" loading="lazy" />
                    <div style="min-width:0">
                      <div style="font-weight:700;font-size:0.94rem">${escapeHtml(f.displayNamePt)}</div>
                      <div class="mono" style="font-size:0.72rem;color:var(--cyan)">${escapeHtml(f.fullItemId)}</div>
                    </div>
                  </div>
                  <button type="button" class="btn btn-outline btn-sm" data-fav-remove="${escapeHtml(f.fullItemId)}">Remover</button>
                </div>

                <div class="quote-prices-row">
                  <div class="quote-col">
                    <div class="quote-col-label">Menor Venda (${escapeHtml(state.server.displayName)})</div>
                    <div class="quote-col-price text-profit">${bestSell ? escapeHtml(formatSilver(bestSell.sellPriceMin)) : fv.loading ? 'Consultando...' : 'Sem dados'}</div>
                    <div class="quote-col-date">${bestSell ? `${escapeHtml(bestSell.city.displayName)} · ${escapeHtml(formatAgePt(bestSell.sellAgeMinutes))}` : '—'}</div>
                  </div>
                  <div class="quote-col">
                    <div class="quote-col-label">Maior Compra (${escapeHtml(state.server.displayName)})</div>
                    <div class="quote-col-price text-blue">${bestBuy ? escapeHtml(formatSilver(bestBuy.buyPriceMax)) : fv.loading ? 'Consultando...' : 'Sem dados'}</div>
                    <div class="quote-col-date">${bestBuy ? `${escapeHtml(bestBuy.city.displayName)} · ${escapeHtml(formatAgePt(bestBuy.buyAgeMinutes))}` : '—'}</div>
                  </div>
                </div>

                <button type="button" class="btn btn-primary btn-sm" data-fav-market="${escapeHtml(f.fullItemId)}">Comparar nas 6 Cidades</button>
              </article>
            `;
          })
          .join('')}
      </div>
    `;
  }

  container.innerHTML = `
    <div class="stack">
      <div class="medieval-card">
        <div class="section-header">
          <div>
            <h2 class="section-title">Itens Favoritos (${favs.length})</h2>
            <p class="section-subtitle">Salvos neste dispositivo com atualização em lote via API oficial</p>
          </div>
          ${favs.length > 0 ? `<button type="button" class="btn btn-primary btn-sm" id="fav-refresh-btn">${fv.loading ? 'Sincronizando...' : 'Atualizar Preços'}</button>` : ''}
        </div>
      </div>
      ${bodyHtml}
    </div>
  `;
}

// =========================================================================
// Event Delegation
// =========================================================================
function setupEventListeners() {
  // Navigation tabs (rail + bottom bar)
  document.addEventListener('click', (e) => {
    const navBtn = e.target.closest('.nav-btn[data-tab]');
    if (navBtn) {
      switchTab(navBtn.dataset.tab);
      return;
    }

    const closeModalBtn = e.target.closest('[data-close-modal]');
    if (closeModalBtn) {
      closeModal(closeModalBtn.dataset.closeModal);
      return;
    }

    if (e.target.classList.contains('modal-backdrop')) {
      e.target.classList.add('hidden');
      return;
    }

    // Server modal selection
    const srvBtn = e.target.closest('[data-select-server]');
    if (srvBtn) {
      const next = ALBION_SERVERS.find((s) => s.id === srvBtn.dataset.selectServer);
      if (next) {
        state.server = next;
        saveJsonStorage(STORAGE_KEYS.server, next.id);
        state.opportunities.scannedAtMillis = null;
        state.opportunities.items = [];
        state.favoritesView.liveSummary = {};
        state.calculators.crafting.materials = [];
        renderTopBar();
        renderServerModal();
        closeModal('server-modal');
        showToast(`Servidor alterado para ${next.displayName}.`);
        refreshGoldPrice();
        fetchMarketComparison();
        if (state.activeTab === 'opportunities') scanOpportunities();
        if (state.activeTab === 'calculators' && state.calculators.activeSubTab === 'CRAFTING') fetchCraftingPrices();
        if (state.activeTab === 'favorites') refreshFavoritesPrices();
      }
      return;
    }

    // Market interactions
    if (e.target.closest('#market-refresh-btn') || e.target.closest('#market-retry-btn')) {
      fetchMarketComparison();
      return;
    }
    if (e.target.closest('#market-lookup-id-btn')) {
      const val = state.market.searchQuery.trim().toUpperCase();
      if (val) {
        state.market.customItemId = val;
        fetchMarketComparison();
      }
      return;
    }
    const pickItem = e.target.closest('[data-pick-item]');
    if (pickItem) {
      const item = findByBaseId(pickItem.dataset.pickItem);
      if (item) {
        state.market.selectedItem = item;
        state.market.customItemId = null;
        state.market.searchQuery = '';
        state.market.tier = clamp(state.market.tier, item.minTier, item.maxTier);
        if (!item.supportsEnchantment) state.market.enchantment = 0;
        if (!item.supportsQuality) state.market.quality = 1;
        fetchMarketComparison();
      }
      return;
    }
    const mTier = e.target.closest('[data-market-tier]');
    if (mTier) {
      state.market.customItemId = null;
      state.market.tier = Number(mTier.dataset.marketTier);
      fetchMarketComparison();
      return;
    }
    const mEnch = e.target.closest('[data-market-ench]');
    if (mEnch) {
      state.market.customItemId = null;
      state.market.enchantment = Number(mEnch.dataset.marketEnch);
      fetchMarketComparison();
      return;
    }
    const mQual = e.target.closest('[data-market-qual]');
    if (mQual) {
      state.market.quality = Number(mQual.dataset.marketQual);
      fetchMarketComparison();
      return;
    }
    if (e.target.closest('#market-fav-btn')) {
      const info = getActiveMarketItemInfo();
      toggleFavorite({
        fullItemId: info.fullItemId,
        baseId: info.catalogItem?.baseId || info.fullItemId,
        displayNamePt: info.displayNamePt,
        category: info.catalogItem?.category || 'ARMORS',
        tier: info.tier,
        enchantment: info.enchantment,
        quality: state.market.quality,
      });
      return;
    }
    if (e.target.closest('#market-to-profit-btn') && state.market.data?.bestBuyQuote && state.market.data?.bestSellQuote) {
      const d = state.market.data;
      state.calculators.profit.linkedItemName = d.displayNamePt;
      state.calculators.profit.linkedRouteLabel = `${d.bestBuyQuote.city.displayName} → ${d.bestSellQuote.city.displayName}`;
      state.calculators.profit.buyPrice = String(d.bestBuyQuote.sellPriceMin);
      state.calculators.profit.sellPrice = String(d.bestSellQuote.sellPriceMin);
      state.calculators.activeSubTab = 'PROFIT';
      renderCalculatorsTab();
      switchTab('calculators');
      return;
    }
    if (e.target.closest('#market-to-craft-btn')) {
      const info = getActiveMarketItemInfo();
      if (info.catalogItem?.craftingRecipe) {
        const c = state.calculators.crafting;
        c.selectedItem = info.catalogItem;
        c.tier = info.tier;
        c.enchantment = info.enchantment;
        c.manualOutputPrice = '';
        state.calculators.activeSubTab = 'CRAFTING';
        switchTab('calculators');
        fetchCraftingPrices();
      }
      return;
    }

    // Opportunities interactions
    if (e.target.closest('#opp-refresh-btn') || e.target.closest('#opp-scan-btn')) {
      scanOpportunities();
      return;
    }
    const oppScope = e.target.closest('[data-opp-scope]');
    if (oppScope) {
      state.opportunities.scope = oppScope.dataset.oppScope;
      scanOpportunities();
      return;
    }
    const oppTier = e.target.closest('[data-opp-tier]');
    if (oppTier) {
      state.opportunities.tier = Number(oppTier.dataset.oppTier);
      scanOpportunities();
      return;
    }
    const oppSort = e.target.closest('[data-opp-sort]');
    if (oppSort) {
      state.opportunities.sortBy = oppSort.dataset.oppSort;
      state.opportunities.items = sortOpportunities(state.opportunities.items, state.opportunities.sortBy);
      renderOpportunitiesTab();
      return;
    }
    const oppMarket = e.target.closest('[data-opp-market]');
    if (oppMarket) {
      state.market.customItemId = oppMarket.dataset.oppMarket;
      switchTab('market');
      fetchMarketComparison();
      return;
    }
    const oppSim = e.target.closest('[data-opp-sim]');
    if (oppSim) {
      const oppItem = state.opportunities.items.find((x) => x.fullItemId === oppSim.dataset.oppSim);
      if (oppItem) {
        state.calculators.profit.linkedItemName = oppItem.displayNamePt;
        state.calculators.profit.linkedRouteLabel = `${oppItem.buyCity.displayName} → ${oppItem.sellCity.displayName}`;
        state.calculators.profit.buyPrice = String(oppItem.buyPrice);
        state.calculators.profit.sellPrice = String(oppItem.sellPrice);
        state.calculators.activeSubTab = 'PROFIT';
        renderCalculatorsTab();
        switchTab('calculators');
      }
      return;
    }

    // Calculators interactions
    const calcSub = e.target.closest('[data-calc-sub]');
    if (calcSub) {
      state.calculators.activeSubTab = calcSub.dataset.calcSub;
      renderCalculatorsTab();
      if (state.calculators.activeSubTab === 'CRAFTING' && state.calculators.crafting.materials.length === 0) {
        fetchCraftingPrices();
      }
      return;
    }
    if (e.target.closest('#profit-clear-btn')) {
      state.calculators.profit = {
        ...state.calculators.profit,
        linkedItemName: null,
        linkedRouteLabel: null,
        buyPrice: '',
        sellPrice: '',
      };
      renderCalculatorsTab();
      return;
    }
    if (e.target.closest('#craft-open-picker-btn')) {
      renderRecipeModal();
      openModal('recipe-modal');
      return;
    }
    if (e.target.closest('#craft-refresh-btn')) {
      fetchCraftingPrices();
      return;
    }
    const pickRecipe = e.target.closest('[data-pick-craft-recipe]');
    if (pickRecipe) {
      const item = findByBaseId(pickRecipe.dataset.pickCraftRecipe);
      if (item) {
        const c = state.calculators.crafting;
        c.selectedItem = item;
        c.tier = clamp(c.tier, item.minTier, item.maxTier);
        if (!item.supportsEnchantment) c.enchantment = 0;
        if (item.craftingRecipe?.bonusCity) {
          c.city = ALBION_CITIES.find((x) => x.id === item.craftingRecipe.bonusCity) || c.city;
        }
        c.manualOutputPrice = '';
        closeModal('recipe-modal');
        fetchCraftingPrices();
      }
      return;
    }
    const cTier = e.target.closest('[data-craft-tier]');
    if (cTier) {
      state.calculators.crafting.tier = Number(cTier.dataset.craftTier);
      state.calculators.crafting.manualOutputPrice = '';
      fetchCraftingPrices();
      return;
    }
    const cEnch = e.target.closest('[data-craft-ench]');
    if (cEnch) {
      state.calculators.crafting.enchantment = Number(cEnch.dataset.craftEnch);
      state.calculators.crafting.manualOutputPrice = '';
      fetchCraftingPrices();
      return;
    }
    const cCity = e.target.closest('[data-craft-city]');
    if (cCity) {
      state.calculators.crafting.city = ALBION_CITIES.find((x) => x.id === cCity.dataset.craftCity) || ALBION_CITIES[0];
      state.calculators.crafting.manualOutputPrice = '';
      fetchCraftingPrices();
      return;
    }
    const cRrr = e.target.closest('[data-craft-rrr]');
    if (cRrr) {
      state.calculators.crafting.returnRate = Number(cRrr.dataset.craftRrr);
      renderCalculatorsTab();
      return;
    }

    // Catalog interactions
    const catFilter = e.target.closest('[data-cat-filter]');
    if (catFilter) {
      state.catalog.category = catFilter.dataset.catFilter;
      renderItemsTab();
      return;
    }
    const catTier = e.target.closest('[data-cat-tier]');
    if (catTier) {
      state.catalog.tier = Number(catTier.dataset.catTier);
      renderItemsTab();
      return;
    }
    const catMarket = e.target.closest('[data-cat-market]');
    if (catMarket) {
      const [baseId, tierStr] = catMarket.dataset.catMarket.split('|');
      const item = findByBaseId(baseId);
      if (item) {
        state.market.selectedItem = item;
        state.market.customItemId = null;
        state.market.tier = Number(tierStr);
        state.market.enchantment = 0;
        switchTab('market');
        fetchMarketComparison();
      }
      return;
    }
    const catCraft = e.target.closest('[data-cat-craft]');
    if (catCraft) {
      const [baseId, tierStr] = catCraft.dataset.catCraft.split('|');
      const item = findByBaseId(baseId);
      if (item) {
        const c = state.calculators.crafting;
        c.selectedItem = item;
        c.tier = Number(tierStr);
        c.enchantment = 0;
        c.manualOutputPrice = '';
        state.calculators.activeSubTab = 'CRAFTING';
        switchTab('calculators');
        fetchCraftingPrices();
      }
      return;
    }
    const catFav = e.target.closest('[data-cat-fav]');
    if (catFav) {
      const [baseId, tierStr] = catFav.dataset.catFav.split('|');
      const item = findByBaseId(baseId);
      if (item) {
        const tier = Number(tierStr);
        const fullItemId = buildFullId(item, tier, 0);
        toggleFavorite({
          fullItemId,
          baseId: item.baseId,
          displayNamePt: displayNamePt(item, tier, 0),
          category: item.category,
          tier,
          enchantment: 0,
          quality: 1,
        });
      }
      return;
    }

    // Favorites interactions
    if (e.target.closest('#fav-refresh-btn')) {
      refreshFavoritesPrices();
      return;
    }
    if (e.target.closest('#fav-explore-btn')) {
      switchTab('items');
      return;
    }
    const favRemove = e.target.closest('[data-fav-remove]');
    if (favRemove) {
      const id = favRemove.dataset.favRemove;
      state.favorites = state.favorites.filter((f) => f.fullItemId !== id);
      saveJsonStorage(STORAGE_KEYS.favorites, state.favorites);
      updateFavBadges();
      renderFavoritesTab();
      renderMarketTab();
      renderItemsTab();
      return;
    }
    const favMarket = e.target.closest('[data-fav-market]');
    if (favMarket) {
      state.market.customItemId = favMarket.dataset.favMarket;
      switchTab('market');
      fetchMarketComparison();
      return;
    }
  });

  // Enter key lookup in Market Search
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && e.target?.id === 'market-search-input') {
      e.preventDefault();
      const raw = state.market.searchQuery.trim();
      if (!raw) return;
      if (/^T\d_[A-Z0-9_]+(@[1-3])?$/i.test(raw)) {
        state.market.customItemId = raw.toUpperCase();
        fetchMarketComparison();
        return;
      }
      const matches = getMarketSuggestions(raw);
      if (matches.length > 0) {
        const item = matches[0];
        state.market.selectedItem = item;
        state.market.customItemId = null;
        state.market.searchQuery = '';
        state.market.tier = clamp(state.market.tier, item.minTier, item.maxTier);
        if (!item.supportsEnchantment) state.market.enchantment = 0;
        if (!item.supportsQuality) state.market.quality = 1;
        fetchMarketComparison();
      }
    }
  });

  // Live Input Listeners (targeted DOM updates to keep keyboard & range slider smooth)
  document.addEventListener('input', (e) => {
    const t = e.target;
    if (t.id === 'market-search-input') {
      state.market.searchQuery = t.value;
      updateMarketSearchSuggestionsUi();
      return;
    }
    if (t.id === 'catalog-search-input') {
      state.catalog.searchQuery = t.value;
      updateCatalogGridOnly();
      return;
    }
    if (t.id === 'recipe-modal-search') {
      renderRecipeModal();
      return;
    }

    // Profit inputs
    if (t.id === 'profit-buy' || t.id === 'profit-sell' || t.id === 'profit-qty' || t.id === 'profit-extra' || t.id === 'profit-custom-tax') {
      const p = state.calculators.profit;
      if (t.id === 'profit-buy') p.buyPrice = t.value;
      if (t.id === 'profit-sell') p.sellPrice = t.value;
      if (t.id === 'profit-qty') p.quantity = t.value;
      if (t.id === 'profit-extra') p.extraCost = t.value;
      if (t.id === 'profit-custom-tax') p.customTax = t.value;
      updateProfitLive();
      return;
    }

    // Crafting inputs
    if (t.id === 'craft-qty' || t.id === 'craft-station-fee' || t.id === 'craft-rrr-slider' || t.id === 'craft-output-manual' || t.dataset.craftMatInput) {
      const c = state.calculators.crafting;
      if (t.id === 'craft-qty') c.quantity = t.value;
      if (t.id === 'craft-station-fee') c.stationFee = t.value;
      if (t.id === 'craft-rrr-slider') c.returnRate = Number(t.value);
      if (t.id === 'craft-output-manual') c.manualOutputPrice = t.value;
      if (t.dataset.craftMatInput) {
        const mat = c.materials.find((x) => x.materialFullId === t.dataset.craftMatInput);
        if (mat) mat.manualPrice = t.value;
      }
      updateCraftingLive();
      return;
    }
  });

  document.addEventListener('change', (e) => {
    const t = e.target;
    if (t.id === 'opp-premium-toggle') {
      state.opportunities.isPremium = t.checked;
      saveJsonStorage(STORAGE_KEYS.premium, t.checked);
      scanOpportunities();
    } else if (t.id === 'opp-stale-toggle') {
      state.opportunities.hideStaleOver24h = t.checked;
      saveJsonStorage(STORAGE_KEYS.hideStale, t.checked);
      scanOpportunities();
    } else if (t.id === 'profit-premium') {
      state.calculators.profit.isPremium = t.checked;
      updateProfitLive();
    } else if (t.id === 'profit-sell-order') {
      state.calculators.profit.isSellOrder = t.checked;
      updateProfitLive();
    } else if (t.id === 'profit-buy-order') {
      state.calculators.profit.isBuyOrder = t.checked;
      updateProfitLive();
    } else if (t.id === 'craft-premium') {
      state.calculators.crafting.isPremium = t.checked;
      updateCraftingLive();
    } else if (t.id === 'craft-sell-order') {
      state.calculators.crafting.includeSellOrderTax = t.checked;
      updateCraftingLive();
    }
  });

  // Redraw sparkline smoothly on resize / mobile rotation
  let resizeTimer = null;
  window.addEventListener('resize', () => {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(() => {
      if (state.activeTab === 'market' && state.market.data?.historyPoints?.length > 1) {
        drawHistorySparkline(state.market.data.historyPoints);
      }
    }, 150);
  });

  // Server modal trigger
  document.getElementById('server-picker-btn')?.addEventListener('click', () => {
    renderServerModal();
    openModal('server-modal');
  });
}

// =========================================================================
// PWA Install & Service Worker + Splash
// =========================================================================
function initPwaAndSplash() {
  // Splash auto-dismiss + click dismiss
  const splash = document.getElementById('splash-overlay');
  const dismissSplash = () => {
    if (!splash || splash.classList.contains('fade-out')) return;
    splash.classList.add('fade-out');
    setTimeout(() => splash.remove(), 440);
  };
  splash?.addEventListener('click', dismissSplash);
  setTimeout(dismissSplash, 1450);

  // Register Service Worker when served over HTTP(S)
  if ('serviceWorker' in navigator && (window.location.protocol === 'https:' || window.location.hostname === 'localhost')) {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  }

  // Handle Chromium / Android / Desktop PWA Install Prompt
  let deferredPrompt = null;
  const installBtn = document.getElementById('pwa-install-btn');
  window.addEventListener('beforeinstallprompt', (e) => {
    e.preventDefault();
    deferredPrompt = e;
    installBtn?.classList.remove('hidden');
  });

  installBtn?.addEventListener('click', async () => {
    if (!deferredPrompt) return;
    deferredPrompt.prompt();
    const choice = await deferredPrompt.userChoice;
    if (choice.outcome === 'accepted') {
      installBtn.classList.add('hidden');
      showToast('Albion Nexus instalado com sucesso!');
    }
    deferredPrompt = null;
  });

  window.addEventListener('appinstalled', () => {
    installBtn?.classList.add('hidden');
    deferredPrompt = null;
  });
}

// =========================================================================
// Boot
// =========================================================================
function init() {
  initPwaAndSplash();
  setupEventListeners();
  updateFavBadges();
  renderTopBar();
  renderMarketTab();
  renderOpportunitiesTab();
  renderCalculatorsTab();
  renderItemsTab();
  renderFavoritesTab();

  refreshGoldPrice();
  fetchMarketComparison();
}

init();
