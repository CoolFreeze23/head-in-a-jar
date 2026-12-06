"""The Frog Saddle, small: the Special Cases fitting for a downsized head on a frog.

    python art/entity/host_fit/special/special_frog_saddle_small_geo.py      # writes special_frog_saddle_small.bbmodel

The first cut's saddle brought back for the Reduced Jar (the full-size tray, special_frog_saddle, stays for a
full-size head): a canvas pad on the back, a girth strap down each flank, and the jar in a brass cup round its own
9 x 9 foot. The pad is 11 x 11, the cup's width, over a frog 7 px wide.

Numbers from vanilla's FrogModel (1.21.1), in the model's space (y down): body pivot (0, 22, 4), box x -3.5..3.5,
y 20..23, z -4..5; the head (hidden) over it. Once the head is off the back's top is y 20. The jar's base centre is
model (0, 18, 0.5): the pad (geo y -2..-1, model 19..20) on the back, the cup's floor (-1..0) on the pad.

Bones: `saddle` (the pad and girths, drawn in the body's frame: it crouches and leaps with the body) and `socket` (the
cup, drawn in the seat's own frame).
The read: a frog with a small jar in a brass cup strapped to its back.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


def build():
    m = bbkit.Model('special_frog_saddle_small', K.MATS, budget=2, tex_w=64, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('saddle', [0, 0, 0])
    m.box('pad', [-5.5, -2, -5.5], [5.5, -1, 5.5], 'canvas', b)
    for side, x0, x1 in (('w', -4.5, -3.5), ('e', 3.5, 4.5)):
        m.box('girth_' + side, [x0, -5, -0.5], [x1, -2, 0.5], 'canvas', b, part='girth')
    K.small_socket(m, 'socket', 'brass')
    m.group('standin_frog', None)
    m.box('sf_body', [-3.5, -5, -4.5], [3.5, -2, 4.5], 'stand', 'standin_frog')
    K.reduced_jar(m, 'sj')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_frog_saddle_small.bbmodel'))
