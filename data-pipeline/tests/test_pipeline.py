"""Pipeline behaviour tests: assemble, validate, hash, and publish atomically."""

from __future__ import annotations

import copy
import hashlib
import json
import tempfile
import unittest
from pathlib import Path

from riftsense_pipeline.build import (
    BuildError,
    build_snapshot,
    write_manifest,
)
from riftsense_pipeline.validate import validate_dir

PATCH = "7.3g"
GENERATED_AT = "2026-12-04T00:00:00Z"


def source_champion(champion_id: str, *, name: str | None = None, is_wr: bool = True) -> dict:
    return {
        "id": champion_id,
        "key": abs(hash(champion_id)) % 100000,
        "name": name or champion_id,
        "title": "",
        "roles": ["mage"],
        "lanes": ["mid"],
        "hero_id": 10000,
        "is_wr": is_wr,
        "damage": 3,
        "survive": 1,
        "utility": 1,
        "difficult": 1,
    }


def arabic_data(*champion_ids: str) -> dict:
    return {
        "version": "16.23.1",
        "data": {
            champion_id: {
                "id": champion_id,
                "name": f"عربي {champion_id}",
                "title": "",
            }
            for champion_id in champion_ids
        },
    }


def default_source() -> list[dict]:
    return [
        source_champion("Ahri"),
        source_champion("Yasuo"),
        source_champion("Zed"),
        source_champion("Lux"),
        source_champion("Jinx"),
        source_champion("Thresh"),
    ]


def minimal_seed(seed_dir: Path, *, item_id: str = "ludens-echo", rune_id: str = "electrocute") -> None:
    seed_dir.mkdir(parents=True, exist_ok=True)
    files = {
        "items.json": {
            "patch": PATCH,
            "items": [
                {
                    "id": item_id,
                    "name": {"en": "Luden's Echo", "ar": "صدى لودن"},
                    "verified": False,
                    "source": "seed",
                },
                {
                    "id": "sorcerers-shoes",
                    "name": {"en": "Sorcerer's Shoes", "ar": "حذاء المشعوذ"},
                    "verified": False,
                    "source": "seed",
                },
            ],
        },
        "runes.json": {
            "patch": PATCH,
            "runes": [
                {
                    "id": rune_id,
                    "name": {"en": "Electrocute", "ar": "الصعقة الكهربائية"},
                    "type": "keystone",
                    "path": "Domination",
                    "verified": False,
                    "source": "seed",
                },
                {
                    "id": "brutal",
                    "name": {"en": "Brutal", "ar": "وحشي"},
                    "type": "minor",
                    "path": "Precision",
                    "verified": False,
                    "source": "seed",
                },
            ],
        },
        "spells.json": {
            "patch": PATCH,
            "spells": [
                {
                    "id": "flash",
                    "name": {"en": "Flash", "ar": "الانتقال الخاطف"},
                    "verified": False,
                    "source": "seed",
                },
                {
                    "id": "ignite",
                    "name": {"en": "Ignite", "ar": "الإشعال"},
                    "verified": False,
                    "source": "seed",
                },
            ],
        },
        "champion_tags.json": {"tags": {}},
        "champion_roles.json": {"roles": {}},
        "ar_names.json": {"names": {}},
        "builds.json": {
            "builds": [
                {
                    "id": "ahri",
                    "role": "mid",
                    "runes": {"keystone": rune_id, "secondary": ["brutal"]},
                    "spells": ["flash", "ignite"],
                    "items": {
                        "core": [item_id],
                        "boots": "sorcerers-shoes",
                        "enchant": "",
                        "situational": [],
                    },
                    "skillOrder": {"first3": ["Q", "E", "W"], "max": ["Q", "W", "E"]},
                    "verified": False,
                    "source": "seed",
                }
            ]
        },
        "matchups.json": {
            "matchups": [
                {
                    "id": "ahri",
                    "role": "mid",
                    "vs": [
                        {"id": opponent, "rating": rating, "note": {"en": "test", "ar": "اختبار"}}
                        for opponent, rating in (
                            ("yasuo", -2),
                            ("zed", -1),
                            ("lux", 0),
                            ("jinx", 1),
                            ("thresh", 2),
                        )
                    ],
                    "synergy": [],
                    "verified": False,
                    "source": "seed",
                }
            ]
        },
        "tiers.json": {
            "tiers": [
                {
                    "role": "mid",
                    "tiers": {"S+": ["ahri"], "S": [], "A": [], "B": [], "C": [], "D": []},
                    "verified": False,
                    "source": "seed",
                }
            ]
        },
        "engine_config.json": {
            "version": 1,
            "weights": {"meta": 1.0, "lane": 2.0, "team": 1.0, "synergy": 0.7, "comp": 1.0, "pool": 1.0},
            "smoothing": {"basePrior": 0.5, "baseK": 500.0, "matchupK": 200.0},
            "curated": {
                "matchupDeltaPerRating": 0.02,
                "tierValues": {"S+": 0.05, "S": 0.03, "A": 0.015, "B": 0.0, "C": -0.015, "D": -0.03},
                "numericWeight": 0.4,
            },
            "score": {"scale": 40.0, "top": 5},
            "composition": {
                "frontlineLackBelow": 2.0,
                "oneSidedShare": 0.8,
                "lowCcBelow": 3.0,
                "frontlineFix": 0.4,
                "damageFix": 0.3,
                "engageFix": 0.2,
                "ccFix": 0.1,
                "worsenPenalty": 0.3,
            },
            "estimate": {
                "scale": 8.0,
                "clampLow": 0.35,
                "clampHigh": 0.65,
                "compWeight": 0.5,
                "compScale": 0.03,
            },
            "tier": {"percentiles": {"S+": 0.05, "S": 0.10, "A": 0.20, "B": 0.30, "C": 0.20}},
        },
        "build_rules.json": {"version": 1, "rules": []},
    }
    for filename, payload in files.items():
        (seed_dir / filename).write_text(
            json.dumps(payload, ensure_ascii=False, indent=2, sort_keys=True) + "\n",
            encoding="utf-8",
        )


