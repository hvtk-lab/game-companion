package io.github.hvtklab.heroai.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.hvtklab.heroai.contract.ContractJson
import io.github.hvtklab.heroai.contract.common.GameDate
import io.github.hvtklab.heroai.contract.social.overview.SocialOverviewDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private sealed interface DashboardState {
    data object Connecting : DashboardState
    data object Offline : DashboardState
    data class Connected(val overview: SocialOverviewDto) : DashboardState
}

@Composable
internal fun Dashboard(client: HttpClient, baseUrl: String) {
    var state by remember(client, baseUrl) { mutableStateOf<DashboardState>(DashboardState.Connecting) }
    LaunchedEffect(client, baseUrl) {
        while (true) {
            state = try {
                val response = client.get("$baseUrl/api/v1/social/overview")
                val overview = ContractJson.decodeFromString<SocialOverviewDto>(response.bodyAsText())
                if (overview.status.online) DashboardState.Connected(overview) else DashboardState.Offline
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                DashboardState.Offline
            }
            delay(5_000)
        }
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            LazyColumn(
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Text("Hero Social", style = MaterialTheme.typography.headlineLarge) }
                when (val current = state) {
                    DashboardState.Connecting -> item { Text("Connecting to the local server…") }
                    DashboardState.Offline -> item { Text("Local server is offline or unavailable.") }
                    is DashboardState.Connected -> {
                        val overview = current.overview
                        val campaign = overview.status.activeCampaign
                        item {
                            Text(
                                if (campaign == null) "Server online · Waiting for a game campaign"
                                else "${campaign.playerName} · ${campaign.scenarioId.value} · ${overview.status.lastGameDate?.display().orEmpty()}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        if (campaign != null) {
                            item { Text("Relationships", style = MaterialTheme.typography.titleLarge) }
                            if (overview.relationships.isEmpty()) item { Text("No relationships recorded yet.") }
                            items(overview.relationships) { relation ->
                                val metrics = relation.metrics
                                val bondLabel = relation.bond?.name?.title()
                                val familyLabel = relation.familyFacts
                                    .takeIf { it.isNotEmpty() }
                                    ?.joinToString(", ") { it.code.name.title() }
                                val subtitleParts = buildList {
                                    add(bondLabel ?: relation.relationLevel?.name?.title() ?: "Unacquainted")
                                    if (familyLabel != null) add("Family: $familyLabel")
                                    add("${metrics.total} points")
                                }
                                Entry(
                                    "${relation.heroA.name} & ${relation.heroB.name}",
                                    subtitleParts.joinToString(" · "),
                                    "Favor ${metrics.favor} · Respect ${metrics.respect} · " +
                                        "Gratitude ${metrics.gratitude} · Approval ${metrics.approval}",
                                )
                            }
                            item { Text("Recent social events", style = MaterialTheme.typography.titleLarge) }
                            if (overview.recentEvents.isEmpty()) item { Text("No social events recorded yet.") }
                            items(overview.recentEvents, key = { it.id.toString() }) { event ->
                                Entry(event.description, "${event.date.display()} · ${event.category.title()}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Entry(title: String, subtitle: String, detail: String? = null) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            detail?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

private fun GameDate.display() = "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
private fun String.title() = lowercase().replace('_', ' ').replaceFirstChar { it.uppercaseChar() }
