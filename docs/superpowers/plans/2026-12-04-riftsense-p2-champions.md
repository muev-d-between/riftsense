# RiftSense P2 — Champions & Tier List Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship F1 (champion database + detail) and F2 (tier list) on a fully covered, reviewed seed snapshot.

**Architecture:** The Python pipeline expands seed builds, matchups, tiers, and tags to every champion/role, and refuses to publish if coverage is incomplete. The Android `:feature:champions` module exposes a pure `ChampionCatalog` plus three Compose screens; the app module owns navigation and data loading.

**Tech Stack:** Python 3.12 + jsonschema, Kotlin 2.5, Compose Material 3, Robolectric + Roborazzi, Ktor/WorkManager (already present).

**Spec:** `WR-Draft-Coach-SPEC.md` §4 F1/F2, §5.3–5.6, §9.11, §15.1.

## Global Constraints

- All seeded records stay `verified: false`, `source: "seed"`.
- Data licence is CC BY-SA 4.0; no scraped build-site content or Riot images.
- Every champion has tags, at least one build, and a tier entry; every champion/role pair has a build, 5 matchups, and tier membership.
- Search must match English, Arabic, aliases, id, role, and class; 143 champions must filter in < 50 ms.
- Patch is `7.3g`; snapshot stays offline-first and SHA-256 verified.
- UI: dark Material 3 only, no hard-coded colors/sizes in feature modules, EN + AR, RTL-safe.

## Review Focus

- A champion with three roles must show a valid build, matchups, and tier in each role.
- Arabic search must match `آري` when the user types `أري` or `اري`.
- A missing build must never crash the detail screen; it shows an honest empty state.
- Tier lists must not silently drop champions with multiple roles.
- Long champion names in Arabic must not clip in list rows or tier tiles.

---

### Task 1: Seed coverage generator

**Files:**
- Create: `data-pipeline/tools/generate_seed.py`
- Modify: `data-pipeline/seed/champion_tags.json`
- Modify: `data-pipeline/seed/builds.json`
- Modify: `data-pipeline/seed/matchups.json`
- Modify: `data-pipeline/seed/tiers.json`
- Test: `data-pipeline/tests/test_seed.py`

**Interfaces:**
- Produces: deterministic JSON files consumed by `assemble_snapshot`; no runtime API.
- Profiles are `dict[str, Profile]` where `Profile(signature_item, damage, range, skill_order, spells_override, tags_override)`.

- [ ] Write `generate_seed.py` with archetype tables, per-champion signature items, deterministic matchup selection, and full tier assignment.
- [ ] Add `--output` and `--check`; `--check` fails if committed files differ from regeneration.
- [ ] Regenerate all four seed files.
- [ ] Add pipeline tests: every champion has tags; every champion/role has build, 5 matchups, tier membership; generator is deterministic.
- [ ] Run `python3 -m unittest discover -s tests -v`.
- [ ] Commit.

### Task 2: Pipeline coverage gate

**Files:**
- Modify: `data-pipeline/riftsense_pipeline/build.py`
- Test: `data-pipeline/tests/test_pipeline.py`

**Interfaces:**
- Produces: `BuildError` when a champion lacks tags/build/tier or a role lacks build/matchup/tier.

- [ ] Add `_validate_coverage(champions, files)` after assembly.
- [ ] Add failing tests for a missing tag, missing build, missing matchup, and missing tier entry.
- [ ] Implement the gate.
- [ ] Rebuild `dist/v1/7.3g` and bundled assets.
- [ ] Run all pipeline tests + `validate`.
- [ ] Commit.

### Task 3: Champion catalog logic

**Files:**
- Create: `android/feature/champions/src/main/kotlin/io/github/riftsense/feature/champions/ChampionCatalog.kt`
- Test: `android/feature/champions/src/test/kotlin/io/github/riftsense/feature/champions/ChampionCatalogTest.kt`
- Modify: `android/feature/champions/build.gradle.kts` (JUnit)

**Interfaces:**
- `class ChampionCatalog(snapshot: RiftSnapshot)`
- `fun search(query: String, role: String?, className: String?): List<Champion>`
- `fun tierFor(id: String, role: String): String?`
- `fun buildFor(id: String, role: String): Build?`
- `fun matchupsFor(id: String, role: String): MatchupFile?`
- `fun localize(name: LocalizedName): String` (reads `Locale`)

