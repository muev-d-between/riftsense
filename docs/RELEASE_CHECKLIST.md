# Release checklist

Status at the P6 gate. P6 is the polish phase; P7 owns signing, releases, and
the in-app update check. The owner still runs the P5 real-device matrix.

## Phases

- [x] P0 — repository, modules, CI, localization skeleton
- [x] P0.5 — Material 3 design system and Design Catalog
- [x] P1 — data pipeline, publishing, bundled snapshot, app sync
- [x] P2 — champions and tier list
- [x] P3 — draft and adaptive-build engine
- [x] P4 — in-app draft UI
- [ ] P5 — overlay implementation complete; **owner real-device matrix pending**
- [x] P6 — settings, accessibility, performance checks, crash reporting, privacy
- [ ] P7 — signed APK, GitHub Releases, update check, v1.0.0

## Features

- [x] F1 — searchable champion database, English/Arabic/aliases
- [x] F2 — champion detail, builds, runes, spells, skill order, matchups, tiers
- [x] F3 — draft recommendations, counters, composition reports, estimate
- [x] F4 — adaptive builds with rule reasons
- [x] F5 — floating overlay bubble and panel
- [x] F6 — overlay setup, permissions, manufacturer help, Quick Settings tile
- [x] F7 — settings, role/pool defaults, overlay size/opacity, refresh mode,
  reset, About, privacy, report a problem
- [x] All F1–F7 content works offline from the bundled snapshot after first load

## Quality gates

- [x] Unit tests and screenshot tests pass locally
- [x] Roborazzi goldens are committed and `verifyRoborazziDebug` passes
- [x] Lint is clean
- [x] Engine line coverage is at least 90%
- [x] Pipeline tests and snapshot validation pass
- [x] Android CI passes on `main` — run 47424596244
- [x] Debug APK builds
- [x] P6 settings goldens cover English, Arabic, 130%, and 200% text
- [x] P6 device screenshot of Settings is exported

## Design and accessibility

- [x] Only theme tokens are used in screens (spot-checked in review)
- [x] 4 dp grid and token spacing
- [x] RTL mirroring checked for the Settings screen
- [x] No clipped text at 100% and 130% in English and Arabic
- [x] In-app scrolling at 200% text
- [x] Touch targets are at least 48 dp
- [x] Portraits, icons, and score bars expose TalkBack labels
- [x] No information is conveyed by colour alone
- [x] Focus order follows the visual order in both directions

## Performance

- [x] Idle bubble has no timers or polling
- [x] Service preloads the snapshot and performs no network requests
- [x] Overlay panel reuses the loaded snapshot and engines
- [x] P6 settings screen scrolls at 200%
- [x] Cold start and overlay memory recorded in `docs/PERFORMANCE.md` (debug and release-style)
- [ ] Release-build memory (R8) and panel latency re-measured in P7; the debug
  measurement is above the 60 MB target and is not a release result

## Crash reporting and privacy

- [x] Crash handler writes only to the app-private files directory
- [x] Settings exposes "Copy crash log" and a pre-filled GitHub issue
- [x] Issue body includes app version, Android version, device, and stack trace
- [x] No third-party crash SDK
- [x] `PRIVACY.md` explains downloads, optional GitHub reports, and local storage
- [x] No analytics, ads, account login, Play Services, or game interaction
- [x] About contains the exact Riot fan-project notice

## Remaining before v1.0.0

- [ ] Owner runs `docs/DEVICE_TEST_CHECKLIST.md` on the real-device matrix
- [ ] P7 adds the signed release workflow, SHA-256 checksum, and beta release
- [ ] P7 adds the daily GitHub Releases update check
- [ ] P7 adds the Arabic README and release screenshots/GIF
- [ ] Owner creates the keystore and adds the signing secrets
- [ ] Owner pushes the `v1.0.0` tag
