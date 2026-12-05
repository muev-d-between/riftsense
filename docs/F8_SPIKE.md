# F8 capture spike

**Status:** capture path passed; production parser read 10/10 names from a real match **loading screen**; champion-select pick phase, bans, heat, and the device matrix are still pending
**Goal:** decide whether Live Scan can ship in the v1.0 train. The source spec
requires this go/no-go before any production F8 code.

## What the spike runs

A debug-only `CaptureTestActivity`:

1. Requests `MediaProjection` consent from a visible activity.
2. Starts a `mediaProjection` foreground service before calling
   `getMediaProjection` (Android 14+ requirement).
3. Waits for the tester to tap **Capture now**, with a two-minute fallback, so the pick phase can be captured on demand.
4. Captures one frame, saves it to the app-private `f8-spike/` directory, and
   records mean luminance, frame size, capture/OCR timings, and OCR text.
5. Runs the bundled ML Kit Latin text recognizer on-device.
6. Never uploads or retains a frame outside the app's private files.

Launch it from the debug app drawer as **RiftSense F8 Capture Test**. Start
capture before entering the draft, then tap **Capture now** in the notification
while the real champion-select pick phase is visible. The two-minute fallback
avoids guessing the timing.

## Pass criteria

- The frame is not black/secure (mean luminance is meaningful and the image is
  visible in the test screen).
- Champion names on the champion-select screen are readable by OCR at the
  target device resolution, or a portrait-hash fallback is clearly needed.
- The lock-to-result path can meet 1 s typical / 2 s worst case after the
  production pipeline exists.
- Ten minutes of 1–2 fps capture/OCR stays within a reasonable heat/battery
  budget on the owner's phone.
- The app has no Google Play Services dependency and never interacts with the
  game.

## Emulator proof

![Captured Wild Rift loading frame](screenshots/f8/capture_emulator.png)

The frame is a real MediaProjection capture at 3120×1440, not a screenshot
mock. OCR found the version text; champion select was not reached in this
session.

## Results

| Device / aspect | Capture | OCR | Notes |
|---|---|---|---|
| API 37 emulator, Wild Rift loading | OK, mean luminance 43.85 | 159 ms | Captured “Retrieving version information / App v7.3.0.2813 Res v7.3.88.194”. Not black or `FLAG_SECURE`. |
| API 37 emulator, real match **loading screen** | OK, mean luminance 9.95 | 103 ms full frame / 179 ms cropped | The game content was a 676×1440 portrait strip inside a 3120×1440 capture. Full-frame OCR read only “1!”. Cropping the 676×1440 content and scaling it 1.78× read all ten names: Nasus, Graves, Brand, Miss Fortune, Sona, Kennen, Dr. Mundo, Lissandra, Caitlyn, Blitzcrank. The owner confirmed this was the loading screen, not champion select, which is why the production gate now rejects loading-tip text. |
| Owner phone, 10 drafts / 3 aspect ratios | pending | pending | Owner still needs to run the real-device matrix, bans included. |

## Production implementation

The same crop/scale/OCR path now lives in `:feature:overlay`:

- `LiveScanService` captures at about 1 fps with a `mediaProjection` foreground
  service and pauses while the overlay panel is open or the screen is off.
- `LiveScanAnalyzer` detects the non-black game content, crops it, scales it to
  at least 1200 px wide, and runs bundled ML Kit.
- `parseLiveScan` matches OCR lines against champion names and aliases, splits
  ally/enemy columns, maps by visible role labels when present, detects a
  `You` marker to set the player's role, and falls back to OCR order when one
  column or the role labels are missing.
- `LiveScanGate` rejects the match loading screen (loading-tip text, version
  text) and only accepts frames with champion-select anchors: role labels,
  ban/pick text, or a clock.
- `mergeLiveScan` fills only empty slots, never overwrites a manually changed
  target, and prevents duplicate champions.
- The toggle exists in Settings and in the overlay Draft tab. Frames stay in
  memory; nothing is uploaded or saved.

Known beta limits: ban portraits are still manual, and capture continues while
Live scan is on even when the player leaves champion select. The owner device
matrix decides whether these need another iteration before `v1.0.0`.

## Decision

**Go for the capture + pick-name path.** The emulator proves that
MediaProjection works over Wild Rift, the content strip can be detected, and
cropping/scaling lets bundled OCR read all ten champion names on a real
loading-screen frame. The implementation must crop the game content before
OCR; full-frame OCR is not sufficient. Remaining acceptance: the real
champion-select pick phase (role labels and the player's own slot), ban
detection, 10 drafts / 3 aspect ratios, and the owner's heat/battery run.
Production F8 ships through `v0.9.0-rc.3` for that validation before
`v1.0.0`.
