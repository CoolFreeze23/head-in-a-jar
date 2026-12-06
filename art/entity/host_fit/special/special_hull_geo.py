"""The Pressure Hull: the Marine Wing's fitting for a dolphin host.

    python art/entity/host_fit/special/special_hull_geo.py      # writes special_hull.bbmodel

"Sealed to the body in a pressure collar, water in and out." The head and beak come off; a steel pressure hull with a
rubber nose bumper goes where they were, keeping the dolphin's line, and the jar rides on top of it in a brass
pressure collar with four bolt lugs and a depth gauge on its front, belted to the body behind the flippers.

Frame: our px, y up, front -Z, the origin the jar's base centre. Numbers from vanilla's DolphinModel (1.21.1), in the
model's space (y down):
- body: pivot (0, 22, -5), box x -4..4, y 15..22, z -5..8; its back fin leans back from (y 15, z -1) to (y 11, z 2);
- head (hidden, with the beak): pivot (0, 18, -8), box x -4..4, y 15..22, z -11..-5; the beak to z -15.
The jar's base centre is at model (0, 14, -7): over the old head, 1 px above the back, its back edge clear of the fin.
In this frame model y = 14 - geo y, model z = geo z - 7. The jar is not scaled.
- The hull (model x -4..4, y 15..22, z -10..-5), the bumper (x -3..3, y 16..21, z -12..-10).
- The saddle plate (x -9..9, z -16..1, 1 px) and the collar ring (16 outside, 14 inside, 2 px) on it.
- The belt round the body at model z -3..-2 (its top is the saddle).
The read: a little submarine's conning tower where the dolphin's face was.

One bone, `hull`, drawn in the body's frame: vanilla pitches the body with the look and as it swims, and the fitting and
the jar pitch with it.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


def build():
    m = bbkit.Model('special_hull', K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('hull', [0, 0, 0])
    m.box('hull', [-4, -8, -3], [4, -1, 2], 'steel', b)
    m.box('bumper', [-3, -7, -5], [3, -2, -3], 'rubber', b)
    m.box('saddle', [-9, -1, -9], [9, 0, 8], 'brass', b)
    K.ring(m, 'collar', 14, 16, 0, 2, 'brass', b)
    # bolt lugs at the middle of each side of the collar
    for name, (x0, x1, z0, z1) in (('n', (-1, 1, -9, -8)), ('s', (-1, 1, 8, 9)), ('w', (-9, -8, -1, 1)),
                                   ('e', (8, 9, -1, 1))):
        m.box('lug_' + name, [x0, 0, z0], [x1, 3, z1], 'steel', b)
    # the depth gauge on the collar's front, left of the lug
    m.box('gauge', [-5, 1, -9], [-2, 4, -8], 'brass', b)
    # the belt round the body behind the hull (model x -5..5, y 15..23, z -3..-2)
    m.box('belt_w', [-5, -9, 4], [-4, -1, 5], 'rubber', b, part='belt')
    m.box('belt_e', [4, -9, 4], [5, -1, 5], 'rubber', b, part='belt')
    m.box('belt_under', [-4, -9, 4], [4, -8, 5], 'rubber', b, part='belt')
    m.group('standin_dolphin', None)
    m.box('sd_body', [-4, -8, 2], [4, -1, 15], 'stand', 'standin_dolphin')
    K.jar(m, 'sj')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_hull.bbmodel'))
