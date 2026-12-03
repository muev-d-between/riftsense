# Owner setup

Only the repository owner can perform these steps. The build and tests continue locally with placeholders and debug signing until they are done.

## 1. Choose the GitHub identity

In `android/gradle.properties`, replace:

```properties
OWNER_GITHUB=CHANGE_ME
REPO_NAME=riftsense
```

with the real GitHub username or organization and repository name. For example:

```properties
OWNER_GITHUB=my-github-name
REPO_NAME=riftsense
```

The public application ID becomes `io.github.my_github_name.riftsense`; characters outside `a-z`, `0-9`, and `_` are replaced with `_`. Generated URLs and the application ID update automatically. The internal Kotlin namespace remains `io.github.riftsense` and does not need to be renamed.

## 2. Create and push the repository

Create a public GitHub repository named `riftsense` (or the chosen name), then push this project to its `main` branch. Branch protection should require the Android CI workflow to pass.

## 3. Enable GitHub Pages for data

The P1 data pipeline will publish to the `gh-pages` branch. In **Settings → Pages**, select **Deploy from a branch**, then choose `gh-pages` and `/ (root)`. The expected data base URL is:

```text
https://<OWNER_GITHUB>.github.io/<REPO_NAME>/v1/
```

Do not enable Pages before the first data workflow exists; the branch will be created by P1.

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
