// Cache first for an instant start in the shop aisle; the cache is refreshed in the background.
const CACHE = 'kilojust-v1';
const SHELL = ['./', 'index.html', 'app.css', 'app.js', 'start.js', 'manifest.webmanifest', 'icon.svg'];

self.addEventListener('install', (event) => {
  event.waitUntil(caches.open(CACHE).then((cache) => cache.addAll(SHELL)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', (event) => {
  event.waitUntil(caches.keys()
    .then((keys) => Promise.all(keys.filter((key) => key !== CACHE).map((key) => caches.delete(key))))
    .then(() => self.clients.claim()));
});

self.addEventListener('fetch', (event) => {
  const { request } = event;
  if (request.method !== 'GET' || new URL(request.url).origin !== location.origin) return;
  event.respondWith((async () => {
    const cache = await caches.open(CACHE);
    const cached = await cache.match(request, { ignoreSearch: true });
    const update = fetch(request).then(async (fresh) => {
      if (fresh.ok) await cache.put(request, fresh.clone());
      return fresh;
    });
    if (!cached) return update;
    event.waitUntil(update.catch(() => {}));
    return cached;
  })());
});
