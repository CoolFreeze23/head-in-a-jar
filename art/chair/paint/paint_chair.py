"""Separation Chair (DOLORES): the painted texture sheet, placed pixel by pixel from house palette keys.

This script is the source of `textures/block/separation_chair.png` and its `_glowmask.png` (both adopted in the
texture manifest as `painted`). No randomness: every pixel comes from a rule written below, part by part.

    python -I art/chair/paint/paint_chair.py                 # writes the two PNGs into the mod assets
    python -I art/chair/paint/paint_chair.py --preview DIR   # also writes DIR/preview.png with the stand-ins in grey
    python -I art/chair/paint/paint_chair.py --debug DIR     # face-orientation test sheet (not for the mod)

It reads the cubes, sizes and box-UV offsets from `art/chair/separation_chair.bbmodel` (read only) and the colours
from `art/palette.json` (house set D).

The brass strip separates the dark plinth from the petrol vinyl. Ivory
ceramic and a copper cap frame the open centre. The signal and warning yellow remain
functional colours. Geometry, the scan line and all twelve lamp pixels keep their UVs.

Box-UV conventions used here (checked against the baked block model the integrator exported, and on renders):
side faces (east, north, west, south) are seen from outside with column 0 on the viewer's left and row 0 at the top;
the up face has column 0 at the cube's +X edge and row 0 at its +Z (south) edge, so painting by world position goes
through `top()` below.
"""
import argparse
import json
import os
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..', '..'))
BBMODEL = os.path.join(ROOT, 'art', 'chair', 'separation_chair.bbmodel')
PALETTE = os.path.join(ROOT, 'art', 'palette.json')
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'headinajar', 'textures', 'block')
W, H = 256, 128

# ------------------------------------------------------------------------------------------ palette

with open(PALETTE, encoding='utf-8') as fh:
    _pal = json.load(fh)
COL = {}
for _name, _m in _pal['house'].items():
    for _i, _h in enumerate(_m[_pal['default']]):
        COL['%s%d' % (_m['alias'], _i)] = _h
for _name, _m in _pal['shared'].items():
    for _i, _h in enumerate(_m['ramp']):
        COL['%s%d' % (_m['alias'], _i)] = _h


def rgba(key):
    """'e3' or 'e3@110' -> (r, g, b, a)."""
    a = 255
    if '@' in key:
        key, a = key.split('@')
        a = int(a)
    h = COL[key]
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


# ------------------------------------------------------------------------------------------ cubes and faces

with open(BBMODEL, encoding='utf-8') as fh:
    _bb = json.load(fh)
CUBES = {}
for _e in _bb['elements']:
    if _e.get('type', 'cube') != 'cube':
        continue
    _f, _t = _e['from'], _e['to']
    _sz = [int(round(abs(_t[i] - _f[i]))) for i in range(3)]
    _uv = _e.get('uv_offset') or [0, 0]
    CUBES[_e['name']] = dict(frm=[min(_f[i], _t[i]) for i in range(3)], w=_sz[0], h=_sz[1], d=_sz[2],
                             u=int(_uv[0]), v=int(_uv[1]))

img = Image.new('RGBA', (W, H), (0, 0, 0, 0))
glow = Image.new('RGBA', (W, H), (0, 0, 0, 0))
PX, GX = img.load(), glow.load()


class Face:
    """One face of one cube. f(c, r) addresses it as seen from outside: c to the viewer's right, r downward."""

    def __init__(self, cube, side):
        c = CUBES[cube]
        w, h, d, u, v = c['w'], c['h'], c['d'], c['u'], c['v']
        self.cube, self.side = cube, side
        self.x0, self.y0, self.W, self.H = {
            'east': (u, v + d, d, h),
            'north': (u + d, v + d, w, h),
            'west': (u + d + w, v + d, d, h),
            'south': (u + 2 * d + w, v + d, w, h),
            'up': (u + d, v, w, d),
            'down': (u + d + w, v, w, d),
        }[side]

    def put(self, c, r, key, lit=False):
        if not (0 <= c < self.W and 0 <= r < self.H):
            return
        x, y = self.x0 + c, self.y0 + r
        if 0 <= x < W and 0 <= y < H:
            PX[x, y] = rgba(key)
            GX[x, y] = rgba(key) if lit else (0, 0, 0, 0)

    def fill(self, key, lit=False):
        for r in range(self.H):
            for c in range(self.W):
                self.put(c, r, key, lit)

    def row(self, r, key, c0=0, c1=None):
        for c in range(c0, self.W if c1 is None else c1):
            self.put(c, r, key)

    def col(self, c, key, r0=0, r1=None):
        for r in range(r0, self.H if r1 is None else r1):
            self.put(c, r, key)

    def rows(self, keys):
        """keys: list of strings, one per row; each string is space-separated keys, one per column."""
        for r, line in enumerate(keys):
            for c, k in enumerate(line.split()):
                if k != '-':
                    self.put(c, r, k)


