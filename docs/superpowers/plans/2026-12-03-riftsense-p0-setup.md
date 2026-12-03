# RiftSense P0 Setup Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Create a buildable, tested, bilingual Android monorepo skeleton for RiftSense with the module layout, toolchain, CI, and documentation required by P0.

**Architecture:** A monorepo with the Gradle/Android project under `android/` and shared repository assets at the root. The app is a single Compose activity backed by `:core:designsystem`; empty feature modules establish boundaries now so later phases add implementation without restructuring. GitHub identity and hosting URLs derive from two Gradle properties with safe placeholders.

**Tech Stack:** Kotlin 2.5.0, Android Gradle Plugin 9.5.3, Gradle 9.9.3, JDK 17/21, Compose BOM 2026.12.00, Material 3 1.5.0, JUnit 4.13.2, Robolectric 4.18.1, GitHub Actions.

**Spec:** `WR-Draft-Coach-SPEC.md`

## Global Constraints

- App name: **RiftSense**; tagline: **Draft companion for Wild Rift**.
- Primary platform: native Android. PWA is phase P8 and is not started here.
- `minSdk = 26`; `compileSdk = 37` with SDK extension 2 (platform 37.2); `targetSdk = 37`; JDK 17 minimum.
- Package: `io.github.<OWNER_GITHUB lowercased>.riftsense`; replace invalid package characters with `_`.
- Placeholder identity until the owner supplies values: `OWNER_GITHUB=CHANGE_ME`, `REPO_NAME=riftsense`.
- English and Arabic from day one, with RTL support.
- Dark Material 3 theme; seed `#2EC4B6`; dynamic color OFF.
- No Riot images, logos, or game data are committed.
- No analytics, ads, Google Play Services, account login, or Riot account connection.
- No git mutation (init, commit, push, tag) without explicit confirmation.
- No secrets in the repository.
- Every phase ends with a green build, passing tests, a `CHANGELOG.md` entry, and a manual verification note.

## File Structure

```text
.
├── .github/workflows/android.yml       # CI: build, lint, unit tests, data validation placeholder
├── .gitignore                          # Android, Gradle, IDE, local SDK, secrets
├── LICENSE                             # MIT for code
├── README.md                           # EN overview, setup, status, disclaimer
├── CHANGELOG.md                        # User-visible phase history
├── DECISIONS.md                        # Autonomous implementation decisions
├── OPEN_QUESTIONS.md                   # Non-blocking unknowns
├── docs/OWNER_SETUP.md                 # GitHub/release actions only the owner can take
├── docs/RIOT_DISCLAIMER.md             # Exact Riot fan-project disclaimer
├── data/README.md                      # CC BY-SA data licence and empty-state explanation
├── data/LICENSE                        # CC BY-SA 4.0 licence reference/text
├── data-pipeline/README.md             # P1 placeholder; no implementation yet
├── android/
│   ├── settings.gradle.kts             # Includes app, core, feature, and fake-game modules
│   ├── build.gradle.kts                # Root plugin declarations
│   ├── gradle.properties               # Owner/repo properties, AndroidX, JVM memory
│   ├── gradle/libs.versions.toml       # Single version catalog
│   ├── gradle/wrapper/*                # Gradle 9.9.3 wrapper
│   ├── gradlew, gradlew.bat
│   ├── app/                            # Single Compose activity, app config, tests
│   ├── core/model/                     # Pure Kotlin JVM library
│   ├── core/engine/                    # Pure Kotlin JVM library
│   ├── core/data/                      # Android library placeholder
│   ├── core/designsystem/              # Theme and shared UI tokens
│   ├── feature/champions/              # Android library placeholder
│   ├── feature/draft/                  # Android library placeholder
│   ├── feature/overlay/                # Android library placeholder
│   └── tools/fakegame/                 # Debug-only standalone Android app
└── pwa/README.md                       # Deferred to P8
```

## Review Focus

