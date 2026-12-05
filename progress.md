# RiftSense progress

## Morning session — 2026-12-05

**Resume read:** `progress.md` and the night-session notes. The release train is at beta `v0.9.0-rc.2`; the remaining owner gate is the P5/F8 real-device matrix before `v1.0.0`.

**F8 OCR root cause and fix:** the real capture was a **676×1440 portrait strip inside a 3120×1440 frame**. The owner confirmed the ten-name frame was the **match loading screen**, not champion select; the gate fix below makes that distinction explicit. Full-frame OCR read only `1!`. The debug and production analyzers now detect the non-black content bounds, crop the strip, scale it to at least 1200 px wide, and run ML Kit. Re-analysing the same saved frame read all ten names in 179 ms: Nasus, Graves, Brand, Miss Fortune, Sona, Kennen, Dr. Mundo, Lissandra, Caitlyn, Blitzcrank.

**Production F8:** `:feature:overlay` now has `LiveScanService` (mediaProjection foreground service, ~1 fps), `LiveScanAnalyzer`, `parseLiveScan` (EN/aliases, column split, OCR-order fallback), `mergeLiveScan` (empty slots only, manual wins, no duplicates), a translucent consent activity, Settings toggle, and an overlay Draft-tab toggle. Frames stay on-device. Ban portraits remain manual.

**Live scan correction:** live scan now rejects the match loading screen via OCR anchors (role labels, ban/pick labels, or a clock) and never fills from loading-screen text. The parser maps champions by role labels when present, detects a `You` marker to set the player's role, falls back to column order, and keeps manual picks. The debug Capture Test now has a **Capture now** notification action with a two-minute fallback so the owner can capture the real pick phase, not loading.

**Overlay and matchup fixes:** the Draft tab scrolls its slots/bans while pinning New game and Live scan, so both are visible in landscape. The Matchup tab now always shows three generated tips from the matchup rating and enemy tags (CC, healing, damage type, vision/power spike) instead of the old “No tips yet” placeholder.

