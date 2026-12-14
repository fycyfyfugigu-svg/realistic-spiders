#!/usr/bin/env python3
"""
Generates the three 64x64 spider textures procedurally (requires Pillow: pip install pillow).

UV layout used by RealisticSpiderModel (box = u,v offset, size WxHxD):
  thorax   (0,0)   6x4x7        head   (0,12)  4x3x3     fang (30,12) 1x2x1
  palp     (40,12) 1x1x4        abdomen(0,20)  8x7x11
  upper leg(0,40)  7x2x2        lower leg (20,40) 13x1x1

Run:  python3 tools/generate_textures.py
Edit the colours / patterns below to restyle species, or paint over the PNGs by hand.
"""
import os
import random
from PIL import Image

OUT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources",
                   "assets", "realspiders", "textures", "entity")

BOXES = {
    "thorax":  (0, 0, 6, 4, 7),
    "head":    (0, 12, 4, 3, 3),
    "fang":    (30, 12, 1, 2, 1),
    "palp":    (40, 12, 1, 1, 4),
    "abdomen": (0, 20, 8, 7, 11),
    "upper":   (0, 40, 7, 2, 2),
    "lower":   (20, 40, 13, 1, 1),
}


def faces(ox, oy, w, h, d):
    """(name, x0, y0, width, height) of the six faces of a Minecraft box UV."""
    return [
        ("top",    ox + d,         oy,     w, d),
        ("bottom", ox + d + w,     oy,     w, d),
        ("right",  ox,             oy + d, d, h),
        ("front",  ox + d,         oy + d, w, h),
        ("left",   ox + d + w,     oy + d, d, h),
        ("back",   ox + 2 * d + w, oy + d, w, h),
    ]


SHADE = {"top": 1.08, "bottom": 0.68, "right": 0.92, "left": 0.92, "front": 1.0, "back": 0.85}


def clamp(c):
    return tuple(max(0, min(255, int(v))) for v in c)


def mul(c, f):
    return clamp((c[0] * f, c[1] * f, c[2] * f))


def paint(img, part, fn, rng, fur=0.10):
    ox, oy, w, h, d = BOXES[part]
    for name, x0, y0, fw, fh in faces(ox, oy, w, h, d):
        for v in range(fh):
            for u in range(fw):
                col = fn(name, u, v, fw, fh)
                if col is None:
                    continue
                f = SHADE[name] * (1.0 - fur + 2 * fur * rng.random())
                if rng.random() < 0.06:      # stray bristles
                    f *= 1.22
                img.putpixel((x0 + u, y0 + v), clamp(mul(col, f)) + (255,))


def put_eyes(img, part, face, eyes):
    """eyes: list of (u, v, body_colour, glint_colour|None). Drawn without fur noise."""
    ox, oy, w, h, d = BOXES[part]
    for name, x0, y0, fw, fh in faces(ox, oy, w, h, d):
        if name != face:
            continue
        for (u, v, col, glint) in eyes:
            img.putpixel((x0 + u, y0 + v), col + (255,))
            if glint:
                # glint on the upper-left pixel of the eye when there is room
                img.putpixel((x0 + u, y0 + v), glint + (255,))


# ---------------------------------------------------------------- species

