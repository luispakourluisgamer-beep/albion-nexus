import {
  ALBION_SERVERS,
  ALBION_CITIES,
  ITEM_CATEGORIES,
  TIER_NAMES_PT,
  QUALITY_NAMES_PT,
  CATALOG_ITEMS,
  clamp,
  findByBaseId,
  buildFullId,
  displayNamePt,
  renderIconUrl,
  getCraftableItems,
  resolveIngredientsForCraft,
} from './catalog.js';

const state = {
  tab: 'market',
  serverId: 'AMERICAS',
  city: 'Bridgewatch',
  tier: 4,
  enchantment: 0,
  quality: 1,
  search: '',
  category: 'ALL',
  selectedBaseId: CATALOG_ITEMS[0]?.baseId || 'T4_MAIN_SWORD',
  favorites: JSON.parse(localStorage.getItem('albion_nexus_favs') || '[]'),
  prices: {},
  goldPrice: null,
  loading: false,
  error: null,
};

function saveFavorites() {
  try {
    localStorage.setItem('albion_nexus_favs', JSON.stringify(state.favorites));
  } catch (_) {}
}

function getServer() {
  return ALBION_SERVERS.find((s) => s.id === state.serverId) || ALBION_SERVERS[0];
}

function formatSilver(val) {
  const n = Number(val);
  if (!Number.isFinite(n) || n <= 0) return '—';
  return `${Math.round(n).toLocaleString('pt-PT')} prata`;
}

async function fetchJsonSafe(url, timeoutMs = 7000) {
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), timeoutMs);
  try {
    const res = await fetch(url, { signal: ctrl.signal });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return await res.json();
  } finally {
    clearTimeout(timer);
  }
}

async function refreshMarketData() {
  state.loading = true;
  state.error = null;
  render();

  const server = getServer();
  const ids = CATALOG_ITEMS.slice(0, 12).map((item) =>
    buildFullId(item.baseId, state.tier, state.enchantment)
  );
  const cities = ALBION_CITIES.map((c) => encodeURIComponent(c.apiName)).join(',');

  try {
    const [pricesData, goldData] = await Promise.all([
      fetchJsonSafe(
        `${server.baseUrl}/api/v2/stats/prices/${ids.map(encodeURIComponent).join(',')}?locations=${cities}&qualities=${state.quality}`
      ).catch(() => []),
      fetchJsonSafe(`${server.baseUrl}/api/v2/stats/gold?count=1`).catch(() => []),
    ]);

    if (Array.isArray(goldData) && goldData[0]?.price) {
      state.goldPrice = goldData[0].price;
    }

    const nextPrices = {};
    if (Array.isArray(pricesData)) {
      for (const row of pricesData) {
        if (!row?.item_id || !row?.city) continue;
        const key = `${row.item_id}__${String(row.city).toLowerCase()}`;
        nextPrices[key] = row;
      }
    }
    state.prices = nextPrices;
  } catch (err) {
    state.error = err?.message || 'Falha ao consultar preços';
  } finally {
    state.loading = false;
    render();
  }
}

function toggleFavorite(fullId) {
  const idx = state.favorites.indexOf(fullId);
  if (idx >= 0) {
    state.favorites.splice(idx, 1);
  } else {
    state.favorites.push(fullId);
  }
  saveFavorites();
  render();
}

function getFilteredCatalog() {
  const q = state.search.trim().toLowerCase();
  return CATALOG_ITEMS.filter((item) => {
    const matchCat = state.category === 'ALL' || item.category === state.category;
    const label = displayNamePt(item, state.tier, state.enchantment).toLowerCase();
    const matchSearch =
      !q ||
      label.includes(q) ||
      item.baseId.toLowerCase().includes(q) ||
      (item.subCategoryPt || '').toLowerCase().includes(q);
    return matchCat && matchSearch;
  });
}