def faces(cube, sides=('east', 'north', 'west', 'south', 'up', 'down')):
    return [Face(cube, s) for s in sides]


def top(cube, side='up'):
    """The up (or down) face addressed by world position: t(x, z, key) with x, z the integer pixel coordinates of the
    texel's low corner in model space (Blockbench, chair facing -Z). Returns (put, xs, zs)."""
    c = CUBES[cube]
    f = Face(cube, side)
    x0, z0 = int(c['frm'][0]), int(c['frm'][2])
    xmax, zmax = x0 + c['w'] - 1, z0 + c['d'] - 1

    def put(x, z, key, lit=False):
        if side == 'up':
            f.put(xmax - x, zmax - z, key, lit)
        else:
            f.put(xmax - x, z - z0, key, lit)

    return put, range(x0, xmax + 1), range(z0, zmax + 1)


# ------------------------------------------------------------------------------------------ shared recipes

SIDES = ('east', 'north', 'west', 'south')


def block(cube, mat, field, hi, lo, glint=None, sides=SIDES):
    """Small parts: the top row one step lit, the bottom row and (on faces 3+ px wide) the right column dark, the field
    between; one glint pixel at the top-left of the north and west faces when they are 3+ px wide. No lit patches."""
    for f in faces(cube, sides):
        for r in range(f.H):
            for c in range(f.W):
                k = field
                if f.H > 1 and r == f.H - 1:
                    k = lo
                elif f.W >= 3 and c == f.W - 1:
                    k = lo
                elif r == 0:
                    k = hi
                f.put(c, r, mat + str(k))
        if glint is not None and f.side in ('north', 'west') and f.W >= 3:
            f.put(0, 0, mat + str(glint))


def shade_top(cube, mat, field, nw, se, glint=None):
    """An up face: field, the north and west edges one step up, the south and east edges darker."""
    put, xs, zs = top(cube)
    for x in xs:
        for z in zs:
            k = field
            if z == zs[0] or x == xs[0]:
                k = nw
            if z == zs[-1] or x == xs[-1]:
                k = se
            put(x, z, mat + str(k))
    if glint is not None:
        put(xs[0], zs[0], mat + str(glint))


def plain(cube, key, sides=('down',)):
    for f in faces(cube, sides):
        f.fill(key)


def brass(cube, sides=SIDES, top_too=True, down='b1'):
    """The house brass recipe (style guide 1.4): field b3, lit top row b4, a 1 px b1 rim along the bottom and right,
    on faces 6+ px wide one diagonal polish band (2 px, b4) with b5 at its upper end."""
    for f in faces(cube, sides):
        for r in range(f.H):
            for c in range(f.W):
                k = 'b3'
                dark = 'b1' if f.H >= 3 else 'b2'   # on 1-2 px faces a b1 row would split the part in half
                if f.H > 1 and r == f.H - 1:
                    k = dark
                elif f.W >= 3 and c == f.W - 1:
                    k = dark if f.H > 1 else 'b2'
                elif r == 0:
                    k = 'b5' if f.H > 1 else 'b3'
                f.put(c, r, k)
        if f.W >= 6:
            c0 = 2
            if f.H == 1:
                f.put(c0, 0, 'b5')
                f.put(c0 + 1, 0, 'b4')
            else:
                for r in range(f.H - 1):
                    f.put(c0 + (f.H - 2 - r), r, 'b4')
                    f.put(c0 + (f.H - 2 - r) + 1, r, 'b4')
                f.put(c0 + f.H - 2, 0, 'b5')
        elif f.side in ('north', 'west') and f.W >= 2:
            f.put(0, 0, 'b5')
    if top_too:
        shade_top(cube, 'b', 3, 5, 1)
    plain(cube, down)


