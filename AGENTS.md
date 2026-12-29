# Agent Instructions — `game-companion`

*Repository-specific instructions for `hvtk-lab/game-companion` only.*

## 1. Start here

[Local overview](README.md) · [Constitution](https://github.com/hvtk-lab/.github/blob/main/CONSTITUTION.md) · [Workflow](https://github.com/hvtk-lab/.github/blob/main/WORKFLOW.md) · [Documentation ownership](https://github.com/hvtk-lab/.github/blob/main/DOCUMENTATION.md)

For shared Hero AI work, read the [OpenSpec guide](https://github.com/hvtk-lab/hero-ai-contract/blob/main/openspec/README.md) and run `openspec context` here. Confirm the `hero-ai` store points to the intended `hero-ai-contract` checkout and check its branch before writing. Run `openspec list` here. Keep plans and specs in the shared store. Follow the relevant Handoff and declared paths. Check the current checkout for unrelated work. Use the existing installation and player profile.

[Release runbook](docs/RELEASE_RUNBOOK.md) · [Changelog standard](docs/CHANGELOG_STANDARD.md) · [Known issues](workshop/known-issues.md)

## 2. Review

The [PR lint caller](.github/workflows/pr-lint.yml) enables category labels even though this repo has no release category file. Follow [organization PR rules](https://github.com/hvtk-lab/.github/blob/main/WORKFLOW.md).

## 3. Repository Conventions
- **Workshop cover art (`previewfile`)**: `workshop/cover/` holds the textless **1:1 square** full-bleed Steam Workshop cover (`cover-1x1.jpg`) and its exact generation reference (`PROMPT.md`). Steam renders item covers as 1:1 squares (16:9 gets letterboxed in the browse grid), and the cover image is **not** subject to the 2 MB gallery screenshot cap.
- **Screenshots SSOT**: `workshop/images/raw/` is the single source of truth for both Steam Workshop uploads and the web Player Guide (copied into `assets/images/` during `:guide:jsProcessResources`). Use `GG-SS-Group<Group>-<Shot>.png` filenames matching `images/[A-Za-z0-9_-]+\.png`. Keep each PNG **≤ 2 MB** (`2,097,152` bytes) for Steam Workshop previews.
- **Stale-image manifest**: keep `workshop/images/manifest.json` (`file`, `group`, `capturedAt`, `uiFiles`) in sync with `workshop/images/raw/`. Do not re-add drawn annotation overlays. Enable the local size guard once per clone: `git config core.hooksPath .githooks`.
- **Translations**: keep group/topic IDs consistent across all 6 locales in `guide/src/jsMain/resources/content/` (`en`, `zh-Hans`, `zh-Hant`, `ja`, `ko`, `vi`). English (`en`) is the SSOT before syncing other locales.
- **Version display** follows [organization versioning](https://github.com/hvtk-lab/.github/blob/main/VERSIONING.md).

## 4. Build and verification

Use JDK 21. The dashboard depends on the sibling `../hero-ai-contract` checkout. Gradle manages Node.js and Yarn for the static guide. Run the relevant commands from the repository root. On Unix use `./gradlew`.

| Work | Local command |
|---|---|
| Desktop dashboard and developer client | `.\gradlew.bat desktopTest` |
| Dashboard for browsers | `.\gradlew.bat compileKotlinWasmJs` |
| Guide development | `.\gradlew.bat :guide:jsBrowserDevelopmentRun` |
| Guide release | `.\gradlew.bat :guide:jsBrowserDistribution` |
| Screenshot review | `./scripts/Check-StaleImages.ps1 -BridgeRepo "..\game-bridge" -SinceTag "<last-tag>"` |

The [Pages workflow](.github/workflows/pages.yml) checks the static guide. For dashboard changes run the separate client checks above.
