package hvtk.guide.model

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private val topics = mapOf(
    "start" to listOf("start", "journal"),
    "mechanics" to listOf("visits", "compatibility", "battle", "friendship"),
    "milestones" to listOf("proposals", "rivals"),
    "tuning" to listOf("settings", "help")
)

private val tables = mapOf(
    "visits" to "risk",
    "compatibility" to "base",
    "battle" to "battle",
    "proposals" to "thresholds",
    "settings" to "settings"
)

private val versionBadgePattern = Regex("\\d+\\.\\d+\\.\\d+")
private val imagePathPattern = Regex("images/[A-Za-z0-9_-]+\\.png")

fun Guide.validate() {
    require(groups.map { it.id } == topics.keys.toList()) { "Unexpected group order" }
    val expected = topics.flatMap { (group, ids) -> ids.map { group to it } }
    require(sections.map { it.group to it.id } == expected) { "Unexpected topic order or group" }
    for (section in sections) with(section) {
        require(bullets.isNotEmpty()) { "Missing bullets in $id" }
        badge?.let { require(it.matches(versionBadgePattern)) { "Wrong badge in $id: $it" } }
        require(table?.key == tables[id]) { "Wrong table in $id" }
        require(presets?.key == (if (id == "settings") "presets" else null)) { "Wrong presets in $id" }
        allFigures().forEach { require(it.src.matches(imagePathPattern)) { it.src } }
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

@PublishedApi
internal fun validateText(value: JsonElement) {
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
