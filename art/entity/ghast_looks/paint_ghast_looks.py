"""The company ghast's looks, painted from the palette (art/palette.json). No randomness anywhere.

    python art/entity/ghast_looks/paint_ghast_looks.py            # writes every sheet
    python art/entity/ghast_looks/paint_ghast_looks.py --check    # repaints in memory and compares with the files

Writes, under textures/entity/ghast/:
- hivis_band.png and hivis_band_glow.png: the girth (orange, two reflective stripes, the brass cam buckles) and its
  stripes alone, which GhastLooks draws a second time emissive as the light falls;
- ghast_shades.png: the Executive Shades (smoked black lenses, a heavier brow, the brass bridge);
- ghast_tie.png: a Team Lead's tie at the ghast's size (navy, a lighter regimental stripe, a darker knot);
- cargo_net.png and cargo_net_line.png: the net bag (a diamond mesh you see through), its rope collar and knots, the
  brass eyes, and the rope the lines are drawn with (repeating along its length);
- jar_booster.png: the Jar Booster Seat (Cradle rubber, a brass lip, quilted back, webbing strap, brass buckle);
- tear_tracks_0..3.png: the tear tracks on the happy ghast's own face (its 128 x 128 sheet's layout, every other
  pixel clear), four lengths shown in turn as the tear runs.

The models worn on the ghast are painted in 2 x 2 cells, the density of the ghast's own sheet (two of its pixels to a
texel, a texel 4 of ours): every key below is chosen per cell from the cell's place on the model, so a band or a mesh
runs on across faces and corners. The booster seat is at our normal density (it is the jar's size).
"""
import hashlib
import io
import json
import os
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(HERE, 'kit'))
import boxuv_paint as P  # noqa: E402

TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'headinajar', 'textures', 'entity', 'ghast')
OUT = {}


