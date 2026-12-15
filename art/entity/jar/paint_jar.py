"""Life Support Jar, 64x64. Run python -I art/entity/jar/paint_jar.py [--check].

JarModel.jar() supplies the box sizes below. Its Y runs down, so the first UV cap is the
visible top. The head is the subject. Keep the face clear, set off by an ivory valve plate,
a petrol-blue steel foot and two copper fittings. The lamp in JarLife sits on the outer
corner. The intake, reduced and bell sheets sample the same glass, copper and saline colours.
Regenerate those three scripts after changing this file.
"""
from pathlib import Path
import argparse
import io
import json

from PIL import Image

ROOT = Path(__file__).resolve().parents[3]
OUT = ROOT / "src/main/resources/assets/headinajar/textures/entity/jar.png"


def palette():
    source = json.loads((ROOT / "art/palette.json").read_bytes())
    colors = {}
    for group, style in (("house", source["default"]), ("shared", "ramp")):
        for material in source[group].values():
            for i, value in enumerate(material[style]):
                colors[material["alias"] + str(i)] = tuple(bytes.fromhex(value))
    return colors


# The plate has two folded corners and an inset brass valve seat. Leave the front-right
# corner plain under the 2x2 animated lamp. Drawn as seen from above, rear at the top.
LID = (
    "t2 t3 t2 t2 t2 t2 t2 t2 t2 t2 t1",
    "t3 b4 e5 e5 e5 e5 e4 e4 e4 b2 t0",
    "t2 e5 e4 e4 e4 e3 e3 e4 e3 e2 t0",
    "t2 e5 e4 t1 t0 b4 t0 t1 e3 e2 t0",
    "t2 e4 e3 t0 b1 b1 b1 t0 e3 e2 t0",
    "t2 e4 e3 b4 b1 b0 b1 b2 e3 e2 t0",
    "t2 e4 e3 t0 b1 b0 b0 t0 e2 e2 t0",
    "t2 e4 e3 t2 t0 b2 t0 t2 e2 e2 t0",
    "t2 e4 e3 e3 e3 e2 e2 e2 s0 s0 t0",
    "t2 b2 e2 e2 e2 e2 e2 e2 s0 s0 t0",
    "t1 t0 t0 t0 t0 t0 t0 t0 t0 t0 t0",
)
# One row for the thin side of each pressed plate. Small brass clips at the corners.
LIP = "t0 b4 e4 e4 e3 e3 e3 e3 e2 b2 t0"
FOOT = "s0 b3 t1 t1 t0 s1 t0 t1 t1 b2 s0"


def paint():
    colors = palette()
    im = Image.new("RGBA", (64, 64))

    def dot(x, y, key):
        col, _, alpha = key.partition("@")
        assert 0 <= x < 64 and 0 <= y < 64 and im.getpixel((x, y))[3] == 0
        im.putpixel((x, y), (*colors[col], int(alpha or 255)))

    def row(x, y, pattern, length):
        keys = pattern.split()
        assert len(keys) == length
        for i, key in enumerate(keys):
            dot(x + i, y, key)

    # Keep the pad under the glass dark so it does not shine through a head.
    for y in range(11):
        row(11, 12 + y, LID[y], 11)
        for x in range(11):
            border = x in (0, 10) or y in (0, 10)
            bolt = x in (1, 9) and y in (1, 9)
            pad = x in (2, 8) and 2 <= y <= 8 or y in (2, 8) and 2 <= x <= 8
            dot(11 + x, y, "t2" if border else "b2" if bolt else "s1" if pad else "s0")
            dot(22 + x, y, "s0" if border else "s3" if bolt else "s1")
            dot(22 + x, 12 + y, "t0" if border else "s1" if bolt else "s2")
    for side in range(4):
        row(11 * side, 11, FOOT, 11)
        row(11 * side, 23, LIP, 11)

    # Square copper valve with a slotted brass collar, banded sight tubes and a pilot light.
    for y, pattern in enumerate(("c6 b5 c5", "b4 s1 b3", "c4 b3 c2")):
        row(47, y, pattern, 3)
        row(50, y, "b0 b1 b0", 3)
    for side in range(4):
        row(44 + 3 * side, 3, "c6 b4 c4", 3)
        row(44 + 3 * side, 4, "c1 c3 c0", 3)
    for u in (44, 52):
        dot(u + 1, 5, "b4")
        dot(u + 2, 5, "b0")
        for x, tube in enumerate(("b3 c1 c4 c4 c3 b2", "b4 c0 c6 c5 c5 b3",
                                  "b3 c1 c4 c4 c3 b2", "b3 c0 c3 c3 c2 b1")):
            for i, key in enumerate(tube.split()):
                dot(u + x, 6 + i, key)
    row(45, 14, "G2 G1 G0 G0", 4)
    row(44, 15, "G0 G2 G1 G0 G2 G1", 6)

    # No extra glints on the far wall behind the eyes. The shoulders and lower seal
    # carry most of the glass colour. The cap isn't drawn but holds variant swatches.
    for y in range(10):
        for x in range(10):
            dot(10 + x, 24 + y, "t3@122" if x in (0, 9) or y in (0, 9) else "g2@28")
    for side in range(4):
        for y in range(11):
            for x in range(10):
                key = "g2@28"
                if y == 0:
                    key = "t0@118" if x in (0, 9) else "t1@76"
                elif y == 10:
                    key = "t0@160" if x in (0, 9) else "t1@118"
                elif x == 0:
                    key = "t4@154" if y < 5 else "t3@114"
                elif x == 9:
                    key = "t2@106"
                if (x, y) in ((1, 1), (2, 1), (1, 2)):
                    key = "g3@192"
                if (x, y) in ((8, 9), (7, 9)):
                    key = "t4@118"
                dot(10 * side + x, 34 + y, key)

    # JarLife levels use the same UV origin but can end on any row. The waterline
    # therefore starts at 55 for every fill. A broken rim replaces tiled dots.
    for y in range(9):
        for x in range(9):
            edge = x in (0, 8) or y in (0, 8)
            dot(9 + x, 46 + y, "l3@144" if edge else "l1@81")
    for face in range(4):
        for y in range(7):
            for x in range(9):
                key = "l1@81"
                if y == 0:
                    key = "l3@144" if x in (0, 1, 2, 7, 8) else "l2@109"
                elif x in (0, 8):
                    key = "l0@110"
                elif y == 6:
                    key = "l0@102"
                elif (x, y) in ((1, 1), (7, 4)):
                    key = "l2@104"
                dot(9 * face + x, 55 + y, key)
    return im


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    data = io.BytesIO()
    paint().save(data, format="PNG")
    if args.check:
        if data.getvalue() != OUT.read_bytes():
            raise SystemExit("Stale entity/jar.png")
    else:
        OUT.write_bytes(data.getvalue())
    print("entity/jar.png OK")
