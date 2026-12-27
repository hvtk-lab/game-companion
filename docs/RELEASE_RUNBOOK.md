# HVTK Lab — Release Runbook

Step-by-step release procedure for the Hero AI Suite (`hero-ai-contract`, `hero-ai-server`, `game-bridge`, and `game-companion`).

> **Multi-mod note:** `game-bridge` may host more than one mod package over time. Keep **technical releases** per component/mod package on GitHub, and keep **player-facing assets** (changelog, Workshop description, screenshots, known issues, Player Guide) unified **per mod** in `game-companion` (currently `workshop/` and `guide/` for *Heroes Have Souls*; when a second mod is added, nest per-mod assets under `workshop/<mod-slug>/`).

---

## Step 0 — Freeze & Pre-Release QA Gate

- [ ] Confirm all milestone PRs are merged to `main` across the affected repos (`hero-ai-contract`, `hero-ai-server`, `game-bridge`).
- [ ] Drop or revert any temporary diagnostic/debug branches (`git status` clean on `main`).
- [ ] Complete all manual in-game QA checks listed in the Milestone Issue (owner verifies directly — G3).
- [ ] Verify `DevTools` is **not** compiled into the release DLL (`Build-Workshop.ps1` omits `-p:DevTools=true`; verify the built ZIP in **Step 4A**).

---

## Step 1 — Audit & Clean PR Changelog Labels (All Component Repos)

Before cutting tags, re-label any PR that was **superseded, reverted, beta-pin only, or dev-only** within the same unreleased milestone as `skip-changelog`, and fix misclassified `bug` / `enhancement` / `change` labels.

### 1A. List merged PRs since the previous stable release
```powershell
# Adjust the ISO timestamps to the previous stable release date of each repo
$repos = @(
  @{ name = 'hero-ai-contract'; since = '<YYYY-MM-DDTHH:MM:SSZ>' },
  @{ name = 'hero-ai-server';   since = '<YYYY-MM-DDTHH:MM:SSZ>' },
  @{ name = 'game-bridge';      since = '<YYYY-MM-DDTHH:MM:SSZ>' }
)
foreach ($r in $repos) {
  Write-Output "=== $($r.name) ==="
  $prs = gh pr list -R "hvtk-lab/$($r.name)" --state merged -L 60 --json number,title,mergedAt,labels | ConvertFrom-Json
  $prs | Where-Object { $_.mergedAt -gt $r.since } | Sort-Object number | ForEach-Object {
    $lbls = ($_.labels | ForEach-Object { $_.name }) -join ','
    Write-Output ("#{0}`t[{1}]`t{2}" -f $_.number, $lbls, $_.title)
  }
}
```

### 1B. Preset AI Prompt — PR Label Audit
```text
Audit the merged PR list since the last stable release for hero-ai-contract, hero-ai-server, and game-bridge.
Identify:
1. PRs that were superseded, reverted, intermediate beta pins, or dev-only chores -> propose re-labeling to `skip-changelog`.
2. PRs with a wrong category label (`bug` vs `enhancement` vs `change`).
Present the exact list first and wait for my "apply labels" approval before calling `gh pr edit`.
```

---

## Step 2 — Cut Technical Releases in Dependency Order

Always publish upstream before downstream so every SHA-256 and commit pin is immutable.

### 2A. `hero-ai-contract` (`vX.Y.Z`)
1. Confirm `main` is green.
2. Tag & push `vX.Y.Z` (GitHub Actions `publish.yml` builds, attests, and creates the draft/pre-release).
3. Promote the GitHub Release to Latest once verified.

### 2B. `hero-ai-server` (`vX.Y.Z`)
1. Open a PR bumping `contract = "<X.Y.Z>"` in `hero-ai-server/gradle/libs.versions.toml` (label: `skip-changelog`), verify CI, merge to `main`.
2. Tag & push `vX.Y.Z` on `main`; wait for `publish.yml` to attach the attested server ZIP.
3. Promote the GitHub Release to Latest once verified.

