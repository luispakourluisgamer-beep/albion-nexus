import { SERVERS, CITIES, CATEGORIES, ITEMS, itemId, iconUrl, recipeFor } from './catalog.js?v=1.1.0';

const $ = (selector) => document.querySelector(selector);
const FAVORITES_KEY = 'albion-nexus:favorites';
const TIMEOUT_MS = 12000;
const prices = new Map();
let tab = 'market';
let controller = null;
let craftKey = 'MAIN_SWORD';
const craft = { rate: null, fee: 0, tax: 6.5, sellCity: CITIES[0] };

function readFavorites() {
  try {
    const saved = JSON.parse(localStorage.getItem(FAVORITES_KEY));
    return Array.isArray(saved) ? saved : [];
  } catch {
    return [];
  }
}
let favorites = readFavorites();

function saveFavorites() {
  try {
    localStorage.setItem(FAVORITES_KEY, JSON.stringify(favorites));
  } catch {
    setStatus('Não foi possível guardar os favoritos neste navegador.', true);
  }
}

const options = (entries, selected) => entries
  .map(([value, label]) => `<option value="${value}"${String(value) === String(selected) ? ' selected' : ''}>${label}</option>`)
  .join('');
const same = (list) => list.map((value) => [value, value]);
const silver = (value) => (value ? Math.round(value).toLocaleString('pt-PT') : '—');

function setStatus(text, isError = false) {
  $('#status').textContent = text;
  $('#status').className = isError ? 'error' : '';
}

function filters() {
  return {
    server: $('#server').value,
    city: $('#city').value,
    category: $('#category').value,
    tier: Number($('#tier').value),
    enchant: Number($('#enchant').value),
    quality: Number($('#quality').value),
    search: $('#search').value.trim().toLowerCase()
  };
}

function toRow(item, tier, enchant, quality) {
  const q = item.quality ? quality : 1;
  return { item, tier, enchant, quality: q, id: itemId(item, tier, enchant), fav: `${item.key}|${tier}|${enchant}|${q}` };
}

function visibleRows() {
  if (tab === 'favorites') {
    return favorites.flatMap((fav) => {
      const [key, tier, enchant, quality] = fav.split('|');
      const item = ITEMS.find((entry) => entry.key === key && (!entry.tier || entry.tier === Number(tier)));
      return item ? [toRow(item, Number(tier), Number(enchant), Number(quality))] : [];
    });
  }
  const f = filters();
  return ITEMS
    .filter((item) => (!f.category || item.category === f.category)
      && (!item.tier || item.tier === f.tier)
      && f.enchant <= item.maxEnchant)
    .map((item) => toRow(item, f.tier, f.enchant, f.quality))
    .filter((row) => `${row.item.name} ${row.id}`.toLowerCase().includes(f.search));
}

const priceOf = (id, quality, city) => prices.get(`${filters().server}|${id}|${quality}|${city}`) || {};

function age(date) {
  if (!date || date.startsWith('0001')) return '';
  const minutes = Math.max(0, Math.round((Date.now() - Date.parse(`${date}Z`)) / 60000));
  if (minutes < 60) return ` (há ${minutes} min)`;
  if (minutes < 1440) return ` (há ${Math.round(minutes / 60)} h)`;
  return ` (há ${Math.round(minutes / 1440)} d)`;
}

async function getJson(url, signal) {
  const response = await fetch(url, { signal, cache: 'no-store' });
  if (!response.ok) throw new Error(response.status === 429 ? 'limite de pedidos atingido, aguarde um minuto' : `HTTP ${response.status}`);
  return response.json();
}

function craftContext() {
  const f = filters();
  const craftable = ITEMS.filter((item) => (item.materials || item.category === 'refined')
    && f.enchant <= item.maxEnchant);
  const item = craftable.find((entry) => entry.key === craftKey) || craftable[0];
  return { f, craftable, item, row: toRow(item, f.tier, f.enchant, 1), recipe: recipeFor(item, f.tier, f.enchant) };
}

const dialog = document.createElement('dialog');
document.body.append(dialog);
const BATCH_SIZE = 60; // keeps each request below the API URL length limit

