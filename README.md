# Game Companion

[Local development](AGENTS.md) · [Suite documentation](https://github.com/hvtk-lab/hero-ai-contract/blob/main/docs/README.md) · [Shared changes](https://github.com/hvtk-lab/hero-ai-contract/blob/main/openspec/README.md)

Before describing a feature to players, check the [feature map](https://github.com/hvtk-lab/hero-ai-contract/blob/main/openspec/feature-map.md#capability-coverage) against the published package. Design entries describe future behavior.

Player guides and companion tools for Heroes' Vow: Three Kingdoms.

## Heroes Have Souls guide

See [local build commands](AGENTS.md#4-build-and-verification) and the [published guide](https://hvtk-lab.github.io/game-companion/).

Kotlin/JS builds the interface with kotlinx.html in the browser. Serve
`guide/build/dist/js/productionExecutable` over HTTP to preview the release.
Opening files directly from disk will block the JSON requests. JavaScript is required.

The root picks the saved language or browser language, with English as fallback.
Direct links such as `guide/heroes-have-souls/vi/#battle` override that choice.

See [repository conventions](AGENTS.md#3-repository-conventions) for translations and image sources. Shared values and source links live in `rules.json`. Supply translated alt text and captions for figures.

The [Pages workflow](.github/workflows/pages.yml) builds the browser distribution
and checks all six translations in headless Chrome on pull requests to main.
After merge, the push to main deploys its own artifact to https://hvtk-lab.github.io/game-companion/.
Keep **Settings → Pages → Build and deployment → Source** set to **GitHub Actions**.

## Workshop & Known Issues

Steam Workshop descriptions (`workshop/description/*.bbcode`), release changelogs
(`workshop/changelog/`), and player-facing limitations live under `workshop/`.
See [workshop/known-issues.md](workshop/known-issues.md) for the current list
of known issues and limitations synced to the Workshop description and Player Guide.

## Developer tools (desktop)

Run the desktop app with `--devtools` to open the Command Playground instead
of the player dashboard. It talks directly to the bridge plugin's loopback
devtools endpoint (`127.0.0.1:18421` by default, override with
`--bridge-port`) to probe the four native relationship metric setters on a
loaded save and read back before/after counters. The [bridge developer protocol](https://github.com/hvtk-lab/game-bridge/blob/main/docs/native/devtools-ipc.md) requires a development build. Metric probes can change the loaded campaign. Back up the relevant save first and preserve the original.

## Interactive dashboard

The [Compose client](src/commonMain/kotlin/io/github/hvtklab/heroai/dashboard/Dashboard.kt) polls the social overview. Desktop connects to loopback port 18420 by default (`--port`). Web uses the page origin. The static player guide runs independently of this client.

## Releases

Use the [release runbook](docs/RELEASE_RUNBOOK.md) for order and evidence and the [changelog standard](docs/CHANGELOG_STANDARD.md) for player-facing notes.

> Fan-made project. Not affiliated with, endorsed by, or sponsored by FreeWing. No game assets are distributed here.
