package hvtk.guide.config

enum class GuideLanguage(val code: String, val label: String) {
    EN("en", "English"),
    ZH_HANS("zh-Hans", "简体中文"),
    ZH_HANT("zh-Hant", "繁體中文"),
    JA("ja", "日本語"),
    KO("ko", "한국어"),
    VI("vi", "Tiếng Việt");

    companion object {
        private val traditionalChineseHint = Regex("hant|tw|hk|mo")

        fun fromCode(code: String?): GuideLanguage? =
            entries.find { it.code == code }

        fun fromBrowserLocale(rawLocale: String): GuideLanguage {
            val normalized = rawLocale.lowercase()
            if (normalized.startsWith("zh")) {
                return if (traditionalChineseHint.containsMatchIn(normalized)) ZH_HANT else ZH_HANS
            }
            return fromCode(normalized.substringBefore('-')) ?: EN
        }
    }
}
