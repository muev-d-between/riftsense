# Data pipeline

P1 work has not started. This directory will contain the TypeScript or Python pipeline that fetches permitted static champion data, merges community overrides, validates schemas and sanity rules, and publishes versioned JSON to GitHub Pages.

The app must never call upstream sources directly. It will download only pre-built, validated JSON with SHA-256 verification and keep the previous snapshot on any failure.
