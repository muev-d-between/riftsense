# RiftSense performance budget

This note records the performance rules from spec §8.8/§10 and how each one is
kept or measured. It is updated at the P6 gate.

## Budgets

| Area | Budget | How it is kept | Status |
|---|---|---|---|
| Idle bubble | No recomposition loop, no timer, no polling | `OverlayService` has no `Handler`, `Timer`, or repeating coroutine. Compose state changes only on touch, settings changes, or a new draft pick. | Verified by source inspection |
| Service memory | < 60 MB | One snapshot held in memory, one Compose view per window, no images decoded for the bubble. | R8 release build 37.7–43.6 MB PSS; meets the target |
| Panel open | < 150 ms | Snapshot, catalog, and engines are created once when the service starts; opening the panel only adds the second window and composes the current state. | Not yet measured; release/owner step |
| Data loading | Preload at service start; zero network while running | `loadData()` calls `RiftData.repository().load()` once at service start. The service never calls `sync()`. Synchronisation stays in `DataSyncWorker`. | Verified by source inspection |
| App cold start | No full-screen spinner after first load; no layout jump | The bundled snapshot is loaded before the first frame; the UI shows a skeleton while the repository reads, then a stable layout. | Measured on the API 37 emulator (see below) |
| Text scaling | 130% everywhere, 200% in-app with scrolling | Settings uses `LazyColumn`; the language, role, and refresh chip rows wrap onto new lines; the champion-pool dialog has its own scrolling list. Goldens cover 100%, 130%, and 200%. | Verified by Roborazzi goldens |
| Overlay text scaling | 130% without clipping | Panel uses compact tokens and scrollable tabs; the 130% catalog specimen covers the panel. | Verified by catalog golden |

## Measurement method

- Device: Android 17 (API 37) emulator `SM_S938B`, 1440×3120, 560 dpi.
- Cold start: `adb shell am force-stop <applicationId>`, then
  `adb shell am start -W -n <applicationId>/io.github.riftsense.MainActivity`
  three times per build.
- Memory: with the app open and the overlay bubble visible,
  `adb shell dumpsys meminfo <applicationId>`.
- Panel latency: `adb shell dumpsys gfxinfo <applicationId> framestats`
  while opening the panel from the bubble; the sum of frame durations for the
  panel's first composition must stay below 150 ms.

## Results

Measured on 2026-12-04 on the Android 17 emulator (1440×3120, 560 dpi):

| Metric | Result | Notes |
|---|---|---|
| Cold start | 78–474 ms across twelve runs | `am start -W` after `force-stop`; debug 145–474 ms, release-style 117–335 ms, R8 release 78–165 ms |
| Overlay process memory | 37.7–43.6 MB PSS (R8 release) / 75.9 MB (release-style, no R8) / 123.5 MB (debug) | Bubble visible, activity finished. R8 release runs are the release result; debug includes Compose UI tooling |
| Baseline app process | 79.2 MB PSS (release-style, no R8) | No overlay; the bubble adds little measurable memory over the app process |
| Java heap | 6.3–12.8 MB PSS (R8 release) | Snapshot, Compose state, and app classes |
| Graphics | 3.7–3.9 MB PSS | Bubble-only state |
| Panel latency | Not yet recorded | Needs a reliable device tap and the owner device matrix |

The R8 release build meets the 60 MB service target at 37.7–43.6 MB PSS, with
6.3–12.8 MB of Java heap and about 5–6 MB of code. The earlier 75.9 MB release-style
measurement and 123.5 MB debug measurement are kept as history. Panel latency
still needs a reliable device tap measurement, and the owner's low-end phone
check remains the final performance gate.
