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

## Champion head icons

| Source | URL | Licence / terms | Used for |
| --- | --- | --- | --- |
| Chinese Wild Rift hero list (Tencent Games CDN) | <https://game.gtimg.cn/images/lgamem/act/lrlib/js/heroList/hero_list.js> | Riot Games / Tencent game assets. The owner approved their use for this free, non-commercial fan project on 2026-12-05. No standalone licence grant was found. | `avatar` head icons for every `is_wr` champion, converted to 128 px WebP. |

The pipeline downloads each icon during the build, crops it square, converts it
to WebP, and writes `champions/{slug}.webp` into the snapshot. The app never
hotlinks the CDN at runtime. The images are not hand-edited and can be removed
without changing the UI (the portrait loader falls back to a person icon).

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
- Champion head icons are generated from the Tencent Wild Rift hero list above
  and stored as 128 px WebP under `champions/`. No other Riot images, splash
  art, item icons, or rune icons are stored in this repository. Image fields are
  relative paths resolved by the app's portrait loader.
- The snapshot is generated only by `data-pipeline`; the Android app never calls
  these upstream URLs at runtime.
