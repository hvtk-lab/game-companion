package hvtk.guide.ui

import hvtk.guide.model.Guide
import hvtk.guide.model.Labels
import hvtk.guide.model.Rules
import hvtk.guide.model.Section
import hvtk.guide.model.TableSpec
import hvtk.guide.model.rows
import kotlinx.browser.document
import kotlinx.html.*
import kotlinx.html.dom.append

private const val git = "https://github.com/hvtk-lab/"
private const val workshop = "https://steamcommunity.com/sharedfiles/filedetails/?id=3855394991"

fun renderGuide(locale: String, languages: Map<String, String>, guide: Guide, rules: Rules) {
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
                h1 { +"Heroes Have Souls" }
                p { +labels.intro }
                details("upgrade") {
                    summary { +guide.upgrade.title }
                    ul { guide.upgrade.notes.forEach { li { +it } } }
                    a("https://steamcommunity.com/sharedfiles/filedetails/changelog/3855394991") {
                        +"${guide.upgrade.changelogLabel} ↗"
                    }
                }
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
    attributes["data-search-aliases"] = section.searchAliases.joinToString(" ")
    h2 {
        topicLink(section.id, index, section.question)
        section.badge?.let { small { +it } }
    }
    p("lead") { +section.tldr }
    for (answer in section.answers) {
        h3 { +answer.title }
        p { +answer.text }
    }
    if (section.id == "start") {
        ol { section.bullets.forEach { li { +it } } }
        p {
            a("https://steamcommunity.com/sharedfiles/filedetails/?id=3815704903") { +"TKUIKit ↗" }
            +"　"
            a(workshop) { +"Steam Workshop ↗" }
        }
    } else ul { section.bullets.forEach { li { +it } } }
    section.roadmapLabel?.let { label -> p { a("${git}hero-ai-contract/issues/32") { +"$label ↗" } } }
    blockQuote { b { +labels.tryItLabel }; +section.tryIt }
    section.presets?.let { ruleTable(it, rules) }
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
    val feature = rules.features.getValue(section.id)
    details("tech") {
        summary { +labels.devToggle }
        if (section.referenceBullets.isNotEmpty()) {
            ul { section.referenceBullets.forEach { li { +it } } }
        }
        section.table?.let { ruleTable(it, rules) }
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

private fun FlowContent.ruleTable(spec: TableSpec, rules: Rules) {
    table {
        thead { tr { spec.head.forEach { th { +it } } } }
        tbody { for (row in spec.rows(rules)) tr { row.forEach { td { +it } } } }
    }
    spec.example?.let { p("example") { +it } }
}
