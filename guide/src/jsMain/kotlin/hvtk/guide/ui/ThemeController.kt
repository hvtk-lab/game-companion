package hvtk.guide.ui

import hvtk.guide.model.Labels
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.html.*
import kotlinx.html.js.onClickFunction

private const val preference = "guide.theme"
private val modes = listOf("system", "light", "dark")
private val systemDark = window.matchMedia("(prefers-color-scheme: dark)")
private var selected = stored(preference)?.takeIf { it in modes } ?: "system"

private fun applyTheme() {
    val dark = selected == "dark" || (selected == "system" && systemDark.matches)
    document.documentElement!!.setAttribute("data-theme", if (dark) "dark" else "light")
    for (mode in modes) {
        document.getElementById("theme-$mode")?.setAttribute("aria-pressed", (mode == selected).toString())
    }
}

fun initTheme() {
    applyTheme()
    systemDark.addEventListener("change", { if (selected == "system") applyTheme() })
}

fun NAV.themePicker(labels: Labels) {
    span("themes") {
        attributes["role"] = "group"
        attributes["aria-label"] = labels.theme
        for ((mode, name) in modes.zip(listOf(labels.system, labels.light, labels.dark))) {
            button(type = ButtonType.button) {
                id = "theme-$mode"
                title = name
                attributes["aria-label"] = name
                attributes["aria-pressed"] = (mode == selected).toString()
                onClickFunction = {
                    selected = mode
                    save(preference, mode)
                    applyTheme()
                }
            }
        }
    }
}