function renderTopBar() {
  const goldText = state.goldPrice ? `${Number(state.goldPrice).toLocaleString('pt-PT')}` : '—';
  const optionsHtml = ALBION_SERVERS.map(
    (s) =>
      `<option value="${s.id}" ${s.id === state.serverId ? 'selected' : ''}>${s.displayName} (${s.regionTag})</option>`
  ).join('');

  return `
    <header style="padding:12px 14px;display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:8px;border-bottom:1px solid rgba(255,255,255,0.08);">
      <div>
        <div style="font-weight:700;letter-spacing:0.06em;font-size:15px;">ALBION NEXUS</div>
        <div style="font-size:11px;opacity:0.7;">Dados reais · Albion Data Project</div>
      </div>
      <div style="display:flex;align-items:center;gap:8px;">
        <span style="padding:5px 10px;border-radius:999px;background:rgba(229,169,60,0.14);border:1px solid rgba(229,169,60,0.35);font-size:12px;">
          Ouro ${goldText}
        </span>
        <select id="serverSelect" style="padding:6px 10px;border-radius:10px;background:#151c2c;color:#fff;border:1px solid rgba(255,255,255,0.15);font-size:12px;">
          ${optionsHtml}
        </select>
      </div>
    </header>
  `;
}

function renderControls() {
  const tierOpts = [4, 5, 6, 7, 8]
    .map((t) => `<option value="${t}" ${t === state.tier ? 'selected' : ''}>${TIER_NAMES_PT[t] || `T${t}`}</option>`)
    .join('');
  const enchOpts = [0, 1, 2, 3, 4]
    .map((e) => `<option value="${e}" ${e === state.enchantment ? 'selected' : ''}>.${e}</option>`)
    .join('');
  const qualOpts = Object.entries(QUALITY_NAMES_PT)
    .map(([k, v]) => `<option value="${k}" ${Number(k) === state.quality ? 'selected' : ''}>${v}</option>`)
    .join('');
  const cityOpts = ALBION_CITIES.map(
    (c) => `<option value="${c.apiName}" ${c.apiName === state.city ? 'selected' : ''}>${c.displayName}</option>`
  ).join('');

  return `
    <section style="padding:12px 14px;display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:8px;">
      <select id="citySelect" style="padding:8px;border-radius:10px;background:#131926;color:#fff;border:1px solid rgba(255,255,255,0.12);">
        ${cityOpts}
      </select>
      <select id="tierSelect" style="padding:8px;border-radius:10px;background:#131926;color:#fff;border:1px solid rgba(255,255,255,0.12);">
        ${tierOpts}
      </select>
      <select id="enchSelect" style="padding:8px;border-radius:10px;background:#131926;color:#fff;border:1px solid rgba(255,255,255,0.12);">
        ${enchOpts}
      </select>
      <select id="qualSelect" style="padding:8px;border-radius:10px;background:#131926;color:#fff;border:1px solid rgba(255,255,255,0.12);">
        ${qualOpts}
      </select>
      <input id="searchInput" type="search" value="${state.search.replace(/"/g, '&quot;')}" placeholder="Pesquisar item..." style="grid-column:1/-1;padding:9px 12px;border-radius:10px;background:#131926;color:#fff;border:1px solid rgba(255,255,255,0.12);" />
    </section>
  `;
}

