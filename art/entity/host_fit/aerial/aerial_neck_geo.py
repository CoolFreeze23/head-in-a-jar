"""The Lookout Neck: the Aerial Survey Division's fitting for a ghast or happy ghast host. Geometry, UV layout,
placeholder sheet.

    python art/entity/host_fit/aerial/aerial_neck_geo.py   # writes aerial_neck.bbmodel and aerial_neck_happy.bbmodel

"A ghast can see everything except its own top. A jar on its top can see nothing but ghast." The Division does not
size a head up to a ghast, so it gives the head the ghast's reach instead: a riveted brass neck in three jointed
lengths, rising from a turret on the crown, arching forward like the camel's and holding the jar out past the brow
in a level cradle, where it can see down in front of the face. The happy ghast is a passenger vehicle, so its neck is
the Rideshare issue: shorter, rising from the front of the crown ahead of the passenger seats, its sleeves in the
Hi-Vis Band's safety orange with reflector tape (the passengers must be able to see who is driving).

Built at our own 16 px to a block (not in ghast texels): the fit draws it at 1/4.5 of the ghast's model scale (1/4 on
a happy ghast), so it is the same pixel size as the jar it carries and the company's other fittings. Frame: y up,
front -Z, the origin the middle of the ghast's crown (the top face of its 16-texel body box). Ghast body 72 px across
(4.5 blocks), happy ghast 64 px.

Bones (all moved by code, HostFitMotion; the rest pose is straight-stacked lengths with each joint's bend on its bone):
- `mount` (the turret, fixed to the crown, strapped down over the crown's edges with a buckle on each strap);
- `neck_a`, `neck_b`, `neck_c`: the three lengths, each turned forward on its own knuckle at its foot;
- `cradle`: on the last knuckle, turned back so the jar stands level at rest; a lantern cage sized to the jar (a
  socket ring, 14 px inside, round the jar's 14.3 px base; posts 1.85 px clear of it), open on every side, a hood
  and cap over it with a carrying bail, hung from the knuckle on a bracket;
- `seat`: no cubes; its pivot is the jar's base centre (the fit's seat rides it).
SPECS has each issue's numbers; `rest()` gives the seat's place at rest (the host file's neck is computed from it).

The read at 30 blocks: a long-necked cube, the jar held out at the front in a lantern on a strapped-down crane.
"""
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'brass': ('d99a35', 255), 'steel': ('5c616b', 255), 'rubber': ('27262d', 255), 'hivis': ('dd5a1a', 255),
        'tape': ('dfe3e3', 255), 'leather': ('86613a', 255), 'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}

# per issue: the turret's centre z, its width and height; each length (px), its bend (degrees about x, negative leans
# forward, relative to the length below) and its tube's width. The cradle turns back by their sum. `sleeve` is the
# lengths' material, `trim` the turret's slewing ring, the cage's hood and cap, `strap` the crown straps' material and
# `half` the body's half width (the straps run from the turret's pad over the crown's edges and down each face).
SPECS = {
    'aerial_neck': dict(z=10, turret=(40, 9), lengths=((26, -10, 16), (24, -30, 14), (18, -30, 12)), sleeve='brass',
                        trim='brass', strap='steel', half=36),
    'aerial_neck_happy': dict(z=2, turret=(30, 7), lengths=((20, -8, 12), (16, -24, 10), (14, -30, 10)), sleeve='hivis',
                              trim='steel', strap='leather', half=32),
}
CAGE = 9             # the lantern cage's inside half width (the jar's base is 7.15 from its middle to an edge)
CAGE_H = 19          # its posts' height over the floor (the jar is 16.5 tall)
DROP = 6             # how far the crown straps run down each face


def knuckle(tube):
    """How far a knuckle reaches above and below its joint, for a tube this wide."""
    return round(tube * 0.35)


def jar_offset(spec):
    """The jar's base centre from the cradle's knuckle: (forward, down) px. The knuckle sits behind the cage's back
    plate on a short bracket, two px under the top of the posts."""
    t = spec['lengths'][-1][2] / 2.0
    return CAGE + 2 + 3 + t - 2, CAGE_H - 2


def _rx(p, deg):
    """Turns (y, z) about x by deg (positive tips +y toward +z, as Blockbench and GeckoLib do)."""
    y, z = p
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return (y * c - z * s, y * s + z * c)


def joints(spec):
    """The straight-stacked pivots (y) of neck_a, neck_b, neck_c and the cradle, from the turret's top."""
    y = spec['turret'][1]
    out = [y]
    for length, _, _ in spec['lengths']:
        y += length
        out.append(y)
    return out


