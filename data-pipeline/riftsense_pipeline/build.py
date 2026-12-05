"""Assemble, validate, and atomically publish a RiftSense data snapshot."""

from __future__ import annotations

import hashlib
import json
import os
import re
import shutil
import tempfile
import time
import urllib.parse
import urllib.request
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

from .champions import ChampionError, ROLE_ORDER, build_champions
from .images import DEFAULT_HERO_LIST_URL, ImageError, fetch_bytes, write_champion_icons
from .validate import validate_dir

DEFAULT_SOURCE_URL = "https://ry2x.github.io/WildRift-Merged-Champion-Data/data_en_US.json"
DEFAULT_AR_URL = "https://ddragon.leagueoflegends.com/cdn/16.23.1/data/ar_AE/champion.json"
DEFAULT_PATCH = "7.3g"
SLUG_RE = re.compile(r"^[a-z0-9]+(?:-[a-z0-9]+)*$")
TIER_KEYS = ("S+", "S", "A", "B", "C", "D")


class BuildError(RuntimeError):
    """A seed or source problem that must abort publishing."""


@dataclass(frozen=True)
class BuildResult:
    patch_dir: Path
    assets_dir: Path | None
    champion_count: int
    build_count: int
    file_count: int


def fetch_json(location: str) -> Any:
    """Read JSON from an HTTP(S) URL, ``file://`` URL, or local path."""
    parsed = urllib.parse.urlparse(location)
    try:
        if parsed.scheme in ("http", "https"):
            request = urllib.request.Request(
                location,
                headers={"User-Agent": "RiftSense-Data-Pipeline/1.0 (+https://github.com/)"},
            )
            with urllib.request.urlopen(request, timeout=60) as response:
                payload = response.read()
        elif parsed.scheme == "file":
            payload = Path(urllib.request.url2pathname(parsed.path)).read_bytes()
        elif parsed.scheme == "":
            payload = Path(location).read_bytes()
        else:
            raise BuildError(f"Unsupported source URL scheme: {parsed.scheme}")
        return json.loads(payload.decode("utf-8-sig"))
    except BuildError:
        raise
    except Exception as error:  # urllib raises several unrelated types
        raise BuildError(f"Cannot read source JSON from {location}: {error}") from error


def load_json(path: Path) -> Any:
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except FileNotFoundError as error:
        raise BuildError(f"Missing seed file: {path}") from error
    except json.JSONDecodeError as error:
        raise BuildError(f"Invalid JSON in {path}: {error}") from error


def load_seed(seed_dir: str | Path) -> dict[str, Any]:
    seed_dir = Path(seed_dir)
    required = (
        "items.json",
        "runes.json",
        "spells.json",
        "champion_tags.json",
        "champion_roles.json",
        "ar_names.json",
        "builds.json",
        "matchups.json",
        "tiers.json",
        "engine_config.json",
        "build_rules.json",
    )
    seed: dict[str, Any] = {}
    for filename in required:
        seed[filename] = load_json(seed_dir / filename)
    return seed


def _require_list(document: Any, key: str, filename: str) -> list[Any]:
    if not isinstance(document, dict) or not isinstance(document.get(key), list):
        raise BuildError(f"{filename}: expected an object with a {key!r} array")
    return document[key]


def _seed_record(record: Any, label: str) -> dict[str, Any]:
    if not isinstance(record, dict):
        raise BuildError(f"{label}: record must be an object")
    if record.get("source") != "seed":
        raise BuildError(f"{label}: seed records must have source=\"seed\"")
    if record.get("verified") is not False:
        raise BuildError(f"{label}: seed records must have verified=false")
    return record


def _localized_name(record: dict[str, Any], label: str) -> dict[str, str]:
    name = record.get("name")
    if not isinstance(name, dict):
        raise BuildError(f"{label}: name must be an object with en and ar")
    english = name.get("en")
    arabic = name.get("ar")
    if not isinstance(english, str) or not english.strip():
        raise BuildError(f"{label}: name.en must not be blank")
    if not isinstance(arabic, str) or not arabic.strip():
        raise BuildError(f"{label}: name.ar must not be blank")
    return {"en": english.strip(), "ar": arabic.strip()}


def _id(record: dict[str, Any], label: str) -> str:
    identifier = record.get("id")
    if not isinstance(identifier, str) or not SLUG_RE.match(identifier):
        raise BuildError(f"{label}: id must be a lowercase slug")
    return identifier


