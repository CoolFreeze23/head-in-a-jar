"""The Night Shift harness: Night Shift Aviation's fitting for a phantom host.

    python art/entity/host_fit/special/special_harness_geo.py      # writes special_harness.bbmodel

"A harness under the wings." The head comes off at the shoulders and a brass nose cap closes the front; a brass saddle
rides the back between the wings with the jar in a ring on it, held by two belly straps that pass under the wing
roots, and the company's running lights (red to port, green to starboard) on the saddle's edges.

Frame: our px, y up, front -Z, in the phantom's BODY frame (it leans 5.73 degrees nose up at rest), the origin the
middle of its back's top. Numbers from vanilla's PhantomModel (1.21.1), in the body's space (y down):
- body: box x -3..2, y -2..1, z -8..1 (5 x 3 x 9; its middle x -0.5, z -3.5); the origin here is (-0.5, -2, -3.5);
- the wing bases from (2, -2, -8) and (-3, -2, -8), 6 x 2 x 9, flapping 16 degrees each way about those edges;
- head (hidden): at (0, 1, -7), box z -12..-7.
The jar is full size (its base 14.3 px square; the phantom's body is 5 px wide): the ring is 14 inside, 16 outside,
1 px tall, on a 17 x 1 x 17 saddle on a 2 px pad on the back. The pad lifts the saddle clear of the wing bases and the
tips' roots at the top of their flap (16 degrees: the base's outer edge rises 1.7 px).
The read: a glass cockpit three times the body's width on a flying ray's back, red and green lights at its sides.

One bone, `harness`, drawn in the body's frame; the renderer pitches the whole phantom with its flight, and the jar and
harness pitch with it.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402

def build():
    m = bbkit.Model('special_harness', K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('harness', [0, 0, 0])
    m.box('saddle', [-8.5, 2, -8.5], [8.5, 3, 8.5], 'brass', b)
    # a pad under it on the back, so the saddle stands clear of the wing roots
    m.box('pad', [-2.5, 0, -4.5], [2.5, 2, 4.5], 'canvas', b)
    K.ring(m, 'ring', 14, 16, 3, 4, 'steel', b)
    # the belly straps, under the wing roots and round the body (5 x 3: the loop 7 x 5)
    for i, (z0, z1) in enumerate(((-3, -2), (2, 3))):
        m.box('strap%d_w' % i, [-3.5, -3, z0], [-2.5, 2, z1], 'canvas', b, part='strap%d' % i)
        m.box('strap%d_e' % i, [2.5, -3, z0], [3.5, 2, z1], 'canvas', b, part='strap%d' % i)
        m.box('strap%d_under' % i, [-3.5, -4, z0], [3.5, -3, z1], 'canvas', b, part='strap%d' % i)
    # the nose cap over the cut, on the body's front face
    m.box('nose_cap', [-2.5, -3, -5.5], [2.5, 0, -4.5], 'brass', b)
    # the running lights on the saddle's flanks
    # (the model's +x is drawn on the creature's right: starboard)
    m.box('light_starboard', [8.5, 1, -1], [9.5, 4, 1], 'lamp', b)
    m.box('light_port', [-9.5, 1, -1], [-8.5, 4, 1], 'lamp', b)
    m.group('standin_phantom', None)
    m.box('sp_body', [-2.5, -3, -4.5], [2.5, 0, 4.5], 'stand', 'standin_phantom')
    m.box('sp_wing_l', [2.5, -2, -4.5], [8.5, 0, 4.5], 'standi', 'standin_phantom')
    m.box('sp_wing_r', [-8.5, -2, -4.5], [-2.5, 0, 4.5], 'standi', 'standin_phantom')
    K.jar(m, 'sj', (0, 3, 0))
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_harness.bbmodel'))
