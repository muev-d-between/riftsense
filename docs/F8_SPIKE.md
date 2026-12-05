# F8 capture spike

**Status:** capture path passed on the emulator; champion-select accuracy is pending the owner run
**Goal:** decide whether Live Scan can ship in the v1.0 train. The source spec
requires this go/no-go before any production F8 code.

## What the spike runs

A debug-only `CaptureTestActivity`:

1. Requests `MediaProjection` consent from a visible activity.
2. Starts a `mediaProjection` foreground service before calling
   `getMediaProjection` (Android 14+ requirement).
3. Waits ten seconds so the tester can switch to Wild Rift champion select.
4. Captures one frame, saves it to the app-private `f8-spike/` directory, and
   records mean luminance, frame size, capture/OCR timings, and OCR text.
5. Runs the bundled ML Kit Latin text recognizer on-device.
6. Never uploads or retains a frame outside the app's private files.

Launch it from the debug app drawer as **RiftSense F8 Capture Test**.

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
| API 37 emulator, 3120×1440 landscape | OK, mean luminance 43.85 | 159 ms | Captured the Wild Rift loading screen: “Retrieving version information / App v7.3.0.2813 Res v7.3.88.194”. Not black or `FLAG_SECURE`. Champion select was not reached in this session. |
| Owner phone, champion select | pending | pending | Owner must run the debug Capture Test over a real champion select. |

## Decision

**Conditional go for the capture path.** The emulator proves that
MediaProjection, landscape capture, and bundled OCR work over Wild Rift without
`FLAG_SECURE` blocking the frame. The remaining go/no-go evidence is champion
selection: 10/10 slot detection, champion-name OCR accuracy, ban detection, and
the owner's 10-minute heat/battery run. Production F8 is not written until that
run passes; then it ships behind a feature flag and goes through
`v0.9.0-rc.2` before `v1.0.0`.