def brushed_column(f, light, dark, streaks=(), bands=()):
    """Tall 2 px faces (mast, rails, rods): one field tone across the face (a lit-left/dark-right column pair was
    tried and read as pinstripes once the four faces sat side by side); streaks are (col, r0, r1, key) runs of an
    adjacent step, 3-8 px long; bands are (r0, key0, key1) from that row down (darkening toward the foot; key1 is
    kept for the call signature and ignored)."""
    for r in range(f.H):
        k0, k1 = light, dark
        for b in bands:
            if r >= b[0]:
                k0, k1 = b[1], b[2]
        for c in range(f.W):
            f.put(c, r, k0)
    for c, r0, r1, k in streaks:
        for r in range(r0, r1):
            f.put(c, r, k)


# ------------------------------------------------------------------------------------------ the parts

def paint_base():
    for n in ('foot_fl', 'foot_fr', 'foot_bl', 'foot_br'):
        plain(n, 'r1', SIDES)
        plain(n, 'r2', ('up',))
        plain(n, 'r0')
    Face('foot_fl', 'north').put(1, 0, 'r3')   # wear on one exposed toe

    # The frame is painted steel. The raised front lip wears through to bare metal near the footrest.
    for f in faces('plinth', SIDES):
        f.fill('s2')
        f.row(0, 's3', 0, 3)
        f.row(0, 's1', 11)
    Face('plinth', 'north').row(0, 's4', 2, 4)
    put, xs, zs = top('plinth')
    for x in xs:
        for z in zs:
            k = 's0'     # contact shadow of the pedestal
            if z == -7 or x == -7:
                k = 's3'
            elif z == -6 or x == -6:
                k = 's2'
            elif z >= 3 or x >= 5:
                k = 's1'
            put(x, z, k)
    for x in (-6, 5):
        put(x, -6, 's4')
        put(x + 1, -5, 's0')
    plain('plinth', 's0')
    plain('pedestal', 's0', SIDES + ('up', 'down'))

    brass('seat_trim')
    plain('seat_trim', 'b1', ('up',))
    for f in faces('seat_trim', SIDES):
        f.put(0, 0, 'b2')
        f.put(f.W - 1, 0, 'b1')

    # Upholstery. Two stitched channels continue from the inset pad down to the front piping.
    # A short broken reflection follows the bolt of vinyl. Keep the darker rear half in the
    # backrest's shadow, with the lip at the front of the cushion catching the overhead lamp.
    put, xs, zs = top('seat')
    for x in xs:
        for z in zs:
            k = 't1'
            if x in (-7, -3, 2, 6) or z == 1:
                k = 't0'
            elif z == -7 or (x in (-6, -2, 3) and z in (-6, -5, -4)):
                k = 't2'
            put(x, z, k)
    for x, z in ((3, -7), (4, -7), (0, -6), (1, -6), (0, -5), (-1, -5)):
        put(x, z, 't3' if z == -7 else 't2')
    for f in faces('seat', SIDES):
        f.row(0, 't1')
        f.row(1, 't0')
    Face('seat', 'north').rows([
        't1 t2 t2 t1 t0 t1 t2 t1 t1 t0 t1 t1 t1 t0',
        't0 t0 t0 t0 r1 t0 t0 t0 t0 r1 t0 t0 t0 t0',
    ])
    plain('seat', 'r1')

    # Cast rubber footplate. Two worn ribs and a recessed channel between the brass end caps.
    put, xs, zs = top('footrest')
    for x in xs:
        for z in zs:
            k = {-8: 'r1', -9: 'r3', -10: 'r1', -11: 'r3', -12: 'r2'}[z]
            if x in (-7, 6):
                k = 's2'
            elif x in (-6, 5):
                k = 's0'
            put(x, z, k)
    for x in (2, 3, -4):
        put(x, -11, 's2')
    for f in faces('footrest', SIDES):
        f.fill('s0')
        f.put(0, 0, 'b3')
        f.put(f.W - 1, 0, 'b2')
    plain('footrest', 'r0')

    block('footrest_strut', 's', 2, 3, 1)
    plain('footrest_strut', 's2', ('up',))
    plain('footrest_strut', 's1')


