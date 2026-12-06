"""The Mouth Mount: the company's other fitting for a nautilus host, with the jar set into the shell's opening where
the head was. Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/nautilus_mouth_geo.py        # writes nautilus_mouth.bbmodel, its placeholder and UV map

An alternative to the Shell Mount (nautilus_mount_geo.py), picked by each player in the client config
(host_fit/nautilus.mouth.json); the rider's seat and camera stay at the Shell Mount's neck.

The saw takes the head out of the aperture (the model's `body` part: the tentacles and mouths, at the back, since a
nautilus swims shell first) and the jar goes in its place, full size (the head in it is never scaled), facing out of
the opening the way the head looked. A full jar is far bigger than the opening (14 x 8), so it stands just behind it on
a long brass sled, its back to a rubber boot that seals the opening, held down by two brass hoops over its lid. Sled,
boot and hoops are fixed to the old head, so they pump with its swim and turn with its look, and the jar rides them. A
brass frame is bolted round the opening and held by a belt round the coil, clamped at each flank.

Frame: our px, y up, the creature's front toward -Z, origin at the centre of the shell's crown (as nautilus_mount_geo.py;
its docstring has the nautilus model's numbers). In this frame the aperture is the face z 12, x -7..7, y -18..-10
(y -18 is the creature's feet); the lower box's top (the ledge behind the coil) is y -10 for z 8..12; the shell's flanks
are x -7 and 7; its front face z -8. The head's pivot is (0, -14.5, 6.3); the swim stretches the head's part along z
(1, 1.2, 0.9) about it.

The jar (JarModel at the wide jars' 1.3 x 1.1, unscaled): base plate 14.3 across, lid top 14.3 over the base, valve to
about 16.5. Its base centre is at (0, -17, 20.75), on the sled: the jar is z 13.6..27.9, all of it behind the ledge's
edge (z 12), so nothing of it passes through the shell; at the swim's 0.9 its back comes to z 12.15. The bone's swim
stretch never reaches the jar (every seat is drawn rigid, the jar 1:1), so the jar moves out and in with the pump
(about 3 px out, 1.5 in) without its glass stretching. Lid top y -2.7, under the hoops' crossbars (y -2..-1).

The read: "a nautilus pushing its jar on a sled". The face shows from behind and from the sides; from the front the
shell hides it.

Bones: `rim` (the frame, the belt and its clamps: fixed to the shell) and `mouth` (the sled, its rails, the boot and
the hoops: fixed to the old head).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'brass': ('d99a35', 255), 'rubber': ('27262d', 255), 'steel': ('42464f', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}

LEDGE_Y, APERTURE_Z, FEET_Y = -10, 12, -18
BODY_PIVOT = (0, -14.5, 6.3)
BELT_Y = (-15, -13)
HOOPS_Z = ((15, 17), (24, 26))


def build():
    m = bbkit.Model('nautilus_mouth', MATS, budget=2, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('rim', [0, 0, 0])
    # the frame round the opening: a lintel on the ledge's back edge, a post outside each flank
    m.box('lintel', [-8, LEDGE_Y, 11], [8, LEDGE_Y + 1, APERTURE_Z], 'brass', 'rim', part='frame')
    for side, sx in (('w', -1), ('e', 1)):
        p0, p1 = sorted((sx * 7, sx * 9))
        m.box('post_' + side, [p0, FEET_Y + 1, 10], [p1, LEDGE_Y, 13], 'brass', 'rim', part='frame')
        # the belt along the flank, from the post to the front, and its clamp outside it
        x0, x1 = sorted((sx * 7, sx * 8))
        m.box('belt_' + side, [x0, BELT_Y[0], -8], [x1, BELT_Y[1], 10], 'brass', 'rim', part='belt')
        c0, c1 = sorted((sx * 8, sx * 10))
        m.box('clamp_' + side, [c0, BELT_Y[0] - 1, 1], [c1, BELT_Y[1] + 1, 3], 'steel', 'rim', part='belt')
    m.box('belt_front', [-8, BELT_Y[0], -9], [8, BELT_Y[1], -8], 'brass', 'rim', part='belt')
    # the mouth: a brass sled the jar stands on, a rail down each side of it, a rubber boot sealing the opening behind
    # the jar's back, and two brass hoops over the jar's lid
    m.bone('mouth', list(BODY_PIVOT))
    m.box('tray', [-9, FEET_Y, 10], [9, FEET_Y + 1, 30], 'brass', 'mouth')
    m.box('boot', [-7, FEET_Y + 1, 11], [7, LEDGE_Y, 13], 'rubber', 'mouth')
    for side, sx in (('w', -1), ('e', 1)):
        r0, r1 = sorted((sx * 8, sx * 9))
        m.box('rail_' + side, [r0, FEET_Y + 1, 14], [r1, FEET_Y + 3, 29], 'brass', 'mouth', part='rails')
        u0, u1 = sorted((sx * 9, sx * 10))
        for i, (z0, z1) in enumerate(HOOPS_Z):
            m.box('hoop_%s%d' % (side, i), [u0, FEET_Y + 1, z0], [u1, 0, z1], 'brass', 'mouth', part='hoop_%d' % i)
    for i, (z0, z1) in enumerate(HOOPS_Z):
        m.box('hoop_bar%d' % i, [-9, -2, z0], [9, -1, z1], 'brass', 'mouth', part='hoop_%d' % i)
    # stand-ins for the review renders: the shell and the full-size jar
    m.group('standin_shell', None)
    m.box('ss_upper', [-7, -10, -8], [7, 0, 8], 'stand', 'standin_shell')
    m.box('ss_lower', [-7, -18, -8], [7, -10, 12], 'standi', 'standin_shell')
    m.group('standin_jar', None)
    m.box('sj_base', [-7, -17, 14], [7, -16, 28], 'stand', 'standin_jar')
    m.box('sj_glass', [-6, -16, 15], [6, -4, 27], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, -4, 14], [7, -3, 28], 'stand', 'standin_jar')
    m.box('sj_valve', [-1, -3, 20], [1, -1, 22], 'standi', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'nautilus_mouth.bbmodel'))
