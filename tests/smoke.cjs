const { chromium } = require('playwright');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
(async()=>{
 const html=fs.readFileSync('index.html','utf8');
 for(const m of html.matchAll(/<script(?:\s[^>]*)?>([\s\S]*?)<\/script>/g)) if(m[1].trim())new vm.Script(m[1]);
 const browser=await chromium.launch({headless:true});
 const context=await browser.newContext({viewport:{width:390,height:844},isMobile:true,hasTouch:true,serviceWorkers:'block'});
 const page=await context.newPage();const errors=[];page.on('pageerror',e=>errors.push(e.message));page.on('dialog',d=>d.accept());
 await page.route('**/*',r=>new URL(r.request().url()).hostname==='127.0.0.1'?r.continue():r.abort());
 try{
 await page.goto('http://127.0.0.1:8765/',{waitUntil:'load'});
 await page.locator('#quickManualBtn').click();
 await page.locator('#fCode').fill('999988887777');
 await page.locator('#fBrand').fill('테스트 브랜드');
 await page.locator('#fTitle').fill('가상 교환권');
 await page.locator('#fExpiry').fill('2099-01-23');
 await page.locator('#saveCouponBtn').click();
 await page.getByText('테스트 브랜드',{exact:true}).first().waitFor();
 await page.reload();
 await page.getByText('테스트 브랜드',{exact:true}).first().waitFor();
 await page.locator('[data-action="detail"]').first().click();
 await page.locator('#detailModal.open').waitFor();
 await page.locator('#closeDetailModal').click();
 await page.locator('#bulk15').click();
 await page.locator('#all15').click();
 await page.locator('#delete15').click();
 await page.getByText('표시할 기프티콘이 없어요').waitFor();
 await page.reload();
 await page.getByText('표시할 기프티콘이 없어요').waitFor();
 await page.locator('#settingsBtn14').click();
 await page.locator('#openRestoreBtn').waitFor({state:'visible'});
 await page.keyboard.press('Escape');

// Instrument the actual OCR controller in the page's script scope.
// Only the expensive engine is replaced; real file input, modal and buttons remain.
await page.route('http://127.0.0.1:8765/',async route=>{
 const response=await route.fetch();
 const body=(await response.text()).replace('setTimeout(warmOcr,1200);','').replace('async function runOcrInternal(forceOverwrite = false, token= generation15) {','async function realRunOcrInternal(forceOverwrite = false, token= generation15) {').replace('const ocrButtons15=', 'window.__ocrTest={jobs:[]}; async function runOcrInternal(force,token){await new Promise(resolve=>window.__ocrTest.jobs.push({token,resolve}));if(token===generation15)document.getElementById("fBrand").value="OCR-"+token;} const ocrButtons15=');
 await route.fulfill({response,body});
});
await page.reload();
const png=Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+a0ioAAAAASUVORK5CYII=','base64');
for(let i=0;i<5;i++){
 await page.locator('#quickPhotoInput').setInputFiles({name:'synthetic.png',mimeType:'image/png',buffer:png});
 await page.waitForFunction(n=>window.__ocrTest.jobs.length===n,2*i+1);
 await page.locator('#closeEditModal').click();
 assert.equal(await page.locator('#editModal').evaluate(e=>e.classList.contains('open')),false);
 await page.locator('#quickPhotoInput').setInputFiles({name:'synthetic.png',mimeType:'image/png',buffer:png});
 await page.waitForFunction(n=>window.__ocrTest.jobs.length===n,2*i+2);
 await page.evaluate(i=>window.__ocrTest.jobs[2*i].resolve(),i);
 assert.equal(await page.locator('#fBrand').inputValue(),'');
 assert.equal(await page.locator('#runOcrBtn').isDisabled(),true);
 const token=await page.evaluate(i=>{const j=window.__ocrTest.jobs[2*i+1];j.resolve();return j.token;},i);
 await page.waitForFunction(t=>document.getElementById('fBrand').value==='OCR-'+t,token);
 await page.waitForFunction(()=>!document.getElementById('runOcrBtn').disabled);
 await page.locator('#closeEditModal').click();
}
console.log('PASS: five OCR cancel/restart UI cycles with simulated engine');

 assert.deepEqual(errors,[]);
 console.log('PASS: syntax, registration, persistence, detail, bulk deletion, settings');
 }catch(e){await page.screenshot({path:'test-failure.png',fullPage:true});throw e;}finally{await browser.close();}
})().catch(e=>{console.error(e);process.exitCode=1;});