async function fetchPrices(ids, qualities, server, signal) {
  const unique = [...new Set(ids)];
  const query = new URLSearchParams({ locations: CITIES.join(','), qualities: [...new Set(qualities)].join(',') });
  const requests = [];
  for (let start = 0; start < unique.length; start += BATCH_SIZE) {
    const batch = unique.slice(start, start + BATCH_SIZE).join(',');
    requests.push(getJson(`${SERVERS[server]}/api/v2/stats/prices/${batch}.json?${query}`, signal));
  }
  for (const entry of (await Promise.all(requests)).flat()) {
    prices.set(`${server}|${entry.item_id}|${entry.quality}|${entry.city}`, entry);
  }
}

function renderDetails(row, note) {
  const lines = CITIES.map((city) => {
    const price = priceOf(row.id, row.quality, city);
    return `<tr><th>${city}</th><td>${silver(price.sell_price_min)}<small>${age(price.sell_price_min_date)}</small></td>
      <td>${silver(price.buy_price_max)}<small>${age(price.buy_price_max_date)}</small></td></tr>`;
  });
  const hasRecipe = recipeFor(row.item, row.tier, row.enchant) !== null;
  dialog.innerHTML = `<div class="box">
    <img src="${iconUrl(row.id, row.quality)}" alt="" width="72" height="72">
    <h2>${row.item.name} T${row.tier}.${row.enchant}</h2><small>${row.id}, qualidade ${row.quality}</small>
    <table><tr><th>Cidade</th><th>Venda mín.</th><th>Compra máx.</th></tr>${lines.join('')}</table>
    <p role="status">${note}</p>
    ${hasRecipe ? '<button class="primary" data-action="craft">Abrir na Calculadora</button>' : '<p>Sem receita na calculadora.</p>'}
    <button data-action="close">Fechar</button>
  </div>`;
}

async function openDetails(row) {
  const { server } = filters();
  dialog.dataset.row = row.fav;
  renderDetails(row, 'A carregar preços…');
  dialog.showModal();
  const own = new AbortController();
  const timer = setTimeout(() => own.abort(), TIMEOUT_MS);
  let note = '“—” significa sem dados.';
  try {
    await fetchPrices([row.id], [row.quality], server, own.signal);
  } catch {
    note = 'Não foi possível atualizar. Feche e abra para tentar de novo.';
  } finally {
    clearTimeout(timer);
  }
  if (dialog.open && dialog.dataset.row === row.fav) renderDetails(row, note);
}

dialog.addEventListener('click', (event) => {
  const action = event.target === dialog ? 'close' : event.target.dataset.action;
  if (!action) return;
  const row = visibleRows().find((entry) => entry.fav === dialog.dataset.row);
  dialog.close();
  if (action !== 'craft' || !row) return;
  craftKey = row.item.key;
  $('#tier').value = row.tier;
  $('#enchant').value = row.enchant;
  tab = 'craft';
  load();
  window.scrollTo(0, 0);
});

function openCard(event) {
  const card = event.target.closest('[data-row]');
  if (!card || event.target.closest('button') || !['market', 'items'].includes(tab)) return;
  const row = visibleRows().find((entry) => entry.fav === card.dataset.row);
  if (row) openDetails(row);
}

async function load() {
  render();
  controller?.abort();
  if (tab === 'items') {
    setStatus('');
    return;
  }
  const own = new AbortController();
  controller = own;
  const timer = setTimeout(() => own.abort('timeout'), TIMEOUT_MS);
  const { server } = filters();
  let ids;
  let qualities;
  if (tab === 'craft') {
    const { row, recipe } = craftContext();
    ids = [row.id, ...recipe.map((part) => part.id)];
    qualities = [1];
  } else {
    const rows = visibleRows();
    ids = rows.map((row) => row.id);
    qualities = rows.map((row) => row.quality);
  }
  loadGold(server, own.signal);
  if (!ids.length) {
    clearTimeout(timer);
    setStatus('');
    return;
  }
  setStatus('A carregar preços…');
  try {
    await fetchPrices(ids, qualities, server, own.signal);
    if (controller !== own) return;
    render();
    setStatus(`Atualizado às ${new Date().toLocaleTimeString('pt-PT')}. “—” significa sem dados recentes.`);
  } catch (error) {
    if (controller !== own) return;
    const reason = own.signal.reason === 'timeout' ? 'a API demorou demasiado' : error.message;
    setStatus(`Falha ao obter preços: ${reason}. Toque em “Atualizar preços” para tentar de novo.`, true);
  } finally {
    clearTimeout(timer);
  }
}

