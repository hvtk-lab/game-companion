import kotlinx.html.*
import kotlinx.html.stream.createHTML
import java.io.File
import javax.imageio.ImageIO

private const val git = "https://github.com/hvtk-lab/"
private const val workshop = "https://steamcommunity.com/sharedfiles/filedetails/?id=3855394991"
private const val path = "guide/heroes-have-souls"
private val languages = mapOf(
    "en" to "English", "zh-Hans" to "简体中文", "zh-Hant" to "繁體中文",
    "ja" to "日本語", "ko" to "한국어", "vi" to "Tiếng Việt"
)

fun main(args: Array<String>) {
    val site = File(args.single())
    val root = site.resolve(path)
    val rules = readContent<Rules>("rules.json")
    val pages = languages.keys.associateWith { lang ->
        try {
            readContent<Guide>("content/$lang.json").also { it.validate(rules.version) }
        } catch (error: Exception) {
            throw IllegalArgumentException("Invalid content/$lang.json", error)
        }
    }
    val assets = pages.values.flatMap { it.sections }.mapNotNull { it.figure?.src }.distinct()
    val sizes = assets.associateWith { src ->
        resource("assets/$src").use { stream ->
            ImageIO.createImageInputStream(stream).use { input ->
                val reader = ImageIO.getImageReadersByFormatName("png").next()
                try {
                    reader.input = input
                    reader.getWidth(0) to reader.getHeight(0)
                } finally {
                    reader.dispose()
                }
            }
        }
    }
    for (file in assets + listOf("style.css", "guide.js", "hills.svg")) {
        val target = root.resolve(file)
        target.parentFile.mkdirs()
        resource("assets/$file").use { input -> target.outputStream().use { input.copyTo(it) } }
    }
    site.writePage { landing("$path/") }
    root.writePage { landing("./") }
    for ((lang, guide) in pages) {
        root.resolve(lang).writePage(lang) { renderGuide(lang, guide, rules, sizes) }
    }
}

private fun File.writePage(language: String? = null, render: HTML.() -> Unit) {
    mkdirs()
    val html = createHTML(prettyPrint = false).html {
        language?.let { lang = it }
        render()
    }
    resolve("index.html").writeText("<!doctype html>\n$html")
}

private fun HEAD.metadata() {
    meta(charset = "utf-8")
    meta(name = "viewport", content = "width=device-width,initial-scale=1")
}

private fun HTML.landing(prefix: String) {
    head {
        metadata()
        title { +"Heroes Have Souls" }
        base { href = prefix }
    }
    body {
        h1 { +"Heroes Have Souls" }
        for ((key, label) in languages) {
            if (key != "en") +" · "
            a("$key/index.html") { lang = key; +label }
        }
        script { unsafe { +resource("redirect.js").bufferedReader().use { it.readText() } } }
    }
}

private fun HTML.renderGuide(
    locale: String, guide: Guide, rules: Rules, sizes: Map<String, Pair<Int, Int>>
) {
    val labels = guide.meta
    head {
        metadata()
        title { +"Heroes Have Souls · ${labels.title}" }
        link(rel = "stylesheet", href = "../style.css")
        script(src = "../guide.js") { defer = true }
    }
    body {
        header {
            nav {
                b { i { +"義" }; +" HVTK Companion" }
                details {
                    summary { +"◎　${languages.getValue(locale)}　⌄" }
                    div {
                        for ((key, label) in languages) a("../$key/index.html") {
                            lang = key
                            if (key == locale) attributes["aria-current"] = "page"
                            +label
                        }
                    }
                }
            }
            div("hero") {
                div("kicker") {
                    +"${labels.title}　·　"
                    a("${git}game-bridge/releases/tag/${rules.version}") { +"${rules.version} ↗" }
                }
                h1 { +"Heroes Have Souls" }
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
                        article { topic(index, section, labels, rules, sizes) }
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
    index: Int, section: Section, labels: Labels, rules: Rules, sizes: Map<String, Pair<Int, Int>>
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
    section.figure?.let { shot ->
        val (w, h) = sizes.getValue(shot.src)
        figure {
            a("../${shot.src}") {
                img(shot.alt, "../${shot.src}") {
                    attributes["loading"] = "lazy"
                    width = w.toString()
                    height = h.toString()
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
            a(git + url.replace("{version}", rules.version)) {
                +"${labels.sourceLabel} · ${url.substringAfterLast('/')} ↗"
            }
        }
    }
}
