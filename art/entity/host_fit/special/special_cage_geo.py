"""The Tether Cage: the Special Cases fitting for a breeze host.

    python art/entity/host_fit/special/special_cage_geo.py      # writes special_cage.bbmodel

"Its jar in a tethered cage." A breeze's head rides its own wind; the company does not let a jar do the same unwatched.
The jar stands on a brass grating set down into the top of the wind, inside a four-post cage with two bars a side and a
hoop at its shoulders, and a tether line runs from the grating's middle down into the wind column to a sinker weight.

Frame: our px, y up, front -Z, the origin the jar's base centre. Numbers from vanilla's BreezeModel (1.21.1), in the
model's space (y down):
- head (hidden, with the eyes): pivot (0, 4, 0) under body (0, 0, 0), box y -4..4 (8 x 8 x 8); vanilla bobs it a
  quarter pixel and moves it in the shoot, slide and jump clips;
- wind_top: y 3..11, 18 x 18 at its widest; wind_mid: y 11..17; wind_bottom: y 17..24 (all see-through, turning).
The jar's base centre is the head's bottom, model (0, 4, 0): 1 px into the top of the wind, so the jar no longer hangs
over it with air under it. In this frame model y = 4 - geo y. The jar is not scaled.
- The grating: 18 x 1 x 18 (model y 4..5). The posts: 1 x 11 at the grating's corners. The hoop on them:
  1 px, 18 outside (model y -8..-7), under the jar's lid.
- The tether: 1 x 7 from the grating down (model y 5..12) to a 3 x 3 x 3 sinker (model y 12..15), in wind_mid.
The read: a jar in a birdcage riding the whirlwind, its line hanging down into it.

One bone, `cage`, drawn in the head's frame, so it bobs and lunges with the head.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


def build():
    m = bbkit.Model('special_cage', K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('cage', [0, 0, 0])
    m.box('grating', [-9, -1, -9], [9, 0, 9], 'brass', b)
    for name, x, z in (('nw', -9, -9), ('ne', 8, -9), ('sw', -9, 8), ('se', 8, 8)):
        m.box('post_' + name, [x, 0, z], [x + 1, 11, z + 1], 'brass', b)
    K.ring(m, 'hoop', 16, 18, 11, 12, 'brass', b)
    # two bars on each side between the posts, so it reads as a cage and not a frame
    for i, x in enumerate((-3.5, 2.5)):
        m.box('bar_n%d' % i, [x, 0, -9], [x + 1, 11, -8], 'brass', b)
        m.box('bar_s%d' % i, [x, 0, 8], [x + 1, 11, 9], 'brass', b)
        m.box('bar_w%d' % i, [-9, 0, x], [-8, 11, x + 1], 'brass', b)
        m.box('bar_e%d' % i, [8, 0, x], [9, 11, x + 1], 'brass', b)
    m.box('tether', [-0.5, -8, -0.5], [0.5, -1, 0.5], 'steel', b)
    m.box('sinker', [-1.5, -11, -1.5], [1.5, -8, 1.5], 'steel', b)
    m.group('standin_breeze', None)
    m.box('sb_wind_top', [-9, -7, -9], [9, 1, 9], 'glass_s', 'standin_breeze')
    K.jar(m, 'sj')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_cage.bbmodel'))
