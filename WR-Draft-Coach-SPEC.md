# RiftSense (Wild Rift Draft Coach) — Full Product & Build Specification

> **App name:** RiftSense (see §15 for all final decisions)
> **Owner:** Muhammad Attia
> **Primary platform:** Android (native). **Secondary (later phase):** PWA, for iPhone and desktop.
> **Distribution:** **Open source on GitHub.** Android APKs are published through **GitHub Releases** (no Google Play).
> **Target players:** Wild Rift **Europe server** community.
> **Audience of this file:** an AI coding agent that will build the whole project end to end.

---

## 0. Instructions for the AI agent (read first)

1. Build **phase by phase** (see §13). Do not start a phase until every acceptance criterion of the previous one passes.
2. Each phase ends with: green build, passing tests, a short `CHANGELOG.md` entry, and a demo note explaining how to verify it manually.
3. Prefer **simple, boring, well-documented** solutions over clever ones. This app must be stable for real players.
4. Do **not** invent game data at runtime. All champion, item and rune data comes from the data pipeline (§5) and the `data/` files. If data is missing, show "No data yet", never a guess. (The only exception is the labeled seed data in §15.1.)
5. Respect every rule in §3 (Game Integrity). They are non-negotiable.
6. **Work autonomously.** All product decisions are already made in §15. Do not ask the owner questions, **except the GitHub username / repository name (§15), which you must ask at the start of P0**. When the spec is silent, pick the option most consistent with this spec, log it in `DECISIONS.md` (date, decision, reason) and continue. When something is technically impossible, log it in `OPEN_QUESTIONS.md`, implement the closest safe alternative, and continue. The only things that need the owner are listed in §16.
7. Every user-facing string must be localized (English + Arabic, with RTL support) from day one.
7b. **Design quality is the top priority (§9).** A screen that works but does not meet §9 is not done. After every UI phase, self-review screenshots against the §9.13 checklist, fix everything, export them to `docs/screenshots/`, then continue.
8. Keep a `README.md` that explains how to build, run, test and release the app.

---

## 1. Product overview

A companion app for **League of Legends: Wild Rift** that helps players during **champion select** and **before the match**:

- Shows the best **builds, runes, item order and skill order** for any champion and role.
- Analyzes the **draft** (both teams' picks and bans) and recommends **counter picks** and **best picks for the player's role**.
- Adapts the recommended build to the **enemy team composition**.
- Runs as a **floating bubble overlay on top of the game** on Android, so the player can use it without leaving Wild Rift.

### Core user story
> I open the app, tap **"Start overlay"** (or **"Launch Wild Rift"**). A small floating bubble appears. I open the game. In champion select, I tap the bubble, enter the picks I see (fast tap-to-select grid), and instantly get: who to pick for my role, why, and the exact build/runes/skill order for my champion against this enemy team.

---

## 2. Platforms & scope

| Platform | What it gets | Notes |
|---|---|---|
| **Android (primary)** | Full app + **floating overlay** | Native Kotlin. This is the main product. |
| **PWA (later phase)** | Full app **without overlay** | For iPhone/desktop. iOS does **not** allow any app to draw over other apps, so the floating bubble is **Android only**. The PWA is used before the game or on a second device. |

- Android `minSdk = 26` (Android 8.0), `targetSdk` = latest stable required by Google Play at build time.
- Wild Rift runs in **landscape**. Every overlay screen must be designed for landscape first.

---

## 3. Game integrity & legal rules (NON-NEGOTIABLE)

The app must never put the player's account at risk.

**Never:**
- Read or write the game's memory, files, network traffic or process.
- Inject code, hook, or modify the game in any way.
- Automate any input inside the game (no auto-clicks, no auto-pick, no accessibility-service automation of the game).
- Show information the player could not normally know (e.g., hidden enemy timers, enemy positions, cooldown tracking of enemies during the match).
- Require root.

**Allowed:**
- Showing static, pre-game knowledge: builds, runes, counters, matchup stats, tips.
- Analysis based on what the player **manually enters**.
- (Later, optional, behind a feature flag, see §4.F8) reading the **champion select screen** via the official Android screen-capture API with explicit user consent, only to save the player from typing picks. This needs a risk review by the owner before release.

**Legal:**
- Add Riot Games' required fan-project disclaimer (copy it exactly from Riot's "Legal Jibber Jabber" page) to the About screen, the top of `README.md` and the PWA footer.
- Do **not** commit Riot images (champion portraits, item icons) into the Git repository. The pipeline downloads them at build/publish time from their source and serves them with the data, so the repo itself contains only our own code and data.
- Do **not** use Riot logos or the Wild Rift logo in the app icon or branding.
- Champion/item images may only be used in line with Riot's fan-content policy. Keep the image source configurable so assets can be swapped if needed.
- Do not scrape third-party fan sites (tier-list sites, stats sites). Use only the sources defined in §5.

---

## 4. Features (with acceptance criteria)

### F1 — Champion database & detail page
- List of all Wild Rift champions with search (English **and** Arabic names), filter by role (Baron, Jungle, Mid, Dragon, Support) and by class.
- Champion detail page per role:
  - Tier and patch (always). Win rate, pick rate, ban rate and sample size **only if** a numeric stats source is enabled (§5.2); otherwise hide these fields.
  - **Recommended build**: core items in order, boots, enchantment, situational items.
  - **Runes**: keystone + secondary runes.
  - **Summoner spells.**
  - **Skill order**: first 3 levels + max order (e.g., `Q > E > W`, `R` whenever available).
  - **Best matchups** / **worst matchups** (counters) in the same role.
  - Short tips (from manual tips file, optional).

**Acceptance:**
- Search returns results in < 50 ms with 150+ champions.
- Detail page shows "Low sample" warning when games < threshold (default 300).
- Everything works offline after first data sync.

### F2 — Tier list
- Tier list per role. In v1 tiers come from `data/tiers/{role}.json` (§5.6). The §6.5 formula is used only if numeric stats are enabled later.
- Shows the patch version and "last updated" time.

