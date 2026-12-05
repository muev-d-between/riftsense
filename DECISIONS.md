# Implementation decisions

Autonomous decisions made where the specification leaves a choice, as required by §0.6.

## 2026-12-05

- **Champion portraits:** use the Chinese Wild Rift hero-list `avatar` URLs from `game.gtimg.cn` (the same upstream source already used for Wild Rift identities), download during the pipeline build, crop to 128 px, convert to WebP, and include them in the snapshot and Android assets. The owner approved this fan-project use; attribution is in `data/SOURCES.md`.
- **Overlay draft results:** show a compact estimate/AP-AD/frontline/engage/CC summary at the top of Picks, keep the five pick cards next, and put the full ally/enemy composition sections below the picks. No new floating window.
- **F8 OCR:** full-frame OCR failed because the game content was a 676×1440 portrait strip inside a 3120×1440 frame. The production service detects the non-black content bounds, crops, scales to ≥1200 px wide, then runs ML Kit. This read all ten champion names in 179 ms. OCR is primary; manual correction and the bundled portraits remain the fallback.
- **F8 merge:** live scan fills only empty slots, never overwrites a manually changed target, and skips a champion already present on the board. New game clears the manual-target set.
- **F8 in v1.0:** owner override of the spec's v1.1 timing. The MediaProjection/OCR spike is a go/no-go gate; if capture or accuracy fails, F8 does not ship and manual input remains complete. Any F8 build goes through `v0.9.0-rc.2` before `v1.0.0`.

## 2026-12-04

- **P5 overlay windows:** one `TYPE_APPLICATION_OVERLAY` window for the 56dp bubble and one for the panel; no full-screen or pass-through window. The panel opens on the opposite side of the bubble and enforces a 360dp minimum width on phones.
- **P5 service:** `OverlayService` is a `specialUse` foreground service with a persistent notification, Hide/Stop actions, and data loaded once from `RiftData`; no network calls after startup.
- **P5 Compose ownership:** each `ComposeView` gets a small `OverlayComposeOwner` implementing lifecycle, saved-state, and view-model owners; it is destroyed when its window is removed.
- **P5 bubble gestures:** bubble touch is handled by the window view (tap vs drag with touch slop), because Compose gesture detectors inside the overlay window swallowed taps on the device. Idle alpha is 0.8; dragging raises it.
- **P5 F6 setup:** a three-step screen covers explanation, overlay permission, notification permission, manufacturer help, system app-language settings, and Test overlay. The QS tile opens this setup when permission is missing.
- **P5 acceptance:** code is complete; the owner must run `docs/DEVICE_TEST_CHECKLIST.md` on the real-device matrix before P5 is accepted. P6 does not start automatically.

- **P4 shared catalog:** `ChampionCatalog` moved from `:feature:champions` to `:core:model`; both champions and draft use one normalized EN/AR/alias search and lookup implementation.
- **P4 draft board:** portrait state uses five fixed role slots per team plus ten bans; the ally slot matching `myRole` is the "You" slot and is passed to the engine as `myChampion`, never as an ally.
- **P4 picker:** one tap opens the modal picker, one tap selects; search and role chips reuse the same catalog, star toggles the champion pool, and clear/remove is explicit.
- **P4 live results:** the `DraftEngine` runs on every board mutation with no analyze button; recommendations, counters, composition reports, estimate, and adaptive build are one scrollable screen.
- **P4 adaptive build:** `AdaptiveBuildEngine` receives the live enemy team; the card shows base vs adjusted status, item changes, and localized rule reasons.
- **P4 proof:** five Roborazzi goldens (empty EN/AR, filled board, results, build) plus an Android 17 draft-board capture; device automation was limited by the shared chat device, so filled/results proof is the deterministic golden set.

- **P3 engine contract:** `:core:engine` is pure Kotlin/JVM with no Android dependency. `DraftEngine` consumes `RiftSnapshot`, optional `StatsProvider`, and `EngineConfig`; `AdaptiveBuildEngine` consumes `BuildRules`.
- **P3 curated/numeric blend:** Missing matchups and synergy are neutral (`0`); curated deltas are `rating * 0.02`; when both curated and numeric samples exist, the configured 0.6 curated / 0.4 numeric blend applies.
- **P3 composition fit:** `TeamComposition.fitScore` rewards frontline, damage balance, engage, and CC gaps; penalties are applied only when a team has no higher-priority gaps and a candidate reinforces one-sided damage.
- **P3 estimate:** Lane deltas use known ally/enemy lane pairs; comp fit contributes `0.5 * (allyFit - enemyFit) * 0.03`; display is clamped to 35–65% and labelled as an estimate.
- **P3 config delivery:** `engine_config.json` and `build_rules.json` live in `data-pipeline/seed`, are schema-validated, and ship in the snapshot; `RiftSnapshot` defaults keep old snapshots readable.
- **P3 coverage:** JaCoCo line gate is 90%; current engine coverage is 96.63% with 85 tests and 34 golden scenarios.

- **P2 seed coverage:** 209 champion/role builds, 209 five-entry matchup files, complete tags for 143 champions, and five complete role tier lists. The ten hand-curated P1 builds are preserved; the rest are deterministic role archetypes plus a champion-identifying item. No guide site was scraped; the checked sites forbid copying.
- **P2 seed review:** `data-pipeline/tools/generate_seed.py` preserves curated records and fills gaps. `seed/REVIEW.md` records the method and limits; every record stays community/unverified.
- **P2 coverage gate:** The pipeline rejects a snapshot when a champion lacks tags or has a role without a build, matchup file, or tier entry. A generator `--check` test prevents committed seed drift.
- **P2 app navigation:** Navigation uses a small saveable state machine with the adaptive `RiftNavigationSuite`; no navigation-compose dependency was added. Champion detail hides the bottom bar and uses the system back action.
- **P2 snapshot precedence:** The repository prefers the bundled snapshot when its `generatedAt` is newer than the active download, so an app update can deliver expanded data offline. A failed bundled read falls back to the active snapshot.
- **P2 search:** English/Arabic aliases are indexed once and normalized for Arabic alef/ya/ta-marbuta variants; filtering 143 champions stays far below the 50 ms acceptance budget.