function renderMarketTab() {
  const items = getFilteredCatalog();
  const cards = items
    .map((item) => {
      const fullId = buildFullId(item.baseId, state.tier, state.enchantment);
      const title = displayNamePt(item, state.tier, state.enchantment);
      const row = state.prices[`${fullId}__${state.city.toLowerCase()}`];
      const sellMin = row?.sell_price_min || 0;
      const buyMax = row?.buy_price_max || 0;
      const isFav = state.favorites.includes(fullId);

      return `
        <div style="padding:10px 12px;border-radius:12px;background:#121826;border:1px solid rgba(255,255,255,0.08);display:flex;align-items:center;justify-content:space-between;gap:10px;">
          <div style="display:flex;align-items:center;gap:10px;min-width:0;">
            <img src="${renderIconUrl(fullId, state.quality)}" alt="${title}" width="42" height="42" loading="lazy" style="border-radius:8px;background:#0b0f18;flex-shrink:0;" />
            <div style="min-width:0;">
              <div style="font-weight:600;font-size:13px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${title}</div>
              <div style="font-size:11px;opacity:0.72;">${state.city} · Venda: ${formatSilver(sellMin)} · Compra: ${formatSilver(buyMax)}</div>
            </div>
          </div>
          <button data-fav="${fullId}" style="padding:6px 9px;border-radius:8px;background:rgba(255,255,255,0.06);color:#fff;border:1px solid rgba(255,255,255,0.12);cursor:pointer;">
            ${isFav ? '★' : '☆'}
          </button>
        </div>
      `;
    })
    .join('');

  return `
    <div style="padding:0 14px 16px;display:flex;flex-direction:column;gap:8px;">
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <span style="font-size:12px;opacity:0.75;">${items.length} itens no catálogo</span>
        <button id="refreshBtn" style="padding:6px 12px;border-radius:8px;background:#2563eb;color:#fff;border:none;font-size:12px;cursor:pointer;">
          ${state.loading ? 'A atualizar...' : 'Atualizar preços'}
        </button>
      </div>
      ${state.error ? `<div style="padding:8px 10px;border-radius:8px;background:rgba(239,68,68,0.15);color:#fca5a5;font-size:12px;">${state.error}</div>` : ''}
      ${cards || '<div style="padding:20px;text-align:center;opacity:0.7;">Nenhum item encontrado.</div>'}
    </div>
  `;
}

function renderOffersTab() {
  const rows = CATALOG_ITEMS.slice(0, 10).map((item) => {
    const fullId = buildFullId(item.baseId, state.tier, state.enchantment);
    const title = displayNamePt(item, state.tier, state.enchantment);
    const cityPrices = ALBION_CITIES.map((c) => {
      const p = state.prices[`${fullId}__${c.apiName.toLowerCase()}`]?.sell_price_min || 0;
      return { city: c.displayName, price: p };
    }).filter((x) => x.price > 0);

    cityPrices.sort((a, b) => a.price - b.price);
    const best = cityPrices[0];
    const worst = cityPrices[cityPrices.length - 1];
    const diff = best && worst ? worst.price - best.price : 0;

    return `
      <div style="padding:10px 12px;border-radius:12px;background:#121826;border:1px solid rgba(255,255,255,0.08);">
        <div style="font-weight:600;font-size:13px;">${title}</div>
        <div style="font-size:12px;opacity:0.8;margin-top:4px;">
          ${
            best && worst && diff > 0
              ? `Menor: ${best.city} (${formatSilver(best.price)}) → Maior: ${worst.city} (${formatSilver(worst.price)}) · Dif: ${formatSilver(diff)}`
              : 'Sem preços suficientes carregados. Toca em "Atualizar preços" no Mercado.'
          }
        </div>
      </div>
    `;
  });

  return `<div style="padding:0 14px 16px;display:flex;flex-direction:column;gap:8px;">${rows.join('')}</div>`;
}