- **Repository identity changes:** changing `OWNER_GITHUB` must predictably update application ID, namespace, repository/issue URLs, and package name without hidden hard-coded `change_me` values.
- **Arabic layout:** Arabic resources must exist, be complete for P0 strings, and place the root layout in RTL without clipping.
- **Locale fallback:** an unsupported system locale must fall back to English rather than crash or show blank text.
- **Missing Android SDK:** a fresh checkout must explain the exact SDK packages needed, and CI must install/build without relying on a developer machine.
- **Offline first launch:** P0 must not perform network calls; later data sync is opt-in and failure-tolerant.

---

### Task 1: Repository foundation and Gradle toolchain

**Files:**
- Create: `.gitignore`
- Create: `LICENSE`
- Create: `android/settings.gradle.kts`
- Create: `android/build.gradle.kts`
- Create: `android/gradle.properties`
- Create: `android/gradle/libs.versions.toml`
- Create: `android/gradle/wrapper/gradle-wrapper.properties`
- Create: `android/gradlew`
- Create: `android/gradlew.bat`
- Create: `android/gradle/wrapper/gradle-wrapper.jar`

**Interfaces:**
- Consumes: none.
- Produces: Gradle project name `RiftSense`, version catalog aliases, and module paths used by every later task.
- Produces: `OWNER_GITHUB`, `REPO_NAME` Gradle properties with defaults `CHANGE_ME` and `riftsense`.
- Produces: helper functions in the root build script conceptually `normalizeOwner(value: String): String` and `packageName(owner: String): String`; implement them once in `android/build.gradle.kts` and reuse through extra properties if Gradle permits, otherwise repeat the two-line normalization in app build config with a test pinning output.

- [ ] **Step 1: Create `.gitignore` and `LICENSE`**

Ignore `.gradle/`, `**/build/`, `local.properties`, `.idea/`, `*.iml`, `.DS_Store`, `*.jks`, `*.keystore`, `keystore.properties`, `.env*`, `.local/`, and captured APK/AAB outputs. Use the standard MIT licence text with `Copyright (c) 2026 Muhammad Attia`.

- [ ] **Step 2: Create `settings.gradle.kts` and root `build.gradle.kts`**

`settings.gradle.kts` declares `pluginManagement` and `dependencyResolutionManagement` with `google()`, `mavenCentral()`, `gradlePluginPortal()`, `repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)`, root name `RiftSense`, and includes exactly these projects:

```kotlin
include(":app")
include(":core:model")
include(":core:engine")
include(":core:data")
include(":core:designsystem")
include(":feature:champions")
include(":feature:draft")
include(":feature:overlay")
include(":tools:fakegame")
```

The root build file declares AGP application/library, Kotlin JVM, Kotlin Compose, and Kotlin serialization plugins with `apply false`. Serialization is declared for later phases but not applied in P0 modules.

- [ ] **Step 3: Create `gradle.properties` and version catalog**

`android/gradle.properties` contains:

```properties
OWNER_GITHUB=CHANGE_ME
REPO_NAME=riftsense
org.gradle.jvmargs=-Xmx2g -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configuration-cache=true
android.useAndroidX=true
android.nonTransitiveRClass=true
kotlin.code.style=official
```

The catalog pins: `agp = "9.5.3"`, `kotlin = "2.5.0"`, `composeBom = "2026.12.00"`, `activityCompose = "1.13.0"`, `coreKtx = "1.19.1"`, `junit = "4.13.2"`, `robolectric = "4.18.1"`. Add aliases for Compose UI, Material 3, tooling preview, UI test JUnit 4, JUnit, and Robolectric. Do not add Hilt, Room, Ktor, Coil, WorkManager, or presentation libraries in P0.

- [ ] **Step 4: Generate the Gradle 9.9.3 wrapper**

Run a temporary Gradle 9.9.3 distribution's `gradle wrapper --gradle-version 9.9.3 --distribution-type bin` inside `android/`, then verify `gradlew --version` prints Gradle 9.9.3, Kotlin 2.2.x or newer bundled by Gradle, and JVM 21. Ensure wrapper scripts are executable.

- [ ] **Step 5: Verify the empty project configures**