def wolf_spider():
    rng = random.Random(11)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    base, dark, pale = (112, 86, 60), (56, 42, 30), (190, 160, 118)

    def thorax(face, u, v, fw, fh):
        if face == "top":
            if u in (2, 3):
                return pale                      # pale median stripe
            if u in (1, 4):
                return dark
            return base
        return dark if (face in ("right", "left", "front", "back") and v >= fh - 1) else base

    def head(face, u, v, fw, fh):
        return mul(base, 0.85) if face != "bottom" else dark

    def abdomen(face, u, v, fw, fh):
        if face == "top":
            # v=0 is the back, v=fh-1 the front. Lanceolate stripe + dark chevrons.
            half = max(0, 2 - abs(v - 3) // 2)   # widest in front half
            if abs(u - 3.5) < 0.5 + half * 0.6:
                col = pale
            else:
                col = base
            if v % 3 == 1 and 0.5 < abs(u - 3.5) < 3.2:
                col = dark                       # chevron bands
            return col
        if face == "bottom":
            return pale
        return dark if (u + v) % 4 == 0 else base

    def upper(face, u, v, fw, fh):
        return dark if (face in ("top", "bottom", "front", "back") and u % 5 >= 4) else base

    def lower(face, u, v, fw, fh):
        return dark if (face in ("top", "bottom", "front", "back") and u % 4 >= 3) else mul(base, 0.95)

    for part, fn in [("thorax", thorax), ("head", head), ("abdomen", abdomen),
                     ("upper", upper), ("lower", lower)]:
        paint(img, part, fn, rng)
    paint(img, "fang", lambda *a: (40, 28, 22), rng)
    paint(img, "palp", lambda f, u, v, fw, fh: mul(base, 0.9), rng)

    glint = (210, 220, 230)
    black = (12, 10, 10)
    # eight eyes: 4 small in the bottom row, 2 big on top, 2 on the sides
    put_eyes(img, "head", "front", [(0, 0, black, None), (1, 0, black, None), (2, 0, black, None),
                                    (3, 0, black, None), (1, 1, black, glint), (2, 1, black, glint)])
    put_eyes(img, "head", "top", [(0, 1, black, glint), (3, 1, black, glint), (1, 0, black, None), (2, 0, black, None)])
    return img


def jumping_spider():
    rng = random.Random(23)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    black, white, teal = (26, 24, 28), (232, 230, 222), (40, 150, 140)

    def thorax(face, u, v, fw, fh):
        if face == "top" and u in (0, 5):
            return white                         # white margin bands
        if face in ("right", "left") and v == fh - 1:
            return white
        return black

    def head(face, u, v, fw, fh):
        if face == "front" and v == fh - 1:
            return white                         # white "moustache"
        return black

    def abdomen(face, u, v, fw, fh):
        if face == "top":
            if v in (2, 5, 8) and u in (1, 2, 5, 6):
                return white                     # paired white dashes
            if v == fh - 1:
                return white                     # front band
            return black
        if face in ("right", "left", "front", "back") and v >= fh - 1:
            return white
        return black

    def upper(face, u, v, fw, fh):
        return white if (face in ("top", "bottom", "front", "back") and u in (3, 4)) else black

    def lower(face, u, v, fw, fh):
        return white if (face in ("top", "bottom", "front", "back") and u % 4 in (1, 2)) else black

    for part, fn in [("thorax", thorax), ("head", head), ("abdomen", abdomen),
                     ("upper", upper), ("lower", lower)]:
        paint(img, part, fn, rng, fur=0.07)
    paint(img, "fang", lambda f, u, v, fw, fh: teal, rng, fur=0.05)      # iridescent chelicerae
    paint(img, "palp", lambda f, u, v, fw, fh: white, rng, fur=0.05)

    eye, glint = (70, 120, 110), (235, 255, 255)
    deep = (8, 8, 12)
    # two huge anterior median eyes (the "face" of a jumping spider), two smaller ones above
    put_eyes(img, "head", "front", [(0, 0, deep, glint), (0, 1, deep, None), (3, 0, deep, glint), (3, 1, deep, None),
                                    (1, 0, eye, glint), (2, 0, eye, glint)])
    put_eyes(img, "head", "top", [(0, 1, eye, glint), (3, 1, eye, glint)])
    return img


def tarantula():
    rng = random.Random(37)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    base, hair, red = (50, 36, 30), (104, 78, 58), (176, 66, 34)

    def thorax(face, u, v, fw, fh):
        if face == "top" and (u in (2, 3)) and 1 <= v <= 5:
            return hair                          # carapace mark
        return base

    def head(face, u, v, fw, fh):
        return base

    def abdomen(face, u, v, fw, fh):
        # reddish-orange urticating hairs, dense towards the back (v small = back)
        chance = {"top": 0.65, "bottom": 0.1}.get(face, 0.5) * (1.0 - v / max(1, fh))
        if face == "top":
            chance = 0.75 * (1.0 - v / fh) + 0.1
        return red if rng.random() < chance else hair if rng.random() < 0.25 else base

    def upper(face, u, v, fw, fh):
        if face in ("top", "bottom", "front", "back") and (u <= 0 or u >= 6):
            return red                           # joint rings
        return hair if (u + v) % 3 == 0 else base

    def lower(face, u, v, fw, fh):
        if face in ("top", "bottom", "front", "back") and u in (0, 12):
            return red
        return hair if u % 3 == 0 else base

    for part, fn in [("thorax", thorax), ("head", head), ("abdomen", abdomen),
                     ("upper", upper), ("lower", lower)]:
        paint(img, part, fn, rng, fur=0.16)
    paint(img, "fang", lambda *a: (80, 28, 22), rng)
    paint(img, "palp", lambda f, u, v, fw, fh: hair, rng, fur=0.16)

    glint = (190, 160, 140)
    black = (8, 6, 6)
    put_eyes(img, "head", "top", [(1, 1, black, glint), (2, 1, black, glint)])
    put_eyes(img, "head", "front", [(1, 0, black, None), (2, 0, black, None)])
    return img


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    for name, fn in [("wolf_spider", wolf_spider), ("jumping_spider", jumping_spider), ("tarantula", tarantula)]:
        path = os.path.join(OUT, name + ".png")
        fn().save(path)
        print("wrote", os.path.normpath(path))