def paint_backrest():
    # Face-on inset, 14 x 12. Three raised panels and two stitched channels
    # pinched at their ends. Ivory piping stays narrow so the petrol field is visible from far away.
    Face('backrest', 'north').rows([
        'e4 e3 e3 e3 e3 e3 e3 e3 e3 e3 e3 e3 e3 e2',
        'e4 e1 t0 t0 t0 t0 t0 t0 t0 t0 t0 t0 e1 e2',
        'e4 t0 t2 t2 t2 t2 t2 t2 t2 t2 t2 t1 t0 e2',
        'e4 t0 t2 t3 t1 t2 t2 t1 t2 t1 t2 t1 t0 e2',
        'e4 t0 t2 t1 t1 t1 t1 t1 t1 t1 t1 t1 t0 e2',
        'e3 t0 t1 t1 t0 t0 t1 t1 t1 t0 t0 t1 t0 e2',
        'e3 t0 t1 t1 t0 t2 t1 t1 t1 t0 t2 t1 t0 e2',
        'e3 t0 t2 t1 t1 t1 t1 t1 t1 t1 t1 t1 t0 e2',
        'e3 t0 t1 t1 t0 t0 t1 t1 t1 t0 t0 t1 t0 e1',
        'e3 t0 t1 t1 t0 t2 t1 t1 t1 t0 t2 t1 t0 e1',
        'e2 t0 t0 t0 r1 t0 t0 t0 t0 r1 t0 t0 t0 e1',
        'e1 r1 r1 r1 r1 r1 r1 r1 r1 r1 r1 r1 r1 e1',
    ])

    # The rear service hatch has a recessed nameplate. The spine occupies the top four
    # rows. A diagonal brass mark echoes the stamp on the front of the hood.
    b = Face('backrest', 'south')
    b.fill('e3')
    b.row(0, 'e2')
    b.col(0, 'e4')
    b.col(13, 'e2')
    b.row(11, 'e1')
    for c in (5, 8):
        b.col(c, 'e2', 0, 4)
    for r, row in enumerate((
        'e2 e2 e2 e2 e2 e2 e2 e2 e2 e2',
        'e2 b5 b4 b4 b4 b4 b4 b4 b3 e1',
        'e2 b3 t0 t0 t0 b4 b4 t0 b2 e1',
        'e2 b3 t0 t0 b3 b4 t0 t0 b2 e1',
        'e2 b3 t0 b3 b3 t0 t0 t0 b2 e1',
        'e2 b2 b1 b1 b1 b1 b1 b1 b1 e1',
        'e4 e4 e4 e4 e4 e4 e4 e4 e4 e3',
    ), start=4):
        for c, k in enumerate(row.split(), start=2):
            b.put(c, r, k)
    for side in ('east', 'west'):
        s = Face('backrest', side)
        s.fill('e3')
        s.row(0, 'e2')
        s.col(0 if side == 'west' else 2, 'e4', 1, 6)
        s.row(10, 'e2')
        s.row(11, 'e1')
    plain('backrest', 'e3', ('up',))
    plain('backrest', 'e1')

    brass('backrest_cap', top_too=False)
    put, xs, zs = top('backrest_cap')
    for x in xs:
        for z in zs:
            put(x, z, {2: 'b4', 3: 'b3', 4: 'b1'}[z])
    for x, z in ((-4, 2), (-3, 2), (-5, 3), (-4, 3)):
        put(x, z, 'b5' if z == 2 else 'b4')

    # Copper saddle between the pad and the rear armature.
    for f in faces('spine', SIDES):
        f.fill('c3')
        f.row(0, 'c6')
        f.row(3, 'c1')
        f.row(4, 'b1')
    shade_top('spine', 'c', 5, 7, 2)
    plain('spine', 'b0')


