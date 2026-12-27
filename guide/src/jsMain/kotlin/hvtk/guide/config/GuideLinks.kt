package hvtk.guide.config

import hvtk.guide.model.ReleaseTag

object GuideLinks {
    const val GITHUB_ORG = "https://github.com/hvtk-lab/"
    const val STEAM_WORKSHOP = "https://steamcommunity.com/sharedfiles/filedetails/?id=3855394991"
    const val STEAM_CHANGELOG = "https://steamcommunity.com/sharedfiles/filedetails/changelog/3855394991"
    const val TKUIKIT_GUIDE = "https://steamcommunity.com/sharedfiles/filedetails/?id=3815704903"
    const val FEATURE_MAP = "${GITHUB_ORG}hero-ai-contract/blob/main/docs/architecture/feature-map.md"
    const val COMPANION_REPO = "${GITHUB_ORG}game-companion"
    const val RIVAL_CONTESTS_ISSUE = "${GITHUB_ORG}hero-ai-contract/issues/32"

    fun bridgeReleaseTag(tag: ReleaseTag): String =
        "${GITHUB_ORG}game-bridge/releases/tag/${tag.tagName}"
}
