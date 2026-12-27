# Agent Instructions — `game-companion`

*Repository-specific instructions for `hvtk-lab/game-companion` only.*

## 1. Governance & Context
1. **Org Constitution & Workflow**: `hvtk-lab/.github` ([`CONSTITUTION.md`](../.github/CONSTITUTION.md), [`WORKFLOW.md`](../.github/WORKFLOW.md))
2. **Release Runbook**: [`docs/RELEASE_RUNBOOK.md`](docs/RELEASE_RUNBOOK.md)
3. **Workshop Known Issues**: [`workshop/known-issues.md`](workshop/known-issues.md)

## 2. Pull Request Rules (`pr-lint`)
CI calls `hvtk-lab/.github/.github/workflows/pr-lint.yml` with `require_changelog_label: true`:
- **Title**: sentence case starting with an uppercase letter; **no** conventional-commit prefix (`feat:`, `fix:`, `chore:`) and **no** `(HVTK-XX)` ticket suffix.
- **Label**: exactly one of `enhancement`, `change`, `bug`, or `skip-changelog`.
- **Body**: include `## What & Why`, `## What Could Break?`, and `## Verification`; do not hard-wrap prose or list-item lines.

## 3. Repository Conventions
- **Workshop cover art (`previewfile`)**: `workshop/cover/` holds the textless **1:1 square** full-bleed Steam Workshop cover (`cover-1x1.jpg`) and its exact generation reference (`PROMPT.md`). Steam renders item covers as 1:1 squares (16:9 gets letterboxed in the browse grid), and the cover image is **not** subject to the 2 MB gallery screenshot cap.
- **Screenshots SSOT**: `workshop/images/raw/` is the single source of truth for both Steam Workshop uploads and the web Player Guide (copied into `assets/images/` during `:guide:jsProcessResources`). Use `GG-SS-Group<Group>-<Shot>.png` filenames matching `images/[A-Za-z0-9_-]+\.png`. Keep each PNG **≤ 2 MB** (`2,097,152` bytes) for Steam Workshop previews.
- **Stale-image manifest**: keep `workshop/images/manifest.json` (`file`, `group`, `capturedAt`, `uiFiles`) in sync with `workshop/images/raw/`. Do not re-add drawn annotation overlays. Enable the local size guard once per clone: `git config core.hooksPath .githooks`.
- **Translations**: keep group/topic IDs consistent across all 6 locales in `guide/src/jsMain/resources/content/` (`en`, `zh-Hans`, `zh-Hant`, `ja`, `ko`, `vi`). English (`en`) is the SSOT before syncing other locales.
- **Version display**: omit the `v` prefix in player-facing headings and UI (`1.4.0`, not `v1.4.0`); keep `v` only on Git tags and GitHub tag URLs (`releases/tag/v1.4.0`).

## 4. Verification Commands
```powershell
.\gradlew.bat :guide:jsBrowserDistribution
./scripts/Check-StaleImages.ps1 -BridgeRepo "..\game-bridge" -SinceTag "<last-tag>"
```
