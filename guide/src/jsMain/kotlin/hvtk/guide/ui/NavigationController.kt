package hvtk.guide.ui

import hvtk.guide.config.GuideLanguage
import hvtk.guide.search.SearchIndex
import hvtk.guide.storage.Preferences
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.Node
import org.w3c.dom.asList

class NavigationController(private val prefs: Preferences) {
    fun bind(language: GuideLanguage) {
        prefs.language = language
        bindDevToggle()
        bindLanguageMenuDismiss()
        bindSearchAndToc()
    }

    private fun elements(selector: String): List<HTMLElement> =
        document.querySelectorAll(selector).asList().map { it as HTMLElement }

    private fun bindDevToggle() {
        val dev = document.getElementById("dev") as HTMLInputElement
        val details = elements(".tech")
        fun showTech() = details.forEach { it.asDynamic().open = dev.checked }
        dev.checked = prefs.devMode
        showTech()
        dev.addEventListener("change", {
            showTech()
            prefs.devMode = dev.checked
        })
    }

    private fun bindLanguageMenuDismiss() {
        val menu = document.querySelector("nav details")!!
        document.addEventListener("click", {
            if (!menu.contains(it.target as? Node)) menu.removeAttribute("open")
        })
    }

    private fun bindSearchAndToc() {
        val articles = elements("article")
        val links = elements("aside a")
        val groups = elements("aside div")
        val index = articles.mapIndexed { i, article ->
            SearchIndex.fold(
                "${article.textContent} ${links[i].textContent} ${article.getAttribute("data-search-aliases").orEmpty()}"
            )
        }
        val search = document.querySelector("[type=search]") as HTMLInputElement
        val empty = document.getElementById("empty") as HTMLElement
        val toc = document.querySelector("aside details")!!
        val mobile = window.matchMedia("(max-width:860px)")

        fun highlight() {
            val visible = articles.filterNot { it.hidden }
            val bottom = window.innerHeight + window.scrollY >= document.documentElement!!.scrollHeight - 2
            val current = if (bottom) visible.lastOrNull() else {
                visible.lastOrNull { it.getBoundingClientRect().top <= window.innerHeight * 0.28 }
                    ?: visible.firstOrNull()
            }
            for (link in links) {
                if (link.getAttribute("href") == "#${current?.id}") link.setAttribute("aria-current", "location")
                else link.removeAttribute("aria-current")
            }
        }

        fun filter() {
            val terms = SearchIndex.tokenize(search.value)
            articles.forEachIndexed { i, article ->
                article.hidden = !SearchIndex.matches(index[i], terms)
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
}
