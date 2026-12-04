# Changelog

All notable user-visible changes are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses semantic versioning.

## [Unreleased]

### Added

- P1 Python data pipeline with JSON Schema validation, manifest SHA-256 generation, atomic publishing, and a weekly GitHub Pages workflow.
- Bundled offline snapshot for 143 Wild Rift champions with Arabic names, items/runes/spells, 10 seeded builds for eight champions, matchups, and role tier lists.
- Android data layer with Ktor sync, manifest/file hash verification, atomic snapshot install, startup/daily WorkManager sync, and a localized patch/champion-count status.
- P0.5 Material 3 design system: IBM Plex Sans/Arabic typography, full color and shape tokens, spacing, extended semantic colors, Material Symbols Rounded icons, shared actions/cards/chips/badges/scores/inputs/navigation/feedback components, and overlay panel tokens.
- Debug-only bilingual Design Catalog with live English/Arabic, RTL, 100%/130% scale controls, six catalog sections, and an overlay specimen.
- 14 committed Roborazzi goldens covering compact/large phone widths, Arabic RTL, 130% text, and landscape overlay layouts.

- P0 repository and Android module skeleton.
- Private GitHub repository `muev-d-between/riftsense` with a passing Android CI run.
- English and Arabic localization foundation with RTL support and per-app language configuration.
- Dark Material 3 application shell with an original adaptive/monochrome app icon.
- Configuration contract for the GitHub repository, application ID, issue tracker, and future data host.
- Android CI workflow and owner setup documentation.

### Verification

- `cd android && ./gradlew --no-daemon clean lint testDebugUnitTest verifyRoborazziDebug assembleDebug` passes.
- App and fake-game debug APKs are produced.
- 20 pipeline tests pass, including latest-manifest, hash, schema, reference, and failed-publish safety checks.
- 57 Android unit/screenshot tests pass, including 14 visual goldens. Lint is clean.
- Final patch-update CI on `544c390`: Android run `47370630653` and Data run `47370630674` pass; the Data workflow published `gh-pages` with `7.3g` and removed the stale `7.2d` snapshot.
- Public GitHub Pages hosting is live at `https://muev-d-between.github.io/riftsense/v1/`; all 30 snapshot files verified by SHA-256, and a device downloaded and activated the live snapshot.
- The P0 and P1 APKs were installed on an Android 17 (API 37) device. Screenshots are in `docs/screenshots/p0/`, `docs/screenshots/p0_5/`, and `docs/screenshots/p1/`.
