"""Command line interface for the RiftSense data pipeline."""

from __future__ import annotations

import argparse
import sys
from pathlib import Path

from .build import (
    DEFAULT_AR_URL,
    DEFAULT_PATCH,
    DEFAULT_SOURCE_URL,
    BuildError,
    build_snapshot,
    fetch_json,
)
from .images import DEFAULT_HERO_LIST_URL
from .validate import validate_dir


def _parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="python3 -m riftsense_pipeline",
        description="Build and validate the offline RiftSense data snapshot.",
    )
    subcommands = parser.add_subparsers(dest="command", required=True)

    build = subcommands.add_parser("build", help="fetch, merge, validate, and publish a snapshot")
    build.add_argument("--source-url", default=DEFAULT_SOURCE_URL, help="Wild Rift champion JSON URL or path")
    build.add_argument("--ar-url", default=DEFAULT_AR_URL, help="Data Dragon ar_AE champion JSON URL or path")
    build.add_argument("--seed-dir", default="seed", help="directory containing seed JSON files")
    build.add_argument("--output", default="dist", help="publish root; writes v1/{patch}/ beneath it")
    build.add_argument("--patch", default=DEFAULT_PATCH, help="data patch label")
    build.add_argument(
        "--generated-at",
        default=None,
        help="fixed UTC timestamp (2026-12-04T00:00:00Z); defaults to SOURCE_DATE_EPOCH or now",
    )
    build.add_argument(
        "--assets-dir",
        default=None,
        help="optional Android assets root; replaces it with the snapshot (manifest at its root)",
    )
    build.add_argument("--schemas", default=None, help="optional schema directory override")
    build.add_argument(
        "--hero-list-url",
        default=DEFAULT_HERO_LIST_URL,
        help="Wild Rift hero-list JSON URL or path for champion head icons",
    )
    build.add_argument(
        "--skip-images",
        action="store_true",
        help="build without downloading champion head icons",
    )

    validate = subcommands.add_parser("validate", help="validate an existing snapshot directory")
    validate.add_argument("--data-dir", required=True, help="directory containing manifest.json")
    validate.add_argument("--schemas", default=None, help="optional schema directory override")
    return parser


def main(argv: list[str] | None = None) -> int:
    args = _parser().parse_args(argv)
    if args.command == "validate":
        errors = validate_dir(args.data_dir, args.schemas)
        if errors:
            for error in errors:
                print(f"ERROR {error}", file=sys.stderr)
            print(f"FAILED {len(errors)} error(s) in {args.data_dir}", file=sys.stderr)
            return 1
        print(f"OK {args.data_dir}")
        return 0

    try:
        source = fetch_json(args.source_url)
        arabic = fetch_json(args.ar_url)
        hero_list = None if args.skip_images else fetch_json(args.hero_list_url)
        result = build_snapshot(
            source,
            arabic,
            args.seed_dir,
            args.output,
            patch=args.patch,
            generated_at=args.generated_at,
            assets_dir=args.assets_dir,
            schemas_dir=args.schemas,
            hero_list=hero_list,
        )
    except BuildError as error:
        print(f"ERROR {error}", file=sys.stderr)
        return 1
    print(
        f"Published {result.patch_dir}: {result.champion_count} champions, "
        f"{result.build_count} builds, {result.file_count} hashed files"
    )
    if result.assets_dir is not None:
        print(f"Copied snapshot to {result.assets_dir}")
    return 0
