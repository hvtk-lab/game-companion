package hvtk.guide.ui

import hvtk.guide.config.GuideLanguage
import hvtk.guide.config.GuideLinks
import hvtk.guide.model.Guide
import hvtk.guide.model.Labels
import hvtk.guide.model.ReleaseTag
import hvtk.guide.model.Rules
import hvtk.guide.model.Section
import hvtk.guide.model.TableSpec
import hvtk.guide.model.rows
import kotlinx.browser.document
import kotlinx.html.*
import kotlinx.html.dom.append

fun renderGuide(language: GuideLanguage, guide: Guide, rules: Rules, theme: ThemeController) {
    val labels = guide.meta
    document.body!!.append {
        header {
            nav {
                b { i { +"義" }; span { +"HVTK Companion" } }
                details {
                    summary { +language.label }
                    div {
                        for (option in GuideLanguage.entries) a("../${option.code}/index.html") {
                            lang = option.code
                            if (option == language) attributes["aria-current"] = "page"
                            +option.label
                        }
                    }
                }
                theme.renderPicker(this, labels)
            }
            div("hero") {
                val bridgeRelease = ReleaseTag(rules.version)
                div("kicker") {
                    +"${labels.title}　·　"
                    a(GuideLinks.bridgeReleaseTag(bridgeRelease)) { +"${bridgeRelease.version} ↗" }
                }
                h1 { +"Heroes Have Souls" }
                p { +labels.intro }
                details("upgrade") {
                    summary { +guide.upgrade.title }
                    ul { guide.upgrade.notes.forEach { li { +it } } }
                    a(GuideLinks.STEAM_CHANGELOG) { +"${guide.upgrade.changelogLabel} ↗" }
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
                a(GuideLinks.STEAM_WORKSHOP) { +"Steam Workshop ↗" }
                a(GuideLinks.FEATURE_MAP) { +"Feature Map ↗" }
                a(GuideLinks.COMPANION_REPO) { +"GitHub ↗" }
            }
        }
    }
}

private fun FlowOrPhrasingContent.topicLink(topic: String, index: Int, text: String) {
    a("#$topic") { span { +(index + 1).toString().padStart(2, '0') }; +text }
}

private fun ARTICLE.topic(index: Int, section: Section, labels: Labels, rules: Rules) {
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
            a(GuideLinks.TKUIKIT_GUIDE) { +"TKUIKit ↗" }
            +"　"
            a(GuideLinks.STEAM_WORKSHOP) { +"Steam Workshop ↗" }
        }
    } else ul { section.bullets.forEach { li { +it } } }
    section.roadmapLabel?.let { label -> p { a(GuideLinks.RIVAL_CONTESTS_ISSUE) { +"$label ↗" } } }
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
        val bridgeTag = ReleaseTag(rules.version).tagName
        val serverTag = ReleaseTag(rules.serverVersion).tagName
        for (url in feature.urls) {
            val resolved = url
                .replace("{version}", bridgeTag)
                .replace("{serverVersion}", serverTag)
            a(GuideLinks.GITHUB_ORG + resolved) {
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