def _catalogue(seed: dict[str, Any], filename: str, key: str, patch: str) -> list[dict[str, Any]]:
    records = _require_list(seed[filename], key, filename)
    output: dict[str, dict[str, Any]] = {}
    for index, raw in enumerate(records):
        label = f"{filename}:{key}[{index}]"
        record = _seed_record(raw, label)
        identifier = _id(record, label)
        if identifier in output:
            raise BuildError(f"{filename}: duplicate id {identifier!r}")
        cleaned: dict[str, Any] = {
            "id": identifier,
            "name": _localized_name(record, label),
            "verified": False,
            "source": "seed",
        }
        if filename == "runes.json":
            if record.get("type") not in ("keystone", "minor"):
                raise BuildError(f"{label}: type must be keystone or minor")
            if record.get("path") not in ("Domination", "Precision", "Resolve", "Sorcery"):
                raise BuildError(f"{label}: path must be a rune path")
        output[identifier] = cleaned
    return [output[identifier] for identifier in sorted(output)]


def _assemble_builds(
    seed: dict[str, Any],
    champions: dict[str, dict[str, Any]],
    item_ids: set[str],
    rune_ids: set[str],
    spell_ids: set[str],
    patch: str,
) -> tuple[dict[str, dict[str, Any]], int]:
    raw_builds = _require_list(seed["builds.json"], "builds", "builds.json")
    builds: list[dict[str, Any]] = []
    seen: set[tuple[str, str]] = set()
    for index, raw in enumerate(raw_builds):
        label = f"builds.json:builds[{index}]"
        record = _seed_record(raw, label)
        champion_id = _id(record, label)
        role = record.get("role")
        if role not in ROLE_ORDER:
            raise BuildError(f"{label}: unknown role {role!r}")
        if champion_id not in champions:
            raise BuildError(f"{label}: unknown champion {champion_id!r}")
        if role not in champions[champion_id]["roles"]:
            raise BuildError(
                f"{label}: role {role!r} is not one of {champion_id!r}'s roles "
                f"{champions[champion_id]['roles']}"
            )
        if (champion_id, role) in seen:
            raise BuildError(f"{label}: duplicate build for {champion_id}/{role}")
        seen.add((champion_id, role))

        runes = record.get("runes")
        if not isinstance(runes, dict):
            raise BuildError(f"{label}: runes must be an object")
        keystone = runes.get("keystone")
        secondary = runes.get("secondary")
        if keystone not in rune_ids:
            raise BuildError(f"{label}: unknown rune {keystone!r}")
        if not isinstance(secondary, list) or not all(isinstance(rune, str) for rune in secondary):
            raise BuildError(f"{label}: runes.secondary must be an array of ids")
        if len(secondary) != len(set(secondary)):
            raise BuildError(f"{label}: duplicate secondary runes")
        if keystone in secondary:
            raise BuildError(f"{label}: keystone must not also be a secondary rune")
        for rune_id in secondary:
            if rune_id not in rune_ids:
                raise BuildError(f"{label}: unknown rune {rune_id!r}")

        spells = record.get("spells")
        if not isinstance(spells, list) or len(spells) != 2 or len(set(spells)) != 2:
            raise BuildError(f"{label}: exactly two different summoner spells are required")
        for spell_id in spells:
            if spell_id not in spell_ids:
                raise BuildError(f"{label}: unknown spell {spell_id!r}")

        items = record.get("items")
        if not isinstance(items, dict):
            raise BuildError(f"{label}: items must be an object")
        core = items.get("core")
        situational = items.get("situational")
        boots = items.get("boots")
        enchant = items.get("enchant", "")
        if not isinstance(core, list) or not core:
            raise BuildError(f"{label}: items.core must be a non-empty array")
        if not isinstance(situational, list):
            raise BuildError(f"{label}: items.situational must be an array")
        if not isinstance(boots, str) or not boots:
            raise BuildError(f"{label}: items.boots must be an id")
        if not isinstance(enchant, str):
            raise BuildError(f"{label}: items.enchant must be a string (empty after 7.2)")
        referenced = list(core) + list(situational) + [boots] + ([enchant] if enchant else [])
        if len(referenced) != len(set(referenced)):
            raise BuildError(f"{label}: duplicate item ids in build")
        for item_id in referenced:
            if item_id not in item_ids:
                raise BuildError(f"{label}: unknown item {item_id!r}")

        skill_order = record.get("skillOrder")
        if not isinstance(skill_order, dict):
            raise BuildError(f"{label}: skillOrder must be an object")
        first3 = skill_order.get("first3")
        max_order = skill_order.get("max")
        if (
            not isinstance(first3, list)
            or len(first3) != 3
            or len(set(first3)) != 3
            or any(letter not in ("Q", "W", "E") for letter in first3)
        ):
            raise BuildError(f"{label}: skillOrder.first3 must be a permutation of Q, W, E")
        if (
            not isinstance(max_order, list)
            or not 1 <= len(max_order) <= 3
            or len(set(max_order)) != len(max_order)
            or any(letter not in ("Q", "W", "E") for letter in max_order)
        ):
            raise BuildError(f"{label}: skillOrder.max must contain unique Q/W/E letters")

        builds.append(
            {
                "id": champion_id,
                "role": role,
                "patch": patch,
                "verified": False,
                "source": "seed",
                "runes": {"keystone": keystone, "secondary": list(secondary)},
                "spells": list(spells),
                "items": {
                    "core": list(core),
                    "boots": boots,
                    "enchant": enchant,
                    "situational": list(situational),
                },
                "skillOrder": {"first3": list(first3), "max": list(max_order)},
            }
        )

    builds.sort(key=lambda build: (build["id"], ROLE_ORDER.index(build["role"])))
    counts: dict[str, int] = {}
    for build in builds:
        counts[build["id"]] = counts.get(build["id"], 0) + 1
    files: dict[str, dict[str, Any]] = {}
    emitted: set[str] = set()
    for build in builds:
        champion_id = build["id"]
        if champion_id not in emitted:
            filename = f"builds/{champion_id}.json"
            emitted.add(champion_id)
        else:
            filename = f"builds/{champion_id}-{build['role']}.json"
        files[filename] = build
    return files, len(builds)


