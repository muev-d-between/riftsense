# Changelog

All notable user-visible changes are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses semantic versioning.

## [Unreleased]

### Added

- Champion portraits: all 143 Wild Rift champions now ship with bundled 128 px WebP head icons from the Chinese Wild Rift hero API, included in the snapshot manifest and available offline.
- Overlay draft results: the Picks tab now shows the draft estimate bar with ally/enemy split, AP/AD and frontline/engage/CC summaries for both teams, warning badges, and full ally/enemy composition sections below the pick cards.
- Live scan now ignores the match loading screen, maps picks by role labels when the client exposes them, detects a `You` marker, and keeps manual corrections; the debug Capture Test can capture on demand from its notification.
- Overlay Draft tab keeps New game and Live scan visible in landscape by scrolling the slots and pinning the footer.
- Matchup tab now shows three rating/tag-based tips instead of a “No tips yet” placeholder.
- F8 live scan: Settings/overlay toggle, MediaProjection foreground service, on-device content crop/upscale, ML Kit OCR, champion-name parsing, manual-override merge, and pause rules. Frames stay in memory.
- F8 capture spike: a debug-only MediaProjection + bundled ML Kit test screen captured a real 3120×1440 Wild Rift frame on the API 37 emulator and recognized game-rendered text in 159 ms. That frame was the match loading screen; the owner still needs to verify champion-select slot/name/ban accuracy on a real pick phase.
- P7 signed GitHub Releases: tag-driven workflow builds an R8-minified APK, verifies the signature, writes SHA-256, and publishes release notes. Version name/code are tag- and run-derived.
- P7 in-app update check: at most once per day, reads GitHub Releases, skips prereleases for stable builds, and shows a dismissible Home banner with release notes and a manual download link.
- P7 release documentation: Arabic README, contributing and data-contribution guides, code of conduct, issue templates, pull-request template, owner signing steps, and release checklist.
- P6 settings: System / English / Arabic app language, main role, champion pool, overlay bubble size (48–72 dp) and opacity (40–100%), automatic / Wi-Fi-only / manual data refresh, About with the Riot fan-project notice, privacy policy link, and reset-all-data confirmation.
- P6 local crash reporting: app-private crash log, copy to clipboard, and a pre-filled GitHub issue with app version, Android version, device, and stack trace. No third-party crash SDK.
- P6 privacy policy covering data downloads, optional GitHub reports, local storage, and crash-log contents.
- P6 sync policy: WorkManager constraints follow the refresh setting; manual mode cancels automatic sync; the overlay reads bubble size/opacity and role/pool defaults from settings.
- P6 accessibility: TalkBack labels for portraits, sliders, ban slots, and pool checkboxes; 130% in-app and overlay text; 200% in-app scrolling; settings goldens in English, Arabic, 130%, and 200%.
- P6 performance and release documentation with the spec budgets, measurement method, and v1.0.0 checklist.
- P1 Python data pipeline with JSON Schema validation, manifest SHA-256 generation, atomic publishing, and a weekly GitHub Pages workflow.
- Bundled offline snapshot for 143 Wild Rift champions with Arabic names, items/runes/spells, full champion/role builds, matchups, and role tier lists.
- P2 champion database: English/Arabic/alias search, role and class filters, tier badges, and responsive list rows.
- P2 champion detail: per-role builds, runes, boots/enchant, situational items, skill order, summoner spells, best/worst matchups, and unverified labelling.
- P2 tier list: complete S+→D sections for all five roles with patch/update footer.
- P2 seed expansion: 209 champion/role builds, 209 five-entry matchup files, complete tags for all 143 champions, and a pipeline coverage gate plus deterministic seed generator.
- P3 pure Kotlin draft engine: smoothed win rates, curated/numeric blend, candidate scoring with per-component breakdowns, lane/team/synergy/comp-fit/pool signals, top-5 recommendations, counters, team reports, clamped draft estimate, localized reasons, and percentile tiers.
- P3 adaptive builds: schema-backed `build_rules.json` covering heavy AP/AD, healing, tanks, crit carries, and crowd control, with item replacement/addition reasons.
- P3 snapshot config: `engine_config.json` and `build_rules.json` ship in the snapshot and are validated by the pipeline.
- P4 in-app draft analyzer: five ally/enemy role slots, ten bans, role picker, live engine results, top-5 cards with expandable breakdowns, counters, composition reports, estimate bar, and adaptive-build card.
- P4 champion picker: one-tap slot fill, English/Arabic search, role chips, pool stars, and clear/remove actions.
- P4 navigation: Draft tab and home quick action; `ChampionCatalog` moved to `:core:model` for reuse.
- P5 foreground overlay service with persistent notification (Hide bubble / Stop), draggable snapping 56dp bubble, drag-to-close target, and two-window panel.
- P5 compact overlay panel: Draft / Picks / Build / Matchup tabs, role slots, bans, inline picker, estimate, recommendations, compositions, and adaptive build.
- P5 start paths: home Start overlay / Launch Wild Rift, Quick Settings tile, and three-step setup with overlay/notification permissions, manufacturer help, language settings, and Test overlay.
- P5 fake-game harness with landscape animation, FPS counter, and four touch counters.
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