Run: `cd android && ./gradlew projects`
Expected: all nine modules listed; no unresolved plugins or version-catalog errors.

- [ ] **Step 6: Checkpoint**

Run `git status` only if a repository exists; do not initialize or commit. Record any Gradle compatibility fallback in `DECISIONS.md`.

---

### Task 2: Android modules and debug-only fake game shell

**Files:**
- Create: `android/app/build.gradle.kts`
- Create: `android/app/src/main/AndroidManifest.xml`
- Create: `android/core/model/build.gradle.kts`
- Create: `android/core/engine/build.gradle.kts`
- Create: `android/core/data/build.gradle.kts`
- Create: `android/core/data/src/main/AndroidManifest.xml`
- Create: `android/core/designsystem/build.gradle.kts`
- Create: `android/core/designsystem/src/main/AndroidManifest.xml`
- Create: `android/feature/champions/build.gradle.kts`
- Create: `android/feature/champions/src/main/AndroidManifest.xml`
- Create: `android/feature/draft/build.gradle.kts`
- Create: `android/feature/draft/src/main/AndroidManifest.xml`
- Create: `android/feature/overlay/build.gradle.kts`
- Create: `android/feature/overlay/src/main/AndroidManifest.xml`
- Create: `android/tools/fakegame/build.gradle.kts`
- Create: `android/tools/fakegame/src/main/AndroidManifest.xml`
- Create: placeholder Kotlin package-info-equivalent files where source is needed.

**Interfaces:**
- Consumes: catalog and plugin declarations from Task 1.
- Produces: `:core:model` and `:core:engine` as pure Kotlin/JVM libraries with Java toolchain 17.
- Produces: `:app` depending on `:core:designsystem`, `:core:model`, `:core:engine`, and all feature modules.
- Produces: `:tools:fakegame` as a separate application with application ID `<appId>.fakegame` and label `RiftSense Fake Game`; it must never be a dependency of `:app`.
- Produces: `BuildConfig` fields `OWNER_GITHUB`, `REPO_NAME`, `APP_ID`, `REPOSITORY_URL`, `ISSUES_URL`, `DATA_BASE_URL`.
- Ruling during execution: the internal namespace is fixed at `io.github.riftsense`; only the public application ID is owner-derived. This avoids a source-package rename when the owner value changes.

- [ ] **Step 1: Configure the application module**

Set `namespace` and `applicationId` from normalized `OWNER_GITHUB`, `compileSdk = 37`, `targetSdk = 37`, `minSdk = 26`, version code 1, version name `0.1.0`. Enable Compose and BuildConfig. Use JDK 17 bytecode while running Gradle on JDK 21. Add test options `unitTests.isIncludeAndroidResources = true`.

Set the manifest to a single exported `MainActivity`, no internet permission, `android:supportsRtl="true"`, `android:theme="@style/Theme.RiftSense"`, and `android:allowBackup="false"` for P0. Use a minimal splash-compatible platform theme so no third-party splash dependency is required.

- [ ] **Step 2: Configure core and feature modules**

`:core:model` and `:core:engine` use `kotlin("jvm")`, toolchain 17, JUnit 4.13.2. `:core:data`, `:core:designsystem`, and all three feature modules use `com.android.library`, `minSdk = 26`, Compose enabled, and JDK 17 target. They contain no business logic yet. The feature modules depend on `:core:model` and `:core:engine`; only `:app` composes them.

`:core:designsystem` depends on Compose BOM, Material 3, and UI tooling preview. `:feature:draft` and `:feature:overlay` may depend on `:core:designsystem` so their future UI shares tokens.

- [ ] **Step 3: Configure the fake game application**

Use `com.android.application`, application ID derived from the main application ID plus `.fakegame`, `minSdk = 26`, `targetSdk = 37`, and a manifest with no permissions. Its activity is a simple landscape `TextView`/Compose placeholder for now. Add it to CI's debug assemble target only.

- [ ] **Step 4: Verify all modules build empty**

