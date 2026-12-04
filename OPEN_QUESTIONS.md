# Open questions

Only non-blocking unknowns are recorded here. The build continues with the closest safe alternative.

## Current

- **P6 performance evidence:** cold start and overlay memory are measured on the Android 17 emulator and recorded in `docs/PERFORMANCE.md`; the overlay process is still above the 60 MB target until R8 in P7. Panel latency and low-end real-phone FPS/memory remain part of the P7/owner checks.
- **Overlay language after a live change:** the in-app language applies immediately; a running overlay service keeps its locale until the next overlay start. Changing the language before starting the overlay is the intended flow.
- **Overlay real-device acceptance:** the P5 code and emulator/fake-game proof are complete, but the real-device matrix (Samsung/Xiaomi/Oppo/Pixel/low-end) in `docs/DEVICE_TEST_CHECKLIST.md` is an owner step. FPS, Game Booster, and vendor floating-window behavior remain unverified on physical hardware.
- **Seed build quality:** P2 covers every champion/role, but most builds are archetype-based seed content rather than champion-by-champion optimal builds. Community verification is still needed before treating the seed tier list or builds as competitive guidance.
- **Data Source licence:** `ry2x/WildRift-Merged-Champion-Data` declares MIT in its README/package metadata but ships no standalone LICENSE file; attribution is recorded in `data/SOURCES.md`.
- **Riot image source licensing:** still to be confirmed before champion images are published. Image paths are present but no Riot image is committed.
- **Release signing identity:** owner must create and back up the keystore in P7. Debug signing is used until then.
