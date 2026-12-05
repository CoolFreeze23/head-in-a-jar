"""Paint a model's box-UV sheet by rules, every pixel from a palette key. No randomness anywhere.

Generalised from the paint libraries of a NeoForge/GeckoLib mod (the mecha painter's paintlib.py and the machine
kit's kitpaint.py). A painter script for one model imports this, reads the model's .bbmodel (read only: cube names,
sizes, positions, box-UV offsets), paints each part with a named construction, checks that no face was left
unpainted, and saves the PNG into the mod's textures. Then the PNG is adopted as `painted` (tex.py adopt), because
the script, not a pixel map, is its source.

    import sys; sys.path.insert(0, 'art/entity/ghast_looks/kit')
    import boxuv_paint as P
    P.use_palette('art/palette.json')            # default set; P.use_palette(path, 'B') for another set
    S = P.Sheet('art/machines/press/press.bbmodel')
    P.dark_part(S, 'plinth')                     # constructions take the sheet and a cube name
    P.small(S, 'knob', 'b', 3)
    for f in S.faces('body', P.SIDES):           # or work face by face
        P.body_by_height(f, 0, 12)
    miss = S.missing()                           # every face of every shipped cube painted? (stand-ins: by group)
    assert not miss, miss
    S.save('src/main/resources/assets/<modid>/textures/block/press.png')
    if S.has_glow(): S.save_glow('.../press_glowmask.png')

    python boxuv_paint.py MODEL.bbmodel --debug OUT.png   # a face-orientation test sheet (see debug_sheet)

Box-UV layout (Blockbench, GeckoLib and vanilla entity models agree): for a cube w x h x d at uv offset (u, v)
    up    (u+d,   v)    w x d        down  (u+d+w,  v)    w x d
    east  (u,     v+d)  d x h        north (u+d,    v+d)  w x h
    west  (u+d+w, v+d)  d x h        south (u+2d+w, v+d)  w x h
Side faces are addressed as seen from outside: column 0 at the viewer's left, row 0 at the top, so the strip
east | north | west | south runs continuously round the cube (Face.strip0 is a face's first column on that strip):
a stripe painted by strip column wraps the corners when the perimeter 2(w+d) is a multiple of its period.
Face.world(c, r) is the texel's centre in model space (pixels; Blockbench's model origin, front -Z, +X right), so
up and down faces (mirrored in UV) and coplanar faces of different cubes can be painted by world position and agree
pixel for pixel. CHECK ORIENTATION ON A DEBUG RENDER BEFORE PAINTING (debug_sheet + bbmodel_render).

Keys: 'b3' (alias: material letter + step, 0 darkest), 'b3h' (half step), 'b3@110' (alpha), '.' or None (clear).
"""
import argparse
import base64
import io
import json
import os

from PIL import Image

SIDES = ('east', 'north', 'west', 'south')
ALL = SIDES + ('up', 'down')
COL = {}