### Fixed

- P6 hotfix: the floating bubble no longer swallows its own Compose gestures. Taps open the panel again and drags move, snap, and close the bubble.
- P6 hotfix: **Launch Wild Rift** declares Android package visibility for Wild Rift and resolves the installed game before falling back to the store.

### Verification

- `cd android && ./gradlew --no-daemon clean lint testDebugUnitTest verifyRoborazziDebug :core:engine:jacocoTestCoverageVerification assembleDebug` passes.
- P6 adds settings, crash-reporter, and accessibility tests plus four Settings goldens. The final P6 count is recorded in `progress.md`; Android CI run `47424596244` passes on `414d312`.
- P7 adds update-checker, state-store, banner, and release-config tests. The P7 gate was 227 tests and 36 goldens; the v1 expansion gate is 243 tests and 40 goldens; the signed R8 release builds at 3.1 MB, verifies with `apksigner`, and measures 37.7–43.6 MB PSS for the overlay process (under the 60 MB target).
- App and fake-game debug APKs are produced.
- 24 pipeline tests pass, including coverage, latest-manifest, hash, schema, reference, generator-drift, and failed-publish safety checks.
- 100 Android unit/screenshot tests pass, including 30 visual goldens (14 design catalog + 6 P2 + 5 P4 + 5 P5 overlay screens); 96 engine tests pass with 94.6% line coverage (33 golden scenarios plus the shared draft-board suite); 6 overlay geometry tests pass. Lint is clean.
- P5 CI on `c7248f6`: Android run `47417037370` passes in 3m48s. Data stays at the P3 green snapshot.
- P4 CI on `d583f35`: Android run `47406999944` passes in 2m22s. Data stays at the P3 green snapshot (430 files).
- P3 CI on `3f42627`: Android run `47400816538` passes in 2m16s; Data run `47400816764` passes and publishes 430 files. The live latest manifest includes `engine_config.json` and 10 `build_rules.json` rules.
- P2 CI on `e6c5be9`: Android run `47391544671` passes in 2m34s; Data run `47391544787` passes and publishes 428 files / 209 builds. The live latest manifest is `7.3g` with generatedAt `2026-12-04T17:51:55Z`.
- Final P1 patch-update CI on `544c390`: Android run `47370630653` and Data run `47370630674` pass; the Data workflow published `gh-pages` with `7.3g` and removed the stale `7.2d` snapshot.
- Public GitHub Pages hosting is live at `https://muev-d-between.github.io/riftsense/v1/`; all 428 P2 snapshot files were published, and an Android 17 device synced and activated manifest hash `c9ccbc0b9613`.
- The P0, P1, and P2 APKs were installed on an Android 17 (API 37) device. Screenshots are in `docs/screenshots/p0/`, `docs/screenshots/p0_5/`, `docs/screenshots/p1/`, and `docs/screenshots/p2/`.
