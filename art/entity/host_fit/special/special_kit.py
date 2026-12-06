"""Shared pieces of the Special Cases fittings (the company's wet, winged and odd hosts): placeholder materials, the
gasket ring every socket is built round, and the jar's stand-in for the review renders.

The jar (JarModel, the wide jars at 1.3 x 1.1): a base plate 14.3 px square and 1.1 px tall, glass 13 px square to
13.2 px, the lid 14.3 px square to 14.3 px, the valve 3.9 px square to 16.5 px. A socket's ring is 14 px inside, so
the base plate's edge sits just into its wall; the Compact Jar (11 px) stands in it with room to spare. The head in its
jar is always its own size: no fit draws the jar smaller or larger, so a small body carries the full jar.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402,F401

# placeholder colours only (the sheets are painted from art/palette.json by paint_special.py)
MATS = {'brass': ('d99a35', 255), 'steel': ('5c616b', 255), 'rubber': ('27262d', 255), 'canvas': ('b59a5a', 255),
        'lamp': ('ff5a36', 255), 'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}


def ring(m, prefix, inner, outer, y0, y1, mat, bone, cx=0.0, cz=0.0, part=None):
    """A square ring round (cx, cz): its inside `inner` px across, its outside `outer`, from y0 to y1 (geo, y up)."""
    i, o = inner / 2.0, outer / 2.0
    part = part or prefix
    m.box(prefix + '_front', [cx - o, y0, cz - o], [cx + o, y1, cz - i], mat, bone, part=part)
    m.box(prefix + '_back', [cx - o, y0, cz + i], [cx + o, y1, cz + o], mat, bone, part=part)
    m.box(prefix + '_w', [cx - o, y0, cz - i], [cx - i, y1, cz + i], mat, bone, part=part)
    m.box(prefix + '_e', [cx + i, y0, cz - i], [cx + o, y1, cz + i], mat, bone, part=part)


def jar(m, name, at=(0, 0, 0), s=1.0):
    """The jar's stand-in (never shipped), its base centre at `at`; `s` draws it in a model built at another scale."""
    x, y, z = at
    g = 'standin_' + name
    m.group(g, None)
    for part, half, y0, y1, mat in (('base', 7.15, 0, 1.1, 'stand'), ('glass', 6.5, 1.1, 13.2, 'glass_s'),
                                    ('lid', 7.15, 13.2, 14.3, 'stand'), ('valve', 1.95, 14.3, 16.5, 'standi')):
        h = half * s
        m.box('%s_%s' % (name, part), [x - h, y + y0 * s, z - h], [x + h, y + y1 * s, z + h], mat, g)


# the Reduced Jar (JarModel.reduced(), drawn at its own size): base plate 9 x 9 x 1, glass 8 x 8 to 8, lid 9 x 9 to 9,
# valve 2 x 2 to 10
REDUCED_FOOT = 9


def small_socket(m, bone, mat, clamps=None):
    """A downsized head's socket, its own bone (drawn in the seat's frame: `seat: true`, so at the jar's own size on any
    body): a 9 x 9 floor under the Reduced Jar's foot (y -1..0) and a ring round it, 9 px inside and 11 outside, from
    y -1 to 2 (a pixel over the base plate, a half-pixel gap round the glass). `clamps`: a material for a clamp hooked
    over the ring's middle on each side."""
    m.bone(bone, [0, 0, 0])
    i = REDUCED_FOOT / 2.0
    m.box(bone + '_floor', [-i, -1, -i], [i, 0, i], mat, bone)
    ring(m, bone + '_ring', REDUCED_FOOT, REDUCED_FOOT + 2, -1, 2, mat, bone)
    if clamps:
        o = i + 1
        for side, f, t in (('w', [-o - 1, -2, -1], [-o, 3, 1]), ('e', [o, -2, -1], [o + 1, 3, 1]),
                           ('n', [-1, -2, -o - 1], [1, 3, -o]), ('s', [-1, -2, o], [1, 3, o + 1])):
            m.box('%s_clamp_%s' % (bone, side), f, t, clamps, bone, part=bone + '_clamps')


def reduced_jar(m, name, at=(0, 0, 0)):
    """The Reduced Jar's stand-in (never shipped), its base centre at `at`, at its own size."""
    x, y, z = at
    g = 'standin_' + name
    m.group(g, None)
    for part, half, y0, y1, mat in (('base', 4.5, 0, 1, 'stand'), ('glass', 4, 1, 8, 'glass_s'),
                                    ('lid', 4.5, 8, 9, 'stand'), ('valve', 1, 9, 10, 'standi')):
        m.box('%s_%s' % (name, part), [x - half, y + y0, z - half], [x + half, y + y1, z + half], mat, g)