def _assemble_matchups(
    seed: dict[str, Any],
    champions: dict[str, dict[str, Any]],
    patch: str,
) -> dict[str, dict[str, Any]]:
    raw_matchups = _require_list(seed["matchups.json"], "matchups", "matchups.json")
    files: dict[str, dict[str, Any]] = {}
    for index, raw in enumerate(raw_matchups):
        label = f"matchups.json:matchups[{index}]"
        record = _seed_record(raw, label)
        champion_id = _id(record, label)
        role = record.get("role")
        if champion_id not in champions:
            raise BuildError(f"{label}: unknown champion {champion_id!r}")
        if role not in ROLE_ORDER:
            raise BuildError(f"{label}: unknown role {role!r}")
        if role not in champions[champion_id]["roles"]:
            raise BuildError(f"{label}: role {role!r} is not one of {champion_id!r}'s roles")
        vs = record.get("vs")
        synergy = record.get("synergy", [])
        if not isinstance(vs, list) or len(vs) < 5:
            raise BuildError(f"{label}: at least five champions are required in vs")
        if not isinstance(synergy, list):
            raise BuildError(f"{label}: synergy must be an array")
        cleaned_vs = _matchup_entries(vs, label, "vs", champion_id, champions)
        cleaned_synergy = _matchup_entries(synergy, label, "synergy", champion_id, champions)
        path = f"matchups/{role}/{champion_id}.json"
        if path in files:
            raise BuildError(f"{label}: duplicate matchup file {path}")
        files[path] = {
            "id": champion_id,
            "role": role,
            "patch": patch,
            "vs": cleaned_vs,
            "synergy": cleaned_synergy,
        }
    return files


