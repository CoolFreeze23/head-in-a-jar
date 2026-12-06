"""The Boiler Collar: Facilities' fitting for an iron golem host. Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/personnel/personnel_boiler_collar_geo.py

An iron golem is plant, so Facilities bolts the jar on the way it bolts on a boiler: a squat riveted drum sunk on the
golem's shoulders, the jar standing down inside it on a floor plate, the drum's wall 3 px proud of the jar's foot all
round, a pressure gauge on its front, and four stepped gussets under the overhang onto the chest and the back.

Numbers (vanilla 1.21.1 IronGolemModel.createBodyLayer; the renderer does not scale it): `body` at (0, -7, 0), its box
(-9, -2, -6) 18 x 12 x 11, so the shoulders' top is model y -9 over x -9..9, z -6..5 (the middle z -0.5); the head
(gone) sat at (0, -7, -2). The arms (4 x 30 x 6, x 9..13, top y -9.5) swing beside the body.

Frame: our px, y up, front -Z, origin at the seat (the jar's base centre), which is model (0, -10, -1): a pixel over the
shoulders (the floor plate), a pixel forward of the body's middle. The shoulders' top is y -1 here, the chest's front
z -5, the back z 6. The drum: inner 18 (the 16 px bayonet ring stands in it with a pixel of floor showing), outer 20,
its corners cut (an octagon at 10 blocks); its wall from y -1 to 3. It overhangs the chest by 5 px and the back by 4,
so the gussets carry it. The wall's outer pixel over the arms (x 9..10) is above their tops.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'steel': ('5c616b', 255), 'floor': ('42464f', 255), 'brass': ('d99a35', 255), 'stand': ('eba688', 255),
        'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}
TOP = 3                    # the drum's rim, over the seat
CHEST, BACK = -5, 6        # the body's front and back faces here


def build():
    m = bbkit.Model('personnel_boiler_collar', MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('collar', [0, 0, 0])
    m.box('floor', [-9, -1, -9], [9, 0, 9], 'floor', 'collar')
    # the drum: four walls, the corners cut by a post inside each
    m.box('wall_n', [-8, -1, -10], [8, TOP, -9], 'steel', 'collar')
    m.box('wall_s', [-8, -1, 9], [8, TOP, 10], 'steel', 'collar')
    m.box('wall_w', [-10, -1, -8], [-9, TOP, 8], 'steel', 'collar')
    m.box('wall_e', [9, -1, -8], [10, TOP, 8], 'steel', 'collar')
    for name, sx, sz in (('corner_nw', -1, -1), ('corner_ne', 1, -1), ('corner_sw', -1, 1), ('corner_se', 1, 1)):
        x0, x1 = sorted((sx * 8, sx * 9))
        z0, z1 = sorted((sz * 8, sz * 9))
        m.box(name, [x0, 0, z0], [x1, TOP, z1], 'steel', 'collar')
    # the pressure gauge on the front wall
    m.box('gauge', [-1, 0, -11], [1, 2, -10], 'brass', 'collar')
    # gussets: two steps each, under the overhang onto the chest and the back
    for side, sx in (('w', -1), ('e', 1)):
        x0, x1 = sorted((sx * 4, sx * 6))
        m.box('gusset_n%s_a' % side, [x0, -2, -9], [x1, -1, CHEST], 'steel', 'collar', part='gusset_n' + side)
        m.box('gusset_n%s_b' % side, [x0, -4, -7], [x1, -2, CHEST], 'steel', 'collar', part='gusset_n' + side)
        m.box('gusset_s%s_a' % side, [x0, -2, BACK], [x1, -1, 9], 'steel', 'collar', part='gusset_s' + side)
        m.box('gusset_s%s_b' % side, [x0, -4, BACK], [x1, -2, 8], 'steel', 'collar', part='gusset_s' + side)
    # stand-ins: the golem's body and arms, and the jar
    m.group('standin_body', None)
    m.box('sb_body', [-9, -13, CHEST], [9, -1, BACK], 'standi', 'standin_body')
    m.box('sb_arm_w', [-13, -20, -3], [-9, -1.5, 3], 'stand', 'standin_body')
    m.box('sb_arm_e', [9, -20, -3], [13, -1.5, 3], 'stand', 'standin_body')
    m.group('standin_jar', None)
    m.box('sj_ring', [-8, -0.5, -8], [8, 1.5, 8], 'standi', 'standin_jar')
    m.box('sj_glass', [-6.5, 1, -6.5], [6.5, 14, 6.5], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 14, -7], [7, 15, 7], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'personnel_boiler_collar.bbmodel'))
