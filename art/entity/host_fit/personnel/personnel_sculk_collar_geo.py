"""The Sculk Seal: Heavy Plant's fitting for a warden host. Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/personnel/personnel_sculk_collar_geo.py

Nobody at Heavy Plant would fit a warden twice, so its jar is sunk straight onto its shoulders and left to the sculk:
a blackened steel flange across the shoulders, a sculk gasket grown tight round the jar's bayonet ring, lumps of
sculk set over the flange and dripping down the chest and the back, and the warden's two tendrils (gone with the
head) re-grown as sensor fins on the gasket's flanks.

Numbers (vanilla 1.21.1 WardenModel.createBodyLayer; the renderer does not scale it): `bone` at (0, 24, 0), `body` at
(0, -21, 0) under it with its box (-9, -13, -4) 18 x 21 x 11, so the shoulders' top is model y -10 over x -9..9,
z -4..7; the head (gone, with its tendrils) sat at (0, -10, 0). The arms (8 x 28 x 8, x 9..17, top y -10) hang beside.
The body bends in its walk, roar, sniff, attack and sonic boom; the seal rides it.

Frame: our px, y up, front -Z, origin at the seat (the jar's base centre), which is model (0, -11, 1): on the flange, a
pixel over the shoulders, over the body's middle. The shoulders' top is y -1 here, the chest's front z -5, the back
z 6. The gasket's inside is the ring's 16 px, hugging it; it stands half a pixel over the ring.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'flange': ('2a2c34', 255), 'sculk': ('1d434c', 255), 'growth': ('0b335e', 255), 'fin': ('39787e', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}
CHEST, BACK = -5, 6


def build():
    m = bbkit.Model('personnel_sculk_collar', MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('seal', [0, 0, 0])
    m.box('flange', [-10, -1, -10], [10, 0, 10], 'flange', 'seal')
    # the gasket: hugging the ring (inner 16), 2 px tall on the flange
    m.box('gasket_n', [-9, 0, -9], [9, 2, -8], 'sculk', 'seal', part='gasket')
    m.box('gasket_s', [-9, 0, 8], [9, 2, 9], 'sculk', 'seal', part='gasket')
    m.box('gasket_w', [-9, 0, -8], [-8, 2, 8], 'sculk', 'seal', part='gasket')
    m.box('gasket_e', [8, 0, -8], [9, 2, 8], 'sculk', 'seal', part='gasket')
    # sculk set over it: lumps on the gasket's corners, crust on the flange
    m.box('lump_nw', [-9, 2, -9], [-5, 3, -6], 'growth', 'seal')
    m.box('lump_se', [4, 2, 6], [9, 3, 9], 'growth', 'seal')
    m.box('crust_e', [9, 0, 1], [10, 1, 7], 'growth', 'seal')
    m.box('crust_w', [-10, 0, -7], [-9, 1, -3], 'growth', 'seal')
    # and dripping off the flange's edge down the chest and the back
    m.box('drip_nw', [-7, -5, -11], [-4, -1, -10], 'growth', 'seal')
    m.box('drip_ne', [3, -3, -11], [5, -1, -10], 'growth', 'seal')
    m.box('drip_s', [-2, -6, 10], [2, -1, 11], 'growth', 'seal')
    # the tendrils, re-grown as sensor fins on the gasket's flanks
    m.box('fin_w', [-10, 1, -2], [-9, 6, 2], 'fin', 'seal')
    m.box('fin_e', [9, 1, -2], [10, 6, 2], 'fin', 'seal')
    # stand-ins: the warden's shoulders and arms, and the jar
    m.group('standin_body', None)
    m.box('sb_body', [-9, -20, CHEST], [9, -1, BACK], 'standi', 'standin_body')
    m.box('sb_arm_w', [-17, -25, -4], [-9, -1, 4], 'stand', 'standin_body')
    m.box('sb_arm_e', [9, -25, -4], [17, -1, 4], 'stand', 'standin_body')
    m.group('standin_jar', None)
    m.box('sj_ring', [-8, -0.5, -8], [8, 1.5, 8], 'standi', 'standin_jar')
    m.box('sj_glass', [-6.5, 1, -6.5], [6.5, 14, 6.5], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 14, -7], [7, 15, 7], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'personnel_sculk_collar.bbmodel'))
