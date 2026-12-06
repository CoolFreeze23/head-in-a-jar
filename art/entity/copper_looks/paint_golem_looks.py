"""The copper golem's looks' textures, painted from the palette (art/palette.json through art/staff/staff_palette.py).

    python art/entity/copper_looks/paint_golem_looks.py            # writes the PNGs
    python art/entity/copper_looks/paint_golem_looks.py --check    # repaints in memory and compares with the files

    textures/item/hard_hat_golem.png              64 x 32  the Hard Hat, Antenna Edition (islands of golem_hat.bbmodel)
    textures/entity/copper_looks/golem_lamp.png   4 x 4    the lit lens on the bulb's front (drawn emissive, 2 x 2 px)
    textures/entity/copper_looks/golem_flash.png  16 x 16  the struck flash (the golem's own model drawn once in it,
                                                           emissive, two ticks: every texel the same white)

The golem's eyelids have no sheet of their own: GolemLayer draws them with the golem's own texture (a texel of its
face), so a lid is the stage's own copper under any naming and any resource pack.

The hat is painted by the house hats' rules (art/item/hard_hat/paint_hard_hat.py): warning-yellow plastic, quiet
fields, the lit lip along the front and the darkest yellow under the brim; and its own three things: the hazard band
(black and yellow, a pixel each, round the dome's foot), the drilled hole's dark rim round the antenna on the dome's
top, and the brass company plate on the dome's front step.
"""
import os
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(ROOT, 'art', 'staff'))
sys.path.insert(0, HERE)
from staff_palette import C  # noqa: E402
import golem_hat_geo as G  # noqa: E402

TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'headinajar', 'textures')
Y0, Y1, Y2, Y3 = 'warning.0', 'warning.1', 'warning.2', 'warning.3'
BAND_DARK = 'rubber.1'


def _rect(px, x0, y0, w, h, key):
    c = C(key)
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            px[x, y] = c


def _hazard(px, x0, y, w, start):
    """One row of hazard stripes, a pixel each, counted along the dome's strip from `start` so the band wraps. (Two-pixel
    stripes on a 2 px dome read in the game as a pair of eyes on the hat's front: a pixel each reads as a band.)"""
    for i in range(w):
        px[x0 + i, y] = C(BAND_DARK if (start + i) % 2 == 0 else Y3)


def paint_hat():
    isl, size = G.islands()
    im = Image.new('RGBA', size, (0, 0, 0, 0))
    px = im.load()
    for name, (u, v, (w, h, d)) in isl.items():
        role = G.ROLE[name]
        top, bot = (u + d, v), (u + d + w, v)
        sides = [((u, v + d), d), ((u + d, v + d), w), ((u + d + w, v + d), d), ((u + 2 * d + w, v + d), w)]
        _rect(px, top[0], top[1], w, d, Y2)
        _rect(px, top[0], top[1] + d - 1, w, 1, Y3)          # the lit lip along the front
        _rect(px, bot[0], bot[1], w, d, Y0)                  # the harness shadow under it
        if role == 'brim':
            for (x, y), ww in sides:
                _rect(px, x, y, ww, h, Y2)
            continue
        # the dome: its upper row the field, its foot the hazard band, wrapping round the strip
        run = 0
        for (x, y), ww in sides:
            _rect(px, x, y, ww, h - 1, Y2)
            _hazard(px, x, y + h - 1, ww, run)
            run += ww
        if name == 'dome_front':
            # the brass company plate, 2 x 1, on the front step's upper row
            x, y = sides[1][0]
            px[x + 1, y] = C('brass.4')
            px[x + 2, y] = C('brass.3')
        if name == 'dome':
            # the drilled hole: a dark rim round the 2 x 2 antenna (the stalk stands in its middle), one burr on its
            # lit side where the drill came out
            for r in range(1, 5):
                for c in range(1, 5):
                    px[top[0] + c, top[1] + r] = C(Y0 if r in (1, 4) or c in (1, 4) else BAND_DARK)
            px[top[0] + 2, top[1] + 4] = C(Y3)
    return im


def paint_lamp():
    im = Image.new('RGBA', (4, 4), (0, 0, 0, 0))
    px = im.load()
    for y in range(4):
        for x in range(4):
            edge = x in (0, 3) or y in (0, 3)
            px[x, y] = C('indicator_amber.2' if edge else 'indicator_amber.3')
    return im


def paint_flash():
    return Image.new('RGBA', (16, 16), C('enamel.5'))


OUTPUTS = {
    'item/hard_hat_golem.png': paint_hat,
    'entity/copper_looks/golem_lamp.png': paint_lamp,
    'entity/copper_looks/golem_flash.png': paint_flash,
}


def main():
    check = '--check' in sys.argv
    bad = 0
    for rel, fn in OUTPUTS.items():
        im = fn()
        path = os.path.join(TEX, rel)
        if check:
            old = Image.open(path).convert('RGBA')
            same = old.size == im.size and old.tobytes() == im.tobytes()
            print(('same ' if same else 'DIFF ') + rel)
            bad += not same
        else:
            os.makedirs(os.path.dirname(path), exist_ok=True)
            im.save(path, 'PNG', optimize=False)
            print(path)
    sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
