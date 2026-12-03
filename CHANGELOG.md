# Changelog

All notable user-visible changes are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses semantic versioning.

## [Unreleased]

### Added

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
- 46 unit and screenshot tests pass, including 14 visual goldens. Lint is clean.
- The P0 APK was installed and launched on an Android 17 (API 37) device. English and Arabic layouts are captured in `docs/screenshots/p0/`; P0.5 catalog images are in `docs/screenshots/p0_5/`.
