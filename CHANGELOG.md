# Changelog

All notable user-visible changes are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses semantic versioning.

## [Unreleased]

### Added

- P0 repository and Android module skeleton.
- Private GitHub repository `muev-d-between/riftsense` with a passing Android CI run.
- English and Arabic localization foundation with RTL support and per-app language configuration.
- Dark Material 3 application shell with an original adaptive/monochrome app icon.
- Configuration contract for the GitHub repository, application ID, issue tracker, and future data host.
- Android CI workflow and owner setup documentation.

### Verification

- `cd android && ./gradlew --no-daemon clean lint testDebugUnitTest assembleDebug` passes.
- App and fake-game debug APKs are produced.
- All 7 P0 unit tests pass: owner identity/URL helpers, English copy, Arabic copy with RTL, unsupported-locale fallback, and dark system-bar icons in light system mode.
- The debug APK was installed and launched on an Android 17 (API 37) device. English and Arabic layouts were captured in `docs/screenshots/p0/`.
