# Known Issues & Current Limitations (SSOT)

*Single source of truth for player-facing notices synced into `workshop/description/*.bbcode`, `workshop/changelog/*`, and the web Player Guide (`guide/`).*

---

## Active Limitations

### 1. Starting a new game with the exact same Officer + Scenario
- **Behavior:** Campaigns are currently keyed by `(playerId, scenarioId, playerName, birthYear)`. Different scenarios or different player officers are completely isolated, **but** starting a fresh playthrough with the **exact same officer and scenario** shares the same campaign key and triggers `session_rewind` back to Day 1 of that scenario.
- **Impact:** Journal history from the older playthrough is soft-reverted (hidden) if you later reload an older save from that same officer + scenario. Native bonds already written into your game save (`Spouse`, `Beloved`, `Sworn Bond`, etc.) remain intact and are re-read from the save.
- **Workaround:** Avoid starting a fresh test run with the exact same officer + scenario while an active campaign is in progress (or back up the mod's local database first).
- **Technical reference:** `hero-ai-contract/docs/engineering/technical-designs/0001-campaign-isolation-and-rewind.md` (`branchId` separation planned for a follow-up milestone).

### 2. F10 (`TKManager`) "Reset all" button
- **Behavior:** Clicking **Reset all** inside the F10 Mod Manager (`TKManager`) does not reset settings.
- **Cause:** Upstream bug in `TKManager` (`PageMod` calls `Window.Open`, which invokes `CloseAll()` and clears `confirmReset` before re-opening).
- **Workaround:** Use the per-entry **Default** button on individual settings — every individual **Default** button works normally.

### 3. Native Profile shows `Lover` for unmarried NPC–NPC couples
- **Behavior:** On the base game's native `Profile → Connections` screen, unmarried NPC–NPC romantic couples always appear with the label **`Lover`**.
- **Cause:** The base game only tracks a detailed progression `stage` (`Girlfriend` vs `Lover`) for `Player ↔ NPC` pairs; `NPC ↔ NPC` pairs share a single romance dictionary with no stage field.
- **Clarification:** Inside the mod's **Social Journal (`Alt+U`)**, unmarried NPC–NPC courtship is accurately unified as **`Beloved`**, while **`Lover`** is reserved for married affairs.

### 4. Base game `Profile → Connections` omits ordinary friendships for the Player
- **Behavior:** On the Player's own native `Profile → Connections` panel, only special bonds (`Spouse`, `Beloved`, `Sworn Bond`, family) and explicit negative/hostile entries appear — ordinary friendships (`Acquainted`, `Friend`, `Good Friend`, `Best Friend`, `Confidant`) do not show there.
- **Cause:** Base-game design (`Player ↔ NPC` ordinary friendship lives in the four progression counters + stage rather than the `RelationLevels` dictionary used by `NPC ↔ NPC` pairs). The mod intentionally does not inject ordinary player friendships into that dictionary to avoid corrupting native scores or duplicating cards.
- **Where to view:** Use the base game's **Officer List** or the mod's **Social Journal (`Alt+U`)** (the Player is pinned at the top of the officer list with full click-to-jump support).

### 5. NPC–NPC Sworn Brotherhood passive/skill settlement
- **Behavior:** Mod-formed `NPC ↔ NPC` Sworn Brotherhood writes the native sworn bond and persists across save/reload, but does not yet trigger the base game's passive/skill settlement effects.
- **Status:** Tracked for a follow-up milestone.

### 6. Officers on the march can appear in social visits
- **Behavior:** Officers currently marching on the world map can still be selected for same-province social visits.
- **Status:** Known minor simulation limitation.

### 7. Extended family, same-clan & in-save kinship edge cases
- **Behavior:** Direct blood ties listed in the base game's officer table (`Hero.json`) are blocked from Sworn Brotherhood and Romance. However, **extended family** (grandparents, uncles/aunts, cousins, step-parents), **same-clan relatives** without direct parent/child links (e.g., Cao Cao & Cao Ren in `GentryInfo.json`), and **in-save generated children or custom officers** (absent from static `Hero.json`) can currently still form sworn bonds, romance, or trigger Love Rival prompts.
- **Impact:** Rare immersion-breaking bonds or romantic prompts involving relatives/clanmates (e.g., a Love Rival prompt over a player's own family member).
- **Status:** Top priority fix for the upcoming **relationship graph** update — expanding kinship, clan, and household (heads & retainers) coverage plus automatic reconciliation for existing saves.

---

## Resolved / Historical Notes (Reference Only)
- **Duplicate `Good Friend` + `Lover`/`Sworn` cards on NPC Profiles:** Fixed by clearing stale `RelationLevels` entries on apply and during save-load sweep (`game-bridge#91`).
- **Marking family or special-relation partners as Crush:** Blocked in both UI (replaced with a role badge) and server (`setCrush` guard + automatic `player_crush_reconcile` sweep; `hero-ai-server#57`, `game-bridge#95`).
