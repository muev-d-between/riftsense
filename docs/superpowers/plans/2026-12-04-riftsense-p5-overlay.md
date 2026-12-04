# RiftSense P5 — Overlay & Permissions Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship F5 floating overlay plus F6 onboarding/permission flows, and the fake-game overlay harness.

**Architecture:** `:feature:overlay` owns the foreground service, two overlay windows (bubble/panel), compact Draft/Picks/Build/Matchup panel, QS tile, and geometry. The app owns setup/permission UI and game launch. `:tools:fakegame` supplies the automated overlay target.

**Tech Stack:** Android foreground service, `TYPE_APPLICATION_OVERLAY`, ComposeView with lifecycle/saved-state owners, `TileService`, `:core:engine`, `:core:model`.

## Global Constraints

- Two separate windows; never full-screen or touch-pass-through.
- Bubble 56dp, draggable, snap to edge, remembers position, idle alpha ≤0.8.
- Panel min 360dp / max 420dp / max 45% where possible, max 90% height, anchored to bubble side.
- Panel flags `NOT_FOCUSABLE | WATCH_OUTSIDE_TOUCH`; focus only while the picker search is active.
- All data preloaded; no network while overlay is open.
- Start only from visible activity or QS tile; foreground notification with Stop/Hide.
- Clean recovery on permission revocation/service kill.
- EN/AR and RTL.

---

### Task 1: Shared board + geometry

- [x] Move `DraftBoard` to `:core:engine`.
- [x] RED/GREEN overlay geometry (clamp, snap, panel side, close target).

### Task 2: Service + bubble

- [x] Foreground service, specialUse type, notification channel/actions.
- [x] Compose bubble, drag, snap, persisted position, drag-to-close target.
- [x] Panel open/close, outside touch, focus toggle for picker.

### Task 3: Panel

- [x] Draft tab: 5+5 role slots, You, 10 bans, inline picker.
- [x] Picks/Build/Matchup tabs with engine results and adaptive build.
- [x] EN/AR goldens for four tabs.

### Task 4: Start paths + F6

- [x] Home Start overlay / Launch Wild Rift.
- [x] Three-step setup: explanation, overlay permission, notifications/help/test.
- [x] QS tile and notification actions.
- [x] Manufacturer help and language settings link.

### Task 5: Fake game + docs

- [x] Fake game animation/FPS/touch counters.
- [x] Device bubble/fakegame/setup proof and EN/AR panel goldens.
- [x] CI passed; owner real-device matrix remains before P5 acceptance.
