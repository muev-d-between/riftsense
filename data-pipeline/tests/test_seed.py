"""Seed coverage and committed-snapshot tests."""

from __future__ import annotations

import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

from riftsense_pipeline.build import BuildError, _validate_coverage, build_snapshot
from riftsense_pipeline.validate import validate_dir

PIPELINE_ROOT = Path(__file__).resolve().parents[1]
REPO_ROOT = PIPELINE_ROOT.parent
SEED_DIR = PIPELINE_ROOT / "seed"
FIXTURES = Path(__file__).resolve().parent / "fixtures"
DIST = PIPELINE_ROOT / "dist" / "v1" / "7.3g"
ASSETS = REPO_ROOT / "android" / "app" / "src" / "main" / "assets" / "rift-data"
PATCH = "7.3g"
GENERATED_AT = "2026-12-04T17:30:00Z"

ROLE_ORDER = ("baron", "jungle", "mid", "dragon", "support")


def load_json(path: Path) -> dict:
    return json.loads(path.read_text(encoding="utf-8"))


class SeedSnapshotTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.temporary = tempfile.TemporaryDirectory()
        cls.fresh_root = Path(cls.temporary.name) / "dist"
        cls.result = build_snapshot(
            load_json(FIXTURES / "wildrift_champions.json"),
            load_json(FIXTURES / "ddragon_ar_champions.json"),
            SEED_DIR,
            cls.fresh_root,
            patch=PATCH,
            generated_at=GENERATED_AT,
        )
        cls.patch_dir = cls.result.patch_dir
        cls.champions = load_json(cls.patch_dir / "champions.json")["champions"]
        cls.items = load_json(cls.patch_dir / "items.json")["items"]
        cls.runes = load_json(cls.patch_dir / "runes.json")["runes"]
        cls.spells = load_json(cls.patch_dir / "spells.json")["spells"]
        cls.all_build_pairs = {
            (champion["id"], role)
            for champion in cls.champions
            for role in champion["roles"]
        }

    @classmethod
    def tearDownClass(cls) -> None:
        cls.temporary.cleanup()

    def test_snapshot_validates(self) -> None:
        self.assertEqual(validate_dir(self.patch_dir), [])

    def test_has_exactly_143_wild_rift_champions(self) -> None:
        self.assertEqual(len(self.champions), 143)
        ids = [champion["id"] for champion in self.champions]
        self.assertEqual(len(ids), len(set(ids)))
        self.assertIn("aurelion-sol", ids)
        self.assertIn("ahri", ids)

    def test_every_champion_has_required_search_and_arabic_fields(self) -> None:
        for champion in self.champions:
            with self.subTest(champion=champion["id"]):
                self.assertRegex(champion["id"], r"^[a-z0-9]+(?:-[a-z0-9]+)*$")
                self.assertTrue(champion["name"].strip())
                self.assertTrue(champion["arabicName"].strip())
                self.assertTrue(
                    any("\u0600" <= character <= "\u06ff" for character in champion["arabicName"])
                )
                self.assertTrue(champion["aliases"])
                self.assertIn(champion["id"], champion["aliases"])
                self.assertTrue(champion["roles"])
                self.assertTrue(champion["classes"])
                self.assertEqual(champion["image"], f"champions/{champion['id']}.webp")
                self.assertFalse(champion["verified"])
                self.assertEqual(champion["source"], "seed")

    def test_seeded_builds_resolve_every_reference(self) -> None:
        item_ids = {item["id"] for item in self.items}
        rune_ids = {rune["id"] for rune in self.runes}
        spell_ids = {spell["id"] for spell in self.spells}
        champion_ids = {champion["id"] for champion in self.champions}
        build_files = sorted((self.patch_dir / "builds").glob("*.json"))
        self.assertEqual(len(build_files), len(self.all_build_pairs))

        seen: set[tuple[str, str]] = set()
        for path in build_files:
            build = load_json(path)
            with self.subTest(build=path.name):
                self.assertIn(build["id"], champion_ids)
                self.assertIn(build["role"], next(
                    champion["roles"] for champion in self.champions if champion["id"] == build["id"]
                ))
                self.assertFalse(build["verified"])
                self.assertEqual(build["source"], "seed")
                self.assertEqual(build["patch"], PATCH)
                seen.add((build["id"], build["role"]))

                self.assertIn(build["runes"]["keystone"], rune_ids)
                for rune_id in build["runes"]["secondary"]:
                    self.assertIn(rune_id, rune_ids)
                self.assertEqual(len(build["spells"]), 2)
                self.assertEqual(len(set(build["spells"])), 2)
                for spell_id in build["spells"]:
                    self.assertIn(spell_id, spell_ids)

                referenced = list(build["items"]["core"]) + list(build["items"]["situational"])
                if build["items"]["boots"]:
                    referenced.append(build["items"]["boots"])
                if build["items"]["enchant"]:
                    referenced.append(build["items"]["enchant"])
                self.assertTrue(build["items"]["core"])
                self.assertEqual(len(referenced), len(set(referenced)))
                for item_id in referenced:
                    self.assertIn(item_id, item_ids)
                self.assertEqual(build["skillOrder"]["first3"][0], "Q")
                self.assertEqual(len(build["skillOrder"]["first3"]), 3)

        self.assertEqual(seen, self.all_build_pairs)

    def test_matchups_have_at_least_five_entries_per_seeded_role(self) -> None:
        champion_ids = {champion["id"] for champion in self.champions}
        files = sorted((self.patch_dir / "matchups").rglob("*.json"))
        expected = {(role, champion_id) for champion_id, role in self.all_build_pairs}
        found = set()
        for path in files:
            matchup = load_json(path)
            role, champion_id = path.parent.name, path.name.removesuffix(".json")
            with self.subTest(matchup=f"{role}/{champion_id}"):
                self.assertEqual(matchup["id"], champion_id)
                self.assertEqual(matchup["role"], role)
                self.assertGreaterEqual(len(matchup["vs"]), 5)
                ratings = []
                for entry in matchup["vs"]:
                    self.assertIn(entry["id"], champion_ids)
                    self.assertNotEqual(entry["id"], champion_id)
                    self.assertGreaterEqual(entry["rating"], -2)
                    self.assertLessEqual(entry["rating"], 2)
                    ratings.append(entry["id"])
                self.assertEqual(len(ratings), len(set(ratings)))
                for entry in matchup["synergy"]:
                    self.assertIn(entry["id"], champion_ids)
                    self.assertNotEqual(entry["id"], champion_id)
            found.add((role, champion_id))
        self.assertEqual(found, expected)

    def test_tiers_cover_every_champion_role_exactly_once(self) -> None:
        for role in ROLE_ORDER:
            tier = load_json(self.patch_dir / "tiers" / f"{role}.json")
            expected = {
                champion["id"] for champion in self.champions if role in champion["roles"]
            }
            with self.subTest(role=role):
                self.assertEqual(tier["role"], role)
                self.assertEqual(set(tier["tiers"]), {"S+", "S", "A", "B", "C", "D"})
                listed = [champion for champions in tier["tiers"].values() for champion in champions]
                self.assertEqual(len(listed), len(set(listed)))
                self.assertEqual(set(listed), expected)

    def test_every_champion_has_complete_tags(self) -> None:
        required = {
            "damage", "cc", "frontline", "engage", "peel", "waveclear",
            "mobility", "range", "scaling", "healing", "tankiness",
        }
        for champion in self.champions:
            with self.subTest(champion=champion["id"]):
                self.assertEqual(set(champion["tags"]), required)
                self.assertIn(champion["tags"]["damage"], {"AD", "AP"})
                self.assertIn(champion["tags"]["range"], {"melee", "ranged"})
                self.assertIn(champion["tags"]["scaling"], {"early", "mid", "late"})
                for key in required - {"damage", "range", "scaling"}:
                    self.assertIsInstance(champion["tags"][key], int)
                    self.assertGreaterEqual(champion["tags"][key], 0)
                    self.assertLessEqual(champion["tags"][key], 3)

    def test_all_seed_records_are_unverified(self) -> None:
        snapshot_records = (
            self.champions
            + self.items
            + self.runes
            + self.spells
            + [load_json(path) for path in sorted((self.patch_dir / "builds").glob("*.json"))]
        )
        for record in snapshot_records:
            self.assertFalse(record["verified"], record.get("id", record.get("role")))
            self.assertEqual(record["source"], "seed", record.get("id", record.get("role")))
        for filename, key in (("matchups.json", "matchups"), ("tiers.json", "tiers")):
            for record in load_json(SEED_DIR / filename)[key]:
                self.assertFalse(record["verified"], filename)
                self.assertEqual(record["source"], "seed", filename)

    def test_committed_dist_snapshot_is_current_and_small(self) -> None:
        self.assertTrue(DIST.is_dir(), f"missing {DIST}")
        self.assertEqual(validate_dir(DIST, require_images=True), [])
        committed = load_json(DIST / "champions.json")["champions"]
        self.assertEqual(len(committed), 143)
        self.assertEqual(143, len(list((DIST / "champions").glob("*.webp"))))
        committed_manifest = load_json(DIST / "manifest.json")
        fresh_manifest = load_json(self.patch_dir / "manifest.json")
        committed_json = {
            entry["path"]: entry
            for entry in committed_manifest["files"]
            if entry["path"].endswith(".json")
        }
        fresh_json = {
            entry["path"]: entry
            for entry in fresh_manifest["files"]
            if entry["path"].endswith(".json")
        }
        self.assertEqual(fresh_json, committed_json)
        for relative in sorted(committed_json):
            self.assertEqual(
                (DIST / relative).read_bytes(),
                (self.patch_dir / relative).read_bytes(),
                relative,
            )
        total = sum(path.stat().st_size for path in DIST.rglob("*") if path.is_file())
        self.assertLess(total, 4 * 1024 * 1024)

    def test_latest_manifest_points_to_current_snapshot(self) -> None:
        latest = DIST.parent / "latest" / "manifest.json"
        self.assertTrue(latest.is_file(), f"missing {latest}")
        self.assertEqual(latest.read_bytes(), (DIST / "manifest.json").read_bytes())

    def test_seed_generator_matches_committed_files(self) -> None:
        result = subprocess.run(
            [sys.executable, str(PIPELINE_ROOT / "tools" / "generate_seed.py"), "--check"],
            capture_output=True,
            text=True,
            check=False,
        )
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(result.stdout, "")

    def test_coverage_gate_rejects_missing_build(self) -> None:
        champion = {
            "id": "ahri",
            "roles": ["mid"],
            "tags": {"damage": "AP"},
        }
        files = {
            "matchups/mid/ahri.json": {"id": "ahri", "role": "mid", "vs": []},
            "tiers/mid.json": {"role": "mid", "tiers": {"B": ["ahri"]}},
        }
        with self.assertRaisesRegex(BuildError, "ahri/mid: missing build"):
            _validate_coverage([champion], files)

    def test_coverage_gate_rejects_missing_tags(self) -> None:
        champion = {"id": "ahri", "roles": ["mid"], "tags": None}
        files = {
            "builds/ahri.json": {"id": "ahri", "role": "mid"},
            "matchups/mid/ahri.json": {"id": "ahri", "role": "mid", "vs": []},
            "tiers/mid.json": {"role": "mid", "tiers": {"B": ["ahri"]}},
        }
        with self.assertRaisesRegex(BuildError, "ahri: missing champion tags"):
            _validate_coverage([champion], files)

    def test_android_asset_snapshot_matches_dist(self) -> None:
        self.assertTrue(ASSETS.is_dir(), f"missing {ASSETS}")
        for path in sorted(DIST.rglob("*")):
            if path.is_file():
                relative = path.relative_to(DIST)
                self.assertEqual((ASSETS / relative).read_bytes(), path.read_bytes(), str(relative))


if __name__ == "__main__":
    unittest.main()
