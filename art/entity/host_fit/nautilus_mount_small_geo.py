"""The Shell Mount, small: the company's fitting for a downsized head on a nautilus (Marine Division, Dry Dock 2).
Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/nautilus_mount_small_geo.py   # writes nautilus_mount_small.bbmodel, its placeholder and UV map

The player's Shell choice for a downsized head: the full-size Crown Cradle (nautilus_mount) cut down round the Reduced
Jar. A brass saddle the crown's width, the same two pairs of brass straps clamped down the coil's flanks, the siphon
hose up the back to a brass cuff behind the jar, and the jar in a rubber cup round its own 9 x 9 foot, drawn in the
seat's frame. The Jet Bellows in the aperture is the full-size mount's own (its `bellows` bone; the fit draws it).

Frame: as nautilus_mount_geo.py (its docstring has the nautilus model's numbers): our px, y up, the creature's front
toward -Z, origin at the centre of the shell's crown. The saddle is y 0..1 over x -7..7, z -7..7; the cup's floor on
it, so the jar's base centre is (0, 2, 0): 20 px over the feet, the host file's neck_reduced.

Bones: `cradle` (fixed to the shell) and `socket` (the cup, in the seat's own frame).
The read, close up and from 10 blocks: "a one-head submarine, a smaller head". A small jar in a black cup on a brass
saddle on the crown, the straps and the hose as on the full mount.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'brass': ('d99a35', 255), 'rubber': ('27262d', 255), 'steel': ('42464f', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}

CROWN_X = 7
BACK_Z, LEDGE_Y, APERTURE_Z = 8, -10, 12
STRAPS_Z = ((-5, -3), (3, 5))
FOOT = 9    # the Reduced Jar's base plate (JarModel.reduced())


def build():
    m = bbkit.Model('nautilus_mount_small', MATS, budget=2, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('cradle', [0, 0, 0])
    m.box('saddle', [-CROWN_X, 0, -7], [CROWN_X, 1, 7], 'brass', 'cradle')
    for side, sx in (('w', -1), ('e', 1)):
        x0, x1 = sorted((sx * CROWN_X, sx * (CROWN_X + 1)))
        c0, c1 = sorted((sx * CROWN_X, sx * (CROWN_X + 2)))
        for i, (z0, z1) in enumerate(STRAPS_Z):
            m.box('strap_%s%d' % (side, i), [x0, -7, z0], [x1, 1, z1], 'brass', 'cradle', part='strap_%s%d' % (side, i))
            m.box('clamp_%s%d' % (side, i), [c0, -9, z0 - 1], [c1, -7, z1 + 1], 'steel', 'cradle', part='strap_%s%d' % (side, i))
    # the siphon line: from a cuff at the aperture's rim, along the ledge, up the coil's back to a cuff behind the jar
    m.box('hose_rim_cuff', [-2, LEDGE_Y, 11], [2, LEDGE_Y + 3, APERTURE_Z], 'steel', 'cradle', part='hose')
    m.box('hose_ledge', [-1, LEDGE_Y, BACK_Z + 1], [1, LEDGE_Y + 2, 11], 'rubber', 'cradle', part='hose')
    m.box('hose_back', [-1, LEDGE_Y + 2, BACK_Z + 1], [1, 1, BACK_Z + 3], 'rubber', 'cradle', part='hose')
    m.box('hose_clip', [-2, -5, BACK_Z], [2, -4, BACK_Z + 4], 'steel', 'cradle', part='hose')
    m.box('hose_cuff', [-2, 1, 7], [2, 3, BACK_Z + 3], 'brass', 'cradle', part='hose')
    # the cup round the Reduced Jar's foot
    m.bone('socket', [0, 0, 0])
    i, o = FOOT / 2.0, FOOT / 2.0 + 1
    m.box('socket_floor', [-i, -1, -i], [i, 0, i], 'rubber', 'socket')
    for name, f, t in (('front', [-o, -1, -o], [o, 2, -i]), ('back', [-o, -1, i], [o, 2, o]),
                       ('w', [-o, -1, -i], [-i, 2, i]), ('e', [i, -1, -i], [o, 2, i])):
        m.box('socket_ring_' + name, f, t, 'rubber', 'socket', part='socket_ring')
    m.group('standin_shell', None)
    m.box('ss_upper', [-7, -10, -8], [7, 0, 8], 'stand', 'standin_shell')
    m.box('ss_lower', [-7, -18, -8], [7, -10, 12], 'standi', 'standin_shell')
    m.group('standin_jar', None)
    m.box('sj_base', [-4.5, 2, -4.5], [4.5, 3, 4.5], 'stand', 'standin_jar')
    m.box('sj_glass', [-4, 3, -4], [4, 10, 4], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-4.5, 10, -4.5], [4.5, 11, 4.5], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'nautilus_mount_small.bbmodel'))
