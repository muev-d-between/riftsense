# RiftSense

**Draft companion for Wild Rift.**

[English](README.md) | [العربية](README.ar.md)

RiftSense is a free, open-source Android companion app for the Wild Rift community on the Europe server. It is designed to help during champion select and before a match: draft recommendations, counter picks, builds, runes, summoner spells, skill order, and team-composition guidance.

> RiftSense was created under Riot Games' "Legal Jibber Jabber" policy using assets owned by Riot Games. Riot Games does not endorse or sponsor this project.
>
> [Read the full fan-project notice](docs/RIOT_DISCLAIMER.md).

## Download and install

Download the latest signed APK from [GitHub Releases](https://github.com/muev-d-between/riftsense/releases/latest), then:

1. Open the APK on your Android phone (Android 8.0 or newer).
2. If Android asks, allow your browser or file manager to install unknown apps.
3. Install and open RiftSense. The bundled snapshot works without a connection.
4. Follow the overlay setup only if you want the in-game bubble.

The release page includes a SHA-256 checksum. Updates are checked at most once per day; nothing installs automatically.

## P0.5 design-system preview

The bilingual catalog is verified in English, Arabic, RTL, 130% font scale, compact and large phone widths, and the landscape overlay specimen:

| English actions | Arabic actions |
|---|---|
| ![English actions](docs/screenshots/p0_5/catalog_actions_en_compact.png) | ![Arabic actions](docs/screenshots/p0_5/catalog_actions_ar_compact.png) |

| Overlay specimen | Arabic at 130% |
|---|---|
| ![Overlay specimen](docs/screenshots/p0_5/catalog_overlay_en_800x360.png) | ![Arabic large text](docs/screenshots/p0_5/catalog_actions_ar_130.png) |

All 14 catalog goldens are in [`docs/screenshots/p0_5/`](docs/screenshots/p0_5/).

## P1 data preview

The bundled snapshot loads offline with no network or cache:

![Offline data status](docs/screenshots/p1/offline-data-status.png)

## P2 champions preview

F1 and F2 are live: searchable champion database, per-role detail pages, and role tier lists.

| Champions | Champion detail |
|---|---|
| ![Champion list](docs/screenshots/p2/p2_champions_en.png) | ![Ahri detail](docs/screenshots/p2/p2_champion_detail_en.png) |

| Tier list | Arabic tier list |
|---|---|
| ![Tier list](docs/screenshots/p2/p2_tier_list_en.png) | ![Arabic tier list](docs/screenshots/p2/p2_tier_list_ar.png) |

Device captures are in [`docs/screenshots/p2/`](docs/screenshots/p2/).

## P4 draft preview

The in-app draft analyzer updates live while picks are added:

| Draft board | Live results |
|---|---|
| ![Draft board](docs/screenshots/p4/p4_draft_filled_en.png) | ![Draft results](docs/screenshots/p4/p4_draft_results_en.png) |

| Adaptive build | Arabic board |
|---|---|
| ![Adaptive build](docs/screenshots/p4/p4_draft_build_en.png) | ![Arabic draft board](docs/screenshots/p4/p4_draft_empty_ar.png) |

## P5 overlay preview

| Bubble over fake game | Overlay draft panel |
|---|---|
| ![Bubble over fake game](docs/screenshots/overlay/device_fakegame_bubble.png) | ![Overlay draft panel](docs/screenshots/p5/p5_overlay_draft_en.png) |

| Overlay setup | Overlay build tab |
|---|---|
| ![Overlay setup](docs/screenshots/overlay/device_setup.png) | ![Overlay build tab](docs/screenshots/p5/p5_overlay_build_en.png) |

## P6 settings and privacy preview

Settings covers the app language (System / English / Arabic), main role, champion pool, overlay bubble size and opacity, automatic / Wi-Fi-only / manual data refresh, the last local crash log, About with the Riot fan-project notice, the privacy policy, and reset.

| Settings | Arabic settings |
|---|---|
| ![Settings](docs/screenshots/p6/p6_settings_en.png) | ![Arabic settings](docs/screenshots/p6/p6_settings_ar.png) |

| Large text (130%) | Large text (200%) |
|---|---|
| ![Settings at 130%](docs/screenshots/p6/p6_settings_en_130.png) | ![Settings at 200%](docs/screenshots/p6/p6_settings_en_200.png) |

Device captures (Android 17, 411 dp wide):

| English | Arabic |
|---|---|
| ![Settings on device](docs/screenshots/p6/device_settings.png) | ![Arabic settings on device](docs/screenshots/p6/device_settings_ar.png) |

Crash logs stay in app-private storage until the user copies one or opens a pre-filled GitHub issue. See [`PRIVACY.md`](PRIVACY.md).

## P7 release preview

The in-app update banner appears when a newer GitHub release exists. It shows release notes and a manual download link; nothing installs automatically.

| English | Arabic |
|---|---|
| ![Update banner](docs/screenshots/p7/p7_update_en.png) | ![Arabic update banner](docs/screenshots/p7/p7_update_ar.png) |

## F8 live scan status

Live scan is implemented behind the **Live scan** toggle in Settings and the overlay. It crops the game content strip, scales it, reads champion names with on-device OCR, rejects the match loading screen, maps by visible role labels and a `You` marker when present, and fills empty draft slots without overwriting manual picks. The emulator spike captured a real 3120×1440 Wild Rift loading-screen frame and, after cropping/scaling, read all ten champion names in 179 ms; the real champion-select pick phase still needs the owner's device run. The owner still needs to run the real-device matrix (bans, 10 drafts, 3 aspect ratios, heat) before `v1.0.0`. See [`docs/F8_SPIKE.md`](docs/F8_SPIKE.md).

## Project status

**P7 — Beta published; owner device testing and v1.0.0 are pending.** The tag workflow builds an R8-minified signed APK, verifies its signature, writes a SHA-256 checksum, and publishes release notes. The app checks GitHub Releases at most once per day and shows a dismissible download banner. The signing keystore and four GitHub Actions secrets are configured. Beta [`v0.9.0-rc.3`](https://github.com/muev-d-between/riftsense/releases/tag/v0.9.0-rc.3) is published with the champion-select gate, role-aware picks, landscape fix, and matchup tips; the owner still runs the real champion-select check, the P5/F8 device matrix, and then pushes `v1.0.0`.

**P6 — Polish is complete.** Settings, accessibility, performance checks, local crash reporting, privacy policy, and the release checklist are in place. P5's real-device matrix is still an owner step, so the overlay is not formally accepted yet.

**P5 — Overlay implementation is complete; owner device acceptance is pending.** The foreground service, bubble, panel, picker, QS tile, notification actions, setup flow, and fake-game harness are in place. The Picks tab now shows the estimate, team compositions, warnings, and champion portraits without switching back to the app. The real-device matrix in `docs/DEVICE_TEST_CHECKLIST.md` still needs an owner run before P5 is accepted.

**P4 — In-app draft UI is complete.** Five role slots per team, ten bans, a searchable EN/AR picker, live recommendations, counters, composition reports, a clamped estimate, and an adaptive-build card all run on the P3 engine.

**P3 — Draft engine is complete.** The pure Kotlin engine ranks picks with lane/team/synergy/comp-fit/pool signals, reports both team compositions, produces a clamped draft estimate, renders localized reasons, calculates percentile tiers, and adapts builds with data-driven F4 rules.

**P2 — Champions and tier list are complete.** All 143 champions are searchable in English and Arabic, every champion/role has a build and five matchups, and each role has a complete S+→D tier list. Bundled Wild Rift portraits now make the lists recognisable at a glance; seed content remains clearly labelled community / unverified.

| Phase | Scope | Status |
|---|---|---|
| P0 | Repository, modules, CI, localization skeleton | Complete |
| P0.5 | Material 3 design system and design catalog | Complete |
| P1 | Data pipeline, validation, publishing, bundled snapshot | Complete |
| P2 | Champions and tier list | Complete |
| P3 | Draft and adaptive-build engine | Complete |
| P4 | In-app draft UI | Complete |
| P5 | Android floating overlay and permissions | Implementation complete; device matrix pending |
| P6 | Settings, accessibility, performance, release polish | Complete |
| P7 | Signed APK, GitHub Releases, beta, v1.0.0 | Beta published; v1.0.0 pending |
| P8 | Live draft detection (v1.1) | Deferred |
| P9 | PWA for iPhone and desktop (v1.2) | Deferred |

## Principles

- **Glanceable first:** the main answer should be readable in under two seconds during champion select.
- **Offline-first:** bundled data must make the app useful without a connection; sync is incremental and failure-tolerant.
- **Community-curated:** Wild Rift has no public Europe-server statistics API, so v1 uses clearly labelled community data.
- **Game integrity:** RiftSense never reads game memory, network traffic, or process state; it never automates input or modifies the game.
- **Privacy by default:** no account, no Riot account connection, no analytics, no ads, and no Google Play Services dependency. Crash logs stay in app-private storage until the user chooses to share one.
- **Bilingual by design:** English and Arabic with full RTL support from day one.

## Build

### Prerequisites

- JDK 17 or newer. CI uses Temurin 21.
- Android SDK Platform 37.2 (API 37, SDK extension 2).
- Android SDK Build-Tools 37.0.0.
- Git is optional for local builds but required for contributing.
- A device or emulator running Android 8.0 (API 26) or newer for manual checks.

Install the SDK packages with Android Studio's SDK Manager, or with `sdkmanager`:

```bash
sdkmanager "platforms;android-37.2" "build-tools;37.0.0" "platform-tools"
```

Set `ANDROID_HOME` or create `android/local.properties` with:

```properties
sdk.dir=/absolute/path/to/Android/Sdk
```

### Commands

```bash
cd android
./gradlew lint testDebugUnitTest verifyRoborazziDebug assembleDebug
```

The debug APK is written to `android/app/build/outputs/apk/debug/`. A separate debug-only fake-game APK is built from `android/tools/fakegame/` for overlay testing in P5. Debug builds also expose the **Design Catalog** launcher; screenshot goldens live in `android/app/src/test/screenshots/`.

When a visual change is intentional, regenerate goldens with `./gradlew recordRoborazziDebug` and review the images before committing.

### Signed release build

The release variant is R8-minified and only signs when all four signing variables are present:

```bash
cd android
RIFTSENSE_KEYSTORE_FILE=/path/to/riftsense-release.jks \
RIFTSENSE_STORE_PASSWORD=... \
RIFTSENSE_KEY_ALIAS=riftsense \
RIFTSENSE_KEY_PASSWORD=... \
./gradlew assembleRelease -PVERSION_NAME=1.0.0 -PVERSION_CODE=42
```

Never commit the keystore or passwords. The tag workflow and owner steps are documented in [docs/OWNER_SETUP.md](docs/OWNER_SETUP.md); release notes are in [`docs/releases/`](docs/releases/).

### Draft engine tests and coverage

```bash
cd android
./gradlew :core:engine:test :core:engine:jacocoTestCoverageVerification
```

The engine has 96 tests (33 golden scenarios plus the shared draft-board suite) and 94.6% line coverage. The JaCoCo gate fails below 90%.

### Data pipeline

The Python 3.12 pipeline fetches champion identities, merges seed files, validates schemas and sanity rules, enforces full champion/role coverage, and emits a versioned snapshot. It does not scrape fan sites at runtime and the app never calls the upstream sources.

```bash
cd data-pipeline
python3 -m pip install -r requirements.txt
python3 -m unittest discover -s tests -v
python3 -m riftsense_pipeline build --output dist --assets-dir ../android/app/src/main/assets/rift-data --generated-at 2026-12-04T17:30:00Z
python3 -m riftsense_pipeline validate --data-dir dist/v1/7.3g
```

Publishing is handled by `.github/workflows/data.yml`, which pushes the validated snapshot to `gh-pages`; GitHub Pages serves it from the repository root. The live data base URL is:

```text
https://muev-d-between.github.io/riftsense/v1/
```

The app downloads `v1/latest/manifest.json`, verifies every file by SHA-256, and installs the snapshot atomically.

### Repository identity

The project is configured for:

```properties
OWNER_GITHUB=muev-d-between
REPO_NAME=riftsense
```

These live in `android/gradle.properties`. They determine the public application ID, repository URLs, issue URL, and data hosting URL. The internal Kotlin namespace stays fixed at `io.github.riftsense`, so changing the owner needs no source-package rename. See [Owner setup](docs/OWNER_SETUP.md).

## Data and licensing

- Application code is licensed under the [MIT License](LICENSE).
- Community data under `data/` is intended to be licensed under [CC BY-SA 4.0](data/LICENSE).
- Champion head icons are generated from the Chinese Wild Rift hero API and bundled as 128 px WebP. No item or rune artwork is committed. Riot Games / Tencent assets are used only in this free, non-commercial fan project.
- On-device live-scan OCR uses Google ML Kit text recognition and is subject to Google's applicable terms.
- Riot Games' names, characters, and assets remain the property of Riot Games.

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md) before a code change and [CONTRIBUTING-DATA.md](CONTRIBUTING-DATA.md) before a data correction. Bug reports, feature requests, and data corrections use the GitHub issue templates. Participation follows the [Code of Conduct](CODE_OF_CONDUCT.md).

## Privacy

RiftSense requires no account and collects no personal data. The app performs data downloads and optional user-initiated GitHub reports. Read the full [privacy policy](PRIVACY.md).

## Performance and release checks

The performance budgets and measurement method are in [`docs/PERFORMANCE.md`](docs/PERFORMANCE.md). The v1.0.0 gate is tracked in [`docs/RELEASE_CHECKLIST.md`](docs/RELEASE_CHECKLIST.md).

## Disclaimer

This is an unofficial fan project. See [docs/RIOT_DISCLAIMER.md](docs/RIOT_DISCLAIMER.md). RiftSense is not endorsed by or affiliated with Riot Games.
