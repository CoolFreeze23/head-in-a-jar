"""The Copper Bracket: Facilities' fitting for a copper golem host (the supplier's creature). Geometry, UV layout,
placeholder sheet.

    python art/entity/host_fit/personnel/personnel_copper_bracket_geo.py

The head in its jar is always its own size, so the little golem carries a full-size jar as a company-issue load: a
hazard-edged steel deck over its shoulders (the jar's 16 px ring on it, a pixel of deck round it), a dark riser under
the deck, a strap down the chest, and on its back a carrier frame (two rails, two cross bars and a battery box) bolted
up under the deck's back half, which takes the weight. From the side it reads as a porter's frame; from the front, a
tray carried overhead.

Numbers (vanilla 26.2 CopperGolemModel.createBodyLayer, which the supplier's model matches; read with the feet at
model y 24, as vanilla's mesh is translated): `body` at (0, 19, 0), its box (-4, -6, -3) 8 x 6 x 6, so the shoulders'
top is model y 13 over x -4..4, z -3..3, the body's bottom y 19; the head (gone, with its antenna) sat at (0, 13, 0).
The arms hang from (+-4, 13, 0), their boxes 3 x 10 x 4 (x 4..7) reaching a pixel over the shoulders (y 12); swung up
to level (they swing that far on the walk), an arm's top is at y 11.

Frame: our px, y up, front -Z, origin at the seat (the jar's base centre), model (0, 9, 0): the deck's underside 1 px
over a level-swung arm (y 10 against 11). Here the shoulders' top is y -4, the body's bottom y -10, the chest's front
z -3, the back z 3. Nothing goes in x 4..7 below the deck (the arms' swing); the back frame keeps to x -3..3 and stops
at the body's bottom (the legs swing under it).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'steel': ('7b818b', 255), 'dark': ('42464f', 255), 'box': ('5c616b', 255), 'stand': ('eba688', 255),
        'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}


def build():
    m = bbkit.Model('personnel_copper_bracket', MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('bracket', [0, 0, 0])
    # the deck: the ring (16) on it with a pixel round it
    m.box('deck', [-9, -1, -9], [9, 0, 9], 'steel', 'bracket')
    # the riser from the shoulders' top to the deck
    m.box('riser', [-3, -4, -3], [3, -1, 3], 'dark', 'bracket')
    # the chest strap, down to the chest's middle
    m.box('strap', [-2, -8, -4], [2, -1, -3], 'steel', 'bracket')
    # the carrier frame on the back: rails from the body's bottom up to the deck, two cross bars, the battery box
    m.box('rail_w', [-3, -10, 3], [-2, -1, 5], 'steel', 'bracket')
    m.box('rail_e', [2, -10, 3], [3, -1, 5], 'steel', 'bracket')
    m.box('bar_lo', [-2, -9, 4], [2, -8, 5], 'dark', 'bracket')
    m.box('bar_hi', [-2, -3, 4], [2, -2, 5], 'dark', 'bracket')
    m.box('battery', [-2, -7, 5], [2, -4, 8], 'box', 'bracket')
    m.group('standin_body', None)
    m.box('sb_body', [-4, -10, -3], [4, -4, 3], 'standi', 'standin_body')
    m.box('sb_arm_w', [-7, -13, -2], [-4, -3, 2], 'stand', 'standin_body')
    m.box('sb_arm_e', [4, -13, -2], [7, -3, 2], 'stand', 'standin_body')
    m.group('standin_jar', None)
    m.box('sj_ring', [-8, -0.5, -8], [8, 1.5, 8], 'standi', 'standin_jar')
    m.box('sj_glass', [-6.5, 1, -6.5], [6.5, 14, 6.5], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 14, -7], [7, 15, 7], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'personnel_copper_bracket.bbmodel'))