**Morning CI passed:** Android run [47494661377](https://github.com/muev-d-between/riftsense/actions/runs/47494661377) passed on `6e97cff` after the crop/parser refactor.

**Morning gate passed:** 235 tests (81 app, 24 core data, 21 design system, 96 engine, 13 overlay parser/merge/geometry), 37 Roborazzi goldens, 30 pipeline tests, lint 0 errors and 0 warnings, debug APK built. A signed R8 release with bundled ML Kit builds at 45 MB and verifies with the real release certificate.

**Live-scan fix gate passed:** after the gate-marker hardening, a clean `lint testDebugUnitTest verifyRoborazziDebug :core:engine:jacocoTestCoverageVerification assembleDebug` passed with **243 tests** (86 app, 24 core data, 21 design system, 96 engine, 16 overlay), **40 Roborazzi goldens**, lint 0, and a 61 MB debug APK.

**rc.3 published:** commit `974e165` passed Android CI run [47508993819](https://github.com/muev-d-between/riftsense/actions/runs/47508993819). Tag `v0.9.0-rc.3` triggered Release run [47509235477](https://github.com/muev-d-between/riftsense/actions/runs/47509235477), which passed in 3m28s. The prerelease contains `RiftSense-v0.9.0-rc.3.apk` (46,719,289 bytes, versionCode 3) and its checksum; `sha256sum -c` passes and the APK verifies with the real certificate `DE:70:41:…:18:49`.

**Next:** owner runs `docs/DEVICE_TEST_CHECKLIST.md` and the F8 live scan on the real device matrix, then pushes `v1.0.0`. Do not start P9/P8 work before that.

## Night session — 2026-12-04

**P0.5 Task 1 complete:** bundled IBM Plex Sans/Arabic fonts, 22 Material Symbols Rounded vectors, full type scale, spacing, shape, extended-color tokens, and theme locals. `TokenTest` + `TypographyTest` pass.

**P0.5 Task 2 complete:** shared actions, cards, section headers, badges, chips, score bars, portraits, and team slots. `CoreComponentsTest` 7/7 passes.

**P0.5 Task 3 complete:** search, segmented selector, switch/radio rows, tabs, responsive navigation suite, skeleton, empty/error/offline states, data footer, and snackbar. `InputsNavigationTest` 9/9 passes.

**P0.5 Task 4 complete:** debug-only Design Catalog with six sections, English/Arabic switching, RTL, 100%/130% scale, overlay panel specimen, and debug resources. `DesignCatalogTest` 4/4 passes.

**P0.5 Task 5 complete:** 14 Roborazzi goldens recorded and visually reviewed; tabs, wrapping, 130% text, RTL progress, and overlay layout defects fixed. Final local gate: `clean lint testDebugUnitTest verifyRoborazziDebug assembleDebug` → BUILD SUCCESSFUL, 46 tests, 0 lint issues, 14 goldens.

**Phase gate passed:** code at `c9ca630` is pushed to `main`; GitHub Actions run `47229534394` passed in 2m50s. Catalog goldens are committed in `android/app/src/test/screenshots/`, review copies in `docs/screenshots/p0_5/`, and a live debug-catalog capture is `docs/screenshots/p0_5/catalog_device.png`.

**Next:** Stop here until the 07:00 Cairo window. Then start **P1 — Data pipeline** only if the owner confirms the P0.5 screenshots are acceptable. Do not start P1 before 07:00.

**P1 pipeline/seed complete:** Python 3.12 pipeline with JSON Schemas, atomic publishing, manifest SHA-256, `v1/latest/manifest.json`, 20 pipeline tests passing. Seed snapshot: **patch 7.3g** (current official patch, 2026-11-25), 143 champions, Arabic names, 10 builds for 8 champions, 10 matchups, 5 role tiers; bundled in `android/app/src/main/assets/rift-data/`.

**P1 Android data complete:** Ktor sync, hash/size verification, atomic snapshot install, bundled offline load, startup + 24h WorkManager sync, localized patch/champion count. `core:data` 10 tests and app status tests pass.

**P1 phase gate passed:** local gate: 20 pipeline tests + snapshot validation, 57 Android tests (including 14 Roborazzi goldens), lint 0, debug APKs built. Patch label corrected from outdated 7.2d to current **7.3g** (official notes dated 2026-11-25); assets, `latest` manifest, debug strings, tests, and goldens rebuilt. Final CI on `544c390`: Android run [47370630653](https://github.com/muev-d-between/riftsense/actions/runs/47370630653) passed in 3m4s; Data run [47370630674](https://github.com/muev-d-between/riftsense/actions/runs/47370630674) passed and published `gh-pages`. The Data workflow now derives the patch from `dist/v1/latest/manifest.json` instead of hardcoding it. `gh-pages` serves `v1/latest/manifest.json` with patch `7.3g` and 30 hashed files. Offline Android 17 screenshot: `docs/screenshots/p1/offline-data-status.png` (shows 7.3g).

**Hosting resolved:** the owner chose to make the repository public (matching the spec's open-source distribution). Repository visibility is now public, GitHub Pages is enabled from `gh-pages` root, and the live base URL is `https://muev-d-between.github.io/riftsense/v1/`. The live manifest is patch `7.3g` with 30 files; all 30 files were downloaded from Pages and matched their manifest SHA-256 and byte lengths.

**Live device sync proven:** after clearing app data, the Android 17 device downloaded the Pages snapshot into `files/rift-data/snapshots/7.3g-8e986006c047/`, and `active.txt` points at it. The device manifest SHA-256 is `8e986006c047...`, identical to the live manifest. Screenshot refreshed at `docs/screenshots/p1/offline-data-status.png` showing `Patch 7.3g · 143 champions · Community`.

**P2 data complete:** 209 champion/role builds, 209 five-entry matchup files, complete tags for 143 champions, and five complete role tier lists. Ten P1 builds are preserved; the rest come from deterministic role archetypes plus champion-identifying items. No third-party guide site was scraped. `data-pipeline/seed/REVIEW.md` records the method and limits; all records remain unverified.

**P2 F1/F2 complete:** searchable champion list (English/Arabic/aliases, role and class filters), per-role detail with builds/runes/spells/skill order/matchups, and complete S+→D tier lists. App navigation uses the adaptive NavigationSuite with a saveable back stack. Snapshot selection now prefers a newer bundled snapshot over a stale active download, with a fallback test.

**P2 local gate passed:** 24 pipeline tests + snapshot validation; 80 Android tests; 20 Roborazzi goldens (14 catalog + 6 P2); lint 0; debug APKs built. Device proof on Android 17: `docs/screenshots/p2/device_home.png`, `device_champions.png`, `device_champion_detail.png`, `device_tier_list.png`; the device shows expanded data after an in-place update.

**P2 CI and hosting passed:** Android run [47391544671](https://github.com/muev-d-between/riftsense/actions/runs/47391544671) passed in 2m34s; Data run [47391544787](https://github.com/muev-d-between/riftsense/actions/runs/47391544787) passed and published **428 files / 209 builds**. The live `v1/latest/manifest.json` is patch `7.3g`, generatedAt `2026-12-04T17:51:55Z`. The Android 17 device synced the live snapshot and `active.txt` points to `7.3g-c9ccbc0b9613`; the device manifest SHA-256 exactly matches the live manifest.

**P3 engine complete:** `:core:engine` implements F3 scoring (smoothed WR, curated/numeric blend, lane/team/synergy/comp-fit/pool), top-5 recommendations with breakdowns, counters, team reports, clamped estimate, localized reasons, and percentile tiers. F4 adaptive builds consume schema-backed `build_rules.json` with reasons for heavy AP/AD, healing, tanks, crit, and crowd control.

**P3 config complete:** `engine_config.json` and `build_rules.json` ship in the snapshot (430 files), are schema-validated, and keep old snapshots readable through defaults.

**P3 local gate passed:** 24 pipeline tests + validation; 81 Android unit/screenshot tests + 85 engine tests (33 golden scenarios); engine line coverage **96.63%**; 20 Roborazzi goldens; lint 0; debug APKs built. The coverage gate fails below 90%.

**P3 CI and hosting passed:** Android run [47400816538](https://github.com/muev-d-between/riftsense/actions/runs/47400816538) passed in 2m16s; Data run [47400816764](https://github.com/muev-d-between/riftsense/actions/runs/47400816764) passed and published **430 files**. The live `v1/latest/manifest.json` is patch `7.3g`, generatedAt `2026-12-04T18:44:01Z`; `engine_config.json` and `build_rules.json` (10 rules) are live.

**P4 draft UI complete:** portrait board with five ally/enemy role slots and ten bans, "You" my-role slot, EN/AR searchable picker with role chips and pool stars, live recommendations with expandable breakdowns/reasons, counters, ally/enemy composition reports, clamped estimate, and adaptive-build card with rule reasons. Draft tab and home quick action are wired.

**P4 local gate passed:** 24 pipeline tests + validation; 96 Android unit/screenshot tests (including 25 Roborazzi goldens: 14 catalog + 6 P2 + 5 P4); 86 engine tests at 96.64% line coverage; 10 draft-board tests; lint 0; debug APKs built. Device proof: `docs/screenshots/p4/device_draft_board.png`; filled/results/build proof is in `docs/screenshots/p4/p4_draft_*.png`.

**P4 CI passed:** Android run [47406999944](https://github.com/muev-d-between/riftsense/actions/runs/47406999944) passed in 2m22s (lint, tests, goldens, engine coverage gate, APK). Data is unchanged from the green P3 snapshot: 430 files at `2026-12-04T18:44:01Z`.

**P5 overlay complete:** foreground service with notification actions, draggable/snapping bubble with drag-to-close, two-window panel (Draft/Picks/Build/Matchup), inline picker, QS tile, three-step setup, manufacturer help, and Test overlay. Fake-game harness has animation, FPS, and touch counters. Device proof: bubble over the fake game with touch counters, setup screen; EN/AR panel goldens.

**P5 local gate passed:** 24 pipeline tests + validation; 100 Android unit/screenshot tests (30 goldens: 14 catalog + 6 P2 + 5 P4 + 5 P5); 96 engine tests at 94.6%; 6 overlay geometry tests; lint 0; debug APKs. Device proof: bubble over the fake game with touch counters, setup screen, and EN/AR panel goldens.

**P5 CI passed:** Android run [47417037370](https://github.com/muev-d-between/riftsense/actions/runs/47417037370) passed in 3m48s (lint, 202 tests, 30 goldens, engine coverage gate, APKs). Data is unchanged from the green P3 snapshot.

**P6 settings complete:** `:core:data` has a persisted `AppSettings` model (System/English/Arabic language, main role, champion pool, bubble size 48–72 dp, opacity 40–100%, Auto/Wi-Fi-only/Manual refresh) with round-trip, normalization, reset, and listener tests. The Settings tab covers language chips, role chips, a searchable champion-pool dialog with checkbox semantics, sliders with TalkBack descriptions, refresh mode, refresh-now, local crash log, About with the exact Riot notice, privacy/GitHub links, and reset confirmation. Language changes recreate the activity with the chosen locale on API 26+; reset clears settings, downloaded snapshots, overlay position, crash log, reschedules sync, stops the overlay, and recreates the activity. Draft defaults and the overlay bubble size/opacity read from settings; the overlay listens for live settings changes.

**P6 crash and privacy complete:** `CrashReporter` writes the app version, Android version, device, and stack trace only to app-private storage, copies to the clipboard, and opens a pre-filled GitHub issue. `PRIVACY.md` covers downloads, optional GitHub reports, local storage, and crash-log contents. No analytics, ads, account, Play Services, or game interaction.

**P6 accessibility complete:** TalkBack labels were added for champion portraits in lists, tiers, draft counters, overlay slots, overlay picks, overlay matchups, ban slots, and empty overlay bans. Pool rows use a single toggleable checkbox semantic. Settings sliders expose localized descriptions. The Settings screen wraps role/language/refresh chips instead of clipping at 130%/200%; goldens cover English, Arabic, 130%, and 200% text.

**P6 performance:** cold start is 117–335 ms on the release-style build (145–474 ms debug) on the Android 17 emulator. The overlay process was 75.9 MB PSS in the release-style build (123.5 MB debug) with the activity finished, versus a 79.2 MB app baseline; P7's R8 build later brought it to 43.6 MB, under the 60 MB target. Panel latency is not yet measured. Budgets and results are in `docs/PERFORMANCE.md`.

**P6 local gate passed:** 212 tests (72 app, 17 core data, 21 design system, 96 engine, 6 overlay geometry), 34 Roborazzi goldens (30 previous + 4 P6 settings), engine line coverage 94.6%, lint 0 errors and 0 warnings, debug APK + release-style APK built. Device proof: `docs/screenshots/p6/device_settings.png` and `docs/screenshots/p6/device_settings_ar.png`; goldens in `docs/screenshots/p6/`.

**P6 CI passed:** Android run [47424596244](https://github.com/muev-d-between/riftsense/actions/runs/47424596244) passed on commit `414d312`.

**P6 owner feedback hotfix:** the bubble's Compose `pointerInput` was consuming every touch while the service's `OnTouchListener` received nothing, so the bubble could not be tapped or dragged. Removing the unused Compose gesture layer restored taps and drags; device checks confirm the panel opens and the saved position moves. `Launch Wild Rift` was falling back to the store because Android 11+ package visibility hid `com.riotgames.league.wildrift`; the manifest now declares `<queries>` for the game and the launcher resolves the installed package first. Regression tests: `OverlayBubbleTouchTest` and `GameLauncherTest`. Hotfix gate: 215 tests, 34 goldens, lint 0, debug APK built. Hotfix CI: Android run [47427941059](https://github.com/muev-d-between/riftsense/actions/runs/47427941059) passed on `6da52cf`.

**P7 release configuration complete:** `versionName` comes from `VERSION_NAME` (default `1.0.0`) and `versionCode` from `VERSION_CODE` (default `1`); release tags pass the tag without `v` and the GitHub run number. The release build is R8-minified, resource-shrunk, signed only when all four `RIFTSENSE_*` signing variables are present, and keeps readable stack traces. A local signed R8 release built at 3.1 MB, passed `apksigner verify`, installed on the API 37 emulator, and reports version `1.0.0` (code 42). Cold start is 78–165 ms and overlay PSS is 37.7–43.6 MB, meeting the 60 MB target.

**P7 release workflow complete:** `.github/workflows/release.yml` runs on `v*` tags, fails clearly if any signing secret is missing, decodes the keystore, builds the signed R8 APK, verifies it with `apksigner`, writes `RiftSense-<tag>.apk.sha256`, and publishes a GitHub Release with notes. Tags containing `-` publish as prereleases. `scripts/create-keystore.sh` and `docs/OWNER_SETUP.md` document the one-time keystore and secret steps. The real signing keystore and the four GitHub Actions secrets are now configured; the workflow still needs a beta tag and the stable tag.

**P7 update check complete:** `UpdateChecker` reads the GitHub Releases API, compares SemVer including prerelease ordering, skips prereleases for stable builds and drafts always, and returns notes plus the release URL. `UpdateStateStore` throttles checks to 24 hours, with a clock-rollback guard and reset support. The Home banner shows the version, three lines of notes, Download (opens the release page) and Later; English/Arabic goldens are committed.

**P7 community docs complete:** English and Arabic READMEs with install/update guides and screenshots, `CONTRIBUTING.md`, `CONTRIBUTING-DATA.md`, `CODE_OF_CONDUCT.md`, three issue templates, a pull-request template, `docs/releases/v1.0.0.md`, and updated owner/privacy/release documentation.

**P7 CI passed:** Android run [47453582143](https://github.com/muev-d-between/riftsense/actions/runs/47453582143) passed on `6564026`.

**P7 beta published:** annotated tag `v0.9.0-rc.1` at `857da44` triggered Release run [47456054181](https://github.com/muev-d-between/riftsense/actions/runs/47456054181), which passed. The prerelease contains `RiftSense-v0.9.0-rc.1.apk` (3,174,355 bytes, SHA-256 `0374d001712d184ef23d2de23c6b8e5d9ad90abfa7ec57dbead1f3cab43b9e51`) and its checksum file. The downloaded asset passes `sha256sum -c` and `apksigner verify` with the real certificate `DE:70:41:…:18:49`; it installs as version `0.9.0-rc.1` (code 1, the first Release workflow run). The APK and checksum are in `Download/OpenCode/` on the API 37 device. Next: run the P5 device matrix on this beta, then publish `v1.0.0` (code 2).

**P7 local gate passed:** 227 tests (80 app, 24 core data, 21 design system, 96 engine, 6 overlay geometry), 36 Roborazzi goldens (34 previous + 2 update banners), engine line coverage 94.6%, lint 0 errors and 0 warnings, debug APK built. The signed R8 release is 3.1 MB at version `1.0.0` (code 42), verified with `apksigner`, installed on the API 37 emulator, and measured at 37.7 MB PSS for the overlay process (43.6 MB on an earlier run).

**v1 expansion — portraits and overlay results complete:** the pipeline now downloads all 143 Wild Rift `HeadIcon` avatars from the Tencent hero list, converts them to 128 px WebP, and adds them to the snapshot manifest and Android assets (573 hashed files, 2.7 MB assets). `RiftPortrait` loads bundled images with a 64-item cache and falls back to the person icon. The overlay Picks tab now shows the estimate bar, ally/enemy split, AP/AD + frontline/engage/CC summaries, warnings, and full composition sections below the five picks.

**v1 expansion local gate passed:** 243 Android tests (86 app, 24 core data, 21 design system, 96 engine, 16 overlay parser/merge/gate/geometry), 40 Roborazzi goldens, 30 pipeline tests, 94.6% engine line coverage, lint 0 errors and 0 warnings. The debug APK is 61 MB because it contains the debug-only bundled ML Kit model; release does not include ML Kit.

**v1 expansion CI passed:** Android run [47463654295](https://github.com/muev-d-between/riftsense/actions/runs/47463654295) and Data run [47463654314](https://github.com/muev-d-between/riftsense/actions/runs/47463654314) passed on `ad27e44`. The live manifest is patch `7.3g` with 573 files and includes `champions/ahri.webp`; GitHub Pages deployed successfully.

**v1 expansion — F8 production path:** live scan is implemented in `:feature:overlay`: MediaProjection frames at ~1 fps, content-bounds crop + upscale, ML Kit OCR, champion-name parser with EN/ALIAS matching, and a manual-override merge into the existing draft board. It pauses while the panel is open, pauses when the screen is off, starts from Settings or the overlay toggle, and keeps frames on-device. Parser and merge tests cover all ten names, aliases, column fallback, manual protection, and duplicate prevention.

**v1 expansion — live scan release build:** the signed R8 release with bundled ML Kit builds at 45 MB and verifies with the real release certificate. Live scan is wired into Settings and the overlay Draft tab; the next beta is `v0.9.0-rc.2`.

**v1 expansion beta published:** tag `v0.9.0-rc.2` at `7713928` triggered Release run [47473188118](https://github.com/muev-d-between/riftsense/actions/runs/47473188118), which passed. The prerelease contains `RiftSense-v0.9.0-rc.2.apk` (46,714,425 bytes, versionCode 2) and its checksum; `sha256sum -c` passes and the APK verifies with the real certificate `DE:70:41:…:18:49`. The APK and checksum are in `Download/OpenCode/` on the device.

**v1 expansion — F8 capture spike:** the debug-only Capture Test requested MediaProjection, started a `mediaProjection` foreground service, and captured a real 3120×1440 Wild Rift loading frame on the API 37 emulator. Mean luminance was 43.85 (not black/`FLAG_SECURE`), OCR took 159 ms, and it read “Retrieving version information / App v7.3.0.2813 Res v7.3.88.194”. The frame is in `docs/screenshots/f8/capture_emulator.png`. The production parser (crop + scale + OCR + name matching) read all ten champion names from the owner's real **loading-screen** frame in 179 ms. That frame was not champion select, so the pick-phase mapping remains unverified; the loading gate, role mapping, and Capture now action target exactly that gap. Ban portraits, heat/battery, and the 10-draft/3-aspect-ratio matrix remain the owner gate; rc.2 already includes the toggle and rc.3 adds these fixes.

**Next:** Owner runs `docs/DEVICE_TEST_CHECKLIST.md` on the real-device matrix; P5 is not accepted until that passes. Then run the P5 matrix on the published beta and push `v1.0.0`. Do not start P8 automatically.

**Pending:** Seed build quality is plausible but not champion-optimal; community verification remains. Branch protection remains recommended but not enabled. Runtime review on API 26–34 is deferred to the P5 device matrix. Filled/results P4 device automation was limited by the shared chat device; deterministic goldens cover those states. GitHub Actions run lists on the public repo may retain old private-run links.

## End-of-day status — 2026-12-03

**Last completed task:** P0 Setup is complete and pushed. The repository `muev-d-between/riftsense` exists on `main` (public since P1); local build passes with 7/7 tests and zero lint issues, and GitHub Actions run `47197561296` passed. The Android 17 English/Arabic screenshots are in `docs/screenshots/p0/`.

**Last commit / file:** `200fc54` — `docs: describe branch protection as recommended [skip ci]` (`docs/OWNER_SETUP.md`). The latest code commit validated by CI is `2648862` (`chore: complete RiftSense P0 setup`).

**Next step:** Start **P0.5 — Design System** from spec §9: full typography, shapes, spacing, extended colors, shared components, Design Catalog, and Roborazzi screenshot tests. No P0.5 implementation has started.

**Tests still required:** None for P0; the final local gate and GitHub CI are green. P0.5 tests and screenshot goldens still need to be written and run.

**Pending decisions:** Branch protection is recommended but not enabled. GitHub identity is configured as `muev-d-between`; the internal namespace stays `io.github.riftsense`.

**Resume:** 2026-12-04 at **00:30 Cairo time**.
