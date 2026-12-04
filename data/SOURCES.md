# Data sources and attribution

All data in this repository is community-curated and unverified. Riot Games does
not endorse or sponsor RiftSense. Riot Games' names, characters, and game assets
remain the property of Riot Games.

Access date for every source below: **2026-12-04** (UTC).

## Champion identities

| Source | URL | Licence / terms | Used for |
| --- | --- | --- | --- |
| `ry2x/WildRift-Merged-Champion-Data` (`data_en_US.json`) | <https://ry2x.github.io/WildRift-Merged-Champion-Data/data_en_US.json> | MIT declared by the project README and `package.json`; no standalone `LICENSE` file was present at the access date. Copyright ry2x and contributors. | Wild Rift champion IDs, English names, classes, lanes, `is_wr`, and hero IDs. Only the 143 rows with `is_wr: true` are emitted. |
| Riot Data Dragon `ar_AE/champion.json`, version 16.23.1 | <https://ddragon.leagueoflegends.com/cdn/16.23.1/data/ar_AE/champion.json> | Riot Games game data; used under Riot's legal Jibber Jabber / fan-project terms. | Arabic champion display names. Missing names are supplied by `data-pipeline/seed/ar_names.json` (currently none are missing). |

The upstream project merges Riot Data Dragon with the Chinese Wild Rift champion
API. Its README marks the project MIT; the pipeline records this attribution and
does not copy champion artwork.

## Items, runes, and summoner spells

The seed catalogue uses current Wild Rift item, rune, and summoner-spell names.
English labels are the in-game names. Arabic labels use Riot's Arabic Data Dragon
localisations where the item/rune/spell exists in both games; Wild Rift-only
entries were transliterated from the official English name and are explicitly
unverified seed data.

| Source | URL | Used for |
| --- | --- | --- |
| Wild Rift Patch 7.2 notes (Riot, 2026-07-08) | <https://wildrift.leagueoflegends.com/en-us/news/game-updates/wild-rift-patch-notes-7-2/> | Item system changes, new/removed items, rune rebalance, current item and rune names. |
| Wild Rift Patch 7.3g notes (Riot, 2026-11-25) | <https://wildrift.leagueoflegends.com/en-us/news/game-updates/wild-rift-patch-notes-7-3g/> | Current patch context, champion/item/rune balance, and snapshot patch label. |
| Patch 7.2 Enchantment System Rework (Riot, 2026-07-03) | <https://wildrift.leagueoflegends.com/en-us/news/game-updates/patch-7-2-enchantment-system-rework/> | Removal of boot enchantments and the standalone active-item system used by the seed builds. |
| Riot Data Dragon `en_US/item.json`, version 16.23.1 | <https://ddragon.leagueoflegends.com/cdn/16.23.1/data/en_US/item.json> | Canonical English item names for shared items. |
| Riot Data Dragon `ar_AE/item.json`, version 16.23.1 | <https://ddragon.leagueoflegends.com/cdn/16.23.1/data/ar_AE/item.json> | Arabic item labels for shared items. |
| Riot Data Dragon `en_US/runesReforged.json`, version 16.23.1 | <https://ddragon.leagueoflegends.com/cdn/16.23.1/data/en_US/runesReforged.json> | Cross-check of shared rune English names. |
| Riot Data Dragon `ar_AE/runesReforged.json`, version 16.23.1 | <https://ddragon.leagueoflegends.com/cdn/16.23.1/data/ar_AE/runesReforged.json> | Arabic rune labels for shared runes. |
| Riot Data Dragon `ar_AE/summoner.json`, version 16.23.1 | <https://ddragon.leagueoflegends.com/cdn/16.23.1/data/ar_AE/summoner.json> | Arabic summoner-spell labels. |

## Snapshot policy

- Patch label: `7.3g`.
- Snapshot `generatedAt`: `2026-12-04T00:00:00Z` for the bundled build.
- Every seeded champion, item, rune, spell, and build is `verified: false` and
  `source: "seed"`. Matchup and tier files follow the Android contract, which
  does not carry per-record verification fields; their seed inputs in
  `data-pipeline/seed/` are marked unverified.
- No Riot images, icons, or other binaries are stored in this repository. Image
  fields are relative paths that may be filled by a separately published data
  payload later.
- The snapshot is generated only by `data-pipeline`; the Android app never calls
  these upstream URLs at runtime.
