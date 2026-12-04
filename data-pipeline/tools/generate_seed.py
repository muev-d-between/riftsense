#!/usr/bin/env python3
"""Generate deterministic, clearly-unverified seed coverage for RiftSense.

This is a development tool, not part of the runtime pipeline. It reads the
current bundled champion identities, preserves every hand-curated record that
already exists, and fills the remaining champion/role gaps from reviewed
role archetypes and a per-champion signature item.

Run from the repository root:

    python3 data-pipeline/tools/generate_seed.py
    python3 data-pipeline/tools/generate_seed.py --check
"""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[2]
SEED = ROOT / "data-pipeline" / "seed"
CHAMPIONS = ROOT / "android" / "app" / "src" / "main" / "assets" / "rift-data" / "champions.json"
ROLE_ORDER = ("baron", "jungle", "mid", "dragon", "support")
TIER_KEYS = ("S+", "S", "A", "B", "C", "D")

# One identifiable first item per champion, from general Wild Rift knowledge.
# The rest of the build comes from the role archetype, so every champion still
# has a coherent, valid build without copying any third-party guide.
SIGNATURE_ITEMS = {
    "aatrox": "black-cleaver",
    "ahri": "ludens-echo",
    "akali": "riftmaker",
    "akshan": "essence-reaver",
    "alistar": "locket-of-the-iron-solari",
    "ambessa": "eclipse",
    "amumu": "sunfire-aegis",
    "annie": "ludens-echo",
    "ashe": "kraken-slayer",
    "aurelion-sol": "liandrys-torment",
    "aurora": "liandrys-torment",
    "bard": "imperial-mandate",
    "blitzcrank": "locket-of-the-iron-solari",
    "brand": "liandrys-torment",
    "braum": "locket-of-the-iron-solari",
    "caitlyn": "infinity-edge",
    "camille": "trinity-force",
    "chogath": "heartsteel",
    "corki": "trinity-force",
    "darius": "black-cleaver",
    "diana": "nashors-tooth",
    "dr-mundo": "heartsteel",
    "draven": "infinity-edge",
    "ekko": "hextech-rocketbelt",
    "evelynn": "hextech-rocketbelt",
    "ezreal": "trinity-force",
    "fiddlesticks": "liandrys-torment",
    "fiora": "trinity-force",
    "fizz": "lich-bane",
    "galio": "ludens-echo",
    "garen": "black-cleaver",
    "gnar": "trinity-force",
    "gragas": "riftmaker",
    "graves": "youmuus-ghostblade",
    "gwen": "nashors-tooth",
    "hecarim": "black-cleaver",
    "heimerdinger": "ludens-echo",
    "hwei": "ludens-echo",
    "irelia": "blade-of-the-ruined-king",
    "janna": "ardent-censer",
    "jarvan-iv": "black-cleaver",
    "jax": "trinity-force",
    "jayce": "eclipse",
    "jhin": "infinity-edge",
    "jinx": "kraken-slayer",
    "k-sante": "iceborn-gauntlet",
    "kaisa": "terminus",
    "kalista": "blade-of-the-ruined-king",
    "karma": "ardent-censer",
    "kassadin": "rod-of-ages",
    "katarina": "hextech-rocketbelt",
    "kayle": "nashors-tooth",
    "kayn": "black-cleaver",
    "kennen": "hextech-rocketbelt",
    "khazix": "youmuus-ghostblade",
    "kindred": "kraken-slayer",
    "kog-maw": "blade-of-the-ruined-king",
    "lee-sin": "black-cleaver",
    "leona": "locket-of-the-iron-solari",
    "lillia": "liandrys-torment",
    "lissandra": "ludens-echo",
    "lucian": "essence-reaver",
    "lulu": "ardent-censer",
    "lux": "ludens-echo",
    "malphite": "iceborn-gauntlet",
    "maokai": "sunfire-aegis",
    "master-yi": "blade-of-the-ruined-king",
    "mel": "ludens-echo",
    "milio": "staff-of-flowing-water",
    "miss-fortune": "kraken-slayer",
    "monkey-king": "trinity-force",
    "mordekaiser": "riftmaker",
    "morgana": "liandrys-torment",
    "nami": "staff-of-flowing-water",
    "nasus": "trinity-force",
    "nautilus": "locket-of-the-iron-solari",
    "nidalee": "lich-bane",
    "nilah": "immortal-shieldbow",
    "nocturne": "black-cleaver",
    "nunu": "sunfire-aegis",
    "olaf": "black-cleaver",
    "orianna": "ludens-echo",
    "ornn": "iceborn-gauntlet",
    "pantheon": "eclipse",
    "poppy": "iceborn-gauntlet",
    "pyke": "youmuus-ghostblade",
    "rakan": "locket-of-the-iron-solari",
    "rammus": "thornmail",
    "rek-sai": "black-cleaver",
    "rell": "locket-of-the-iron-solari",
    "renekton": "black-cleaver",
    "rengar": "youmuus-ghostblade",
    "riven": "black-cleaver",
    "rumble": "liandrys-torment",
    "ryze": "rod-of-ages",
    "samira": "immortal-shieldbow",
    "senna": "black-cleaver",
    "seraphine": "staff-of-flowing-water",
    "sett": "black-cleaver",
    "shen": "iceborn-gauntlet",
    "shyvana": "trinity-force",
    "singed": "rylais-crystal-scepter",
    "sion": "heartsteel",
    "sivir": "kraken-slayer",
    "skarner": "heartsteel",
    "smolder": "essence-reaver",
    "sona": "ardent-censer",
    "soraka": "staff-of-flowing-water",
    "swain": "liandrys-torment",
    "sylas": "riftmaker",
    "syndra": "ludens-echo",
    "taliyah": "liandrys-torment",
    "talon": "youmuus-ghostblade",
    "teemo": "nashors-tooth",
    "thresh": "locket-of-the-iron-solari",
    "tristana": "kraken-slayer",
    "tryndamere": "immortal-shieldbow",
    "twisted-fate": "lich-bane",
    "twitch": "blade-of-the-ruined-king",
    "urgot": "black-cleaver",
    "varus": "blade-of-the-ruined-king",
    "vayne": "blade-of-the-ruined-king",
    "veigar": "ludens-echo",
    "velkoz": "liandrys-torment",
    "vex": "ludens-echo",
    "vi": "trinity-force",
    "viego": "blade-of-the-ruined-king",
    "viktor": "ludens-echo",
    "vladimir": "riftmaker",
    "volibear": "iceborn-gauntlet",
    "warwick": "blade-of-the-ruined-king",
    "xayah": "kraken-slayer",
    "xin-zhao": "trinity-force",
    "yasuo": "immortal-shieldbow",
    "yone": "immortal-shieldbow",
    "yunara": "kraken-slayer",
    "yuumi": "ardent-censer",
    "zed": "youmuus-ghostblade",
    "zeri": "kraken-slayer",
    "ziggs": "ludens-echo",
    "zilean": "staff-of-flowing-water",
    "zoe": "ludens-echo",
    "zyra": "liandrys-torment",
}

