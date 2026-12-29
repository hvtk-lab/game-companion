# Steam Workshop Changelog Standard

Unified format, style, and length rules for player-facing changelogs under `workshop/changelog/<X.Y.Z>/`.

Technical PR lists and internal refactors belong on the GitHub Release (`game-bridge/releases`), which every Steam changelog links to at the bottom.

---

## 1. Canonical Template (Steam BBCode)

Always use the same four optional sections in this order (**omit any empty section**). Use bold lead-ins (`[*][b]Topic:[/b]`) under **New** and **Changed** instead of inventing ad-hoc headings per release.

```bbcode
[h2]X.Y.Z — Short Theme Title (3–6 words)[/h2]

[b]New[/b]
[list]
[*][b]Topic:[/b] One or two plain sentences on what the player gets.
[/list]

[b]Changed[/b]
[list]
[*][b]Topic:[/b] Player-visible behavior, UI, or settings change.
[/list]

[b]Fixed[/b]
[list]
[*]Clear fix described by the bug the player experienced.
[/list]

[b]Saves & Notes[/b]
[list]
[*]Breaking changes, save/DB migrations, or upgrade notes between versions.
[/list]

[url=https://github.com/hvtk-lab/game-bridge/releases/tag/vX.Y.Z]Full technical release notes[/url]
```

---

## 2. Length & Density Budgets (`en.bbcode`)

| Metric | Patch / Minor (`X.Y.Z`) | Major Milestone |
| --- | --- | --- |
| **Max total lines** | ≤ 25 lines | ≤ 35 lines |
| **Bullets** | 4–8 bullets | 8–14 bullets |
| **Max total characters** | ≤ 1,500 chars | ≤ 2,500 chars |
| **Max per bullet** | ≤ 180 chars (1–2 sentences) | ≤ 180 chars (1–2 sentences) |

*Why ≤ 2,500 chars in English:* Vietnamese and Japanese translations typically expand by 20–30%, keeping all 6 locales comfortably scannable in Steam's Change Notes tab and well under Steam's 8,000-character cap.

---

## 3. Content Rules

1. **Player-facing only (litmus test):**
   - **Include** only changes a player directly **sees, clicks, configures, or feels in-game** (new features, UI/hotkey/setting changes, gameplay or install/compatibility fixes, save/upgrade impacts, or noticeable startup/resource improvements).
   - **Omit** (keep on the GitHub technical release notes only) changes that only affect **log output, diagnostic details, internal guards with no visible symptom, refactors, tests, or CI**—even if they help troubleshoot bug reports.
2. **No implementation jargon:** Never include DLL names, DTO/class names, PR numbers, or internal flags. Describe what the player sees in-game.
3. **Group small related changes:** Combine multiple minor F10 toggles or UI tweaks into one concise bullet rather than one bullet per checkbox.
4. **Never list superseded work:** Reverted experiments or intermediate beta iterations do not appear in player notes.
5. **Single source of truth (English first):**
   - Draft and approve `workshop/changelog/<X.Y.Z>/en.bbcode` first.
   - Then translate to `vi`, `zh-Hans`, `zh-Hant`, `ja`, and `ko` preserving exact BBCode tags, real newlines (never literal `\n`), bullet count, and footer URL.
6. **Separate ongoing known issues:** Keep ongoing limitations in `workshop/known-issues.md` and `workshop/description/*.bbcode`. Reserve changelog **Saves & Notes** strictly for breaking changes, save migrations, and version-to-version upgrade notes.
7. Follow [versioning](https://github.com/hvtk-lab/.github/blob/main/VERSIONING.md) for headings and tag URLs. Use the [runbook](RELEASE_RUNBOOK.md) for publication order.

## 4. Quick Local Verification

```powershell
$version = Read-Host 'Workshop version without v'
$file = Join-Path 'workshop/changelog' "$version/en.bbcode"
$raw = Get-Content -LiteralPath $file -Raw
$lines = Get-Content -LiteralPath $file
$bullets = $lines | Where-Object { $_.StartsWith('[*]') }
$maxBullet = ($bullets | ForEach-Object { $_.Length } | Measure-Object -Maximum).Maximum
[pscustomobject]@{
    Lines = $lines.Count
    Bullets = $bullets.Count
    Chars = $raw.Length
    MaxBulletChars = $maxBullet
}
```