### 2C. `game-bridge` Mod Package (`vX.Y.Z`)
1. Open a PR updating:
   - `game-bridge/release/inputs.json` (`contract` and `server` version, commit SHA, and ZIP SHA-256).
   - `VersionPrefix` in the mod's `.csproj` (e.g., `src/Hvtk.Social.UI/Hvtk.Social.UI.csproj`) to match `vX.Y.Z`.
   - Label the version-bump PR `skip-changelog`, wait for CI, and merge to `main`.
2. Start the disposable self-hosted release runner locally (in `game-bridge`):
   ```powershell
   ./release/Start-ReleaseRunner.ps1
   ```
3. Tag & push `vX.Y.Z` on the reviewed `main` commit (`workshop-release.yml` builds, attests, and stages a draft GitHub Release).
4. In the draft GitHub Release body, prepend a 2-line header above `## What's Changed` (edit in the GitHub UI or pass a UTF-8 file via `gh release edit --notes-file` — do not concatenate a `gh` stdout array in PowerShell):
   ```markdown
   > **Bundled Components:** [hero-ai-contract vX.Y.Z](https://github.com/hvtk-lab/hero-ai-contract/releases/tag/vX.Y.Z) · [hero-ai-server vX.Y.Z](https://github.com/hvtk-lab/hero-ai-server/releases/tag/vX.Y.Z)
   > **Player Notes:** See the [Steam Workshop change notes](https://steamcommunity.com/sharedfiles/filedetails/changelog/3855394991).
   ```
5. Publish the GitHub Release after passing **Step 4A** ZIP verification.

---

## Step 3 — Audit & Update `game-companion` Assets (Per Mod)

> **Golden Rule:** Never draft player notes by dumping 20 raw PRs into an AI. Always work from **English SSOT first**, backed by the Milestone Exit Criteria and the net `git diff <last-tag>..HEAD`.

### 3A. Detect Stale Screenshots Mechanically
Run the manifest checker against `game-bridge` (`<last-tag>..HEAD`):
```powershell
./scripts/Check-StaleImages.ps1 -BridgeRepo "..\game-bridge" -SinceTag "v1.3.0"
```
- Capture fresh raw PNGs only for screenshots flagged **STALE** (plus any new major UI screen, e.g., F10 Settings).
- Update `capturedAt` and `uiFiles` in `workshop/images/manifest.json`.
- Update matching `"src"` entries in `guide/src/jsMain/resources/content/*.json` if filenames changed.

### 3B. Draft Unified Player Changelog (English SSOT First)
1. Check `workshop/known-issues.md` and follow `docs/CHANGELOG_STANDARD.md` (fixed sections, budgets, and BBCode rules).
2. Run this preset AI prompt:
```text
Read `game-companion/AGENTS.md` and `docs/CHANGELOG_STANDARD.md`, then draft `workshop/changelog/v<X.Y.Z>/en.bbcode` for <Mod Name> using ONLY these inputs:
1. Final Milestone Exit Criteria: <link to Milestone Issue>
2. Merged PRs since the previous mod release across `hvtk-lab/hero-ai-server` (`<server-last-tag>..<server-new-tag>`) and `hvtk-lab/game-bridge` (`<bridge-last-tag>..<bridge-new-tag>`), excluding `skip-changelog`. Inspect via `git log <from>..<to> --oneline --no-merges` and `gh pr list -R hvtk-lab/<repo> --state merged -L 100 --json number,title,labels` (filter out `skip-changelog`).
3. `workshop/known-issues.md`

Do NOT list reverted or intermediate experiments. Keep it player-facing and within the line/char budgets. Stop for my review before translating.
```

### 3C. Audit Mod Description & Player Guide for Staleness
Run this preset AI prompt:
```text
Read `game-companion/AGENTS.md` and compare the net changes across ALL relevant repos:
- `hvtk-lab/hero-ai-server` (`<server-last-tag>..<server-new-tag>`): `git diff <from>..<to> --stat` + merged PRs via `gh pr list` excluding `skip-changelog`
- `hvtk-lab/game-bridge` (`<bridge-last-tag>..<bridge-new-tag>`): `git diff <from>..<to> --stat` + merged PRs via `gh pr list` excluding `skip-changelog`
- Milestone Exit Criteria: <link to Milestone Issue>

Audit these English SSOT files in `game-companion`:
- `workshop/description/en.bbcode`
- `guide/src/jsMain/resources/content/en.json` and `guide/src/jsMain/resources/content/rules.json`
- `workshop/images/raw/` (check which screenshots are not yet shown or have outdated captions)
- `workshop/known-issues.md`

Answer only 3 questions:
1. Which existing statement is now FALSE?
2. Which new player-visible feature, setting, hotkey, or screenshot is MISSING?
3. Which limitation belongs in `workshop/known-issues.md`?

Propose minimal edits to the English SSOT files first and wait for my approval.
```

