import { readFileSync, writeFileSync, mkdirSync, copyFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import assert from 'node:assert/strict'

process.chdir(fileURLToPath(new URL('.', import.meta.url)))
const out = '../build/site'
const root = out + '/guide/heroes-have-souls'
const langs = {en:'English', 'zh-Hans':'简体中文', 'zh-Hant':'繁體中文', ja:'日本語', ko:'한국어', vi:'Tiếng Việt'}
const git = 'https://github.com/hvtk-lab/'
const steam = 'https://steamcommunity.com/sharedfiles/filedetails/?id='
const version = 'v1.1.0'
const bridge = git+'game-bridge/blob/'+version+'/src/'
const plugin = bridge+'Hvtk.Bridge.Plugin/'
const sync = bridge+'Hvtk.Bridge.Core/Sync/'
const batch = 'POST /api/v1/events/batch'
const social = git+'hero-ai-server/blob/'+version+'/src/main/kotlin/io/github/hvtklab/heroai/server/domain/social/'
const features = {
  compatibility:[batch+' · day_tick',social+'compatibility/CompatibilityCalculator.kt',social+'model/Relationship.kt'],
  rivals:[batch+' · player_decision',social+'feature/rivalry/LoveRivalEvaluator.kt',social+'feature/rivalry/LoveRivalDecisionHandler.kt'],
  start:['GET /ready → POST /api/v1/session/sync',sync+'BridgeConnection.cs'],
  visits:[batch+' · day_tick',social+'feature/interaction/DailySocialProcessor.kt',social+'feature/interaction/SocialInteractionResolver.kt'],
  friendship:[batch+' · day_tick',git+'hero-ai-server/blob/'+version+'/src/main/kotlin/io/github/hvtklab/heroai/server/domain/social/feature/decay/MonthlyDecayProcessor.kt'],
  battle:[batch+' · battle_ended',plugin+'Capture/BattleEventCapturer.cs',social+'feature/battle/BattleBondProcessor.kt'],
  proposals:[batch+' · player_decision',social+'feature/milestone/MonthlyMajorEventsProcessor.kt',plugin+'Lifecycle/SocialSession.cs'],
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

const matrices = {
  settings,
  presets: [['20 / 7 / 2'], ['15 / 7 / 1'], ['20 / 7 / 3']],
  thresholds: [[600,14],[1000,20],[1000,16]],
  battle: [['+4–8','+1–3'],['+2–5','0'],['+1–4','+1–2'],['+1–3','0'],['+3','+1']],
  base: [['+18 / +12 / +6'],['+10'],['+6 × 1–3'],['−12'],['−10'],['−10'],['−4']],
  risk: [['−3'],['−1 / 250'],['+15'],['+4 / −2']]
}
const riskBase = [['C ≥ 25','5%'],['10 ≤ C ≤ 24','8%'],['−4 ≤ C ≤ 9','12%'],['C ≤ −5','16% + 2 × (−5 − C)%']]
const groups = {
  start:['start','journal'], mechanics:['visits','compatibility','battle','friendship'],
  milestones:['proposals','rivals'], tuning:['settings','help']
}
const tables = {visits:'risk',compatibility:'base',battle:'battle',proposals:'thresholds',settings:'settings'}
const text = value => assert(typeof value==='string' && value.trim() && !/[<>"]/u.test(value), 'Invalid guide text: '+value)
function renderTable(spec,expected) {
  if(!expected) { assert(spec==null); return '' }
  assert.equal(spec.key,expected)
  const {key,head,labels}=spec
  head.forEach(text)
  let rows=matrices[key]
  if(key!=='settings'){
    assert.equal(labels.length, rows.length)
    labels.forEach(text)
    rows=rows.map((row,i)=>[labels[i],...row])
  }
  if(key==='risk') rows=[...riskBase,...rows,['ConflictLevel 1 / 2 / 3','×0.5 / ×1 / ×1.5']]
  assert(rows.every(row=>row.length===head.length))
  if(key==='risk') text(spec.example)
  return table(head,rows)+(key==='risk'?`<p class="example">${spec.example}</p>`:'')
}

function figure(f) {
  if(f==null) return ''
  text(f.alt)
  text(f.caption)
  assert.match(f.src,/^images\/[a-z0-9-]+\.png$/)
  const png=readFileSync(f.src)
  assert.equal(png.subarray(0,8).toString('hex'),'89504e470d0a1a0a')
  mkdirSync(root+'/images',{recursive:true})
  copyFileSync(f.src,root+'/'+f.src)
  return `<figure><a href="../${f.src}"><img src="../${f.src}" alt="${f.alt}" loading="lazy"
    width="${png.readUInt32BE(16)}" height="${png.readUInt32BE(20)}"></a><figcaption>${f.caption}</figcaption></figure>`
}

for(const lang of Object.keys(langs)){
  const {meta,groups:categories,sections}=JSON.parse(readFileSync('content/'+lang+'.json','utf8'))
  const {title,intro,searchPlaceholder:search,devToggle:dev,tocTitle:toc,emptyState:empty,tryItLabel:tip,sourceLabel:source,close}=meta
  ;[title,intro,search,dev,toc,empty,tip,source,close].forEach(text)
  assert.deepEqual(categories.map(g=>g.id),Object.keys(groups))
  assert.deepEqual(sections.map(s=>s.id),Object.values(groups).flat())
  const number = s=>String(sections.indexOf(s)+1).padStart(2,'0')
  const links=categories.map(g=>{
    text(g.label)
    const items=sections.filter(s=>s.group===g.id)
    assert.deepEqual(items.map(s=>s.id),groups[g.id])
    return `<div><b>${g.label}</b>${items.map(s=>`<a href="#${s.id}"><span>${number(s)}</span>${s.title}</a>`).join('')}</div>`
  }).join('')
  const articles=sections.map(s=>{
    const {id,question,tldr,bullets,tryIt,badge}=s
    assert(Array.isArray(bullets)&&bullets.length)
    ;[s.title,question,tldr,...bullets,tryIt].forEach(text)
    if(id==='battle'||badge) assert.equal(badge,version)
    const [api,...urls]=features[id]
    const list=id==='start'?'ol':'ul'
    return `<article id="${id}">
      <h2><a href="#${id}"><span>${number(s)}</span>${question}</a>${badge?'<small>'+badge+'</small>':''}</h2>
      <p class="lead">${tldr}</p>
      <${list}>${bullets.map(b=>'<li>'+b+'</li>').join('')}</${list}>
      ${id==='start'?`<p><a href="${steam}3815704903">TKUIKit ↗</a>　<a href="${steam}3855394991">Steam Workshop ↗</a></p>`:''}
      ${renderTable(s.table,tables[id])}${renderTable(s.presets,id==='settings'?'presets':null)}
      ${figure(s.figure)}
      <blockquote><b>${tip}</b>${tryIt}</blockquote>
      <details class="tech"><summary>${dev}</summary><code>${api}</code>
        ${urls.map(url=>`<a href="${url}">${source} · ${url.split('/').pop()} ↗</a>`).join('')}
      </details>
    </article>`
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
<div class="layout">
<aside><details open><summary>${toc}</summary>${links}</details></aside>
<div class="articles"><p hidden id="empty" role="status">${empty}</p>${articles}</div></div>
<dialog aria-label="${title}"><button aria-label="${close}">×</button><button class="zoom" aria-pressed="false"><img alt=""></button></dialog>
<footer><a href="${steam}3855394991">Steam Workshop ↗</a><a href="${git}hero-ai-contract/blob/main/docs/architecture/feature-map.md">Feature Map ↗</a><a href="${git}game-companion">GitHub ↗</a></footer></main></body></html>`)
}
console.log('Built 6 static guides in build/site')
