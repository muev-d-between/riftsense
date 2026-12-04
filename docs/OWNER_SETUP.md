# Owner setup

Only the repository owner can perform these steps. The project is already configured with owner `muev-d-between`, repository `riftsense`, and debug signing.

## 1. GitHub identity (configured)

Current `android/gradle.properties`:

```properties
OWNER_GITHUB=muev-d-between
REPO_NAME=riftsense
```

The public application ID is `io.github.muev_d_between.riftsense`. Generated URLs and the application ID update automatically if the repository moves. The internal Kotlin namespace remains `io.github.riftsense` and does not need to be renamed.

## 2. Repository (created)

The private repository exists at `https://github.com/muev-d-between/riftsense`, with `main` pushed and Android CI passing. Branch protection is recommended so the Android workflow must pass before merging.

## 3. Enable data hosting

The P1 data workflow publishes to the `gh-pages` branch. On **2026-12-04**, GitHub rejected enabling Pages for this private repository with HTTP 422: the current plan does not support Pages for private repositories.

The `gh-pages` branch exists and contains `v1/latest/manifest.json` for patch `7.3g`. Choose one of these before the public sync URL can work:

1. Make the repository public (matches the spec's open-source distribution; Pages then works on the free plan).
2. Keep the app repo private and publish `data-pipeline/dist/` to a separate public repository with Pages.
3. Publish `data-pipeline/dist/` to Cloudflare Pages or Vercel (both allowed by spec §5.4).

For options 1 and 2, the expected base URL is:

```text
https://<OWNER_GITHUB>.github.io/<REPO_NAME>/v1/
```

For Cloudflare/Vercel, set the app's data base URL to the deployment URL plus `/v1/`. The Android client requires no code change, only the URL.

## 4. Create the release signing key once

Before the first signed release, run the prepared keystore script (added in P7) and store these GitHub Actions secrets:

- `SIGNING_KEYSTORE_BASE64`
- `SIGNING_STORE_PASSWORD`
- `SIGNING_KEY_ALIAS`
- `SIGNING_KEY_PASSWORD`

Keep an offline backup of the keystore. Android users cannot update an installed app if its signing key changes.

## 5. Test a real device before v1.0.0

P5 will add `docs/DEVICE_TEST_CHECKLIST.md` based on the overlay device matrix. Run it on at least one real phone with Wild Rift installed, including one full match with the bubble idle. Report failures as GitHub issues.

## 6. Push the release tag

P7 will add the signed-release workflow. Once the checklist passes, push a tag such as `v1.0.0`; the workflow builds and publishes the APK, checksum, and changelog. Do not publish a release from an unverified local build.
