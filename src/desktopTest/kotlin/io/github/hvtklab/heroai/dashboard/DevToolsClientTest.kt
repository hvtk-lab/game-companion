package io.github.hvtklab.heroai.dashboard

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DevToolsClientTest {
    @Test
    fun requestedSummaryListsNonZeroMetricsInOrder() {
        assertEquals("Favor +10", BridgeMetrics(favor = 10).requestedSummary())
        assertEquals("Respect -5, Approval +20", BridgeMetrics(respect = -5, approval = 20).requestedSummary())
        assertEquals("none", BridgeMetrics().requestedSummary())
    }

    @Test
    fun deserializesEnrichedAndLegacyMetricAdjustResults() {
        val enrichedJson = """
            {
              "heroId": "WJ10028",
              "adjust": true,
              "requestedDelta": {"favor": 0, "respect": 50, "gratitude": 0, "approval": 0},
              "before": {"favor": 200, "respect": 10, "gratitude": 0, "approval": 0},
              "after": {"favor": 200, "respect": 60, "gratitude": 0, "approval": 0},
              "beforeState": {"metrics": {"favor": 200, "respect": 10}, "stageCode": 1, "playerLevel": 1, "displayedRelationType": "Acquainted"},
              "afterState": {"metrics": {"favor": 200, "respect": 60}, "stageCode": 2, "playerLevel": 2, "displayedRelationType": "Friend"},
              "profileLimits": {"respectCap": 300, "gratitudeCap": 200, "approvalCap": 100, "socialEffectsPercent": 118}
            }
        """.trimIndent()
        val enriched = devToolsJson.decodeFromString<MetricAdjustResult>(enrichedJson)
        assertEquals("WJ10028", enriched.heroId)
        assertTrue(enriched.adjust)
        assertEquals(2, enriched.afterState?.stageCode)
        assertEquals("Friend", enriched.afterState?.displayedRelationType)
        assertEquals(118, enriched.profileLimits?.socialEffectsPercent)

        val legacyJson = """
            {
              "heroId": "WJ10028",
              "adjust": false,
              "requestedDelta": {"favor": 10},
              "before": {"favor": 40},
              "after": {"favor": 50}
            }
        """.trimIndent()
        val legacy = devToolsJson.decodeFromString<MetricAdjustResult>(legacyJson)
        assertEquals(50, legacy.after.favor)
        assertNull(legacy.beforeState)
        assertNull(legacy.profileLimits)
    }

    @Test
    fun formatsEvidenceAsJsonlAndMarkdown() {
        val entry = ProbeHistoryEntry(
            timestamp = "2026-12-25T00:00:00Z",
            heroName = "Lu Su",
            result = MetricAdjustResult(
                heroId = "WJ10028",
                adjust = true,
                requestedDelta = BridgeMetrics(favor = 100),
                before = BridgeMetrics(favor = 242),
                after = BridgeMetrics(favor = 380),
                beforeState = BridgeProbeSnapshot(BridgeMetrics(favor = 242), stageCode = 0, playerLevel = 0, displayedRelationType = "Acquainted"),
                afterState = BridgeProbeSnapshot(BridgeMetrics(favor = 380), stageCode = 1, playerLevel = 1, displayedRelationType = "Friend"),
                profileLimits = BridgeProfileLimits(respectCap = 300, gratitudeCap = 300, approvalCap = 100, socialEffectsPercent = 118),
            ),
        )
        val jsonl = formatEvidenceJsonl(listOf(entry))
        assertEquals(entry, devToolsJson.decodeFromString<ProbeHistoryEntry>(jsonl))

        val md = formatEvidenceMarkdown(listOf(entry))
        assertTrue("Lu Su (WJ10028)" in md)
        assertTrue("Favor +100" in md)
        assertTrue("242→380 (+138)" in md)
        assertTrue("300/300/100 · 118%" in md)
    }
}