def mutate_build(seed_dir: Path, field: str, value) -> None:
    path = seed_dir / "builds.json"
    document = json.loads(path.read_text(encoding="utf-8"))
    build = document["builds"][0]
    if field == "core":
        build["items"]["core"] = value
    elif field == "keystone":
        build["runes"]["keystone"] = value
    else:
        raise AssertionError(f"unknown mutation {field}")
    path.write_text(
        json.dumps(document, ensure_ascii=False, indent=2, sort_keys=True) + "\n",
        encoding="utf-8",
    )


class PipelineTest(unittest.TestCase):
    def setUp(self) -> None:
        self.temporary = tempfile.TemporaryDirectory()
        self.root = Path(self.temporary.name)
        self.seed_dir = self.root / "seed"
        self.output = self.root / "dist"
        minimal_seed(self.seed_dir)

    def tearDown(self) -> None:
        self.temporary.cleanup()

    def build(self, champions: list[dict], *, ar: dict | None = None, output: Path | None = None) -> Path:
        ids = [champion["id"] for champion in champions]
        result = build_snapshot(
            champions,
            ar if ar is not None else arabic_data(*ids),
            self.seed_dir,
            output or self.output,
            patch=PATCH,
            generated_at=GENERATED_AT,
            enforce_coverage=False,
        )
        return result.patch_dir

    def test_manifest_hashes_and_sizes_match_bytes(self) -> None:
        patch_dir = self.build(default_source())
        manifest = json.loads((patch_dir / "manifest.json").read_text(encoding="utf-8"))
        self.assertEqual(manifest["patch"], PATCH)
        self.assertEqual(manifest["generatedAt"], GENERATED_AT)
        self.assertTrue(manifest["files"])
        for entry in manifest["files"]:
            payload = (patch_dir / entry["path"]).read_bytes()
            self.assertEqual(entry["bytes"], len(payload), entry["path"])
            self.assertEqual(entry["sha256"], hashlib.sha256(payload).hexdigest(), entry["path"])

    def test_duplicate_champion_ids_fail(self) -> None:
        with self.assertRaisesRegex(BuildError, "duplicate champion"):
            self.build([source_champion("Ahri"), source_champion("Ahri")])
        self.assertFalse((self.output / "v1" / PATCH).exists())

    def test_unknown_item_reference_fails(self) -> None:
        mutate_build(self.seed_dir, "core", ["missing-item"])
        with self.assertRaisesRegex(BuildError, "unknown item"):
            self.build(default_source())

    def test_unknown_rune_reference_fails(self) -> None:
        mutate_build(self.seed_dir, "keystone", "missing-rune")
        with self.assertRaisesRegex(BuildError, "unknown rune"):
            self.build(default_source())

    def test_win_rate_outside_range_fails_validation(self) -> None:
        patch_dir = self.build(default_source())
        stats_dir = patch_dir / "stats"
        stats_dir.mkdir()
        (stats_dir / "mid.json").write_text(
            json.dumps(
                {
                    "patch": PATCH,
                    "role": "mid",
                    "champions": [
                        {"id": "ahri", "wr": 0.80, "pr": 0.10, "br": 0.05, "games": 1000}
                    ],
                },
                ensure_ascii=False,
                indent=2,
                sort_keys=True,
            )
            + "\n",
            encoding="utf-8",
        )
        write_manifest(patch_dir, PATCH, GENERATED_AT)
        errors = validate_dir(patch_dir)
        self.assertTrue(any("wr" in error and "0.30" in error for error in errors), errors)

    def test_champion_count_drop_over_five_percent_fails_and_keeps_previous(self) -> None:
        champions = [source_champion(f"Champion{index}") for index in range(20)]
        for filename, key in (
            ("builds.json", "builds"),
            ("matchups.json", "matchups"),
            ("tiers.json", "tiers"),
        ):
            (self.seed_dir / filename).write_text(
                json.dumps({key: []}, ensure_ascii=False) + "\n",
                encoding="utf-8",
            )
        patch_dir = self.build(champions)
        previous_manifest = (patch_dir / "manifest.json").read_bytes()
        with self.assertRaisesRegex(BuildError, "champion count"):
            self.build(champions[:18])
        self.assertEqual((patch_dir / "manifest.json").read_bytes(), previous_manifest)
        data = json.loads((patch_dir / "champions.json").read_text(encoding="utf-8"))
        self.assertEqual(len(data["champions"]), 20)

    def test_missing_arabic_name_fails(self) -> None:
        ar = arabic_data("Ahri")
        with self.assertRaisesRegex(BuildError, "Arabic"):
            self.build(default_source(), ar=ar)

    def test_failed_validation_does_not_replace_previous_snapshot(self) -> None:
        patch_dir = self.build(default_source())
        before = {path.name: path.read_bytes() for path in patch_dir.iterdir() if path.is_file()}
        mutate_build(self.seed_dir, "core", ["missing-item"])
        with self.assertRaises(BuildError):
            self.build(default_source())
        after = {path.name: path.read_bytes() for path in patch_dir.iterdir() if path.is_file()}
        self.assertEqual(before, after)

    def test_generated_at_is_deterministic(self) -> None:
        first = self.build(default_source(), output=self.root / "a")
        second = self.build(default_source(), output=self.root / "b")
        first_files = {
            path.relative_to(first).as_posix(): path.read_bytes()
            for path in first.rglob("*")
            if path.is_file()
        }
        second_files = {
            path.relative_to(second).as_posix(): path.read_bytes()
            for path in second.rglob("*")
            if path.is_file()
        }
        self.assertEqual(first_files, second_files)

    def test_invalid_seed_shape_fails_cleanly(self) -> None:
        broken = copy.deepcopy(json.loads((self.seed_dir / "builds.json").read_text(encoding="utf-8")))
        broken["builds"][0]["items"]["core"] = []
        (self.seed_dir / "builds.json").write_text(json.dumps(broken), encoding="utf-8")
        with self.assertRaisesRegex(BuildError, "core"):
            self.build(default_source())


if __name__ == "__main__":
    unittest.main()
