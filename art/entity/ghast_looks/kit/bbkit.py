"""bbkit: build a GeckoLib-format Blockbench .bbmodel from Python, headless, reproducibly.

Generalised from the model kit of a NeoForge 1.21.1 / GeckoLib 4.9.3 mod whose every model (machines, walking
machines, attachments, entities, a chair) was written by geometry scripts like this one. Standard library + Pillow.

What it gives a geometry script
  - Model: bones (groups with pivots and rest rotations), boxes (cubes), locators, hidden groups, stand-ins.
  - Group conventions (the exporters in bb_geo_export.py rely on them):
        static              baked parts (exported as a Java block model, never as GeckoLib bones)
        static/state_*      static parts drawn as separate blockstate parts (a lamp lens, a fluid level)
        standin_*           scale and content stand-ins (never exported; packed on their own texture 1 in the
                            .bbmodel, never on the shipped sheet, so they cannot grow it or be painted or measured)
        anything else       GeckoLib bones
  - Checks that stop the build: whole-pixel sizes >= 1, known material, rest height, bone budget, z-fighting
    (two same-facing faces on one plane overlapping inside one rigid frame). Warnings: flush joints between parts.
  - Box-UV packing on one sheet, one band of rows per material (the painter gets one area per material), or
    pinned to an existing painted layout (only new or grown cubes move).
  - A flat placeholder sheet, a labelled UV map, and the .bbmodel written in Blockbench 5.0 layout, LF line endings
    for a new file (newline='auto' keeps an existing file's ending; pass newline='\\n' once to convert a CRLF file).
    anim_clipkit.write_clips writes the same layout, so geometry and clip scripts can run in any order.
  - UUIDs from names (uuid5), so a rebuild keeps every animation bound to its bones and the file is reproducible.

Usage (a geometry script)
    import sys, os; sys.path.insert(0, 'art/entity/ghast_looks/kit'); import bbkit
    MATS = {'enamel': ('ddd5c3', 255), 'dsteel': ('42464f', 255), 'brass': ('d99a35', 255), 'stand': ('eba688', 255)}
    m = bbkit.Model('my_machine', materials=MATS, budget=6, tex_w=128, max_height=32)
    m.box('plinth', [-7, 2, -7], [7, 3, 7], 'dsteel')                 # parent defaults to 'static'
    m.bone('lid', [0, 14, 6])                                           # pivot on the hinge line
    m.box('lid_panel', [-6, 14, -6], [6, 15, 6], 'enamel', 'lid')
    m.locator('steam', [0, 15, 0], 'lid')
    m.group('standin_player', None); m.box('sp_body', [20, 12, -2], [28, 24, 2], 'stand', 'standin_player')
    m.write('art/my_machine/my_machine.bbmodel', pin_to=None)          # pin_to=<old .bbmodel> once painting started

Command line (inspect an existing file with the same checks)
    python bbkit.py check MODEL.bbmodel [--budget N] [--max-height PX] [--separate-roots] [--exempt 'pat1,pat2']
        --separate-roots  an attachment model: each root bone hangs at its own socket (compare within a root only)
        --exempt          cube-name patterns left out of the face checks (hidden donor cubes, '*_lit' glow caps)
    python bbkit.py uvmap MODEL.bbmodel OUT.png [--scale 3]

Coordinates: pixels, 16 to a block, origin at the block's (or entity's) bottom centre, y up, the model's front faces
-Z. A block spans x and z -8..8 (add 8 to x and z for a Java block model).
"""
import base64
import json
import math
import os
import sys
import uuid as uuidlib

NS = uuidlib.UUID('7a2d0c11-3b4e-4f60-8a1b-2c3d4e5f6a7b')   # any fixed namespace; change it per project if you like


def nid(model, kind, name):
    """Stable UUID for a node: the same name always gives the same id, so clips stay bound across rebuilds."""
    return str(uuidlib.uuid5(NS, '%s/%s/%s' % (model, kind, name)))


def num(v):
    v = round(float(v), 6)
    return int(v) if v == int(v) else v


