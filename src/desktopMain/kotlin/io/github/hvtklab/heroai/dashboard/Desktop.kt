package io.github.hvtklab.heroai.dashboard

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout

fun main(args: Array<String>) {
    fun portFlag(name: String, default: Int): Int {
        val index = args.indexOf(name)
        if (index < 0) return default
        val value = requireNotNull(args.getOrNull(index + 1)?.toIntOrNull()) { "$name needs a port number" }
        require(value in 1..65535)
        return value
    }

    val port = portFlag("--port", 18420)
    val bridgePort = portFlag("--bridge-port", 18421)
    val devTools = "--devtools" in args
    HttpClient(CIO) {
        // Dashboard polling tolerates the longer ceiling; a devtools probe
        // waits for the game thread to apply the mutation before answering.
        install(HttpTimeout) { requestTimeoutMillis = 20_000 }
    }.use { client ->
        application {
            if (devTools) {
                Window(onCloseRequest = ::exitApplication, title = "Hero Social — Command Playground") {
                    CommandPlayground(DevToolsClient(client, "http://127.0.0.1:$bridgePort"))
                }
            } else {
                Window(onCloseRequest = ::exitApplication, title = "Hero Social") {
                    Dashboard(client, "http://127.0.0.1:$port")
                }
            }
        }
    }
}
