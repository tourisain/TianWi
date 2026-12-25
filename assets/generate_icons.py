#!/usr/bin/env python3
"""Generate TianWi's adaptive, round and legacy launcher icons.

Design: limestone paper, black Bodoni monogram "Tw" (roman capital T +
italic w), optically centred. Requires Pillow.
"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app" / "src" / "main" / "res"
FONT = ROOT / "assets" / "fonts" / "bodoni_moda_normal_500.ttf"
ITALIC = ROOT / "assets" / "fonts" / "bodoni_moda_italic_500.ttf"
LIMESTONE = (242, 239, 232, 255)
INK = (17, 17, 17, 255)


def background(size: int) -> Image.Image:
    image = Image.new("RGBA", (size, size), LIMESTONE)
    light = Image.new("L", (size, size), 0)
    draw = ImageDraw.Draw(light)
    draw.ellipse([-size * 0.5, -size * 0.55, size * 1.05, size * 0.85], fill=26)
    light = light.filter(ImageFilter.GaussianBlur(size * 0.18))
    image = Image.composite(Image.new("RGBA", (size, size), (252, 249, 242, 255)), image, light)
    noise = Image.effect_noise((size, size), 9).convert("L")
    grain = Image.new("RGBA", (size, size), (30, 26, 20, 255))
    grain.putalpha(noise.point(lambda value: int(value * 0.045)))
    return Image.alpha_composite(image, grain)


def mark(color=INK) -> Image.Image:
    canvas = 3600
    image = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    size = 1200
    roman = ImageFont.truetype(str(FONT), size)
    italic = ImageFont.truetype(str(ITALIC), size)
    t_box = draw.textbbox((0, 0), "T", font=roman)
    w_box = draw.textbbox((0, 0), "w", font=italic)
    t_width = t_box[2] - t_box[0]
    w_width = w_box[2] - w_box[0]
    gap = int(size * 0.012)
    total = t_width + gap + w_width
    ascent_t, _ = roman.getmetrics()
    ascent_w, _ = italic.getmetrics()
    baseline = 1900
    x = (canvas - total) // 2 - t_box[0]
    draw.text((x, baseline - ascent_t), "T", font=roman, fill=color)
    draw.text((x + t_width + gap, baseline - ascent_w), "w", font=italic, fill=color)
    return image.crop(image.getbbox())


def centred(source: Image.Image, canvas: int, width_fraction: float) -> Image.Image:
    width = int(canvas * width_fraction)
    height = round(source.height * width / source.width)
    scaled = source.resize((width, height), Image.LANCZOS)
    output = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    output.alpha_composite(scaled, ((canvas - width) // 2, (canvas - height) // 2))
    return output


def save(image: Image.Image, path: Path, size: int) -> None:
    image.convert("RGBA").resize((size, size), Image.LANCZOS).save(path, optimize=True)


def main() -> None:
    assets = ROOT / "assets" / "icon" / "final"
    assets.mkdir(parents=True, exist_ok=True)
    glyph = mark()

    master = background(2048)
    master.alpha_composite(centred(glyph, 2048, 0.62))
    master.resize((1024, 1024), Image.LANCZOS).save(assets / "tianwi-icon-1024.png", optimize=True)

    foreground = centred(glyph, 1728, 0.40)
    monochrome = Image.new("RGBA", (1728, 1728), (0, 0, 0, 0))
    monochrome.alpha_composite(foreground)

    densities = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for name, pixels in densities.items():
        folder = RES / f"mipmap-{name}"
        folder.mkdir(parents=True, exist_ok=True)
        save(master, folder / "ic_launcher.png", pixels)

        round_icon = Image.new("RGBA", (2048, 2048), (0, 0, 0, 0))
        draw = ImageDraw.Draw(round_icon)
        draw.ellipse([16, 16, 2032, 2032], fill=LIMESTONE)
        inner = background(2000)
        mask = Image.new("L", (2000, 2000), 0)
        ImageDraw.Draw(mask).ellipse([0, 0, 1999, 1999], fill=255)
        round_icon.paste(inner, (24, 24), mask)
        round_icon.alpha_composite(centred(glyph, 2048, 0.50))
        save(round_icon, folder / "ic_launcher_round.png", pixels)

        adaptive_size = int(pixels * 108 / 48)
        save(foreground, folder / "ic_launcher_foreground.png", adaptive_size)
        save(monochrome, folder / "ic_launcher_monochrome.png", adaptive_size)

    composed = background(2048)
    composed.alpha_composite(foreground.resize((2048, 2048), Image.LANCZOS))
    preview = Image.new("RGBA", (840, 260), (250, 248, 244, 255))
    for index, (kind, size) in enumerate([("circle", 192), ("squircle", 192), ("circle", 48), ("squircle", 48)]):
        tile = composed.resize((size, size), Image.LANCZOS)
        mask = Image.new("L", (size * 4, size * 4), 0)
        mask_draw = ImageDraw.Draw(mask)
        if kind == "circle":
            mask_draw.ellipse([0, 0, size * 4 - 1, size * 4 - 1], fill=255)
        else:
            mask_draw.rounded_rectangle([0, 0, size * 4 - 1, size * 4 - 1], radius=size * 1.1, fill=255)
        mask = mask.resize((size, size), Image.LANCZOS)
        output = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        output.paste(tile, (0, 0), mask)
        preview.alpha_composite(output, (30 + index * 200, 34))
    preview.save(assets / "preview.png")
    print("icons saved")


if __name__ == "__main__":
    main()