def paint_mast():
    for n in ('mast_foot', 'mast_bracket', 'post_bracket', 'rail_cap'):
        brass(n)

    # Petrol motor housing carries a bare steel sliding rail. Copper collar below the pivot,
    # rubbed metal at its foot. Keep the collars away from the lift's exposed rack.
    for f in faces('mast', SIDES):
        f.fill('t1')
        f.row(0, 'b1')
        f.row(1, 'c5')
        f.row(2, 'c2')
        f.row(3, 't0')
        f.col(0, 't2', 4, 9)
        f.col(1, 't0', 17, 22)
        f.row(22, 'b1')
        f.row(23, 'c5')
        f.row(24, 'c2')
        f.row(25, 's1')
        f.row(26, 's0')
    Face('mast', 'west').put(0, 21, 's3')
    shade_top('mast', 's', 3, 4, 2)
    plain('mast', 's1')

    # The sliding rail has a recessed rack on its front and back.
    for f in faces('lift_rail', SIDES):
        brushed_column(f, 's3', 's3', streaks=((0, 2, 6, 's4'),), bands=((9, 's2', 's2'),))
        f.row(0, 's4')
        if f.side in ('north', 'south'):
            for r in range(1, f.H):
                f.put(1, r, 's3' if r % 3 == 1 else 's1')
    shade_top('lift_rail', 's', 3, 4, 2)
    plain('lift_rail', 's1')

    for f in faces('pivot_pin', SIDES):
        f.rows(['s3 s2', 's2 s1'])
    shade_top('pivot_pin', 's', 3, 4, 2)
    plain('pivot_pin', 's1')


def paint_hood():
    block('beam', 'e', 3, 4, 1, glint=5)
    shade_top('beam', 'e', 4, 5, 3)
    plain('beam', 'e1')

    # Ivory ceramic housing. A stamped petrol badge faces the patient and the
    # exhaust slots turn the corners, leaving a continuous unbroken upper bevel.
    for f in faces('dome', SIDES):
        f.fill('e3')
        f.row(0, 'e4')
        f.row(2, 'e2')
        f.row(0, 'e5', 1, 3)
        f.put(f.W - 1, 1, 'e2')
        for c in (2, 5, 8):
            f.row(1, 's1', c, c + 2)
    Face('dome', 'north').rows([
        'e4 e5 e5 e4 t1 t1 t1 b4 e4 e4 e4 e3',
        'e4 e3 e3 e3 t1 t0 b4 t0 e3 e3 e3 e2',
        'e3 e2 e2 e2 t0 b3 t0 t0 e2 e2 e2 e1',
    ])
    put, xs, zs = top('dome')
    for x in xs:
        for z in zs:
            k = 'e4'
            if z == -6 or x == -6:
                k = 'e5'
            if z == 5 or x == 5:
                k = 'e3'
            if (-4 <= x <= 4 and z == 4) or (-4 <= z <= 4 and x == 4):
                k = 'e1'   # the raised copper cap casts its own shadow
            put(x, z, k)
    put, xs, zs = top('dome', 'down')
    for x in xs:
        for z in zs:
            put(x, z, 'e1' if (z in (-6, 5) or x in (-6, 5)) else 'r2')
    for x in (-1, 0):
        for z in (-5, -4, 3, 4):
            put(x, z, 'r0')
    for z in (-1, 0):
        for x in (-5, -4, 3, 4):
            put(x, z, 'r0')

    # The cap is copper folded under a brass flange. The dark middle beneath
    # the sparking terminal reads as a socket even on a high-angle inventory view.
    for f in faces('dome_cap', SIDES):
        f.rows(['c5 c7 c6 c4 c4 c4 c3 c2'])
    Face('dome_cap', 'up').rows([
        'b2 b2 b2 b2 b2 b2 b2 b2',
        'b2 c1 c1 c1 c1 c1 c3 b3',
        'b2 c1 c4 b0 b0 c4 c5 b3',
        'b2 c1 b0 s2 s3 b0 c5 b3',
        'b2 c1 b0 s3 s5 b0 c6 b3',
        'b2 c1 c5 b0 b0 c6 c6 b3',
        'b2 c4 c5 c5 c6 c7 c7 b4',
        'b3 b3 b3 b3 b3 b4 b5 b4',
    ])
    plain('dome_cap', 'b1')

    # The exposed steel rods each end in a brass ferrule.
    for n in ('rod_l', 'rod_r'):
        for f in faces(n, SIDES):
            brushed_column(f, 's3', 's3', streaks=((0, 1, 4, 's4'),), bands=((6, 's2', 's2'),))
            f.row(0, 's1')
            f.row(f.H - 2, 'b3')
            f.row(f.H - 1, 'b1')
        shade_top(n, 's', 3, 4, 2)
        plain(n, 's1')

    # the scan ring: teal glass, opaque frame. Top lightest, bottom darkest; outer faces body t2 with two short
    # shine streaks at opposite ends; inner faces one step darker
    ring = {'ring_f': 'north', 'ring_b': 'south', 'ring_l': 'west', 'ring_r': 'east'}
    for n, outer in ring.items():
        for f in faces(n, SIDES):
            if f.W * f.H == 1:
                f.fill('t3')
                continue
            if f.side == outer:
                f.fill('t2')
                f.put(1, 0, 't4')
                f.put(2, 0, 't4')
                f.put(f.W - 3, 0, 't3')
                f.put(f.W - 2, 0, 't4')
            else:
                f.fill('t1')
        plain(n, 't4', ('up',))
        plain(n, 't0', ('down',))
    for f in faces('scan_sheet', ('up', 'down')):
        for r in range(f.H):
            for c in range(f.W):
                k = 't3@170' if r in (0, f.H - 1) or c in (0, f.W - 1) else 't1@110'
                f.put(c, r, k)
        for c in range(1, f.W - 1):
            f.put(c, 4, 't2@170')           # one bright scan line across the middle

    # claw plate (steel) and its yellow temple jaws, rubber pads on the inner faces
    block('claw_plate', 's', 3, 4, 1)
    shade_top('claw_plate', 's', 3, 4, 2)
    for f in faces('claw_plate', ('down',)):
        f.fill('s2')
        f.row(f.H - 1, 's1')
        f.col(f.W - 1, 's1')
    for n in ('jaw_l_top', 'jaw_r_top'):
        for f in faces(n, SIDES):
            f.rows(['w2 w2'])
        shade_top(n, 'w', 3, 3, 2)
        plain(n, 'w2')
    for n, inner in (('jaw_l_tip', 'east'), ('jaw_r_tip', 'west')):
        for f in faces(n, SIDES):
            for r in range(f.H):
                for c in range(f.W):
                    k = 'w2'
                    if r == 0:
                        k = 'w3'
                    elif r == f.H - 1:
                        k = 'w1'
                    f.put(c, r, k)
            if f.side == inner:
                f.rows(['w3 w3', 'w2 w2', 'r3 r3', 'r2 r2', 'r2 r2', 'r1 r1'])
        plain(n, 'w2', ('up',))
        plain(n, 'w1', ('down',))


