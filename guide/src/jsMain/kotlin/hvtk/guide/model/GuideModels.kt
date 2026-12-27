package hvtk.guide.model

import kotlinx.serialization.Serializable

@Serializable
data class Guide(
    val meta: Labels,
    val groups: List<Group>,
    val sections: List<Section>,
    val upgrade: Upgrade
)

@Serializable
data class Upgrade(
    val title: String,
    val notes: List<String>,
    val changelogLabel: String
)

@Serializable
data class Labels(
    val title: String,
    val intro: String,
    val searchPlaceholder: String,
    val devToggle: String,
    val tocTitle: String,
    val emptyState: String,
    val tryItLabel: String,
    val sourceLabel: String,
    val close: String,
    val theme: String,
    val system: String,
    val light: String,
    val dark: String
)

@Serializable
data class Group(val id: String, val label: String)

@Serializable
data class Section(
    val id: String,
    val group: String,
    val title: String,
    val question: String,
    val tldr: String,
    val bullets: List<String>,
    val tryIt: String,
    val badge: String? = null,
    val table: TableSpec? = null,
    val presets: TableSpec? = null,
    val figure: Screenshot? = null,
    val figures: List<Screenshot> = emptyList(),
    val answers: List<Answer> = emptyList(),
    val referenceBullets: List<String> = emptyList(),
    val searchAliases: List<String> = emptyList(),
    val roadmapLabel: String? = null
) {
    fun allFigures(): List<Screenshot> = listOfNotNull(figure) + figures
}

@Serializable
data class Answer(val title: String, val text: String)

@Serializable
data class Screenshot(val src: String, val alt: String, val caption: String)

@Serializable
data class TableSpec(
    val key: String,
    val head: List<String>,
    val labels: List<String> = emptyList(),
    val example: String? = null
)

@Serializable
data class Rules(
    val version: String,
    val serverVersion: String,
    val features: Map<String, Feature>,
    val matrices: Map<String, List<List<String>>>,
    val riskBase: List<List<String>>
)

@Serializable
data class Feature(val api: String, val urls: List<String>)