def use_palette(path, set_name=None):
    """Loads palette.json: COL maps alias ('b3', 'b3h') to hex for the chosen set (default: the file's default)."""
    with open(path, encoding='utf-8') as fh:
        pal = json.load(fh)
    s = set_name or pal['default']
    COL.clear()
    ramps = [(m['alias'], m[s]) for m in pal['house'].values()] + [(m['alias'], m['ramp']) for m in pal['shared'].values()]
    for letter, ramp in ramps:
        for i, h in enumerate(ramp):
            COL['%s%d' % (letter, i)] = h
        for i in range(len(ramp) - 1):
            a, b = ramp[i], ramp[i + 1]
            COL['%s%dh' % (letter, i)] = ''.join('%02x' % ((int(a[j:j + 2], 16) + int(b[j:j + 2], 16)) // 2)
                                                 for j in (0, 2, 4))
    return COL


def rgba(key):
    if key in ('.', '..', None):
        return (0, 0, 0, 0)
    a = 255
    if '@' in key:
        key, a = key.split('@')
        a = int(a)
    h = COL[key]
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def st(key, d):
    """'b3', +1 -> 'b4', clamped to the ramp ('b5', +1 -> 'b5'; 'b0', -1 -> 'b0')."""
    m, i = key[0], int(key[1:].rstrip('h'))
    j = max(0, i + d)
    while '%s%d' % (m, j) not in COL and j > 0:
        j -= 1
    return '%s%d' % (m, j)


# ================================================================================================ sheet and faces
def standin_cubes(bb, prefix='standin'):
    """Names of the cubes under a group whose name starts with `prefix` at any depth (bbkit's stand-in convention:
    the GROUP is named standin_*, its cubes may have any name)."""
    groups = {g['uuid']: g['name'] for g in bb.get('groups', [])}
    els = {e['uuid']: e for e in bb.get('elements', [])}
    out = set()

    def walk(nodes, inside):
        for n in nodes:
            if isinstance(n, str):
                if inside and n in els:
                    out.add(els[n]['name'])
            else:
                walk(n.get('children', []), inside or groups.get(n.get('uuid'), '').startswith(prefix))
    walk(bb.get('outliner', []), False)
    return out


class Sheet:
    def __init__(self, bbmodel, size=None):
        with open(bbmodel, encoding='utf-8') as fh:
            self.bb = json.load(fh)
        self.W, self.H = size or (self.bb['resolution']['width'], self.bb['resolution']['height'])
        self.cubes, self.loose, self.off_faces = {}, [], {}
        self.standins = standin_cubes(self.bb)    # names of cubes under a standin_* group: never on this sheet
        for e in self.bb['elements']:
            if e.get('type', 'cube') != 'cube' or e['name'] in self.standins:
                continue
            if all(f.get('texture') not in (0, '0') for f in e.get('faces', {}).values()):
                self.loose.append(e)          # drawn from another texture (or not at all): not on this sheet
                continue
            if 'uv_offset' not in e or not e.get('box_uv', self.bb.get('meta', {}).get('box_uv', True)):
                self.loose.append(e)          # per-face UV elements: not painted by these rules
                continue
            f, t = e['from'], e['to']
            sz = [max(1, int(round(abs(t[i] - f[i])))) for i in range(3)]
            if any(abs(abs(t[i] - f[i]) - sz[i]) > 1e-6 for i in range(3)):
                print('warning: %s has a non-integer size %s (T21: stretched texels)' %
                      (e['name'], [round(abs(t[i] - f[i]), 3) for i in range(3)]))
            self.cubes[e['name']] = dict(frm=[min(f[i], t[i]) for i in range(3)], w=sz[0], h=sz[1], d=sz[2],
                                         u=int(e['uv_offset'][0]), v=int(e['uv_offset'][1]))
            self.off_faces[e['name']] = {k for k, v in e.get('faces', {}).items() if v.get('texture') is None}
        self.img = Image.new('RGBA', (self.W, self.H), (0, 0, 0, 0))
        self.glow = Image.new('RGBA', (self.W, self.H), (0, 0, 0, 0))
        self.px, self.gx = self.img.load(), self.glow.load()

    def face(self, cube, side):
        return Face(self, cube, side)

    def faces(self, cube, sides=ALL):
        return [Face(self, cube, s) for s in sides]

    def names(self, prefix):
        return sorted(n for n in self.cubes if n.startswith(prefix))

    def missing(self, skip=(), clear_ok=()):
        """[(cube, side)] of faces with any clear texel. Clear on purpose (glass) goes in clear_ok.
        Stand-ins are found by their group (any ancestor group named standin*, bbkit's convention) and are never
        listed; skip is an extra tuple of cube-name prefixes to leave out. Faces switched off in the model (texture
        null, e.g. a crossed casing's second box top) are not counted."""
        out = []
        for n in self.cubes:
            if (skip and n.startswith(tuple(skip))) or n in clear_ok:
                continue
            off = self.off_faces.get(n, ())
            for f in self.faces(n):
                if f.side in off:
                    continue
                if any(self.px[f.x0 + c, f.y0 + r][3] == 0 for c, r in f.each()):
                    out.append((n, f.side))
        return out

    def has_glow(self):
        return self.glow.getbbox() is not None

    def save(self, path):
        os.makedirs(os.path.dirname(os.path.abspath(path)), exist_ok=True)
        self.img.save(path)
        return path

    def save_glow(self, path):
        """A GeckoLib glowmask: a copy of the sheet with every non-glowing pixel cleared (<texture>_glowmask.png)."""
        os.makedirs(os.path.dirname(os.path.abspath(path)), exist_ok=True)
        self.glow.save(path)
        return path


class Face:
    """One face of one cube; put(c, r, key) addresses it as seen from outside (c rightward, r downward)."""

    def __init__(self, sheet, cube, side):
        c = sheet.cubes[cube]
        self.s, self.cube, self.side, self.c = sheet, cube, side, c
        w, h, d, u, v = c['w'], c['h'], c['d'], c['u'], c['v']
        self.x0, self.y0, self.W, self.H = {
            'east': (u, v + d, d, h), 'north': (u + d, v + d, w, h), 'west': (u + d + w, v + d, d, h),
            'south': (u + 2 * d + w, v + d, w, h), 'up': (u + d, v, w, d), 'down': (u + d + w, v, w, d),
        }[side]
        self.strip0 = {'east': 0, 'north': d, 'west': d + w, 'south': 2 * d + w}.get(side)
        self.perim = 2 * (w + d)

    def put(self, c, r, key, glow=False):
        if key is None or not (0 <= c < self.W and 0 <= r < self.H):
            return
        x, y = self.x0 + c, self.y0 + r
        if 0 <= x < self.s.W and 0 <= y < self.s.H:
            self.s.px[x, y] = rgba(key)
            self.s.gx[x, y] = rgba(key) if glow else (0, 0, 0, 0)

    def get(self, c, r):
        return self.s.px[self.x0 + c, self.y0 + r]

    def each(self):
        for r in range(self.H):
            for c in range(self.W):
                yield c, r

    def fill(self, key, glow=False):
        for c, r in self.each():
            self.put(c, r, key, glow)

    def row(self, r, key, c0=0, c1=None):
        for c in range(c0, self.W if c1 is None else c1):
            self.put(c, r, key)

    def col(self, c, key, r0=0, r1=None):
        for r in range(r0, self.H if r1 is None else r1):
            self.put(c, r, key)

    def rows(self, lines, c0=0, r0=0):
        """A small hand-drawn patch: lines of space-separated keys, '-' leaves a texel alone."""
        for r, line in enumerate(lines):
            for c, k in enumerate(line.split()):
                if k != '-':
                    self.put(c0 + c, r0 + r, k)

    def world(self, c, r):
        """Centre of texel (c, r) in model space (pixels)."""
        x0, y0, z0 = self.c['frm']
        w, h, d = self.c['w'], self.c['h'], self.c['d']
        cx, cy = c + 0.5, r + 0.5
        return {'north': (x0 + w - cx, y0 + h - cy, z0), 'south': (x0 + cx, y0 + h - cy, z0 + d),
                'east': (x0 + w, y0 + h - cy, z0 + d - cx), 'west': (x0, y0 + h - cy, z0 + cx),
                'up': (x0 + w - cx, y0 + h, z0 + d - cy), 'down': (x0 + w - cx, y0, z0 + cy)}[self.side]

    def by_world(self, fn):
        """Paints every texel from fn(c, r, x, y, z) -> key (None leaves it)."""
        for c, r in self.each():
            x, y, z = self.world(c, r)
            self.put(c, r, fn(c, r, x, y, z))


# ================================================================================================ constructions
def fill(S, cube, key, sides=ALL):
    for f in S.faces(cube, sides):
        f.fill(key)


def rivet(f, c, r, lit, dark):
    """T18: a lit head and its shadow one texel below-right. Place in pairs or fours, 2 px in from the rim."""
    f.put(c, r, lit)
    f.put(c + 1, r + 1, dark)


def recess(S, cube, key='r0'):
    """A part that exists to be a hole, mouth, gap or groove: every face its material's darkest step (or r0)."""
    fill(S, cube, key)


def small(S, cube, m, field, bolt=False, top=None, bottom=None, sides=SIDES):
    """A small part (faces under 3 px, or about 4 px overall): each side face ONE tone (never a lit half and a dark
    half: that reads as a two-tone block or a barcode), top +1, underside -1, at most one bolt."""
    k = '%s%d' % (m, field)
    up, dn = top or st(k, 1), bottom or st(k, -1)
    for f in S.faces(cube, sides):
        f.fill(k)
        if bolt and f.W >= 2 and f.H >= 3:
            rivet(f, 0, 1, st(k, 2), dn)
    S.face(cube, 'up').fill(up)
    S.face(cube, 'down').fill(dn)


def rail(f, m='b', field=3):
    """A bar or plate edge seen from the side: row 0 ONE CONTINUOUS lit row (field+1; never dashes), the field, with
    3+ rows the last row field-2; the end columns a step down on faces 4+ wide (they turn away)."""
    k = '%s%d' % (m, field)
    lit, under, ends = st(k, 1), st(k, -2), st(k, -1)
    for c, r in f.each():
        end = c in (0, f.W - 1) and f.W >= 4
        if r == 0:
            key = k if end else lit
        elif r == f.H - 1 and f.H >= 3:
            key = st(under, -1) if end else under
        else:
            key = ends if end else k
        f.put(c, r, key)


def post(S, cube, m='b', field=3, foot=True):
    """A vertical rod 2 px square: every side one field tone (the renderer's face shading turns it), top +1, the last
    row field-2 where it meets what it stands on, underside field-2."""
    k = '%s%d' % (m, field)
    for f in S.faces(cube, SIDES):
        f.fill(k)
        if foot and f.H >= 4:
            f.row(f.H - 1, st(k, -2))
    S.face(cube, 'up').fill(st(k, 1))
    S.face(cube, 'down').fill(st(k, -2))


def lit_top(f, field, edge):
    """A top face: one field with the lit edge along its front (north, -z) and left (+x seen from the front) sides."""
    x0, _, z0 = f.c['frm']
    xmax = x0 + f.c['w']
    f.by_world(lambda c, r, x, y, z: edge if (z < z0 + 1 or x > xmax - 1) else field)


def polish(f, c0, r0, r1, key='b4', glint='b5'):
    """The brass polish band: 2 px wide at 45 degrees, rising to the right from (c0, r1-1) to row r0, its top pixel
    the glint. Once per face, faces 6+ wide, in the left half."""
    for i, r in enumerate(range(r1 - 1, r0 - 1, -1)):
        f.put(c0 + i, r, key)
        f.put(c0 + i + 1, r, key)
    f.put(c0 + (r1 - r0), r0, glint)


def plate(S, cube, m='b', field=3, band=True):
    """A slab (press plate, lid, tray): sides as rails, top a field with a lit front-left edge (one polish band on
    tops 6x6 or more), underside field-2."""
    k = '%s%d' % (m, field)
    for f in S.faces(cube, SIDES):
        rail(f, m, field)
    up = S.face(cube, 'up')
    lit_top(up, k, st(k, 1))
    if band and up.W >= 6 and up.H >= 6:
        polish(up, 2, 2, min(up.H - 1, 6), st(k, 1), st(k, 2))
    S.face(cube, 'down').fill(st(k, -2))


def dark_part(S, cube, m='s', field=1, lit_row=True):
    """Running gear, plinths, the dark mass: sides field with a field+1 top row, top field+1, underside field-1."""
    k = '%s%d' % (m, field)
    for f in S.faces(cube, SIDES):
        f.fill(k)
        if lit_row and f.H >= 2:
            f.row(0, st(k, 1))
    S.face(cube, 'up').fill(st(k, 1))
    S.face(cube, 'down').fill(st(k, -1))


def pole(S, cube, m='s', field=1, streaks=()):
    """A post 4+ px square: field, a lit arris COLUMN on the north and west faces only (a dark column too gives a
    barcode), placed streaks (side, c, r0, length) 3-5 px along it, a dark foot row."""
    k = '%s%d' % (m, field)
    for f in S.faces(cube, SIDES):
        f.fill(k)
        if f.side in ('north', 'west') and f.W >= 4:
            f.col(0, st(k, 1))
        f.row(f.H - 1, st(k, -1))
        for (side, c, r0, n) in streaks:
            if side == f.side:
                for i in range(n):
                    f.put(c, r0 + i, st(k, 1))
    S.face(cube, 'up').fill(st(k, 1))
    S.face(cube, 'down').fill(st(k, -1))


def body_by_height(f, y0, y1, m='e', field=2, bead=True):
    """A painted casing face, by world height over a body standing y0..y1 (so separate cubes of one body agree):
    top row the lit lip (field+1), a flat field (the detail sits in parts on it), and on bodies 7+ tall a lapped belt
    seam at the foot: y0+2 the bead (field+1), y0+1 the skirt in its shadow (field-1), y0 the base shadow line
    (field-2). 1 px faces take the field one step down."""
    k = '%s%d' % (m, field)
    tall = (y1 - y0) >= 7

    def key(c, r, x, y, z):
        if y > y1 - 1:
            return st(k, 1)
        if tall and bead and y0 + 2 < y < y0 + 3:
            return st(k, 1)
        if tall and y0 + 1 < y < y0 + 2:
            return st(k, -1)
        if y < y0 + 1:
            return st(k, -2) if tall else st(k, -1)
        return st(k, -1) if f.W == 1 else k
    f.by_world(key)


def inset(f, c0, r0, c1, r1, m='e', field=2):
    """T9's recessed inset (faces 10x8 or more): inside the rectangle the top row and left column in shadow (field-1),
    the bottom row and right column lit (field+1), the field inside."""
    k = '%s%d' % (m, field)
    for c in range(c0, c1):
        for r in range(r0, r1):
            f.put(c, r, st(k, -1) if (r == r0 or c == c0) else (st(k, 1) if (r == r1 - 1 or c == c1 - 1) else k))


def stripes(S, cube, sides=SIDES, a='w2', b='r1', phase=0):
    """Hazard stripes: 45 degrees, 2 px of a and 2 px of b, period 4 along the side strip, so they wrap the corners
    when 2(w+d) is a multiple of 4; the top row a step lighter. ONLY on moving parts with faces 4+ px wide; narrow
    faces alias into teeth or 'camouflage': use plain_band there."""
    for f in S.faces(cube, sides):
        for c, r in f.each():
            y = (f.strip0 + c + r + phase) % 4 < 2
            f.put(c, r, (st(a, 1) if y else st(b, 1)) if r == 0 else (a if y else b))


def plain_band(f, field='w2'):
    """A painted band on a static or narrow part: top row a step lighter, bottom row a step darker, flat field."""
    for c, r in f.each():
        f.put(c, r, st(field, 1) if r == 0 else (st(field, -1) if r == f.H - 1 and f.H >= 3 else field))


def clear_glass(f, lit='g3', dim='g2', streaks=True):
    """Clear glass, cutout (alpha 0/255): a 1 px frame, lit along top and left, dim along bottom and right, clear inside;
    two short shine streaks in opposite corners on faces 6x4 or more."""
    for c, r in f.each():
        f.put(c, r, lit if (r == 0 or c == 0) else (dim if (r == f.H - 1 or c == f.W - 1) else '.'))
    if streaks and f.W >= 6 and f.H >= 4:
        f.put(2, 2, lit); f.put(3, 1, lit)
        f.put(f.W - 3, f.H - 2, dim); f.put(f.W - 2, f.H - 3, dim)


def glass_window(f, lit='g3', dim='g2'):
    """Clear glass whose CONTENTS must show: only the lit top row and the two bottom corners, no streaks (a frame and
    streaks hid a machine's contents behind 34 of 60 pixels in the game)."""
    for c, r in f.each():
        f.put(c, r, lit if r == 0 else (dim if (r == f.H - 1 and c in (0, f.W - 1)) else '.'))


def liquid_side(f, m='l', bubbles=()):
    """An opaque liquid behind glass: top row lightest (the meniscus, step 3), body step 1 with one 1 px wavy band of
    step 2 two and three rows down, bottom row step 0; bubbles (c, r) in step 3."""
    for c, r in f.each():
        if r == 0:
            k = m + '3'
        elif r == f.H - 1 and f.H >= 3:
            k = m + '0'
        elif (r == 2 and f.H >= 5 and c % 4 in (0, 1)) or (r == 3 and f.H >= 6 and c % 4 in (2, 3)):
            k = m + '2'
        else:
            k = m + '1'
        f.put(c, r, k)
    for (c, r) in bubbles:
        if 0 < r < f.H - 1:
            f.put(c, r, m + '3')


def lamp_lens(S, cube, ramp='G', face='front', lit=True):
    """An indicator: the front 2x2 core steps 3 2 / 2 1 of a glow ramp (pale hued core, never ffffff), sides step 1,
    underside step 0; glowing when lit. Off = the same pixels in the ramp's two darkest steps (or dark glass)."""
    front = S.face(cube, 'north' if face == 'front' else face)
    keys = (['%s3 %s2' % (ramp, ramp), '%s2 %s1' % (ramp, ramp)] if lit else
            ['%s1 %s1' % (ramp, ramp), '%s1 %s0' % (ramp, ramp)])
    for r, line in enumerate(keys):
        for c, k in enumerate(line.split()):
            front.put(c, r, k, glow=lit)
    for f in S.faces(cube):
        if f.side != front.side:
            f.fill(ramp + ('1' if f.side != 'down' else '0'), glow=False)


# ================================================================================================ previews
def embed(bbmodel_in, png, bbmodel_out, texture_index=0, drop_hidden=True):
    """A working copy of a .bbmodel with `png` as its texture, for renders only. The headless renderer draws hidden
    groups, so (drop_hidden) their elements are removed from the copy; otherwise every state shows at once."""
    with open(bbmodel_in, encoding='utf-8') as fh:
        d = json.load(fh)
    buf = io.BytesIO()
    Image.open(png).save(buf, 'PNG')
    d['textures'][texture_index]['source'] = 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()
    if drop_hidden:
        vis = {g['uuid']: g.get('visibility', True) for g in d.get('groups', [])}
        drop = set()

        def walk(nodes, hidden):
            out = []
            for n in nodes:
                if isinstance(n, str):
                    (drop.add(n) if hidden else out.append(n))
                else:
                    h = hidden or not vis.get(n['uuid'], True)
                    n['children'] = walk(n.get('children', []), h)
                    out.append(n)
            return out
        d['outliner'] = walk(d.get('outliner', []), False)
        d['elements'] = [e for e in d['elements'] if e['uuid'] not in drop]
    os.makedirs(os.path.dirname(os.path.abspath(bbmodel_out)), exist_ok=True)
    with open(bbmodel_out, 'w', encoding='utf-8') as fh:
        json.dump(d, fh)
    return bbmodel_out


DEBUG = {'north': (220, 60, 60), 'south': (60, 60, 220), 'east': (60, 200, 60), 'west': (220, 200, 60),
         'up': (240, 240, 240), 'down': (40, 40, 40)}


def debug_sheet(S):
    """Each face a flat colour by side (north red, south blue, east green, west yellow, up white, down black) with
    its texel (0, 0) magenta and its last column cyan. Embed and render it: you then see which way each face's
    columns and rows run before painting anything by (c, r)."""
    for n in S.cubes:
        for f in S.faces(n):
            for c, r in f.each():
                col = (255, 0, 255) if (c, r) == (0, 0) else ((0, 255, 255) if c == f.W - 1 else DEBUG[f.side])
                x, y = f.x0 + c, f.y0 + r
                if 0 <= x < S.W and 0 <= y < S.H:
                    S.px[x, y] = col + (255,)
    return S


def write_mcmeta(png_path, frametime=None, frames=None, interpolate=False):
    """The .png.mcmeta of an animated strip (frames stacked top to bottom; frametime in ticks)."""
    anim = {}
    if frametime:
        anim['frametime'] = frametime
    if frames:
        anim['frames'] = frames
    if interpolate:
        anim['interpolate'] = True
    with open(png_path + '.mcmeta', 'w', encoding='utf-8') as fh:
        json.dump({'animation': anim}, fh, indent=1)
        fh.write('\n')


def main():
    ap = argparse.ArgumentParser(description='Box-UV painter helpers: write a face-orientation debug sheet.')
    ap.add_argument('bbmodel')
    ap.add_argument('--debug', required=True, help='output PNG for the orientation test sheet')
    ap.add_argument('--embed', help='also write a working copy of the model with the debug sheet embedded')
    a = ap.parse_args()
    S = debug_sheet(Sheet(a.bbmodel))
    S.save(a.debug)
    print('wrote', a.debug)
    if a.embed:
        print('wrote', embed(a.bbmodel, a.debug, a.embed))


if __name__ == '__main__':
    main()
