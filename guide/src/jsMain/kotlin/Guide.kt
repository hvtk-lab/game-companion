import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.html.*
import kotlinx.html.dom.append
import kotlin.js.Promise

private const val git = "https://github.com/hvtk-lab/"
private const val workshop = "https://steamcommunity.com/sharedfiles/filedetails/?id=3855394991"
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
        document.title = "${guide.meta.modTitle} · ${guide.meta.title}"
        renderGuide(folder, guide, rules)
        bindControls(folder)
    }.catch { error ->
        console.error(error)
        document.body!!.textContent = "Could not load Heroes Have Souls. Please reload the page."
    }
}

private fun renderGuide(locale: String, guide: Guide, rules: Rules) {
    val labels = guide.meta
    document.body!!.append {
        header {
            nav {
                b { i { +"義" }; span { +"HVTK Companion" } }
                details {
                    summary { +languages.getValue(locale) }
                    div {
                        for ((key, label) in languages) a("../$key/index.html") {
                            lang = key
                            if (key == locale) attributes["aria-current"] = "page"
                            +label
                        }
                    }
                }
                themePicker(labels)
            }
            div("hero") {
                div("kicker") {
                    +"${labels.title}　·　"
                    a("${git}game-bridge/releases/tag/v${rules.version}") { +"${rules.version} ↗" }
                }
                h1 { +labels.modTitle }
                p { +labels.intro }
            }
        }
        main {
            div("tools") {
                input(InputType.search) {
                    hidden = true
                    placeholder = labels.searchPlaceholder
                    attributes["aria-label"] = labels.searchPlaceholder
                }
                label { input(InputType.checkBox) { id = "dev" }; +" ${labels.devToggle}" }
            }
            div("layout") {
                aside {
                    details {
                        open = true
                        summary { +labels.tocTitle }
                        for (group in guide.groups) div {
                            b { +group.label }
                            guide.sections.forEachIndexed { index, section ->
                                if (section.group == group.id) topicLink(section.id, index, section.title)
                            }
                        }
                    }
                }
                div("articles") {
                    p { hidden = true; id = "empty"; attributes["role"] = "status"; +labels.emptyState }
                    guide.sections.forEachIndexed { index, section ->
                        article { topic(index, section, labels, rules) }
                    }
                }
            }
            dialog {
                attributes["aria-label"] = labels.title
                button { attributes["aria-label"] = labels.close; +"×" }
                button(classes = "zoom") { attributes["aria-pressed"] = "false"; img(alt = "") }
            }
            footer {
                a(workshop) { +"Steam Workshop ↗" }
                a("${git}hero-ai-contract/blob/main/docs/architecture/feature-map.md") { +"Feature Map ↗" }
                a("${git}game-companion") { +"GitHub ↗" }
            }
        }
    }
}

private fun FlowOrPhrasingContent.topicLink(topic: String, index: Int, text: String) {
    a("#$topic") { span { +(index + 1).toString().padStart(2, '0') }; +text }
}

private fun ARTICLE.topic(
    index: Int, section: Section, labels: Labels, rules: Rules
) {
    id = section.id
    h2 {
        topicLink(section.id, index, section.question)
        section.badge?.let { small { +it } }
    }
    p("lead") { +section.tldr }
    if (section.id == "start") {
        ol { section.bullets.forEach { li { +it } } }
        p {
            a("https://steamcommunity.com/sharedfiles/filedetails/?id=3815704903") { +"TKUIKit ↗" }
            +"　"
            a(workshop) { +"Steam Workshop ↗" }
        }
    } else ul { section.bullets.forEach { li { +it } } }
    for (spec in listOfNotNull(section.table, section.presets)) {
        table {
            thead { tr { spec.head.forEach { th { +it } } } }
            tbody { for (row in spec.rows(rules)) tr { row.forEach { td { +it } } } }
        }
        spec.example?.let { p("example") { +it } }
    }
    for (shot in section.allFigures()) {
        figure {
            a("../../../assets/${shot.src}") {
                img(shot.alt, "../../../assets/${shot.src}") {
                    attributes["loading"] = "lazy"
                    width = "1024"
                    height = "576"
                }
            }
            figcaption { +shot.caption }
        }
    }
    blockQuote { b { +labels.tryItLabel }; +section.tryIt }
    val feature = rules.features.getValue(section.id)
    details("tech") {
        summary { +labels.devToggle }
        code { +feature.api }
        for (url in feature.urls) {
            val resolved = url
                .replace("{version}", "v${rules.version}")
                .replace("{serverVersion}", "v${rules.serverVersion}")
            a(git + resolved) {
                +"${labels.sourceLabel} · ${url.substringAfterLast('/')} ↗"
            }
        }
    }
}
