package hvtk.guide.config

object GuideLinks {
    const val GITHUB_ORG = "https://github.com/hvtk-lab/"
    const val STEAM_WORKSHOP = "https://steamcommunity.com/sharedfiles/filedetails/?id=3855394991"
    const val STEAM_CHANGELOG = "https://steamcommunity.com/sharedfiles/filedetails/changelog/3855394991"
    const val TKUIKIT_GUIDE = "https://steamcommunity.com/sharedfiles/filedetails/?id=3815704903"
    const val FEATURE_MAP = "${GITHUB_ORG}hero-ai-contract/blob/main/docs/architecture/feature-map.md"
    const val COMPANION_REPO = "${GITHUB_ORG}game-companion"
    const val RIVAL_CONTESTS_ISSUE = "${GITHUB_ORG}hero-ai-contract/issues/32"

    fun bridgeReleaseTag(version: String): String =
        "${GITHUB_ORG}game-bridge/releases/tag/v$version"

    val LANGUAGES: Map<String, String> = mapOf(
        "en" to "English",
        "zh-Hans" to "简体中文",
        "zh-Hant" to "繁體中文",
        "ja" to "日本語",
        "ko" to "한국어",
        "vi" to "Tiếng Việt"
    )
}
