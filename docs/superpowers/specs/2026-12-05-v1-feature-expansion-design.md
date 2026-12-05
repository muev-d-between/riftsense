# v1 Feature Expansion Design

**Date:** 2026-12-05
**Status:** Approved direction (images + overlay results + F8 spike-first)
**Spec:** `WR-Draft-Coach-SPEC.md` §4 F8, §9, §18, §12

## Intent

Make the in-game overlay answer the whole draft question without switching to the app, make champions recognisable at a glance, and reduce manual pick entry during champion select.

The owner has chosen to bring F8 into the v1.0 release train, overriding the spec's original v1.1 timing, but only if the required on-device capture spike passes. If capture is blocked or unreliable, F8 does not ship and manual input remains the full path.

## Goals

1. Every champion has a bundled Wild Rift head icon, available offline and in downloaded snapshots.
2. The overlay Picks tab shows the draft estimate split and both team-composition reports, using the same engine values as the in-app Draft screen.
3. A debug-only F8 capture spike measures MediaProjection, OCR, latency, and heat on the owner's device.
4. If the spike passes, a feature-flagged live scan fills the overlay draft with confidence, manual correction, and no game interaction.
5. If F8 ships, it goes through a new `v0.9.0-rc.2` beta before `v1.0.0`.

## Non-goals

- No auto-pick, auto-ban, accessibility-service automation, game-memory or network access.
- No frame upload, retention, or analytics.
- No Google Play Services dependency.
- No new full-screen overlay; the existing two-window model stays.
- No Riot images other than the champion head icons explicitly approved for this fan project.
- No P9 work. F8 is pulled into the v1.0 release train by explicit owner decision; the original spec v1.1 timing is superseded for this release.

## Image source decision

Use the Chinese Wild Rift champion API already upstream of the data pipeline:

- Hero list: `https://game.gtimg.cn/images/lgamem/act/lrlib/js/heroList/hero_list.js`
- Icon field: `avatar`
- Example: `https://game.gtimg.cn/images/lgamem/act/lrlib/img/HeadIcon/H_S_10002.png`

The pipeline will map `hero_id` from `WildRift-Merged-Champion-Data` to this hero list, download each `avatar`, resize to 128 px, convert to WebP, and write `champions/{slug}.webp` into the snapshot and Android assets.

Attribution goes in `data/SOURCES.md` and `PRIVACY.md`. The owner explicitly approved this source for the free, non-commercial fan project. The derived 128 px WebP files are generated into the snapshot and Android assets; they are never hand-edited. If the licence position changes, delete the generated directory and the loader falls back to the existing person placeholder without UI changes.

The generated snapshot is the source of truth: the app prefers the active downloaded snapshot image and falls back to the bundled asset. Missing files and new champions always fall back to the placeholder. The shared cache is bounded and never holds more than 64 portraits.

## Overlay result decision

Keep the existing four-tab panel. Extend **Picks**:

- A compact summary card at the top: draft estimate bar with ally/enemy split and the “skill decides the game” note; one line each for AP/AD split, frontline, engage, CC, peel, waveclear; warning badges.
- The five pick cards follow immediately, so the main answer stays above the fold.
- Full **Ally composition** and **Enemy composition** sections follow the picks, with the same fields and warnings.
- No engine logic in UI: the summary consumes the existing `TeamCompReport` values and only formats them.
- A new “Live scan” toggle appears in the overlay and Settings when F8 is enabled; it is absent/disabled when the spike fails.

No new floating window. The panel remains scrollable. A compact helper composable will render both composition reports to avoid duplicating engine logic.

## F8 decision

### Phase 1 — spike (go/no-go)

A debug-only Capture Test screen:

- Requests `MediaProjection` with explicit consent.
- Captures one landscape frame after three seconds.
- Flags black/secure frames.
- Runs bundled ML Kit Latin OCR on the frame and on candidate slot crops.
- Records OCR text, confidence, capture latency, OCR latency, and a 10-minute heat/battery note.
- Never uploads or stores frames by default.

The owner runs it over a real Wild Rift champion select. If capture is black/blocked, F8 stops and is recorded in `OPEN_QUESTIONS.md`.

### Phase 2 — implementation (only if spike passes)

- Foreground `mediaProjection` service, one consent per session, visible capture indicator.
- 1–2 fps capture, frame-diff gate, pause when panel is open/background/screen off/not in champion select.
- On-device OCR identifies champion names; low confidence becomes `Unknown`.
- Portrait/perceptual-hash matching is the secondary signal for icon-only picks and bans; OCR alone is not sufficient.
- Auto-filled slots are badged; every slot remains tappable for manual correction. A manual correction always wins over later auto-detections, and “new game” clears the session merge state.
- Draft engine updates the existing Picks/Build/Matchup tabs.
- No Play Services; use the bundled ML Kit artifact or an equivalent on-device model.
- Privacy policy and README updated; frames never leave the device.

## Constraints

- English + Arabic for every user-visible string.
- No new dependency on Play Services.
- Existing manual draft path must keep working with live scan disabled or failed.
- Existing tests and goldens must stay green after intentional regolden updates.
- Release order: images/overlay first, then F8 spike, then rc.2, then v1.0.0 only after device acceptance.

## Spec amendment

The owner approved on 2026-12-05 pulling F8 into the v1.0 train, with the
spike-first safety gate. This supersedes the v1.1 timing in
`WR-Draft-Coach-SPEC.md` §4, §13, §14, §15 and §18 for this release. The spec
file itself is not rewritten while the owner has uncommitted edits; this design
and `DECISIONS.md` record the override.

## Open questions

- Does Wild Rift champion select expose readable champion names for OCR, or is portrait matching required? The spike answers this.
- Does the owner's device allow MediaProjection over the game (not `FLAG_SECURE`)? The spike answers this.
- Does OCR latency fit the 1-second target on the owner's phone? The spike answers this.

## What is left to the builder

Exact pipeline image cache layout, OCR preprocessing thresholds, slot-anchor algorithm, and the final F8 feature-flag surface. The spikes and tests decide those; they do not change the goals above.
