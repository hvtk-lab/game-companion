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
Place optional screenshots in `assets/images` and add a `figure` with translated
alt text and caption in each locale.

The [Pages workflow](.github/workflows/pages.yml) builds the browser distribution
and checks all six translations in headless Chrome on pull requests to main.
After merge, the push to main deploys its own artifact to https://hvtk-lab.github.io/game-companion/.
Keep **Settings → Pages → Build and deployment → Source** set to **GitHub Actions**.

## Interactive dashboard

The Compose Multiplatform desktop/web app uses the local AI server.
Its Gradle build remains independent of the static guide.

> Fan-made project. Not affiliated with, endorsed by, or sponsored by FreeWing. No game assets are distributed here.
