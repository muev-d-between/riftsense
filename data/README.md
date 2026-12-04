# Community data

This directory will contain the community-curated champion, item, rune, spell, build, matchup, tier, tip, and Arabic-name data consumed by RiftSense.

P1 ships a validated seed snapshot: 143 Wild Rift champion identities, all with Arabic names. P2 expands it to 209 champion/role builds, five matchups per champion/role, complete tags, and five role tier lists covering every eligible champion.

Seed content is explicitly unverified and community-labelled. It is a plausible starting point, not a live meta source; the review notes and limits live in `data-pipeline/seed/REVIEW.md`. The pipeline and validation rules live in `data-pipeline/`.

P3 also ships `engine_config.json` (scoring/smoothing/composition/estimate/tier weights) and `build_rules.json` (adaptive-build rules) inside the snapshot, so balance changes can ship without an app update.

## Licence

Data in this directory is licensed under [Creative Commons Attribution-ShareAlike 4.0 International](LICENSE) (CC BY-SA 4.0). Contributions are accepted under the same licence.

Riot Games' names, characters, and game assets remain the property of Riot Games and are not licensed by this project.
