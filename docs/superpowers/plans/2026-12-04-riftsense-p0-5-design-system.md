# RiftSense P0.5 Design System Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the complete Material 3 design foundation, shared components, bilingual Design Catalog, and committed Roborazzi goldens required by P0.5.

**Architecture:** `:core:designsystem` owns every token and shared composable. Typography switches between bundled IBM Plex Sans and IBM Plex Sans Arabic from the current locale. Components read only theme, spacing, shape, extended-color, and typography tokens. The debug-only catalog in `:app` exercises every section in English and Arabic at 100% and 130% font scale; Roborazzi renders the same catalog content for stable visual verification.

**Tech Stack:** Kotlin 2.5.0, Compose BOM 2026.12.00, Material 3 1.5.0, Compose adaptive navigation suite, Robolectric 4.18.1 native graphics, Roborazzi 1.81.0.

**Spec:** `WR-Draft-Coach-SPEC.md` §9, §9.13, §9.14, P0.5 in §13.

## Global Constraints

- Dark only; dynamic color off; seed `#2EC4B6`; exact §9.3 color roles.
- `RiftTheme { }` is the only theme entry point.
- Every color, spacing, radius, type style, and motion duration comes from `:core:designsystem`.
- No raw `Color(0x…)`, raw `dp`, or raw `sp` in feature/screen modules.
- English and Arabic must both render correctly; Arabic tracking is `0.sp`, and body/label line height is +4sp.
- Minimum overlay text is 12sp; touch targets are at least 48dp.
- No emojis, gradients, glows, glassmorphism, or Riot imagery.
- Material Symbols Rounded only; import only the icons used as vector drawables.
- Screenshot sizes: compact phone 360×800dp, large phone 412×915dp, overlay landscape 800×360dp and 915×412dp.
- Tests and screenshots must be green before P1 begins.
- Commit after each task. Push only after the phase gate and review.

## Review Focus

- **Arabic typography:** Arabic must use the Arabic font family, zero tracking, taller body/label lines, and RTL layout without clipped diacritics.
- **Font-scale overflow:** 130% text must not clip in cards, chips, rows, or overlay controls.
- **Tap targets:** icon-only controls, chips, slots, and navigation items must retain at least a 48dp hit area even when visually smaller.
- **Color-only meaning:** matchups, scores, warnings, and team state must pair color with text, sign, or icon.
- **Overlay constraints:** panel typography must stay at least 12sp, use max two lines per reason/tip, and avoid popup/sheet components inside the overlay.

---

### Task 1: Fonts, icons, typography, spacing, shapes, and extended colors

**Files:**
- Create: `android/core/designsystem/src/main/res/font/ibm_plex_sans_regular.ttf`
- Create: `android/core/designsystem/src/main/res/font/ibm_plex_sans_medium.ttf`
- Create: `android/core/designsystem/src/main/res/font/ibm_plex_sans_semibold.ttf`
- Create: `android/core/designsystem/src/main/res/font/ibm_plex_sans_arabic_regular.ttf`
- Create: `android/core/designsystem/src/main/res/font/ibm_plex_sans_arabic_medium.ttf`
- Create: `android/core/designsystem/src/main/res/font/ibm_plex_sans_arabic_semibold.ttf`
- Create: `android/core/designsystem/src/main/res/drawable/ic_*.xml` for only the catalog icons used.
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/theme/Typography.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/theme/Spacing.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/theme/Shape.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/theme/ExtendedColors.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/theme/RiftIcons.kt`
- Modify: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/theme/Theme.kt`
- Modify: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/theme/Color.kt`
- Create: `docs/licenses/OFL-IBM-Plex.txt`
- Create: `docs/licenses/APACHE-2.0-Material-Symbols.txt`
- Test: `android/core/designsystem/src/test/kotlin/io/github/riftsense/core/designsystem/theme/TypographyTest.kt`
- Test: `android/core/designsystem/src/test/kotlin/io/github/riftsense/core/designsystem/theme/TokenTest.kt`

**Interfaces:**
- Produces `RiftTheme(content: @Composable () -> Unit)`, with `MaterialTheme`, `LocalRiftSpacing`, `LocalRiftShapes`, and `LocalRiftExtendedColors` provided.
- Produces `RiftSpacing(xxs: Dp, xs: Dp, sm: Dp, md: Dp, lg: Dp, xl: Dp, xxl: Dp, xxxl: Dp)` and `LocalRiftSpacing`.
- Produces `RiftShapeTokens(largeIncreased: Shape, full: Shape)` and `LocalRiftShapes`.
- Produces `RiftExtendedColors` with `ally`, `enemy`, `positive`, `negative`, `warning`, `tierSPlus`, `tierS`, `tierA`, `tierB`, `tierC`, `tierD`, each a `RiftColorGroup(color, onColor, container, onContainer)`.
- Produces `riftTypography(language: String): Typography` and `riftFontFamily(language: String): FontFamily`.
- Produces `RiftIcons` resource ids for `Home`, `Search`, `Close`, `Add`, `Back`, `Settings`, `Language`, `Check`, `ExpandMore`, `ChevronRight`, `Info`, `Warning`, `Error`, `Star`, `Person`, `Shield`, `Bolt`, `TrendUp`, `TrendDown`, `Grid`, `Layers`, `Tune`.

- [ ] **Step 1: Download licensed fonts and icon SVGs**

Download the six static IBM Plex TTFs from the IBM Plex repository and the OFL text. Download only the 22 named Material Symbols Rounded SVGs from `fonts.gstatic.com` and convert each to an Android vector with viewport `960×960` and `translateY=960`, preserving the original path data and setting fill to `#FFFFFFFF`. Add attribution files; do not commit font or icon archives.