# ---------------------------------------------------------------------------------------------------------------------
class Model:
    def __init__(self, name, materials, budget=12, tex_w=128, max_height=None, order=None, glass=('glass',)):
        """materials: {key: (hex, alpha)} placeholder colours (make the darks dark from the start).
        budget: maximum animated bones (static, state_*, standin_* not counted). max_height: rest height limit in px.
        order: material order on the sheet (default: the dict's order). glass: materials that never occlude."""
        self.name, self.mats, self.budget, self.tex_w, self.max_height = name, materials, budget, tex_w, max_height
        self.order = list(order or materials.keys())
        self.glass = set(glass)
        self.separate_roots = False   # True for attachment models whose root bones hang at different sockets
        self.bones = [('static', [0, 0, 0], None, None, {})]
        self.cubes = []          # (name, from, to, mat, parent, kw)
        self.locators = []       # (name, pos, parent)
        self.code = set()        # (bone, channel) driven by game code: never keyed by clips
        self._names = set()

    # -- nodes -----------------------------------------------------------------------------------------------------
    def bone(self, name, pivot, parent=None, rot=None, hidden=False, code=()):
        if any(b[0] == name for b in self.bones):
            sys.exit('%s: bone %s twice' % (self.name, name))
        self.bones.append((name, list(pivot), parent, list(rot) if rot else None, {'hidden': hidden}))
        for ch in code:
            self.code.add((name, ch))
        return name

    def group(self, name, parent='static', hidden=False):
        """A plain group: a state_* part under static, a hidden alternative, or a standin_* group (parent None)."""
        return self.bone(name, [0, 0, 0], parent, None, hidden)

    def box(self, name, f, t, mat, parent='static', part=None, off=(), **kw):
        """A cube from f to t (any corner order). part: boxes of one part are not flagged flush against each other.
        off: faces not drawn ('up', 'down', ...), e.g. the second of two crossed boxes. kw: inflate, origin, rotation."""
        if name in self._names:
            sys.exit('%s: cube %s twice' % (self.name, name))
        self._names.add(name)
        f, t = [min(f[i], t[i]) for i in range(3)], [max(f[i], t[i]) for i in range(3)]
        kw = dict(kw)
        kw['part'] = part or name
        kw['off'] = tuple(off)
        self.cubes.append((name, f, t, mat, parent, kw))
        return name

    def locator(self, name, pos, parent=None):
        self.locators.append((name, list(pos), parent))

    # -- queries ---------------------------------------------------------------------------------------------------
    def ancestors(self, g):
        par = {b[0]: b[2] for b in self.bones}
        out = []
        while g:
            out.append(g)
            g = par.get(g)
        return out

    def is_standin(self, g):
        return any(a.startswith('standin') for a in self.ancestors(g))

    def is_static(self, g):
        return 'static' in self.ancestors(g)

    def is_hidden(self, g):
        fl = {b[0]: b[4].get('hidden') for b in self.bones}
        return any(fl.get(a) for a in self.ancestors(g))

    def animated_bones(self):
        return [b[0] for b in self.bones if b[0] != 'static' and not self.is_static(b[0]) and not self.is_standin(b[0])]

    def frame(self, c):
        """The rigid frame a cube moves with: its bone, or 'static' for everything baked."""
        return 'static' if self.is_static(c[4]) else c[4]

    def rest_frame(self, c):
        """The nearest bone (the cube's own or an ancestor) with a rest rotation, or 'root'."""
        rot = {b[0]: b[3] for b in self.bones}
        anc = self.ancestors(c[4])
        for a in anc:
            if rot.get(a) and any(rot[a]):
                return a
        # an attachment's top-level bones (mount, mount_thigh, mount_shin) hang at different sockets in the game
        return anc[-1] if (self.separate_roots and anc) else 'root'

    def drawn(self):
        return [c for c in self.cubes if not self.is_standin(c[4]) and not self.is_hidden(c[4])]

    # -- checks ----------------------------------------------------------------------------------------------------
    def check(self, exempt=()):
        """exempt: cube names left out of the face checks (e.g. hidden 'donor' cubes the renderer draws scaled)."""
        errors, warns = [], []
        for name, f, t, mat, parent, kw in self.cubes:
            if self.is_standin(parent):
                continue                       # stand-ins copy other things' sizes (a scaled jar): never exported
            for i in range(3):
                s = t[i] - f[i]
                if abs(s - round(s)) > 1e-6 or s < 1 - 1e-6:
                    errors.append('%s: size %s is not a whole pixel >= 1' % (name, [t[j] - f[j] for j in range(3)]))
                    break
            if mat not in self.mats:
                errors.append('%s: unknown material %s' % (name, mat))
        drawn = [c for c in self.drawn() if c[0] not in exempt]
        if drawn and self.max_height is not None:
            top = max(c[2][1] for c in drawn)
            if top > self.max_height + 1e-6:
                errors.append('rest height %.2f px over %s' % (top, self.max_height))
        nb = len(self.animated_bones())
        if nb > self.budget:
            errors.append('%d animated bones against a budget of %d' % (nb, self.budget))
        occ = [c for c in self.cubes if not self.is_hidden(c[4]) and c[0] not in exempt]
        cop, flush = faces_check(drawn, occ, self.frame, self.glass, self.rest_frame)
        errors += ['coplanar overlap (z-fight): %s' % x for x in cop]
        warns += ['flush joint (same plane, touching, no step): %s' % x for x in flush]
        for w in warns:
            sys.stderr.write('  WARN %s\n' % w)
        for e in errors:
            sys.stderr.write('  ERROR %s\n' % e)
        if errors:
            sys.exit('%s: %d errors' % (self.name, len(errors)))
        sys.stderr.write('%s: checks passed (%d warnings), %d animated bones\n' % (self.name, len(warns), nb))
        return warns

    # -- output ----------------------------------------------------------------------------------------------------
    def write(self, path, png=None, check=True, keep_animations=True, pin_to=None, exempt=(), newline='auto',
              uvmap=True):
        """Write the placeholder PNG, the UV map and the .bbmodel. pin_to: an earlier .bbmodel whose layout has been
        painted against (every unchanged cube keeps its island). newline: 'auto' keeps the existing file's line
        ending (else LF), or '\\n' / '\\r\\n'."""
        if check:
            self.check(exempt)
        os.makedirs(os.path.dirname(os.path.abspath(path)), exist_ok=True)
        # stand-ins never reach the shipped sheet: they get their own small texture (texture 1) in the .bbmodel, so a
        # player stand-in cannot grow the sheet (a 64x64 sheet once grew to 64x176) or take paint, measures or islands
        cs = [c for c in self.cubes if not self.is_standin(c[4])]
        si = [c for c in self.cubes if self.is_standin(c[4])]
        if pin_to and os.path.exists(pin_to):
            offs, tex_h = pack_pinned(cs, self.tex_w, pin_to)
        else:
            offs, tex_h = pack(cs, self.tex_w, self.order)
        png = png or os.path.splitext(path)[0] + '_placeholder.png'
        draw(cs, offs, png, self.tex_w, tex_h, self.mats)
        if uvmap:
            draw_uvmap(cs, offs, png, os.path.splitext(path)[0] + '_uv.png')
        standins = None
        if si:
            # same width as the sheet, and at least its height: formats without per-texture UV size then map it right
            s_offs, s_h = pack(si, self.tex_w, self.order)
            s_h = max(s_h, tex_h)
            offs.update(s_offs)
            standins = (draw(si, s_offs, None, self.tex_w, s_h, self.mats), (self.tex_w, s_h))
        build(path, self, offs, png, (self.tex_w, tex_h), keep_animations, newline, standins)
        sys.stderr.write('%s: %d bones, %d cubes (%d drawn, %d stand-ins on their own texture), %d locators, '
                         'sheet %dx%d\n' % (self.name, len(self.bones), len(self.cubes), len(self.drawn()), len(si),
                                            len(self.locators), self.tex_w, tex_h))
        return offs


