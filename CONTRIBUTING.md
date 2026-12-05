# Contributing to RiftSense

RiftSense is a free, non-commercial fan project. Contributions are welcome, especially Arabic copy, device reports, and verified data corrections.

## Before you start

- Open an issue before a substantial feature or refactor so the design can be agreed first.
- Do not add accounts, analytics, ads, Google Play Services, or anything that reads or automates the game.
- Keep English and Arabic in sync for every user-visible string.

## Development setup

```bash
cd android
./gradlew lint testDebugUnitTest verifyRoborazziDebug :core:engine:jacocoTestCoverageVerification assembleDebug
```

The debug APK is written to `android/app/build/outputs/apk/debug/`. See [README.md](README.md) for SDK and data-pipeline setup.

## Pull request checklist

- [ ] The change is focused and has a linked issue when appropriate.
- [ ] `lint`, unit tests, screenshot goldens, and the engine coverage gate pass locally.
- [ ] New UI has English and Arabic strings, RTL checked, and 130% text checked.
- [ ] New behavior has a test; bug fixes have a regression test.
- [ ] Screenshots/goldens are updated only when the visual change is intentional.
- [ ] No keystore, token, personal data, or generated build output is committed.
- [ ] The change does not read, automate, or modify Wild Rift.

## Code style

Follow the existing Kotlin/Compose patterns: theme tokens instead of raw colors or sizes, UI → state holder → repository/engine, and no business logic in composables. Keep user-facing text in resources.

## Data changes

Champion stats, builds, matchups, runes, and tier lists are data, not code. Read [CONTRIBUTING-DATA.md](CONTRIBUTING-DATA.md) before editing `data/` or the pipeline.

## Community

Be respectful and constructive. Harassment and personal attacks are not tolerated. Report security or privacy concerns through a GitHub issue without pasting tokens or personal information.
