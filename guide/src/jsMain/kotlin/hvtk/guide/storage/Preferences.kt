package hvtk.guide.storage

import hvtk.guide.config.GuideLanguage
import kotlinx.browser.window

class Preferences {
    var language: GuideLanguage?
        get() = GuideLanguage.fromCode(read(KEY_LANG))
        set(value) {
            if (value != null) write(KEY_LANG, value.code)
        }

    var devMode: Boolean
        get() = read(KEY_DEV) == "true"
        set(value) = write(KEY_DEV, value.toString())

    var theme: String?
        get() = read(KEY_THEME)
        set(value) {
            if (value != null) write(KEY_THEME, value)
        }

    private fun read(key: String): String? =
        runCatching { window.localStorage.getItem(key) }.getOrNull()

    private fun write(key: String, value: String) {
        runCatching { window.localStorage.setItem(key, value) }
    }

    private companion object {
        const val KEY_LANG = "guide.lang"
        const val KEY_DEV = "guide.dev"
        const val KEY_THEME = "guide.theme"
    }
}