# ---------------------------------------------------------------------------------------------------------------------
# Face checks
# ---------------------------------------------------------------------------------------------------------------------
def _ext(c):
    """The box as drawn: from/to grown by its inflate."""
    k = c[5].get('inflate') or 0
    return [v - k for v in c[1]], [v + k for v in c[2]]


def _faces(c):
    name, _, _, mat, parent, kw = c
    f, t = _ext(c)
    out = []
    for ax, (lo, hi) in enumerate([('west', 'east'), ('down', 'up'), ('north', 'south')]):
        o = [i for i in range(3) if i != ax]
        rect = (f[o[0]], t[o[0]], f[o[1]], t[o[1]])
        if lo not in kw.get('off', ()):
            out.append((ax, -1, f[ax], rect))
        if hi not in kw.get('off', ()):
            out.append((ax, 1, t[ax], rect))
    return out


def _hidden(face, c, occluders, glass):
    """A face pressed against or buried in other opaque boxes is never seen; tested per 1 px cell of the face."""
    ax, sg, pl, r = face
    o = [i for i in range(3) if i != ax]
    occ = []
    for d in occluders:
        if d is c or d[3] in glass:
            continue
        f, t = _ext(d)
        if (f[ax] <= pl < t[ax]) if sg > 0 else (f[ax] < pl <= t[ax]):
            occ.append((f[o[0]], t[o[0]], f[o[1]], t[o[1]]))
    if not occ:
        return False
    u = r[0]
    while u < r[1] - 1e-9:
        uc = min(u + 0.5, (u + r[1]) / 2)
        v = r[2]
        while v < r[3] - 1e-9:
            vc = min(v + 0.5, (v + r[3]) / 2)
            if not any(a0 <= uc <= a1 and b0 <= vc <= b1 for a0, a1, b0, b1 in occ):
                return False
            v += 1
        u += 1
    return True


