"""The Arachnid Annexe, small: the Special Cases fitting for a downsized head on a cave spider.

    python art/entity/host_fit/special/special_annexe_small_geo.py      # writes special_annexe_small.bbmodel

The first cut's annexe brought back for the Reduced Jar (the full-size cave annexe, special_annexe_cave, stays for a
full-size head): a brass saddle over the thorax, the optics housing where the head was with its lamp panel, canvas
webbing down the flanks with brass buckles, and the jar in a rubber gasket cup round its own 9 x 9 foot, a steel clamp
hooked over each side.

The carrier is in the model's own px, on the thorax (`body0`), so the cave spider's renderer draws it at 0.7 as it
draws the spider; the cup is in the seat's own frame, at the jar's size. Numbers (vanilla 1.21.1 SpiderModel, model
space, y down): body0 at (0, 15, 0), box x -3..3, y 12..18, z -3..3; the head (hidden) at (0, 15, -3), box z -11..-3.
The first cut's saddle was at model y 10..11 with the jar on it; the saddle stays there (geo -2..-1 here) and the jar's
base centre is model (0, 9, -3), a pixel over it. The saddle is 16 x 16 (11.2 px at 0.7, under the 11 px cup).

Bones: `annexe` (in the thorax's frame) and `socket` (the cup, in the seat's own frame).
The read: a cave spider carrying a small jar in a black gasket over a lit optics box where its head was.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


def build():
    m = bbkit.Model('special_annexe_small', K.MATS, budget=2, tex_w=64, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('annexe', [0, 0, 0])
    m.box('saddle', [-8, -2, -8], [8, -1, 8], 'brass', b)
    # the optics housing where the head was (model x -4..4, y 11..17, z -9..-3), its lamp panel proud of the front
    m.box('housing', [-4, -8, -6], [4, -2, 0], 'steel', b)
    m.box('lamps', [-3, -6, -7], [3, -3, -6], 'rubber', b)
    # the webbing down the thorax's flanks and its buckle over the leg roots
    for side, sx in (('w', -1), ('e', 1)):
        x0, x1 = sorted((sx * 3, sx * 5))
        m.box('web_' + side, [x0, -5, 0], [x1, -2, 6], 'canvas', b)
        b0, b1 = sorted((sx * 5, sx * 6))
        m.box('buckle_' + side, [b0, -6, 2], [b1, -3, 4], 'brass', b)
    K.small_socket(m, 'socket', 'rubber', clamps='steel')
    m.group('standin_spider', None)
    m.box('ss_body0', [-3, -9, 0], [3, -3, 6], 'stand', 'standin_spider')
    m.box('ss_body1', [-5, -10, 6], [5, -2, 18], 'standi', 'standin_spider')
    K.reduced_jar(m, 'sj')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_annexe_small.bbmodel'))
