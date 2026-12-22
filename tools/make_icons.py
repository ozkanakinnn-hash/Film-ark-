#!/usr/bin/env python3
"""Makara simgesi: Android, iOS ve mağaza görselleri tek çizimden üretilir (ui/parts/Logo.kt ile aynı oranlar)."""
import math, os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PINE, LAMP, SIGNAL = (12, 33, 27), (255, 196, 46), (255, 107, 74)


def reel(size, radius, bg=PINE, mono=False):
    """radius: makaranın yarıçapı / kenar uzunluğu. bg None ise zemin ve pencereler saydam."""
    n = size * 4
    im = Image.new("RGBA", (n, n), (*bg, 255) if bg else (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    r, m = n * radius, n / 2
    dot = lambda x, y, q, c: d.ellipse((x - q, y - q, x + q, y + q), fill=c)
    hole = (*bg, 255) if bg else ((0, 0, 0, 0) if mono else (*PINE, 255))
    dot(m, m, r, (*LAMP, 255))
    for i in range(5):
        a = math.radians(i * 72 - 90)
        dot(m + math.cos(a) * r * .6, m + math.sin(a) * r * .6, r * .255, (*SIGNAL, 255) if i == 0 and not mono else hole)
    dot(m, m, r * .13, hole)
    return im.resize((size, size), Image.LANCZOS)


def save(im, path, opaque=False):
    path = os.path.join(ROOT, path); os.makedirs(os.path.dirname(path), exist_ok=True)
    (im.convert("RGB") if opaque else im).save(path, optimize=True)


res = "app/src/main/res"
for name, k in (("mdpi", 1), ("hdpi", 1.5), ("xhdpi", 2), ("xxhdpi", 3), ("xxxhdpi", 4)):
    save(reel(int(108 * k), .27, None), f"{res}/drawable-{name}/ic_foreground.png")
    save(reel(int(108 * k), .27, None, True), f"{res}/drawable-{name}/ic_monochrome.png")
    legacy = reel(int(48 * k), .37)
    mask = Image.new("L", (legacy.width * 4,) * 2); ImageDraw.Draw(mask).rounded_rectangle((0, 0, *[legacy.width * 4 - 1] * 2), legacy.width, fill=255)
    legacy.putalpha(mask.resize(legacy.size, Image.LANCZOS))
    save(legacy, f"{res}/mipmap-{name}/ic_launcher.png")
save(reel(1024, .37), "iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/icon.png", True)
save(reel(512, .37), "store/play-icon-512.png", True)