def faces_check(cubes, occluders=None, frame=None, glass=('glass',), rest=None):
    """Returns (z-fights, flush joints). A z-fight is two same-facing faces on one plane that overlap, between cubes of
    one rigid frame (or of different frames, for faces not hidden at rest). A face counts as hidden for the same-frame
    test only when boxes of its OWN frame cover it: a moving part tucked inside a static box at rest carries its faces
    into the open when it moves. A flush joint is two different parts whose same-facing faces lie on one plane and
    touch along an edge (no step, no gap: the painter has nowhere to put a dark).
    `rest(cube)` names its rest frame (the nearest bone with a rest rotation, or 'root'). Cubes are compared only
    within one rest frame, because a rotated bone's cubes are written in its unrotated modelling frame."""
    occ = occluders or cubes
    frame = frame or (lambda c: None)
    rest = rest or (lambda c: None)
    glass = set(glass)
    cop, flush, fs = [], [], []
    for c in cubes:
        occ_r = [d for d in occ if rest(d) == rest(c)]
        own = [d for d in occ_r if frame(d) == frame(c)]
        faces = _faces(c)
        fs.append((c, [f for f in faces if not _hidden(f, c, occ_r, glass)],
                   [f for f in faces if not _hidden(f, c, own, glass)]))

    def pairs(f1, f2):
        for (ax, sg, pl, r) in f1:
            for (ax2, sg2, pl2, r2) in f2:
                if ax != ax2 or sg != sg2 or abs(pl - pl2) > 1e-6:
                    continue
                yield min(r[1], r2[1]) - max(r[0], r2[0]), min(r[3], r2[3]) - max(r[2], r2[2])

    for i in range(len(fs)):
        ci, fi, gi = fs[i]
        for j in range(i + 1, len(fs)):
            cj, fj, gj = fs[j]
            if rest(ci) != rest(cj):
                continue
            same = frame(ci) == frame(cj)
            for ou, ov in pairs(gi if same else fi, gj if same else fj):
                if ou > 1e-6 and ov > 1e-6:
                    cop.append('%s / %s' % (ci[0], cj[0]))
            for ou, ov in pairs(fi, fj):
                if (ou > 1e-6 and abs(ov) < 1e-6) or (ov > 1e-6 and abs(ou) < 1e-6):
                    if ci[5].get('part') != cj[5].get('part') and not ({ci[3], cj[3]} & glass):
                        flush.append('%s / %s (%s %s)' % (ci[0], cj[0], ci[3], cj[3]))
    return sorted(set(cop)), sorted(set(flush))


# ---------------------------------------------------------------------------------------------------------------------
# Box-UV packing
# ---------------------------------------------------------------------------------------------------------------------
def size(c):
    return [abs(c[2][i] - c[1][i]) for i in range(3)]


def box_uv_wh(c):
    """A box-UV island is 2*(w+d) wide and d+h tall (Blockbench's layout)."""
    w, h, d = [max(1, round(s)) for s in size(c)]
    return 2 * (w + d), d + h