### F3 — Draft Analyzer (main feature)
**Input:**
- My role.
- Ally picks (up to 4 others) with roles.
- Enemy picks (up to 5) with roles (role can be "unknown"; auto-guess from the champion's most played role).
- Bans (optional, used to exclude champions from suggestions).
- Optional: my **champion pool** (favorites), set in settings.

**Output:**
1. **Top 5 recommended picks** for my role, each with:
   - Score (0–100) and a breakdown (lane matchup, team matchups, team-comp fit, meta strength, personal pool bonus).
   - 2–3 auto-generated **reasons** (e.g., "Strong vs Yasuo (+4.1% WR)", "Your team lacks magic damage").
2. **Counter picks** for the enemy lane opponent.
3. **Team composition report** for both teams:
   - Damage split (AD / AP / True).
   - Frontline, engage, CC, peel, waveclear, scaling curve (early / mid / late).
   - Warnings: "Full AD team", "No frontline", "No engage", "Very low CC".
4. **Draft win estimate** (clearly labeled "estimate", never "prediction"). Shown as a bar, not a big number.

**Acceptance:**
- Full analysis completes in < 50 ms on a mid-range device.
- Works with partial drafts (e.g., only 3 enemy picks).
- Banned and already-picked champions are never recommended.
- Unit tests cover the algorithm with at least 30 fixed scenarios (golden tests, see §10).

### F4 — Adaptive build
- For the champion I lock in, start from the base build (F1), then apply **rules** based on the enemy team:
  - Enemy magic damage share ≥ 60% → suggest magic-resist boots / MR item earlier.
  - Enemy physical damage share ≥ 60% → armor options.
  - 2+ enemies with strong healing → anti-heal item.
  - 2+ enemy tanks → armor/magic penetration.
  - 2+ crit carries → anti-crit option.
  - Heavy CC enemy team → tenacity options.
- Rules live in a JSON file (`build_rules.json`) shipped by the data pipeline, so they can change **without an app update**.
- Each change shows a reason ("Swapped X → Y because enemy has 3 AP champions").

### F5 — Floating overlay (Android only) — CRITICAL FEATURE
See full technical spec in §8. Product behavior:

- **Start options:**
  - "Start overlay" button in the app.
  - "Launch Wild Rift" button: starts the overlay, then opens the game (package `com.riotgames.league.wildrift`, verify the exact package name; if the game is not installed, show a Play Store link).
  - A Quick Settings tile to toggle the overlay.
  - Persistent notification with actions: **Show/Hide bubble**, **Stop**.
- **Bubble:**
  - 56dp circle, draggable, snaps to the nearest screen edge, remembers its position.
  - Semi-transparent when idle (alpha ≤ 0.8), fully opaque on touch.
  - Drag to a "✕" target at the bottom to close.
- **Panel** (tap the bubble):
  - Landscape layout, max ~45% screen width, max ~90% screen height, anchored to the bubble's side.
  - Tabs: **Draft** | **Picks** | **Build** | **Matchup**.
  - **Draft tab:** 10 slots (5 allies, 5 enemies) + ban row. Tap slot → quick champion picker (grid filtered by the slot's role, alphabetical, recent picks first, search box). Role chips on each slot.
  - **Picks tab:** results of F3.
  - **Build tab:** F1 + F4 for my locked champion: runes, items in order, skill order, summoner spells. Large, readable, glanceable.
  - **Matchup tab:** lane opponent tips + power spike notes.
  - "New game" button resets the draft.
- Tapping outside the panel collapses it back to the bubble. Draft state is kept until "New game".
- No network calls while the overlay is open; all data is preloaded in memory.

**Acceptance:**
- Bubble and panel work on top of Wild Rift in landscape on all devices in the test matrix (§10.4).
- Game FPS does not drop noticeably when the bubble is idle (measure; target: no visible drop).
- Overlay survives switching between the game and other apps, and screen rotation.
- Overlay never blocks game touches outside its own visible area.
- Clean recovery if the system kills the service (notification disappears, app shows "Overlay stopped", no crash).

### F6 — Onboarding & permissions
- 3-screen onboarding: what the app does, overlay explanation, language choice.
- **Overlay permission flow:** explain → open system settings (`ACTION_MANAGE_OVERLAY_PERMISSION`) → detect when user returns → confirm.
- **Notification permission** (Android 13+) explained before requesting.
- **Device-specific help screens** (detect manufacturer):
  - Xiaomi/Redmi/POCO (MIUI/HyperOS): enable "Display pop-up windows while running in the background" and Autostart.
  - Samsung: Game Booster / "Block during game" settings; battery "Never sleeping apps".
  - Oppo/Realme/Vivo/OnePlus: background running & floating window permissions.
  - Generic: disable battery optimization for the app (request `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` only with explanation).
- A **"Test overlay"** button that shows the bubble immediately so the user can confirm it works before opening the game.

### F7 — Settings
- Language (Arabic / English / system), rank bracket for stats (only if numeric stats are enabled), my main role, champion pool (favorites), bubble size and opacity, data refresh (auto/Wi-Fi only/manual), reset all data, About + disclaimer, privacy (`PRIVACY.md` link), "Report a problem" (GitHub issue).

### F8 — NOT IN v1 (future idea, do not build): Auto-detect draft from screen
- Uses `MediaProjection` (screen capture) with explicit user consent per session.
- Detect champion select screen and recognize champion portraits by image matching (perceptual hash / small on-device model) against the portrait set.
- Fill the Draft tab automatically; the user can correct any slot.
- **Before building:** do a technical spike and write findings in `OPEN_QUESTIONS.md`: does Wild Rift block capture (secure flag)? accuracy? battery? any integrity concerns? The owner decides whether to ship.

### F9 — NOT IN v1 (future idea, do not build): AI explanation
- "Explain this draft" button sends the draft + computed scores (no personal data) to an LLM API through the owner's backend proxy (never ship API keys in the app). Returns 3–5 short bullet tips in the selected language.

---

## 5. Data

### 5.1 Principles
- The app **never** calls raw external sources directly. It downloads **pre-built, validated JSON** produced by our own pipeline.
- The app ships with a **bundled snapshot** so it works on first launch with no internet.
- Data is versioned by patch.

### 5.2 Sources (pipeline side)
**Important context:** Riot does not provide a public API with Wild Rift statistics for the Europe server (or any global server). So the app must **not depend on live EU win rates**. Instead, the data is **community-curated** (fits the open-source model), and numeric stats are an optional extra.

Implement a `Source` interface so sources can be added or swapped:
1. **Static champion data** (names, roles, lanes, ids, images): the open-source MIT project `ry2x/WildRift-Merged-Champion-Data` (merges Riot Data Dragon + Wild Rift champion data) or its upstream sources. Check its license and attribution.
2. **Community-curated data (PRIMARY)**, stored as JSON in the repo under `data/` and maintained by contributors through Pull Requests:
   - Builds, runes, spells, skill order per champion/role.
   - **Curated matchup ratings** (see §5.6), champion tier per role, tags, tips.
   - Every PR is validated by CI (schema + sanity checks) before merge. Add `CONTRIBUTING-DATA.md` with a simple guide and an example PR, so EU players can update data after every patch.
3. **Numeric stats (OPTIONAL, off by default):** if a reliable public stats source exists (the agent must research it and document it in `data-pipeline/SOURCES.md`), it can be used as a "meta signal" next to curated data. It must be clearly labeled with its source and region in the UI, and the app must work fully without it.
4. **Manual override files** (in the repo):
   - `items.json`, `runes.json`, `spells.json` (ids, names EN/AR, stats tags).
   - `builds_override.json` (fix or replace any build).
   - `champion_tags.json` (damage type, CC level, frontline, engage, etc., see §5.3).
   - `build_rules.json` (F4 rules).
   - `tips/*.json` (optional matchup tips).
   - `ar_names.json` (Arabic champion names / aliases for search).

### 5.3 Data models (JSON)
```jsonc
// champions.json
{ "id": "ahri", "heroId": 10, "name": {"en": "Ahri", "ar": "آري"},
  "roles": ["mid"], "classes": ["mage","assassin"],
  "image": "champions/ahri.webp",
  "tags": { "damage": "AP", "cc": 2, "frontline": 0, "engage": 1, "peel": 1,
            "waveclear": 3, "mobility": 3, "range": "ranged",
            "scaling": "mid", "healing": 0, "tankiness": 0 } }

// stats/{bracket}/{role}.json
{ "patch": "7.2d", "bracket": "diamond_plus", "role": "mid",
  "updatedAt": "2026-12-03T00:00:00Z",
  "champions": [ { "id": "ahri", "wr": 0.512, "pr": 0.083, "br": 0.021, "games": 48210 } ] }

// matchups/{role}/{championId}.json
{ "id": "ahri", "role": "mid",
  "vs": [ { "id": "yasuo", "wr": 0.536, "games": 2310 } ],
  "with": [ { "id": "jarvaniv", "wr": 0.541, "games": 1220 } ] }   // synergy, optional

// builds/{championId}.json
{ "id": "ahri", "role": "mid",
  "runes": { "keystone": "electrocute", "secondary": ["...","...","..."] },
  "spells": ["flash","ignite"],
  "items": { "core": ["...","...","..."], "boots": "...", "enchant": "...",
             "situational": ["...","..."] },
  "skillOrder": { "first3": ["Q","E","W"], "max": ["Q","E","W"] },
  "source": "stats|override", "games": 9120 }

// manifest.json (root)
{ "schemaVersion": 1, "patch": "7.2d", "generatedAt": "...",
  "files": [ { "path": "champions.json", "sha256": "...", "bytes": 123456 } ] }
```

### 5.4 Pipeline (repo folder `data-pipeline/`)
- Language: **TypeScript (Node)** or **Python** (agent's choice, document it).
- Runs daily via **GitHub Actions** (cron) + manual trigger.
- Steps: fetch → normalize → merge overrides → **validate** → write versioned JSON → publish.
- **Validation (fail = keep previous version, open a GitHub issue):**
  - JSON schema check for every file.
  - Win rates between 0.30 and 0.70; pick/ban rates between 0 and 1.
  - Every champion in stats exists in `champions.json`.
  - Every item/rune id in builds exists in items/runes files.
  - Champion count did not drop by more than 5% vs previous run.
- **Publish:** static hosting (GitHub Pages or Vercel or Cloudflare Pages). Path: `/v1/{patch}/...` plus `/v1/latest/manifest.json`.
- Images: convert to **WebP**, max 128×128 for portraits, separate atlas optional.

### 5.5 App sync
- On app start (and daily via WorkManager, respecting "Wi-Fi only" setting): download `manifest.json`, compare hashes, download only changed files, verify sha256, then swap atomically.
- If anything fails → keep current data, show a small non-blocking banner.
- Data is stored in Room (or files + in-memory index) and loaded into memory when the overlay starts.

### 5.6 Curated matchups & tiers (works with no numeric stats)
```jsonc
// data/matchups/{role}/{championId}.json
{ "id": "ahri", "role": "mid", "patch": "7.2d",
  "vs": [ { "id": "yasuo", "rating": 1, "note": {"en": "...", "ar": "..."} },   // rating: -2 (hard counter) .. +2 (big advantage)
          { "id": "kassadin", "rating": -1 } ],
  "synergy": [ { "id": "jarvaniv", "rating": 1 } ] }

// data/tiers/{role}.json
{ "patch": "7.2d", "role": "mid", "tiers": { "S": ["hwei","..."], "A": ["..."], "B": [], "C": [], "D": [] } }
```
- Engine conversion when no numeric stats exist: `delta = rating * 0.02`, and `meta = tierValue` (S=+0.03, A=+0.015, B=0, C=-0.015, D=-0.03).
- If both curated ratings and numeric stats exist, use `delta = 0.6 * curated + 0.4 * numeric` (weights in `engine_config.json`).
- UI must show the data source of each number/recommendation ("Community", or the numeric source name).
- Missing matchup = 0 (neutral), never guessed.

---

## 6. Draft analysis algorithm

All weights live in a config file (`engine_config.json`, delivered by the pipeline) so they can be tuned without app updates.

### 6.1 Smoothed win rate (avoid small-sample noise)
```
adjWR(x) = (wr * games + prior * K) / (games + K)
```
- For champion base WR: `prior = 0.50`, `K = 500`.
- For matchups: `prior = championBaseAdjWR`, `K = 200`.
- Matchup delta: `delta(A vs B) = adjWR(A vs B) - adjWR(A)`.

### 6.2 Candidate score for my role
For each candidate champion `c` that can play my role, not banned, not picked:
```
meta      = adjWR(c) - 0.50
lane      = delta(c vs enemyLaneOpponent)                     (0 if unknown)
team      = mean(delta(c vs e) for other known enemies)
synergy   = mean(synergyDelta(c with a) for known allies)     (0 if no data)
compFit   = compFitScore(allies + c)                          (§6.3, range -1..+1)
pool      = 1 if c in my champion pool else 0

raw = w_meta*meta + w_lane*lane + w_team*team + w_syn*synergy + w_comp*compFit*0.03 + w_pool*pool*0.01
```
Default weights: `w_meta=1.0, w_lane=2.0, w_team=1.0, w_syn=0.7, w_comp=1.0, w_pool=1.0`.
Map `raw` to a 0–100 score with `score = round(100 / (1 + e^(-raw * 40)))` and rank. Return top 5 with the per-component breakdown.

### 6.3 Team composition profile
For a team, sum champion tags:
- `apShare = AP champions / total` (mixed counts 0.5 each side).
- `frontline`, `engage`, `cc`, `peel`, `waveclear` = sums of tag levels.
- `compFitScore` rewards fixing gaps: +0.4 if team lacks frontline and c has frontline ≥ 2, +0.3 if damage is one-sided (≥ 80% one type) and c brings the other type, +0.2 for missing engage, +0.1 for low CC; minus similar amounts if c makes a gap worse. Clamp to [-1, 1].
- Warnings are generated from thresholds in `engine_config.json`.

### 6.4 Draft win estimate
```
edge = Σ lane deltas (5 lanes, known only) + 0.5 * (allyCompFit - enemyCompFit) * 0.03 + Σ meta(ally) - Σ meta(enemy)
estimate = 1 / (1 + e^(-edge * 8))     // clamp display to 35%–65%
```
Always labeled "Draft estimate, skill decides the game".

### 6.5 Tier formula
```
tierScore = (adjWR - 0.5) * 100 + 0.3 * sqrt(pr * 100) + 0.2 * sqrt(br * 100)
```
Tiers by percentile within role: S+ top 5%, S next 10%, A next 20%, B next 30%, C next 20%, D rest.

### 6.6 Reasons generator
Take the 2–3 largest positive components and render localized templates, e.g.:
- `reason.lane_good`: "Strong vs {enemy} ({delta}% WR)"
- `reason.fills_ap`: "Your team needs magic damage"
- `reason.meta`: "Strong this patch (Tier {tier})"

---

## 7. Android architecture

### 7.1 Stack
- Kotlin, **Jetpack Compose** (Material 3), Coroutines + Flow.
- DI: Hilt. Storage: Room + DataStore. Network: Ktor client (OkHttp engine), `kotlinx.serialization`.
- Images: Coil 3 (with disk cache).
- Screenshot tests: Roborazzi. UI automation: UiAutomator + Compose UI Test. Leak checks: LeakCanary (debug). Background: WorkManager.
- Crash reporting: no third-party service; a "Copy crash log" / "Report on GitHub" button that opens a pre-filled issue (§15). No analytics, no Google Play Services dependency, so the APK works on any Android device.
- Build: Gradle Kotlin DSL, version catalog, R8 enabled for release.

### 7.2 Modules
```
:app                 – activities, navigation, onboarding, settings
:core:model          – data classes
:core:data           – repositories, sync, Room, DataStore
:core:engine         – PURE Kotlin draft/build/tier engine (no Android deps, 100% unit tested)
:core:designsystem   – tokens, theme, fonts, all shared Compose components, champion picker, Design Catalog (§9)
:feature:champions   – F1, F2
:feature:draft       – F3, F4 screens (in-app)
:feature:overlay     – F5 service, bubble, panel
:tools:fakegame      – debug-only fake game for overlay testing (§10.4)
```
The overlay and the in-app screens must reuse the same `:core:engine` and the same Compose components.

### 7.3 Clean architecture rules
- UI → ViewModel/StateHolder → Repository/Engine. No business logic in Composables.
- Single source of truth for the current draft: `DraftStateRepository` (in-memory + saved to DataStore so it survives process death).

---

## 8. Overlay technical spec (Android)

1. **Permission:** `SYSTEM_ALERT_WINDOW`, checked with `Settings.canDrawOverlays()`.
2. **Window type:** `TYPE_APPLICATION_OVERLAY`.
3. **Service:** a **foreground service** (`OverlayService`) with a persistent notification.
   - Android 14+: declare `foregroundServiceType="specialUse"` with the `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` explanation (e.g., "Floating draft helper shown over a game at the user's request").
   - Only start the service from a **visible activity** or the Quick Settings tile (respect background-start restrictions on Android 12+ / 15).
4. **Two separate windows:** a small bubble window and a panel window. Each window is sized to its content. **Never** create a full-screen overlay, and never a non-touchable pass-through overlay over the game (Android 12+ blocks touches passing through such windows, which would break the game).
5. **Flags:**
   - Bubble: `FLAG_NOT_FOCUSABLE | FLAG_LAYOUT_NO_LIMITS`.
   - Panel: `FLAG_NOT_FOCUSABLE | FLAG_WATCH_OUTSIDE_TOUCH` (collapse on outside touch). When the search field gets focus, temporarily remove `FLAG_NOT_FOCUSABLE` so the keyboard can open, restore it after.
6. **Compose inside a Service:** `ComposeView` needs a `LifecycleOwner`, `ViewModelStoreOwner` and `SavedStateRegistryOwner`. Implement a small owner class and set it with `setViewTreeLifecycleOwner` / `setViewTreeSavedStateRegistryOwner` / `setViewTreeViewModelStoreOwner`. Dispose correctly when windows are removed (no leaks, check with LeakCanary in debug).
7. **Display cutouts & landscape:** handle notches and gesture areas; keep the bubble inside safe insets; reposition on rotation/size change.
8. **Performance budget:**
   - Idle bubble: no recomposition loops, no timers, no polling.
   - Service memory target < 60 MB.
   - Panel open in < 150 ms.
   - Preload all data into memory when the service starts; zero network while running.
   - Use WebP portraits and a shared image cache.
9. **Lifecycle robustness:** handle service kill, permission revoked while running, app update while running, low-memory, dark/light change, locale change.
10. **Haptics:** light haptic on snap and on selection (respect system settings).

---

## 9. Design system & UI — Material 3 (TOP PRIORITY)

> **The owner's #1 requirement is a professional, polished design.** Players judge the app in seconds. A feature that works but looks amateur counts as **not done**. Every rule in this section is an acceptance criterion.

### 9.1 Design principles
1. **Glanceable:** a player in champion select has ~30 seconds. The main answer (who to pick / what to build) must be readable in **under 2 seconds** without scrolling.
2. **Calm and precise:** a dark, clean, data-focused interface, like a professional esports tool. No decoration that carries no information.
3. **Material 3, done properly:** use the official Material 3 system (color roles, type scale, shape scale, components) the way Google's own apps do. Custom components are allowed only when M3 has no equivalent, and they must be built from the same tokens.
4. **Consistent:** every color, size, spacing, radius and font comes from the theme. **No hard-coded values in screens** (enforce with a lint rule / code review check: no `Color(0x…)`, no raw `dp`/`sp` literals outside `:core:designsystem`).
5. **Hierarchy over density:** one primary thing per card. Secondary info is smaller and dimmer, not removed.
6. **Bilingual by design:** every screen is built and checked in **English (LTR) and Arabic (RTL)**.
7. **Original identity:** never copy Riot's or any other app's visual identity, logos or layouts.

### 9.2 Foundation
- Library: `androidx.compose.material3:material3` (latest **stable**, at least 1.4.0) via the Compose BOM. Use only stable APIs; an `@Experimental…Api` may be used only inside `:core:designsystem`, wrapped so screens never touch it directly.
- One theme entry point: `RiftTheme { }` in `:core:designsystem`, wrapping `MaterialTheme(colorScheme, typography, shapes)` and providing `ExtendedColors` and `Spacing` through `CompositionLocal`s.
- **Dark only** in v1 (players play in dark rooms; overlay sits on a game). **Dynamic color (Material You) OFF**, so the brand looks the same on every phone.
- Edge-to-edge enabled (`enableEdgeToEdge()`), correct handling of status/navigation bar and display-cutout insets on every screen.
- Adaptive layout with **window size classes**: compact (phones portrait), medium/expanded (landscape, tablets). Use `NavigationSuiteScaffold` so navigation switches automatically between bottom bar and navigation rail.

### 9.3 Color scheme (generated, do not change values by hand)
Generated with Google's official `material-color-utilities` (scheme: **Tonal Spot**, **dark**, contrast 0) from the brand seed color **`#2EC4B6`** (teal). Use exactly these values in `darkColorScheme(...)`:

| Role | Hex | | Role | Hex |
|---|---|---|---|---|
| `primary` | `#81D5CA` | | `onPrimary` | `#003732` |
| `primaryContainer` | `#005049` | | `onPrimaryContainer` | `#9DF2E6` |
| `secondary` | `#B1CCC7` | | `onSecondary` | `#1C3531` |
| `secondaryContainer` | `#324B48` | | `onSecondaryContainer` | `#CCE8E3` |
| `tertiary` | `#AEC9E6` | | `onTertiary` | `#163349` |
| `tertiaryContainer` | `#2E4961` | | `onTertiaryContainer` | `#CDE5FF` |
| `error` | `#FFB4AB` | | `onError` | `#690005` |
| `errorContainer` | `#93000A` | | `onErrorContainer` | `#FFDAD6` |
| `background` | `#0E1514` | | `onBackground` | `#DDE4E2` |
| `surface` | `#0E1514` | | `onSurface` | `#DDE4E2` |
| `surfaceVariant` | `#3F4947` | | `onSurfaceVariant` | `#BEC9C6` |
| `surfaceDim` | `#0E1514` | | `surfaceBright` | `#343A39` |
| `surfaceContainerLowest` | `#090F0E` | | `surfaceContainerLow` | `#161D1C` |
| `surfaceContainer` | `#1A2120` | | `surfaceContainerHigh` | `#252B2A` |
| `surfaceContainerHighest` | `#303635` | | `outline` | `#899390` |
| `outlineVariant` | `#3F4947` | | `inverseSurface` | `#DDE4E2` |
| `inverseOnSurface` | `#2B3230` | | `inversePrimary` | `#006A62` |
| `scrim` | `#000000` | | `surfaceTint` | `#81D5CA` |

Measured contrast on `surfaceContainer`: `onSurface` 12.7:1, `onSurfaceVariant` 9.6:1, `outline` 5.2:1, `primary` 9.6:1. All pass WCAG AA.

**Extended (custom) colors** — provided via `LocalExtendedColors`, each as an M3-style group (`color` = tone 80, `onColor` = tone 20, `container` = tone 30, `onContainer` = tone 90), generated from tonal palettes:

| Name | color | onColor | container | onContainer | Meaning |
|---|---|---|---|---|---|
| `ally` | `#B2C5FF` | `#002B73` | `#0040A1` | `#DAE2FF` | Ally team |
| `enemy` | `#FFB3B0` | `#68000F` | `#92011A` | `#FFDAD8` | Enemy team |
| `positive` | `#6BDE80` | `#003913` | `#00531F` | `#88FB99` | Advantage, good matchup |
| `negative` | `#FFB3B0` | `#68000F` | `#92011A` | `#FFDAD8` | Disadvantage, counter |
| `warning` | `#FABC45` | `#422C00` | `#5F4100` | `#FFDEAA` | Comp warnings |
| `tierSPlus` | `#F0C03E` | `#3E2E00` | `#594400` | `#FFDF95` | Tier S+ |
| `tierS` | `#FFB68D` | `#532200` | `#763300` | `#FFDBC9` | Tier S |
| `tierA` | `#D5BBFF` | `#41008B` | `#5A21AB` | `#ECDCFF` | Tier A |
| `tierB` | `#B2C5FF` | `#002B73` | `#0040A1` | `#DAE2FF` | Tier B |
| `tierC` | `#BBC8D8` | `#25323E` | `#3B4855` | `#D7E4F5` | Tier C |
| `tierD` | `#8891A4` | `#283141` | `#3E4758` | `#DAE3F8` | Tier D |

**Where each role is used (mandatory mapping):**
| UI element | Color role |
|---|---|
| Screen background | `surface` |
| Cards, list sections | `surfaceContainer` |
| Overlay panel body | `surfaceContainerLow` |
| Selected row, pressed card, picker grid cell | `surfaceContainerHigh` |
| Text fields, search bar | `surfaceContainerHighest` |
| Main text / secondary text | `onSurface` / `onSurfaceVariant` |
| Dividers, card outlines | `outlineVariant` |
| Primary button, score bar, active tab indicator | `primary` (+ `onPrimary` text) |
| Secondary/tonal button, active navigation indicator, selected filter chip | `secondaryContainer` (+ `onSecondaryContainer`) |
| Info banners, "Community data" badge | `tertiaryContainer` (+ `onTertiaryContainer`) |
| Errors | `error` / `errorContainer` |
| Tier badge | tier `color` fill + tier `onColor` text |
| Team portrait ring | `ally.color` / `enemy.color` (2 dp) |
| Reason chip (+) / (−) | `positive.container`/`onContainer`, `negative.container`/`onContainer`, always with + / − icon |

Rules:
- Color is **never** the only signal: pair with an icon, sign (+/−) or label.
- Max **one** filled `primary` button per screen.
- No gradients (only a `scrim` gradient behind text on images), no glows, no glassmorphism, no transparency effects except the idle bubble.

### 9.4 Typography — Material 3 type scale
- Fonts (SIL OFL, bundled in `res/font`): **IBM Plex Sans** for Latin and **IBM Plex Sans Arabic** for Arabic — same family, so both languages feel identical. Weights: Regular 400, Medium 500, SemiBold 600 only. Use a `FontFamily` per locale chosen in `RiftTheme` from the current layout direction/locale.
- Use the **full M3 type scale** with these exact values (size / line height / weight / letter spacing):

| M3 style | Size / LH (sp) | Weight | Tracking (sp) | Used for |
|---|---|---|---|---|
| `displaySmall` | 36 / 44 | 400 | 0 | Big numbers on Home only |
| `headlineMedium` | 28 / 36 | 400 | 0 | Champion name on detail screen |
| `headlineSmall` | 24 / 32 | 400 | 0 | Screen hero titles |
| `titleLarge` | 22 / 28 | 400 | 0 | Top app bar titles |
| `titleMedium` | 16 / 24 | 500 | 0.15 | Card titles, champion names in lists |
| `titleSmall` | 14 / 20 | 500 | 0.1 | Section headers, overlay card titles |
| `bodyLarge` | 16 / 24 | 400 | 0.5 | Long text in app |
| `bodyMedium` | 14 / 20 | 400 | 0.25 | Default body, overlay text |
| `bodySmall` | 12 / 16 | 400 | 0.4 | Supporting text, metadata |
| `labelLarge` | 14 / 20 | 500 | 0.1 | Buttons, tabs |
| `labelMedium` | 12 / 16 | 500 | 0.5 | Chips, badges |
| `labelSmall` | 11 / 16 | 500 | 0.5 | Tiny metadata (in-app only, **not in overlay**) |

- **Arabic:** letter spacing must be **0** for every style (tracking breaks Arabic letter joining), and line height +4 sp on body/label styles so diacritics never clip. Never use ALL CAPS in any language.
- **Numbers:** `fontFeatureSettings = "tnum"` (tabular figures) on every number that is compared (scores, %, tiers).
- Overlay minimum text size: **12 sp**.
- Max 2 weights per card.

### 9.5 Shape — Material 3 shape scale
Use `Shapes(...)` with the official M3 scale and **only** these mappings:

| Token | Radius | Used for |
|---|---|---|
| `extraSmall` | 4 dp | Tier badges, small tags, tooltips |
| `small` | 8 dp | Chips, champion/item/rune portraits, text fields |
| `medium` | 12 dp | Cards, list sections, picker cells |
| `large` | 16 dp | Overlay panel, navigation drawer, large cards |
| `largeIncreased` | 20 dp | Home hero card |
| `extraLarge` | 28 dp | Bottom sheets (top corners), dialogs, in-panel sheet |
| `full` | pill/circle | Buttons, search bar, bubble, score bars, segmented controls |

### 9.6 Elevation
- Follow M3 **tonal elevation**: hierarchy comes from the `surfaceContainer*` roles (§9.3), not shadows.
- Shadows only on: overlay panel (level 3, ~6 dp), overlay bubble (level 2, ~3 dp), menus and sheets (M3 defaults).

### 9.7 Spacing & layout
- **4 dp grid**. Spacing tokens (`LocalSpacing`): `xxs 2`, `xs 4`, `sm 8`, `md 12`, `lg 16`, `xl 24`, `xxl 32`, `xxxl 48`.
- Screen horizontal padding: 16 dp (compact), 24 dp (medium/expanded). Card padding: 16 dp. Gap between cards: 12 dp. Gap inside a card: 8 dp.
- Touch targets ≥ **48 × 48 dp** (visible element may be smaller, hit area may not).
- Portrait sizes (only these): `24` (inline), `32` (bans, rune secondaries), `40` (list leading), `48` (picker, slots), `64` (detail header), `96` (champion hero). Items/runes: `32` or `40`.
- Max content width on large screens: 840 dp, centered.

### 9.8 Components — which M3 component to use
| Need | M3 component |
|---|---|
| App navigation (Home, Champions, Draft, Settings) | `NavigationSuiteScaffold` (NavigationBar on compact, NavigationRail on medium+) |
| Screen header | `TopAppBar` / `MediumTopAppBar` with scroll behavior (collapse on scroll) |
| Primary action | `Button` (filled) — one per screen |
| Secondary actions | `FilledTonalButton`, `OutlinedButton`, `TextButton` |
| Cards | `Card` with `surfaceContainer` color, or `OutlinedCard` |
| Lists / settings rows | `ListItem` |
| Role / class filters | `FilterChip` in a horizontally scrolling row |
| Reasons, tags | `AssistChip` (non-interactive look via custom colors from §9.3) |
| Search | `SearchBar` / `DockedSearchBar` (in-app), `OutlinedTextField` with pill shape inside the overlay |
| Tabs | `PrimaryTabRow` (in-app), `SecondaryTabRow` (overlay panel) |
| Score / progress | `LinearProgressIndicator` (determinate, `full` shape, 6 dp tall) |
| Loading | Skeleton placeholders (custom, `surfaceContainerHigh` with subtle shimmer); `CircularProgressIndicator` only for full-screen first load |
| Sheets (in-app) | `ModalBottomSheet` |
| Feedback | `Snackbar` via `SnackbarHost` |
| Toggles | `Switch` (with thumb icon) |
| Choices | `SegmentedButton` (e.g., role selector), `RadioButton` in settings |
| Counts / new state | `Badge` |
| Dialogs (in-app) | `AlertDialog` (rare; prefer inline UI) |

**Overlay exception:** an overlay window has no Activity, so `ModalBottomSheet`, `AlertDialog`, `DropdownMenu` and `Popup`-based components can misbehave there. In the overlay, build sheets/menus **inside the panel** (a `Surface` with `extraLarge` top corners + `AnimatedVisibility`), using the same tokens. Test this explicitly.

### 9.9 Iconography & imagery
- **Material Symbols Rounded** only: weight 400, grade 0, optical size 24, outlined (`FILL 0`) by default and filled (`FILL 1`) for the selected navigation item. Import only the icons actually used as vector drawables (Apache 2.0); do not ship the whole icon font.
- Sizes: 24 dp standard, 20 dp inside chips/buttons, 18 dp inside dense rows.
- Role icons (Baron, Jungle, Mid, Dragon, Support): **original** simple glyphs drawn in the same visual style (24 dp grid, 2 dp stroke, rounded joins). Not Riot's icons.
- **No emojis** anywhere.
- App icon: adaptive icon + **monochrome layer** (themed icons). Concept: a minimal geometric mark (two opposing chevrons meeting in a diamond, suggesting a draft face-off) in `primary` on `surfaceContainerLowest`. No Riot/Wild Rift logos or characters. Must read clearly at 48 px.
- Images: fixed aspect frames, `ContentScale.Crop`, `small` shape, neutral `surfaceContainerHigh` placeholder, cross-fade 150 ms on load.

### 9.10 Motion
- Follow M3 motion: spring-based, quick, purposeful. Small elements (chips, switches) ~150 ms; containers (panel open, card expand, sheets) ~250–300 ms; use M3 standard / emphasized easing or the theme's motion scheme if available in the stable API.
- Overlay panel open: scale from the bubble (pivot at bubble side) + fade, ≤ 250 ms. Close: reverse, ≤ 200 ms.
- Bubble edge snap: spring, dampingRatio 0.8, stiffness medium. No other bouncy motion.
- Lists: no staggered entrance animations. Results must appear instantly; motion only smooths transitions.
- Respect the system "Remove animations" setting (`ANIMATOR_DURATION_SCALE = 0` → no animations).

### 9.11 Screens (exact layouts)
**Home:** `TopAppBar` (app name) → hero `Card` (`largeIncreased` shape, `surfaceContainerHigh`): title, one line explanation, filled **"Start overlay"** button + tonal **"Launch Wild Rift"** button, overlay status chip → "Quick actions" row (Draft analyzer, Tier list, Champions) as `Card`s → data status line ("Data: patch 7.2d · Community · updated 2 days ago") in `bodySmall`.

**Champions:** search bar → role `FilterChip` row → list (`ListItem`: 40 dp portrait, name `titleMedium`, roles `bodySmall`, tier badge trailing). On medium+ widths: 2–3 column grid of cards.

**Champion detail:** collapsing header with 96 dp portrait, name `headlineMedium`, role `SegmentedButton` (if multiple roles), tier badge, "Community · unverified" badge when applicable → `PrimaryTabRow`: **Build | Matchups | Tips**. Build tab sections as cards in this order: Runes → Core items (numbered, arrows between) → Boots / Enchant → Situational → Skill order → Summoner spells.

**Tier list:** role `SegmentedButton` (scrollable) → sections S+ → D, each with a tier badge header and a wrapping grid of 48 dp portraits with names.

**Draft (in-app):** same components as the overlay draft, portrait layout: Allies section, Enemies section, Bans row, then "Analyze" happens live (no button needed) and results appear below in cards.

**Settings / About:** `ListItem` groups with section headers; About shows version, license, data source, Riot disclaimer, GitHub link.

**Overlay bubble:** 56 dp circle (`full`), `surfaceContainerHigh` fill, 1 dp `outlineVariant` border, level-2 shadow, app mark in `primary` (28 dp). `Badge` dot in `primary` when results are updated. Idle alpha 0.7, active 1.0. Drag-to-close target: 64 dp circle with close icon on `errorContainer`, appears at bottom center while dragging, scales 1.15 when the bubble is over it + haptic.

**Overlay panel (landscape):** width 420 dp (min 360 dp, max 45% of screen width), height up to 90% of screen height, `large` shape, `surfaceContainerLow`, level-3 shadow, 1 dp `outlineVariant` border.
- Header 48 dp: `SecondaryTabRow` **Draft | Picks | Build | Matchup** + trailing icon buttons (New game, Collapse).
- **Draft tab:** Bans row (10 × 32 dp, greyscale + diagonal strike, `small` shape) → two columns **Allies | Enemies** (mirrored in RTL), 5 slots each, slot height 56 dp: 48 dp portrait with 2 dp team ring, name `titleSmall`, role `labelMedium`. "My slot" marked with a `primary` "You" tag. Empty slot: dashed 1 dp `outline` border, add icon, role hint in `onSurfaceVariant`.
- **Champion picker (in-panel sheet):** pill search field → role `FilterChip` row → "Recent" row → grid of 48 dp portraits with 1-line names (`labelMedium`, ellipsis), 5–6 columns. Selecting closes the sheet. Max 2 taps to fill a slot.
- **Picks tab:** optional `warning` banner (max 2 lines) → 5 cards (`medium` shape, `surfaceContainer`): rank number (`titleMedium`, `onSurfaceVariant`), 48 dp portrait, name `titleMedium`, score as number (`tnum`) + 6 dp `LinearProgressIndicator`, up to 2 reason chips. Tap → expands score breakdown (one labeled bar per component). Below: "Draft estimate" bar comparing ally vs enemy (`ally`/`enemy` colors) with the label "estimate".
- **Build tab:** same section order as Champion detail, compact: rune icons 40/32 dp, item icons 40 dp with order numbers, skill order as chips `Q → E → W`, swapped items marked with a `tertiaryContainer` "Adjusted" chip + 1-line reason.
- **Matchup tab:** header with my portrait vs lane opponent (64 dp each, "VS" between), rating as a colored chip ("Hard", "Slightly hard", "Even", "Favored", "Strong"), then 3–5 tips as `ListItem`s (max 2 lines each).

**Every screen has these states:** loading (skeleton), empty (icon + one line + action), error (message + Retry), offline banner, data/patch footer.

### 9.12 Anti-patterns (forbidden)
- Default Material baseline purple, or any color outside §9.3.
- Hard-coded colors, sizes or text styles in feature modules.
- Random paddings, mixed radii, misaligned baselines, uneven columns or grids.
- Emojis, clip-art, stock illustrations, lorem ipsum, placeholder or mismatched icons.
- Text on images without a scrim; clipped/overflowing text (especially Arabic); letter spacing on Arabic.
- More than one filled primary button per screen; more than 2 weights in a card.
- Walls of text in the overlay (max 2 lines per reason/tip).
- Full-screen spinners after first load; layout jumps while loading (reserve space with skeletons).
- Ads, banners or popups of any kind over the game.

### 9.13 Implementation & self-review process
1. Build `:core:designsystem` **first** (theme, color scheme, extended colors, typography, shapes, spacing, icons, all shared components) before any feature screen.
2. Debug-only **Design Catalog** screen: every component and every state, switchable EN/AR and font scale 100%/130%.
3. **Screenshot tests** with **Roborazzi** for every component and screen: EN + AR, compact phone (360×800 dp) + large phone (412×915 dp), and the overlay panel in landscape (800×360 dp and 915×412 dp). Goldens are committed; CI fails on unintended visual changes.
4. After each UI phase, the agent **reviews its own screenshots** against the checklist below, fixes every failure, then exports the final screenshots to `docs/screenshots/<phase>/` (the owner reviews them later; the agent does **not** wait).
5. **Design QA checklist** (all must pass for every screen):
   - [ ] Only theme tokens used (no hard-coded colors/sizes/styles)
   - [ ] Colors used according to the role mapping in §9.3
   - [ ] 4 dp grid, consistent paddings, aligned baselines and edges
   - [ ] Correct RTL mirroring (layout, directional icons, progress direction)
   - [ ] No clipped text at 100% and 130% font scale, in EN and AR
   - [ ] Contrast passes WCAG AA
   - [ ] All states present (loading/empty/error/offline)
   - [ ] Touch targets ≥ 48 dp
   - [ ] Main answer readable in < 2 seconds
   - [ ] Overlay: looks right in landscape on top of the fake game (§10.4) on 2 screen sizes

### 9.14 Accessibility
- Content descriptions / TalkBack labels for all icons, portraits and charts (e.g., "Ahri, Mid, Tier S").
- Font scaling up to 130% without breaking any layout (overlay included); up to 200% in-app with scrolling.
- Focus order logical in both directions; no information only in color.

---

## 10. Quality & testing

### 10.1 Unit tests
- `:core:engine`: ≥ 90% line coverage.
- **Golden tests:** `engine/test-vectors/*.json` with at least 30 draft scenarios (input + expected top picks/order/warnings). The same files will later be used to test the PWA engine so both platforms give identical results.

### 10.2 Integration tests
- Data sync: corrupted file, hash mismatch, partial download, no internet, schema version bump.

### 10.3 UI tests
- Compose UI tests for picker, draft tab, build tab, onboarding, permission flow.

### 10.4 Overlay testing without the real game (agent) + real devices (owner)
**Agent (automated, required):** create a debug-only module `:tools:fakegame`, a fullscreen landscape app that imitates a game (immersive mode, continuous animation, an FPS counter, and a touch counter in every screen corner). Use it on emulators **API 26, 30, 33, 34, 35 and latest**, in two landscape sizes, to verify:
- bubble and panel render above it and stay inside safe insets;
- touches outside the overlay windows reach the fake game (touch counter increases);
- panel opens/closes, picker search opens the keyboard and closes it cleanly;
- the fake game's FPS does not drop measurably while the bubble is idle;
- survival across app switching, rotation, process death, permission revoked.
Write these as instrumented tests where possible (UiAutomator), the rest as a scripted checklist with screenshots in `docs/screenshots/overlay/`.

**Owner (manual, before v1.0.0):** the agent writes `docs/DEVICE_TEST_CHECKLIST.md` from the matrix below; the owner runs it on real phones with Wild Rift.
| Device family | Android | Check |
|---|---|---|
| Samsung (One UI) | 13–15 | overlay over game, Game Booster, battery |
| Xiaomi / Redmi / POCO (HyperOS/MIUI) | 13–15 | pop-up window permission, autostart |
| Oppo / Realme / OnePlus (ColorOS) | 13–15 | floating window permission |
| Google Pixel / stock | 14–16 | baseline |
| Low-end device (≤ 4 GB RAM) | any | performance, FPS, memory |

For each: start overlay → open Wild Rift → use bubble in champion select → play 1 full match with bubble idle → confirm no FPS drop, no crash, no touch blocking.

### 10.5 Monitoring
- Crash-free users target ≥ 99.5%. ANR rate ≤ 0.2%.
- Log non-fatal errors for sync failures (no personal data).

### 10.6 Privacy
- No account login required. No personal data collected. No Riot account connection.
- `PRIVACY.md` in the repo explaining exactly what the app does and does not send (only data downloads, optional crash reports).

---

## 11. PWA (later phase)

- Stack: **Vite + React + TypeScript**, installable PWA (manifest + service worker), offline-first with the same JSON data.
- Port `:core:engine` to TypeScript **and run the same golden test vectors** (§10.1). Results must match Android exactly.
- Same features as the Android app **except the overlay** (iOS cannot draw over other apps). Add an "Add to Home Screen" guide for iPhone (Safari → Share → Add to Home Screen).
- Hosting: Vercel (or Cloudflare Pages). Arabic/English + RTL.

---

## 12. Open source & release (GitHub)

### 12.1 Repository
- Public GitHub repo (monorepo): `android/`, `data-pipeline/`, `data/`, `pwa/` (later), `docs/`.
- Files: `README.md` (AR + EN, screenshots/GIF of the overlay over the game, install guide, Riot disclaimer), `LICENSE`, `CONTRIBUTING.md`, `CONTRIBUTING-DATA.md`, `CODE_OF_CONDUCT.md`, `PRIVACY.md`, `CHANGELOG.md`.
- Suggested licenses (owner confirms): **MIT** or **GPL-3.0** for code, **CC BY-SA 4.0** for community data in `data/`.
- Issue templates: bug report (device, Android version, app version, steps), data correction, feature request. PR template with checklist.
- Branch protection on `main`: CI must pass (build, lint, unit tests, data validation).

### 12.2 Releasing the APK
- Package name: `io.github.<owner>.wrdraftcoach` (owner confirms).
- GitHub Actions workflow: pushing a tag `vX.Y.Z` → builds a **signed release APK** (keystore + passwords stored in GitHub Secrets, never in the repo) → creates a GitHub Release with the APK, its SHA-256 checksum and the changelog.
- Also publish `debug`-free, R8-minified builds only. Keep the same signing key forever (users can't update if the key changes).
- **In-app update check:** on launch (max once per day) call the GitHub Releases API; if a newer version exists, show a banner with "What's new" and a download button. Never auto-install.
- Install guide in README: download APK → allow "Install unknown apps" for the browser → install → follow onboarding.
- Optional later: list the repo in **Obtainium** (works directly with GitHub Releases) and consider **F-Droid** (requires a fully reproducible, open build with no proprietary libraries).

### 12.3 Community launch
- Beta release tagged `v0.x` (pre-release) for a small group first, collect feedback through GitHub Issues or a Discord channel, then `v1.0.0`.
- Versioning: SemVer `versionName`, auto-incremented `versionCode`. In-app "What's new" on update.

---

## 13. Roadmap (phases)

| Phase | Scope | Done when |
|---|---|---|
| **P0 Setup** | Repo, modules, CI (build + tests on every push), lint, localization skeleton | CI green, empty app runs in AR/EN |
| **P0.5 Design system** | §9: M3 theme, color scheme, type, shapes, components, Design Catalog, Roborazzi tests | Catalog passes §9.13 checklist in EN + AR; screenshots exported |
| **P1 Data** | Pipeline, validation, publishing, bundled snapshot, app sync | App shows real champions offline after first sync |
| **P2 Champions** | F1 + F2 | All acceptance criteria of F1/F2 pass |
| **P3 Engine** | `:core:engine` + golden tests (F3, F4 logic) | ≥ 90% coverage, 30+ golden tests pass |
| **P4 Draft UI** | F3 + F4 screens in-app | Full draft analysis usable in-app |
| **P5 Overlay** | F5 + F6 (permissions, device help) | Device matrix §10.4 passes |
| **P6 Polish** | F7, accessibility, performance, crash reporting, privacy | Release checklist complete |
| **P7 Release** | §12: repo docs, signed APK workflow, update check, beta → v1.0.0 | Signed APK installs and updates from GitHub Releases |
| **P8 PWA** | §11 | PWA live, golden tests identical |
| — | F8, F9 | Not in v1 (§15) |

---

## 14. Out of scope (do not build)
- Any in-match real-time tracking (timers, enemy info).
- Account login, Riot account linking, match history (no official Wild Rift player API).
- Social features, chat, boosting, selling accounts.
- Ads inside the overlay (if ads are ever added, only on in-app screens, never over the game).

---

## 15. Final decisions (already made — do not ask the owner)

| Topic | Decision |
|---|---|
| App name | **RiftSense** (tagline: "Draft companion for Wild Rift"). Stored in one place (`app_name` string + `AppConfig.kt`) so it can be renamed later. |
| GitHub owner / repo | **Unknown — ask the owner.** This is the **one question** the agent must ask, at the very start of P0: "What is your GitHub username (or organization), and what repository name do you want?" (suggest `riftsense`). Do not guess or assume a username. Store the answers in `gradle.properties` as `OWNER_GITHUB` and `REPO_NAME`; all URLs (data, update check, issues, package name) are built from these two values. Until answered, use the placeholder `OWNER_GITHUB=CHANGE_ME` and keep working on everything that does not depend on it. |
| Package name | `io.github.<OWNER_GITHUB lowercased>.riftsense` (derived from `OWNER_GITHUB`; replace characters not allowed in package names with `_`). |
| Code license | **MIT**. |
| Data license | **CC BY-SA 4.0** for everything in `data/`. |
| Data mode for v1 | **Community-curated data only.** Numeric stats integration is built as an interface but **disabled**; no stats source is wired in v1. |
| Data hosting | **GitHub Pages** of the same repo (`gh-pages` branch), base URL `https://<OWNER_GITHUB>.github.io/<REPO_NAME>/v1/`. |
| Data publish schedule | On every push to `main` that touches `data/` or `data-pipeline/`, plus a weekly scheduled run to refresh the champion list. |
| Languages | English + Arabic (Egyptian users read Modern Standard Arabic UI text; use clear MSA, not dialect). Default = system language, fallback English. |
| Theme | Dark only, Material 3, seed `#2EC4B6`, dynamic color off (§9). |
| Min/target SDK | `minSdk 26`, `targetSdk` and `compileSdk` = latest stable at build time. |
| Toolchain | Latest stable Kotlin, AGP, Gradle, Compose BOM, material3 ≥ 1.4.0, JDK 17+. |
| Crash reporting | No third-party service. "Copy crash log" + "Report on GitHub" button that opens a pre-filled issue (device, Android version, app version, stack trace). |
| Monetization | None. Optional "Support the project" link to GitHub Sponsors in About (hidden if not configured). |
| F8 (screen auto-detect) | **Not in v1.** Do not build. |
| F9 (AI explanations) | **Not in v1.** Do not build. |
| PWA (§11) | Build **after** Android v1.0.0 is complete, as phase P8. |
| Champion count & coverage | All champions present in the static source must exist in the app. |

### 15.1 Seed data (the agent creates the first version of the data)
The app needs real content on day one. The agent creates the initial `data/` set as follows:
1. **Champions** (names, ids, roles, image URLs): from the static source in §5.2 (automatic).
2. **Items, runes, summoner spells, enchantments:** research the current Wild Rift lists from **official Riot sources** (official Wild Rift website, official patch notes). Record the patch and source URL in `data/SOURCES.md`.
3. **Champion tags** (`damage`, `cc`, `frontline`, …): fill for **every** champion from general game knowledge of each kit.
4. **Builds, skill order, runes, spells:** one build per champion per main role, based on official patch notes, kit knowledge and common practice.
5. **Matchups:** at least the 5 most relevant matchups (good and bad) per champion per main role.
6. **Tiers:** one tier list per role.
7. **Arabic names:** standard Arabic transliteration for every champion and item (`ar_names.json`), plus English aliases for search (e.g., "mf" → Miss Fortune, "j4" → Jarvan IV).

Rules for seed data:
- Every seeded entry has `"verified": false` and `"source": "seed"`. The UI shows a small "Community · unverified" badge on unverified builds/matchups/tiers.
- When a community member confirms or fixes an entry through a PR, it becomes `"verified": true`.
- Seed data must be plausible and internally consistent (valid ids, no duplicate items in a build, skill order uses real abilities). Validation CI (§5.4) must pass.
- This is the **only** exception to rule 0.4 ("do not invent data"): seeded content is allowed because it is clearly labeled as unverified.

---

## 16. What only the owner can do (the agent prepares everything else)

The agent must not stop for these. It prepares scripts and step-by-step instructions in `docs/OWNER_SETUP.md`, then continues working. These are the **only** manual steps:

1. **Create the GitHub repository** `riftsense` (public) and push the code (or give the agent push access).
2. **Create the signing key once** by running `scripts/create-keystore.sh` (prepared by the agent; uses `keytool`), then add these GitHub Secrets: `SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`. Keep a backup of the keystore offline.
3. **Enable GitHub Pages** for the `gh-pages` branch (Settings → Pages).
4. **Real-device test** before `v1.0.0`: follow `docs/DEVICE_TEST_CHECKLIST.md` (prepared by the agent, based on §10.4) on at least one real phone with Wild Rift installed, and report issues as GitHub issues.
5. **Push the release tag** `v1.0.0` when satisfied (the workflow does the rest).

Until the owner does steps 1–3, the agent works locally, uses debug signing, and points the data URL to the bundled snapshot. Nothing else requires the owner.

---

## 17. Definition of done for v1.0.0
- [ ] All phases P0–P7 complete with their acceptance criteria.
- [ ] Every feature F1–F7 works offline after the first launch (bundled snapshot).
- [ ] Overlay passes all emulator checks (§10.4) and the owner's real-device checklist is ready.
- [ ] §9 Design QA checklist passes on every screen; screenshots exported to `docs/screenshots/`.
- [ ] Unit tests, golden tests, screenshot tests and data validation all green in CI.
- [ ] Release workflow produces a signed APK + SHA-256 + changelog on tag push (verified with a dry-run tag on a fork or a `v0.9.0-rc` pre-release).
- [ ] README (EN + AR) with screenshots, install guide, Riot disclaimer, contributing guides, privacy policy, license files.
- [ ] `OPEN_QUESTIONS.md` contains only items that do not block v1.
