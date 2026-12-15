import { readFileSync, writeFileSync, mkdirSync, copyFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import assert from 'node:assert/strict'

process.chdir(fileURLToPath(new URL('.', import.meta.url)))
const out = '../build/site'
const root = out + '/guide/heroes-have-souls'
const langs = {en:'English', vi:'Tiếng Việt', 'zh-Hans':'简体中文', 'zh-Hant':'繁體中文', ja:'日本語', ko:'한국어'}
const git = 'https://github.com/hvtk-lab/'
const steam = 'https://steamcommunity.com/sharedfiles/filedetails/?id='
const version = 'v1.1.0'
const bridge = git+'game-bridge/blob/'+version+'/src/'
const plugin = bridge+'Hvtk.Bridge.Plugin/'
const sync = bridge+'Hvtk.Bridge.Core/Sync/'
const batch = 'POST /api/v1/events/batch'
const features = {
  start:['GET /ready → POST /api/v1/session/sync',sync+'BridgeConnection.cs'],
  visits:[batch+' · day_tick',plugin+'Lifecycle/WorldLifecycleCoordinator.cs'],
  friendship:[batch+' · day_tick',git+'hero-ai-server/blob/'+version+'/src/main/kotlin/io/github/hvtklab/heroai/server/domain/social/feature/decay/MonthlyDecayProcessor.kt'],
  battle:[batch+' · battle_ended',plugin+'Capture/BattleEventCapturer.cs'],
  proposals:[batch+' · player_decision',plugin+'Lifecycle/SocialSession.cs'],
  journal:['GET / POST /api/v1/social/journal',plugin+'Lifecycle/SocialSession.cs'],
  settings:['PUT /api/v1/social/settings',plugin+'Lifecycle/SimulationSettingsBinder.cs'],
  limits:['GET /api/v1/commands → POST /api/v1/commands/ack',plugin+'Commands/CommandExecutor.cs'],
  help:['GET /ready → GET /api/v1/status',sync+'BridgeHttpClient.cs']
}
const settings = [
  ['InteractionsPerHeroPerYear',15,'6–30'], ['SocialIntervalDays',7,'3–30'],
  ['ConflictLevel',2,'1–3'], ['MaxSwornSiblings',3,'1–10'],
  ['MaxRomanceAgeGap',15,'5–50'], ['AnnualDecayRatePercent','5%','0–20%']
]
function table(head, rows) {
  return '<table><thead><tr>'+head.map(x=>'<th>'+x+'</th>').join('')+'</tr></thead><tbody>'+
    rows.map(row=>'<tr>'+row.map(x=>'<td>'+x+'</td>').join('')+'</tr>').join('')+'</tbody></table>'
}
mkdirSync(root,{recursive:true})
for (const file of ['style.css','guide.js','hills.svg']) copyFileSync(file,root+'/'+file)
const nav = Object.entries(langs).map(([code,label])=>'<a lang="'+code+'" href="'+code+'/index.html">'+label+'</a>').join(' · ')
for(const [dir,base] of [[out,'guide/heroes-have-souls/'],[root,'']]){
  writeFileSync(dir+'/index.html',`<!doctype html><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
  <title>Heroes Have Souls</title><base href="${base||'./'}"><h1>Heroes Have Souls</h1>${nav}
  <script>
    const available = ${JSON.stringify(Object.keys(langs))}
    let lang
    try { lang=localStorage.getItem('guide.lang') } catch {}
    const browser=navigator.language
    if(!available.includes(lang)) lang=/^zh/i.test(browser)?(/Hant|TW|HK|MO/i.test(browser)?'zh-Hant':'zh-Hans'):browser.split('-')[0]
    location.replace(new URL((available.includes(lang)?lang:'en')+'/index.html'+location.hash,document.baseURI))
  </script>`)
}

for (const lang of Object.keys(langs)) {
  const rows=readFileSync('content/'+lang+'.txt','utf8').trim().split(/\r?\n/).map(line=>line.split('|'))
  const labels=rows.shift()
  assert.equal(labels.length,18,lang)
  assert.deepEqual(rows.map(r=>r[0]),Object.keys(features),lang)
  assert(rows.every(r=>r.length===4) && [labels,...rows].flat().every(x=>x.trim()&&!/[<>]/.test(x)),lang)
  const [title,intro,search,dev,toc,empty,updated,tip,def,range,points,compat,confess,marry,oath,source,expand,collapse]=labels
  const extras={
    start:`<p><a href="${steam}3815704903">TKUIKit ↗</a>　<a href="${steam}3855394991">Steam Workshop ↗</a></p>`,
    proposals:table(['',points,compat],[[confess,600,14],[marry,1000,20],[oath,1000,16]]),
    settings:table(['F10',def,range],settings)
  }
  const articles=rows.map(([id,q,body,tryIt],i)=>{
    const [api,url]=features[id]
    return `<details id="${id}" ${i===0?'open':''}>
      <summary><span>0${i+1}</span><strong>${q}</strong>${id==='battle'?'<small>'+updated+'</small>':''}</summary>
      <section><p>${body}</p>${extras[id]||''}
      <blockquote><b>${tip}</b> ${tryIt}</blockquote>
      <aside><code>${api}</code><a href="${url}">${source} · ${url.split('/').pop()} ↗</a></aside>
      <a class="anchor" href="#${id}"># ${q}</a></section></details>`
  }).join('\n')
  const options=Object.entries(langs).map(([code,name])=>`<a href="../${code}/index.html" lang="${code}" ${code===lang?'aria-current="page"':''}>${name}</a>`).join('')
  mkdirSync(root+'/'+lang,{recursive:true})
  writeFileSync(root+'/'+lang+'/index.html',`<!doctype html>
<html lang="${lang}"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Heroes Have Souls · ${title}</title><link rel="stylesheet" href="../style.css"><script defer src="../guide.js"></script></head>
<body><header><nav><b><i>義</i> HVTK Companion</b><details><summary>◎　${langs[lang]}　⌄</summary><div>${options}</div></details></nav>
<div class="hero"><div class="kicker">${title}　·　<a href="${git}game-bridge/releases/tag/${version}">${version} ↗</a></div>
<h1>Heroes Have Souls</h1><p>${intro}</p></div></header>
<main><div class="tools"><input hidden type="search" placeholder="${search}" aria-label="${search}"><label><input type="checkbox" id="dev"> ${dev}</label></div>
<div class="caption"><h2>${toc}</h2><button hidden data-open="${expand}" data-close="${collapse}">${expand}</button></div>
<p hidden id="empty" role="status">${empty}</p>${articles}
<footer><a href="${steam}3855394991">Steam Workshop ↗</a><a href="${git}hero-ai-contract/blob/main/docs/architecture/feature-map.md">Feature Map ↗</a><a href="${git}game-companion">GitHub ↗</a></footer></main></body></html>`)
}
console.log('Built 6 static guides in build/site')
