# RiftSense P3 — Draft Engine Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement F3 draft analysis and F4 adaptive builds as a pure Kotlin engine with 30+ golden tests and ≥90% coverage.

**Architecture:** `:core:engine` consumes `RiftSnapshot`, an `EngineConfig`, a `BuildRules` document, and an optional `StatsProvider`. It returns ranked recommendations with breakdowns/reasons, team-comp reports, a clamped draft estimate, counter picks, and an adapted build with rule reasons. No Android or network dependencies.

**Tech Stack:** Kotlin 2.5/JVM 17, JUnit 4, kotlinx.serialization models, JaCoCo.

**Spec:** `WR-Draft-Coach-SPEC.md` §5.6, §6.1–§6.6, §4 F3/F4.

## Global Constraints

- Missing matchup or synergy data is `0`; never guess.
- Curated delta is `rating * 0.02`; tier meta uses S+ +0.03, S +0.03? use the configured table; default S+ +0.05, S +0.03, A +0.015, B 0, C -0.015, D -0.03.
- If numeric stats are present, blend curated/numeric deltas with the configured 0.6/0.4 weights.
- Banned and already-picked champions are never recommended.
- Top 5 only, score 0–100, estimate clamped to 35%–65%.
- Every F4 change carries a localized reason and never duplicates an item.
- All weights live in `engine_config.json`; all F4 rules live in `build_rules.json`.
- 30+ golden scenarios and ≥90% engine line coverage.

---

### Task 1: Engine contracts

**Files:** `core/model/.../EngineModels.kt`, `core/engine/.../DraftModels.kt`, `StatsProvider.kt`

- [ ] Define config/rules serializable data classes with spec defaults.
- [ ] Define draft state/result, score breakdown, reasons, comp report, estimate, adaptive result.
- [ ] Add `StatsProvider` with base and matchup samples.
- [ ] Compile.

### Task 2: Smoothed WR + tiers

**Files:** `SmoothedWinRate.kt`, `TierCalculator.kt`, tests.

- [ ] RED: `adjWR` matches the formula; zero games → prior; large samples approach observed.
- [ ] GREEN: implement.
- [ ] RED: tier percentile boundaries and ordering.
- [ ] GREEN: implement.
- [ ] Commit.

### Task 3: Team composition

**Files:** `TeamComposition.kt`, tests.

- [ ] RED: AP share counts mixed as 0.5; sums tags; warnings thresholds.
- [ ] GREEN: implement profile + warnings.
- [ ] RED: compFit rewards frontline/damage/engage/CC fixes and clamps.
- [ ] GREEN: implement.
- [ ] Commit.

### Task 4: Draft engine

**Files:** `DraftEngine.kt`, `Reasons.kt`, tests.

- [ ] RED: exclusions, lane/team/synergy, pool, top-5, score range.
- [ ] GREEN: implement candidate scoring.
- [ ] RED: counters, comp reports, estimate, partial drafts, unknown matchups.
- [ ] GREEN: implement.
- [ ] RED: reasons choose largest positive components and localize EN/AR.
- [ ] GREEN: implement.
- [ ] Commit.

### Task 5: Adaptive builds

**Files:** `AdaptiveBuildEngine.kt`, tests.

- [ ] RED: heavy AP/AD boots, healing, tanks, crit, CC rules apply; base unchanged when no rule matches.
- [ ] GREEN: implement rule matching + item replacement/addition with reasons.
- [ ] Commit.

### Task 6: Pipeline config

**Files:** `data-pipeline/seed/engine_config.json`, `build_rules.json`, schemas, build/validate, snapshot codec.

- [ ] Add config/rules seed + schemas; emit roots; parse with defaults.
- [ ] Rebuild snapshot; pipeline tests green.
- [ ] Commit.

### Task 7: Golden suite + coverage + CI

**Files:** `GoldenScenariosTest.kt`, `core/engine/build.gradle.kts`, `.github/workflows/android.yml`.

- [ ] Add 30+ named golden scenarios across scoring, comps, estimates, reasons, F4, tiers.
- [ ] Enable JaCoCo verification at 90% line coverage.
- [ ] Run full Android gate + engine coverage.
- [ ] Commit and verify CI; stop at P3.
