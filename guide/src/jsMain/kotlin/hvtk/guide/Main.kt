package hvtk.guide

import hvtk.guide.config.GuideLanguage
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

private fun preferredLanguage(prefs: Preferences): GuideLanguage =
    prefs.language ?: GuideLanguage.fromBrowserLocale(window.navigator.language)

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
    val language = GuideLanguage.fromCode(folder)
    if (language == null) {
        val prefix = if (folder == "heroes-have-souls") "" else "guide/heroes-have-souls/"
        location.replace("$prefix${preferredLanguage(prefs).code}/index.html${location.hash}")
        return
    }

    Promise.all(arrayOf(load("rules.json"), load("content/${language.code}.json"))).then { (data, translation) ->
        val rules = readContent<Rules>(data)
        val guide = readContent<Guide>(translation)
        guide.validate()
        document.documentElement!!.setAttribute("lang", language.code)
        document.title = "Heroes Have Souls · ${guide.meta.title}"
        renderGuide(language, guide, rules, theme)
        NavigationController(prefs).bind(language)
        ImageLightbox().bind()
    }.catch { error ->
        console.error(error)
        document.body!!.textContent = "Could not load Heroes Have Souls. Please reload the page."
    }
}
