package io.github.hvtklab.heroai.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Developer-only Command Playground: sends one metric delta for one NPC
 * toward the player through the bridge devtools IPC and shows the
 * before/after counters the game thread read back. Reached only via
 * `--devtools` on desktop; never part of the player dashboard.
 */
@Composable
internal fun CommandPlayground(client: DevToolsClient) {
    var health by remember { mutableStateOf(BridgeHealth()) }
    var roster by remember { mutableStateOf<BridgeRoster?>(null) }
    var selectedHeroId by remember { mutableStateOf("") }
    var metric by remember { mutableStateOf(BridgeMetric.FAVOR) }
    var deltaText by remember { mutableStateOf("10") }
    var adjust by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<MetricAdjustResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            health = client.health()
            delay(2_000)
        }
    }

    fun loadRoster() {
        scope.launch {
            try {
                roster = client.roster()
                error = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                error = e.message ?: "failed to load roster"
            }
        }
    }

    LaunchedEffect(health.worldReady) {
        if (health.worldReady && roster == null) loadRoster()
    }

    val delta = deltaText.toIntOrNull()
    val canExecute = health.worldReady && !busy && selectedHeroId.isNotBlank() && delta != null && delta != 0

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Command Playground", style = MaterialTheme.typography.headlineMedium)
                Text(
                    when {
                        !health.bridgeOnline -> "Bridge devtools endpoint unreachable. Is the game running a DevTools build?"
                        !health.worldReady -> "Bridge online — waiting for a loaded world."
                        else -> "World ready. Pick an NPC, a metric, a delta and the native adjust flag."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = selectedHeroId,
                        onValueChange = { selectedHeroId = it },
                        label = { Text("NPC hero ID") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    Button(onClick = { loadRoster() }, enabled = health.worldReady && !busy) {
                        Text("Load roster")
                    }
                }

                roster?.let { snapshot ->
                    Text(
                        "${snapshot.heroes.size} heroes. Tap one to select it.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    LazyColumn(
                        Modifier.fillMaxWidth().heightIn(max = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        items(snapshot.heroes, key = { it.heroId }) { hero ->
                            TextButton(onClick = { selectedHeroId = hero.heroId }) {
                                Text("${hero.name} (${hero.heroId})")
                            }
                        }
                    }
                }

                Text("Metric", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BridgeMetric.entries.forEach { option ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = metric == option, onClick = { metric = option })
                            Text(option.label)
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = deltaText,
                        onValueChange = { deltaText = it.filter { c -> c.isDigit() || c == '-' } },
                        label = { Text("Delta") },
                        singleLine = true,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = adjust, onCheckedChange = { adjust = it })
                        Text("native adjust flag", Modifier.padding(start = 8.dp))
                    }
                }

                Button(
                    enabled = canExecute,
                    onClick = {
                        val heroId = selectedHeroId
                        val value = delta ?: return@Button
                        busy = true
                        error = null
                        scope.launch {
                            try {
                                result = client.adjustMetrics(
                                    MetricAdjustRequest(
                                        heroId = heroId,
                                        delta = BridgeMetrics().with(metric, value),
                                        adjust = adjust,
                                    ),
                                )
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (e: Exception) {
                                error = e.message ?: "metric probe failed"
                                result = null
                            } finally {
                                busy = false
                            }
                        }
                    },
                ) {
                    Text(if (busy) "Applying on game thread…" else "Apply metric delta")
                }

                error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }

                result?.let { outcome ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Result for ${outcome.heroId}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "adjust=${outcome.adjust} · requested ${outcome.requestedDelta[metric]} ${metric.label}",
                            )
                            BridgeMetric.entries.forEach { option ->
                                val before = outcome.before[option]
                                val after = outcome.after[option]
                                Text("${option.label}: $before → $after (${after - before})")
                            }
                        }
                    }
                }

                Text(
                    "Dev builds only: this mutates the loaded save through the native setters. " +
                        "Production commands keep adjust=false; use this screen to verify what true changes.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