- [ ] **Step 2: Write failing token tests**

`TokenTest` asserts exact `RiftSpacing` values `2/4/8/12/16/24/32/48`, shape radii `4/8/12/16/20/28`, and each extended color group’s four hex values from §9.3. `TypographyTest` asserts displaySmall `36/44`, headlineMedium `28/36`, titleMedium `16/24`, bodyMedium `14/20`, labelSmall `11/16`, Arabic letter spacing `0.sp` for all 15 styles, and Arabic body/label line heights are exactly 4sp taller than the English equivalents.

- [ ] **Step 3: Run tests to verify failure**

Run: `cd android && ./gradlew :core:designsystem:testDebugUnitTest --tests '*TokenTest' --tests '*TypographyTest'`
Expected: FAIL because the token APIs do not exist.

- [ ] **Step 4: Implement tokens and theme**

Implement the exact §9.3 role table, §9.4 type scale, §9.5 shape scale, and §9.7 spacing tokens. Build the full English and Arabic type scales, choose the family from `LocalConfiguration.current.locales[0].language`, and provide all locals inside `RiftTheme`. Do not hard-code token values outside `:core:designsystem`.

- [ ] **Step 5: Run tests to verify pass**

Run: `cd android && ./gradlew :core:designsystem:testDebugUnitTest --tests '*TokenTest' --tests '*TypographyTest'`
Expected: PASS.

- [ ] **Step 6: Commit**

Commit fonts, licenses, icons, tokens, theme, and tests.

---

### Task 2: Actions, cards, badges, chips, scores, portraits, and slots

**Files:**
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/component/Buttons.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/component/Cards.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/component/Badges.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/component/Chips.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/component/Progress.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/component/Portraits.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/component/TeamSlot.kt`
- Test: `android/core/designsystem/src/test/kotlin/io/github/riftsense/core/designsystem/component/CoreComponentsTest.kt`

**Interfaces:**
- `RiftButton(text, onClick, modifier, variant: RiftButtonVariant = Primary, enabled = true, leadingIcon: Painter? = null)`.
- `RiftCard(modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit)`.
- `RiftSectionHeader(title, supportingText: String? = null, trailing: @Composable (() -> Unit)? = null)`.
- `RiftTierBadge(tier: RiftTier, modifier)`.
- `RiftReasonChip(text, positive: Boolean, modifier)`.
- `RiftFilterChip(text, selected, onClick, leadingIcon: Painter? = null)`.
- `RiftStatusBadge(text, tone: RiftTone)`.
- `RiftScoreBar(score: Int, modifier)` with tabular figures and a determinate bar.
- `RiftPortrait(painter: Painter?, contentDescription: String?, size: RiftPortraitSize, ringColor: Color? = null)`.
- `RiftTeamSlot(name: String?, role: String, team: RiftTeam, isYou: Boolean = false, portrait: Painter? = null, onClick: () -> Unit)`.

- [ ] **Step 1: Write failing interaction/semantics tests**

Assert primary button click fires, disabled button does not, filter chip toggles selected semantics, reason chips expose a sign in text, tier badge exposes its tier as text, score bar exposes a 0–100 range value, and team slot has a 48dp minimum semantics touch target. Assert color is never the only signal by checking visible labels.

- [ ] **Step 2: Run tests to verify failure**

Run: `cd android && ./gradlew :core:designsystem:testDebugUnitTest --tests '*CoreComponentsTest'`
Expected: FAIL on missing components.

- [ ] **Step 3: Implement components**

Build each component from M3 primitives and tokens. Use `Surface`/`Card` for containers, `FilterChip`/`AssistChip` for chips, `LinearProgressIndicator` for scores, and `Image` with a neutral placeholder for portraits. Apply `minimumInteractiveComponentSize()` or equivalent 48dp semantics where the visible control is smaller. No component may read raw colors or dp values.

- [ ] **Step 4: Run tests to verify pass**

Run: `cd android && ./gradlew :core:designsystem:testDebugUnitTest --tests '*CoreComponentsTest'`
Expected: PASS.

- [ ] **Step 5: Commit**

---

### Task 3: Inputs, navigation, loading, and feedback states

**Files:**
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/component/Inputs.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/component/Navigation.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/component/States.kt`
- Modify: `android/core/designsystem/build.gradle.kts`
- Modify: `android/gradle/libs.versions.toml`
- Test: `android/core/designsystem/src/test/kotlin/io/github/riftsense/core/designsystem/component/InputsNavigationTest.kt`

