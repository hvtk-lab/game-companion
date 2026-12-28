# HVTK Lab — Release Runbook

Step-by-step release procedure for the Hero AI Suite (`hero-ai-contract`, `hero-ai-server`, `game-bridge`, and `game-companion`).

> **Multi-mod note:** `game-bridge` may host more than one mod package over time. Keep **technical releases** per component/mod package on GitHub, and keep **player-facing assets** (changelog, Workshop description, screenshots, known issues, Player Guide) unified **per mod** in `game-companion` (currently `workshop/` and `guide/` for *Heroes Have Souls*; when a second mod is added, nest per-mod assets under `workshop/<mod-slug>/`).

---

## Phase 0 — Pre-Release QA Gate

- [ ] Confirm all milestone PRs are merged to `main` across `hero-ai-contract`, `hero-ai-server`, and `game-bridge`.
- [ ] Clean up any temporary debug branches (`git status` clean on `main`).
- [ ] Complete all manual in-game QA checks listed in the Milestone Issue (owner verifies directly — G3).

---

## Phase 1 — Code & Verified GitHub Releases

Always publish upstream before downstream so every commit SHA and ZIP digest is immutable.

### 1A. Audit & Clean PR Labels Since the Previous Release
```powershell
foreach ($repo in @('hero-ai-contract', 'hero-ai-server', 'game-bridge')) {
  $prev = gh release view -R "hvtk-lab/$repo" --json tagName,publishedAt | ConvertFrom-Json
  Write-Output "=== $repo (since $($prev.tagName) / $($prev.publishedAt)) ==="
  gh pr list -R "hvtk-lab/$repo" --state merged -L 60 --json number,title,mergedAt,labels |
    ConvertFrom-Json |
    Where-Object { $_.mergedAt -gt $prev.publishedAt } |
    Sort-Object number |
    ForEach-Object { "#{0}`t[{1}]`t{2}" -f $_.number, (($_.labels.name) -join ','), $_.title }
}
```

Preset AI prompt:
```text
Audit the merged PR list above since the last release for hero-ai-contract, hero-ai-server, and game-bridge.
Identify:
1. PRs that were superseded, reverted, intermediate beta pins, or dev-only chores -> propose re-labeling to `skip-changelog`.
2. PRs with a wrong category label (`bug` vs `enhancement` vs `change`).
Present the exact list first and wait for my "apply labels" approval before calling `gh pr edit`.
```

### 1B. Cut Technical Releases in Dependency Order
For a `game-bridge`-only patch (no `hero-ai-contract` or `hero-ai-server` changes), skip steps 1–2 and keep the existing pins in `release/inputs.json`.

1. **`hero-ai-contract` (`vX.Y.Z`):** Tag & push `vX.Y.Z` on green `main`, wait for `publish.yml`, and promote to Latest.
2. **`hero-ai-server` (`vX.Y.Z`):** Merge a `skip-changelog` PR bumping `contract = "<X.Y.Z>"` in `gradle/libs.versions.toml`, tag & push `vX.Y.Z` on `main`, wait for `publish.yml`, and promote to Latest.
3. **`game-bridge` (`vX.Y.Z`):** Merge a `skip-changelog` PR updating `release/inputs.json` and `.csproj` `VersionPrefix`. Start the disposable release runner (`./release/Start-ReleaseRunner.ps1`), then tag & push `vX.Y.Z` on `main` to stage the draft GitHub Release.

### 1C. Verify Draft ZIP & Publish `game-bridge` Release (G3)
- [ ] Download the draft Workshop ZIP into `game-bridge` and run the verification commands in `game-bridge/release/README.md` (`gh attestation verify` + `./release/Test-Workshop.ps1 ... -SmokeTest`).
- [ ] Extract the verified ZIP and run a 2-minute live in-game smoke test (clean launch, UI opens, save/reload works).
- [ ] Prepend the 2-line header above `## What's Changed` in the draft release body (via GitHub UI or `gh release edit --notes-file` with UTF-8), then publish the GitHub Release:
  ```markdown
  > **Bundled Components:** [hero-ai-contract vX.Y.Z](https://github.com/hvtk-lab/hero-ai-contract/releases/tag/vX.Y.Z) · [hero-ai-server vX.Y.Z](https://github.com/hvtk-lab/hero-ai-server/releases/tag/vX.Y.Z)
  > **Player Notes:** See the [Steam Workshop change notes](https://steamcommunity.com/sharedfiles/filedetails/changelog/3855394991).
  ```

---

## Phase 2 — Player Assets in English SSOT (`game-companion`)

> **Golden Rule:** Always draft and approve **English SSOT first**, backed by the published GitHub Releases and the Milestone Exit Criteria.