function renderCalcTab() {
  const craftables = getCraftableItems();
  const current = findByBaseId(state.selectedBaseId) || craftables[0] || CATALOG_ITEMS[0];
  const opts = craftables
    .map(
      (c) =>
        `<option value="${c.baseId}" ${c.baseId === current.baseId ? 'selected' : ''}>${displayNamePt(c, state.tier, state.enchantment)}</option>`
    )
    .join('');

  const ingredients = resolveIngredientsForCraft(current, state.tier, state.enchantment);
  const ingHtml = ingredients.length
    ? ingredients
        .map(
          (ing) =>
            `<li style="padding:6px 0;border-bottom:1px solid rgba(255,255,255,0.06);display:flex;justify-content:space-between;font-size:13px;">
              <span>${ing.namePt}</span>
              <strong>${ing.quantity}x</strong>
            </li>`
        )
        .join('')
    : '<li style="font-size:13px;opacity:0.75;">Este item não tem receita de criação configurada.</li>';

  const bonusCityName = current.craftingRecipe?.bonusCity
    ? ALBION_CITIES.find((c) => c.id === current.craftingRecipe.bonusCity)?.displayName || current.craftingRecipe.bonusCity
    : 'Sem bónus de cidade específico';

  return `
    <div style="padding:0 14px 16px;display:flex;flex-direction:column;gap:10px;">
      <select id="calcItemSelect" style="padding:9px 10px;border-radius:10px;background:#131926;color:#fff;border:1px solid rgba(255,255,255,0.12);">
        ${opts}
      </select>
      <div style="padding:12px;border-radius:12px;background:#121826;border:1px solid rgba(255,255,255,0.08);">
        <div style="font-weight:700;font-size:14px;margin-bottom:4px;">${displayNamePt(current, state.tier, state.enchantment)}</div>
        <div style="font-size:12px;opacity:0.75;margin-bottom:10px;">Cidade de bónus: ${bonusCityName}</div>
        <ul style="list-style:none;padding:0;margin:0;">${ingHtml}</ul>
      </div>
    </div>
  `;
}

function renderItemsTab() {
  const catButtons = [
    { id: 'ALL', labelPt: 'Todos' },
    ...Object.values(ITEM_CATEGORIES),
  ]
    .map(
      (cat) =>
        `<button data-cat="${cat.id}" style="padding:6px 10px;border-radius:999px;font-size:12px;cursor:pointer;border:1px solid rgba(255,255,255,0.14);background:${state.category === cat.id ? '#2563eb' : '#131926'};color:#fff;">
          ${cat.labelPt}
        </button>`
    )
    .join('');

  const list = getFilteredCatalog()
    .map((item) => {
      const fullId = buildFullId(item.baseId, state.tier, state.enchantment);
      const title = displayNamePt(item, state.tier, state.enchantment);
      return `
        <div style="padding:10px 12px;border-radius:12px;background:#121826;border:1px solid rgba(255,255,255,0.08);display:flex;align-items:center;gap:10px;">
          <img src="${renderIconUrl(fullId, state.quality)}" alt="${title}" width="38" height="38" loading="lazy" style="border-radius:8px;background:#0b0f18;" />
          <div>
            <div style="font-weight:600;font-size:13px;">${title}</div>
            <div style="font-size:11px;opacity:0.7;">${item.subCategoryPt || item.category} · ${fullId}</div>
          </div>
        </div>
      `;
    })
    .join('');

  return `
    <div style="padding:0 14px 16px;display:flex;flex-direction:column;gap:10px;">
      <div style="display:flex;flex-wrap:wrap;gap:6px;">${catButtons}</div>
      <div style="display:flex;flex-direction:column;gap:8px;">${list}</div>
    </div>
  `;
}

function renderFavoritesTab() {
  if (!state.favorites.length) {
    return `<div style="padding:24px 14px;text-align:center;opacity:0.75;font-size:13px;">Ainda não tens itens nos favoritos. Toca em ☆ na aba Mercado.</div>`;
  }

  const cards = state.favorites
    .map((fullId) => {
      const entry = findByBaseId(fullId.split('@')[0]) || { namePt: fullId };
      return `
        <div style="padding:10px 12px;border-radius:12px;background:#121826;border:1px solid rgba(255,255,255,0.08);display:flex;justify-content:space-between;align-items:center;">
          <div>
            <div style="font-weight:600;font-size:13px;">${entry.namePt}</div>
            <div style="font-size:11px;opacity:0.7;">${fullId}</div>
          </div>
          <button data-fav="${fullId}" style="padding:6px 10px;border-radius:8px;background:rgba(239,68,68,0.16);color:#fca5a5;border:1px solid rgba(239,68,68,0.3);cursor:pointer;">
            Remover
          </button>
        </div>
      `;
    })
    .join('');

  return `<div style="padding:0 14px 16px;display:flex;flex-direction:column;gap:8px;">${cards}</div>`;
}

