"""The Copper Bracket, small: Facilities' fitting for a downsized head on a copper golem (the supplier's creature).
Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/personnel/personnel_copper_bracket_small_geo.py

The first cut's bracket brought back for the Reduced Jar (the full-size carrier deck, personnel_copper_bracket, stays
for a full-size head): a brushed-steel plate on a dark riser over the golem's shoulders, a strap down the chest and one
down the back, and the jar in a steel cup round its own 9 x 9 foot. Steel on copper, so it reads as a part fitted to
the golem, not grown on it.

Numbers (vanilla 26.2 CopperGolemModel.createBodyLayer, which the supplier's model matches; read with the feet at
model y 24): `body` at (0, 19, 0), its box (-4, -6, -3) 8 x 6 x 6, so the shoulders' top is model y 13 over x -4..4,
z -3..3; the head (gone, with its antenna) sat at (0, 13, 0). The arms hang from (+-4, 13, 0), their boxes 3 x 10 x 4
reaching a pixel over the shoulders (y 12).

Frame: our px, y up, front -Z, origin at the seat (the jar's base centre), model (0, 9, 0): the plate where the first
cut's was (model y 10..11, geo -2..-1), a pixel clear of the arms' tops as they swing, the cup's floor on it. The
shoulders' top is y -4 here.

Bones: `bracket` (on the body) and `socket` (the cup, in the seat's own frame).
The read: "a small jar bolted to a small colleague".
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'steel': ('7b818b', 255), 'dark': ('42464f', 255), 'stand': ('eba688', 255), 'standi': ('a44d4b', 255),
        'glass_s': ('8bc987', 120)}
FOOT = 9    # the Reduced Jar's base plate (JarModel.reduced())


def build():
    m = bbkit.Model('personnel_copper_bracket_small', MATS, budget=2, tex_w=64, glass=('glass_s',))
    m.separate_roots = True
    m.bone('bracket', [0, 0, 0])
    m.box('plate', [-6, -2, -6], [6, -1, 6], 'steel', 'bracket')
    m.box('riser', [-3, -4, -3], [3, -2, 3], 'dark', 'bracket')
    m.box('tongue_n', [-2, -8, -4], [2, -2, -3], 'steel', 'bracket')
    m.box('tongue_s', [-2, -8, 3], [2, -2, 4], 'steel', 'bracket')
    m.bone('socket', [0, 0, 0])
    i, o = FOOT / 2.0, FOOT / 2.0 + 1
    m.box('socket_floor', [-i, -1, -i], [i, 0, i], 'dark', 'socket')
    for name, f, t in (('front', [-o, -1, -o], [o, 2, -i]), ('back', [-o, -1, i], [o, 2, o]),
                       ('w', [-o, -1, -i], [-i, 2, i]), ('e', [i, -1, -i], [o, 2, i])):
        m.box('socket_ring_' + name, f, t, 'steel', 'socket', part='socket_ring')
    m.group('standin_body', None)
    m.box('sb_body', [-4, -10, -3], [4, -4, 3], 'standi', 'standin_body')
    m.box('sb_arm_w', [-7, -13, -2], [-4, -3, 2], 'stand', 'standin_body')
    m.box('sb_arm_e', [4, -13, -2], [7, -3, 2], 'stand', 'standin_body')
    m.group('standin_jar', None)
    m.box('sj_base', [-4.5, 0, -4.5], [4.5, 1, 4.5], 'stand', 'standin_jar')
    m.box('sj_glass', [-4, 1, -4], [4, 8, 4], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-4.5, 8, -4.5], [4.5, 9, 4.5], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'personnel_copper_bracket_small.bbmodel'))
