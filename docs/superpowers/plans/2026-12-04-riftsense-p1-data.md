# RiftSense P1 Data Pipeline Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the complete offline-first data pipeline, validated seed snapshot, Android data repository, SHA-256 verified sync, and app status integration required by P1.

**Architecture:** A Python pipeline fetches permitted static champion data, merges community seed files, validates JSON schemas and sanity rules, and emits a versioned snapshot with a manifest of SHA-256 hashes. Android bundles that snapshot in assets and can replace it atomically with a downloaded, hash-verified version. Room is not required by the spec; files plus an in-memory index are used for v1.

**Tech Stack:** Python 3.12 + `jsonschema`, Kotlin 2.5.0, kotlinx.serialization 1.13.0, Ktor client 3.6.2, WorkManager 2.12.0, JUnit 4/Robolectric.

**Spec:** `WR-Draft-Coach-SPEC.md` §5, §6 data fields, §13 P1, §15.1 seed rules.

## Global Constraints

- The app never calls upstream sources; only pre-built validated JSON is downloaded.
- Bundle a snapshot so first launch works offline.
- Data is versioned by patch.
- Publish under `/v1/{patch}/...` with `/v1/latest/manifest.json`.
- Validate schema, numeric ranges, champion references, item/rune references, and champion-count drop before publish.
- Never commit Riot images. Image paths may point into the separately published data payload.
- Seed entries are `verified: false` and `source: seed`; UI labels them "Community · unverified".
- Do not invent missing runtime data: missing builds or matchups show "No data yet".
- Champion IDs are lowercase slugs; Arabic names are required for every champion.
- P1 ends with a green app build, all pipeline tests green, offline snapshot load, and safe sync failure behavior.
- Stop at a safe point before 12:00 Cairo. Do not begin P2.

## Review Focus

- **Corrupt/partial downloads:** a hash mismatch, truncated JSON, or interrupted write must leave the previous snapshot active.
- **Offline first launch:** the bundled snapshot must load with no network or cache.
- **Arabic completeness:** every champion must have a non-blank Arabic display name and stable English search aliases.
- **Schema drift:** unknown or missing fields must fail validation with a clear file/field path, not silently disappear.
- **Publishing safety:** generated files must be reproducible enough to compare, and a failed validation must not overwrite the published latest manifest.

---

### Task 1: Python pipeline, schemas, manifest, and validation

**Files:**
- Create: `data-pipeline/requirements.txt`
- Create: `data-pipeline/riftsense_pipeline/__init__.py`
- Create: `data-pipeline/riftsense_pipeline/cli.py`
- Create: `data-pipeline/riftsense_pipeline/champions.py`
- Create: `data-pipeline/riftsense_pipeline/build.py`
- Create: `data-pipeline/riftsense_pipeline/validate.py`
- Create: `data-pipeline/schemas/*.schema.json`
- Create: `data-pipeline/tests/test_pipeline.py`
- Create: `data-pipeline/tests/fixtures/` only where needed.
- Modify: `data-pipeline/README.md`

**Interfaces:**
- CLI: `python -m riftsense_pipeline build --source-url URL --ar-url URL --seed-dir DIR --output DIR [--generated-at ISO8601]`.
- CLI: `python -m riftsense_pipeline validate --data-dir DIR [--schemas DIR]`.
- Output: `v1/{patch}/manifest.json`, `champions.json`, `items.json`, `runes.json`, `spells.json`, `builds/{championId}.json`, `matchups/{role}/{championId}.json`, `tiers/{role}.json`, `ar_names.json`.
- Manifest: `{schemaVersion, patch, generatedAt, files:[{path,sha256,bytes}]}`.
- `validate` exits non-zero and prints every schema/sanity error. `build` writes to a temporary directory and moves into place only after validation.

- [ ] **Step 1: Write failing pipeline tests**

Test manifest hashes match bytes; duplicate champion IDs fail; unknown build item IDs fail; WR range `0.30..0.70` fails outside; champion-count drop >5% fails; missing Arabic name fails; output is not replaced when validation fails; generatedAt is deterministic when passed.

- [ ] **Step 2: Run tests to verify failure**

Run: `cd data-pipeline && python3 -m unittest discover -s tests -v`
Expected: FAIL because the package does not exist.

- [ ] **Step 3: Implement schemas, merge, validation, manifest, atomic publish**

Use `jsonschema` Draft 2020-12. Normalize source `id` to lowercase slug, preserve display names, merge Arabic names and seed overrides, and write deterministic pretty JSON. Validation runs before any rename.

- [ ] **Step 4: Run tests to verify pass**

Run: `cd data-pipeline && python3 -m unittest discover -s tests -v`
Expected: PASS.

- [ ] **Step 5: Commit**

---

### Task 2: Seed data and reproducible snapshot

