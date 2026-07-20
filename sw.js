const CACHE_NAME = "tiffin-cache-v2"; // bumped to invalidate old stale cache
const ASSETS = ["./manifest.json", "./icon.svg"];

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(ASSETS))
  );
  self.skipWaiting();
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    ).then(() => self.clients.claim())
  );
});

self.addEventListener("fetch", (event) => {
  // Never cache API calls — always go straight to the Java backend
  if (event.request.url.includes("/api/")) return;

  // Always fetch the HTML page itself fresh from the network (never serve a stale cached version)
  if (event.request.mode === "navigate" || event.request.url.endsWith(".html") || event.request.url.endsWith("/")) {
    event.respondWith(
      fetch(event.request).catch(() => caches.match(event.request))
    );
    return;
  }

  // For other static assets (icon, manifest), cache-first is fine
  event.respondWith(
    caches.match(event.request).then((cached) => cached || fetch(event.request))
  );
});