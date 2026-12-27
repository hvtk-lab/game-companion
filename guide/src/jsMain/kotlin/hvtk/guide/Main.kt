package hvtk.guide

import hvtk.guide.config.GuideLinks
import hvtk.guide.model.Guide
import hvtk.guide.model.Rules
import hvtk.guide.model.readContent
import hvtk.guide.model.validate
import hvtk.guide.storage.Preferences
import hvtk.guide.ui.ImageLightbox
import hvtk.guide.ui.NavigationController
import hvtk.guide.ui.ThemeController
import hvtk.guide.ui.renderGuide
import kotlinx.browser.document
import kotlinx.browser.window
import kotlin.js.Promise

private fun preferredLanguage(prefs: Preferences): String {
    prefs.language?.takeIf { it in GuideLinks.LANGUAGES }?.let { return it }
    val browser = window.navigator.language.lowercase()
    if (browser.startsWith("zh")) {
        return if (Regex("hant|tw|hk|mo").containsMatchIn(browser)) "zh-Hant" else "zh-Hans"
    }
    return browser.substringBefore('-').takeIf { it in GuideLinks.LANGUAGES } ?: "en"
}

private fun load(file: String): Promise<String> =
    window.fetch("../../../$file").then { response ->
        check(response.ok) { "Cannot load $file (${response.status})" }
        response.text()
    }.unsafeCast<Promise<String>>()

fun main() {
    val prefs = Preferences()
    val theme = ThemeController(prefs)
    theme.init()

    val location = window.location
    val folder = location.pathname.removeSuffix("index.html").trimEnd('/').substringAfterLast('/')
    if (folder !in GuideLinks.LANGUAGES) {
        val prefix = if (folder == "heroes-have-souls") "" else "guide/heroes-have-souls/"
        location.replace("$prefix${preferredLanguage(prefs)}/index.html${location.hash}")
        return
    }

    Promise.all(arrayOf(load("rules.json"), load("content/$folder.json"))).then { (data, translation) ->
        val rules = readContent<Rules>(data)
        val guide = readContent<Guide>(translation)
        guide.validate()
        document.documentElement!!.setAttribute("lang", folder)
        document.title = "Heroes Have Souls · ${guide.meta.title}"
        renderGuide(folder, guide, rules, theme)
        NavigationController(prefs).bind(folder)
        ImageLightbox().bind()
    }.catch { error ->
        console.error(error)
        document.body!!.textContent = "Could not load Heroes Have Souls. Please reload the page."
    }
}
