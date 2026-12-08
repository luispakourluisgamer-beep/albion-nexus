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
        if (url === proxyUrl && (res.status === 404 || res.status === 405)) {
          lastError = err;
          continue;
        }
        throw err;
      }

      const contentType = res.headers.get('content-type') || '';
      if (url === proxyUrl && contentType.includes('text/html')) {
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
      city: ALBION_CITIES[1],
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
    liveSummary: {},
  },
};

// =========================================================================
// Toast & Modals
// =========================================================================
let toastTimer = null;

function showToast(message) {
  const el = document.getElementById('nexus-toast');
  if (!el) return;
  el.textContent = message;
  el.classList.remove('hidden');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => {
    el.classList.add('hidden');
  }, 2600);
}

function openModal(id) {
  const el = document.getElementById(id);
  if (el) el.classList.remove('hidden');
}

function closeModal(id) {
  const el = document.getElementById(id);
  if (el) el.classList.add('hidden');
}

function updateFavBadges() {
  const count = state.favorites.length;
  for (const id of ['fav-badge-rail', 'fav-badge-bottom']) {
    const badge = document.getElementById(id);
    if (!badge) continue;
    badge.textContent = String(count);
    badge.classList.toggle('hidden', count === 0);
  }
}

function isFavorite(fullItemId) {
  return state.favorites.some((f) => f.fullItemId === fullItemId);
}

function toggleFavorite(entry) {
  const idx = state.favorites.findIndex((f) => f.fullItemId === entry.fullItemId);
  if (idx >= 0) {
    state.favorites.splice(idx, 1);
    showToast('Removido dos favoritos.');
  } else {
    state.favorites.unshift({
      fullItemId: entry.fullItemId,
      baseId: entry.baseId,
      namePt: entry.namePt,
      tier: entry.tier,
      enchantment: entry.enchantment,
      quality: entry.quality || 1,
    });
    showToast('Adicionado aos favoritos!');
  }
  saveJsonStorage(STORAGE_KEYS.favorites, state.favorites);
  updateFavBadges();
  if (state.activeTab === 'favorites') {
    renderFavoritesTab();
  } else if (state.activeTab === 'market') {
    renderMarketTab();
  }
}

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

function buildOpportunityCandidates() {
  return [];
}

