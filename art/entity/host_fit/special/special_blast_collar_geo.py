"""The Blast Collar: the Special Cases fitting for a creeper host.

    python art/entity/host_fit/special/special_blast_collar_geo.py      # writes special_blast_collar.bbmodel

"A padded blast collar." The company does not trust the creeper's temper with its glass: the head comes off at the
shoulders, a striped warning band goes round the neck, and the jar stands on a steel plate inside four quilted
canvas bolsters, buckled down at the middle of each side. If the host goes off, the jar is meant to go up, not out.

Frame: our px, y up, front -Z, the origin the centre of the body's top. Numbers from vanilla's CreeperModel (1.21.1),
in the model's space (y down): head (hidden) pivot (0, 6, 0), box y -2..6; body pivot (0, 6, 0), box x -4..4,
y 6..18, z -2..2 (8 x 4 on top). In this frame model y = 6 - geo y.
- The neck band (x -5..5, z -3..3, y 6..9): 1 px proud of the body, 3 px deep.
- The plate (16 x 1 x 16, model y 5..6) the jar stands on, lying on the shoulders; the jar is not scaled.
- The bolsters: 2 px thick, 4 tall (model y 3..7), round the jar's foot (its lowest 2 px), outside 20 px.
- A buckle strap over each bolster's middle (2 px wide, over its top and down its outer face).
The read from 10 blocks: a creeper in a padded ring, the jar sitting in it like something that might go off.

One bone, `collar`, drawn in the body's frame (vanilla does not move the body; the creeper swells as it fuses, and the
collar swells with it).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


def build():
    m = bbkit.Model('special_blast_collar', K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('collar', [0, 0, 0])
    m.box('neck_band', [-5, -3, -3], [5, 0, 3], 'canvas', b)
    m.box('plate', [-8, 0, -8], [8, 1, 8], 'steel', b)
    # the bolsters: front and back the full 20, the sides between them
    m.box('bolster_front', [-10, -1, -10], [10, 3, -8], 'canvas', b)
    m.box('bolster_back', [-10, -1, 8], [10, 3, 10], 'canvas', b)
    m.box('bolster_w', [-10, -1, -8], [-8, 3, 8], 'canvas', b)
    m.box('bolster_e', [8, -1, -8], [10, 3, 8], 'canvas', b)
    # a buckle strap over the middle of each bolster: over the top, down the outer face
    for name, top, face in (
            ('n', ([-1, 3, -10], [1, 4, -8]), ([-1, -1, -11], [1, 4, -10])),
            ('s', ([-1, 3, 8], [1, 4, 10]), ([-1, -1, 10], [1, 4, 11])),
            ('w', ([-10, 3, -1], [-8, 4, 1]), ([-11, -1, -1], [-10, 4, 1])),
            ('e', ([8, 3, -1], [10, 4, 1]), ([10, -1, -1], [11, 4, 1]))):
        m.box('strap_%s_top' % name, top[0], top[1], 'brass', b, part='strap_' + name)
        m.box('strap_%s_face' % name, face[0], face[1], 'brass', b, part='strap_' + name)
    m.group('standin_creeper', None)
    m.box('sc_body', [-4, -12, -2], [4, 0, 2], 'stand', 'standin_creeper')
    K.jar(m, 'sj', (0, 1, 0))
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_blast_collar.bbmodel'))