def paint_barrier():
    # post: petrol enamel over a black kick band, so the yellow-and-black arm is the one striped thing on this side
    for f in faces('barrier_post', SIDES):
        brushed_column(f, 't1', 't1', streaks=((0, 2, 6, 't2'),), bands=((7, 't0', 't0'),))
        f.row(0, 's4')
        f.row(1, 's2')
        f.row(9, 'c4')
        f.row(10, 'r2')
        f.row(11, 'r1')
    shade_top('barrier_post', 's', 3, 4, 2)
    plain('barrier_post', 'r0')

    block('post_foot', 's', 2, 3, 1)
    shade_top('post_foot', 's', 2, 3, 1)
    plain('post_foot', 's1')

    # the signal backboard: matte black with steel visors. Keep copper away from the amber lens.
    for f in faces('lamp_plate', SIDES):
        f.fill('r0')
        if f.side == 'north':
            for r in (0, 3, 6):
                f.row(r, 's1')
                f.put(0, r, 's2')
            f.row(9, 'r1')
        else:
            f.row(0, 'r3')
    shade_top('lamp_plate', 'r', 2, 3, 1)
    plain('lamp_plate', 'r0')

    # lenses: colour only on the front face. Off = the ramp's two darkest steps (step 1 field, step 0 lower right),
    # so red, amber and green stay legible by day. Lit cap = steps 2 and 3 on its front, every front pixel glowing;
    # the cap's sides are housing (rubber), not lit.
    for n, m in (('lens_green', 'G'), ('lens_amber', 'A'), ('lens_red', 'R')):
        for f in faces(n, ('north',)):
            f.rows(['%s1 %s1' % (m, m), '%s1 %s0' % (m, m)])
        for f in faces(n, ('east', 'west', 'south', 'up', 'down')):
            f.fill('r1')
        cap = n.replace('lens_', 'lamp_') + '_lit'
        for f in faces(cap, ('north',)):
            for (c, r, k) in ((0, 0, 3), (1, 0, 2), (0, 1, 2), (1, 1, 2)):
                f.put(c, r, '%s%d' % (m, k), lit=True)
        for f in faces(cap, ('east', 'west', 'up', 'down', 'south')):
            f.fill('r1')
        plain(cap, 'r2', ('up',))

    # hub and counterweight: steel, the weight with a lit top edge
    for f in faces('barrier_hub', SIDES):
        f.rows(['s3 s2', 's2 s1'])
    shade_top('barrier_hub', 's', 3, 4, 2)
    plain('barrier_hub', 's1')
    for f in faces('counterweight', SIDES):
        f.rows(['s3 s3 s2', 't1 t1 t0', 't1 t1 t0', 's1 s1 s0'])
    shade_top('counterweight', 's', 2, 3, 1)
    plain('counterweight', 's0')

    # the arm: a level-crossing boom, banded across its length (yellow 4: yellow.2 field, yellow.3 top row, yellow.1
    # bottom row; black 3: rubber.1 with a rubber.3 top row), unbroken round all four faces
    Y, K = ['w3', 'w2', 'w2', 'w1'], ['r3', 'r1', 'r1']
    bands = Y + K + Y + K + ['w3', 'w2', 'w1']
    for f in faces('barrier_arm', SIDES):
        for r in range(f.H):
            for c in range(f.W):
                f.put(c, r, bands[r])
    plain('barrier_arm', 'w2', ('up',))
    plain('barrier_arm', 'w1', ('down',))

    # the rubber pad along the arm: ribs every third px with a lit line
    for f in faces('barrier_pad', SIDES):
        for r in range(f.H):
            f.put(0, r, ('r1', 'r3', 'r2')[r % 3])
    plain('barrier_pad', 'r2', ('up', 'down'))