function renderBottomNav() {
  const tabs = [
    { id: 'market', label: 'Mercado' },
    { id: 'offers', label: 'Ofertas' },
    { id: 'calc', label: 'Calcular' },
    { id: 'items', label: 'Itens' },
    { id: 'favorites', label: 'Favoritos' },
  ];

  const btns = tabs
    .map(
      (t) =>
        `<button data-tab="${t.id}" style="flex:1;padding:10px 4px;background:none;border:none;color:${state.tab === t.id ? '#60a5fa' : '#9ca3af'};font-weight:${state.tab === t.id ? '700' : '500'};font-size:11px;cursor:pointer;">
          ${t.label}
        </button>`
    )
    .join('');

  return `
    <nav style="position:fixed;bottom:0;left:0;right:0;background:#0d121d;border-top:1px solid rgba(255,255,255,0.1);display:flex;">
      ${btns}
    </nav>
  `;
}

function bindEvents(root) {
  root.querySelector('#serverSelect')?.addEventListener('change', (e) => {
    state.serverId = e.target.value;
    refreshMarketData();
  });
  root.querySelector('#citySelect')?.addEventListener('change', (e) => {
    state.city = e.target.value;
    render();
  });
  root.querySelector('#tierSelect')?.addEventListener('change', (e) => {
    state.tier = clamp(Number(e.target.value), 4, 8);
    render();
  });
  root.querySelector('#enchSelect')?.addEventListener('change', (e) => {
    state.enchantment = clamp(Number(e.target.value), 0, 4);
    render();
  });
  root.querySelector('#qualSelect')?.addEventListener('change', (e) => {
    state.quality = clamp(Number(e.target.value), 1, 5);
    render();
  });
  root.querySelector('#searchInput')?.addEventListener('input', (e) => {
    state.search = e.target.value;
    render();
  });
  root.querySelector('#refreshBtn')?.addEventListener('click', () => {
    refreshMarketData();
  });
  root.querySelector('#calcItemSelect')?.addEventListener('change', (e) => {
    state.selectedBaseId = e.target.value;
    render();
  });

  root.querySelectorAll('[data-tab]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.tab = btn.getAttribute('data-tab');
      render();
    });
  });

  root.querySelectorAll('[data-cat]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.category = btn.getAttribute('data-cat');
      render();
    });
  });

  root.querySelectorAll('[data-fav]').forEach((btn) => {
    btn.addEventListener('click', () => {
      toggleFavorite(btn.getAttribute('data-fav'));
    });
  });
}

function getMountElement() {
  return (
    document.getElementById('app') ||
    document.getElementById('root') ||
    document.querySelector('main') ||
    document.body
  );
}

function render() {
  const root = getMountElement();
  if (!root) return;

  let bodyHtml = '';
  if (state.tab === 'market') bodyHtml = renderMarketTab();
  else if (state.tab === 'offers') bodyHtml = renderOffersTab();
  else if (state.tab === 'calc') bodyHtml = renderCalcTab();
  else if (state.tab === 'items') bodyHtml = renderItemsTab();
  else if (state.tab === 'favorites') bodyHtml = renderFavoritesTab();

  root.innerHTML = `
    <div style="min-height:100vh;padding-bottom:64px;background:#090d16;color:#f3f4f6;font-family:system-ui,-apple-system,sans-serif;">
      ${renderTopBar()}
      ${state.tab === 'market' || state.tab === 'items' ? renderControls() : ''}
      ${bodyHtml}
      ${renderBottomNav()}
    </div>
  `;

  bindEvents(root);
}

render();
refreshMarketData();
