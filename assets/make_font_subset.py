#!/usr/bin/env python3
"""Rebuild app/src/main/res/font/noto_serif_sc.otf from the full Noto Serif CJK SC.

The bundled font is subset to GB2312 (plus ASCII and CJK punctuation) so the
APK stays small while still rendering arbitrary Chinese city names returned by
geocoding. Requires fontTools (`pip install fonttools`).

Source: /usr/share/fonts/opentype/noto/NotoSerifCJK-Regular.ttc (fonts-noto-cjk)
or assets/fonts/NotoSerifCJKsc-Regular.otf.
"""
from pathlib import Path
import subprocess
import sys

from fontTools.ttLib import TTCollection

ROOT = Path(__file__).resolve().parent.parent
CHARS = ROOT / "assets" / "gb2312-chars.txt"
OUTPUT = ROOT / "app" / "src" / "main" / "res" / "font" / "noto_serif_sc.otf"
TTC = Path("/usr/share/fonts/opentype/noto/NotoSerifCJK-Regular.ttc")
OTF = ROOT / "assets" / "fonts" / "NotoSerifCJKsc-Regular.otf"


def ensure_charset() -> None:
    chars = set()
    for first in range(0xA1, 0xF8):
        for second in range(0xA1, 0xFF):
            try:
                chars.add(bytes([first, second]).decode("gb2312"))
            except Exception:
                pass
    chars.update("°·—–…“”‘’「」《》【】×÷±%‰℃℉")
    chars.update(chr(code) for code in range(0x20, 0x7F))
    CHARS.write_text("".join(sorted(chars)), encoding="utf-8")


def main() -> int:
    ensure_charset()
    if TTC.exists():
        collection = TTCollection(str(TTC))
        face = next(font for font in collection.fonts if font["name"].getDebugName(1) == "Noto Serif CJK SC")
        source = ROOT / "assets" / "fonts" / "NotoSerifCJKsc-Regular.otf"
        face.save(source)
    elif OTF.exists():
        source = OTF
    else:
        print("missing Noto Serif CJK SC source font", file=sys.stderr)
        return 2

    subprocess.run(
        [
            sys.executable, "-m", "fontTools.subset", str(source),
            f"--text-file={CHARS}", f"--output-file={OUTPUT}",
            "--layout-features=*", "--no-hinting",
        ],
        check=True,
    )
    print(f"wrote {OUTPUT} ({OUTPUT.stat().st_size} bytes)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