def _matchup_entries(
    entries: list[Any],
    label: str,
    section: str,
    champion_id: str,
    champions: dict[str, dict[str, Any]],
) -> list[dict[str, Any]]:
    output: list[dict[str, Any]] = []
    seen: set[str] = set()
    for index, entry in enumerate(entries):
        if not isinstance(entry, dict):
            raise BuildError(f"{label}:{section}[{index}] must be an object")
        opponent = _id(entry, f"{label}:{section}[{index}]")
        if opponent not in champions:
            raise BuildError(f"{label}:{section}[{index}]: unknown champion {opponent!r}")
        if opponent == champion_id:
            raise BuildError(f"{label}:{section}[{index}]: champion cannot reference itself")
        if opponent in seen:
            raise BuildError(f"{label}:{section}[{index}]: duplicate champion {opponent!r}")
        seen.add(opponent)
        rating = entry.get("rating")
        if not isinstance(rating, int) or isinstance(rating, bool) or not -2 <= rating <= 2:
            raise BuildError(f"{label}:{section}[{index}]: rating must be an integer from -2 to 2")
        cleaned: dict[str, Any] = {"id": opponent, "rating": rating}
        note = entry.get("note")
        if note is not None:
            if not isinstance(note, dict):
                raise BuildError(f"{label}:{section}[{index}]: note must be an object")
            english = note.get("en")
            arabic = note.get("ar")
            if not isinstance(english, str) or not english.strip():
                raise BuildError(f"{label}:{section}[{index}].note: en must not be blank")
            if not isinstance(arabic, str) or not arabic.strip():
                raise BuildError(f"{label}:{section}[{index}].note: ar must not be blank")
            cleaned["note"] = {"en": english.strip(), "ar": arabic.strip()}
        output.append(cleaned)
    return output


def _assemble_tiers(
    seed: dict[str, Any],
    champions: dict[str, dict[str, Any]],
    patch: str,
) -> dict[str, dict[str, Any]]:
    raw_tiers = _require_list(seed["tiers.json"], "tiers", "tiers.json")
    files: dict[str, dict[str, Any]] = {}
    for index, raw in enumerate(raw_tiers):
        label = f"tiers.json:tiers[{index}]"
        record = _seed_record(raw, label)
        role = record.get("role")
        if role not in ROLE_ORDER:
            raise BuildError(f"{label}: unknown role {role!r}")
        tiers = record.get("tiers")
        if not isinstance(tiers, dict) or set(tiers) != set(TIER_KEYS):
            raise BuildError(f"{label}: tiers must contain exactly {', '.join(TIER_KEYS)}")
        seen: set[str] = set()
        cleaned_tiers: dict[str, list[str]] = {}
        for tier_name in TIER_KEYS:
            entries = tiers[tier_name]
            if not isinstance(entries, list):
                raise BuildError(f"{label}: tiers.{tier_name} must be an array")
            for champion_id in entries:
                if not isinstance(champion_id, str) or champion_id not in champions:
                    raise BuildError(f"{label}: unknown champion {champion_id!r} in {tier_name}")
                if champion_id in seen:
                    raise BuildError(f"{label}: duplicate champion {champion_id!r}")
                seen.add(champion_id)
            cleaned_tiers[tier_name] = list(entries)
        path = f"tiers/{role}.json"
        if path in files:
            raise BuildError(f"{label}: duplicate tier file {path}")
        files[path] = {
            "patch": patch,
            "role": role,
            "tiers": cleaned_tiers,
        }
    return files


def _validate_coverage(
    champions: list[dict[str, Any]],
    files: dict[str, dict[str, Any]],
) -> None:
    """Reject a snapshot that would leave a champion or role without content."""
    build_pairs = {
        (record["id"], record["role"])
        for path, record in files.items()
        if path.startswith("builds/")
    }
    matchup_pairs = {
        (record["id"], record["role"])
        for path, record in files.items()
        if path.startswith("matchups/")
    }
    tier_membership: dict[str, set[str]] = {}
    for path, record in files.items():
        if not path.startswith("tiers/"):
            continue
        role = record["role"]
        members = tier_membership.setdefault(role, set())
        for entries in record["tiers"].values():
            members.update(entries)

    errors: list[str] = []
    for champion in champions:
        champion_id = champion["id"]
        if not champion.get("tags"):
            errors.append(f"{champion_id}: missing champion tags")
        if not any(build_id == champion_id for build_id, _ in build_pairs):
            errors.append(f"{champion_id}: missing at least one build")
        for role in champion["roles"]:
            if (champion_id, role) not in build_pairs:
                errors.append(f"{champion_id}/{role}: missing build")
            if (champion_id, role) not in matchup_pairs:
                errors.append(f"{champion_id}/{role}: missing matchup file")
            if champion_id not in tier_membership.get(role, set()):
                errors.append(f"{champion_id}/{role}: missing tier entry")

    if errors:
        shown = "\n".join(errors[:20])
        remaining = len(errors) - 20
        if remaining > 0:
            shown += f"\n... and {remaining} more"
        raise BuildError(f"seed coverage incomplete:\n{shown}")