**Files:**
- Create: `data-pipeline/seed/items.json`
- Create: `data-pipeline/seed/runes.json`
- Create: `data-pipeline/seed/spells.json`
- Create: `data-pipeline/seed/champion_tags.json`
- Create: `data-pipeline/seed/builds.json`
- Create: `data-pipeline/seed/matchups.json`
- Create: `data-pipeline/seed/tiers.json`
- Create: `data-pipeline/seed/ar_names.json`
- Create: `data/SOURCES.md`
- Create: `android/app/src/main/assets/rift-data/` snapshot files
- Test: `data-pipeline/tests/test_seed.py`

**Interfaces:**
- Champion snapshot includes every Wild Rift champion from the static source with `verified:false`, `source:"seed"`, role/lane, image path, English aliases, and Arabic name.
- Items/runes/spells contain real current Wild Rift IDs and EN/AR names from official Riot sources.
- Builds cover a representative seed set (Ahri, Yasuo, Jinx, Thresh, Lee Sin, Garen, Lux, Amumu) per main role; other champions remain valid with no build and must render "No data yet".
- Matchups contain at least five relevant entries per seeded champion/role. Tiers contain one list per role with only seeded champions.
- Snapshot generation is run with a fixed `generatedAt` from `SOURCE_DATE_EPOCH` or an explicit value and copied into `android/app/src/main/assets/rift-data/`.

- [ ] **Step 1: Write seed validation tests**

Assert 143 Wild Rift champions, every Arabic name non-blank, every build item/rune/spell reference resolves, all seed records are unverified, and every seeded champion has one build per main role.

- [ ] **Step 2: Fetch source and write seed files**

Use `https://ry2x.github.io/WildRift-Merged-Champion-Data/data_en_US.json` (MIT project) for static champion identities and `ddragon` `ar_AE` champion data for Arabic names. Record URLs/commit/date in `data/SOURCES.md`. Do not commit images.

- [ ] **Step 3: Build and validate the snapshot**

Run: `cd data-pipeline && python3 -m riftsense_pipeline build ... && python3 -m riftsense_pipeline validate --data-dir dist/v1/7.2d`
Expected: validation passes; snapshot copied to the app assets.

- [ ] **Step 4: Run seed tests**

Run: `cd data-pipeline && python3 -m unittest discover -s tests -v`
Expected: PASS.

- [ ] **Step 5: Commit**

---

### Task 3: Android models, file store, and verified sync

**Files:**
- Modify: `android/gradle/libs.versions.toml`
- Modify: `android/core/model/build.gradle.kts`
- Create: `android/core/model/src/main/kotlin/io/github/riftsense/core/model/DataModels.kt`
- Modify: `android/core/data/build.gradle.kts`
- Create: `android/core/data/src/main/kotlin/io/github/riftsense/core/data/RiftDataRepository.kt`
- Create: `android/core/data/src/main/kotlin/io/github/riftsense/core/data/ManifestVerifier.kt`
- Create: `android/core/data/src/main/kotlin/io/github/riftsense/core/data/SnapshotStore.kt`
- Create: `android/core/data/src/main/kotlin/io/github/riftsense/core/data/DataSyncClient.kt`
- Test: `android/core/data/src/test/kotlin/io/github/riftsense/core/data/ManifestVerifierTest.kt`
- Test: `android/core/data/src/test/kotlin/io/github/riftsense/core/data/SnapshotStoreTest.kt`
- Test: `android/core/data/src/test/kotlin/io/github/riftsense/core/data/DataSyncClientTest.kt`

**Interfaces:**
- `@Serializable` models for manifest, champion, item, rune, spell, build, matchup, tier, and `RiftSnapshot`.
- `ManifestVerifier.verify(file: File, expectedSha256: String): Boolean`.
- `SnapshotStore(context).loadBundled(): RiftSnapshot`, `loadActive(): RiftSnapshot?`, `install(stagingDir, manifest)`.
- `DataSyncClient(httpClient, baseUrl, store).sync(): SyncResult` returns `Updated`, `AlreadyCurrent`, or `KeptPrevious(reason)`.
- On any hash/schema/IO/network failure, keep the existing active snapshot and return `KeptPrevious`; never leave a half-installed version.

- [ ] **Step 1: Write failing data tests**

Test known SHA success/failure, bundled snapshot load, downloaded file replacement, hash mismatch leaves previous version, partial download leaves previous, malformed manifest is rejected, and duplicate champion IDs are rejected.

- [ ] **Step 2: Run tests to verify failure**

Run: `cd android && ./gradlew :core:data:testDebugUnitTest`
Expected: FAIL on missing models/repository.

- [ ] **Step 3: Implement models, store, and sync**

