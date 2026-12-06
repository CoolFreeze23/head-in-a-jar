"""The Mouth Mount, small: the company's other fitting for a downsized head on a nautilus, the jar in the shell's mouth
where the head was. Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/nautilus_mouth_small_geo.py   # writes nautilus_mouth_small.bbmodel, its placeholder and UV map

The player's Mouth choice for a downsized head: the first cut's Mouth Mount (a jar on a brass tray between rubber
cheeks, a brass frame round the opening, a belt round the coil), brought back round the Reduced Jar. The full-size
Mouth Mount (nautilus_mouth) stays for a full-size head.

Frame: as nautilus_mount_geo.py: our px, y up, the creature's front toward -Z, origin at the centre of the shell's crown.
The aperture is the face z 12, x -7..7, y -18..-10 (y -18 is the creature's feet), 8 px tall; the lower box's top (the
ledge) is y -10 for z 8..12. The head's pivot is (0, -14.5, 6.3).

The Reduced Jar is 9 px to its lid (10 to the valve), a pixel more than the opening, so it cannot stand inside the
shell: it stands in the mouth, its back against a rubber bulkhead that closes the opening (z 11..12), facing out of the
mouth as the head did. Its base centre is (0, -16, 17) (the jar z 12.5..21.5), on the cup's floor on a brass tray
(y -18..-17, the creature's feet line), between two rubber cheeks. Tray, bulkhead and cheeks are fixed to the old head,
so they pump with its swim and turn with its look; the jar rides them (its seat in the head's frame, never stretched).
The frame and belt are on the shell.

Bones: `rim` (the frame, the belt and its clamps: on the shell), `mouth` (the tray, the bulkhead and the cheeks: on the
old head) and `socket` (the cup, in the seat's own frame).
The read, close up and from 10 blocks: "a hermit in a shell": a small jar looking out of the shell's mouth.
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
FOOT = 9    # the Reduced Jar's base plate (JarModel.reduced())
JAR_Z = 17  # the jar's base centre (z), its back half a pixel off the bulkhead


def build():
    m = bbkit.Model('nautilus_mouth_small', MATS, budget=3, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('rim', [0, 0, 0])
    # the frame round the opening: a lintel on the ledge's back edge, a post outside each flank
    m.box('lintel', [-8, LEDGE_Y, 11], [8, LEDGE_Y + 1, APERTURE_Z], 'brass', 'rim', part='frame')
    for side, sx in (('w', -1), ('e', 1)):
        p0, p1 = sorted((sx * 7, sx * 9))
        m.box('post_' + side, [p0, FEET_Y + 1, 10], [p1, LEDGE_Y, 13], 'brass', 'rim', part='frame')
        x0, x1 = sorted((sx * 7, sx * 8))
        m.box('belt_' + side, [x0, BELT_Y[0], -8], [x1, BELT_Y[1], 10], 'brass', 'rim', part='belt')
        c0, c1 = sorted((sx * 8, sx * 10))
        m.box('clamp_' + side, [c0, BELT_Y[0] - 1, 1], [c1, BELT_Y[1] + 1, 3], 'steel', 'rim', part='belt')
    m.box('belt_front', [-8, BELT_Y[0], -9], [8, BELT_Y[1], -8], 'brass', 'rim', part='belt')
    # the mouth: a rubber bulkhead closing the opening, a brass tray out of it, rubber cheeks either side of the jar
    m.bone('mouth', list(BODY_PIVOT))
    m.box('bulkhead', [-6, FEET_Y + 1, 11], [6, LEDGE_Y, 12], 'rubber', 'mouth')
    m.box('tray', [-6, FEET_Y, 10], [6, FEET_Y + 1, JAR_Z + 6], 'brass', 'mouth')
    for side, sx in (('w', -1), ('e', 1)):
        x0, x1 = sorted((sx * 6, sx * 8))
        m.box('cheek_' + side, [x0, FEET_Y + 1, 12], [x1, FEET_Y + 6, JAR_Z + 4], 'rubber', 'mouth', part='cheeks')
    # the cup round the Reduced Jar's foot
    m.bone('socket', [0, 0, 0])
    i, o = FOOT / 2.0, FOOT / 2.0 + 1
    m.box('socket_floor', [-i, -1, -i], [i, 0, i], 'brass', 'socket')
    for name, f, t in (('front', [-o, -1, -o], [o, 2, -i]), ('back', [-o, -1, i], [o, 2, o]),
                       ('w', [-o, -1, -i], [-i, 2, i]), ('e', [i, -1, -i], [o, 2, i])):
        m.box('socket_ring_' + name, f, t, 'brass', 'socket', part='socket_ring')
    # stand-ins for the review renders: the shell and the Reduced Jar
    m.group('standin_shell', None)
    m.box('ss_upper', [-7, -10, -8], [7, 0, 8], 'stand', 'standin_shell')
    m.box('ss_lower', [-7, -18, -8], [7, -10, 12], 'standi', 'standin_shell')
    m.group('standin_jar', None)
    m.box('sj_base', [-4.5, -16, JAR_Z - 4.5], [4.5, -15, JAR_Z + 4.5], 'stand', 'standin_jar')
    m.box('sj_glass', [-4, -15, JAR_Z - 4], [4, -8, JAR_Z + 4], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-4.5, -8, JAR_Z - 4.5], [4.5, -7, JAR_Z + 4.5], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'nautilus_mouth_small.bbmodel'))
