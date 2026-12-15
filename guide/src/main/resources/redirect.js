const available = Array.from(document.links, link => link.lang)
let lang
try { lang=localStorage.getItem('guide.lang') } catch {}
const browser=navigator.language
if(!available.includes(lang)) lang=/^zh/i.test(browser)?(/Hant|TW|HK|MO/i.test(browser)?'zh-Hant':'zh-Hans'):browser.split('-')[0]
location.replace(new URL((available.includes(lang)?lang:'en')+'/index.html'+location.hash,document.baseURI))
