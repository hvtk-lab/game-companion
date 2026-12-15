# Game Companion

Player guides and companion tools for Heroes' Vow: Three Kingdoms.

## Heroes Have Souls guide

Run `node site/build.mjs` with Node.js 22 or newer. Open
`build/site/guide/heroes-have-souls/vi/index.html` or serve `build/site` on localhost.
The root suggests a language from browser preferences. Direct links such as
`guide/heroes-have-souls/en/#battle` always use the requested locale.

Edit the six UTF-8 JSON files in `site/content`. Keep the same group and topic IDs
in every language so links survive language changes. Each section has a short
answer, bullet points and an in-game example. Table values and source links
are shared in `site/build.mjs`.

Screenshots are optional. Place a PNG in `site/images` and add a `figure` object
to the section in each locale, following the battle example. Use localized
`alt` and `caption` text. The build checks each referenced PNG and reserves its
dimensions so that loading images does not move the reader's place.

Only `build/site` belongs on GitHub Pages. The build uses Node's standard library.
Browsers receive static HTML, CSS, SVG and a small optional script.

The [Pages workflow](.github/workflows/pages.yml) validates and packages the guide
on pull requests to `main`. After merge, the push to `main` rebuilds the site and
deploys that run's artifact to https://hvtk-lab.github.io/game-companion/.
Keep **Settings → Pages → Build and deployment → Source** set to **GitHub Actions**.

## Interactive dashboard

The Compose Multiplatform desktop/web app uses the local AI server.
Its Gradle build remains independent of the static guide.

> Fan-made project. Not affiliated with, endorsed by, or sponsored by FreeWing. No game assets are distributed here.
