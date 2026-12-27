package hvtk.guide

import hvtk.guide.model.Guide
import hvtk.guide.model.Rules
import hvtk.guide.model.readContent
import hvtk.guide.model.validate
import hvtk.guide.ui.bindControls
import hvtk.guide.ui.initTheme
import hvtk.guide.ui.renderGuide
import hvtk.guide.ui.stored
import kotlinx.browser.document
import kotlinx.browser.window
import kotlin.js.Promise

private val languages = mapOf(
    "en" to "English", "zh-Hans" to "简体中文", "zh-Hant" to "繁體中文",
    "ja" to "日本語", "ko" to "한국어", "vi" to "Tiếng Việt"
)

private fun preferredLanguage(): String {
    stored("guide.lang")?.takeIf { it in languages }?.let { return it }
    val browser = window.navigator.language.lowercase()
    if (browser.startsWith("zh")) {
        return if (Regex("hant|tw|hk|mo").containsMatchIn(browser)) "zh-Hant" else "zh-Hans"
    }
    return browser.substringBefore('-').takeIf { it in languages } ?: "en"
}

private fun load(file: String): Promise<String> =
    window.fetch("../../../$file").then { response ->
        check(response.ok) { "Cannot load $file (${response.status})" }
        response.text()
    }.unsafeCast<Promise<String>>()

fun main() {
    initTheme()
    val location = window.location
    val folder = location.pathname.removeSuffix("index.html").trimEnd('/').substringAfterLast('/')
    if (folder !in languages) {
        val prefix = if (folder == "heroes-have-souls") "" else "guide/heroes-have-souls/"
        location.replace("$prefix${preferredLanguage()}/index.html${location.hash}")
        return
    }
    Promise.all(arrayOf(load("rules.json"), load("content/$folder.json"))).then { (data, translation) ->
        val rules = readContent<Rules>(data)
        val guide = readContent<Guide>(translation)
        guide.validate(rules.version)
        document.documentElement!!.setAttribute("lang", folder)
        document.title = "Heroes Have Souls · ${guide.meta.title}"
        renderGuide(folder, languages, guide, rules)
        bindControls(folder)
    }.catch { error ->
        console.error(error)
        document.body!!.textContent = "Could not load Heroes Have Souls. Please reload the page."
    }
}
