"""The Heat Ring: the Special Cases fitting for a blaze host.

    python art/entity/host_fit/special/special_heat_ring_geo.py      # writes special_heat_ring.bbmodel

"A heat-shielded ring held on its rods." The blaze's head is the whole of it; once it is off, the rods turn round
nothing. The company sets a ceramic-faced heat shield where the head was, resting on the tips of the middle ring of
rods as they turn under it, with a brass ring round the jar's foot and a steel heat sink hanging into the smoke.

Frame: our px, y up, front -Z, the origin the jar's base centre. Numbers from vanilla's BlazeModel (1.21.1), in the
model's space (y down):
- head (hidden): at the root's origin, box x -4..4, y -4..4, z -4..4;
- upper rods: 4, 2 x 8 x 2, their corner on a 9 px circle, y -2..6 (bobbing 1 px);
- middle rods: 4 on a 7 px circle, y 2..10 (their tips at y 1..3); lower rods: 4 on a 5 px circle, y 11..19.
The jar's base centre is at model (0, 0, 0), the head's middle. In this frame model y = -geo y.
- The shield: 14 x 1 x 14 (model y 0..1), so the middle rods' tips turn just under it.
- The ring round the jar's foot: 14 inside, 16 outside, 2 tall.
- The heat sink: 8 x 2 x 8 under the shield, then 4 x 2 x 4 (model y 1..5), inside the middle rods' circle.
The upper rods turn round the ring's corners (they turned through the old head's too). The jar is not scaled.
The read: a jar on a tray carried by a ring of fire rods.

One bone, `ring`, drawn in the model root's frame: the head turned with the look, the root does not.
"""
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


def build():
    m = bbkit.Model('special_heat_ring', K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('ring', [0, 0, 0])
    m.box('shield', [-7, -1, -7], [7, 0, 7], 'steel', b)
    K.ring(m, 'ring', 14, 16, 0, 2, 'brass', b)
    m.box('sink_a', [-4, -3, -4], [4, -1, 4], 'steel', b)
    m.box('sink_b', [-2, -5, -2], [2, -3, 2], 'steel', b)
    m.group('standin_blaze', None)
    for i in range(4):
        a = i * math.pi / 2 + math.pi / 4
        x, z = math.cos(a) * 7, math.sin(a) * 7
        m.box('sb_mid%d' % i, [x, -10, z], [x + 2, -2, z + 2], 'standi', 'standin_blaze')
    K.jar(m, 'sj')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_heat_ring.bbmodel'))
