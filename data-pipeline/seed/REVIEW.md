# Seed data review — patch 7.3g

The P2 seed set is complete but deliberately **community / unverified**. It is
not presented as a live meta snapshot.

## What is covered

- 143 champions, each with the full tag object used by the draft engine.
- 209 champion/role builds, so every role shown in the champion detail picker
  has a build.
- 209 matchup files with five `vs` entries each.
- Five role tier lists; every champion appears exactly once in every role it
  can play.

## How it was produced

- The ten hand-curated builds that existed before P2 are preserved unchanged.
- New builds use a reviewed role archetype plus one champion-identifying item
  (for example Ahri → Luden's Echo, Garen → Black Cleaver). No build-guide site
  was scraped; the public sites checked during research forbid copying or
  scraping their content.
- Tags combine class/role defaults with explicit overrides for heavy-CC and
  healing champions.
- Tiers use a small curated top/bottom list per role; the remaining champions
  default to B. This is intentionally conservative seeding, not measured data.
- Matchups use a deterministic class-advantage matrix within the same role.
  They are seed content and do not claim real win rates.

## Checks that run in CI

- Every build item, rune, and spell id resolves.
- No duplicate item in a build; exactly two different summoner spells.
- Every champion/role has a build, a five-entry matchup file, and one tier slot.
- Every champion has the complete tag object.
- The generator is deterministic (`python3 tools/generate_seed.py --check`).

## Known limits

- Builds are plausible role templates, not champion-by-champion optimal builds.
- Matchups have no notes and no sample sizes.
- Tier placement is a seed opinion; replace it with verified community data
  before treating it as a competitive tier list.
- Numeric win/pick/ban rates remain disabled in v1.

Regenerate or verify:

```bash
cd data-pipeline
python3 tools/generate_seed.py
python3 tools/generate_seed.py --check
python3 -m unittest discover -s tests -v
```