def paint_curtain():
    """The privacy curtain hangs from its rail (the z = -3 edge) toward a hem (z = -9); its folds run along the hang,
    so on its big faces they are rows. Deployed, the rows become vertical folds."""
    # Two broad folds across the width (rows: crest 2, flank 1, trough 1), deepening toward the hem, under a heading
    # tape. (A version whose folds drifted a row partway down read as mottled stone, so the folds run straight.)
    upper = 'ccftccft'
    tone = {
        0: {'c': 'e4', 'f': 'e3', 't': 'e2'},
        1: {'c': 'e4', 'f': 'e3', 't': 'e2'},
        2: {'c': 'e4', 'f': 'e3', 't': 'e2'},
        3: {'c': 'e4', 'f': 'e3', 't': 'e2'},
        4: {'c': 'e4', 'f': 'e3', 't': 'e2'},
        5: {'c': 't2', 'f': 't1', 't': 't0'},    # woven petrol selvedge
    }
    for side in ('east', 'west'):
        f = Face('curtain', side)           # 6 x 8; east: col 0 at the rail; west: col 5 at the rail
        for r in range(8):
            for c in range(6):
                d = c if side == 'east' else 5 - c
                f.put(c, r, tone[d][upper[r]])
    for side in ('north', 'south'):
        f = Face('curtain', side)
        for r in range(8):
            f.put(0, r, {'c': 'e3', 'f': 'e2', 't': 'e1'}[upper[r]])
    for f in faces('curtain', ('up', 'down')):
        for r in range(f.H):
            f.put(0, r, 'e2')

    # brass rail: a rod, lit on its north and west faces, one glint
    for f in faces('curtain_rail', SIDES):
        lit = f.side in ('north', 'west')
        f.fill('b4' if lit else 'b3')
        f.put(0, 0, 'b5')
        f.put(0, f.H - 1, 'b1')
        if lit:
            f.put(0, 3, 'b5')
    plain('curtain_rail', 'b3', ('up', 'down'))


