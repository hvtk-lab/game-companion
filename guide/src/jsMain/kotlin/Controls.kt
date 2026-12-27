import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.*
import org.w3c.dom.events.MouseEvent

fun stored(key: String) = runCatching { window.localStorage.getItem(key) }.getOrNull()

fun save(key: String, value: String) {
    runCatching { window.localStorage.setItem(key, value) }
}

private fun elements(selector: String) = document.querySelectorAll(selector).asList().map { it as HTMLElement }

private val searchSeparators = Regex("[^\\p{L}\\p{N}]+")

private fun fold(text: String): String {
    val normalized: String = text.asDynamic().normalize("NFD")
    return normalized.replace(Regex("\\p{M}"), "").lowercase().replace('đ', 'd')
        .replace(searchSeparators, " ").trim()
}

fun bindControls(locale: String) {
    val dev = document.getElementById("dev") as HTMLInputElement
    val details = elements(".tech")
    fun showTech() = details.forEach { it.asDynamic().open = dev.checked }
    save("guide.lang", locale)
    dev.checked = stored("guide.dev") == "true"
    showTech()
    dev.addEventListener("change", {
        showTech()
        save("guide.dev", dev.checked.toString())
    })
    val menu = document.querySelector("nav details")!!
    document.addEventListener("click", {
        if (!menu.contains(it.target as? Node)) menu.removeAttribute("open")
    })
    bindNavigation()
    bindImages()
}

private fun bindNavigation() {
    val articles = elements("article")
    val links = elements("aside a")
    val groups = elements("aside div")
    val index = articles.mapIndexed { i, article ->
        fold("${article.textContent} ${links[i].textContent} ${article.getAttribute("data-search-aliases").orEmpty()}")
    }
    val search = document.querySelector("[type=search]") as HTMLInputElement
    val empty = document.getElementById("empty") as HTMLElement
    val toc = document.querySelector("aside details")!!
    val mobile = window.matchMedia("(max-width:860px)")

    fun highlight() {
        val visible = articles.filterNot { it.hidden }
        val bottom = window.innerHeight + window.scrollY >= document.documentElement!!.scrollHeight - 2
        val current = if (bottom) visible.lastOrNull() else {
            visible.lastOrNull { it.getBoundingClientRect().top <= window.innerHeight * 0.28 } ?: visible.firstOrNull()
        }
        for (link in links) {
            if (link.getAttribute("href") == "#${current?.id}") link.setAttribute("aria-current", "location")
            else link.removeAttribute("aria-current")
        }
    }

    fun filter() {
        val terms = fold(search.value).split(' ').filter(String::isNotEmpty)
        articles.forEachIndexed { i, article ->
            article.hidden = terms.any { it !in index[i] }
            links[i].hidden = article.hidden
        }
        groups.forEach { it.hidden = it.querySelector("a:not([hidden])") == null }
        empty.hidden = articles.any { !it.hidden }
        highlight()
    }

    fun jump() {
        val hash = window.location.hash.let { if (it == "#limits") "#help" else it }
        articles.find { "#${it.id}" == hash }?.let {
            search.value = ""
            filter()
            it.scrollIntoView()
        }
        elements("nav a").forEach { (it as HTMLAnchorElement).hash = hash }
    }

    fun resize() {
        toc.asDynamic().open = !mobile.matches
        highlight()
    }

    search.hidden = false
    search.addEventListener("input", { filter() })
    mobile.addEventListener("change", { resize() })
    links.forEach { link -> link.addEventListener("click", { if (mobile.matches) toc.removeAttribute("open") }) }
    window.addEventListener("hashchange", { jump() })
    window.addEventListener("scroll", { highlight() })
    resize()
    jump()
}

private fun bindImages() {
    val dialog = document.querySelector("dialog") as HTMLElement
    val zoom = dialog.querySelector(".zoom")!!
    val image = dialog.querySelector("img") as HTMLImageElement
    for (link in elements("figure a")) {
        link.addEventListener("click", { event ->
            val click = event as MouseEvent
            if (!click.ctrlKey && !click.metaKey && dialog.asDynamic().showModal != null) {
                click.preventDefault()
                image.src = (link as HTMLAnchorElement).href
                image.alt = (link.querySelector("img") as HTMLImageElement).alt
                dialog.asDynamic().showModal()
            }
        })
    }
    zoom.addEventListener("click", {
        it.stopPropagation()
        val full = zoom.getAttribute("aria-pressed") != "true"
        zoom.setAttribute("aria-pressed", full.toString())
        if (full) {
            dialog.scrollLeft = (dialog.scrollWidth - dialog.clientWidth) / 2.0
            dialog.scrollTop = (dialog.scrollHeight - dialog.clientHeight) / 2.0
        }
    })
    dialog.addEventListener("close", { zoom.setAttribute("aria-pressed", "false") })
    dialog.addEventListener("click", { dialog.asDynamic().close() })
}