Run: `cd android && ./gradlew assembleDebug assembleDebugAndroidTest`
Expected: `BUILD SUCCESSFUL`; app and fake-game debug APKs exist; no release artifacts are produced.

- [ ] **Step 5: Checkpoint**

No git operation. Update `CHANGELOG.md` entry only after final verification.

---

### Task 3: Material 3 shell and bilingual resources

**Files:**
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/theme/Color.kt`
- Create: `android/core/designsystem/src/main/kotlin/io/github/riftsense/core/designsystem/theme/Theme.kt`
- Create: `android/core/designsystem/src/main/res/values/themes.xml`
- Create: `android/app/src/main/kotlin/io/github/change_me/riftsense/MainActivity.kt`
- Create: `android/app/src/main/kotlin/io/github/change_me/riftsense/RiftSenseApp.kt`
- Create: `android/app/src/main/res/values/strings.xml`
- Create: `android/app/src/main/res/values-ar/strings.xml`
- Create: `android/app/src/main/res/values/themes.xml`
- Create: `android/app/src/main/res/values-ar/themes.xml` only if locale-specific theme values are required; otherwise omit.
- Create: resource files under `android/app/src/main/res/values/` and `values-ar/` for app name and tagline.

**Interfaces:**
- Consumes: Compose BOM and Material 3 from Task 2.
- Produces: `io.github.riftsense.core.designsystem.theme.RiftTheme(content: @Composable () -> Unit)` with dark Material 3 colors matching the spec’s P0 subset; P0.5 will replace it with the complete token, typography, shape, spacing, and component system.
- Produces: `MainActivity` that calls `enableEdgeToEdge()`, sets content inside `RiftTheme`, and renders `RiftSenseApp`.
- Produces: `RiftSenseApp` rendering centered app name and tagline only; no navigation, buttons, data, or network.

- [ ] **Step 1: Create the P0 Material 3 theme**

Implement `darkColorScheme` using the exact seed-derived primary roles from §9.3: primary `#81D5CA`, onPrimary `#003732`, primaryContainer `#005049`, onPrimaryContainer `#9DF2E6`, background/surface `#0E1514`, onBackground/onSurface `#DDE4E2`, surfaceVariant `#3F4947`, onSurfaceVariant `#BEC9C6`, outline `#899390`, outlineVariant `#3F4947`. Put every color in `:core:designsystem`; no color literals in `:app`. Typography remains Material 3 defaults in P0. No dynamic color, no light theme.

- [ ] **Step 2: Add localized strings**

English:

```xml
<string name="app_name">RiftSense</string>
<string name="app_tagline">Draft companion for Wild Rift</string>
<string name="language_name_english">English</string>
<string name="language_name_arabic">العربية</string>
```

Arabic tagline: `رفيق الاختيار في Wild Rift`. Keep the product name `RiftSense` in Latin script, matching the brand decision; Arabic UI text uses clear MSA. Do not add English text as a literal in Kotlin.

- [ ] **Step 3: Implement the shell**

`MainActivity` uses `ComponentActivity`, calls `enableEdgeToEdge()`, and sets `RiftSenseApp`. Apply `Modifier.safeDrawingPadding()` and a `Surface` using `MaterialTheme.colorScheme.background`. The app renders a column with `app_name` as `headlineMedium` and `app_tagline` as `bodyLarge`, centered, with no scrolling needed. Include content descriptions only where non-text semantics are present; none are present yet.

- [ ] **Step 4: Verify both locales manually in Robolectric-backed tests**

Add `android/app/src/test/kotlin/io/github/change_me/riftsense/LocalizationTest.kt` using Robolectric 4.18.1 and JUnit 4. It must assert:

```kotlin
@Test fun englishResourcesUseEnglishCopy()
@Test fun arabicResourcesUseArabicCopy()
@Test fun arabicLocaleSetsRtlLayoutDirection()
@Test fun unsupportedLocaleFallsBackToEnglish()
```

