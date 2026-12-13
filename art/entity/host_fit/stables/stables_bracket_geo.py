"""The Dairy & Pork Division bracket: the company's fitting for a goat, cow, sheep, pig or polar bear host. Geometry,
UV layout, placeholder sheet.

    python art/entity/host_fit/stables/stables_bracket_geo.py  # writes stables_bracket.bbmodel, its placeholder and UV map

A grazer's head hangs off the front of its chest on no neck to speak of, so there is nothing left to stand a jar on.
The Division bolts a bracket where the head was: a brass shelf over the shoulders that runs out past the chest, a
riveted bib plate down the chest front under it, two stepped gussets between them, and a leather girth band round the
body behind the front legs to keep the lot from tipping forward. The jar stands on the shelf, centred over the chest's
front edge, half over the body and half over the bracket.

One bone per species, each sized to its body (vanilla 1.21.1, model px, y down, the front -z; the body boxes turned
90 degrees as the models turn them):
- cow (CowModel): body x -6..6, y 2..12, z -8..10; front legs z -8..-4.
- sheep (SheepModel): body x -4..4, y 6..12, z -8..8, its wool 1.75 px over that. The inner girth fits a shorn
  sheep. Padding carries the outer flap and buckle over the fleece.
- pig (PigModel): body x -5..5, y 10..18, z -8..8.
- goat (GoatModel): the shaggy front box x -5..6, y 6..20, z -8..3 (the goat sits half a pixel left of centre).
- polar bear (PolarBearModel): the shoulders x -6..6, y 6..16, z -13..-1; front legs z -10..-4; drawn 1.2x.
Each bone's origin is the jar's base centre: the shelf's top, 1 px over the body's top, over the chest's front edge.
Sizes in each bone: the shelf 2w x 1 x 13 (7 px out past the chest), the bib 2b x h x 1, the gussets 1 x 2 x 4 and
1 x 2 x 2, the girth 1 px thick round the body; a back strap joins shelf and girth where the girth sits further back.

The read, close up and from 10 blocks: "a bracket on the chest with a jar on it, strapped on": the brass shelf and bib
where the head was, the girth band behind the front legs.
"""
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
import saddlery  # noqa: E402
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'brass': ('d99a35', 255), 'leather': ('86613a', 255), 'steel': ('42464f', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}

# per species, in model px: body top, bottom, half width, chest front z, girth z (front edge), shelf half width,
# bib half width and height (the gussets sit 1 px inside the bib's edges)
SPECIES = {
    'cow': dict(top=2, bottom=12, w=6, front=-8, girth=-3, shelf=5, bib=(4, 6)),
    'sheep': dict(top=6, bottom=12, w=4, front=-8, girth=-2, shelf=4, bib=(3, 5)),
    'pig': dict(top=10, bottom=18, w=5, front=-8, girth=-2, shelf=4, bib=(3, 6)),
    'goat': dict(top=6, bottom=20, w=5.5, front=-8, girth=-2, shelf=5, bib=(4, 7)),
    'bear': dict(top=6, bottom=16, w=6, front=-13, girth=-3, shelf=5, bib=(4, 7)),
}
OUT, BACK = 7, 6        # the shelf runs 7 px out in front of the jar's centre (the chest front) and 6 back


def bracket(m, sp, d):
    m.bone(sp, [0, 0, 0])
    p = sp + '_'
    s = d['shelf']
    g0 = d['girth'] - d['front']            # the girth's front edge, in this frame (z from the chest front)
    back = min(BACK, g0)
    m.box(p + 'shelf', [-s, -1, -OUT], [s, 0, back], 'brass', sp)
    bw, bh = d['bib']
    m.box(p + 'bib', [-bw, -1 - bh, -1], [bw, -1, 0], 'brass', sp)
    for side, sx in (('l', 1), ('r', -1)):
        x0, x1 = sorted((sx * (bw - 1.5), sx * (bw - 0.5)))
        m.box(p + 'gusset_a' + side, [x0, -3, -5], [x1, -1, -1], 'steel', sp, part=p + 'gusset' + side)
        m.box(p + 'gusset_b' + side, [x0, -5, -3], [x1, -3, -1], 'steel', sp, part=p + 'gusset' + side)
    # the girth: 2 px wide, 1 px proud of the body's sides and belly, its top band across the back
    w, depth = d['w'], d['bottom'] - d['top']
    m.box(p + 'girth_top', [-w - 1, -1, g0], [w + 1, 0, g0 + 2], 'leather', sp, part=p + 'girth')
    for side, sx in (('l', 1), ('r', -1)):
        x0, x1 = sorted((sx * w, sx * (w + 1)))
        m.box(p + 'girth_' + side, [x0, -1 - depth, g0], [x1, -1, g0 + 2], 'leather', sp, part=p + 'girth')
    m.box(p + 'girth_belly', [-w - 1, -2 - depth, g0], [w + 1, -1 - depth, g0 + 2], 'leather', sp, part=p + 'girth')
    # Tension the shelf against the girth with leather side pieces. Give the fleece
    # a deep padded lining. It still bears against the body after shearing.
    wool = sp == 'sheep'
    cy = -4.5 if wool else -4
    edge = w + (1 if wool else 0)
    if wool:
        saddlery.pair(m, sp, 'flap', (w + 1, -7, g0), (w + 2, -1, g0 + 2), 'leather')
        saddlery.pair(m, sp, 'cushion', (w, -6, 0), (w + 1, -2, g0), 'leather')
    saddlery.pair(m, sp, 'strap', (edge, cy - 1, -1), (edge + 1, cy + 1, g0), 'leather', p + 'girth')
    z = -1.25 if sp == 'goat' else -1
    saddlery.pair(m, sp, 'strap_front', (edge - math.ceil(edge - bw), cy - 1, z), (edge, cy + 1, z + 1), 'leather')
    saddlery.buckle(m, sp, edge + 1, cy, g0 + 1)
    # A pair of short brass flanges and a lower breast buckle carry the front overhang.
    saddlery.pair(m, sp, 'rim', (bw - .5, -3, -4), (bw + .5, -1, -1), 'brass')
    m.box('kit_clasp_' + sp, [-1.5, -bh - 1, -2], [1.5, -bh + 2, -1], 'brass', sp)
    if g0 > back:
        m.box(p + 'back_strap', [-1.5, -1, back], [1.5, 0, g0], 'leather', sp, part=p + 'girth')


def build():
    m = bbkit.Model('stables_bracket', MATS, budget=len(SPECIES), tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    for sp, d in SPECIES.items():
        bracket(m, sp, d)
    # stand-ins: a cow's body and the wide jar
    m.group('standin_cow', None)
    m.box('sc_body', [-6, -11, 0], [6, -1, 18], 'standi', 'standin_cow')
    m.group('standin_jar', None)
    m.box('sj_base', [-7, 0, -7], [7, 1, 7], 'stand', 'standin_jar')
    m.box('sj_glass', [-6, 1, -6], [6, 13, 6], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 13, -7], [7, 14, 7], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'stables_bracket.bbmodel'))
