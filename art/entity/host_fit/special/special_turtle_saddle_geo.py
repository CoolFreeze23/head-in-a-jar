"""The Turtle Saddle: the Special Cases fitting for a turtle host.

    python art/entity/host_fit/special/special_turtle_saddle_geo.py      # writes special_turtle_saddle.bbmodel

"A back saddle." The head comes off at the shell and the jar, full size, moves to the middle of the back in a steel
socket on a riveted brass plate belted over the shell with two canvas belts.

Frame: our px, y up, front -Z, the origin the jar's base centre. Numbers from vanilla's TurtleModel (1.21.1), in the
model's space (y down): the body (the shell; turned 90 degrees about x at (0, 11, -10)) spans x -9.5..9.5, y 15..21,
z -7..13, its top y 15 and its middle z 3; the head (hidden) at (0, 19, -10), box y 18..23, z -13..-7, in front.
The jar's base is 14.3 px and it stands 16.5 tall; the turtle stands 9. The ring is 14 inside, 16 outside, 1 px, on a
17 x 1 x 17 plate on the shell. The jar's base centre is model (0, 14, 3); model y = 14 - geo y, model z = geo z + 3.
The belts: over the shell either side of the plate (model z -3..-2 and 8..9) and 4 px down its flanks.
The read: a jar nearly twice the turtle's height riding its back on a plate, like a howdah.

One bone, `saddle`, drawn in the body's frame (vanilla does not move the shell).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402

def build():
    m = bbkit.Model('special_turtle_saddle', K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('saddle', [0, 0, 0])
    m.box('plate', [-8.5, -1, -8.5], [8.5, 0, 8.5], 'brass', b)
    K.ring(m, 'ring', 14, 16, 0, 1, 'steel', b)
    for i, (z0, z1) in enumerate(((-6, -5), (5, 6))):
        for side, sx in (('w', -1), ('e', 1)):
            a0, a1 = sorted((sx * 8.5, sx * 10.5))
            m.box('belt%d_%s' % (i, side), [a0, -0.5, z0], [a1, 0.5, z1], 'canvas', b, part='belt%d%s' % (i, side))
            b0, b1 = sorted((sx * 9.5, sx * 10.5))
            m.box('drop%d_%s' % (i, side), [b0, -4.5, z0], [b1, -0.5, z1], 'canvas', b, part='belt%d%s' % (i, side))
    m.group('standin_turtle', None)
    m.box('st_shell', [-9.5, -7, -10], [9.5, -1, 10], 'stand', 'standin_turtle')
    K.jar(m, 'sj', (0, 0, 0))
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_turtle_saddle.bbmodel'))
