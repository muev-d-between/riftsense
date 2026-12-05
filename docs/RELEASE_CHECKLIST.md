# Release checklist

Status at the v1.0.0 gate. The signed-release code, update check, live scan,
and community docs are complete. The owner still runs the P5/F8 real-device
matrix and pushes the stable tag.

## Phases

- [x] P0 — repository, modules, CI, localization skeleton
- [x] P0.5 — Material 3 design system and Design Catalog
- [x] P1 — data pipeline, publishing, bundled snapshot, app sync
- [x] P2 — champions and tier list
- [x] P3 — draft and adaptive-build engine
- [x] P4 — in-app draft UI
- [ ] P5 — overlay implementation complete; **owner real-device matrix pending**
- [x] P6 — settings, accessibility, performance checks, crash reporting, privacy
- [ ] P7 — beta `v0.9.0-rc.3` published; **owner real champion-select check, device matrix, and v1.0.0 tag pending**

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
- [x] Android CI passes on `main` — run 47494661377
- [x] Debug APK builds
- [x] P6 settings goldens cover English, Arabic, 130%, and 200% text
- [x] P6 device screenshot of Settings is exported
- [x] Signed R8 release builds locally, verifies with `apksigner`, and installs
- [x] Version `1.0.0` with a tag/run-derived `versionCode`
- [x] Tag workflow validates the tag and required secrets, then publishes the signed APK, SHA-256, and notes
- [x] Daily update check has version, prerelease, throttle, and reset tests
- [x] Beta release workflow published the APK and checksum; signature and SHA-256 verified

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
- [x] R8 release overlay memory is 37.7–43.6 MB PSS, below the 60 MB target
- [x] R8 release cold start is 78–165 ms
- [ ] Panel-open latency measured on a release build and the owner device

## Crash reporting and privacy

- [x] Crash handler writes only to the app-private files directory
- [x] Settings exposes "Copy crash log" and a pre-filled GitHub issue
- [x] Issue body includes app version, Android version, device, and stack trace
- [x] No third-party crash SDK
- [x] `PRIVACY.md` explains downloads, optional GitHub reports, and local storage
- [x] No analytics, ads, account login, Play Services, or game interaction
- [x] About contains the exact Riot fan-project notice

## v1 feature expansion

- [x] All 143 champion head icons generated as 128 px WebP and bundled in the snapshot/assets
- [x] Portrait loader with bounded cache and placeholder fallback
- [x] Overlay Picks shows estimate, team compositions, warnings, and pick cards
- [x] F8 debug capture spike built; MediaProjection over Wild Rift is not black/secure
- [x] F8 production path: live scan service, content crop/scale OCR, champion parser, manual-override merge, Settings/overlay toggle
- [x] F8 production parser read all ten names from a real match loading-screen frame
- [ ] F8 live scan reads a real champion-select pick phase and maps the owner's own pick
- [ ] Owner runs the F8 live scan over real drafts (slots, names, bans, 3 aspect ratios, heat)
- [x] Production F8 implementation behind the live-scan toggle
- [x] `v0.9.0-rc.2` beta published with live scan and verified
- [x] `v0.9.0-rc.3` beta published with the loading gate, role-aware picks, landscape fix, and matchup tips; checksum and signature verified

## Remaining before v1.0.0

- [ ] Owner runs `docs/DEVICE_TEST_CHECKLIST.md` on the real-device matrix
- [x] Signed release workflow builds and verifies the APK, SHA-256, and release notes
- [x] Daily GitHub Releases update check with an in-app banner
- [x] Arabic README, contributing guides, code of conduct, issue templates, and PR template
- [x] Owner keystore created and four GitHub Actions signing secrets configured
- [x] Beta tag published and beta APK installed/verified
- [x] Beta `v0.9.0-rc.2` published with live scan and verified
- [x] Beta `v0.9.0-rc.3` published with the loading gate, role-aware picks, landscape fix, and matchup tips; checksum and signature verified
- [ ] Owner runs the P5/F8 matrix on the beta, then pushes the `v1.0.0` tag