def paint_blade():
    # the hub is the yellow guard
    for f in faces('blade_hub', SIDES):
        f.rows(['w3 w3', 'w2 w2', 'w1 w1'])
    shade_top('blade_hub', 'w', 3, 3, 2)
    plain('blade_hub', 'w1')
    block('blade_shank', 's', 2, 3, 1)
    shade_top('blade_shank', 's', 3, 4, 2)
    plain('blade_shank', 's1')

    # the blade, the polished-steel recipe: a flat lit top plane, a hard bright cutting edge (north, z = 3) with a
    # darker grind line behind it, one 2 px glint, the back a step down; the edge face itself brightest
    for side in ('up', 'down'):
        put, xs, zs = top('blade', side)
        for x in xs:
            for z in zs:
                put(x, z, {3: 's5', 4: 's3', 5: 's4', 6: 's4', 7: 's4', 8: 's3'}[z])
        if side == 'up':
            put(6, 6, 's5')
            put(7, 6, 's5')
    f = Face('blade', 'north')
    f.fill('s5')
    f = Face('blade', 'south')
    f.fill('s2')
    plain('blade', 's3', ('east',))
    plain('blade', 's2', ('west',))
    for f in faces('blade_spine', SIDES):
        f.fill('s2')
        f.put(0, 0, 's3')
    plain('blade_spine', 's4', ('up',))
    plain('blade_spine', 's1', ('down',))


def paint_tray():
    # the dock tray: rubber, raised rim, yellow corner marks where the jar goes, a brass pull on its leading edge
    put, xs, zs = top('tray')
    for x in xs:
        for z in zs:
            k = 'r2'
            if z == -5 or x == -5:
                k = 'r3'
            if z == 4 or x == 4:
                k = 'r1'
            put(x, z, k)
    for (cx, cz, dx, dz) in ((-4, -4, 1, 1), (3, -4, -1, 1), (-4, 3, 1, -1), (3, 3, -1, -1)):
        put(cx, cz, 'w3')
        put(cx + dx, cz, 'w3')
        put(cx, cz + dz, 'w3')
    for f in faces('tray', SIDES):
        f.fill('r2')
        f.put(0, 0, 'r3')
        f.put(f.W - 1, 0, 'r1')
    f = Face('tray', 'west')
    f.rows(['- - - b5 b4 b3 b1'])
    plain('tray', 'r0')


def paint_debug():
    """Orientation test: every face a flat tone per side, its top-left texel red, its top row lighter."""
    tone = {'north': 'e4', 'south': 'e2', 'east': 's3', 'west': 's1', 'up': 'w3', 'down': 'r2'}
    for n in CUBES:
        if n.startswith('standin'):
            continue
        for f in faces(n):
            f.fill(tone[f.side])
            f.put(0, 0, 'R2')
    for n in ('dome', 'blade', 'seat', 'tray'):
        put, xs, zs = top(n)
        for x in xs:
            put(x, zs[0], 'G2')             # north edge of the up face green
        for z in zs:
            put(xs[0], z, 'A2')             # west edge amber


def paint_all():
    paint_base()
    paint_backrest()
    paint_mast()
    paint_hood()
    paint_barrier()
    paint_curtain()
    paint_blade()
    paint_tray()


def check():
    """Every painted cube face is covered; stand-ins left clear."""
    missing = []
    for n in CUBES:
        if n.startswith('standin'):
            continue
        for f in faces(n):
            for r in range(f.H):
                for c in range(f.W):
                    if PX[f.x0 + c, f.y0 + r][3] == 0:
                        missing.append((n, f.side))
                        break
                else:
                    continue
                break
    return sorted(set(missing))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--preview', help='also write DIR/preview.png with the stand-ins filled grey')
    ap.add_argument('--debug', help='write DIR/debug.png (orientation test) and nothing else')
    ap.add_argument('--out', default=OUT)
    a = ap.parse_args()
    if a.debug:
        paint_debug()
        img.save(os.path.join(a.debug, 'debug.png'))
        return 0
    paint_all()
    miss = check()
    if miss:
        sys.stderr.write('unpainted faces: %s\n' % miss)
        return 1
    img.save(os.path.join(a.out, 'separation_chair.png'))
    glow.save(os.path.join(a.out, 'separation_chair_glowmask.png'))
    if a.preview:
        pv = img.copy()
        p = pv.load()
        for n in CUBES:
            if n.startswith('standin'):
                for f in faces(n):
                    for r in range(f.H):
                        for c in range(f.W):
                            # the patient in flat grey; the jar stand-ins stay clear (in a single-clip render the
                            # tray is never out, so the jar would stand under the seat)
                            p[f.x0 + c, f.y0 + r] = (150, 150, 150, 255) if 'jar' not in n else (0, 0, 0, 0)
        pv.save(os.path.join(a.preview, 'preview.png'))
    print('wrote separation_chair.png and separation_chair_glowmask.png to %s' % a.out)
    return 0


if __name__ == '__main__':
    sys.exit(main())
