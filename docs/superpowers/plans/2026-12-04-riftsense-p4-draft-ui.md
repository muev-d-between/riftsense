# RiftSense P4 — In-App Draft UI Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship the live portrait draft analyzer (F3) and adaptive-build view (F4) on top of the P3 engine.

**Architecture:** `:feature:draft` owns a pure `DraftBoard` state, a champion picker, the portrait board, and result cards. The app shell adds a Draft destination and the shared `ChampionCatalog` moves to `:core:model` so both feature modules reuse one search/lookup implementation.

**Tech Stack:** Compose Material 3, `:core:designsystem`, `:core:engine`, `:core:model`, Robolectric + Roborazzi.

**Spec:** `WR-Draft-Coach-SPEC.md` §4 F3/F4, §9.11 Draft.

## Global Constraints

- Analysis updates live; no "Analyze" button.
- Allies: five role slots with the my-role slot marked "You"; enemies: five role slots; ten bans.
- Engine state excludes my champion from allies, carries enemy roles, and never recommends a banned/picked champion.
- Picker opens in one tap and selects in one more; search EN/AR; role chips.
- Every item/adjustment uses existing design-system components/tokens; no hard-coded colors.
- EN + AR/RTL goldens and device proof.

---

### Task 1: Shared catalog

- [x] Move `ChampionCatalog` from `:feature:champions` to `:core:model`; update imports.
- [x] Keep P2 catalog tests green.

### Task 2: Draft board state

- [x] RED/GREEN `DraftBoard`: five slots per team, ten bans, role extraction, de-duplication, clear, pool.
- [x] Unit tests in `:feature:draft`.

### Task 3: Portrait board + picker

- [x] Role chips, Allies/Enemies slots, You badge, ten ban tiles.
- [x] Modal picker with search/role chips/48dp grid, one-tap select, clear, pool star.
- [x] EN/AR strings.

### Task 4: Live results + adaptive build

- [x] Estimate bar, top-5 cards, expandable breakdown, reason chips.
- [x] Counter picks, ally/enemy composition + warnings.
- [x] Your build card with adaptive rule reasons.

### Task 5: App shell + navigation

- [x] Add Draft tab and home quick-action.
- [x] `RiftRoot`/`RiftStartTab` Draft destination.
- [x] Shell test.

### Task 6: Goldens, device, CI

- [x] 5 Roborazzi goldens (empty EN/AR, filled, results, build).
- [x] API 37 draft-board screenshot; filled/results/build goldens.
- [x] Full gate + CI; stop at P4.
