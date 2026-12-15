const articles = [...document.querySelectorAll('article')]
const links = [...document.querySelectorAll('aside a')]
const search = document.querySelector('[type=search]')
const dev = document.querySelector('#dev')
const toc = document.querySelector('aside details')
const mobile = matchMedia('(max-width:860px)')
const fold = text => text.normalize('NFD').replace(/\p{M}/gu,'').toLowerCase().replaceAll('đ','d')
search.hidden = false
try {
  localStorage.setItem('guide.lang',document.documentElement.lang)
  dev.checked = localStorage.getItem('guide.dev') === 'true'
} catch {}
function showTech() {
  for(const d of document.querySelectorAll('.tech')) d.open=dev.checked
}
showTech()
dev.onchange = () => {
  showTech()
  try { localStorage.setItem('guide.dev',dev.checked) } catch {}
}

function highlight(){
  const visible=articles.filter(a=>!a.hidden)
  const last=innerHeight+scrollY>=document.documentElement.scrollHeight-2
  const current=last?visible.at(-1):visible.filter(a=>a.getBoundingClientRect().top<=innerHeight*.28).at(-1)??visible[0]
  for(const link of links){
    if(link.hash==='#'+current?.id) link.setAttribute('aria-current','location')
    else link.removeAttribute('aria-current')
  }
}
function filter(){
  const query=fold(search.value.trim())
  articles.forEach((a,i)=>{
    a.hidden=links[i].hidden=!fold(a.textContent+' '+links[i].textContent).includes(query)
  })
  for(const group of toc.querySelectorAll('div')) group.hidden=!group.querySelector('a:not([hidden])')
  document.querySelector('#empty').hidden=articles.some(a=>!a.hidden)
  highlight()
}
search.oninput=filter
function resize(){
  toc.open=!mobile.matches
  highlight()
}
resize()
mobile.addEventListener('change',resize)
toc.addEventListener('click',event=>{
  if(mobile.matches && event.target.closest('a')) toc.open=false
})
function jump(){
  const hash=location.hash==='#limits'?'#help':location.hash
  const target=articles.find(a=>'#'+a.id===hash)
  if(target){
    search.value=''
    filter()
    target.scrollIntoView()
  }
  for(const a of document.querySelectorAll('nav a')) a.hash=hash
}
window.addEventListener('hashchange',jump)
window.addEventListener('scroll',highlight,{passive:true})
window.addEventListener('load',jump)
jump()

const dialog=document.querySelector('dialog')
for(const a of document.querySelectorAll('figure a')){
  a.onclick=event=>{
    if(event.ctrlKey || event.metaKey || !dialog.showModal) return
    event.preventDefault()
    const img=dialog.querySelector('img')
    img.src=a.href
    img.alt=a.querySelector('img').alt
    dialog.showModal()
  }
}
const zoom=dialog.querySelector('.zoom')
zoom.onclick=event=>{
  event.stopPropagation()
  const full=zoom.getAttribute('aria-pressed')!=='true'
  zoom.setAttribute('aria-pressed',String(full))
  if(full) dialog.scrollTo((dialog.scrollWidth-dialog.clientWidth)/2,(dialog.scrollHeight-dialog.clientHeight)/2)
}
dialog.onclose=()=>zoom.setAttribute('aria-pressed','false')
dialog.onclick=()=>dialog.close()
document.addEventListener('click',event=>{
  const menu=document.querySelector('nav details')
  if(!menu.contains(event.target)) menu.open=false
})