def pack(cs, tex_w, order):
    """Shelf-pack every island, one band of rows per material in `order`; height rounded up to 16."""
    offsets = {}
    x = y = shelf = 0
    mats = list(order) + sorted({c[3] for c in cs} - set(order))
    for mat in mats:
        items = sorted([c for c in cs if c[3] == mat], key=lambda c: (-box_uv_wh(c)[1], -box_uv_wh(c)[0], c[0]))
        if not items:
            continue
        if x:
            y += shelf
            x = shelf = 0
        for c in items:
            w, h = box_uv_wh(c)
            if w > tex_w:
                sys.exit('%s: island %d wide on a %d sheet' % (c[0], w, tex_w))
            if x + w > tex_w:
                y += shelf
                x = shelf = 0
            offsets[c[0]] = [x, y]
            x += w
            shelf = max(shelf, h)
    return offsets, max(16, int(math.ceil((y + shelf) / 16.0) * 16))


def pack_pinned(cs, tex_w, old_path):
    """Keep the painted layout of an earlier build: a cube found there by name whose island still fits keeps its
    corner; vanished cubes keep their space (their painted pixels stay); new or grown cubes take the first free space;
    the sheet grows (in steps of 16 rows) only if they do not fit."""
    with open(old_path, encoding='utf-8') as fh:
        old = json.load(fh)
    if old['resolution']['width'] != tex_w:
        sys.exit('pin: sheet width %d, earlier %d' % (tex_w, old['resolution']['width']))
    tex_h = old['resolution']['height']
    prev = {}
    for e in old['elements']:
        if e.get('type', 'cube') == 'cube' and 'uv_offset' in e:
            w, h, d = [max(1, round(abs(e['to'][i] - e['from'][i]))) for i in range(3)]
            prev[e['name']] = (e['uv_offset'], (2 * (w + d), d + h))
    offsets, placed, todo = {}, [], []
    for c in cs:
        w, h = box_uv_wh(c)
        if c[0] in prev and w <= prev[c[0]][1][0] and h <= prev[c[0]][1][1]:
            offsets[c[0]] = list(prev[c[0]][0])
            placed.append((prev[c[0]][0][0], prev[c[0]][0][1], prev[c[0]][1][0], prev[c[0]][1][1]))
        else:
            todo.append(c)
    for name, (off, (w, h)) in prev.items():
        if name not in offsets:
            placed.append((off[0], off[1], w, h))

    def free(x, y, w, h):
        return x + w <= tex_w and not any(x < px + pw and px < x + w and y < py + ph and py < y + h
                                          for px, py, pw, ph in placed)
    for c in sorted(todo, key=lambda c: -box_uv_wh(c)[1]):
        w, h = box_uv_wh(c)
        y = 0
        while True:
            hit = next((x for x in range(0, tex_w - w + 1) if free(x, y, w, h)), None)
            if hit is not None:
                break
            y += 1
        offsets[c[0]] = [hit, y]
        placed.append((hit, y, w, h))
        tex_h = max(tex_h, int(math.ceil((y + h) / 16.0) * 16))
        sys.stderr.write('  pinned layout: %s placed at %s\n' % (c[0], [hit, y]))
    return offsets, tex_h


def draw(cs, offsets, path, tex_w, tex_h, mats):
    from PIL import Image
    img = Image.new('RGBA', (tex_w, tex_h), (0, 0, 0, 0))
    px = img.load()
    for c in cs:
        w, h, d = [max(1, round(s)) for s in size(c)]
        ox, oy = offsets[c[0]]
        hexv, alpha = mats[c[3]]
        col = tuple(int(hexv[i:i + 2], 16) for i in (0, 2, 4)) + (alpha,)
        for rx, ry, rw, rh in [(ox + d, oy, w * 2, d), (ox, oy + d, 2 * (w + d), h)]:
            for yy in range(ry, ry + rh):
                for xx in range(rx, rx + rw):
                    if 0 <= xx < tex_w and 0 <= yy < tex_h:
                        px[xx, yy] = col
    if path is None:           # in memory (the stand-in texture is only embedded, never written as a file)
        import io
        buf = io.BytesIO()
        img.save(buf, 'PNG')
        return buf.getvalue()
    img.save(path)
    return path


