const CACHE_NAME = 'albion-nexus-shell-v1';

const APP_SHELL_ASSETS = [
  './',
  './index.html',
  './styles.css',
  './catalog.js',
  './app.js',
  './manifest.webmanifest',
  './icons/icon-192.png',
  './icons/icon-512.png',
  './assets/nexus-banner.jpg',
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(APP_SHELL_ASSETS))
  );
  self.skipWaiting();
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(
        keys
          .filter((key) => key !== CACHE_NAME)
          .map((oldKey) => caches.delete(oldKey))
      )
    )
  );
  self.clients.claim();
});

self.addEventListener('fetch', (event) => {
  const req = event.request;
  if (req.method !== 'GET') return;

  const url = new URL(req.url);

  // Never cache live market API responses in SW (managed transparently via Indexed/localStorage snapshot cache)
  if (
    url.pathname.startsWith('/api/aodp/') ||
    url.hostname.includes('albion-online-data.com') ||
    url.hostname.includes('render.albiononline.com')
  ) {
    event.respondWith(fetch(req));
    return;
  }

  // Same-origin app shell: network-first for HTML, cache-first for static assets
  if (url.origin === self.location.origin) {
    if (req.mode === 'navigate') {
      event.respondWith(
        fetch(req).catch(() => caches.match('./index.html'))
      );
      return;
    }

    event.respondWith(
      caches.match(req).then((cached) => {
        if (cached) return cached;
        return fetch(req).then((response) => {
          if (response && response.status === 200 && response.type === 'basic') {
            const copy = response.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put(req, copy));
          }
          return response;
        });
      })
    );
  }
});