def assemble_snapshot(
    champions: list[dict[str, Any]],
    seed: dict[str, Any],
    *,
    patch: str,
    generated_at: str,
    enforce_coverage: bool = True,
) -> dict[str, dict[str, Any]]:
    items = _catalogue(seed, "items.json", "items", patch)
    runes = _catalogue(seed, "runes.json", "runes", patch)
    spells = _catalogue(seed, "spells.json", "spells", patch)
    champion_by_id = {champion["id"]: champion for champion in champions}
    item_ids = {item["id"] for item in items}
    rune_ids = {rune["id"] for rune in runes}
    spell_ids = {spell["id"] for spell in spells}

    files: dict[str, dict[str, Any]] = {
        "champions.json": {"patch": patch, "champions": champions},
        "items.json": {"patch": patch, "items": items},
        "runes.json": {"patch": patch, "runes": runes},
        "spells.json": {"patch": patch, "spells": spells},
        "ar_names.json": {
            "patch": patch,
            "names": {
                champion_id: champion_by_id[champion_id]["arabicName"]
                for champion_id in sorted(champion_by_id)
            },
        },
        "engine_config.json": seed["engine_config.json"],
        "build_rules.json": seed["build_rules.json"],
    }
    build_files, _ = _assemble_builds(seed, champion_by_id, item_ids, rune_ids, spell_ids, patch)
    files.update(build_files)
    files.update(_assemble_matchups(seed, champion_by_id, patch))
    files.update(_assemble_tiers(seed, champion_by_id, patch))
    if enforce_coverage:
        _validate_coverage(champions, files)
    return files


def write_json(path: Path, payload: Any) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps(payload, ensure_ascii=False, indent=2, sort_keys=True) + "\n"
    path.write_text(text, encoding="utf-8")


def write_manifest(data_dir: str | Path, patch: str, generated_at: str) -> dict[str, Any]:
    data_dir = Path(data_dir)
    files = []
    for path in sorted(data_dir.rglob("*")):
        if not path.is_file():
            continue
        relative = path.relative_to(data_dir).as_posix()
        if relative == "manifest.json":
            continue
        payload = path.read_bytes()
        files.append(
            {
                "path": relative,
                "sha256": hashlib.sha256(payload).hexdigest(),
                "bytes": len(payload),
            }
        )
    manifest = {
        "schemaVersion": 1,
        "patch": patch,
        "generatedAt": generated_at,
        "files": files,
    }
    write_json(data_dir / "manifest.json", manifest)
    return manifest


def _previous_champion_count(patch_dir: Path, errors: list[str]) -> int | None:
    path = patch_dir / "champions.json"
    if not patch_dir.exists():
        return None
    if not path.is_file():
        errors.append(f"{patch_dir}: existing snapshot has no champions.json; refusing to replace it")
        return None
    try:
        document = json.loads(path.read_text(encoding="utf-8"))
        champions = document["champions"]
        return len(champions)
    except Exception as error:
        errors.append(f"{path}: cannot read previous champion count: {error}")
        return None


def _write_latest_manifest(output_root: Path, patch_dir: Path) -> Path:
    """Mirror the published manifest to v1/latest/manifest.json atomically."""
    latest_dir = output_root / "v1" / "latest"
    latest_dir.mkdir(parents=True, exist_ok=True)
    source = patch_dir / "manifest.json"
    target = latest_dir / "manifest.json"
    temporary = latest_dir / f".manifest-{os.getpid()}-{time.time_ns()}.tmp"
    try:
        temporary.write_bytes(source.read_bytes())
        os.replace(temporary, target)
    finally:
        if temporary.exists():
            temporary.unlink(missing_ok=True)
    return target


def _atomic_replace_dir(source: Path, target: Path) -> None:
    target.parent.mkdir(parents=True, exist_ok=True)
    backup: Path | None = None
    if target.exists() or target.is_symlink():
        backup = target.with_name(f".{target.name}.backup-{os.getpid()}-{time.time_ns()}")
        target.rename(backup)
    try:
        source.rename(target)
    except Exception:
        if backup is not None and not target.exists():
            backup.rename(target)
        raise
    if backup is not None:
        if backup.is_dir() and not backup.is_symlink():
            shutil.rmtree(backup)
        else:
            backup.unlink()


