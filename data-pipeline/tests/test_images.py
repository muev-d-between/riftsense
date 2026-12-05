from __future__ import annotations

import io
import json
import tempfile
import unittest
from pathlib import Path

from PIL import Image

from riftsense_pipeline.build import build_snapshot
from riftsense_pipeline.images import (
    ImageError,
    champion_icon_urls,
    write_champion_icons,
)
from riftsense_pipeline.validate import validate_dir

PIPELINE_ROOT = Path(__file__).resolve().parents[1]
SEED_DIR = PIPELINE_ROOT / "seed"
FIXTURES = Path(__file__).resolve().parent / "fixtures"


def png_bytes(size: int = 128) -> bytes:
    image = Image.new("RGB", (size, size), (40, 120, 180))
    output = io.BytesIO()
    image.save(output, format="PNG")
    return output.getvalue()


HERO_LIST = {
    "heroList": {
        "10038": {
            "heroId": "10038",
            "avatar": "https://example.test/H_S_10038.png",
        },
    },
}


class ChampionImagesTest(unittest.TestCase):
    def test_maps_hero_ids_to_avatar_urls(self) -> None:
        urls = champion_icon_urls(HERO_LIST)
        self.assertEqual(
            "https://example.test/H_S_10038.png",
            urls[10038],
        )

    def test_writes_square_webp_for_each_wild_rift_champion(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            target = Path(temporary)
            written = write_champion_icons(
                [{"id": "Ahri", "hero_id": 10038, "is_wr": True}],
                HERO_LIST,
                target,
                fetch=lambda _: png_bytes(),
            )
            self.assertEqual({"ahri": "champions/ahri.webp"}, written)
            path = target / "champions" / "ahri.webp"
            self.assertTrue(path.is_file())
            with Image.open(path) as image:
                self.assertEqual((128, 128), image.size)
                self.assertEqual("WEBP", image.format)

    def test_missing_icon_is_an_error_in_strict_mode(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            with self.assertRaises(ImageError):
                write_champion_icons(
                    [{"id": "Ahri", "hero_id": 99999, "is_wr": True}],
                    HERO_LIST,
                    Path(temporary),
                    fetch=lambda _: png_bytes(),
                )

    def test_missing_icon_is_skipped_when_not_strict(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            written = write_champion_icons(
                [{"id": "Ahri", "hero_id": 99999, "is_wr": True}],
                HERO_LIST,
                Path(temporary),
                fetch=lambda _: png_bytes(),
                strict=False,
            )
            self.assertEqual({}, written)

    def test_built_snapshot_contains_every_icon_and_validates(self) -> None:
        source = json.loads(
            (FIXTURES / "wildrift_champions.json").read_text(encoding="utf-8"),
        )
        hero_list = {
            "heroList": {
                str(champion["hero_id"]): {
                    "heroId": str(champion["hero_id"]),
                    "avatar": f"https://example.test/{champion['hero_id']}.png",
                }
                for champion in source
                if champion.get("is_wr")
            },
        }
        with tempfile.TemporaryDirectory() as temporary:
            result = build_snapshot(
                source,
                json.loads(
                    (FIXTURES / "ddragon_ar_champions.json").read_text(encoding="utf-8"),
                ),
                SEED_DIR,
                Path(temporary) / "dist",
                patch="7.3g",
                generated_at="2026-12-05T00:00:00Z",
                hero_list=hero_list,
                image_fetcher=lambda _: png_bytes(),
            )
            images = sorted((result.patch_dir / "champions").glob("*.webp"))
            self.assertEqual(143, len(images))
            self.assertEqual([], validate_dir(result.patch_dir, require_images=True))
            manifest = json.loads(
                (result.patch_dir / "manifest.json").read_text(encoding="utf-8"),
            )
            paths = {entry["path"] for entry in manifest["files"]}
            self.assertIn("champions/ahri.webp", paths)
            self.assertIn("champions/aatrox.webp", paths)

    def test_non_wild_rift_rows_are_ignored(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            written = write_champion_icons(
                [{"id": "Ahri", "hero_id": 10038, "is_wr": False}],
                HERO_LIST,
                Path(temporary),
                fetch=lambda _: png_bytes(),
            )
            self.assertEqual({}, written)
