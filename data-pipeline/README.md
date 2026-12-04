# RiftSense data pipeline

Python 3.12 pipeline that fetches permitted static Wild Rift identities, merges
community seed data, validates it, and publishes a deterministic offline
snapshot with SHA-256 hashes.

The Android app never calls upstream sources. It reads the bundled snapshot
from `android/app/src/main/assets/rift-data/`, where `manifest.json` sits at the
asset root, and can later replace it with a downloaded, hash-verified snapshot.

## Requirements

- Python 3.12+
- `jsonschema` (the only third-party dependency)

```bash
cd data-pipeline
python3 -m pip install -r requirements.txt
```

## Commands

Build the checked-in snapshot (fixed timestamp, dist plus Android assets):

```bash
cd data-pipeline
python3 -m riftsense_pipeline build \
  --source-url https://ry2x.github.io/WildRift-Merged-Champion-Data/data_en_US.json \
  --ar-url https://ddragon.leagueoflegends.com/cdn/16.23.1/data/ar_AE/champion.json \
  --seed-dir seed \
  --output dist \
  --patch 7.3g \
  --generated-at 2026-12-04T17:30:00Z \
  --assets-dir ../android/app/src/main/assets/rift-data
```

The command writes `dist/v1/7.3g/`, mirrors the manifest to
`dist/v1/latest/manifest.json` for incremental app sync, and replaces the asset
directory with the same bytes. `--assets-dir` points at `rift-data/`, not at a
versioned child: `SnapshotStore.loadBundled(context, "rift-data")` opens
`rift-data/manifest.json`.

Validate an existing snapshot:

```bash
python3 -m riftsense_pipeline validate --data-dir dist/v1/7.3g
```

Run the tests:

```bash
python3 -m unittest discover -s tests -v
```

Other build options:

- `--output DIR` defaults to `dist`; the published path is `DIR/v1/{patch}/`.
- `--patch` defaults to `7.3g`.
- `--generated-at` accepts `YYYY-MM-DDTHH:MM:SSZ`; without it the pipeline uses
  `SOURCE_DATE_EPOCH`, then the current UTC time.
- `--source-url` and `--ar-url` also accept local paths or `file://` URLs.
- `--schemas DIR` overrides the schema directory.

## Snapshot layout

```text
v1/7.3g/
  manifest.json
  champions.json
  items.json
  runes.json
  spells.json
  ar_names.json
  engine_config.json
  build_rules.json
  builds/{championId}.json
  builds/{championId}-{role}.json   # additional role for multi-role seeds
  matchups/{role}/{championId}.json
  tiers/{role}.json
  stats/{role}.json                 # optional numeric stats, not seeded
```

Manifest:

```json
{
  "schemaVersion": 1,
  "patch": "7.3g",
  "generatedAt": "2026-12-04T17:30:00Z",
  "files": [{ "path": "champions.json", "sha256": "...", "bytes": 123 }]
}
```

Paths are relative to the patch directory. Files are written as deterministic,
sorted, pretty UTF-8 JSON with a trailing newline. Manifest entries are sorted by
path and hash the exact bytes on disk.

### Multi-role builds

Every champion/role pair gets a build. The first role in canonical order
(`baron`, `jungle`, `mid`, `dragon`, `support`) is written to
`builds/{championId}.json`; each additional role uses
`builds/{championId}-{role}.json`. Matchups use role directories, so both roles
coexist without a suffix.

### Enchant field (removed in 7.2)

Riot removed boot enchantments in Patch 7.2 and replaced them with standalone
active items. Build objects still carry the contract's `items.enchant` string;
seed builds use `""` and place active items in the normal item lists.

## Seed coverage

- 143 Wild Rift champions (`is_wr: true`), all with English names, non-blank
  Arabic names, Wild Rift roles (`baron`, `jungle`, `mid`, `dragon`, `support`),
  classes, search aliases, image paths, `verified: false`, and `source: "seed"`.
- Complete tag objects for all 143 champions.
- 209 champion/role builds and 209 matchup files with five `vs` entries each.
- Five role tier lists; every champion appears exactly once in each role it can
  play.
- The build embeds a coverage gate: a missing tag, build, matchup, or tier entry
  fails the build before publication.

Seed records are preserved by `tools/generate_seed.py`, which fills missing
champion/role coverage deterministically. Run `python3 tools/generate_seed.py
--check` to prove the committed JSON matches the generator. Review notes and
limits are in `seed/REVIEW.md`.

`engine_config.json` carries the F3 weights, smoothing, composition, estimate,
score, and tier thresholds. `build_rules.json` carries the F4 adaptive-build
rules. Both are validated by schema and shipped in the snapshot so they can be
tuned without an app update.
- 100 items, 52 runes, and 8 summoner spells with English and Arabic labels.
- 10 builds across Ahri (mid), Yasuo (mid), Jinx (dragon), Thresh (support),
  Lee Sin (jungle), Garen (baron), Lux (mid + support), and Amumu
  (jungle + support).
- 10 matchup files with five or more `vs` entries each.
- Five role tier lists containing only the seeded champions.
- All other champions are valid with no build and must render **"No data yet"**.
  This is not full F1 build coverage.

Seed inputs live in `seed/`:

- `items.json`, `runes.json`, `spells.json` — catalogue entries.
- `champion_tags.json` — optional champion tags.
- `champion_roles.json` — role corrections/additions, e.g. Amumu support.
- `ar_names.json` — Arabic name overrides for any Data Dragon gap.
- `builds.json`, `matchups.json`, `tiers.json` — curated seed records.

Every seed record must be `verified: false` and `source: "seed"`. The pipeline
rejects a seed record that claims verification. Matchup and tier output files
follow the Android contract and therefore do not carry per-record verification
fields; their seed inputs do.

## Validation

`build` writes to a temporary sibling directory, writes the manifest, validates
the whole temporary snapshot, checks the previous champion count, and only then
atomically swaps it into place. A failure leaves the previous output untouched.
The same checks are available through `validate`.

Checks include:

- JSON Schema (Draft 2020-12) for champions, items, runes, spells, builds,
  matchups, tiers, Arabic names, optional stats, and the manifest.
- Manifest SHA-256 and byte length for every listed file; missing, extra, or
  unsafe paths fail.
- Duplicate champion, item, rune, spell, build, or matchup IDs.
- Non-blank Arabic name for every champion; `ar_names.json` must agree.
- Every build item/rune/spell reference resolves; no duplicate item in a build.
- Matchups reference real champions, ratings are `-2..2`, and there are at least
  five `vs` entries.
- Tiers reference real champions and do not repeat a champion across tiers.
- Optional stats: champions exist, `wr` is `0.30..0.70`, `pr`/`br` are `0..1`.
- Champion count cannot drop by more than 5% from the previous published
  snapshot at the same patch.
- Every snapshot file has the manifest patch; `generatedAt` is a UTC timestamp.

## Sources and licensing

See [`../data/SOURCES.md`](../data/SOURCES.md) for upstream URLs, access date,
licences, and attribution. Champion identities come from the MIT-declared
`ry2x/WildRift-Merged-Champion-Data` project; Arabic champion names come from
Riot Data Dragon `ar_AE` 16.23.1. Items, runes, and spells are cross-checked
against Riot's official Patch 7.2 and 7.3g notes and Data Dragon localisations.

No Riot images or other binaries are committed. The snapshot contains JSON only.
Riot Games does not endorse or sponsor this project.