def _generated_at(explicit: str | None) -> str:
    if explicit:
        try:
            datetime.strptime(explicit, "%Y-%m-%dT%H:%M:%SZ")
        except ValueError as error:
            raise BuildError("--generated-at must look like 2026-12-04T00:00:00Z") from error
        return explicit
    epoch = os.environ.get("SOURCE_DATE_EPOCH")
    if epoch:
        try:
            stamp = datetime.fromtimestamp(int(epoch), tz=timezone.utc)
        except ValueError as error:
            raise BuildError("SOURCE_DATE_EPOCH must be an integer Unix timestamp") from error
        return stamp.strftime("%Y-%m-%dT%H:%M:%SZ")
    return datetime.now(tz=timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def build_snapshot(
    source_champions: list[dict[str, Any]],
    arabic_data: dict[str, Any],
    seed_dir: str | Path,
    output_root: str | Path,
    *,
    patch: str = DEFAULT_PATCH,
    generated_at: str | None = None,
    assets_dir: str | Path | None = None,
    schemas_dir: str | Path | None = None,
    enforce_coverage: bool = True,
    hero_list: dict[str, Any] | None = None,
    image_fetcher: Any | None = None,
    strict_images: bool = True,
) -> BuildResult:
    """Build, validate, and publish one snapshot. Raises BuildError on any failure."""
    if not isinstance(patch, str) or not patch.strip():
        raise BuildError("patch must be a non-empty string")
    timestamp = _generated_at(generated_at)
    seed = load_seed(seed_dir)
    tags = seed["champion_tags.json"].get("tags", {})
    roles = seed["champion_roles.json"].get("roles", {})
    ar_overrides = seed["ar_names.json"].get("names", {})
    if not isinstance(tags, dict) or not isinstance(roles, dict) or not isinstance(ar_overrides, dict):
        raise BuildError("seed champion_tags/roles/ar_names must contain objects")

    try:
        champions = build_champions(
            source_champions,
            arabic_data,
            overrides=ar_overrides,
            role_overrides=roles,
            tags=tags,
        )
    except ChampionError as error:
        raise BuildError(str(error)) from error
    files = assemble_snapshot(
        champions,
        seed,
        patch=patch,
        generated_at=timestamp,
        enforce_coverage=enforce_coverage,
    )

    output_root = Path(output_root)
    output_root.parent.mkdir(parents=True, exist_ok=True)
    temporary = Path(tempfile.mkdtemp(prefix=".riftsense-build-", dir=output_root.parent))
    try:
        for relative, payload in files.items():
            write_json(temporary / relative, payload)
        if hero_list is not None:
            try:
                write_champion_icons(
                    source_champions,
                    hero_list,
                    temporary,
                    fetch=image_fetcher or fetch_bytes,
                    strict=strict_images,
                )
            except ImageError as error:
                raise BuildError(str(error)) from error
        manifest = write_manifest(temporary, patch, timestamp)
        errors = validate_dir(
            temporary,
            schemas_dir,
            require_images=hero_list is not None and strict_images,
        )
        if errors:
            raise BuildError("Snapshot validation failed:\n" + "\n".join(errors))

        final_dir = output_root / "v1" / patch
        previous = _previous_champion_count(final_dir, errors)
        if errors:
            raise BuildError("\n".join(errors))
        if previous is not None and len(champions) * 100 < previous * 95:
            drop = (previous - len(champions)) / previous * 100
            raise BuildError(
                f"champion count would drop by {drop:.1f}% "
                f"({previous} -> {len(champions)}), more than the 5% safety limit"
            )

        _atomic_replace_dir(temporary, final_dir)
        published = final_dir
        _write_latest_manifest(output_root, published)
    finally:
        if temporary.exists():
            shutil.rmtree(temporary, ignore_errors=True)

    assets_final: Path | None = None
    if assets_dir is not None:
        assets_final = Path(assets_dir)
        assets_final.parent.mkdir(parents=True, exist_ok=True)
        staging = Path(
            tempfile.mkdtemp(prefix=".riftsense-assets-", dir=assets_final.parent)
        )
        try:
            copy_root = staging / "snapshot"
            shutil.copytree(published, copy_root)
            _atomic_replace_dir(copy_root, assets_final)
        finally:
            if staging.exists():
                shutil.rmtree(staging, ignore_errors=True)

    return BuildResult(
        patch_dir=published,
        assets_dir=assets_final,
        champion_count=len(champions),
        build_count=sum(1 for path in files if path.startswith("builds/")),
        file_count=len(manifest["files"]),
    )