def cell(v):
    """The 2 px cell a model coordinate (a texel centre, .5) falls in."""
    return int((v + 1000) // 2) - 500


def save(img, name):
    OUT[name] = img


def sheet_img(S):
    return S.img


# --------------------------------------------------------------------------------------------- the Hi-Vis Band
STRIPES = (1, 6)                 # the reflective stripes' cells across the band


def band():
    S = P.Sheet(os.path.join(HERE, 'hivis_band.bbmodel'))

    def strap(c, r, x, y, z, top):
        k = cell(z) + 4            # 0..7 across the band (z -8..8)
        if k in STRIPES:
            return 'x3' if top else 'x2'
        if k in (0, 7):
            return 'h2' if top else 'h1h'
        # the field: lit on top, a step lower down the flank's lower half
        if top:
            return 'h4'
        return 'h3' if y > 32 else 'h2h'

    for n in S.names('band_'):
        for f in S.faces(n):
            if f.side in ('north', 'south'):
                # the band's edges: its thickness; the outer cell is reflective piping (it shines at night too, so
                # the band's outline reads from the front, where the stripes are edge-on)
                def edge(c, r, x, y, z, n=n):
                    outer = (abs(x) >= 34) if 'flank' in n else (y >= 66 if n == 'band_top' else y < -2)
                    return 'x1' if outer else 'h1'
                f.by_world(edge)
                for c, r in f.each():
                    x, y, z = f.world(c, r)
                    if edge(c, r, x, y, z) == 'x1':
                        f.put(c, r, 'x2', glow=True)
            elif (f.side == 'up' and n == 'band_top') or (f.side in ('east', 'west') and (
                    n == 'band_top' or (f.side == 'east') == n.endswith('_e'))):
                top = f.side == 'up'
                f.by_world(lambda c, r, x, y, z, t=top: strap(c, r, x, y, z, t))
                for c, r in f.each():
                    x, y, z = f.world(c, r)
                    if cell(z) + 4 in STRIPES:
                        f.put(c, r, 'x3' if top else 'x2', glow=True)
            elif f.side == 'down' and 'tab' in n:
                f.by_world(lambda c, r, x, y, z: 'x1' if cell(z) + 4 in STRIPES else 'h1')
            else:
                f.fill('h0')
    for n in S.names('buckle_'):
        for f in S.faces(n):
            f.fill('b3')
            if f.side in ('east', 'west'):
                # the plate: lit top rows, shaded foot, the lever's shadow under it (no slot: two dark holes either
                # side of the lever read as a face)
                f.row(0, 'b4')
                f.row(1, 'b4')
                f.row(f.H - 1, 'b1')
                f.row(f.H - 2, 'b1')
                f.row(f.H - 3, 'b2')
            elif f.side == 'down':
                f.fill('b1')
    for n in S.names('lever_'):
        for f in S.faces(n):
            f.fill('b2')
            if f.side in ('east', 'west'):
                f.row(0, 'b4')
                f.row(1, 'b3')
                f.put(0, 0, 'b5')
                f.put(1, 0, 'b5')
            elif f.side == 'up':
                f.fill('b4')
    miss = S.missing()
    assert not miss, miss
    save(S.img, 'hivis_band.png')
    save(S.glow, 'hivis_band_glow.png')


# --------------------------------------------------------------------------------------------- the Executive Shades
def shades():
    S = P.Sheet(os.path.join(HERE, 'ghast_shades.bbmodel'))
    for n in S.names('lens'):
        for f in S.faces(n):
            if f.side != 'north':
                f.fill('r0')
                continue
            # smoked lens: a darker field, its top cells a step up, one glint cell up and to the left
            f.by_world(lambda c, r, x, y, z: 'r2' if y > 44 else 'r1')
            if n.startswith('lens_') and not n.startswith('lens_low'):
                for c, r in f.each():
                    x, y, z = f.world(c, r)
                    inner = abs(x)
                    if 18 <= inner < 22 and 42 <= y < 44:
                        f.put(c, r, 'x2')
                    elif 14 <= inner < 18 and 40 <= y < 42:
                        f.put(c, r, 'r3')
    for f in S.faces('brow'):
        f.fill('r0')
        if f.side == 'north':
            f.by_world(lambda c, r, x, y, z: 'r2' if y > 48 else 'r1')
        elif f.side == 'up':
            f.fill('r3')
    for n in S.names('arm_'):
        for f in S.faces(n):
            f.by_world(lambda c, r, x, y, z: 'r2' if y > 46 else 'r0')
    for f in S.faces('bridge'):
        f.fill('b3')
        if f.side == 'north':
            f.row(0, 'b5')
            f.row(1, 'b4')
            f.row(f.H - 1, 'b1')
    miss = S.missing()
    assert not miss, miss
    save(S.img, 'ghast_shades.png')


# --------------------------------------------------------------------------------------------- the Team Lead's tie
def tie():
    S = P.Sheet(os.path.join(HERE, 'ghast_tie.bbmodel'))
    # management navy with a thin lighter stripe running down to the right, one cell in five
    for n in S.names('blade_'):
        for f in S.faces(n):
            if f.side in ('north', 'south'):
                f.by_world(lambda c, r, x, y, z: 'k3' if (cell(x) + cell(y)) % 5 == 0 else ('k2' if cell(x) == cell(-20) else 'k1'))
            else:
                f.fill('k0')
    for f in S.faces('knot'):
        f.fill('k1')
        if f.side in ('north', 'south'):
            f.by_world(lambda c, r, x, y, z: 'k2' if y > 10 else ('k0' if y < 6 else 'k1'))
        elif f.side == 'up':
            f.fill('k2')
        elif f.side == 'down':
            f.fill('k0')
    miss = S.missing()
    assert not miss, miss
    save(S.img, 'ghast_tie.png')


# --------------------------------------------------------------------------------------------- the Cargo Net
MESH = 6                         # the mesh's period in cells (12 px: about four diamonds across the bag)


def net():
    S = P.Sheet(os.path.join(HERE, 'cargo_net.bbmodel'))

    def mesh(c, r, x, y, z, side):
        # a diamond mesh: rope along both diagonals of a 6-cell (12 px) square, knots where they cross, the rest clear
        u = cell(x if side in ('north', 'south', 'up', 'down') else z)
        v = cell(y if side not in ('up', 'down') else z)
        a, b = (u + v) % MESH == 0, (u - v) % MESH == 0
        if a and b:
            return 'q1'
        if a:
            return 'q3'
        if b:
            return 'q2'
        return '.'

    for n in ('mesh', 'belly'):
        for f in S.faces(n):
            f.by_world(lambda c, r, x, y, z, s=f.side: mesh(c, r, x, y, z, s))
    for n in S.names('collar_'):
        for f in S.faces(n):
            # the collar rope: a twist (a lit cell every other one along it), shaded underneath
            f.by_world(lambda c, r, x, y, z: ('q3' if (cell(x) + cell(z)) % 2 == 0 else 'q2') if y > -45 else 'q1')
            if f.side == 'down':
                f.fill('q1')
    for n in S.names('knot_'):
        for f in S.faces(n):
            f.by_world(lambda c, r, x, y, z: 'q2' if y > -42 else 'q0')
            if f.side == 'up':
                f.fill('q3')
    for n in S.names('eye_'):
        for f in S.faces(n):
            f.fill('b2')
            if f.side == 'down':
                f.by_world(lambda c, r, x, y, z: 'b4' if (abs(x) >= 36 and abs(z) >= 36) else 'b3')
    miss = S.missing(clear_ok=('mesh', 'belly'))
    assert not miss, miss
    save(S.img, 'cargo_net.png')
    # the line: 4 px round, 8 px along, a twist running diagonally (repeats every 8 px of the line's length)
    line = Image.new('RGBA', (4, 8), (0, 0, 0, 0))
    twist = ['q3', 'q2', 'q1', 'q2']
    for y in range(8):
        for x in range(4):
            line.putpixel((x, y), P.rgba(twist[(x + y // 2) % 4]))
    save(line, 'cargo_net_line.png')


# --------------------------------------------------------------------------------------------- the Jar Booster Seat
def booster():
    S = P.Sheet(os.path.join(HERE, 'jar_booster.bbmodel'))
    for n in S.names('ring_'):
        for f in S.faces(n):
            f.fill('r1')
            if f.side in P.SIDES:
                f.row(0, 'b3')          # the brass lip
                f.row(f.H - 1, 'r0')
            elif f.side == 'up':
                # rubber, its outer pixel the brass lip
                f.by_world(lambda c, r, x, y, z: 'b4' if max(abs(x), abs(z)) > 7 else 'r2')
            elif f.side == 'down':
                f.fill('r0')
    for f in S.faces('back'):
        f.fill('r2')
        if f.side in ('north', 'south'):
            # quilted: a seam every 4 px across, buttons where the seams cross a stitched line at mid height
            for c, r in f.each():
                if c % 4 == 3:
                    f.put(c, r, 'r1')
            f.row(6, 'r1')
            for c in range(1, f.W, 4):
                f.put(c, 6, 'r3')
            f.row(0, 'r3')
            f.row(f.H - 1, 'r0')
    for f in S.faces('back_rail'):
        f.fill('b3')
        if f.side == 'up':
            f.fill('b4')
            f.put(1, 1, 'b5')
        elif f.side == 'down':
            f.fill('b1')
    for n in S.names('strap_'):
        for f in S.faces(n):
            f.fill('s1')
            # webbing: a stitched lighter line down its middle where it is 2 px wide
            if f.W >= 2 and f.side in ('up', 'east', 'west', 'north', 'south'):
                for c, r in f.each():
                    if r % 2 == 0 and c == f.W // 2:
                        f.put(c, r, 's2')
    for f in S.faces('buckle'):
        f.fill('b3')
        if f.side == 'up':
            f.rows(['b5 b4 b4 b3', 'b4 b0 b0 b2', 'b4 b0 b0 b2', 'b4 b0 b0 b2', 'b4 b0 b0 b2', 'b3 b2 b2 b1'])
    miss = S.missing()
    assert not miss, miss
    save(S.img, 'jar_booster.png')


# --------------------------------------------------------------------------------------------- the Tear Tracks
# The happy ghast's front face is pixels (32..64, 32..64) of its 128 x 128 sheet (the body box at texOffs 0,0 in a
# 64 x 64 layout, two pixels to a texel). Its closed eyes are the dark runs on face rows 10-11 (columns 6-11 and
# 20-25); under each the happy ghast keeps the stub of the plain ghast's tear track (d8cccc, rows 12-16, columns 8-9
# and 22-23). The tracks run those stubs on down to beside the smile's corners (row 23, columns 10 and 21), a fresh
# drop at the foot.
FACE = (32, 32)
TRACKS = ((8, 9), (22, 23))
LENGTHS = (3, 5, 8, 10)          # rows from row 12, for stages 0..3


def tears():
    for stage, n in enumerate(LENGTHS):
        img = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
        for cols in TRACKS:
            for i in range(n):
                r = 12 + i
                # lighter where it leaves the eye (the old stub), darker and wetter as it runs: it must read from 30 blocks
                key = 'a2' if i < 2 else ('a1' if i < 5 else 'a0')
                for c in cols:
                    img.putpixel((FACE[0] + c, FACE[1] + r), P.rgba(key))
            if stage == len(LENGTHS) - 1:
                # the drop: a darker 2 x 2 at the foot, a wet glint at its top left
                for dc in cols:
                    for dr in (22, 23):
                        img.putpixel((FACE[0] + dc, FACE[1] + dr), P.rgba('a0'))
                img.putpixel((FACE[0] + cols[0], FACE[1] + 22), P.rgba('a6'))
            else:
                # the running tear's head, a step darker than the track
                for c in cols:
                    img.putpixel((FACE[0] + c, FACE[1] + 12 + n - 1), P.rgba('a0'))
        save(img, 'tear_tracks_%d.png' % stage)


def _bytes(img):
    b = io.BytesIO()
    img.save(b, format='PNG')
    return b.getvalue()


def main():
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    band()
    shades()
    tie()
    net()
    booster()
    tears()
    check = '--check' in sys.argv
    bad = 0
    for name, img in sorted(OUT.items()):
        path = os.path.join(TEX, name)
        if check:
            same = os.path.exists(path) and hashlib.sha256(open(path, 'rb').read()).digest() == hashlib.sha256(_bytes(img)).digest()
            if not same:
                print('DIFF', name)
                bad += 1
        else:
            os.makedirs(TEX, exist_ok=True)
            with open(path, 'wb') as fh:
                fh.write(_bytes(img))
    print('%d sheets %s' % (len(OUT), 'checked' if check else 'written'))
    sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