## 2026-12-03

- **Repository identity supplied:** The repository is `muev-d-between/riftsense`, public since the P1 hosting decision to match the spec's open-source distribution. The public application ID is `io.github.muev_d_between.riftsense`; the internal namespace remains `io.github.riftsense`.
- **Build location:** The Gradle project lives in `android/` so the root can hold the Android app, data pipeline, data, PWA, and docs as one monorepo (§12.1).
- **Toolchain:** Android Gradle Plugin 9.5.3, Gradle 9.9.3, Kotlin 2.5.0, JDK 21 for builds with Java 17 bytecode, target API 37, min API 26. These were the latest stable releases verified on 2026-12-03.
- **Compile SDK:** Compose 1.13 requires compile SDK 37.1 or later, so modules use the AGP 9 minor-API DSL `compileSdk { version = release(37) { minorApiLevel = 2 } }` with SDK Platform 37.2. Build Tools 37.0.0 is pinned explicitly.
- **System bars:** The app is always dark, so `MainActivity` forces light status/navigation bar icons via `SystemBarStyle.dark`, independent of the device's light/night setting.
- **P0.5 typography:** Bundled static IBM Plex Sans and IBM Plex Sans Arabic Regular/Medium/SemiBold with their OFL licence. Arabic uses zero tracking and +4sp line height on body/label styles.
- **P0.5 icons:** Only the 23 used Material Symbols Rounded glyphs are imported as vector drawables under Apache 2.0.
- **P0.5 screenshot stack:** Roborazzi 1.81.0 with Robolectric native graphics on SDK 35. SDK 35 is used only for deterministic screenshot rendering; the app still compiles/targets API 37 and min API 26. Goldens are 14 mdpi PNGs under `android/app/src/test/screenshots/`.
- **P0.5 catalog locale:** The debug catalog overrides `LocalContext`, `LocalConfiguration`, `LocalLayoutDirection`, and `LocalDensity`, allowing live EN/AR and 100%/130% preview without restarting or shipping catalog resources in release.
- **P0.5 progress direction:** The score bar is drawn from the layout-direction start, so RTL fills from the right and LTR from the left.
- **P1 pipeline language:** Python 3.12 with `jsonschema`; it is the smallest reproducible toolchain available locally and in GitHub Actions.
- **P1 snapshot distribution:** The repo stores validated JSON in `data-pipeline/dist/v1/7.3g/` plus the exact bundled copy in `android/app/src/main/assets/rift-data/`. Images remain external; no Riot binary is committed.
- **P1 seed coverage:** All 143 Wild Rift champion identities and Arabic names are seeded. P2 expands the seed set to full champion/role coverage.
- **P1 runtime sync:** Ktor downloads `v1/latest/manifest.json`, verifies every file’s size and SHA-256, parses the complete snapshot, then installs it under `filesDir/rift-data/snapshots/<patch>-<hash>` and atomically switches `active.txt`. A failed sync leaves the previous snapshot untouched.
- **P1 sync scheduling:** WorkManager runs one startup sync and a 24-hour periodic sync, both network-constrained. Wi-Fi-only preference remains a P6 settings integration.
- **P0 app shell:** The shell includes the exact dark color roles, an original adaptive/monochrome draft mark, per-app English/Arabic locale configuration, and an Android 17 screenshot check. Full typography, shape, spacing, component catalog, and screenshot goldens remain P0.5.
- **CI runner:** Android CI installs SDK Platform 37.2, Build Tools 37.0.0, and platform-tools explicitly through `android-actions/setup-android` rather than depending on the runner image.
- **Compose:** Compose BOM 2026.12.00 (Compose UI 1.13.1, Material 3 1.5.0) because it is the latest stable BOM and meets the specification's Material 3 ≥ 1.4.0 floor.
- **Built-in Kotlin:** AGP 9.5's built-in Kotlin support is used for Android modules; the separate `kotlin-android` plugin is not applied. Pure JVM modules use the Kotlin JVM plugin.
- **P0 theme:** `RiftTheme` initially exposes the exact dark primary/surface/outline roles from §9.3. Typography, shapes, spacing, extended colors, components, and screenshot goldens remain P0.5 work.
- **Test strategy:** Robolectric-backed Compose tests verify English, Arabic, RTL, and locale fallback without requiring an emulator. Compose screenshot tests begin in P0.5 with Roborazzi.
- **Fake game:** `:tools:fakegame` is a separate application, never a dependency of `:app`. It is currently a landscape shell and gains animation, FPS, and touch counters in P5.
- **Repository identity:** `OWNER_GITHUB=CHANGE_ME` and `REPO_NAME=riftsense` are defaults until the owner supplies real values. GitHub URLs preserve the owner's typed case; the public Android application ID lowercases and normalizes the owner. The internal Kotlin namespace is fixed at `io.github.riftsense` so changing the owner never requires a source-package rename.
- **Local native tools:** The build host is Linux ARM64 while Google's SDK archives contain x86-64 native tools. Local verification used the ARM64 AAPT2/zipalign already present in the host SDK; the repository itself has no machine-specific paths beyond the ignored `local.properties`.
- **P0 verification without git:** No git repository was initialized because git mutations require explicit owner confirmation. The session workspace is dedicated and isolated; progress is recorded in the local ledger.