def rest(name):
    """The jar's base centre at rest, (x, y, z) px in this frame, by walking the bends up the neck."""
    spec = SPECS[name]
    ys = joints(spec)
    y, z = ys[0], spec['z']
    turn = 0
    for (length, bend, _) in spec['lengths']:
        turn += bend
        dy, dz = _rx((length, 0), turn)
        y, z = y + dy, z + dz
    # the cradle is level (its turn undoes the neck's): the jar stands in front of and below its knuckle
    fwd, down = jar_offset(spec)
    return (0.0, round(y - down, 4), round(z - fwd, 4))


def build(name):
    spec = SPECS[name]
    zc = spec['z']
    w, h = spec['turret']
    sleeve = spec['sleeve']
    m = bbkit.Model(name, MATS, budget=6, tex_w=256, glass=('glass_s',))
    m.separate_roots = True
    m.bone('mount', [0, 0, zc])
    # the turret: a rubber pad sealed to the crown, a steel drum on it with bolted lugs, a brass slewing ring on top
    m.box('pad', [-w / 2 - 3, 0, zc - w / 2 - 3], [w / 2 + 3, 2, zc + w / 2 + 3], 'rubber', 'mount')
    m.box('drum', [-w / 2, 2, zc - w / 2], [w / 2, h - 2, zc + w / 2], 'steel', 'mount')
    m.box('slew', [-w / 2 + 3, h - 2, zc - w / 2 + 3], [w / 2 - 3, h, zc + w / 2 - 3], spec['trim'], 'mount')
    for tag, sx, sz in (('nw', -1, -1), ('ne', 1, -1), ('sw', -1, 1), ('se', 1, 1)):
        x0, x1 = sorted((sx * (w / 2), sx * (w / 2 + 3)))
        z0, z1 = sorted((zc + sz * (w / 2 - 8), zc + sz * (w / 2 - 2)))
        m.box('lug_' + tag, [x0, 2, z0], [x1, 6, z1], 'steel', 'mount')
    # the crown straps: from the pad over each edge of the crown and down the face, a buckle on each
    half, st, p = spec['half'], spec['strap'], w / 2 + 3
    for tag, ax, sg in (('w', 'x', -1), ('e', 'x', 1), ('n', 'z', -1), ('s', 'z', 1)):
        edge = half * sg - (zc if ax == 'z' else 0)       # the crown's edge from the turret's middle, along the strap
        a0, a1 = sorted((p * sg, edge))
        d0, d1 = sorted((edge, edge + sg))
        if a1 - a0 < 1:
            continue
        for part, lo, hi, y0, y1 in (('top', a0, a1, 0, 1), ('drop', d0, d1, -DROP, 1)):
            if ax == 'x':
                m.box('strap_%s_%s' % (tag, part), [lo, y0, zc - 2], [hi, y1, zc + 2], st, 'mount', part='strap_' + tag)
            else:
                m.box('strap_%s_%s' % (tag, part), [-2, y0, zc + lo], [2, y1, zc + hi], st, 'mount', part='strap_' + tag)
        if a1 - a0 >= 6:
            mid = round((a0 + a1) / 2) - 1
            if ax == 'x':
                m.box('buckle_' + tag, [mid, 1, zc - 3], [mid + 2, 2, zc + 3], 'brass', 'mount')
            else:
                m.box('buckle_' + tag, [-3, 1, zc + mid], [3, 2, zc + mid + 2], 'brass', 'mount')
    ys = joints(spec)
    parent = 'mount'
    for i, ((length, bend, tube), y0) in enumerate(zip(spec['lengths'], ys)):
        b = 'neck_' + 'abc'[i]
        t, k = tube / 2.0, knuckle(tube)
        m.bone(b, [0, y0, zc], parent, rot=[bend, 0, 0])
        # the knuckle at its foot (a steel hinge drum across the neck), the length's sleeve, a collar near its top,
        # the ram along its back on two lugs
        m.box(b + '_knuckle', [-t - 3, y0 - k, zc - t + 2], [t + 3, y0 + k, zc + t - 2], 'steel', b)
        m.box(b + '_sleeve', [-t, y0 + 1, zc - t], [t, y0 + length - 1, zc + t], sleeve, b)
        if length - 2 * k >= 8:
            m.box(b + '_collar', [-t - 1, y0 + length - k - 4, zc - t - 1], [t + 1, y0 + length - k - 1, zc + t + 1], 'steel', b)
        if length - 2 * k >= 12:
            m.box(b + '_ram', [-1.5, y0 + k + 1, zc + t + 1], [1.5, y0 + length - k - 5, zc + t + 4], 'steel', b)
            m.box(b + '_lug', [-2, y0 + k + 1, zc + t], [2, y0 + k + 4, zc + t + 1], 'steel', b)
        parent = b
    ty = ys[-1]
    total = sum(bend for _, bend, _ in spec['lengths'])
    tube = spec['lengths'][-1][2]
    t, k = tube / 2.0, knuckle(tube)
    m.bone('cradle', [0, ty, zc], parent, rot=[-total, 0, 0])
    fwd, down = jar_offset(spec)
    jz, jy = zc - fwd, ty - down
    c = CAGE
    m.box('cradle_knuckle', [-t - 3, ty - k, zc - t + 2], [t + 3, ty + k, zc + t - 2], 'steel', 'cradle')
    # the lantern cage, open so the head sees out of it: a brass socket plate and ring under the jar on a steel frame
    # (a bar round the foot, spokes in under the plate), four steel posts standing on the frame, a steel top rail at
    # the back where the bracket meets it, a hood with a cap, and a carrying bail on the cap
    trim = spec['trim']
    m.box('floor', [-8, jy - 2, jz - 8], [8, jy, jz + 8], 'brass', 'cradle')
    m.box('ring_front', [-9, jy, jz - 9], [9, jy + 2, jz - 7], 'brass', 'cradle', part='ring')
    m.box('ring_back', [-9, jy, jz + 7], [9, jy + 2, jz + 9], 'brass', 'cradle', part='ring')
    m.box('ring_w', [-9, jy, jz - 7], [-7, jy + 2, jz + 7], 'brass', 'cradle', part='ring')
    m.box('ring_e', [7, jy, jz - 7], [9, jy + 2, jz + 7], 'brass', 'cradle', part='ring')
    fy0, fy1 = jy - 4, jy - 2
    m.box('bar_front', [-c - 2, fy0, jz - c - 2], [c + 2, fy1, jz - c], 'steel', 'cradle', part='frame')
    m.box('bar_back', [-c - 2, fy0, jz + c], [c + 2, fy1, jz + c + 2], 'steel', 'cradle', part='frame')
    m.box('bar_w', [-c - 2, fy0, jz - c], [-c, fy1, jz + c], 'steel', 'cradle', part='frame')
    m.box('bar_e', [c, fy0, jz - c], [c + 2, fy1, jz + c], 'steel', 'cradle', part='frame')
    m.box('spoke_front', [-1, fy0, jz - c], [1, fy1, jz - 1], 'steel', 'cradle', part='frame')
    m.box('spoke_back', [-1, fy0, jz + 1], [1, fy1, jz + c], 'steel', 'cradle', part='frame')
    m.box('spoke_w', [-c, fy0, jz - 1], [-1, fy1, jz + 1], 'steel', 'cradle', part='frame')
    m.box('spoke_e', [1, fy0, jz - 1], [c, fy1, jz + 1], 'steel', 'cradle', part='frame')
    m.box('rail', [-c, jy + CAGE_H - 3, jz + c], [c, jy + CAGE_H - 1, jz + c + 2], 'steel', 'cradle')
    for tag, sx, sz in (('nw', -1, -1), ('ne', 1, -1), ('sw', -1, 1), ('se', 1, 1)):
        x0, x1 = sorted((sx * c, sx * (c + 2)))
        z0, z1 = sorted((jz + sz * c, jz + sz * (c + 2)))
        m.box('post_' + tag, [x0, fy1, z0], [x1, jy + CAGE_H, z1], 'steel', 'cradle')
    top = jy + CAGE_H
    m.box('hood', [-c - 3, top, jz - c - 3], [c + 3, top + 2, jz + c + 3], trim, 'cradle')
    m.box('cap', [-6, top + 2, jz - 6], [6, top + 4, jz + 6], trim, 'cradle')
    m.box('bail_w', [-5, top + 4, jz - 1], [-3, top + 8, jz + 1], 'steel', 'cradle', part='bail')
    m.box('bail_e', [3, top + 4, jz - 1], [5, top + 8, jz + 1], 'steel', 'cradle', part='bail')
    m.box('bail_top', [-5, top + 8, jz - 1], [5, top + 10, jz + 1], 'steel', 'cradle', part='bail')
    # the bracket from the knuckle to the back plate
    m.box('bracket', [-4, ty - k + 1, jz + c + 2], [4, jy + CAGE_H - 1, zc - t + 2], 'steel', 'cradle')
    m.bone('seat', [0, jy, jz], 'cradle')
    # stand-in: the wide jar where rest() puts it (proves the bends' walk against the drawn neck)
    x, y, z = rest(name)
    m.group('standin_jar', None)
    for part, half, y0, y1, mat in (('base', 7.15, 0, 1.1, 'stand'), ('glass', 6.5, 1.1, 13.2, 'glass_s'),
                                    ('lid', 7.15, 13.2, 14.3, 'stand'), ('valve', 1.95, 14.3, 16.5, 'standi')):
        m.box('sj_' + part, [x - half, y + y0, z - half], [x + half, y + y1, z + half], mat, 'standin_jar')
    return m


if __name__ == '__main__':
    for name in SPECS:
        build(name).write(os.path.join(HERE, name + '.bbmodel'))
        print(name, 'jar at rest', rest(name))