async function loadGold(server, signal) {
  $('#gold').textContent = '…';
  try {
    const data = await getJson(`${SERVERS[server]}/api/v2/stats/gold.json?count=1`, signal);
    if (server === filters().server) $('#gold').textContent = silver(data[0]?.price);
  } catch {
    if (server === filters().server) $('#gold').textContent = 'indisponível';
  }
}

function marketPrices(row) {
  const price = priceOf(row.id, row.quality, filters().city);
  return `<span>Venda mín. <strong>${silver(price.sell_price_min)}</strong>${age(price.sell_price_min_date)}</span>
    <span>Compra máx. <strong>${silver(price.buy_price_max)}</strong>${age(price.buy_price_max_date)}</span>`;
}

function offerPrices(row) {
  const list = CITIES
    .map((city) => ({ city, ...priceOf(row.id, row.quality, city) }))
    .filter((price) => price.sell_price_min > 0)
    .sort((a, b) => a.sell_price_min - b.sell_price_min);
  if (list.length < 2) return '<span>Dados insuficientes para comparar.</span>';
  const low = list[0];
  const high = list[list.length - 1];
  const diff = high.sell_price_min - low.sell_price_min;
  return `<span>Menor: ${low.city} <strong>${silver(low.sell_price_min)}</strong>${age(low.sell_price_min_date)}</span>
    <span>Maior: ${high.city} <strong>${silver(high.sell_price_min)}</strong>${age(high.sell_price_min_date)}</span>
    <span class="good">Diferença ${silver(diff)} (${Math.round(diff / low.sell_price_min * 100)}%)</span>`;
}

function rowHtml(row) {
  const isFavorite = favorites.includes(row.fav);
  let details = '';
  if (tab === 'items') details = `<span>${CATEGORIES[row.item.category]}${row.item.bonus ? `, bónus em ${row.item.bonus}` : ''}</span>`;
  else if (tab === 'offers') details = offerPrices(row);
  else details = marketPrices(row);
  return `<article class="row" data-row="${row.fav}" tabindex="0">
    <img src="${iconUrl(row.id, row.quality)}" alt="" loading="lazy" width="56" height="56">
    <div><h2>${row.item.name} T${row.tier}.${row.enchant}</h2><small>${row.id}, qualidade ${row.quality}</small></div>
    <button class="fav" data-fav="${row.fav}" aria-pressed="${isFavorite}" aria-label="${isFavorite ? 'Remover dos' : 'Adicionar aos'} favoritos">${isFavorite ? '★' : '☆'}</button>
    <div class="prices">${details}</div>
  </article>`;
}

function defaultRate(item, city) {
  const hasBonus = item.bonus === city;
  if (!hasBonus) return 15.2;
  return item.category === 'refined' ? 36.7 : 24.8;
}

function renderCraft() {
  const { f, craftable, item, row, recipe } = craftContext();
  craftKey = item.key;
  $('#view').innerHTML = `<div class="box">
    <label>Item a produzir<select data-craft="item">${options(craftable.map((entry) => [entry.key, entry.name]), item.key)}</select></label>
    <label>Cidade de venda<select data-craft="sellCity">${options(same(CITIES), craft.sellCity)}</select></label>
    <label>Quantidade<input data-craft="amount" type="number" min="1" value="${craft.amount || 1}"></label>
    <label>Taxa de retorno % (vazio = automática)<input data-craft="rate" type="number" min="0" max="80" step="0.1" value="${craft.rate ?? ''}" placeholder="${defaultRate(item, f.city)}"></label>
    <label>Taxa da estação (prata por item)<input data-craft="fee" type="number" min="0" value="${craft.fee}"></label>
    <label>Impostos de venda<select data-craft="tax">${options([[6.5, 'Premium (6,5%)'], [10.5, 'Sem premium (10,5%)']], craft.tax)}</select></label>
  </div><div class="box" id="result"></div>`;
  renderResult(item, row, recipe, f);
}

