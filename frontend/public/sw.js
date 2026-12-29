/**
 * @file 博客 Service Worker
 * @desc 仅缓存同源静态资源，接口与管理后台请求直接走网络，保证数据实时性与后台可用
 */
const CACHE_NAME = 'blog-static-v1'
const PRECACHE = ['/', '/index.html', '/manifest.webmanifest', '/icon.svg']

self.addEventListener('install', (event) => {
  event.waitUntil(caches.open(CACHE_NAME).then((cache) => cache.addAll(PRECACHE)).then(() => self.skipWaiting()))
})

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) => Promise.all(keys.filter((key) => key !== CACHE_NAME).map((key) => caches.delete(key))))
      .then(() => self.clients.claim())
  )
})

self.addEventListener('fetch', (event) => {
  const req = event.request
  if (req.method !== 'GET') return
  const url = new URL(req.url)
  // 接口、若依后台与站点地图不缓存，避免脏数据与后台误命中
  if (url.origin !== self.location.origin || /^\/(api|admin-api|admin-console)\//.test(url.pathname)
    || url.pathname === '/sitemap.xml' || url.pathname === '/robots.txt') {
    return
  }
  if (req.mode === 'navigate') {
    event.respondWith(fetch(req).catch(() => caches.match('/index.html')))
    return
  }
  event.respondWith(
    caches.match(req).then((cached) => cached || fetch(req).then((res) => {
      if (res.ok) {
        const copy = res.clone()
        caches.open(CACHE_NAME).then((cache) => cache.put(req, copy))
      }
      return res
    }))
  )
})
