"""The Turtle Saddle, small: the Special Cases fitting for a downsized head on a turtle.

    python art/entity/host_fit/special/special_turtle_saddle_small_geo.py    # writes special_turtle_saddle_small.bbmodel

The first cut's saddle brought back for the Reduced Jar (the full-size plate, special_turtle_saddle, stays for a
full-size head): a brass plate on the shell, two canvas belts over it and down the shell's sides, and the jar in a
steel cup round its own 9 x 9 foot.

Numbers from vanilla's TurtleModel (1.21.1), model space (y down): body pivot (0, 11, -10), turned 90 degrees, its box
the shell, its top at model y 15 over the middle. The first cut's plate (13 x 13, geo y -1..0 at model y 14) stays where
it was; the jar's base centre is model (0, 13, 3) on `body`, a pixel over it for the cup's floor.

Bones: `saddle` (the plate and belts, in the body's frame) and `socket` (the cup, in the seat's own frame).
The read: a turtle carrying a small jar in a steel cup on a brass plate, belted down.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


def build():
    m = bbkit.Model('special_turtle_saddle_small', K.MATS, budget=2, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('saddle', [0, 0, 0])
    m.box('plate', [-6.5, -2, -6.5], [6.5, -1, 6.5], 'brass', b)
    for i, (z0, z1) in enumerate(((-4, -3), (3, 4))):
        for side, sx in (('w', -1), ('e', 1)):
            a0, a1 = sorted((sx * 6.5, sx * 10.5))
            m.box('belt%d_%s' % (i, side), [a0, -2, z0], [a1, -1, z1], 'canvas', b, part='belt%d%s' % (i, side))
            b0, b1 = sorted((sx * 9.5, sx * 10.5))
            m.box('drop%d_%s' % (i, side), [b0, -6, z0], [b1, -2, z1], 'canvas', b, part='belt%d%s' % (i, side))
    K.small_socket(m, 'socket', 'steel')
    m.group('standin_turtle', None)
    m.box('st_shell', [-9.5, -8, -10], [9.5, -2, 10], 'stand', 'standin_turtle')
    K.reduced_jar(m, 'sj')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_turtle_saddle_small.bbmodel'))