AP_ITEMS = {
    "abyssal-mask", "archangels-staff", "ardent-censer", "banshees-veil",
    "blackfire-torch", "cosmic-drive", "cryptbloom", "dusk-and-dawn",
    "echoes-of-helia", "harmonic-echo", "horizon-focus", "imperial-mandate",
    "infinity-orb", "liandrys-torment", "lich-bane", "ludens-echo",
    "mikaels-blessing", "morellonomicon", "nashors-tooth", "oceanids-trident",
    "rabadons-deathcap", "redemption", "riftmaker", "rod-of-ages",
    "rylais-crystal-scepter", "shurelyas-battlesong", "staff-of-flowing-water",
    "stormsurge", "void-staff", "zhonyas-hourglass",
}

DAMAGE_OVERRIDES = {
    "akali": "AP", "aurora": "AP", "diana": "AP", "ekko": "AP",
    "evelynn": "AP", "fizz": "AP", "gwen": "AP", "kassadin": "AP",
    "katarina": "AP", "kayle": "Mixed", "mordekaiser": "AP", "rumble": "AP",
    "singed": "AP", "swain": "AP", "sylas": "AP", "teemo": "AP",
    "vladimir": "AP", "galio": "AP", "nunu": "AP",
}

RANGE_OVERRIDES = {
    "jayce": "ranged", "kayle": "ranged", "teemo": "ranged",
    "nidalee": "ranged", "lillia": "ranged", "gwen": "melee",
}

