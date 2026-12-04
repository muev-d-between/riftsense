"""Normalise Wild Rift champion identities into stable snapshot records."""

from __future__ import annotations

import re
from typing import Any, Iterable

ROLE_ORDER = ("baron", "jungle", "mid", "dragon", "support")
LANE_TO_ROLE = {
    "top": "baron",
    "jungle": "jungle",
    "mid": "mid",
    "ad": "dragon",
    "support": "support",
}
CLASS_ORDER = ("assassin", "fighter", "mage", "marksman", "support", "tank")

SPECIAL_ALIASES = {
    "aurelion-sol": ("asol",),
    "dr-mundo": ("mundo",),
    "jarvan-iv": ("j4", "jarvan"),
    "k-sante": ("ksante",),
    "kha-zix": ("khazix",),
    "kog-maw": ("kogmaw",),
    "lee-sin": ("leesin",),
    "miss-fortune": ("mf",),
    "monkey-king": ("wukong", "monkey king"),
    "nunu": ("nunu-willump", "nunu and willump"),
    "rek-sai": ("reksai",),
    "twisted-fate": ("tf",),
    "xin-zhao": ("xinzhao",),
}


class ChampionError(ValueError):
    """Raised when champion identities cannot be normalised safely."""


def slugify(value: str) -> str:
    """Return a lowercase hyphenated slug (``AurelionSol`` -> ``aurelion-sol``)."""
    text = value.strip().replace("'", "").replace("\u2019", "")
    text = re.sub(r"([a-z0-9])([A-Z])", r"\1-\2", text)
    text = re.sub(r"([A-Z]+)([A-Z][a-z])", r"\1-\2", text)
    text = text.lower()
    text = re.sub(r"[^a-z0-9]+", "-", text)
    return text.strip("-")


def _arabic_name(
    source_id: str,
    english_name: str,
    arabic_data: dict[str, Any],
    overrides: dict[str, str],
) -> str:
    data = arabic_data.get("data", arabic_data)
    candidate = None
    for key in (source_id, english_name):
        entry = data.get(key)
        if isinstance(entry, dict):
            candidate = entry.get("name")
            if candidate:
                break
    if not candidate:
        candidate = overrides.get(source_id) or overrides.get(slugify(source_id))
    if not isinstance(candidate, str) or not candidate.strip():
        raise ChampionError(
            f"Arabic name missing for champion {source_id!r}; add it to seed/ar_names.json"
        )
    candidate = candidate.strip()
    if not any("\u0600" <= character <= "\u06ff" for character in candidate):
        raise ChampionError(
            f"Arabic name for champion {source_id!r} is not Arabic: {candidate!r}"
        )
    return candidate


def _roles(source: dict[str, Any], overrides: dict[str, list[str]]) -> list[str]:
    source_id = str(source["id"])
    slug = slugify(source_id)
    override = overrides.get(slug) or overrides.get(source_id)
    if override is not None:
        roles = list(override)
    else:
        roles = [LANE_TO_ROLE[lane] for lane in source.get("lanes", []) if lane in LANE_TO_ROLE]
    if not roles:
        classes = set(source.get("roles", []))
        if "marksman" in classes:
            roles = ["dragon"]
        elif "support" in classes:
            roles = ["support"]
        elif "tank" in classes or "fighter" in classes:
            roles = ["baron"]
        else:
            roles = ["mid"]
    unknown = [role for role in roles if role not in ROLE_ORDER]
    if unknown:
        raise ChampionError(f"Champion {source_id!r} has unknown roles: {unknown}")
    return sorted(set(roles), key=ROLE_ORDER.index)


def _classes(source: dict[str, Any]) -> list[str]:
    classes = []
    for value in source.get("roles", []):
        if value not in CLASS_ORDER:
            raise ChampionError(f"Champion {source.get('id')!r} has unknown class: {value!r}")
        if value not in classes:
            classes.append(value)
    if not classes:
        raise ChampionError(f"Champion {source.get('id')!r} has no classes")
    return classes


def _aliases(slug: str, name: str, source_id: str) -> list[str]:
    values: list[str] = []

    def add(value: str) -> None:
        value = value.strip().lower()
        if value and value not in values:
            values.append(value)

    add(slug)
    add(name)
    add(name.replace("'", "").replace("\u2019", ""))
    add(re.sub(r"[^a-z0-9]+", "", slug))
    add(re.sub(r"[^a-z0-9]+", "", name.lower()))
    add(source_id.lower())
    for extra in SPECIAL_ALIASES.get(slug, ()):
        add(extra)
    return values


def build_champions(
    source_champions: Iterable[dict[str, Any]],
    arabic_data: dict[str, Any],
    *,
    overrides: dict[str, str] | None = None,
    role_overrides: dict[str, list[str]] | None = None,
    tags: dict[str, dict[str, Any]] | None = None,
    image_dir: str = "champions",
) -> list[dict[str, Any]]:
    """Return validated champion records for every ``is_wr`` source row."""
    overrides = overrides or {}
    role_overrides = role_overrides or {}
    tags = tags or {}
    champions: dict[str, dict[str, Any]] = {}
    for source in source_champions:
        if not source.get("is_wr"):
            continue
        source_id = source.get("id")
        name = source.get("name")
        if not isinstance(source_id, str) or not source_id.strip():
            raise ChampionError("Wild Rift source contains a champion without an id")
        if not isinstance(name, str) or not name.strip():
            raise ChampionError(f"Champion {source_id!r} has no English name")
        slug = slugify(source_id)
        if not slug:
            raise ChampionError(f"Champion id {source_id!r} cannot be normalised")
        if slug in champions:
            raise ChampionError(f"duplicate champion id after normalisation: {slug}")
        record: dict[str, Any] = {
            "id": slug,
            "name": name.strip(),
            "arabicName": _arabic_name(source_id, name, arabic_data, overrides),
            "roles": _roles(source, role_overrides),
            "classes": _classes(source),
            "aliases": _aliases(slug, name, source_id),
            "image": f"{image_dir}/{slug}.webp" if image_dir else None,
            "verified": False,
            "source": "seed",
        }
        if slug in tags:
            record["tags"] = tags[slug]
        champions[slug] = record
    if not champions:
        raise ChampionError("Wild Rift source returned no champions with is_wr=true")
    return [champions[champion_id] for champion_id in sorted(champions)]
