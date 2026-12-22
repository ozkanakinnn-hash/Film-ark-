#!/usr/bin/env python3
"""ShotsTest çıktısından mağaza görselleri: iosApp/magaza/{tr,en-US} (1320x2868) ve store/play/{tr,en} (1320x2640)."""
import os, sys
from PIL import Image, ImageDraw, ImageFont

SRC = sys.argv[1]
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
FONT = os.path.join(ROOT, "shared/src/commonMain/composeResources/font/sofia_xcond_800.ttf")
PINE, LIGHT, LAMP, CREAM, INK = "#0C211B", "#E6EFE4", "#FFC42E", "#F3F1E2", "#1E1702"
SET = [  # dosya, zemin, yazı, başlıklar
    ("01-makara", LAMP, INK, "Cümleyi doldur,\nmakarayı çevir", "Fill in the sentence,\nspin the reel"),
    ("02-sonuc", PINE, CREAM, "Bu akşamın filmi\nbelli oldu", "Tonight's movie\nis settled"),
    ("06-duello", LAMP, INK, "Sekiz aday,\nbir şampiyon", "Eight contenders,\none champion"),
    ("03-kesfet", PINE, CREAM, "Bu hafta\nne konuşuluyor?", "See what everyone\nis talking about"),
    ("08-defter", LAMP, INK, "İzleneceklerin\nbir arada", "Your watchlist,\nall in one place"),
    ("11-makara-acik", LIGHT, "#0F2A21", "Açık görünüm de var", "Light mode, too"),
]


def rounded(im, r):
    m = Image.new("L", (im.width * 2, im.height * 2), 0)
    ImageDraw.Draw(m).rounded_rectangle((0, 0, m.width - 1, m.height - 1), r * 2, fill=255)
    return m.resize(im.size, Image.LANCZOS)


def make(name, lang, bg, ink, text, size):
    W, H = size
    out = Image.new("RGB", size, bg); d = ImageDraw.Draw(out)
    f = ImageFont.truetype(FONT, 168)
    while max(d.textlength(l, font=f) for l in text.split("\n")) > W - 160:
        f = ImageFont.truetype(FONT, f.size - 4)
    d.multiline_text((W / 2, 130), text, font=f, fill=ink, anchor="ma", align="center", spacing=6)
    top = 130 + 2 * 176 + 90 if "\n" in text else 130 + 176 + 90
    shot = Image.open(f"{SRC}/{name}-{lang}.png").convert("RGB")
    w = 1080; shot = shot.resize((w, shot.height * w // shot.width), Image.LANCZOS)
    pad = 22; x = (W - w) // 2
    frame = Image.new("RGB", (w + 2 * pad, shot.height + 2 * pad), "#06120E")
    out.paste(frame, (x - pad, top - pad), rounded(frame, 112)); out.paste(shot, (x, top), rounded(shot, 90))
    return out


for lang, loc, i in (("tr", "tr", 3), ("en", "en-US", 4)):
    for base, size in ((f"iosApp/magaza/{loc}", (1320, 2868)), (f"store/play/{lang}", (1320, 2640))):
        os.makedirs(os.path.join(ROOT, base), exist_ok=True)
        for n, row in enumerate(SET, 1):
            make(row[0], lang, row[1], row[2], row[i], size).save(os.path.join(ROOT, base, f"{n}.png"), optimize=True)
    # Play öne çıkan görsel
    g = Image.new("RGB", (1024, 500), PINE); d = ImageDraw.Draw(g)
    icon = Image.open(os.path.join(ROOT, "store/play-icon-512.png")).convert("RGB").resize((400, 400), Image.LANCZOS)
    g.paste(icon, (590, 50))
    d.text((64, 120), "MAKARA", font=ImageFont.truetype(FONT, 150), fill=LAMP)
    d.text((66, 290), "Ne izlesek? Makara seçsin." if lang == "tr" else "What to watch? Spin it.", font=ImageFont.truetype(FONT, 58), fill=CREAM)
    g.save(os.path.join(ROOT, f"store/play/{lang}/one-cikan-1024x500.png"), optimize=True)
