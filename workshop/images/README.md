# Workshop & guide screenshots

- `raw/` — single source of truth for Steam Workshop uploads and the web Player Guide (copied into `assets/images/` during `:guide:jsProcessResources`).
- `manifest.json` — screenshot manifest (`file`, `group`, `capturedAt`, `uiFiles`) read by `scripts/Check-StaleImages.ps1` to detect stale shots.

## Naming & grouping

Filenames use the `GG-SS-Group<Group>-<Shot>.png` pattern (e.g., `01-01-GroupJournal-LookupPlayer.png`).
`Content.kt` accepts `images/[A-Za-z0-9_-]+\.png`.