Use kotlinx.serialization with `ignoreUnknownKeys=false`. Ktor 3.6.2 with OkHttp engine and MockEngine in tests. Store snapshots under `filesDir/rift-data/v1/{patch}` and active pointer in `filesDir/rift-data/active.json`; install by temp directory + atomic rename. Parse the bundled asset once on first load.

- [ ] **Step 4: Run tests to verify pass**

Run: `cd android && ./gradlew :core:data:testDebugUnitTest`
Expected: PASS.

- [ ] **Step 5: Commit**

---

### Task 4: App status, startup sync, and WorkManager

**Files:**
- Create: `android/app/src/main/kotlin/io/github/riftsense/RiftSenseApplication.kt`
- Create: `android/app/src/main/kotlin/io/github/riftsense/DataSyncWorker.kt`
- Modify: `android/app/src/main/AndroidManifest.xml`
- Modify: `android/app/src/main/kotlin/io/github/riftsense/MainActivity.kt`
- Modify: `android/app/src/main/kotlin/io/github/riftsense/RiftSenseApp.kt`
- Test: `android/app/src/test/kotlin/io/github/riftsense/DataStatusTest.kt`

**Interfaces:**
- `RiftSenseApplication` initializes `RiftData` and schedules a unique daily `DataSyncWorker` with network connected.
- App shell exposes patch, champion count, and "Community data" source; on sync failure it keeps the bundled snapshot and shows a non-blocking offline banner.
- No INTERNET permission is added until the sync feature needs it; add only `INTERNET` and `ACCESS_NETWORK_STATE`.
- Missing build data is represented as "No data yet", never fabricated at runtime.

- [ ] **Step 1: Write failing app status tests**

Assert bundled snapshot loads without network, status text includes patch and champion count, failed sync leaves the previous count, and the app remains usable offline.

- [ ] **Step 2: Run tests to verify failure**

Run: `cd android && ./gradlew :app:testDebugUnitTest --tests '*DataStatusTest'`
Expected: FAIL.

- [ ] **Step 3: Implement application, worker, and status UI**

Show a small data-status footer under the shell (`Patch 7.2d · 143 champions · Community`) and an offline banner when the last sync failed. Keep the screen glanceable; no champion list is added until P2.

- [ ] **Step 4: Run tests to verify pass**

Run: `cd android && ./gradlew :app:testDebugUnitTest --tests '*DataStatusTest'`
Expected: PASS.

- [ ] **Step 5: Commit**

---

### Task 5: Publish workflow, documentation, and phase gate

**Files:**
- Create: `.github/workflows/data.yml`
- Create: `data-pipeline/publish.py` or equivalent CLI subcommand
- Modify: `.github/workflows/android.yml` if data validation is needed
- Modify: `README.md`, `CHANGELOG.md`, `DECISIONS.md`, `OPEN_QUESTIONS.md`, `docs/OWNER_SETUP.md`, `data/README.md`
- Update: `progress.md`

**Interfaces:**
- Data workflow runs on `data/**`, `data-pipeline/**`, and weekly schedule; validates, builds, and publishes to `gh-pages` only after green tests.
- Android CI validates the bundled snapshot and runs all data/app tests.
- Owner instructions cover enabling Pages and the weekly publish schedule.

- [ ] **Step 1: Add publish workflow and CI checks**

Run pipeline tests and validation in CI. Publish `dist` to `gh-pages` on main and scheduled runs. Do not expose secrets or overwrite `latest` on failure.

- [ ] **Step 2: Run the full local gate**

Run pipeline tests, `./gradlew clean lint testDebugUnitTest verifyRoborazziDebug assembleDebug`, and snapshot validation. Expected: all pass; app opens offline from bundled data.

- [ ] **Step 3: Manual Android check**

Install the debug APK, disable network, relaunch, and confirm patch/champion-count status. Record screenshot in `docs/screenshots/p1/`.

- [ ] **Step 4: Update docs and progress**

Record seed coverage limitations explicitly: 143 champion identities, 8 fully seeded builds, remaining builds deferred to community data before P2 sign-off. Do not claim full F1 build coverage.

- [ ] **Step 5: Commit, push, and verify CI**

Push P1, wait for Android and Data workflows, and update `progress.md` with run URLs. Stop before P2.

---

## Self-Review

**Spec coverage:** §5 sources, schemas, pipeline, validation, publishing, app sync, bundled snapshot, seed data and source labels; §13 P1; §15 data mode/community-only/hosting/schedule; no runtime source calls; offline-first; no Riot images. Full build coverage for all 143 champions is explicitly deferred and must not be represented as done.

**Type consistency:** Python emits the same JSON field names consumed by Kotlin `@Serializable` models. `RiftSnapshot` is the single in-memory shape. Sync result types are shared by app status and tests.

**Review Focus coverage:** hash/partial/atomic install tests, bundled offline test, Arabic completeness test, schema/sanity failure tests, and publishing safety tests are assigned to Tasks 1–5.
