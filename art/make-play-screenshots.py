#!/usr/bin/env python3
"""Compose the Play phone screenshots, one set per listing language (`COPY`).

Each shot is a raw capture from `play-screenshots/raw/<n>_<slug>-<tag>.png` set on the feature
graphic's ground under its caption. The capture is fitted whole and never cropped, so every map keeps
its OpenStreetMap credit in frame. The set, and how the raw captures are made, is docs/phase-n.md § 1.

    python3 art/make-play-screenshots.py
"""

import importlib.util
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ART = Path(__file__).parent
_spec = importlib.util.spec_from_file_location("feature_graphic", ART / "make-feature-graphic.py")
feature = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(feature)

OUT = ART / "play-screenshots"
RAW = OUT / "raw"

# Polish is translated from the English, per docs/translator-brief.md, in the app's own terms.
COPY = {
    "en": {
        "trails": "Every trail in its signpost colour. Offline.",
        "route": "Plan a route, with times to each point",
        "cycling": "Cycling: signed bike and MTB routes",
        "following": "The next junction, on screen and by voice",
        "hike": "Record hikes and rides, with photos",
        "safety": "Mountain rescue numbers at hand",
    },
    "pl": {
        "trails": "Każdy szlak w kolorze ze znaków. Bez internetu.",
        "route": "Zaplanuj trasę z czasem do każdego punktu",
        "cycling": "Rowerem: znakowane szlaki rowerowe i MTB",
        "following": "Następne skrzyżowanie, na ekranie i głosem",
        "hike": "Nagrywaj wycieczki piesze i rowerowe, ze zdjęciami",
        "safety": "Numery ratunkowe w górach pod ręką",
    },
}
ORDER = ("trails", "route", "cycling", "following", "hike", "safety")

W, H = 1242, 2208
S = 3
MARGIN = 72
CAPTION_BAND = round(H * 0.16)
CAPTION_MAX, CAPTION_MIN = 78, 56
LINE_GAP = 1.18
BOTTOM = 64
RADIUS = 44
HAIRLINE = feature._mix(feature.INK, feature.GROUND, 0.55)


def wrap(text, font, width, draw):
    words, lines = text.split(), [""]
    for word in words:
        trial = f"{lines[-1]} {word}".strip()
        if draw.textlength(trial, font=font) <= width or not lines[-1]:
            lines[-1] = trial
        else:
            lines.append(word)
    return lines


def caption_layout(text, draw):
    """The largest size, CAPTION_MAX down to CAPTION_MIN, that sets the caption in two lines or fewer."""
    for size in range(CAPTION_MAX, CAPTION_MIN - 1, -2):
        font = ImageFont.truetype(str(feature.FONT_BOLD), size * S)
        lines = wrap(text, font, (W - 2 * MARGIN) * S, draw)
        if len(lines) <= 2:
            return font, size, lines
    return font, size, lines


def rounded(capture, radius):
    """The capture with its corners cut round, on a mask drawn at S and resized down for a soft edge."""
    mask = Image.new("L", (capture.width * S, capture.height * S), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, mask.width - 1, mask.height - 1), radius * S, fill=255)
    return mask.resize(capture.size, Image.LANCZOS)


def render(tag, n, slug, text):
    raw = RAW / f"{n}_{slug}-{tag}.png"
    out = OUT / f"{n}_{slug}-{tag}.png"
    canvas = feature.ground((W, H)).convert("RGB")

    big = Image.new("RGBA", (W * S, CAPTION_BAND * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(big)
    font, size, lines = caption_layout(text, d)
    line_h = size * LINE_GAP * S
    top = (CAPTION_BAND * S - line_h * len(lines)) / 2 + line_h / 2 + MARGIN * S * 0.25
    for i, line in enumerate(lines):
        d.text((W * S / 2, top + i * line_h), line, font=font, fill=feature.INK, anchor="mm")
    caption = big.resize((W, CAPTION_BAND), Image.LANCZOS)
    canvas.paste(caption, (0, 0), caption)

    capture = Image.open(raw).convert("RGB")
    room_w, room_h = W - 2 * MARGIN, H - CAPTION_BAND - BOTTOM
    k = min(room_w / capture.width, room_h / capture.height)
    fitted = capture.resize((round(capture.width * k), round(capture.height * k)), Image.LANCZOS)
    x, y = (W - fitted.width) // 2, CAPTION_BAND + (room_h - fitted.height) // 2

    outline = Image.new("RGBA", (fitted.width * S + 4 * S, fitted.height * S + 4 * S), (0, 0, 0, 0))
    ImageDraw.Draw(outline).rounded_rectangle(
        (0, 0, outline.width - 1, outline.height - 1), (RADIUS + 2) * S, fill=HAIRLINE + (255,)
    )
    outline = outline.resize((fitted.width + 4, fitted.height + 4), Image.LANCZOS)
    canvas.paste(outline, (x - 2, y - 2), outline)
    canvas.paste(fitted, (x, y), rounded(fitted, RADIUS))

    canvas.save(out, "PNG", optimize=True)

    widest = max(d.textlength(line, font=font) for line in lines) / S
    problems = []
    if len(lines) > 2:
        problems.append(f"{len(lines)} caption lines")
    if widest > W - 2 * MARGIN:
        problems.append("caption wider than the margins")
    print(f"{out.name}: {size}px caption, {len(lines)} line(s), capture {fitted.width}x{fitted.height} "
          f"at {k:.3f}, {Image.open(out).mode} {out.stat().st_size // 1024} KiB"
          + (f" — {', '.join(problems)}" if problems else ""))
    return 1 if problems else 0


def main():
    failed = 0
    for tag, captions in COPY.items():
        for n, slug in enumerate(ORDER, 1):
            raw = RAW / f"{n}_{slug}-{tag}.png"
            if not raw.exists():
                print(f"missing {raw.relative_to(ART)}", file=sys.stderr)
                failed = 1
                continue
            failed |= render(tag, n, slug, captions[slug])
    return failed


if __name__ == "__main__":
    sys.exit(main())
