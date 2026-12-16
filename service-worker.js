const CACHE_NAME='book-bloom-shell-v1';
const SHELL=['/','/manifest.webmanifest','/book-bloom-icon.svg'];
self.addEventListener('install',event=>{event.waitUntil(caches.open(CACHE_NAME).then(cache=>cache.addAll(SHELL)).then(()=>self.skipWaiting()));});
self.addEventListener('activate',event=>{event.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(key=>key!==CACHE_NAME).map(key=>caches.delete(key)))).then(()=>self.clients.claim()));});
self.addEventListener('fetch',event=>{
  const request=event.request;
  if(request.method!=='GET')return;
  const url=new URL(request.url);
  if(url.origin!==self.location.origin){
    if((request.destination==='script'||request.destination==='worker')&&/(cdn\.jsdelivr\.net|cdnjs\.cloudflare\.com)/.test(url.hostname)){
      event.respondWith(caches.open(CACHE_NAME).then(async cache=>{
        const cached=await cache.match(request);
        if(cached)return cached;
        const response=await fetch(request);
        if(response.ok||response.type==='opaque')await cache.put(request,response.clone());
        return response;
      }).catch(async()=>{const cached=await caches.match(request);if(cached)return cached;throw new Error('Script hors ligne indisponible')}));
    }
    return;
  }
  if(request.mode==='navigate'){
    event.respondWith(fetch(request).then(response=>{if(response.ok){const copy=response.clone();caches.open(CACHE_NAME).then(cache=>cache.put('/',copy));}return response;}).catch(()=>caches.match('/') ));
    return;
  }
  event.respondWith(caches.match(request).then(cached=>cached||fetch(request).then(response=>{if(response.ok){const copy=response.clone();caches.open(CACHE_NAME).then(cache=>cache.put(request,copy))}return response})));
});