**Interfaces:**
- `RiftSearchField(value, onValueChange, placeholder, modifier, onSearch: (() -> Unit)? = null)`.
- `RiftSegmentedSelector(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier)`.
- `RiftSwitchRow(title, supportingText: String? = null, checked, onCheckedChange, modifier)`.
- `RiftRadioRow(title, selected, onClick, modifier)`.
- `RiftTabs(tabs: List<String>, selectedIndex, onSelect, modifier, secondary: Boolean = false)`.
- `RiftNavigationSuite(destinations: List<RiftDestination>, selected: RiftDestination, onSelect, content)` using `NavigationSuiteScaffold`.
- `RiftSkeleton(modifier, shape = MaterialTheme.shapes.small)`.
- `RiftEmptyState(title, message, icon: Painter, actionLabel: String? = null, onAction: (() -> Unit)? = null)`.
- `RiftErrorState(message, onRetry)`.
- `RiftOfflineBanner(onRetry: (() -> Unit)? = null)`.
- `RiftDataFooter(text)`.

- [ ] **Step 1: Write failing state and navigation tests**

Assert search text changes, segmented selection calls the new index, switch toggles, tabs select, offline banner has a retry action, error state retries, empty state shows its action, and all icon-only/destination controls meet 48dp semantics. Assert skeleton has no visible placeholder text and is marked as loading for accessibility.

- [ ] **Step 2: Run tests to verify failure**

Run: `cd android && ./gradlew :core:designsystem:testDebugUnitTest --tests '*InputsNavigationTest'`
Expected: FAIL on missing APIs.

- [ ] **Step 3: Implement inputs, navigation, and states**

Add `material3-adaptive-navigation-suite` at the BOM-managed version. Implement `NavigationSuiteScaffold` with `NavigationBar`/`NavigationRail` switching automatically. Implement static snackbar/loading/empty/error/offline components from M3 primitives. All states use tokens and localized caller-provided copy.

- [ ] **Step 4: Run tests to verify pass**

Run: `cd android && ./gradlew :core:designsystem:testDebugUnitTest --tests '*InputsNavigationTest'`
Expected: PASS.

- [ ] **Step 5: Commit**

---

### Task 4: Debug-only bilingual Design Catalog

**Files:**
- Create: `android/app/src/debug/kotlin/io/github/riftsense/catalog/DesignCatalogActivity.kt`
- Create: `android/app/src/debug/kotlin/io/github/riftsense/catalog/DesignCatalogScreen.kt`
- Create: `android/app/src/debug/kotlin/io/github/riftsense/catalog/CatalogSection.kt`
- Create: `android/app/src/debug/kotlin/io/github/riftsense/catalog/CatalogLocale.kt`
- Create: `android/app/src/debug/AndroidManifest.xml`
- Create: `android/app/src/debug/res/values/strings.xml`
- Create: `android/app/src/debug/res/values-ar/strings.xml`
- Test: `android/app/src/test/kotlin/io/github/riftsense/catalog/DesignCatalogTest.kt`

**Interfaces:**
- `enum class CatalogSection { Foundations, Actions, Inputs, DataDisplay, States, Overlay }`.
- `enum class CatalogLanguage { English, Arabic }`.
- `DesignCatalogScreen(section: CatalogSection, language: CatalogLanguage, fontScale: Float)` renders one section under `RiftTheme` using localized debug resources and `LocalLayoutDirection`.
- `CatalogLocale(language, fontScale, content)` overrides `LocalContext`, `LocalConfiguration`, `LocalLayoutDirection`, and `LocalDensity`.

- [ ] **Step 1: Write failing catalog tests**

Assert switching English to Arabic changes visible copy and layout direction to RTL; 130% font scale changes density without clipping the catalog title; each section renders required headings and state examples; the catalog exposes controls for section, language, and scale.

- [ ] **Step 2: Run tests to verify failure**

Run: `cd android && ./gradlew :app:testDebugUnitTest --tests '*DesignCatalogTest'`
Expected: FAIL because the catalog does not exist.

