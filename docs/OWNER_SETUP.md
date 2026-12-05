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

The public repository exists at `https://github.com/muev-d-between/riftsense`, with `main` pushed and Android CI passing. Branch protection is recommended so the Android workflow must pass before merging.

## 3. Data hosting (done)

The owner chose to make the repository public, matching the spec's open-source distribution. GitHub Pages is enabled from the `gh-pages` branch root, and the live base URL is:

```text
https://muev-d-between.github.io/riftsense/v1/
```

Verified on **2026-12-04**: `v1/latest/manifest.json` reports patch `7.3g` with 30 files, every file matches its manifest SHA-256, and an Android 17 device downloaded and activated snapshot `7.3g-8e986006c047`.

No further hosting setup is required. If the repository ever becomes private again, Pages will stop serving and a new host must be chosen.

## 4. Create the release signing key once

Run the prepared script from the repository root:

```bash
./scripts/create-keystore.sh
```

It creates `riftsense-release.jks` and `riftsense-release.jks.base64`, asks for the passwords interactively, and never writes them into the repository. Back both files up offline. Android users cannot update an installed app if its signing key changes.

Add the four secrets with the GitHub CLI:

```bash
gh secret set SIGNING_KEYSTORE_BASE64 < riftsense-release.jks.base64
gh secret set SIGNING_STORE_PASSWORD
gh secret set SIGNING_KEY_ALIAS --body riftsense
gh secret set SIGNING_KEY_PASSWORD
```

Keep the `riftsense-release.jks` and `.base64` files out of git. The release workflow fails before building if any of these secrets are missing.

## 5. Test a real device before v1.0.0

Run `docs/DEVICE_TEST_CHECKLIST.md` on at least one real phone with Wild Rift installed, including one full match with the bubble idle. Report failures as GitHub issues. P5 is not formally accepted until this matrix passes.

## 6. Push a beta tag, then the release tag

The `.github/workflows/release.yml` workflow runs for every tag starting with `v`. It builds an R8-minified signed APK, verifies it with `apksigner`, writes a SHA-256 file, and creates a GitHub Release. Tags containing `-` are published as prereleases.

Recommended flow:

```bash
git tag -a v0.9.0-rc.1 -m "RiftSense 0.9.0 release candidate"
git push origin v0.9.0-rc.1
```

Install that APK on a test phone, collect feedback, then create the stable tag:

```bash
git tag -a v1.0.0 -m "RiftSense 1.0.0"
git push origin v1.0.0
```

The tag name supplies `versionName`; the GitHub Actions run number supplies the monotonically increasing `versionCode`. Do not publish a release from an unverified local build, and never reuse or rotate the signing key after the first public release.

## 7. Branch protection

Enable branch protection on `main` so the Android, Data, and Release checks must pass before merging. The release workflow only runs on tags, so tag pushes should be restricted to the owner.
