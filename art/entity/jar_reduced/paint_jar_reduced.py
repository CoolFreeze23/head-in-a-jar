"""The Reduced Jar's sheet (textures/entity/jar_reduced.png), painted from the palette. No randomness anywhere.

    python art/entity/jar_reduced/paint_jar_reduced.py            # writes the sheet
    python art/entity/jar_reduced/paint_jar_reduced.py --check    # repaints in memory and compares with the file

The cubes and their UV islands are JarModel.reduced()'s (jar_reduced_geo.py reads them from it into
jar_reduced.bbmodel). The look: the Life Support Jar cost-reduced, never to be taken for the Compact Jar.
- The base and the lid are plain dark pressed steel (the steel ramp), not the Life Support Jar's pale polished plate,
  and the side pipes are steel too: no copper where steel will do. The lid's bolts were removed.
- A red tape band runs round the glass's shoulder, a pixel under the lid, its overlapping end on the front.
- The lid's top is stencilled 60% in red, readable from the jar's front: "60" over the valve, "%" in front of it, beside
  the charge lamp (JarLife draws that, front right; the stencil keeps clear of it).
- The glass, the saline, the valve's copper hand-wheel and the status light are the Life Support Jar's own: their
  colours are read from textures/entity/jar.png, so the two jars hold the same glass and the same saline. The glass:
  a pale rim round each face, clear inside, a shine down its left; its top and bottom (flush with the lid and the base)
  clear. The saline: a pale meniscus row on its sides, its top rimmed with foam, its bottom (flush) clear.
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
OUT = os.path.join(TEX, 'jar_reduced.png')
# where the Life Support Jar's own colours are found on its sheet (JarModel.jar()'s islands)
LSJ = {'glass_rim': (10, 24), 'glass_field': (11, 25), 'glass_shine': (1, 35), 'saline': (10, 47),
       'meniscus': (9, 46), 'copper_lit': (47, 0), 'copper': (47, 4), 'light': (45, 14)}

# the stencil, as seen from the jar's front looking down on the lid (col 0 at the viewer's left, row 0 the far edge);
# X is paint, in figures 3 x 4 (the 6 closed at the top: an open-topped 6 read as a "b"). "60" in the back half (the
# valve, 2 x 2 at the centre, lies under its bottom row's middle), "%" in the front half at the left; the charge lamp lies on the front right (cols 7-8, rows 7-8).
STENCIL = (
    '.XXX.XXX.',
    '.X...X.X.',
    '.XXX.X.X.',
    '.XXX.XXX.',
    '.........',
    'X.X......',
    '.X.......',
    'X........',
    '..X......',
)


def lsj_colours():
    """The Life Support Jar's glass, saline, copper and light, registered as paint keys ('lsj_glass_rim', ...)."""
    im = Image.open(os.path.join(TEX, 'jar.png')).convert('RGBA')
    alpha = {}
    for name, xy in LSJ.items():
        r, g, b, a = im.getpixel(xy)
        assert a > 0, (name, xy)
        P.COL['lsj_' + name] = '%02x%02x%02x' % (r, g, b)
        alpha[name] = a
    return alpha


def paint():
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    a = lsj_colours()
    S = P.Sheet(os.path.join(HERE, 'jar_reduced.bbmodel'))

    def k(name):
        return 'lsj_%s@%d' % (name, a[name]) if a[name] < 255 else 'lsj_' + name

    # the base plate: dark pressed steel, its top mostly under the glass
    for f in S.faces('base'):
        if f.side == 'up':
            f.fill('s2')
        elif f.side == 'down':
            f.fill('s1')
        else:
            f.rows(['s0 b3 t1 t0 s2 t0 t1 b2 s0'])
    # the lid: a dark field, a darker rim, the red stencil on top; its edge a step lighter, as the jar's lid edge is
    for f in S.faces('lid'):
        if f.side == 'up':
            f.fill('s3')
            for i in range(f.W):
                f.put(i, 0, 's2')
                f.put(i, f.H - 1, 's2')
                f.put(0, i, 's2')
                f.put(f.W - 1, i, 's2')
            for r, line in enumerate(STENCIL):
                for c, ch in enumerate(line):
                    if ch == 'X':
                        f.put(c, r, 'd2')
        elif f.side == 'down':
            f.fill('s1')
        else:
            f.rows(['t0 b3 e4 e3 e3 e3 e2 b2 t0'])
    # the valve: the Life Support Jar's copper hand-wheel, lit on top
    for f in S.faces('valve'):
        f.fill(k('copper_lit') if f.side == 'up' else k('copper'))
    # the side pipes: plain steel, a lit clamp at the top; light enough that, shaded on a side in front of the glass,
    # a pipe still reads as a pipe and not as a dark post inside the jar
    for n in ('pipe_right', 'pipe_left'):
        for f in S.faces(n):
            if f.side == 'up':
                f.fill('s5')
            elif f.side == 'down':
                f.fill('s1')
            else:
                f.fill('s3')
                f.row(0, 's5')
    P.fill(S, 'light', k('light'))
    # the glass: the jar's own; the red tape round its shoulder (row 1), its overlapping end on the front
    for f in S.faces('glass'):
        if f.side in ('up', 'down'):
            continue                       # flush with the lid's underside and the base's top: clear
        f.fill(k('glass_field'))
        f.col(0, k('glass_rim'))
        f.col(f.W - 1, k('glass_rim'))
        f.row(0, k('glass_rim'))
        f.row(f.H - 1, k('glass_rim'))
        f.put(1, 2, k('glass_shine'))
        f.put(f.W - 2, f.H - 2, 't4@110')
        f.row(1, 'd2')
        if f.side == 'north':
            f.put(5, 1, 'd1')
            f.put(6, 1, 'd1')
    # the saline (drawn from this sheet where the jar is opened, else from the Life Support Jar's): the same saline
    for f in S.faces('fluid'):
        if f.side == 'down':
            continue                       # flush with the base: clear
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
    data = _bytes(paint())
    if '--check' in sys.argv:
        same = os.path.exists(OUT) and hashlib.sha256(open(OUT, 'rb').read()).digest() == hashlib.sha256(data).digest()
        print('jar_reduced.png: matches' if same else 'jar_reduced.png: DIFFERS')
        sys.exit(0 if same else 1)
    with open(OUT, 'wb') as fh:
        fh.write(data)


if __name__ == '__main__':
    main()
