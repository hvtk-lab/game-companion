const topics = [...document.querySelectorAll('main details')]
const search = document.querySelector('[type=search]')
const button = document.querySelector('button')
const dev = document.querySelector('#dev')
const fold = text => text.normalize('NFD').replace(/\p{M}/gu,'').toLowerCase().replaceAll('đ','d')
search.hidden = button.hidden = false
try {
  localStorage.setItem('guide.lang',document.documentElement.lang)
  dev.checked = localStorage.getItem('guide.dev') === 'true'
} catch {}
dev.onchange = () => { try { localStorage.setItem('guide.dev',dev.checked) } catch {} }
function update() {
  const visible = topics.filter(t=>!t.hidden)
  document.querySelector('#empty').hidden = visible.length>0
  button.hidden = !visible.length
  button.textContent = visible.every(t=>t.open)?button.dataset.close:button.dataset.open
}
function filter() {
  const query = fold(search.value.trim())
  for(const t of topics) t.hidden = !fold(t.textContent).includes(query)
  update()
}
search.oninput = filter
button.onclick = () => {
  const open = button.textContent===button.dataset.open
  for(const t of topics) if(!t.hidden) t.open=open
}
for(const t of topics) t.ontoggle=update
function jump() {
  const topic = topics.find(t=>'#'+t.id===location.hash)
  if(topic){
    search.value=''
    filter()
    topic.open=true
    topic.scrollIntoView()
  }
  for(const a of document.querySelectorAll('nav a')) a.hash=location.hash
}
window.addEventListener('hashchange',jump)
document.addEventListener('click',e=>{
  const menu=document.querySelector('nav details')
  if(!menu.contains(e.target)) menu.open=false
})
jump()