function renderResult(item, row, recipe, f) {
  const amount = Math.max(1, Number(craft.amount) || 1);
  const rate = Math.min(80, Math.max(0, craft.rate ?? defaultRate(item, f.city)));
  let cost = 0;
  let missing = false;
  const lines = recipe.map((part) => {
    const unit = priceOf(part.id, 1, f.city).sell_price_min || 0;
    if (!unit) missing = true;
    cost += unit * part.qty * amount * (1 - rate / 100);
    return `<tr><td>${part.name}.${f.enchant && !part.id.includes('@') ? 0 : f.enchant}</td><td>${part.qty * amount}</td><td>${silver(unit)}</td></tr>`;
  });
  cost += craft.fee * amount;
  const sale = priceOf(row.id, 1, craft.sellCity).sell_price_min || 0;
  const revenue = sale * amount * (1 - craft.tax / 100);
  const profit = revenue - cost;
  const summary = missing || !sale
    ? '<p class="bad">Faltam preços para calcular o lucro. Atualize ou mude de cidade.</p>'
    : `<p>Custo líquido ${silver(cost)}, receita líquida ${silver(revenue)}</p>
       <h2 class="${profit >= 0 ? 'good' : 'bad'}">${profit >= 0 ? 'Lucro' : 'Prejuízo'} ${silver(Math.abs(profit))}</h2>`;
  $('#result').innerHTML = `<h2>${item.name} T${f.tier}.${f.enchant}</h2>
    <p>Compra e produção em ${f.city}. Cidade com bónus: <strong>${item.bonus}</strong>. Retorno: ${rate}%.</p>
    <table><tr><th>Ingrediente</th><th>Qtd.</th><th>Preço unit.</th></tr>${lines.join('')}</table>${summary}`;
}

function render() {
  document.querySelectorAll('[data-tab]').forEach((button) => {
    if (button.dataset.tab === tab) button.setAttribute('aria-current', 'page');
    else button.removeAttribute('aria-current');
  });
  $('#filters').hidden = false;
  $('#refresh').hidden = tab === 'items';
  if (tab === 'craft') {
    renderCraft();
    return;
  }
  const rows = visibleRows();
  const empty = tab === 'favorites'
    ? 'Ainda não há favoritos. Toque em ☆ num item para o guardar.'
    : 'Nenhum item corresponde. Mude o tier, encantamento, categoria ou pesquisa.';
  $('#view').innerHTML = rows.length ? rows.map(rowHtml).join('') : `<p>${empty}</p>`;
}

function init() {
  $('#server').innerHTML = options(same(Object.keys(SERVERS)));
  $('#city').innerHTML = options(same(CITIES));
  $('#category').innerHTML = options([['', 'Todas'], ...Object.entries(CATEGORIES)]);
  $('#tier').innerHTML = options([4, 5, 6, 7, 8].map((t) => [t, `T${t}`]));
  $('#enchant').innerHTML = options([0, 1, 2, 3, 4].map((e) => [e, `.${e}`]));
  $('#quality').innerHTML = options([[1, 'Normal'], [2, 'Boa'], [3, 'Excecional'], [4, 'Excelente'], [5, 'Obra-prima']]);

  $('#tabs').addEventListener('click', (event) => {
    const button = event.target.closest('[data-tab]');
    if (!button) return;
    tab = button.dataset.tab;
    load();
  });
  $('#filters').addEventListener('change', (event) => {
    if (event.target.id !== 'search') load();
  });
  let debounce;
  $('#search').addEventListener('input', () => {
    clearTimeout(debounce);
    debounce = setTimeout(load, 400);
  });
  $('#refresh').addEventListener('click', load);
  $('#view').addEventListener('click', (event) => {
    const button = event.target.closest('[data-fav]');
    if (!button) return;
    const key = button.dataset.fav;
    favorites = favorites.includes(key) ? favorites.filter((fav) => fav !== key) : [...favorites, key];
    saveFavorites();
    render();
  });
  $('#view').addEventListener('click', openCard);
  $('#view').addEventListener('keydown', (event) => {
    if (event.key === 'Enter') openCard(event);
  });
  $('#view').addEventListener('change', (event) => {
    const field = event.target.dataset.craft;
    if (!field) return;
    const { value } = event.target;
    if (field === 'item') {
      craftKey = value;
      load();
      return;
    }
    if (field === 'sellCity') craft.sellCity = value;
    else if (field === 'rate') craft.rate = value === '' ? null : Number(value);
    else craft[field] = Number(value);
    const { item, row, recipe, f } = craftContext();
    renderResult(item, row, recipe, f);
  });
  // Broken icons are hidden so they never break the layout.
  $('#view').addEventListener('error', (event) => {
    if (event.target.tagName === 'IMG') event.target.style.visibility = 'hidden';
  }, true);
  load();
}

init();
