"""The Blast Collar: the Special Cases fitting for a creeper host.

    python art/entity/host_fit/special/special_blast_collar_geo.py      # writes both collar sizes

The body is 8 x 4 in CreeperModel, shoulders at y=6. Model space here starts at that shoulder pivot, Y up, front
-Z. The jar stands one pixel up. A close-fitting leather band, low padded rails, four copper catches and a grille
replace the old square cushion. The reduced cut uses the base of the jar as its origin.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402


def build(small=False):
    name = 'special_blast_collar_small' if small else 'special_blast_collar'
    m = bbkit.Model(name, K.MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    b = m.bone('collar', [0, 0, 0])
    # The shoulders stay one pixel under the jar. Only the rails and their hardware draw in.
    y = -1 if small else 0
    rail, depth, jaw, reach = (3, 3, 4.5, 5.5) if small else (5, 4, 7, 6.5)
    m.box('neck_band', [-4.5, y - 4, -2.5], [4.5, y, 2.5], 'canvas', b)
    m.box('plate', [-rail, y, -depth - 1], [rail, y + 1, depth + 1], 'steel', b)
    m.box('buckle', [-2.5, y - 5, -3.5], [2.5, y, -2.5], 'brass', b)
    m.box('spine', [-1, y - 7, 2], [1, y - 3, 3], 'canvas', b)
    for side, k in (('l', 1), ('r', -1)):
        m.box('pad_' + side, [k * rail, y - 1, -depth], [k * (rail + 2), y + 1, depth], 'canvas', b)
        m.box('rivet_' + side, [k * 4.5, y - 4, -1.5], [k * reach, y - 1, 1.5], 'steel', b)
        for z in (-depth, depth - 2):
            m.box('clamp_' + side + str(z), [k * jaw, 0, z], [k * (jaw + 1), 3, z + 2], 'brass', b)
    m.group('standin_creeper', None)
    m.box('sc_body', [-4, y - 12, -2], [4, y, 2], 'stand', 'standin_creeper')
    if small:
        K.reduced_jar(m, 'sj')
    else:
        K.jar(m, 'sj', (0, 1, 0))
    return m


if __name__ == '__main__':
    for reduced in (False, True):
        model = build(reduced)
        model.write(os.path.join(HERE, model.name + '.bbmodel'))