def draw_uvmap(cs, offsets, png, out, scale=3):
    """The painter's map: every island outlined and named over the placeholder, enlarged."""
    from PIL import Image, ImageDraw
    base = Image.open(png).convert('RGBA')
    big = base.resize((base.width * scale, base.height * scale), Image.NEAREST)
    bg = Image.new('RGBA', big.size, (40, 42, 48, 255))
    bg.alpha_composite(big)
    d = ImageDraw.Draw(bg)
    for c in cs:
        w, h, dd = [max(1, round(s)) for s in size(c)]
        ox, oy = offsets[c[0]]
        d.rectangle([ox * scale, oy * scale, (ox + 2 * (w + dd)) * scale - 1, (oy + dd + h) * scale - 1],
                    outline=(255, 60, 200))
        d.text((ox * scale + 2, (oy + dd) * scale + 1), c[0], fill=(255, 255, 255))
    bg.save(out)


# ---------------------------------------------------------------------------------------------------------------------
# .bbmodel writer (Blockbench 5.0 layout, geckolib_model format, box UV)
# ---------------------------------------------------------------------------------------------------------------------
def box_faces(f, t, off, disabled=(), texture=0):
    w, h, d = [max(1, round(abs(t[i] - f[i]))) for i in range(3)]
    ox, oy = off
    tx = texture
    faces = {
        'north': {'uv': [ox + d, oy + d, ox + d + w, oy + d + h], 'texture': tx},
        'east': {'uv': [ox, oy + d, ox + d, oy + d + h], 'texture': tx},
        'south': {'uv': [ox + 2 * d + w, oy + d, ox + 2 * d + 2 * w, oy + d + h], 'texture': tx},
        'west': {'uv': [ox + d + w, oy + d, ox + 2 * d + w, oy + d + h], 'texture': tx},
        'up': {'uv': [ox + d + w, oy + d, ox + d, oy], 'texture': tx},
        'down': {'uv': [ox + d + 2 * w, oy, ox + d + w, oy + d], 'texture': tx},
    }
    for k in disabled:
        faces[k]['texture'] = None
    return faces


def _newline(path, newline):
    if newline != 'auto':
        return newline
    if os.path.exists(path):
        with open(path, 'rb') as fh:
            head = fh.read(4096)
        return '\r\n' if b'\r\n' in head else '\n'
    return '\n'