### 3D. Sync Approved English SSOT to All Other Locales
Once `en.bbcode` and English guide content are approved, run this preset AI prompt:
```text
Translate the approved English SSOT changes in:
- `workshop/changelog/v<X.Y.Z>/en.bbcode`
- `workshop/description/en.bbcode`
- `guide/src/jsMain/resources/content/en.json`
into `vi`, `zh-Hans`, `zh-Hant`, `ja`, and `ko`.
Preserve Steam BBCode tags, real newlines, topic IDs, and key parity across all 6 locales.
```

### 3E. Verify Player Guide Build Locally (G3)
```powershell
.\gradlew.bat :guide:jsBrowserDistribution
```
Open a PR in `game-companion`, wait for `.github/workflows/pages.yml` (6-locale headless Chrome check), and merge to `main` to deploy the updated Player Guide.

---

## Step 4 — Final Verification (G3), Steam Upload & Close Milestone

### 4A. Verify Exact GitHub Release ZIP (Owner Runs Directly)
Download the Workshop ZIP from the draft GitHub Release into `game-bridge`, then run:
```powershell
$ref = 'refs/tags/v<X.Y.Z>'
$commit = '<reviewed main commit SHA>'
$zip = '.\heroes-have-souls-<X.Y.Z>.zip'

gh attestation verify $zip --repo hvtk-lab/game-bridge `
  --signer-workflow hvtk-lab/game-bridge/.github/workflows/workshop-release.yml `
  --source-ref $ref --source-digest $commit

./release/Test-Workshop.ps1 -Package $zip -SourceRef $ref -SourceCommit $commit -SmokeTest
```
- [ ] Confirm `Hvtk.Bridge.Plugin.dll` in the extracted ZIP has no `*DevTools*` types:
  ```powershell
  Add-Type -Path 'C:\Program Files (x86)\Steam\steamapps\common\LegendOfHeros\BepInEx\core\Mono.Cecil.dll'
  $asm = [Mono.Cecil.AssemblyDefinition]::ReadAssembly('.\path\to\Plugins\Hvtk.Bridge.Plugin.dll')
  try { $asm.MainModule.GetTypes() | Where-Object { $_.FullName -like '*DevTools*' } } finally { $asm.Dispose() }
  ```
- [ ] Extract and run a 2-minute live in-game smoke test (clean launch, UI opens, save/reload works).

### 4B. Publish & Upload to Steam Workshop
- [ ] Publish the draft GitHub Release for `game-bridge vX.Y.Z`.
- [ ] Upload the **exact unchanged ZIP contents** to Steam Workshop.
- [ ] Upload updated screenshots from `workshop/images/raw/` (replacing stale ones).
- [ ] Paste updated `workshop/description/*.bbcode` and `workshop/changelog/v<X.Y.Z>/*.bbcode` (real newlines, never literal `\n`).
- [ ] Verify the unpacked Steam Workshop download matches the verified ZIP:
  ```powershell
  ./release/Test-Workshop.ps1 -Package $zip -SourceRef $ref -SourceCommit $commit `
    -SteamContentDirectory "C:\Program Files (x86)\Steam\steamapps\workshop\content\3020510\3855394991"
  ```

### 4C. Close the Milestone
- [ ] Check off all remaining Exit Criteria on the Milestone Issue (e.g., `hvtk-lab/hero-ai-contract#27`) and close it.
- [ ] Update local tracking notes (e.g., `session-status-vi.md`) if used.
- [ ] Optional 30s G4 check: log any new release/engineering insight to `anki-inbox.tsv`.
