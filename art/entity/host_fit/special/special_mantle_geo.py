"""The Mantle Seal: the Marine Wing's fitting for a squid or glow squid host.

    python art/entity/host_fit/special/special_mantle_geo.py      # writes special_mantle.bbmodel

"Sealed to the mantle with a rubber gasket and clamps, water in and out." A squid is all mantle: nothing is cut off
it (vanilla's squid has no head part), so the company caps the mantle's crown with a rubber seal, sets the jar in a
brass clamp ring on it, and pulls the seal down tight with four strap clamps, one down each face of the mantle.

Frame: our px, y up, front -Z, the origin the centre of the mantle's top. Numbers from vanilla's SquidModel (1.21.1;
the glow squid is the same model): body (the mantle) pivot (0, 8, 0), box x -6..6, y 0..16, z -6..6 in the model's
space (y down), so its top is model y 0, 12 px square. In this frame model y = -geo y.
- The cap: rubber, 14 x 1 x 14 on the crown (1 px over each edge), its skirt 2 px down the mantle's sides.
- The clamp ring: brass, 16 px outside, 14 inside, 2 px tall on the cap; the jar's base stands in it, 1 px over the
  crown (model y -1). The jar is not scaled: the mantle is 12 px across, the ring 16.
- The clamps: a steel strap down the middle of each face (2 px wide, 4 px long under the skirt) to a 4 x 2 clamp block.
The read: a jar sealed on top of the squid like a diving helmet on its crown, a black seal and four straps.

One bone, `mantle`, drawn in the body's frame; the squid's whole model tilts as it swims (the renderer turns it), and the
jar and fitting with it.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


def build():
    m = bbkit.Model('special_mantle', K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('mantle', [0, 0, 0])
    m.box('cap', [-7, 0, -7], [7, 1, 7], 'rubber', b)
    # the skirt: the cap's lip down the mantle's sides (x, z +-6..7, 2 px)
    K.ring(m, 'skirt', 12, 14, -2, 0, 'rubber', b)
    K.ring(m, 'clamp_ring', 14, 16, 1, 3, 'brass', b)
    # four strap clamps, one down each face's middle
    for name, (x0, x1, z0, z1), (c0, c1, d0, d1) in (
            ('n', (-1, 1, -7, -6), (-2, 2, -8, -6)), ('s', (-1, 1, 6, 7), (-2, 2, 6, 8)),
            ('w', (-7, -6, -1, 1), (-8, -6, -2, 2)), ('e', (6, 7, -1, 1), (6, 8, -2, 2))):
        m.box('strap_' + name, [x0, -6, z0], [x1, -2, z1], 'brass', b, part='strap_' + name)
        m.box('clamp_' + name, [c0, -8, d0], [c1, -6, d1], 'steel', b, part='strap_' + name)
    m.group('standin_squid', None)
    m.box('ss_mantle', [-6, -16, -6], [6, 0, 6], 'stand', 'standin_squid')
    K.jar(m, 'sj', (0, 1, 0))
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_mantle.bbmodel'))