def build(path, m, uv_offsets, png_path, res, keep_animations=True, newline='auto', standins=None):
    """standins: (png bytes, (w, h)) of the stand-in texture, or None. Stand-in cubes' faces use texture 1."""
    groups, elements, children, gid = [], [], {None: []}, {}
    for name, pivot, parent, rot, flags in m.bones:
        u = nid(m.name, 'group', name)
        gid[name] = u
        groups.append({'uuid': u, 'name': name, 'origin': [num(x) for x in pivot],
                       'rotation': [num(x) for x in rot] if rot else [0, 0, 0], 'export': True,
                       'visibility': not flags.get('hidden'), 'mirror_uv': False, 'reset': False, 'color': 0,
                       'autouv': 0, 'shade': True, 'locked': False})
        children.setdefault(name, [])
        children.setdefault(parent, []).append(('g', name))
    for name, f, t, mat, parent, kw in m.cubes:
        u = nid(m.name, 'cube', name)
        e = {'uuid': u, 'name': name,
             'origin': [num(v) for v in kw.get('origin', [(f[i] + t[i]) / 2 for i in range(3)])], 'color': 0,
             'type': 'cube', 'from': [num(v) for v in f], 'to': [num(v) for v in t], 'box_uv': True,
             'uv_offset': list(uv_offsets[name]),
             'faces': box_faces(f, t, uv_offsets[name], kw.get('off', ()), 1 if m.is_standin(parent) else 0),
             'rescale': False, 'locked': False, 'light_emission': 0, 'render_order': 'default',
             'allow_mirror_modeling': True, 'autouv': 0, 'visibility': True}
        if kw.get('rotation'):
            e['rotation'] = [num(v) for v in kw['rotation']]
        if kw.get('inflate'):
            e['inflate'] = kw['inflate']
        elements.append(e)
        children.setdefault(parent, []).append(('e', u))
    for name, pos, parent in m.locators:
        u = nid(m.name, 'locator', name)
        elements.append({'uuid': u, 'name': name, 'type': 'locator', 'position': [num(v) for v in pos],
                         'rotation': [0, 0, 0], 'ignore_inherited_scale': False, 'visibility': True,
                         'locked': False})
        children.setdefault(parent, []).append(('e', u))

    def tree(name):
        out = []
        for kind, ref in children.get(name, []):
            out.append(ref if kind == 'e' else {'uuid': gid[ref], 'isOpen': False, 'children': tree(ref)})
        return out

    with open(png_path, 'rb') as fh:
        src = 'data:image/png;base64,' + base64.b64encode(fh.read()).decode()
    tex = {'path': '', 'name': os.path.basename(png_path), 'folder': '', 'namespace': '', 'id': '0',
           'width': res[0], 'height': res[1], 'uv_width': res[0], 'uv_height': res[1], 'particle': False,
           'use_as_default': False, 'layers_enabled': False, 'sync_to_project': '', 'render_mode': 'default',
           'render_sides': 'auto', 'frame_time': 1, 'frame_order_type': 'loop', 'frame_order': '',
           'frame_interpolate': False, 'visible': True, 'internal': True, 'saved': False,
           'uuid': nid(m.name, 'texture', 'sheet'), 'relative_path': '', 'source': src}
    textures = [tex]
    if standins:
        sw, sh = standins[1]
        textures.append(dict(tex, name='standins (not shipped)', id='1', width=sw, height=sh, uv_width=sw,
                             uv_height=sh, uuid=nid(m.name, 'texture', 'standins'),
                             source='data:image/png;base64,' + base64.b64encode(standins[0]).decode()))
    anims = []
    if keep_animations and os.path.exists(path):
        with open(path, encoding='utf-8') as fh:
            anims = json.load(fh).get('animations', [])
    model = {'meta': {'format_version': '5.0', 'model_format': 'geckolib_model', 'box_uv': True},
             'name': m.name, 'model_identifier': m.name, 'visible_box': [2, 2.5, 1],
             'resolution': {'width': res[0], 'height': res[1]}, 'elements': elements, 'groups': groups,
             'outliner': tree(None), 'textures': textures, 'animations': anims, 'variable_placeholders': '',
             'variable_placeholder_buttons': [], 'timeline_setups': [], 'unhandled_root_fields': {}}
    nl = _newline(path, newline)
    with open(path, 'w', encoding='utf-8', newline=nl) as fh:     # explicit newline: same bytes on every OS
        json.dump(model, fh, indent=1)
    return gid


# ---------------------------------------------------------------------------------------------------------------------
# Placing parts on faces: u runs along the face (x on north/south, z on east/west), v is y, d is the distance out
# from the face's plane (positive outward, negative into the body).
# ---------------------------------------------------------------------------------------------------------------------
def on_face(face, plane, u0, u1, v0, v1, d0, d1):
    if face == 'north':
        return [u0, v0, plane - d1], [u1, v1, plane - d0]
    if face == 'south':
        return [u0, v0, plane + d0], [u1, v1, plane + d1]
    if face == 'west':
        return [plane - d1, v0, u0], [plane - d0, v1, u1]
    if face == 'east':
        return [plane + d0, v0, u0], [plane + d1, v1, u1]
    raise ValueError(face)


RIM_NAMES = ('top', 'bot', 'u0', 'u1')
RIM_NAMES_OLD = ('t', 'b', 'l', 'r')     # before the rename: pass names=RIM_NAMES_OLD to keep an old painted layout


