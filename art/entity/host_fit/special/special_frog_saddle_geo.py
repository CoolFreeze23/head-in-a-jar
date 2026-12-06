"""The Frog Saddle: the Special Cases fitting for a frog host.

    python art/entity/host_fit/special/special_frog_saddle_geo.py      # writes special_frog_saddle.bbmodel

"A back saddle." A frog has no neck worth the name, so the head (and the eyes on it) comes off and the jar, full size,
moves to the back: a brass tray twice the frog's width, girthed round the body, the jar in a steel socket on it.

Frame: our px, y up, front -Z, the origin the jar's base centre. Numbers from vanilla's FrogModel (1.21.1), in the
model's space (y down): root (0, 24, 0); body pivot (0, 22, 4), box x -3.5..3.5, y 20..23, z -4..5; head (hidden)
pivot (0, 20, 3), box y 18..21, z -4..5, the eyes on it. Once the head is off the back's top is y 20.
The jar's base is 14.3 px; the frog is 7 px wide. So the tray is 17 x 1 x 17 and overhangs the frog by 5 px a side,
the ring 14 inside, 16 outside, 1 px, on it; under the tray a 7 x 1 x 9 canvas pad, and under the overhang two steel
stiffeners front to back. The jar's base centre is model (0, 19, 0.5); model y = 19 - geo y, model z = geo z + 0.5.
A girth strap down each flank to the belly (model x +-3.5..4.5, y 20..24), two a side, up to the tray.
The read: a frog carrying a tray far wider than itself, the full jar on it, strapped down hard.

One bone, `saddle`, drawn in the body's frame: it crouches and leaps with the body.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402

def build():
    m = bbkit.Model('special_frog_saddle', K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('saddle', [0, 0, 0])
    m.box('tray', [-8.5, -1, -8.5], [8.5, 0, 8.5], 'brass', b)
    K.ring(m, 'ring', 14, 16, 0, 1, 'steel', b)
    m.box('pad', [-3.5, -2, -4.5], [3.5, -1, 4.5], 'canvas', b)
    for side, x0, x1 in (('w', -7, -6), ('e', 6, 7)):
        m.box('stiff_' + side, [x0, -2, -7], [x1, -1, 7], 'steel', b)
    for i, (z0, z1) in enumerate(((-3, -2), (2, 3))):
        for side, x0, x1 in (('w', -4.5, -3.5), ('e', 3.5, 4.5)):
            m.box('girth%d_%s' % (i, side), [x0, -5, z0], [x1, -1, z1], 'canvas', b, part='girth%d' % i)
    m.group('standin_frog', None)
    m.box('sf_body', [-3.5, -4, -4.5], [3.5, -1, 4.5], 'stand', 'standin_frog')
    K.jar(m, 'sj', (0, 0, 0))
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_frog_saddle.bbmodel'))