- [ ] Write tests for English/Arabic/alias search, role/class filters, multi-role tiers, missing build.
- [ ] Implement normalized search (Arabic alef/ya/ta-marbuta folding) and lookup helpers.
- [ ] Run `:feature:champions:testDebugUnitTest`.
- [ ] Commit.

### Task 4: Champion list screen

**Files:**
- Create: `android/feature/champions/src/main/kotlin/io/github/riftsense/feature/champions/ChampionListScreen.kt`
- Create: `android/feature/champions/src/main/res/values/strings.xml`
- Create: `android/feature/champions/src/main/res/values-ar/strings.xml`
- Test: `android/app/src/test/kotlin/io/github/riftsense/champions/ChampionScreensTest.kt`

**Interfaces:**
- `@Composable fun ChampionListScreen(catalog: ChampionCatalog, onChampionClick: (String) -> Unit)`

- [ ] Add search field, role filter row, class filter row, list with portrait/name/roles/tier.
- [ ] Add empty state for no matches.
- [ ] Write Compose test: Arabic query finds Ahri; role filter hides others.
- [ ] Commit.

### Task 5: Champion detail screen

**Files:**
- Create: `android/feature/champions/src/main/kotlin/io/github/riftsense/feature/champions/ChampionDetailScreen.kt`
- Test: `android/app/src/test/kotlin/io/github/riftsense/champions/ChampionDetailTest.kt`

**Interfaces:**
- `@Composable fun ChampionDetailScreen(catalog, championId, initialRole, onBack)`

- [ ] Header with 96 dp portrait, name, role segmented selector, tier + unverified badges.
- [ ] Tabs Build / Matchups / Tips; Build sections in spec order; matchups best/worst; tips empty state.
- [ ] Missing build shows empty state with no crash.
- [ ] Compose test: build items render; role switch changes tier/build.
- [ ] Commit.

### Task 6: Tier list screen

**Files:**
- Create: `android/feature/champions/src/main/kotlin/io/github/riftsense/feature/champions/TierListScreen.kt`
- Modify: `android/core/designsystem/.../Inputs.kt` (scrollable segmented selector)
- Test: `android/app/src/test/kotlin/io/github/riftsense/champions/TierListTest.kt`

**Interfaces:**
- `@Composable fun TierListScreen(catalog, onChampionClick)`

- [ ] Add scrollable role selector and S+→D sections with wrapping tiles.
- [ ] Show patch + generatedAt footer.
- [ ] Test all five roles render and every champion tile is present.
- [ ] Commit.

### Task 7: App shell, home, navigation

**Files:**
- Modify: `android/app/src/main/kotlin/io/github/riftsense/MainActivity.kt`
- Modify: `android/app/src/main/kotlin/io/github/riftsense/RiftSenseApp.kt`
- Modify: `android/app/src/main/res/values/strings.xml`
- Modify: `android/app/src/main/res/values-ar/strings.xml`
- Test: `android/app/src/test/kotlin/io/github/riftsense/NavigationTest.kt`

**Interfaces:**
- `RiftSenseApp(snapshot, dataStatus, loading, error, onRetry, onOpenChampions, onOpenTierList, onBackHome)`

- [ ] Load snapshot once in `MainActivity`; keep bundled fallback.
- [ ] Bottom navigation Home / Champions / Tier list; detail hides bottom bar and uses back.
- [ ] Home quick-action cards.
- [ ] Tests: open Champions, open Tier list, back from detail.
- [ ] Commit.

### Task 8: Goldens, device proof, docs, CI

**Files:**
- Create: `android/app/src/test/kotlin/io/github/riftsense/champions/ChampionsScreenshotTest.kt`
- Modify: `README.md`, `CHANGELOG.md`, `DECISIONS.md`, `progress.md`, `OPEN_QUESTIONS.md`
- Output: `docs/screenshots/p2/*.png`

- [ ] Record EN + AR goldens for list, detail, tier list.
- [ ] Run full gate: pipeline tests + validation, `clean lint testDebugUnitTest verifyRoborazziDebug assembleDebug`.
- [ ] Install on API 37, capture list/detail/tier screenshots.
- [ ] Push; verify Android + Data workflows and live Pages snapshot.
- [ ] Stop at P2; do not start P3.
