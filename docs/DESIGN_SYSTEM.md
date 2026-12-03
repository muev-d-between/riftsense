# RiftSense design system

`RiftTheme` in `:core:designsystem` is the single entry point for every screen. Feature modules must not define raw colors, dp spacing, radii, or text styles.

## Tokens

- `MaterialTheme.colorScheme`: the exact dark color roles from `WR-Draft-Coach-SPEC.md` §9.3.
- `LocalRiftExtendedColors`: ally, enemy, positive, negative, warning, and tier S+ through D groups.
- `MaterialTheme.typography`: IBM Plex Sans for English and IBM Plex Sans Arabic for Arabic.
- `MaterialTheme.shapes`: 4/8/12/16/28dp scale; `LocalRiftShapes.largeIncreased` is 20dp and `full` is the pill/circle shape.
- `LocalRiftSpacing`: 2/4/8/12/16/24/32/48dp.
- `RiftOverlay`: panel, header, bubble, slot, and ban-portrait metrics for P5.

## Components

Shared components live under `core/designsystem/.../component/`:

- Actions and content: `RiftButton`, `RiftCard`, `RiftSectionHeader`, `RiftTierBadge`, `RiftStatusBadge`, `RiftReasonChip`, `RiftFilterChip`, `RiftScoreBar`, `RiftPortrait`, `RiftTeamSlot`.
- Inputs and navigation: `RiftSearchField`, `RiftSegmentedSelector`, `RiftSwitchRow`, `RiftRadioRow`, `RiftTabs`, `RiftNavigationSuite`.
- States: `RiftSkeleton`, `RiftEmptyState`, `RiftErrorState`, `RiftOfflineBanner`, `RiftDataFooter`, `RiftSnackbar`.

All caller-visible copy is passed in and must come from localized resources. Components never contain user-facing English or Arabic literals.

## Design Catalog

Debug builds expose a second launcher named **RiftSense Design Catalog**. It provides six sections (Foundations, Actions, Inputs, Data, States, Overlay), English/Arabic switching, RTL, and 100%/130% font scale.

Source: `android/app/src/debug/kotlin/io/github/riftsense/catalog/`.

## Screenshot tests

Goldens: `android/app/src/test/screenshots/`.

```bash
cd android
./gradlew verifyRoborazziDebug
./gradlew recordRoborazziDebug
```

Record only after intentionally reviewing the generated images. CI runs `verifyRoborazziDebug` and fails on visual drift.

The screenshot tests intentionally use Robolectric SDK 35 for stable native rendering across Linux CI. This does not change the app's compile/target SDK.
