package hvtk.guide.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable
data class Guide(val meta: Labels, val groups: List<Group>, val sections: List<Section>, val upgrade: Upgrade)

@Serializable
data class Upgrade(val title: String, val notes: List<String>, val changelogLabel: String)

@Serializable
data class Labels(
    val title: String, val intro: String, val searchPlaceholder: String,
    val devToggle: String, val tocTitle: String, val emptyState: String,
    val tryItLabel: String, val sourceLabel: String, val close: String,
    val theme: String, val system: String, val light: String, val dark: String
)

@Serializable
data class Group(val id: String, val label: String)

@Serializable
data class Section(
    val id: String, val group: String, val title: String, val question: String,
    val tldr: String, val bullets: List<String>, val tryIt: String,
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
    val key: String, val head: List<String>, val labels: List<String> = emptyList(),
    val example: String? = null
)

@Serializable
data class Rules(
    val version: String, val serverVersion: String, val features: Map<String, Feature>,
    val matrices: Map<String, List<List<String>>>, val riskBase: List<List<String>>
)

@Serializable
data class Feature(val api: String, val urls: List<String>)

private val topics = mapOf(
    "start" to listOf("start", "journal"),
    "mechanics" to listOf("visits", "compatibility", "battle", "friendship"),
    "milestones" to listOf("proposals", "rivals"),
    "tuning" to listOf("settings", "help")
)
private val tables = mapOf(
    "visits" to "risk", "compatibility" to "base", "battle" to "battle",
    "proposals" to "thresholds", "settings" to "settings"
)

fun Guide.validate(version: String) {
    require(groups.map { it.id } == topics.keys.toList()) { "Unexpected group order" }
    val expected = topics.flatMap { (group, ids) -> ids.map { group to it } }
    require(sections.map { it.group to it.id } == expected) { "Unexpected topic order or group" }
    for (section in sections) with(section) {
        require(bullets.isNotEmpty()) { "Missing bullets in $id" }
        badge?.let { require(it.matches(Regex("\\d+\\.\\d+\\.\\d+"))) { "Wrong badge in $id: $it" } }
        require(table?.key == tables[id]) { "Wrong table in $id" }
        require(presets?.key == (if (id == "settings") "presets" else null)) { "Wrong presets in $id" }
        allFigures().forEach { require(it.src.matches(Regex("images/[A-Za-z0-9_-]+\\.png"))) { it.src } }
    }
}

fun TableSpec.rows(rules: Rules): List<List<String>> {
    val values = rules.matrices.getValue(key)
    val rows = if (key == "settings") values else {
        require(labels.size == values.size) { "Wrong label count for $key" }
        labels.zip(values) { label, row -> listOf(label) + row }
    }
    val result = if (key == "risk") {
        requireNotNull(example)
        rules.riskBase + rows + listOf(listOf("ConflictLevel 0 / 1 / 2 / 3", "×0 / ×0.5 / ×1 / ×1.5"))
    } else rows
    require(result.all { it.size == head.size }) { "Wrong column count for $key" }
    return result
}

@PublishedApi internal fun validateText(value: JsonElement) {
    when (value) {
        is JsonObject -> value.values.forEach(::validateText)
        is JsonArray -> value.forEach(::validateText)
        is JsonPrimitive -> require(value.isString && value.content.isNotBlank()) { "Invalid text $value" }
    }
}

inline fun <reified T> readContent(json: String): T {
    validateText(Json.parseToJsonElement(json))
    return Json.decodeFromString<T>(json)
}
