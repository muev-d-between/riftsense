# Open questions

Only non-blocking unknowns are recorded here. The build continues with the closest safe alternative.

## Current

- **Data hosting:** GitHub Pages is unavailable for the private repo on the current plan (HTTP 422). The `gh-pages` branch is published and correct, but the public URL 404s. Choose one: make the repo public (spec's open-source model, Pages works free), publish data from a separate public repo, or host `data-pipeline/dist` on Cloudflare Pages/Vercel. The app only needs the resulting `/v1/` base URL.
- **Seed coverage:** P1 ships all 143 champion identities and Arabic names, but only 10 unverified builds for eight champions. Full build/matchup coverage must be completed before P2 signs off F1.
- **Data Source licence:** `ry2x/WildRift-Merged-Champion-Data` declares MIT in its README/package metadata but ships no standalone LICENSE file; attribution is recorded in `data/SOURCES.md`.
- **Riot image source licensing:** still to be confirmed before champion images are published. Image paths are present but no Riot image is committed.
- **Release signing identity:** owner must create and back up the keystore in P7. Debug signing is used until then.