Use `RuntimeEnvironment.setQualifiers("+ar-rEG")` for Arabic and a locale such as `+fr-FR` for fallback. The RTL test composes `RiftSenseApp()` in a `createComposeRule` and asserts `LocalLayoutDirection.current == LayoutDirection.Rtl`. Avoid screenshot assertions in P0; screenshot goldens begin in P0.5.

- [ ] **Step 5: Run the tests**

Run: `cd android && ./gradlew :app:testDebugUnitTest --tests '*LocalizationTest'`
Expected: all four tests pass.

- [ ] **Step 6: Checkpoint**

No git operation. Record the temporary P0 theme decision in `DECISIONS.md`; note that P0.5 replaces it with the complete design system.

---

### Task 4: Repository configuration contract and tests

**Files:**
- Create: `android/app/src/main/kotlin/io/github/change_me/riftsense/AppConfig.kt`
- Create: `android/app/src/test/kotlin/io/github/change_me/riftsense/AppConfigTest.kt`
- Create: `android/app/src/main/res/xml/backup_rules.xml` only if backup remains enabled; otherwise omit.
- Create: `android/app/src/main/res/xml/data_extraction_rules.xml` only if target 31+ backup rules are required; otherwise omit.
- Modify: `android/app/build.gradle.kts`

**Interfaces:**
- Consumes: `BuildConfig` fields from Task 2.
- Produces: `object AppConfig` with `ownerGithub: String`, `repoName: String`, `repositoryUrl: String`, `issuesUrl: String`, `dataBaseUrl: String`, and `packageName: String`. All values are derived from BuildConfig; no `CHANGE_ME` fallback is hidden in Kotlin. `repositoryUrl` is `https://github.com/{owner}/{repo}`. `issuesUrl` is `{repositoryUrl}/issues`. `dataBaseUrl` is `https://{owner}.github.io/{repo}/v1/`.

- [ ] **Step 1: Write the failing contract test**

Test that with default placeholders the values are exactly:

```kotlin
assertEquals("CHANGE_ME", AppConfig.ownerGithub)
assertEquals("riftsense", AppConfig.repoName)
assertEquals("https://github.com/CHANGE_ME/riftsense", AppConfig.repositoryUrl)
assertEquals("https://github.com/CHANGE_ME/riftsense/issues", AppConfig.issuesUrl)
assertEquals("https://CHANGE_ME.github.io/riftsense/v1/", AppConfig.dataBaseUrl)
assertEquals("io.github.change_me.riftsense", AppConfig.packageName)
```

Also test owner normalization separately by extracting a pure helper into the Gradle build only if a JVM test can access it; otherwise pin the normalized package in `AppConfigTest` and document the property rule in `docs/OWNER_SETUP.md`.

- [ ] **Step 2: Run the test to verify it fails**

Run: `cd android && ./gradlew :app:testDebugUnitTest --tests '*AppConfigTest'`
Expected: FAIL because `AppConfig` does not exist.

- [ ] **Step 3: Implement BuildConfig generation and `AppConfig`**

Derive normalized owner with `lowercase().replace(Regex("[^a-z0-9_]"), "_")` in the app build script. Set BuildConfig fields with properly escaped string literals. Generate URLs from the normalized owner and repo name. Implement `AppConfig` as a thin `object` over `BuildConfig`; URL composition lives there and is unit tested.

- [ ] **Step 4: Run the test to verify it passes**

Run: `cd android && ./gradlew :app:testDebugUnitTest --tests '*AppConfigTest'`
Expected: PASS.

- [ ] **Step 5: Checkpoint**

No git operation. Document in `docs/OWNER_SETUP.md` that changing `OWNER_GITHUB` and `REPO_NAME` requires re-running Gradle and updating the fixed Kotlin source package path until a rename script is added.

---

### Task 5: CI, documentation, and P0 verification

**Files:**
- Create: `.github/workflows/android.yml`
- Create: `README.md`
- Create: `CHANGELOG.md`
- Create: `DECISIONS.md`
- Create: `OPEN_QUESTIONS.md`
- Create: `docs/OWNER_SETUP.md`
- Create: `docs/RIOT_DISCLAIMER.md`
- Create: `data/README.md`
- Create: `data/LICENSE`
- Create: `data-pipeline/README.md`
- Create: `pwa/README.md`

