# v1 Feature Expansion Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add offline Wild Rift champion portraits, show the full draft estimate/composition results in the overlay, and run the F8 capture spike before deciding whether live scan ships in `v1.0.0`.

**Architecture:** The Python pipeline downloads official Chinese Wild Rift head icons, converts them to 128 px WebP, and includes them in the hashed snapshot and Android assets. The overlay reuses `DraftAnalysis` values in a compact Picks summary and full composition sections. A debug-only MediaProjection/ML Kit capture screen produces the F8 go/no-go evidence; F8 production code is gated on that result.

**Tech Stack:** Python 3.12 + Pillow + urllib, Kotlin/Compose, `core:engine` reports, MediaProjection, bundled ML Kit text recognition.

**Spec:** `WR-Draft-Coach-SPEC.md` §4/F8, §5, §9, §18; design at `docs/superpowers/specs/2026-12-05-v1-feature-expansion-design.md`.

## Global Constraints

- No runtime hotlinking for portraits: bundle the generated WebP files.
- Card art source: `https://game.gtimg.cn/images/lgamem/act/lrlib/js/heroList/hero_list.js` (`avatar`), already upstream of the data pipeline.
- No game interaction, no accessibility service, no Play Services, no frame upload/retention.
- Manual draft input remains the fallback in every F8 state.
- English and Arabic strings for every user-visible change.
- Keep existing beta signed with the same key; any new build is `v0.9.0-rc.2` before `v1.0.0`.
- Do not overwrite the user's uncommitted `WR-Draft-Coach-SPEC.md`.

## Review Focus

- Missing or corrupt portrait: placeholder, never a crash or blank row.
- Downloaded snapshot vs bundled image: active image wins, bundled fallback, then placeholder.
- Overlay at 420 dp landscape with Arabic and 130% text: estimate and top pick stay readable; sections remain scrollable.
- F8 capture on a real Wild Rift client: black frame, `FLAG_SECURE`, localized names, icon-only bans, and panel-open pause.
- OCR false positives: low confidence must show `Unknown`, and a manual correction must never be overwritten.

---

### Task 1: Pipeline portraits

**Files:** `data-pipeline/riftsense_pipeline/images.py`, `build.py`, `cli.py`, `validate.py`, `requirements.txt`, `data-pipeline/tests/test_images.py`, `data/SOURCES.md`

**Interfaces:** `fetch_hero_icons(hero_list, source_champions, target_dir)` maps `hero_id` to `avatar`, resizes/crops to 128×128 WebP, returns `{champion_id: path}`. Manifest includes `champions/*.webp`; validator verifies bytes/hash/WebP magic and skips JSON parsing for images.

- [ ] Write failing tests for hero-id mapping, WebP output dimensions, missing icon fallback, manifest inclusion, and validator rejection of a bad image.
- [ ] Implement download/conversion and CLI `--hero-list-url`; add Pillow.
- [ ] Build the snapshot into assets and confirm all 143 WebP files.
- [ ] Update `data/SOURCES.md` with Tencent/Riot attribution and the owner-approved fan-project note.
- [ ] Commit.

### Task 2: Android portrait loading

**Files:** `Portraits.kt`, `ChampionListScreen.kt`, `TierListScreen.kt`, `ChampionDetailScreen.kt`, `DraftScreen.kt`, `OverlayPanel.kt`, `core/designsystem/build.gradle.kts`, tests/goldens.

**Interfaces:** `RiftPortrait(..., imagePath: String? = null)` loads `rift-data/{imagePath}` from the active snapshot first, bundled assets second, and renders the person placeholder on failure. A bounded shared cache deduplicates decode work.

- [ ] Add a failing Compose test that a missing image shows the placeholder and a valid asset renders.
- [ ] Implement the loader and pass `champion.image` from every portrait call site.
- [ ] Record EN/AR goldens for champion list, detail, tier list, draft, and overlay.
- [ ] Review goldens at compact width and 130% text.
- [ ] Commit.

### Task 3: Overlay draft results

**Files:** `OverlayPanel.kt`, overlay strings, `OverlayPanelTest`, overlay goldens.

**Interfaces:** `OverlayDraftSummary(analysis)` renders the estimate bar, split, AP/AD, frontline, engage, CC, peel, waveclear, and warnings; `OverlayCompositionSection(title, report)` renders the full report. Both consume `DraftAnalysis` only.

- [ ] Add failing UI tests for estimate text, both composition headers, warnings, and Arabic labels.
- [ ] Implement the summary above picks and the full sections below picks.
- [ ] Record EN/AR overlay Picks goldens and review at 420 dp.
- [ ] Commit.

### Task 4: F8 capture spike (debug-only)

**Files:** debug source set capture screen/activity, `tools/fakegame` fixture frames, ML Kit dependency, debug manifest, `docs/F8_SPIKE.md`.

**Interfaces:** Debug-only `CaptureTestActivity` requests MediaProjection, captures one frame, runs bundled Latin OCR, and displays the frame + recognized text + timings; no production path.

- [ ] Add bundled ML Kit text recognition and the media-projection debug activity.
- [ ] Add the capture test entry to the Design Catalog or a debug-only launcher shortcut.
- [ ] Run over fake game and the owner's Wild Rift champion select; record black/secure, accuracy, latency, heat, aspect ratios, and bans.
- [ ] Write the go/no-go result in `docs/F8_SPIKE.md` and `OPEN_QUESTIONS.md`.
- [ ] Commit the spike; do not ship it in release.

### Task 5: F8 production (only after go)

- [ ] Foreground `mediaProjection` service, consent, indicator, 1–2 fps frame diff, pause rules.
- [ ] OCR + portrait hash, confidence/`Unknown`, auto badge, manual override merge.
- [ ] Overlay/Settings live-scan toggle; Picks/Build/Matchup updates.
- [ ] Unit + instrumented tests with fake-game frames; privacy/README updates.
- [ ] Device acceptance on at least 3 aspect ratios; new `v0.9.0-rc.2` beta.
- [ ] Commit.

### Task 6: Release

- [ ] Run the full Android + pipeline gates and record counts.
- [ ] Publish `v0.9.0-rc.2` through the existing release workflow.
- [ ] Owner installs/accepts the beta; only then push `v1.0.0`.
- [ ] Update progress/checklist/open questions; do not start P9.