HEAVY_CC = {
    "alistar", "amumu", "annie", "ashe", "braum", "leona", "lulu",
    "malphite", "maokai", "morgana", "nautilus", "ornn", "rakan", "rell",
    "sion", "thresh", "vi", "zyra", "seraphine", "nami", "janna",
}

HEALERS = {
    "aatrox", "alistar", "bard", "braum", "dr-mundo", "gwen", "janna",
    "karma", "lulu", "milio", "nami", "nasus", "rakan", "renekton",
    "senna", "seraphine", "sett", "sona", "soraka", "sylas", "swain",
    "tryndamere", "vladimir", "warwick", "yuumi", "zilean",
}

ARCHETYPES: dict[str, dict[str, Any]] = {
    "bruiser": {
        "keystone": "conqueror",
        "secondary": ["brutal", "triumph", "legend-alacrity", "last-stand"],
        "core": ["black-cleaver", "deaths-dance", "steraks-gage"],
        "boots": "plated-steelcaps",
        "situational": ["thornmail", "spirit-visage", "guardian-angel"],
        "spells": ["flash", "teleport"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "melee",
    },
    "ad-caster": {
        "keystone": "conqueror",
        "secondary": ["brutal", "triumph", "legend-haste", "coup-de-grace"],
        "core": ["trinity-force", "black-cleaver", "deaths-dance"],
        "boots": "ionian-boots-of-lucidity",
        "situational": ["steraks-gage", "guardian-angel", "serpents-fang"],
        "spells": ["flash", "ignite"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "W", "E"],
        "range": "melee",
    },
    "ad-assassin": {
        "keystone": "electrocute",
        "secondary": ["sudden-impact", "eyeball-collector", "relentless-hunter", "brutal"],
        "core": ["youmuus-ghostblade", "duskblade-of-draktharr", "edge-of-night"],
        "boots": "ionian-boots-of-lucidity",
        "situational": ["serpents-fang", "deaths-dance", "guardian-angel"],
        "spells": ["flash", "ignite"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "melee",
    },
    "tank": {
        "keystone": "grasp-of-the-undying",
        "secondary": ["font-of-life", "second-wind", "overgrowth", "demolish"],
        "core": ["sunfire-aegis", "thornmail", "warmogs-armor"],
        "boots": "plated-steelcaps",
        "situational": ["randuins-omen", "force-of-nature", "kaenic-rookern"],
        "spells": ["flash", "teleport"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "melee",
    },
    "tank-jungle": {
        "keystone": "grasp-of-the-undying",
        "secondary": ["font-of-life", "second-wind", "overgrowth", "demolish"],
        "core": ["sunfire-aegis", "thornmail", "warmogs-armor"],
        "boots": "plated-steelcaps",
        "situational": ["randuins-omen", "force-of-nature", "kaenic-rookern"],
        "spells": ["flash", "smite"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "melee",
    },
    "ap-bruiser": {
        "keystone": "conqueror",
        "secondary": ["brutal", "triumph", "legend-alacrity", "last-stand"],
        "core": ["riftmaker", "liandrys-torment", "rabadons-deathcap"],
        "boots": "sorcerers-shoes",
        "situational": ["zhonyas-hourglass", "spirit-visage", "morellonomicon"],
        "spells": ["flash", "teleport"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "melee",
    },
    "ap-burst": {
        "keystone": "electrocute",
        "secondary": ["sudden-impact", "eyeball-collector", "relentless-hunter", "brutal"],
        "core": ["ludens-echo", "rabadons-deathcap", "infinity-orb"],
        "boots": "sorcerers-shoes",
        "situational": ["zhonyas-hourglass", "morellonomicon", "banshees-veil"],
        "spells": ["flash", "ignite"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "ranged",
    },
    "ap-control": {
        "keystone": "arcane-comet",
        "secondary": ["manaflow-band", "transcendence", "scorch", "gathering-storm"],
        "core": ["liandrys-torment", "rylais-crystal-scepter", "rabadons-deathcap"],
        "boots": "sorcerers-shoes",
        "situational": ["zhonyas-hourglass", "morellonomicon", "void-staff"],
        "spells": ["flash", "teleport"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "ranged",
    },
    "ap-assassin": {
        "keystone": "electrocute",
        "secondary": ["sudden-impact", "eyeball-collector", "relentless-hunter", "axiom-arcanist"],
        "core": ["hextech-rocketbelt", "rabadons-deathcap", "infinity-orb"],
        "boots": "sorcerers-shoes",
        "situational": ["zhonyas-hourglass", "banshees-veil", "morellonomicon"],
        "spells": ["flash", "ignite"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "melee",
    },
    "crit-marksman": {
        "keystone": "lethal-tempo",
        "secondary": ["brutal", "triumph", "legend-alacrity", "coup-de-grace"],
        "core": ["kraken-slayer", "infinity-edge", "lord-dominiks-regards"],
        "boots": "gluttonous-greaves",
        "situational": ["guardian-angel", "bloodthirster", "mortal-reminder"],
        "spells": ["flash", "barrier"],
        "first3": ["Q", "W", "E"],
        "max": ["Q", "W", "E"],
        "range": "ranged",
    },
    "on-hit-marksman": {
        "keystone": "lethal-tempo",
        "secondary": ["brutal", "triumph", "legend-alacrity", "last-stand"],
        "core": ["immortal-shieldbow", "blade-of-the-ruined-king", "terminus"],
        "boots": "gluttonous-greaves",
        "situational": ["wits-end", "deaths-dance", "guardian-angel"],
        "spells": ["flash", "heal"],
        "first3": ["Q", "W", "E"],
        "max": ["Q", "W", "E"],
        "range": "ranged",
    },
    "ad-jungle": {
        "keystone": "conqueror",
        "secondary": ["brutal", "triumph", "legend-alacrity", "last-stand"],
        "core": ["black-cleaver", "deaths-dance", "steraks-gage"],
        "boots": "plated-steelcaps",
        "situational": ["thornmail", "spirit-visage", "guardian-angel"],
        "spells": ["flash", "smite"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "melee",
    },
    "ap-jungle": {
        "keystone": "conqueror",
        "secondary": ["brutal", "triumph", "legend-alacrity", "last-stand"],
        "core": ["riftmaker", "liandrys-torment", "rabadons-deathcap"],
        "boots": "sorcerers-shoes",
        "situational": ["zhonyas-hourglass", "spirit-visage", "morellonomicon"],
        "spells": ["flash", "smite"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "melee",
    },
    "marksman-jungle": {
        "keystone": "lethal-tempo",
        "secondary": ["brutal", "triumph", "legend-alacrity", "coup-de-grace"],
        "core": ["kraken-slayer", "infinity-edge", "lord-dominiks-regards"],
        "boots": "gluttonous-greaves",
        "situational": ["guardian-angel", "bloodthirster", "mortal-reminder"],
        "spells": ["flash", "smite"],
        "first3": ["Q", "W", "E"],
        "max": ["Q", "W", "E"],
        "range": "ranged",
    },
    "enchanter-support": {
        "keystone": "aery",
        "secondary": ["manaflow-band", "transcendence", "revitalize", "font-of-life"],
        "core": ["ardent-censer", "staff-of-flowing-water", "mikaels-blessing"],
        "boots": "ionian-boots-of-lucidity",
        "situational": ["redemption", "harmonic-echo", "shurelyas-battlesong"],
        "spells": ["flash", "exhaust"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "ranged",
    },
    "tank-support": {
        "keystone": "guardian",
        "secondary": ["font-of-life", "bone-plating", "overgrowth", "demolish"],
        "core": ["locket-of-the-iron-solari", "knights-vow", "thornmail"],
        "boots": "ionian-boots-of-lucidity",
        "situational": ["zekes-convergence", "redemption", "randuins-omen"],
        "spells": ["flash", "ignite"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "melee",
    },
    "mage-support": {
        "keystone": "arcane-comet",
        "secondary": ["manaflow-band", "transcendence", "scorch", "gathering-storm"],
        "core": ["ludens-echo", "horizon-focus", "rabadons-deathcap"],
        "boots": "sorcerers-shoes",
        "situational": ["zhonyas-hourglass", "morellonomicon", "void-staff"],
        "spells": ["flash", "ignite"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "ranged",
    },
    "senna-support": {
        "keystone": "fleet-footwork",
        "secondary": ["brutal", "triumph", "legend-alacrity", "coup-de-grace"],
        "core": ["black-cleaver", "youmuus-ghostblade", "edge-of-night"],
        "boots": "ionian-boots-of-lucidity",
        "situational": ["mortal-reminder", "guardian-angel", "serpents-fang"],
        "spells": ["flash", "exhaust"],
        "first3": ["Q", "W", "E"],
        "max": ["Q", "W", "E"],
        "range": "ranged",
    },
    "pyke-support": {
        "keystone": "electrocute",
        "secondary": ["sudden-impact", "eyeball-collector", "relentless-hunter", "brutal"],
        "core": ["youmuus-ghostblade", "duskblade-of-draktharr", "edge-of-night"],
        "boots": "ionian-boots-of-lucidity",
        "situational": ["serpents-fang", "deaths-dance", "guardian-angel"],
        "spells": ["flash", "ignite"],
        "first3": ["Q", "E", "W"],
        "max": ["Q", "E", "W"],
        "range": "melee",
    },
}


def load(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def dump(path: Path, payload: Any) -> str:
    return json.dumps(payload, indent=2, ensure_ascii=False, sort_keys=True) + "\n"


def archetype_for(champion: dict[str, Any], role: str) -> dict[str, Any]:
    classes = set(champion["classes"])
    damage = DAMAGE_OVERRIDES.get(champion["id"])
    if damage is None:
        signature = SIGNATURE_ITEMS[champion["id"]]
        damage = "AP" if signature in AP_ITEMS else "AD"

    if role == "support":
        if "assassin" in classes:
            return ARCHETYPES["pyke-support"]
        if "tank" in classes:
            return ARCHETYPES["tank-support"]
        if "marksman" in classes and "support" in classes:
            return ARCHETYPES["senna-support"]
        if "support" in classes:
            return ARCHETYPES["enchanter-support"]
        return ARCHETYPES["mage-support"]

    if role == "jungle":
        if "tank" in classes:
            return ARCHETYPES["tank-jungle"]
        if "marksman" in classes:
            return ARCHETYPES["marksman-jungle"]
        if "mage" in classes and "fighter" not in classes:
            return ARCHETYPES["ap-jungle"]
        return ARCHETYPES["ad-jungle"]

    if role == "dragon":
        if "marksman" in classes:
            if champion["id"] in {"kaisa", "kog-maw", "vayne", "varus", "kalista", "twitch"}:
                return ARCHETYPES["on-hit-marksman"]
            return ARCHETYPES["crit-marksman"]
        if "mage" in classes:
            return ARCHETYPES["ap-burst"]
        return ARCHETYPES["ad-assassin"]

    if role == "mid":
        if "assassin" in classes:
            return ARCHETYPES["ap-assassin"] if damage == "AP" else ARCHETYPES["ad-assassin"]
        if "mage" in classes:
            return ARCHETYPES["ap-burst"]
        if "marksman" in classes:
            return ARCHETYPES["crit-marksman"]
        return ARCHETYPES["ad-caster"]

    if "tank" in classes:
        return ARCHETYPES["tank"]
    if "mage" in classes and "fighter" not in classes:
        return ARCHETYPES["ap-bruiser"]
    if "assassin" in classes and "fighter" not in classes:
        return ARCHETYPES["ad-assassin"]
    if "marksman" in classes:
        return ARCHETYPES["crit-marksman"]
    return ARCHETYPES["bruiser"]


def build_for(champion: dict[str, Any], role: str) -> dict[str, Any]:
    signature = SIGNATURE_ITEMS[champion["id"]]
    archetype = archetype_for(champion, role)
    core: list[str] = []
    for item in [signature, *archetype["core"]]:
        if item not in core:
            core.append(item)
    core = core[:3]
    situational = [item for item in archetype["situational"] if item not in core][:3]
    return {
        "id": champion["id"],
        "role": role,
        "runes": {
            "keystone": archetype["keystone"],
            "secondary": list(archetype["secondary"]),
        },
        "spells": list(archetype["spells"]),
        "items": {
            "boots": archetype["boots"],
            "core": core,
            "enchant": "",
            "situational": situational,
        },
        "skillOrder": {
            "first3": list(archetype["first3"]),
            "max": list(archetype["max"]),
        },
        "source": "seed",
        "verified": False,
    }


def tags_for(champion: dict[str, Any], role: str) -> dict[str, Any]:
    champion_id = champion["id"]
    classes = set(champion["classes"])
    archetype = archetype_for(champion, role)
    damage = DAMAGE_OVERRIDES.get(champion_id)
    if damage is None:
        damage = "AP" if SIGNATURE_ITEMS[champion_id] in AP_ITEMS else "AD"
    if damage == "Mixed":
        damage = "AP"
    ranged = RANGE_OVERRIDES.get(champion_id, archetype["range"])
    tank = "tank" in classes
    fighter = "fighter" in classes
    support = "support" in classes
    assassin = "assassin" in classes
    marksman = "marksman" in classes
    mage = "mage" in classes
    return {
        "damage": damage,
        "range": ranged,
        "cc": 3 if champion_id in HEAVY_CC else (2 if tank or support else 1),
        "frontline": 3 if tank else (2 if fighter else 1 if support else 0),
        "engage": 3 if champion_id in HEAVY_CC and tank else (2 if tank else 1 if support or fighter else 0),
        "peel": 2 if support else (1 if tank else 0),
        "waveclear": 3 if mage else (2 if marksman else 1),
        "mobility": 3 if assassin else (2 if marksman else 1 if fighter else 0),
        "scaling": "late" if marksman or mage else "mid" if fighter or assassin else "early",
        "healing": 2 if champion_id in HEALERS else (1 if fighter or support else 0),
        "tankiness": 3 if tank else (2 if fighter else 1 if support else 0),
    }


def matchup_for(champion: dict[str, Any], role: str, by_role: dict[str, list[dict[str, Any]]]) -> dict[str, Any]:
    candidate_ids = [c["id"] for c in by_role[role] if c["id"] != champion["id"]]
    classes = set(champion["classes"])

    def score(other_id: str) -> tuple[int, str]:
        other = next(c for c in by_role[role] if c["id"] == other_id)
        other_classes = set(other["classes"])
        value = 0
        for mine in classes:
            for theirs in other_classes:
                if (mine, theirs) in {
                    ("assassin", "mage"), ("assassin", "marksman"), ("assassin", "support"),
                    ("fighter", "assassin"), ("fighter", "tank"), ("tank", "assassin"),
                    ("tank", "fighter"), ("mage", "tank"), ("mage", "fighter"),
                    ("marksman", "tank"), ("marksman", "fighter"), ("support", "assassin"),
                }:
                    value += 1
                if (theirs, mine) in {
                    ("assassin", "mage"), ("assassin", "marksman"), ("assassin", "support"),
                    ("fighter", "assassin"), ("fighter", "tank"), ("tank", "assassin"),
                    ("tank", "fighter"), ("mage", "tank"), ("mage", "fighter"),
                    ("marksman", "tank"), ("marksman", "fighter"), ("support", "assassin"),
                }:
                    value -= 1
        return (-value, other_id)

    ordered = sorted(candidate_ids, key=score)
    chosen = ordered[:3]
    for other_id in reversed(ordered):
        if len(chosen) >= 5:
            break
        if other_id not in chosen:
            chosen.append(other_id)
    vs = []
    for index, other_id in enumerate(chosen):
        raw = score(other_id)[0] * -1
        rating = 2 if raw >= 2 and index < 3 else 1 if index < 3 else -2 if raw <= -2 else -1
        vs.append({"id": other_id, "rating": rating})
    vs.sort(key=lambda entry: (-entry["rating"], entry["id"]))
    return {
        "id": champion["id"],
        "role": role,
        "synergy": [],
        "source": "seed",
        "verified": False,
        "vs": vs,
    }


def tier_lists(champions: list[dict[str, Any]]) -> dict[str, Any]:
    overrides = {
        "baron": {
            "S+": ["garen", "irelia"],
            "S": ["darius", "fiora", "camille", "aatrox"],
            "A": ["jax", "sett", "riven", "renekton", "yone", "urgot", "k-sante"],
            "C": ["singed", "teemo"],
        },
        "jungle": {
            "S+": ["lee-sin", "vi"],
            "S": ["hecarim", "kayn", "diana"],
            "A": ["amumu", "jarvan-iv", "viego", "xin-zhao", "lillia"],
            "C": ["nunu", "rammus"],
        },
        "mid": {
            "S+": ["ahri", "yasuo"],
            "S": ["syndra", "zoe", "orianna", "vex"],
            "A": ["lux", "akali", "katarina", "diana", "yone", "aurora"],
            "C": ["teemo", "kayle"],
        },
        "dragon": {
            "S+": ["jinx", "kaisa"],
            "S": ["caitlyn", "ezreal", "xayah", "vayne"],
            "A": ["ashe", "jhin", "miss-fortune", "lucian", "zeri"],
            "C": ["smolder", "twitch"],
        },
        "support": {
            "S+": ["thresh", "lulu"],
            "S": ["nautilus", "leona", "milio", "janna"],
            "A": ["karma", "nami", "rakan", "braum", "senna"],
            "C": ["pyke", "zilean"],
        },
    }
    by_id = {c["id"]: c for c in champions}
    tiers = []
    for role in ROLE_ORDER:
        eligible = sorted(
            c["id"] for c in champions if role in c["roles"]
        )
        assigned: dict[str, list[str]] = {key: [] for key in TIER_KEYS}
        placed: set[str] = set()
        for tier, ids in overrides.get(role, {}).items():
            for champion_id in ids:
                if champion_id in by_id and role in by_id[champion_id]["roles"] and champion_id not in placed:
                    assigned[tier].append(champion_id)
                    placed.add(champion_id)
        for champion_id in eligible:
            if champion_id not in placed:
                assigned["B"].append(champion_id)
        tiers.append({
            "patch": "7.3g",
            "role": role,
            "source": "seed",
            "tiers": assigned,
            "verified": False,
        })
    return {"tiers": tiers}


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, default=SEED)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()

    champions = load(CHAMPIONS)["champions"]
    by_id = {c["id"]: c for c in champions}
    missing = sorted(set(by_id) - set(SIGNATURE_ITEMS))
    if missing:
        print(f"missing signature item for: {', '.join(missing)}", file=sys.stderr)
        return 2

    current_builds = load(SEED / "builds.json")["builds"]
    current_matchups = load(SEED / "matchups.json")["matchups"]
    current_tags = load(SEED / "champion_tags.json").get("tags", {})

    builds_by_key = {(b["id"], b["role"]): b for b in current_builds}
    matchups_by_key = {(m["id"], m["role"]): m for m in current_matchups}
    by_role = {role: [c for c in champions if role in c["roles"]] for role in ROLE_ORDER}

    builds = []
    matchups = []
    tags: dict[str, Any] = {}
    for champion in champions:
        for role in [r for r in ROLE_ORDER if r in champion["roles"]]:
            key = (champion["id"], role)
            builds.append(builds_by_key.get(key) or build_for(champion, role))
            matchups.append(matchups_by_key.get(key) or matchup_for(champion, role, by_role))
        tags[champion["id"]] = current_tags.get(champion["id"]) or tags_for(champion, champion["roles"][0])

    builds.sort(key=lambda b: (b["id"], ROLE_ORDER.index(b["role"])))
    matchups.sort(key=lambda m: (m["id"], ROLE_ORDER.index(m["role"])))

    outputs = {
        "builds.json": {"builds": builds},
        "matchups.json": {"matchups": matchups},
        "champion_tags.json": {"tags": tags},
        "tiers.json": tier_lists(champions),
    }

    failed = False
    for filename, payload in outputs.items():
        target = args.output / filename
        text = dump(target, payload)
        if args.check:
            current = target.read_text(encoding="utf-8")
            if current != text:
                print(f"out of date: {target}", file=sys.stderr)
                failed = True
            continue
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(text, encoding="utf-8")
        print(f"wrote {target} ({len(text)} bytes)")

    if args.check and failed:
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
