# Open questions

Only non-blocking unknowns are recorded here. The build continues with the closest safe alternative.

## Current

- **P7 performance evidence:** the R8 release build measures 43.6 MB PSS for the overlay process (under the 60 MB target) and 78–165 ms cold start on the API 37 emulator. Panel-open latency and low-end real-phone FPS/memory remain owner checks.
- **Overlay language after a live change:** the in-app language applies immediately; a running overlay service keeps its locale until the next overlay start. Changing the language before starting the overlay is the intended flow.
- **Overlay real-device acceptance:** the P5 code and emulator/fake-game proof are complete, but the real-device matrix (Samsung/Xiaomi/Oppo/Pixel/low-end) in `docs/DEVICE_TEST_CHECKLIST.md` is an owner step. FPS, Game Booster, and vendor floating-window behavior remain unverified on physical hardware.
- **Seed build quality:** P2 covers every champion/role, but most builds are archetype-based seed content rather than champion-by-champion optimal builds. Community verification is still needed before treating the seed tier list or builds as competitive guidance.
- **Data Source licence:** `ry2x/WildRift-Merged-Champion-Data` declares MIT in its README/package metadata but ships no standalone LICENSE file; attribution is recorded in `data/SOURCES.md`.
- **Riot image source licensing:** still to be confirmed before champion images are published. Image paths are present but no Riot image is committed.
- **Release signing identity:** the real keystore is created outside the repository and the four GitHub Actions signing secrets are configured. The owner still needs to back up the keystore offline, run the P5 device matrix, install a beta APK, and push the beta/stable tags. The GitHub tag workflow has not run yet because no tag has been pushed.