**Interfaces:**
- Consumes: all previous tasks.
- Produces: CI runs `./gradlew lint testDebugUnitTest assembleDebug` in `android/` on JDK 21 for pushes and pull requests, with Gradle caching and no secrets.
- Produces: README instructions for Windows/macOS/Linux, Android SDK packages `platforms;android-37.2` and `build-tools;37.0.0`, and the local verification command.
- Produces: owner setup document listing GitHub repository creation, Pages enablement, signing-key creation, and real-device testing as manual steps only.

- [ ] **Step 1: Create CI**

Workflow triggers on push and pull request. Set `permissions: contents: read`, `actions/checkout` latest stable, `actions/setup-java` Temurin 21, `gradle/actions/setup-gradle` latest stable, then run `./gradlew --no-daemon lint testDebugUnitTest assembleDebug` with `working-directory: android`. Upload test reports on failure. Do not include release signing or secrets.

- [ ] **Step 2: Write documentation**

`README.md` includes: project purpose, current phase/status, feature roadmap summary, design principles, build prerequisites, build/test commands, localization notes, data policy, privacy, contributing placeholders, Riot disclaimer link, and licence summary. Include the exact Riot fan-project disclaimer from the official Legal Jibber Jabber page in `docs/RIOT_DISCLAIMER.md` and link it from the README; do not paraphrase it.

`docs/OWNER_SETUP.md` includes the five manual steps from §16, the property values to set, the exact placeholder values, and what remains blocked until each step is done. `DECISIONS.md` records the toolchain choices and any fallbacks with date and reason. `OPEN_QUESTIONS.md` records only non-blocking items. `CHANGELOG.md` has an `Unreleased` section with P0 setup. `data/README.md` explains CC BY-SA 4.0 and that no data ships yet. `data/LICENSE` references the canonical CC BY-SA 4.0 legal text. `data-pipeline/README.md` states P1 is not started. `pwa/README.md` states P8 is deferred.

- [ ] **Step 3: Run the complete local verification**

Run:

```bash
cd android
./gradlew --no-daemon clean lint testDebugUnitTest assembleDebug
```

Expected: `BUILD SUCCESSFUL`; lint has no errors; all unit tests pass; app debug APK and fake-game debug APK exist.

- [ ] **Step 4: Verify acceptance manually**

Start an emulator only if one is available. Install the debug APK and confirm the centered localized shell appears in English and Arabic, including RTL layout. If no emulator is available, record that limitation in `OPEN_QUESTIONS.md` and rely on Robolectric locale tests. Do not claim a device run without evidence.

- [ ] **Step 5: Record the manual verification note**

Add a short P0 demo note to `CHANGELOG.md` or `docs/PHASE_NOTES.md` describing the commands and expected output. Do not claim tests passed unless the command output is present.

- [ ] **Step 6: Final checkpoint**

No git initialization, commit, push, tag, or release without explicit owner confirmation. Report created files, test output, unresolved placeholders, and the next phase (P0.5 design system).

---

## Self-Review

**Spec coverage for P0:** repository/modules, version-catalog toolchain, Gradle wrapper, JDK/SDK floors, app name/config properties, buildable empty app, EN/AR localization and RTL skeleton, lint, CI on every push/PR, `CHANGELOG.md`, `README.md`, manual verification note, owner setup placeholders, open questions/decisions. P0.5 visual system, P1 data, and all feature work are intentionally deferred to separate phase plans.

**Type consistency:** `AppConfig` fields are the only configuration surface later phases consume; tests pin their names and values. `RiftTheme` is the only theme entry point. `:core:engine` remains pure JVM. `:tools:fakegame` is never a production dependency.

**Review Focus coverage:** package/URL derivation is pinned by `AppConfigTest`; Arabic copy and RTL are pinned by `LocalizationTest`; unsupported-locale fallback is pinned by a test; SDK prerequisites are documented; network is absent in P0, leaving offline behavior testable in P1.
