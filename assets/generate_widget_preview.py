#!/usr/bin/env python3
"""Generate the TianWi 4x2 widget picker preview."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import math

ROOT = Path(__file__).resolve().parent.parent
FONT = ROOT / "app" / "src" / "main" / "res" / "font"
OUT = ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi" / "widget_preview.png"
INK = (17, 17, 17)
SECONDARY = (110, 104, 94)
TERTIARY = (162, 154, 141)
W, H = 1000, 500

def font(name, px):
    return ImageFont.truetype(str(FONT / name), px)

image = Image.new("RGBA", (W, H), (0, 0, 0, 0))
mask = Image.new("L", (W, H), 0)
ImageDraw.Draw(mask).rounded_rectangle([0, 0, W - 1, H - 1], radius=72, fill=255)
gradient = Image.new("RGBA", (W, H))
top = (249, 246, 240)
bottom = (236, 229, 217)
for y in range(H):
    t = y / (H - 1)
    color = tuple(int(top[i] * (1 - t) + bottom[i] * t) for i in range(3)) + (255,)
    ImageDraw.Draw(gradient).line([(0, y), (W, y)], fill=color)
image.paste(gradient, (0, 0), mask)
d = ImageDraw.Draw(image)

d.text((56, 102), "Tw", font=font("bodoni_medium.ttf", 58), fill=INK, anchor="la")
d.text((170, 112), "上海", font=font("noto_serif_sc.otf", 36), fill=SECONDARY, anchor="la")
d.text((944, 112), "更新于 17:37", font=font("noto_serif_sc.otf", 28), fill=TERTIARY, anchor="ra")

d.text((56, 166), "18°", font=font("cormorant_light.ttf", 122), fill=INK, anchor="la")
d.text((56, 308), "局部多云", font=font("noto_serif_sc.otf", 34), fill=INK, anchor="la")
d.text((56, 348), "最高 9°  最低 3°", font=font("noto_serif_sc.otf", 29), fill=TERTIARY, anchor="la")

def glyph(kind, cx, cy, size, color, width):
    def P(nx, ny): return (cx + (nx - 0.5) * size, cy + (ny - 0.5) * size)
    def line(a, b): d.line([P(*a), P(*b)], fill=color, width=width)
    def cloud(dx=0.0, dy=0.0, scale=0.9):
        seq = [(0.20,0.70),(0.10,0.69),(0.06,0.61),(0.09,0.54),(0.16,0.50),
               (0.16,0.42),(0.20,0.35),(0.29,0.32),(0.37,0.34),(0.43,0.40),
               (0.47,0.31),(0.54,0.25),(0.63,0.25),(0.71,0.30),(0.76,0.44),
               (0.84,0.45),(0.90,0.51),(0.93,0.60),(0.90,0.67),(0.80,0.70)]
        pts = [P(nx * scale + dx, ny * scale + dy) for nx, ny in seq]
        d.line(pts + [pts[0]], fill=color, width=width, joint="curve")
    if kind == "partly":
        scx, scy = P(0.31, 0.30); sr = 0.105 * size
        d.ellipse([scx - sr, scy - sr, scx + sr, scy + sr], outline=color, width=width)
        for ang in [180, 225, 270, 315, 0]:
            a = math.radians(ang); r1 = 0.19 * size; r2 = 0.29 * size
            d.line([(scx + math.cos(a) * r1, scy + math.sin(a) * r1),
                    (scx + math.cos(a) * r2, scy + math.sin(a) * r2)], fill=color, width=width)
        cloud(0.10, 0.12, 0.82)
    elif kind == "cloudy":
        cloud(0.04, 0.04, 0.92)
    elif kind == "rain":
        cloud(0.0, -0.06, 0.88)
        for nx in [0.30, 0.50, 0.70]:
            line((nx, 0.78), (nx - 0.05, 0.94))
    elif kind == "sun":
        scx, scy = P(0.5, 0.5); sr = 0.17 * size
        d.ellipse([scx - sr, scy - sr, scx + sr, scy + sr], outline=color, width=width)
        for ang in range(0, 360, 45):
            a = math.radians(ang); r1 = 0.27 * size; r2 = 0.38 * size
            d.line([(scx + math.cos(a) * r1, scy + math.sin(a) * r1),
                    (scx + math.cos(a) * r2, scy + math.sin(a) * r2)], fill=color, width=width)

glyph("partly", 356, 232, 118, INK, 4)

hours = [("23", "partly", 18), ("00", "cloudy", 18), ("01", "rain", 16), ("02", "cloudy", 16)]
for i, (label, kind, temp) in enumerate(hours):
    cx = 568 + i * 107
    d.text((cx, 166), label, font=font("inter_regular.ttf", 28), fill=INK if i == 0 else TERTIARY, anchor="ma")
    glyph(kind, cx, 231, 58, INK if i == 0 else (17, 17, 17, 210), 3)
    d.text((cx, 278), f"{temp}°", font=font("cormorant_light.ttf", 36), fill=INK if i == 0 else SECONDARY, anchor="ma")

OUT.parent.mkdir(parents=True, exist_ok=True)
image.save(OUT)
preview = ROOT / "assets" / "icon" / "final" / "widget-preview.png"
preview.parent.mkdir(parents=True, exist_ok=True)
image.save(preview)
print("widget preview saved")
