#!/usr/bin/env python3
"""Blackshield Clock — Play phone screenshots (1080x2400, 24-bit RGB PNG, no alpha).

The widget face is drawn with draw_face() from make_store_assets.py, which
reproduces BlackshieldWidget.drawFace() 1:1 with the bundled Pirata One font.
These are rendered previews of the widget, not device captures.

Outputs (store-assets/ and the fastlane phoneScreenshots folder):
  shot-1.png  wordmark + widget face
  shot-2.png  widget on a mock home screen (generic placeholder tiles, no third-party logos)
  shot-3.png  12-hour and 24-hour faces ("follows your system clock setting")
Run: python3 tools/make_play_screenshots.py
"""
import importlib.util
import shutil
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
spec = importlib.util.spec_from_file_location("msa", ROOT / "tools" / "make_store_assets.py")
msa = importlib.util.module_from_spec(spec)
spec.loader.exec_module(msa)

W, H = 1080, 2400
BONE, BLOOD, STEEL, TILE = msa.BONE, msa.BLOOD, msa.STEEL, msa.TILE_LO
DATE = "FRIDAY, DECEMBER 11"  # fixed so the output is reproducible

for _p in ("/usr/share/fonts/TTF/DejaVuSans-Bold.ttf",
           "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"):
    if Path(_p).exists():
        BOLD = _p
        break
else:
    raise SystemExit("DejaVuSans-Bold.ttf not found")


def font(size):
    return ImageFont.truetype(BOLD, size)


def wallpaper(glow=True):
    im = Image.new("RGB", (W, H), TILE)
    px = im.load()
    for y in range(H):
        f = 1 - y / H * 0.35
        row = tuple(round(c * f) for c in (16, 16, 20))
        for x in range(W):
            px[x, y] = row
    if glow:
        layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        ImageDraw.Draw(layer).ellipse([-200, 1500, 700, 2500], fill=(193, 18, 31, 60))
        layer = layer.filter(ImageFilter.GaussianBlur(160))
        im = Image.alpha_composite(im.convert("RGBA"), layer).convert("RGB")
    return im


def face_on(base, face, xy):
    rgba = base.convert("RGBA")
    rgba.alpha_composite(face, xy)
    return rgba.convert("RGB")


def save(im, name):
    assert im.mode == "RGB" and im.size == (W, H)
    out = ROOT / "store-assets" / name
    im.save(out)
    return out


def shot1():
    im = wallpaper(glow=False)
    face = msa.draw_face(scale=1.0, time_str="9:41", date_str=DATE)
    im = face_on(im, face, ((W - msa.BMP_W) // 2, 700))
    d = ImageDraw.Draw(im)
    d.text((70, 150), "BLACKSHIELD CLOCK", font=font(56), fill=BONE)
    d.rectangle([70, 226, 190, 234], fill=BLOOD)
    d.text((70, 250), "gothic time \u00b7 the blood line \u00b7 no internet, no ads, no accounts",
           font=font(24), fill=STEEL)
    return save(im, "shot-1.png")


def status_bar(d):
    d.text((60, 40), "9:41", font=font(40), fill=BONE)
    # battery + signal glyphs, plain shapes
    d.rounded_rectangle([W - 130, 46, W - 60, 82], radius=8, outline=BONE, width=3)
    d.rectangle([W - 124, 52, W - 90, 76], fill=BONE)
    for i in range(4):
        h = 10 + i * 8
        d.rectangle([W - 250 + i * 18, 82 - h, W - 250 + i * 18 + 10, 82], fill=BONE)


def shot2():
    im = wallpaper(glow=True)
    d = ImageDraw.Draw(im)
    status_bar(d)
    face = msa.draw_face(scale=1.0, time_str="9:41", date_str=DATE)
    im = face_on(im, face, ((W - msa.BMP_W) // 2, 230))
    d = ImageDraw.Draw(im)
    # generic placeholder app tiles (no brands): steel rounded squares with a bone dash
    cols, rows, size, gap = 4, 4, 168, 56
    x0 = (W - (cols * size + (cols - 1) * gap)) // 2
    y0 = 1000
    for r in range(rows):
        for c in range(cols):
            x = x0 + c * (size + gap)
            y = y0 + r * (size + gap + 40)
            d.rounded_rectangle([x, y, x + size, y + size], radius=44, fill="#1E1E26",
                                outline="#2A2A31", width=2)
            d.rounded_rectangle([x + 48, y + size - 40, x + size - 48, y + size - 32], radius=4, fill=BLOOD)
    # search pill + dock
    d.rounded_rectangle([60, 2090, W - 60, 2170], radius=40, fill="#1E1E26", outline="#2A2A31", width=2)
    d.text((110, 2108), "Search", font=font(34), fill=STEEL)
    d.text((70, 2260), "ON YOUR HOME SCREEN", font=font(28), fill=STEEL)
    d.rectangle([70, 2310, 190, 2316], fill=BLOOD)
    return save(im, "shot-2.png")


def shot3():
    im = wallpaper(glow=False)
    d = ImageDraw.Draw(im)
    d.text((70, 150), "12 OR 24 HOUR", font=font(56), fill=BONE)
    d.rectangle([70, 226, 190, 234], fill=BLOOD)
    d.text((70, 250), "follows your system clock setting", font=font(26), fill=STEEL)
    for i, (t, label) in enumerate((("9:41", "12-hour"), ("21:41", "24-hour"))):
        y = 620 + i * 640
        face = msa.draw_face(scale=1.0, time_str=t, date_str=DATE)
        im = face_on(im, face, ((W - msa.BMP_W) // 2, y))
        d = ImageDraw.Draw(im)
        d.text((W // 2, y + 470), label.upper(), font=font(30), fill=STEEL, anchor="ma")
    return save(im, "shot-3.png")


def main():
    outs = [shot1(), shot2(), shot3()]
    dest = ROOT / "fastlane" / "metadata" / "android" / "en-US" / "images" / "phoneScreenshots"
    dest.mkdir(parents=True, exist_ok=True)
    for i, p in enumerate(outs, 1):
        shutil.copyfile(p, dest / f"{i}.png")
    print("wrote", [str(p.relative_to(ROOT)) for p in outs])


if __name__ == "__main__":
    main()
