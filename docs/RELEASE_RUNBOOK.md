# HVTK Lab — Release Runbook

Step-by-step release procedure for the Hero AI Suite (`hero-ai-contract`, `hero-ai-server`, `game-bridge`, and `game-companion`).

Use the [release policy](https://github.com/hvtk-lab/.github/blob/main/WORKFLOW.md#5-releases), [tag formats](https://github.com/hvtk-lab/.github/blob/main/VERSIONING.md) and [changelog standard](CHANGELOG_STANDARD.md). Work from the named checkout in each step. A new shared spec can describe future work. Confirm the selected release actually contains each player-facing change.

Use the [GitHub milestone](https://github.com/hvtk-lab/hero-ai-contract/milestones) description for the release goal, exclusions, exit criteria, pending approvals and final evidence links. Keep acceptance checks, reviewed commits and PRs, test results and in-game QA on each feature issue. Closing the last issue can precede publication. Keep the milestone open through Workshop verification.

## Phase 0 — Pre-Release QA Gate

- [ ] Identify the milestone PRs in each component. Before tagging each component, confirm its release changes and upstream pin updates have merged into `main`.
- [ ] Check each release checkout for local edits. Verify the reviewed commit and matching CI result before tagging.
- [ ] Complete the milestone's manual in-game QA checks. Record the tester, tested package, outcome and limitations on each affected feature issue.

## Phase 1 — Code & Verified GitHub Releases

Publish upstream first so downstream pins can identify the exact reviewed artifacts.

### 1A. Audit & Clean PR Labels Since the Previous Release
For each component, use the previous stable release tag and the proposed release commit. Inspect the merged PRs in that Git range. The organization uses merge commits. Review any other commits in the range separately. Publication times can miss work merged after the tag commit and before the release was published.

```powershell
$previous = Read-Host 'Previous stable tag'
$candidate = Read-Host 'Reviewed commit'
git log --first-parent --oneline "$previous..$candidate"
```

For each PR number, run `gh pr view <number> --json number,title,labels,mergedAt` in that checkout. For a first release use `git log --first-parent --oneline "$candidate"`.

Preset AI prompt:
```text
Audit the merged PR list above since the last release for hero-ai-contract, hero-ai-server, and game-bridge.
Identify:
1. PRs that were superseded, reverted, intermediate beta pins, or dev-only chores -> propose re-labeling to `skip-changelog`.
2. PRs with a wrong category label (`bug` vs `enhancement` vs `change`).
Present the exact list first and wait for my "apply labels" approval before calling `gh pr edit`.
```

### 1B. Cut Technical Releases in Dependency Order
Reuse verified upstream releases when the pins are unchanged. For a bridge-only patch with unchanged upstream inputs, keep the existing pins in `release/inputs.json` and go straight to step 3.

1. **Contract.** Tag a reviewed, green commit. Verify the automatically published packages and attested fixtures from `publish.yml`.
2. **Server.** Review the contract pin in `gradle/libs.versions.toml`. After merge, tag the server commit and verify the automatically published distribution.
3. **Bridge.** Review `release/inputs.json`, component digests and the plugin version together. Apply the [pin check](https://github.com/hvtk-lab/game-bridge/blob/main/AGENTS.md#2-boundary-invariants-game-bridge) on the proposed branch before merge. Follow the [packaging guide](https://github.com/hvtk-lab/game-bridge/blob/main/release/README.md) for the runner, approved tag and draft creation. Keep pin-only maintenance PRs under `skip-changelog`.

### 1C. Verify the bridge draft and publish

- [ ] Download the draft ZIP and complete the [attestation and smoke checks](https://github.com/hvtk-lab/game-bridge/blob/main/release/README.md#verify-the-download) from the tagged checkout.

- [ ] Extract the verified ZIP and run a 2-minute live in-game smoke test (clean launch, UI opens, save/reload works).
- [ ] Prepend the 2-line header above `## What's Changed` in the draft release body (via GitHub UI or `gh release edit --notes-file` with UTF-8), then publish the GitHub Release:
  ```markdown
  > **Bundled Components:** [hero-ai-contract vX.Y.Z](https://github.com/hvtk-lab/hero-ai-contract/releases/tag/vX.Y.Z) · [hero-ai-server vX.Y.Z](https://github.com/hvtk-lab/hero-ai-server/releases/tag/vX.Y.Z)
  > **Player Notes:** See the [Steam Workshop change notes](https://steamcommunity.com/sharedfiles/filedetails/changelog/3855394991).
  ```

---

### 1D. Verify feature coverage before writing player notes

- [ ] Read `release/inputs.json` at the published bridge tag. Compare the pinned server and contract commits with the upstream tags and the verified ZIP manifest.
- [ ] For each player-visible change, follow the [feature map](https://github.com/hvtk-lab/hero-ai-contract/blob/main/openspec/feature-map.md#capability-coverage) to its specification, tagged source and tests. Record live verification separately. Leave design-only or unverified outcomes out of the release claims.
- [ ] If behavior or package contents changed, update `hero-ai-contract/openspec/feature-map.md` in a reviewed contract PR. Link the release and evidence, preserve historical coverage and record the PR on the milestone. Route changed guarantees through the [shared change workflow](https://github.com/hvtk-lab/hero-ai-contract/blob/main/openspec/README.md).

## Phase 2 — Player Assets in English SSOT (`game-companion`)

> **Golden Rule:** Always draft and approve **English SSOT first**, backed by the published GitHub Releases and the Milestone Exit Criteria.

### 2A. Check Stale Screenshots Mechanically
```powershell
./scripts/Check-StaleImages.ps1 -BridgeRepo "..\game-bridge" -SinceTag "v<prev-bridge-tag>"
```
- Recapture raw PNGs into `workshop/images/raw/` only for screenshots flagged **STALE** (plus any new major UI screen).
- Update `capturedAt` and `uiFiles` in `workshop/images/manifest.json` (and matching `"src"` entries in `guide/src/jsMain/resources/content/*.json` if filenames changed).

### 2B. Draft Changelog & Audit Description / Guide (English SSOT)
Use the published bridge release and milestone with the local known issues list. Verify the bundled versions against the package lock.
```text
Read `game-companion/AGENTS.md` and `docs/CHANGELOG_STANDARD.md`.
Prepare the English SSOT release update for <Mod Name> `v<X.Y.Z>` using ONLY these inputs:
- Published GitHub Release `v<X.Y.Z>` in `hvtk-lab/game-bridge` (`gh release view v<X.Y.Z> -R hvtk-lab/game-bridge`), which already contains the cleaned tag-to-tag PR list, compare range, and bundled `hero-ai-server` tag (also read `gh release view` for that `hero-ai-server` tag)
- Release scope, exit criteria and verified outcomes from <GitHub milestone URL> and its linked feature issues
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

### 3B. Verify the guide and deploy

Run the [guide release build](../AGENTS.md#4-build-and-verification).

Open a PR in `game-companion`. After the [six-locale Chrome check](../.github/workflows/pages.yml) passes and the maintainer merges it, verify the production deployment on `main`.

---

## Phase 4 — Steam Upload & Close Milestone

- [ ] Extract the **verified ZIP** into a new, empty staging folder. Preserve the archive layout and contents. Keep the ZIP and upload descriptor outside the folder.
- [ ] Create `heroes-have-souls-<X.Y.Z>.vdf` in Downloads. Replace the placeholders, set `contentfolder` to the absolute staging path and copy only the English `[h2]` title from `workshop/changelog/<X.Y.Z>/en.bbcode` into `changenote`. Remove the BBCode tags. Full localized notes follow in the Workshop UI.

  ```text
  "workshopitem"
  {
      "appid"           "3020510"
      "publishedfileid" "3855394991"
      "contentfolder"   "C:\\Users\\<User>\\Downloads\\heroes-have-souls-<X.Y.Z>"
      "changenote"      "<X.Y.Z> — <Short Title>"
  }
  ```

- [ ] Confirm the item ID, staging folder and upload approval. Run SteamCMD with the publishing account and verify the success message for the expected item before continuing.

  ```powershell
  $version = Read-Host 'Workshop version without v'
  $account = Read-Host 'Steam account name'
  $vdf = Join-Path $env:USERPROFILE "Downloads\heroes-have-souls-$version.vdf"
  steamcmd +login $account +workshop_build_item "$vdf" +quit
  ```
- [ ] Upload updated screenshots from `workshop/images/raw/` (replacing stale ones).
- [ ] Paste updated `workshop/description/*.bbcode` and `workshop/changelog/<X.Y.Z>/*.bbcode` (real newlines, never literal `\n`).
- [ ] After Steam finishes syncing, switch to `game-bridge` and verify the unpacked Steam download against the verified ZIP (`game-bridge/release/README.md`):
  ```powershell
  $package = Read-Host 'Full path to the verified ZIP'
  $tag = "refs/tags/v$version"
  $commit = git rev-parse --verify "$tag^{commit}"
  if ($LASTEXITCODE -ne 0) { throw "Cannot resolve $tag" }
  ./release/Test-Workshop.ps1 -Package $package -SourceRef $tag -SourceCommit $commit `
    -SteamContentDirectory "C:\Program Files (x86)\Steam\steamapps\workshop\content\3020510\3855394991"
  ```
- [ ] After verification succeeds, remove the temporary VDF and staging folder created for this upload. Keep the verified ZIP.
- [ ] Update the milestone description with component tags, verified package, feature map PR, Workshop verification result and any limits. Route changed guidance to the owning document.
- [ ] Confirm all in-scope issues are resolved, required approvals are recorded and every exit criterion is met. Close the GitHub milestone. If verification fails, leave it open and link the issue tracking the gap.
