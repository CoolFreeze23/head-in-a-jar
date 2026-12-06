"""The Saddle Plate: Heavy Plant's fitting for a sniffer host. Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/personnel/personnel_saddle_plate_geo.py

A sniffer is the biggest thing the company has ever saddled. Its jar rides where a rider would, on a felt blanket and
a brass saddle plate over the front of its back, held in a pommel and a cantle like a rider's seat and girthed round
the body with a leather strap each side, buckled on the flank. It is drawn in the body's own frame, so it rocks with
the walk and goes down with the dig.

Numbers (vanilla 1.21.1 SnifferModel.createBodyLayer; the renderer does not scale it): `root` at (0, 5, 0), `bone`
and `body` under it at 0; the body's fur box (-12.5, -14, -20) 25 x 24 x 40 inflated 0.5, so its top is model y -9.5
and its flanks x +-13, its front z -20.5. The head (gone, with its ears and nose) hung off the body's front at
(0, 11.5, -19.48), below its top.

Frame: our px, y up, front -Z, origin at the seat (the jar's base centre), model (0, -11.5, -11): on the plate over
the blanket, 9.5 px back from the body's front. The fur's top is y -2 here, its flanks x +-13.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'felt': ('86613a', 255), 'brass': ('d99a35', 255), 'leather': ('5e4128', 255), 'buckle': ('7b818b', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}
FUR, FLANK, STRAP = -2, 13, 12


def build():
    m = bbkit.Model('personnel_saddle_plate', MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('saddle', [0, 0, 0])
    m.box('blanket', [-11, FUR, -11], [11, FUR + 1, 11], 'felt', 'saddle')
    m.box('plate', [-9, -1, -10], [9, 0, 10], 'brass', 'saddle')
    m.box('pommel', [-5, 0, -9], [5, 2, -8], 'leather', 'saddle')
    m.box('cantle', [-5, 0, 8], [5, 3, 9], 'leather', 'saddle')
    for side, sx in (('w', -1), ('e', 1)):
        x0, x1 = sorted((sx * 11, sx * (FLANK + 1)))
        m.box('girth_top_' + side, [x0, FUR, -2], [x1, FUR + 1, 2], 'leather', 'saddle', part='girth_' + side)
        x0, x1 = sorted((sx * FLANK, sx * (FLANK + 1)))
        m.box('girth_' + side, [x0, FUR - STRAP, -2], [x1, FUR, 2], 'leather', 'saddle', part='girth_' + side)
        x0, x1 = sorted((sx * (FLANK + 1), sx * (FLANK + 2)))
        m.box('buckle_' + side, [x0, FUR - 9, -3], [x1, FUR - 6, 3], 'buckle', 'saddle')
    m.group('standin_body', None)
    m.box('sb_fur', [-13, -20, -9.5], [13, FUR, 20], 'standi', 'standin_body')
    m.group('standin_jar', None)
    m.box('sj_ring', [-8, -0.5, -8], [8, 1.5, 8], 'standi', 'standin_jar')
    m.box('sj_glass', [-6.5, 1, -6.5], [6.5, 14, 6.5], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 14, -7], [7, 15, 7], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'personnel_saddle_plate.bbmodel'))
