# Game Companion

Player guides and companion tools for Heroes' Vow: Three Kingdoms.

## Heroes Have Souls guide

Run `node site/build.mjs` with Node.js 22 or newer. Open
`build/site/guide/heroes-have-souls/vi/index.html` or serve `build/site` on localhost.
The root suggests a language from browser preferences. Direct links such as
`guide/heroes-have-souls/en/#battle` always use the requested locale.

Edit the UTF-8 files in `site/content`. The first line holds interface labels.
Each subsequent row contains a stable topic ID, question, explanation and example
separated by pipes. Keep the order identical across all six languages.
The build validates these rows and inserts shared tables and versioned source links.

Only `build/site` belongs on GitHub Pages. The build uses Node's standard library.
Browsers receive static HTML, CSS, SVG and a small optional script.

## Interactive dashboard

The Compose Multiplatform desktop/web app uses the local AI server.
Its Gradle build remains independent of the static guide.

> Fan-made project. Not affiliated with, endorsed by, or sponsored by FreeWing. No game assets are distributed here.