- [ ] **Step 3: Implement the catalog**

Add a debug-only activity with no release manifest entry. Build `CatalogSectionContent` pages: Foundations (colors/types/spacing/shapes), Actions (buttons/cards/chips/badges/score/portraits/slots), Inputs (search/segmented/switch/radio/tabs/navigation), Data Display (section headers, tiers, score breakdown, portrait sizes), States (loading/empty/error/offline/data footer), Overlay (panel container, overlay tabs, picker sheet surface, 12sp minimum text). Add English/Arabic debug resources and a small control bar to switch section, language, and scale. Do not add a splash, analytics, or network access.

- [ ] **Step 4: Run catalog tests and debug build**

Run: `cd android && ./gradlew :app:testDebugUnitTest --tests '*DesignCatalogTest' :app:assembleDebug`
Expected: PASS and a launchable debug catalog activity.

- [ ] **Step 5: Commit**

---

### Task 5: Roborazzi goldens, design QA, CI, and docs

**Files:**
- Modify: `android/gradle/libs.versions.toml`
- Modify: `android/build.gradle.kts`
- Modify: `android/app/build.gradle.kts`
- Modify: `android/gradle.properties`
- Create: `android/app/src/test/kotlin/io/github/riftsense/catalog/DesignCatalogScreenshotTest.kt`
- Create: `android/app/src/test/screenshots/*.png`
- Modify: `.github/workflows/android.yml`
- Modify: `docs/OWNER_SETUP.md`, `README.md`, `CHANGELOG.md`, `DECISIONS.md`
- Create: `docs/screenshots/p0_5/*.png`
- Update: `progress.md`

**Interfaces:**
- Roborazzi plugin `io.github.takahirom.roborazzi:1.81.0`; dependencies `roborazzi`, `roborazzi-compose`, `roborazzi-junit-rule`.
- `roborazzi { outputDir.set(file("src/test/screenshots")) }`.
- Screenshot tests capture EN/AR compact 360×800dp, large 412×915dp, 130% font scale, and overlay landscape 800×360dp / 915×412dp.

- [ ] **Step 1: Add Roborazzi and write failing screenshot tests**

Configure the plugin, `@GraphicsMode(GraphicsMode.Mode.NATIVE)`, native pixel copy, and output directory. Write tests for: catalog Foundations EN/AR compact, Actions EN/AR compact, Inputs EN/AR compact, States EN/AR compact, Actions EN large, Actions AR at 130%, overlay panel EN/AR landscape 800×360 and 915×412. Run verify before goldens exist; expect failure on missing references.

- [ ] **Step 2: Record goldens and inspect every image**

Run `./gradlew recordRoborazziDebug`, then read every generated PNG against the §9.13 checklist. Fix token, spacing, RTL, clipping, touch, or contrast failures and record again. Copy final catalog screenshots to `docs/screenshots/p0_5/`.

- [ ] **Step 3: Verify goldens**

Run `./gradlew verifyRoborazziDebug`. Expected: PASS with every image compared.

- [ ] **Step 4: Run the full local gate**

Run: `cd android && ./gradlew --no-daemon clean lint testDebugUnitTest verifyRoborazziDebug assembleDebug`
Expected: BUILD SUCCESSFUL, all unit/screenshot tests pass, lint zero, both APKs built.

- [ ] **Step 5: Update CI and docs**

Add `verifyRoborazziDebug` to the Android workflow and upload comparison images on failure. Update README with P0.5 screenshots, CHANGELOG with the design-system entry and test evidence, DECISIONS with Roborazzi/font/icon decisions, and progress.md with the phase gate. Do not start P1.

- [ ] **Step 6: Commit and push P0.5, then verify GitHub Actions**

Commit the phase, push `main`, wait for the Android workflow to pass, and record the run URL in `progress.md`.

---

## Self-Review

**Spec coverage for P0.5:** color roles, extended colors, typography, Arabic typography, shapes, spacing, elevation conventions, all shared component categories, responsive navigation, loading/empty/error/offline states, overlay panel constraints, bilingual design catalog, screenshot goldens, accessibility/touch targets, and CI verification. P1 data, feature screens, Roborazzi feature goldens, and the final overlay implementation remain later phases.

**Type consistency:** `RiftTheme`, token locals, component APIs, `CatalogLanguage`, `CatalogSection`, and screenshot paths are defined once and reused by later tasks. `RiftSpacing` and `RiftShapeTokens` names match token tests and components.

**Review Focus coverage:** Arabic typography is pinned by token tests and AR goldens; 130% overflow by catalog/scale goldens; touch targets by semantics tests; color-only meaning by component semantics tests; overlay text constraints by the overlay section and landscape goldens.