### 2A. Check Stale Screenshots Mechanically
```powershell
./scripts/Check-StaleImages.ps1 -BridgeRepo "..\game-bridge" -SinceTag "v<prev-bridge-tag>"
```
- Recapture raw PNGs into `workshop/images/raw/` only for screenshots flagged **STALE** (plus any new major UI screen).
- Update `capturedAt` and `uiFiles` in `workshop/images/manifest.json` (and matching `"src"` entries in `guide/src/jsMain/resources/content/*.json` if filenames changed).

### 2B. Draft Changelog & Audit Description / Guide (English SSOT)
Run this single preset AI prompt (only 2 inputs needed — the agent derives the bundled `hero-ai-server` tag and compare ranges from the `game-bridge` GitHub Release):
```text
Read `game-companion/AGENTS.md` and `docs/CHANGELOG_STANDARD.md`.
Prepare the English SSOT release update for <Mod Name> `v<X.Y.Z>` using ONLY these inputs:
- Published GitHub Release `v<X.Y.Z>` in `hvtk-lab/game-bridge` (`gh release view v<X.Y.Z> -R hvtk-lab/game-bridge`), which already contains the cleaned tag-to-tag PR list, compare range, and bundled `hero-ai-server` tag (also read `gh release view` for that `hero-ai-server` tag)
- Final Milestone Exit Criteria: <link to Milestone Issue>
- `workshop/known-issues.md`

Do both steps in English SSOT only, then stop for my review before translating:
1. Draft `workshop/changelog/<X.Y.Z>/en.bbcode` (player-facing, within line/char budgets, no reverted or internal experiments).
2. Audit `workshop/description/en.bbcode`, `guide/src/jsMain/resources/content/en.json`, `guide/src/jsMain/resources/content/rules.json`, `workshop/images/raw/` (unused shots or stale captions), and `workshop/known-issues.md`. Answer:
   - Which existing statement is now FALSE?
   - Which new player-visible feature, setting, hotkey, or screenshot is MISSING?
   - Which limitation belongs in `workshop/known-issues.md`?
   Propose minimal edits to the English SSOT files.
```

---

## Phase 3 — Translate, Build & Deploy Player Guide (`game-companion`)

### 3A. Sync Approved English SSOT to All Locales
Once the English changelog, description, and guide changes are approved, run:
```text
Translate the approved English SSOT changes in:
- `workshop/changelog/<X.Y.Z>/en.bbcode`
- `workshop/description/en.bbcode`
- `guide/src/jsMain/resources/content/en.json`
into `vi`, `zh-Hans`, `zh-Hant`, `ja`, and `ko`.
Preserve Steam BBCode tags, real newlines, topic IDs, and key parity across all 6 locales.
```

### 3B. Verify Guide Build Locally & Merge (G3)
```powershell
.\gradlew.bat :guide:jsBrowserDistribution
```
Open 1 PR in `game-companion`, wait for `.github/workflows/pages.yml` (6-locale headless Chrome check), and merge to `main` to deploy GitHub Pages.

---

## Phase 4 — Steam Upload & Close Milestone

- [ ] Extract the **exact unchanged verified ZIP** to a staging folder (e.g. `$env:USERPROFILE\Downloads\heroes-have-souls-<X.Y.Z>`). Do not overwrite or repack files.
- [ ] Create a `.vdf` file pointing `contentfolder` to that extracted folder (keep `changenote` short plain text; paste full per-locale BBCode notes in the Workshop UI):
  ```text
  "workshopitem"
  {
      "appid"            "3020510"
      "publishedfileid"  "3855394991"
      "contentfolder"    "C:\\Users\\<User>\\Downloads\\heroes-have-souls-<X.Y.Z>"
      "changenote"       "<X.Y.Z> — <short summary>. Full notes: https://github.com/hvtk-lab/game-bridge/releases/tag/v<X.Y.Z>"
  }
  ```
- [ ] Upload to Steam Workshop via SteamCMD:
  ```powershell
  steamcmd +login <your-steam-user> +workshop_build_item "$env:USERPROFILE\Downloads\heroes-have-souls-<X.Y.Z>.vdf" +quit
  ```
- [ ] Upload updated screenshots from `workshop/images/raw/` (replacing stale ones).
- [ ] Paste updated `workshop/description/*.bbcode` and `workshop/changelog/<X.Y.Z>/*.bbcode` (real newlines, never literal `\n`).
- [ ] After Steam finishes syncing, verify the unpacked Steam download against the verified ZIP from the `game-bridge` repo root (`game-bridge/release/README.md`):
  ```powershell
  ./release/Test-Workshop.ps1 -Package <zip> -SourceRef refs/tags/v<X.Y.Z> -SourceCommit <sha> `
    -SteamContentDirectory "C:\Program Files (x86)\Steam\steamapps\workshop\content\3020510\3855394991"
  ```
- [ ] Delete the temporary `.vdf` and staging folder after verification (or keep only the verified ZIP).
- [ ] Check off all remaining Exit Criteria on the Milestone Issue and close it.
- [ ] Optional 30s G4 check: log any genuinely new engineering insight to `anki-inbox.tsv`.