def rim(m, name, face, plane, u0, u1, v0, v1, mat, parent='static', width=1, depth=1, names=RIM_NAMES):
    """A raised frame of four strips round a rectangle on a face: the face inside it reads as a panel set back.
    One part, so its own corner joints are not flagged. The strips are <name>_top, _bot, _u0 (the u0 end) and _u1.
    They were once _t/_b/_l/_r; the model validator's mirror gate reads _l/_r as a left/right pair and warns that they do not
    mirror. A model painted against the old names keeps its islands with names=RIM_NAMES_OLD (the pinned packer
    matches cubes by name)."""
    w = width
    nt, nb, n0, n1 = names
    m.box(name + '_' + nt, *on_face(face, plane, u0, u1, v1 - w, v1, 0, depth), mat=mat, parent=parent, part=name)
    m.box(name + '_' + nb, *on_face(face, plane, u0, u1, v0, v0 + w, 0, depth), mat=mat, parent=parent, part=name)
    m.box(name + '_' + n0, *on_face(face, plane, u0, u0 + w, v0 + w, v1 - w, 0, depth), mat=mat, parent=parent,
          part=name)
    m.box(name + '_' + n1, *on_face(face, plane, u1 - w, u1, v0 + w, v1 - w, 0, depth), mat=mat, parent=parent,
          part=name)


def casing(m, name, x0, x1, z0, z1, y0, y1, mat, parent='static', step=1):
    """Two crossed boxes = a body with stepped (rounded-looking) vertical corners. The second box has no top or bottom
    face: they would z-fight the first box's."""
    m.box(name + '_a', [x0 + step, y0, z0], [x1 - step, y1, z1], mat, parent, part=name)
    m.box(name + '_b', [x0, y0, z0 + step], [x1, y1, z1 - step], mat, parent, part=name, off=('up', 'down'))


# ---------------------------------------------------------------------------------------------------------------------
# Command line: run the same checks on an existing file
# ---------------------------------------------------------------------------------------------------------------------
def load_model(path, budget=999, max_height=None):
    """Read a .bbmodel back into a Model (for checks). Cube rotations are ignored by the face checks."""
    with open(path, encoding='utf-8') as fh:
        d = json.load(fh)
    groups = {g['uuid']: g for g in d['groups']}
    els = {e['uuid']: e for e in d['elements']}
    mats = {}
    m = Model(d.get('name') or os.path.basename(path), mats, budget=budget, max_height=max_height,
              tex_w=d['resolution']['width'])
    m.bones = []

    def walk(nodes, parent):
        for n in nodes:
            if isinstance(n, str):
                e = els[n]
                if e.get('type', 'cube') == 'cube':
                    mat = 'glass' if 'glass' in e['name'] else 'any'
                    mats[mat] = ('808080', 255)
                    off = [k for k, v in e['faces'].items() if v.get('texture') is None]
                    m.cubes.append((e['name'], e['from'], e['to'], mat, parent,
                                    {'part': e['name'], 'off': tuple(off), 'uv_offset': e.get('uv_offset'),
                                     'inflate': e.get('inflate', 0)}))
                elif e.get('type') == 'locator':
                    m.locators.append((e['name'], e['position'], parent))
                continue
            g = groups[n['uuid']]
            m.bones.append((g['name'], g['origin'], parent, g.get('rotation'), {'hidden': g.get('visibility') is False}))
            walk(n['children'], g['name'])
    walk(d['outliner'], None)
    return m, d


def main(argv):
    if len(argv) < 2 or argv[0] not in ('check', 'uvmap'):
        sys.exit(__doc__)
    if argv[0] == 'check':
        budget = int(argv[argv.index('--budget') + 1]) if '--budget' in argv else 999
        mh = float(argv[argv.index('--max-height') + 1]) if '--max-height' in argv else None
        m, _ = load_model(argv[1], budget, mh)
        m.separate_roots = '--separate-roots' in argv
        pats = argv[argv.index('--exempt') + 1].split(',') if '--exempt' in argv else []
        import fnmatch
        m.check([c[0] for c in m.cubes if any(fnmatch.fnmatch(c[0], p) for p in pats)])
    else:
        m, d = load_model(argv[1])
        import tempfile
        src = d['textures'][0]['source'].split(',', 1)[1]
        with tempfile.NamedTemporaryFile(suffix='.png', delete=False) as fh:
            fh.write(base64.b64decode(src))
        shipped = [c for c in m.cubes if not m.is_standin(c[4])]
        offs = {c[0]: c[5]['uv_offset'] for c in shipped}
        sc = int(argv[argv.index('--scale') + 1]) if '--scale' in argv else 3
        draw_uvmap(shipped, offs, fh.name, argv[2], sc)
        os.unlink(fh.name)
        print('wrote', argv[2])


if __name__ == '__main__':
    main(sys.argv[1:])
