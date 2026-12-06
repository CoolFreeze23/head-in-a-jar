"""The Arachnid Annexe: the company's fitting for a spider host, and its larger issue for a cave spider.

    python art/entity/host_fit/special/special_annexe_geo.py      # writes special_annexe.bbmodel, special_annexe_cave

"Strapped to the thorax with eight-point webbing." The head comes off at the thorax and the Annexe goes in its place:
a steel optics housing where the head was (two red lamps for the eight eyes the company kept on file), a brass
saddle plate over the thorax and the abdomen's front edge, the jar in a gasket ring held by eight steel clamps (one
for each leg it answers to), and webbing down the thorax's flanks to the leg roots.

Frame: our px, y up, front -Z, the origin the jar's base centre. Numbers from vanilla's SpiderModel (1.21.1, the
spider's layer; the cave spider is the same model drawn 0.7 by CaveSpiderRenderer), in the model's space (y down):
- head (hidden): pivot (0, 15, -3), box x -4..4, y 11..19, z -11..-3;
- body0 (the thorax, which the fitting rides): pivot (0, 15, 0), box x -3..3, y 12..18, z -3..3;
- body1 (the abdomen): box x -5..5, y 11..19, z 3..15 (its top at y 11);
- the legs: pivots at x +-4, y 15, z -1..2, each 2 px thick (y 14..16), out of the thorax's flanks.
The jar's base centre is at model (0, 10, -3), over the old neck joint: 1 px above the abdomen's top, so the 18 px
saddle (y 10..11) lies on the abdomen's front edge (z 3..6) and over the housing. In this frame: model y = 10 - geo y,
model z = geo z - 3.

The head in its jar is always its own size. The cave spider is the same model drawn at 0.7, so its Annexe
(`special_annexe_cave`) is built in its model's px round a 20.4 px jar: a 21 px gasket inside, a 25 px saddle and the
clamps spread to match, the housing and webbing as the spider's. At 0.7 that is a full-size jar in a 14.7 px gasket on
a cave spider half its width: the company's larger issue, and the cave spider carries it.

The read, close and from 10 blocks: a spider carrying a brass-trimmed glass turret, a steel snout with red lamps where
its face was, black webbing down its sides.

One bone, `annexe`, drawn in body0's frame (vanilla does not move body0, so it rides the spider exactly).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


# the two sizes: the spider's (drawn 1:1) and the cave spider's, built in its model's px so that at its renderer's 0.7
# the ring still takes the full jar (14.3 px, which is 20.4 of the cave spider's model px)
SIZES = {
    'special_annexe': dict(inner=14, outer=16, saddle=9, clamp=(3, 5), jar=1.0),
    'special_annexe_cave': dict(inner=21, outer=23, saddle=12.5, clamp=(4, 7), jar=1 / 0.7),
}


def build(name='special_annexe'):
    z = SIZES[name]
    m = bbkit.Model(name, K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('annexe', [0, 0, 0])
    h = z['saddle']
    # the saddle plate over the housing and the abdomen's front edge (model y 10..11)
    m.box('saddle', [-h, -1, -h], [h, 0, h], 'brass', b)
    # the gasket ring round the jar's foot
    K.ring(m, 'gasket', z['inner'], z['outer'], 0, 2, 'rubber', b)
    # eight clamps on the saddle's rim, two to a side, each 3 px, half over the ring's wall, hooked 1 px past and under
    # the saddle's edge
    w = z['outer'] / 2.0 - 0.5
    c0, c1 = z['clamp']
    for i, (x0, x1, z0, z1) in enumerate(((-w - 3, -w, -c1, -c0), (-w - 3, -w, c0, c1), (w, w + 3, -c1, -c0),
                                          (w, w + 3, c0, c1), (-c1, -c0, -w - 3, -w), (c0, c1, -w - 3, -w),
                                          (-c1, -c0, w, w + 3), (c0, c1, w, w + 3))):
        m.box('clamp_%d' % i, [x0, -2, z0], [x1, 3, z1], 'steel', b)
    # the optics housing where the head was (model x -4..4, y 11..17, z -9..-3), its lamp panel proud of the front
    m.box('housing', [-4, -7, -6], [4, -1, 0], 'steel', b)
    m.box('lamps', [-3, -5, -7], [3, -2, -6], 'rubber', b)
    # the webbing down the thorax's flanks (model x +-3..5, y 11..14, z -3..3) and its buckle over the leg roots
    for side, sx in (('w', -1), ('e', 1)):
        x0, x1 = sorted((sx * 3, sx * 5))
        m.box('web_' + side, [x0, -4, 0], [x1, -1, 6], 'canvas', b)
        b0, b1 = sorted((sx * 5, sx * 6))
        m.box('buckle_' + side, [b0, -5, 2], [b1, -2, 4], 'brass', b)
    # stand-ins: the thorax, the abdomen's front and the jar (at its own size, in this model's px)
    m.group('standin_spider', None)
    m.box('ss_body0', [-3, -8, 0], [3, -2, 6], 'stand', 'standin_spider')
    m.box('ss_body1', [-5, -9, 6], [5, -1, 18], 'standi', 'standin_spider')
    K.jar(m, 'sj', (0, 0, 0), z['jar'])
    return m


if __name__ == '__main__':
    for n in SIZES:
        build(n).write(os.path.join(HERE, n + '.bbmodel'))
