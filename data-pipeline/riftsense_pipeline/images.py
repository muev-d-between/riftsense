"""Download and normalise Wild Rift champion head icons."""

from __future__ import annotations

import io
import urllib.request
from pathlib import Path
from typing import Any, Callable, Iterable

from PIL import Image, ImageOps

from .champions import slugify

DEFAULT_HERO_LIST_URL = (
    "https://game.gtimg.cn/images/lgamem/act/lrlib/js/heroList/hero_list.js"
)
ICON_SIZE = 128
WEBP_QUALITY = 82


class ImageError(RuntimeError):
    """Raised when champion icons cannot be fetched or encoded."""


def champion_icon_urls(hero_list: dict[str, Any]) -> dict[int, str]:
    """Map numeric Wild Rift hero ids to their ``avatar`` URLs."""
    heroes = hero_list.get("heroList", hero_list)
    if not isinstance(heroes, dict):
        raise ImageError("hero list must contain a heroList object")
    urls: dict[int, str] = {}
    for key, raw in heroes.items():
        if not isinstance(raw, dict):
            continue
        hero_id = raw.get("heroId", key)
        avatar = raw.get("avatar")
        if not isinstance(avatar, str) or not avatar.startswith(("http://", "https://")):
            continue
        try:
            urls[int(hero_id)] = avatar
        except (TypeError, ValueError):
            continue
    if not urls:
        raise ImageError("hero list contains no avatar URLs")
    return urls


def fetch_bytes(url: str) -> bytes:
    request = urllib.request.Request(
        url,
        headers={"User-Agent": "RiftSense-Data-Pipeline/1.0 (+https://github.com/)"},
    )
    with urllib.request.urlopen(request, timeout=60) as response:
        return response.read()


def to_webp(payload: bytes, size: int = ICON_SIZE) -> bytes:
    try:
        with Image.open(io.BytesIO(payload)) as image:
            square = ImageOps.fit(
                image.convert("RGB"),
                (size, size),
                method=Image.Resampling.LANCZOS,
            )
            output = io.BytesIO()
            square.save(output, format="WEBP", quality=WEBP_QUALITY, method=6)
            return output.getvalue()
    except Exception as error:
        raise ImageError(f"cannot convert champion icon to WebP: {error}") from error


def write_champion_icons(
    source_champions: Iterable[dict[str, Any]],
    hero_list: dict[str, Any],
    target_dir: str | Path,
    *,
    fetch: Callable[[str], bytes] = fetch_bytes,
    size: int = ICON_SIZE,
    strict: bool = True,
) -> dict[str, str]:
    """Fetch and write ``champions/{slug}.webp`` for every Wild Rift champion."""
    urls = champion_icon_urls(hero_list)
    target = Path(target_dir) / "champions"
    written: dict[str, str] = {}
    missing: list[str] = []
    for source in source_champions:
        if not source.get("is_wr"):
            continue
        source_id = source.get("id")
        hero_id = source.get("hero_id")
        try:
            numeric_hero_id = int(hero_id)
        except (TypeError, ValueError):
            missing.append(str(source_id))
            continue
        url = urls.get(numeric_hero_id)
        if url is None:
            missing.append(str(source_id))
            continue
        slug = slugify(str(source_id))
        if not slug:
            missing.append(str(source_id))
            continue
        payload = fetch(url)
        webp = to_webp(payload, size)
        target.mkdir(parents=True, exist_ok=True)
        path = target / f"{slug}.webp"
        path.write_bytes(webp)
        written[slug] = f"champions/{slug}.webp"
    if strict and missing:
        preview = ", ".join(missing[:10])
        raise ImageError(f"missing champion icons for: {preview}")
    return written
