# Contributing data

RiftSense does not scrape fan sites at runtime and has no official Wild Rift stats API. The v1 data set is community-curated and clearly labelled **unverified** unless a reviewer confirms it.

## Where data lives

- `data/` contains the source champion, item, rune, spell, build, matchup, and tier files.
- `data-pipeline/` validates the schema, coverage, references, and hashes, then emits the Android snapshot.
- `android/app/src/main/assets/rift-data/` is the bundled offline snapshot used on first launch.

## Rules

1. Use stable champion and item ids from the existing files. Do not invent ids.
2. Keep every entry internally consistent: items exist, runes exist, skill order uses real abilities, and no build repeats an item.
3. Mark seed or unverified entries with `verified: false` and `source: "seed"` or the real source.
4. When you correct a community entry, set `verified: true` and record the patch and source in `data/SOURCES.md`.
5. Arabic names use standard transliteration; keep English aliases useful for search.
6. Do not copy a third-party guide wholesale. Summarize the reasoning and cite the source.

## Validate before opening a PR

```bash
cd data-pipeline
python3 -m pip install -r requirements.txt
python3 -m unittest discover -s tests -v
python3 -m riftsense_pipeline build --output dist --generated-at 2026-12-04T17:30:00Z
python3 -m riftsense_pipeline validate --data-dir dist/v1/7.3g
```

Replace `7.3g` with the patch produced by the build. A data PR should explain which champions/roles changed, why, and which patch the change targets.

## Licensing

Data contributions are accepted under CC BY-SA 4.0. By opening a data PR you confirm you have the right to share the contribution under that licence.
