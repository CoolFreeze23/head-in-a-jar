"""The Insulator: the Special Cases fitting for a strider host.

    python art/entity/host_fit/special/special_insulator_geo.py      # writes special_insulator.bbmodel

"An insulated gasket." A strider is a head on legs, and it wades in lava: nothing is cut off (vanilla's strider has
no head part), and the jar is kept off the hot body by a thick quilted insulation pad on the crown, a brass gasket
ring round the jar's foot, and four steel corner clamps hooked over the body's top edges.

Frame: our px, y up, front -Z, the origin the jar's base centre. Numbers from vanilla's StriderModel (1.21.1), in the
model's space (y down): body pivot (0, 1, 0) at rest (vanilla sets it to y 2 and bobs it as it walks, and sways it
side to side), box x -8..8, y -6..8, z -8..8 in its own frame, so its top is y -6 there (model y -5 at rest); the
bristles hang from its sides. In this frame body y = -8 - geo y (the jar's base 2 px over the top).
- The pad: 16 x 2 x 16 on the crown. The ring: 14 inside, 16 outside, 2 px, on the pad's edge. The jar is not scaled.
- The clamps: 2 x 7 x 2 over the corners, from 1 px up the ring 4 px down the body's corners.
The read: a jar set on a padded hot plate, its gasket clamped down at the corners.

One bone, `insulator`, drawn in the body's frame, so it bobs and sways with the body.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


def build():
    m = bbkit.Model('special_insulator', K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('insulator', [0, 0, 0])
    m.box('pad', [-8, -2, -8], [8, 0, 8], 'canvas', b)
    K.ring(m, 'ring', 14, 16, 0, 2, 'brass', b)
    for name, x, z in (('nw', -9.5, -9.5), ('ne', 7.5, -9.5), ('sw', -9.5, 7.5), ('se', 7.5, 7.5)):
        m.box('clamp_' + name, [x, -6, z], [x + 2, 1, z + 2], 'steel', b)
    m.group('standin_strider', None)
    m.box('ss_body', [-8, -16, -8], [8, -2, 8], 'stand', 'standin_strider')
    K.jar(m, 'sj')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_insulator.bbmodel'))
