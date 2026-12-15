"""The Overflow Bells' sheets (textures/entity/jar_bell_s/m.png), painted from the palette. No randomness anywhere.

    python art/entity/jar_bell/paint_jar_bell.py            # writes the two sheets
    python art/entity/jar_bell/paint_jar_bell.py --check    # repaints in memory and compares with the files

The cubes and their UV islands are JarModel.bell(n)'s (jar_bell_geo.py reads them from it into jar_bell_*.bbmodel).
The look: company equipment for a head the standard jar refused, bolted together from the Life Support Jar's parts.
- The collar is dark pressed steel with warning stripes (yellow on rubber black) round its sides, and on its front a
  brass plate, stamped: the plate says EXCEEDS STANDARD in the only way 3 px allow, a row of punched marks.
- The lid is the same steel, a lighter rim, its size stencilled on top in red (S or M) in front of the valve, as a
  crate is marked.
- The four corner posts are teal enamel with brass compression rings over steel shoes.
- The glass, the saline and the valve's copper are the Life Support Jar's own: their colours are read from
  textures/entity/jar.png, so the bell holds the same glass and the same saline as the jar it replaces. The glass: a
  pale rim round each face, clear inside, a shine down its left; its top and bottom (flush with the lid and the
  collar) clear. The saline: a pale meniscus row on its sides, its top in diagonal ripples, its bottom (flush) clear.
At our normal density: one texel to a pixel of the model.
"""
import hashlib
import io
import os
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import boxuv_paint as P  # noqa: E402

TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'headinajar', 'textures', 'entity')
LSJ = {'glass_rim': (10, 24), 'glass_field': (11, 25), 'glass_shine': (1, 35), 'saline': (10, 47),
       'meniscus': (9, 46), 'copper_lit': (47, 0), 'copper': (47, 4)}
# the size letters, 3 x 5, as seen from the bell's front looking down on the lid (row 0 the far edge)
LETTERS = {
    's': ('XXX', 'X..', 'XXX', '..X', 'XXX'),
    'm': ('X.X', 'XXX', 'X.X', 'X.X', 'X.X'),
}


def lsj_colours():
    im = Image.open(os.path.join(TEX, 'jar.png')).convert('RGBA')
    alpha = {}
    for name, xy in LSJ.items():
        r, g, b, a = im.getpixel(xy)
        assert a > 0, (name, xy)
        P.COL['lsj_' + name] = '%02x%02x%02x' % (r, g, b)
        alpha[name] = a
    return alpha


def paint(key):
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    a = lsj_colours()
    S = P.Sheet(os.path.join(HERE, 'jar_bell_%s.bbmodel' % key))

    def k(name):
        return 'lsj_%s@%d' % (name, a[name]) if a[name] < 255 else 'lsj_' + name

    # the collar: dark steel, its top a lit step, warning stripes round its sides (the middle row), a brass plate on
    # its front with a row of punched marks
    for f in S.faces('collar'):
        if f.side == 'up':
            f.fill('s2')
            for i in range(f.W):
                f.put(i, 0, 's4')
                f.put(i, f.H - 1, 's4')
                f.put(0, i, 's4')
                f.put(f.W - 1, i, 's4')
        elif f.side == 'down':
            f.fill('s1')
        else:
            f.fill('s2')
            f.row(0, 's4')
            for c in range(f.W):
                f.put(c, 1, 'w2' if (c // 2) % 2 == 0 else 'r1')
            f.row(2, 's1')
            if f.side == 'north':
                c0 = f.W // 2 - 4
                for c in range(c0, c0 + 8):
                    f.put(c, 0, 'b4')
                    f.put(c, 1, 'b3')
                    f.put(c, 2, 'b2')
                for c in range(c0 + 1, c0 + 7):
                    if c % 2 == (c0 + 1) % 2:
                        f.put(c, 1, 'b0')
    # the lid: steel, a lighter rim, its size stencilled in red in front of the valve
    for f in S.faces('lid'):
        if f.side == 'up':
            f.fill('s3')
            for i in range(f.W):
                f.put(i, 0, 's4')
                f.put(i, f.H - 1, 's2')
                f.put(0, i, 's4')
                f.put(f.W - 1, i, 's2')
            c0, r0 = f.W // 2 - 1, f.H // 2 + 4
            for r, line in enumerate(LETTERS[key]):
                for c, ch in enumerate(line):
                    if ch == 'X':
                        f.put(c0 + c, r0 + r, 'd2')
        elif f.side == 'down':
            f.fill('s1')
        else:
            f.fill('t1')
            f.row(0, 't2')
            for i in (1, f.W - 2):
                f.col(i, 'b3')
                f.put(i, 0, 'b4')
    for f in S.faces('valve'):
        f.fill(k('copper_lit') if f.side == 'up' else k('copper'))
    for n in ('post_bl', 'post_br', 'post_fl', 'post_fr'):
        for f in S.faces(n):
            if f.side == 'up':
                f.fill('s5')
            elif f.side == 'down':
                f.fill('s1')
            else:
                f.fill('t1' if f.side in ('north', 'west') else 't0')
                f.row(0, 's2')
                f.row(1, 'b4')
                f.row(2, 'b2')
                f.row(f.H - 3, 'b3')
                f.row(f.H - 2, 'b1')
                f.row(f.H - 1, 's1')
    for f in S.faces('glass'):
        if f.side in ('up', 'down'):
            continue
        f.fill(k('glass_field'))
        f.col(0, k('glass_rim'))
        f.col(f.W - 1, k('glass_rim'))
        f.row(0, k('glass_rim'))
        f.row(f.H - 1, k('glass_rim'))
        f.col(1, k('glass_shine'), 2, f.H // 3)
        f.col(2, k('glass_shine'), 3, f.H // 4)
    for f in S.faces('fluid'):
        if f.side == 'down':
            continue
        f.fill(k('saline'))
        if f.side == 'up':
            f.by_world(lambda c, r, x, y, z: k('meniscus') if c in (0, f.W - 1) or r in (0, f.H - 1) else None)
        else:
            f.row(0, k('meniscus'))
    miss = S.missing(clear_ok=('glass', 'fluid'))
    assert not miss, miss
    return S.img


def _bytes(img):
    b = io.BytesIO()
    img.save(b, format='PNG')
    return b.getvalue()


def main():
    bad = 0
    for key in ('s', 'm'):
        out = os.path.join(TEX, 'jar_bell_%s.png' % key)
        data = _bytes(paint(key))
        if '--check' in sys.argv:
            same = os.path.exists(out) and hashlib.sha256(open(out, 'rb').read()).digest() == hashlib.sha256(data).digest()
            print('jar_bell_%s.png: %s' % (key, 'matches' if same else 'DIFFERS'))
            bad += not same
        else:
            with open(out, 'wb') as fh:
                fh.write(data)
    sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
