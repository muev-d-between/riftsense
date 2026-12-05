"""Schema and sanity validation for a RiftSense snapshot directory."""

from __future__ import annotations

import hashlib
import json
import math
from datetime import datetime
from pathlib import Path, PurePosixPath
from typing import Any, Iterable

from jsonschema import Draft202012Validator

ROOT_SCHEMAS = {
    "champions.json": "champions.schema.json",
    "items.json": "items.schema.json",
    "runes.json": "runes.schema.json",
    "spells.json": "spells.schema.json",
    "ar_names.json": "ar_names.schema.json",
    "engine_config.json": "engine_config.schema.json",
    "build_rules.json": "build_rules.schema.json",
}
PREFIX_SCHEMAS = (
    ("builds/", "build.schema.json"),
    ("matchups/", "matchups.schema.json"),
    ("tiers/", "tiers.schema.json"),
    ("stats/", "stats.schema.json"),
)
ROLES = {"baron", "jungle", "mid", "dragon", "support"}
TIER_KEYS = ("S+", "S", "A", "B", "C", "D")


def _schema_name(path: str) -> str | None:
    if path in ROOT_SCHEMAS:
        return ROOT_SCHEMAS[path]
    for prefix, schema in PREFIX_SCHEMAS:
        if path.startswith(prefix):
            return schema
    return None


def _load_json(path: Path, errors: list[str], label: str) -> Any | None:
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except FileNotFoundError:
        errors.append(f"{label}: file does not exist")
    except json.JSONDecodeError as error:
        errors.append(f"{label}: invalid JSON at line {error.lineno} column {error.colno}: {error.msg}")
    except OSError as error:
        errors.append(f"{label}: cannot read: {error}")
    return None


def _validate_schema(instance: Any, schema_path: Path, label: str, errors: list[str]) -> None:
    try:
        schema = json.loads(schema_path.read_text(encoding="utf-8"))
    except FileNotFoundError:
        errors.append(f"{label}: schema not found: {schema_path}")
        return
    except json.JSONDecodeError as error:
        errors.append(f"{label}: schema {schema_path.name} is invalid JSON: {error}")
        return
    validator = Draft202012Validator(schema)
    for error in sorted(validator.iter_errors(instance), key=lambda item: list(item.absolute_path)):
        field = "/".join(str(part) for part in error.absolute_path)
        location = f"{label}:{field}" if field else label
        errors.append(f"{location}: {error.message}")


def _safe_relative(path: str) -> bool:
    candidate = PurePosixPath(path)
    return not candidate.is_absolute() and ".." not in candidate.parts


def validate_dir(
    data_dir: str | Path,
    schemas_dir: str | Path | None = None,
    *,
    require_images: bool = False,
) -> list[str]:
    """Validate every schema, hash, cross-reference, and numeric range.

    Returns a list of human-readable errors. An empty list means valid.
    """
    data_dir = Path(data_dir)
    schemas_dir = Path(schemas_dir) if schemas_dir is not None else Path(__file__).resolve().parents[1] / "schemas"
    errors: list[str] = []
    if not data_dir.is_dir():
        return [f"{data_dir}: data directory does not exist"]

    manifest_path = data_dir / "manifest.json"
    manifest = _load_json(manifest_path, errors, "manifest.json")
    if manifest is None:
        return errors
    _validate_schema(manifest, schemas_dir / "manifest.schema.json", "manifest.json", errors)
    if not isinstance(manifest, dict):
        return errors

    patch = manifest.get("patch")
    generated_at = manifest.get("generatedAt")
    if isinstance(generated_at, str):
        try:
            datetime.strptime(generated_at, "%Y-%m-%dT%H:%M:%SZ")
        except ValueError:
            errors.append("manifest.json:generatedAt: must be a UTC timestamp ending in Z")

    file_entries = manifest.get("files")
    if not isinstance(file_entries, list):
        return errors
    parsed: dict[str, Any] = {}
    listed: set[str] = set()
    for index, entry in enumerate(file_entries):
        if not isinstance(entry, dict):
            continue
        relative = entry.get("path")
        if not isinstance(relative, str):
            continue
        label = f"manifest.json:files[{index}]"
        if relative in listed:
            errors.append(f"{label}: duplicate path {relative!r}")
            continue
        listed.add(relative)
        if not _safe_relative(relative):
            errors.append(f"{label}: unsafe path {relative!r}")
            continue
        path = data_dir / relative
        if not path.is_file():
            errors.append(f"{relative}: file listed in manifest does not exist")
            continue
        try:
            payload = path.read_bytes()
        except OSError as error:
            errors.append(f"{relative}: cannot read: {error}")
            continue
        if entry.get("bytes") != len(payload):
            errors.append(
                f"{relative}: manifest bytes {entry.get('bytes')!r} do not match {len(payload)}"
            )
        digest = hashlib.sha256(payload).hexdigest()
        if entry.get("sha256") != digest:
            errors.append(f"{relative}: manifest sha256 does not match file bytes")
        if relative.endswith(".webp"):
            if not (payload.startswith(b"RIFF") and payload[8:12] == b"WEBP"):
                errors.append(f"{relative}: not a WebP image")
            continue
        instance = _load_json(path, errors, relative)
        if instance is None:
            continue
        parsed[relative] = instance

        schema_name = _schema_name(relative)
        if schema_name is None:
            errors.append(f"{relative}: no schema registered for this path")
        else:
            _validate_schema(instance, schemas_dir / schema_name, relative, errors)

    for path in sorted(data_dir.rglob("*.json")):
        relative = path.relative_to(data_dir).as_posix()
        if relative != "manifest.json" and relative not in listed:
            errors.append(f"{relative}: file exists but is not listed in manifest.json")
    for path in sorted(data_dir.rglob("*.webp")):
        relative = path.relative_to(data_dir).as_posix()
        if relative not in listed:
            errors.append(f"{relative}: file exists but is not listed in manifest.json")

    errors.extend(_sanity_errors(parsed, patch))
    if require_images:
        champions_doc = parsed.get("champions.json", {})
        champions = champions_doc.get("champions", []) if isinstance(champions_doc, dict) else []
        for champion in champions:
            if not isinstance(champion, dict):
                continue
            champion_id = champion.get("id")
            image = champion.get("image")
            if image is not None and image not in listed:
                errors.append(f"champions.json:{champion_id}: image {image!r} is missing")
    return errors


