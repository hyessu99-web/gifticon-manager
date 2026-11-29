const CACHE='gifticon-shell-V16_261129-batch-help5';
const SHELL=['./','./index.html','./manifest.webmanifest','./cat-192.png','./cat-512.png','./icon-cat.svg'];
self.addEventListener('install',e=>e.waitUntil(caches.open(CACHE).then(c=>c.addAll(SHELL)).then(()=>self.skipWaiting())));
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(k=>k.startsWith('gifticon-shell-')&&k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',e=>{const r=e.request;if(r.method!=='GET'||new URL(r.url).origin!==self.location.origin)return;
if(r.mode==='navigate'){e.respondWith(fetch(r,{cache:'no-cache'}).catch(()=>caches.match('./index.html')));return;}
if(new URL(r.url).pathname.endsWith('/manifest.webmanifest')){e.respondWith(fetch(r,{cache:'no-cache'}).catch(()=>caches.match('./manifest.webmanifest')));return;}
if(SHELL.some(x=>new URL(x,self.registration.scope).href===r.url))e.respondWith(caches.match(r).then(v=>v||fetch(r)));});
