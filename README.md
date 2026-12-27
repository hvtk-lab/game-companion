# Game Companion

Player guides and companion tools for Heroes' Vow: Three Kingdoms.

## Heroes Have Souls guide

Run `./gradlew :guide:jsBrowserDistribution` with JDK 21. On Windows use
`gradlew.bat :guide:jsBrowserDistribution`. Gradle manages Node.js and Yarn.
For local development run `./gradlew :guide:jsBrowserDevelopmentRun`.

Kotlin/JS builds the interface with kotlinx.html in the browser. Serve
`guide/build/dist/js/productionExecutable` over HTTP to preview the release.
Opening files directly from disk will block the JSON requests. JavaScript is required.

The root picks the saved language or browser language, with English as fallback.
Direct links such as `guide/heroes-have-souls/vi/#battle` override that choice.

Edit translations in `guide/src/jsMain/resources/content`. Keep group and topic IDs
consistent across locales. Shared values and source links live in `rules.json`.
Place optional screenshots in `workshop/images/raw` (copied to `assets/images`
during the guide build) and add a `figure` with translated alt text and caption in each locale.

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
loaded save and read back before/after counters. The bridge side only exists
in dev builds (`-p:DevTools=true`); see `docs/native/devtools-ipc.md` in
`game-bridge`. Never point it at a save you care about until the probe
behavior is understood.

## Interactive dashboard

The Compose Multiplatform desktop/web app uses the local AI server.
Its Gradle build remains independent of the static guide.

> Fan-made project. Not affiliated with, endorsed by, or sponsored by FreeWing. No game assets are distributed here.
