package io.github.hvtklab.heroai.dashboard

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Client for the bridge plugin's loopback-only devtools endpoint.
 * These shapes intentionally mirror the bridge Core wire DTOs
 * (Hvtk.Bridge.Wire.DevToolsWire) instead of the gameplay contract:
 * the probe exists so developers can verify native metric setters
 * directly, without routing test mutations through the live server.
 */
@Serializable
data class BridgeHealth(
    val bridgeOnline: Boolean = false,
    val worldReady: Boolean = false,
    val playerId: String? = null,
)

@Serializable
data class BridgeHero(val heroId: String, val name: String)

@Serializable
data class BridgeRoster(val playerId: String, val heroes: List<BridgeHero> = emptyList())

@Serializable
data class BridgeMetrics(
    val favor: Int = 0,
    val respect: Int = 0,
    val gratitude: Int = 0,
    val approval: Int = 0,
) {
    operator fun get(metric: BridgeMetric): Int = when (metric) {
        BridgeMetric.FAVOR -> favor
        BridgeMetric.RESPECT -> respect
        BridgeMetric.GRATITUDE -> gratitude
        BridgeMetric.APPROVAL -> approval
    }

    fun with(metric: BridgeMetric, value: Int): BridgeMetrics = when (metric) {
        BridgeMetric.FAVOR -> copy(favor = value)
        BridgeMetric.RESPECT -> copy(respect = value)
        BridgeMetric.GRATITUDE -> copy(gratitude = value)
        BridgeMetric.APPROVAL -> copy(approval = value)
    }

    fun requestedSummary(): String = BridgeMetric.entries
        .mapNotNull { m ->
            val v = this[m]
            if (v == 0) null else "${m.label} ${if (v > 0) "+$v" else "$v"}"
        }
        .joinToString(", ")
        .ifEmpty { "none" }
}

enum class BridgeMetric(val label: String) {
    FAVOR("Favor"),
    RESPECT("Respect"),
    GRATITUDE("Gratitude"),
    APPROVAL("Approval"),
}

@Serializable
data class BridgeProfileLimits(
    val respectCap: Int = 0,
    val gratitudeCap: Int = 0,
    val approvalCap: Int = 0,
    val socialEffectsPercent: Int = 0,
)

@Serializable
data class BridgeProbeSnapshot(
    val metrics: BridgeMetrics = BridgeMetrics(),
    val stageCode: Int? = null,
    val playerLevel: Int? = null,
    val displayedRelationType: String? = null,
)

@Serializable
data class MetricAdjustRequest(
    val heroId: String,
    val delta: BridgeMetrics = BridgeMetrics(),
    val adjust: Boolean = false,
)

@Serializable
data class MetricAdjustResult(
    val heroId: String,
    val adjust: Boolean = false,
    val requestedDelta: BridgeMetrics = BridgeMetrics(),
    val before: BridgeMetrics = BridgeMetrics(),
    val after: BridgeMetrics = BridgeMetrics(),
    val beforeState: BridgeProbeSnapshot? = null,
    val afterState: BridgeProbeSnapshot? = null,
    val profileLimits: BridgeProfileLimits? = null,
)

@Serializable
data class ProbeHistoryEntry(
    val timestamp: String,
    val heroName: String? = null,
    val result: MetricAdjustResult,
)

@Serializable
private data class BridgeError(val error: String = "unknown-error")

class BridgeDevToolsException(message: String) : Exception(message)

internal val devToolsJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

internal fun formatEvidenceJsonl(entries: List<ProbeHistoryEntry>): String =
    entries.joinToString("\n") { devToolsJson.encodeToString(ProbeHistoryEntry.serializer(), it) }

internal fun formatEvidenceMarkdown(entries: List<ProbeHistoryEntry>): String {
    val header = listOf(
        "| Timestamp | Hero | Adjust | Requested | Favor | Respect | Gratitude | Approval | Stage | Level | Type | Caps (R/G/A · Eff%) |",
        "|---|---|---|---|---|---|---|---|---|---|---|---|",
    )
    val rows = entries.map { entry ->
        val r = entry.result
        val heroLabel = if (entry.heroName.isNullOrBlank()) r.heroId else "${entry.heroName} (${r.heroId})"
        fun diff(m: BridgeMetric): String {
            val b = r.before[m]
            val a = r.after[m]
            val d = a - b
            val sign = if (d >= 0) "+$d" else "$d"
            return "$b→$a ($sign)"
        }
        val stage = "${r.beforeState?.stageCode ?: "?"}→${r.afterState?.stageCode ?: "?"}"
        val level = "${r.beforeState?.playerLevel ?: "?"}→${r.afterState?.playerLevel ?: "?"}"
        val type = "${r.beforeState?.displayedRelationType ?: "?"}→${r.afterState?.displayedRelationType ?: "?"}"
        val caps = r.profileLimits?.let {
            "${it.respectCap}/${it.gratitudeCap}/${it.approvalCap} · ${it.socialEffectsPercent}%"
        } ?: "-"
        "| ${entry.timestamp} | $heroLabel | ${r.adjust} | ${r.requestedDelta.requestedSummary()} | " +
            "${diff(BridgeMetric.FAVOR)} | ${diff(BridgeMetric.RESPECT)} | ${diff(BridgeMetric.GRATITUDE)} | ${diff(BridgeMetric.APPROVAL)} | " +
            "$stage | $level | $type | $caps |"
    }
    return (header + rows).joinToString("\n")
}

class DevToolsClient(private val http: HttpClient, private val baseUrl: String) {

    suspend fun health(): BridgeHealth = try {
        http.get("$baseUrl/api/devtools/health").let { response ->
            devToolsJson.decodeFromString<BridgeHealth>(response.body<String>())
        }
    } catch (_: Exception) {
        BridgeHealth()
    }

    suspend fun roster(): BridgeRoster {
        val response = http.get("$baseUrl/api/devtools/heroes")
        val text = response.body<String>()
        if (response.status.value !in 200..299) throw BridgeDevToolsException(errorText(text))
        return devToolsJson.decodeFromString<BridgeRoster>(text)
    }

    suspend fun adjustMetrics(request: MetricAdjustRequest): MetricAdjustResult {
        val response = http.post("$baseUrl/api/devtools/metrics") {
            contentType(ContentType.Application.Json)
            setBody(devToolsJson.encodeToString(MetricAdjustRequest.serializer(), request))
        }
        val text = response.body<String>()
        if (response.status.value !in 200..299) throw BridgeDevToolsException(errorText(text))
        return devToolsJson.decodeFromString<MetricAdjustResult>(text)
    }

    private fun errorText(body: String): String = try {
        devToolsJson.decodeFromString<BridgeError>(body).error
    } catch (_: Exception) {
        body.ifBlank { "bridge request failed" }
    }
}
