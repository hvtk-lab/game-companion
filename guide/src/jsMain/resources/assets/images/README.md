# Guide screenshots

## Deprecated files

These screenshots are from `v1.0.0` / `v1.1.0` and are kept temporarily until replacements are captured:

- `02-journal-conflict.png` (used by `visits`)
- `03-journal-battle.png` (used by `battle`)

## Current naming & grouping

`Content.kt` accepts `images/[A-Za-z0-9_-]+\.png`, so the current `NN-Group<Group>_<Shot>.png` filenames work without renaming.

Optional future grouping ideas (if you want easier browsing and sorting):

- **Subfolders** (cleanest for Git diffs and browsing): `journal/campaign.png`, `proposals/marriage.png`, `milestones/sworn.png`, `rivals/prompt.png`, `npc/spouse.png`
- **Flat kebab-case with group prefix** (matches original convention): `journal-01-campaign.png`, `proposal-06-marriage.png`, `milestone-07-spouse.png`, `rival-10-crush.png`, `npc-14-spouse.png`