def _record_map(records: Iterable[dict[str, Any]], key: str, label: str, errors: list[str]) -> dict[str, dict[str, Any]]:
    result: dict[str, dict[str, Any]] = {}
    for record in records:
        if not isinstance(record, dict):
            continue
        identifier = record.get(key)
        if not isinstance(identifier, str):
            continue
        if identifier in result:
            errors.append(f"{label}: duplicate {key} {identifier!r}")
        else:
            result[identifier] = record
    return result


def _check_patch(record: dict[str, Any], label: str, patch: Any, errors: list[str]) -> None:
    if record.get("patch") != patch:
        errors.append(
            f"{label}: patch {record.get('patch')!r} does not match manifest patch {patch!r}"
        )


def _seed_verification(record: dict[str, Any], label: str, errors: list[str]) -> None:
    if record.get("source") == "seed" and record.get("verified") is not False:
        errors.append(f"{label}: seed records must have verified=false")
    if record.get("verified") is True and record.get("source") == "seed":
        errors.append(f"{label}: verified seed record must be promoted out of source=seed")


def _sanity_errors(files: dict[str, Any], patch: Any) -> list[str]:
    errors: list[str] = []
    required = {"champions.json", "items.json", "runes.json", "spells.json", "ar_names.json"}
    for relative in sorted(required):
        if relative not in files:
            errors.append(f"{relative}: required root file is missing from manifest")

    champions_doc = files.get("champions.json", {})
    items_doc = files.get("items.json", {})
    runes_doc = files.get("runes.json", {})
    spells_doc = files.get("spells.json", {})
    champions = champions_doc.get("champions", []) if isinstance(champions_doc, dict) else []
    items = items_doc.get("items", []) if isinstance(items_doc, dict) else []
    runes = runes_doc.get("runes", []) if isinstance(runes_doc, dict) else []
    spells = spells_doc.get("spells", []) if isinstance(spells_doc, dict) else []
    champion_by_id = _record_map(champions, "id", "champions.json", errors)
    item_by_id = _record_map(items, "id", "items.json", errors)
    rune_by_id = _record_map(runes, "id", "runes.json", errors)
    spell_by_id = _record_map(spells, "id", "spells.json", errors)

    _check_patch(champions_doc, "champions.json", patch, errors)
    for champion_id, champion in champion_by_id.items():
        label = f"champions.json:{champion_id}"
        _seed_verification(champion, label, errors)
        if not champion.get("arabicName", "").strip():
            errors.append(f"{label}: arabicName must not be blank")
        if champion.get("image") is not None and champion.get("image") != f"champions/{champion_id}.webp":
            errors.append(f"{label}: image path must be champions/{champion_id}.webp or null")
        for role in champion.get("roles", []):
            if role not in ROLES:
                errors.append(f"{label}: unknown role {role!r}")
    if not champion_by_id:
        errors.append("champions.json: at least one champion is required")

    for relative, document in files.items():
        if relative in required or relative in {"engine_config.json", "build_rules.json"}:
            continue
        if isinstance(document, dict) and relative.endswith(".json"):
            expected = patch
            if document.get("patch") != expected:
                errors.append(
                    f"{relative}: patch {document.get('patch')!r} does not match manifest patch {expected!r}"
                )

    ar_doc = files.get("ar_names.json", {})
    ar_names = ar_doc.get("names", {}) if isinstance(ar_doc, dict) else {}
    if not isinstance(ar_names, dict):
        ar_names = {}
    for champion_id, champion in champion_by_id.items():
        arabic = ar_names.get(champion_id)
        if not isinstance(arabic, str) or not arabic.strip():
            errors.append(f"ar_names.json: missing Arabic name for {champion_id!r}")
        elif arabic.strip() != champion.get("arabicName"):
            errors.append(f"ar_names.json: name for {champion_id!r} disagrees with champions.json")

    for relative, build in files.items():
        if not relative.startswith("builds/"):
            continue
        if not isinstance(build, dict):
            continue
        label = relative
        build_id = build.get("id")
        role = build.get("role")
        _seed_verification(build, label, errors)
        champion = champion_by_id.get(build_id)
        if champion is None:
            errors.append(f"{label}: unknown champion {build_id!r}")
        elif role not in champion.get("roles", []):
            errors.append(f"{label}: role {role!r} is not one of the champion roles")
        runes_section = build.get("runes", {})
        keystone = runes_section.get("keystone") if isinstance(runes_section, dict) else None
        if keystone not in rune_by_id:
            errors.append(f"{label}: unknown rune {keystone!r}")
        secondary = runes_section.get("secondary", []) if isinstance(runes_section, dict) else []
        for rune_id in secondary:
            if rune_id not in rune_by_id:
                errors.append(f"{label}: unknown rune {rune_id!r}")
            if rune_id == keystone:
                errors.append(f"{label}: keystone {rune_id!r} must not also be a secondary rune")
        for spell_id in build.get("spells", []):
            if spell_id not in spell_by_id:
                errors.append(f"{label}: unknown spell {spell_id!r}")
        items_section = build.get("items", {})
        if not isinstance(items_section, dict):
            items_section = {}
        core = items_section.get("core", [])
        if not core:
            errors.append(f"{label}: items/core must contain at least one item")
        referenced = list(core) + list(items_section.get("situational", []))
        boots = items_section.get("boots")
        enchant = items_section.get("enchant")
        if boots:
            referenced.append(boots)
        if enchant:
            referenced.append(enchant)
        if len(referenced) != len(set(referenced)):
            errors.append(f"{label}: duplicate item ids in build")
        for item_id in referenced:
            if item_id not in item_by_id:
                errors.append(f"{label}: unknown item {item_id!r}")

    for relative, matchup in files.items():
        if not relative.startswith("matchups/"):
            continue
        if not isinstance(matchup, dict):
            continue
        label = relative
        _seed_verification(matchup, label, errors)
        champion_id = matchup.get("id")
        role = matchup.get("role")
        champion = champion_by_id.get(champion_id)
        if champion is None:
            errors.append(f"{label}: unknown champion {champion_id!r}")
        elif role not in champion.get("roles", []):
            errors.append(f"{label}: role {role!r} is not one of the champion roles")
        for section in ("vs", "synergy"):
            entries = matchup.get(section, [])
            seen: set[str] = set()
            for entry in entries:
                if not isinstance(entry, dict):
                    continue
                opponent = entry.get("id")
                rating = entry.get("rating")
                if opponent not in champion_by_id:
                    errors.append(f"{label}:{section}: unknown champion {opponent!r}")
                if opponent == champion_id:
                    errors.append(f"{label}:{section}: champion cannot reference itself")
                if opponent in seen:
                    errors.append(f"{label}:{section}: duplicate champion {opponent!r}")
                seen.add(opponent)
                if not isinstance(rating, int) or not -2 <= rating <= 2:
                    errors.append(f"{label}:{section}: rating {rating!r} outside -2..2")

    for relative, tier in files.items():
        if not relative.startswith("tiers/"):
            continue
        if not isinstance(tier, dict):
            continue
        label = relative
        _seed_verification(tier, label, errors)
        role = tier.get("role")
        if role not in ROLES:
            errors.append(f"{label}: unknown role {role!r}")
        seen: set[str] = set()
        tier_map = tier.get("tiers", {})
        for tier_name in TIER_KEYS:
            for champion_id in tier_map.get(tier_name, []):
                if champion_id not in champion_by_id:
                    errors.append(f"{label}:{tier_name}: unknown champion {champion_id!r}")
                if champion_id in seen:
                    errors.append(f"{label}: champion {champion_id!r} appears in more than one tier")
                seen.add(champion_id)

    for relative, stats in files.items():
        if not relative.startswith("stats/"):
            continue
        if not isinstance(stats, dict):
            continue
        label = relative
        role = stats.get("role")
        if role not in ROLES:
            errors.append(f"{label}: unknown role {role!r}")
        seen: set[str] = set()
        for index, row in enumerate(stats.get("champions", [])):
            if not isinstance(row, dict):
                continue
            champion_id = row.get("id")
            if champion_id not in champion_by_id:
                errors.append(f"{label}:champions[{index}]: unknown champion {champion_id!r}")
            if champion_id in seen:
                errors.append(f"{label}:champions[{index}]: duplicate champion {champion_id!r}")
            seen.add(champion_id)
            wr = row.get("wr")
            if isinstance(wr, (int, float)) and not math.isnan(wr) and not 0.30 <= wr <= 0.70:
                errors.append(
                    f"{label}:champions[{index}].wr {wr!r} outside allowed range 0.30..0.70"
                )
            for field in ("pr", "br"):
                value = row.get(field)
                if isinstance(value, (int, float)) and not 0 <= value <= 1:
                    errors.append(f"{label}:champions[{index}].{field} {value!r} outside 0..1")

    return errors
