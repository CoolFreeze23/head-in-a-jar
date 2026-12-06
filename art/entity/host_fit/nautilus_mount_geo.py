"""The Shell Mount: the company's fitting for a nautilus host (Marine Division, Dry Dock 2). Geometry, UV layout,
placeholder sheet.

    python art/entity/host_fit/nautilus_mount_geo.py        # writes nautilus_mount.bbmodel, its placeholder and UV map

A nautilus is already a head in a shell, so the company keeps the shell. The saw takes the head out of the aperture
(the model's `body` part: the tentacles and mouths, at the back, since a nautilus swims shell first), and a Jet
Bellows goes in its place, pumping on the head's old schedule. The jar rides the crown in a Crown Cradle strapped round
the coil, and a siphon line runs from the aperture up the back of the coil to the jar.

Frame: our px, y up, the creature's front toward -Z, origin at the centre of the shell's crown (the top of the shell's
upper box). Numbers from the nautilus model (vanilla 26.2 NautilusModel.createBodyMesh, the adult; the supplier's is
the same):
- root at (0, 29, -6); shell at (0, -13, 5) under it: upper box x -7..7, y -10..0, z -7..9; lower box x -7..7,
  y 0..8, z -7..13 (its back face open: the aperture, 14 x 8), a plane at z 6 behind it (the cavity's wall).
  In this frame: the crown is y 0, x -7..7, z -8..8; the upper box's back face is z 8, the lower box's top (the ledge
  behind the coil) y -10, z 8..12; the aperture is the face z 12, y -18..-10 (y -18 is the creature's feet); the
  cavity runs from z 5 to 12.
- body (the head) at (0, -8.5, 12.3) under root: its pivot is at y -14.5, z 6.3 here; it pokes 5.3 px out of the
  aperture. Vanilla's swim clip scales it along z (1, 1.2, 0.9 each second) and turns it with the look (10 degrees at
  most). The bellows bone is drawn in that part's own frame (host_fit/nautilus.json), so it pumps and turns as the
  head did: the flange is 6 px deep (z 7..13) so that at 0.9 and 1.2 it still fills the aperture's face.
- The jar (JarModel at the wide jars' 1.3 x 1.1): base plate 14.3 x 1.1, glass 13 x 12.1, lid to 14.3, valve to
  about 16.5. Its base stands on the cradle's saddle plate, 1 px above the crown: the host file's neck is
  19 px (1.1875 blocks) over the feet. Nothing of the fitting enters the jar, and the jar is not scaled.

The read, close up and from 10 blocks: "a one-head submarine". A brass saddle and a rubber gasket ring under the jar,
two pairs of brass straps clamped down the coil's flanks, a black siphon hose up the back, and a rubber-and-brass
accordion where the tentacles were, pumping, its jet pointing back the way it pushes.

Bones: `cradle` (saddle, gasket ring, straps, the hose: fixed to the shell) and `bellows` (fixed to the old head).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'brass': ('d99a35', 255), 'rubber': ('27262d', 255), 'fold': ('3a3941', 255), 'steel': ('42464f', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}

# where things are, in this frame (see the docstring)
CROWN_X, CROWN_Z = 7, 8          # the crown's half width and half length
BACK_Z, LEDGE_Y, APERTURE_Z, FEET_Y = 8, -10, 12, -18
BODY_PIVOT = (0, -14.5, 6.3)
SADDLE_TOP = 1                   # the jar's base stands here
STRAPS_Z = ((-5, -3), (3, 5))


def build():
    m = bbkit.Model('nautilus_mount', MATS, budget=2, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('cradle', [0, 0, 0])
    # the saddle plate on the crown, the crown's length and a pixel over each flank
    m.box('saddle', [-9, 0, -CROWN_Z - 1], [9, SADDLE_TOP, CROWN_Z + 1], 'brass', 'cradle')
    # the rubber gasket ring round the jar's foot, 2 px tall on the saddle
    for name, f, t in (('gasket_front', [-8, 1, -8], [8, 3, -7]), ('gasket_back', [-8, 1, 7], [8, 3, 8]),
                       ('gasket_w', [-8, 1, -7], [-7, 3, 7]), ('gasket_e', [7, 1, -7], [8, 3, 7])):
        m.box(name, f, t, 'rubber', 'cradle', part='gasket')
    # two pairs of straps down the coil's flanks (on the shell's sides, x 7..8), each to a clamp
    for side, sx in (('w', -1), ('e', 1)):
        x0, x1 = sorted((sx * CROWN_X, sx * (CROWN_X + 1)))
        c0, c1 = sorted((sx * CROWN_X, sx * (CROWN_X + 2)))
        for i, (z0, z1) in enumerate(STRAPS_Z):
            m.box('strap_%s%d' % (side, i), [x0, -7, z0], [x1, 0, z1], 'brass', 'cradle', part='strap_%s%d' % (side, i))
            m.box('clamp_%s%d' % (side, i), [c0, -9, z0 - 1], [c1, -7, z1 + 1], 'steel', 'cradle', part='strap_%s%d' % (side, i))
    # the siphon line: from a cuff at the aperture's rim, along the ledge, up the coil's back to a cuff on the ring
    m.box('hose_rim_cuff', [-2, LEDGE_Y, 11], [2, LEDGE_Y + 3, APERTURE_Z], 'steel', 'cradle', part='hose')
    m.box('hose_ledge', [-1, LEDGE_Y, BACK_Z + 1], [1, LEDGE_Y + 2, 11], 'rubber', 'cradle', part='hose')
    m.box('hose_back', [-1, LEDGE_Y + 2, BACK_Z + 1], [1, 0, BACK_Z + 3], 'rubber', 'cradle', part='hose')
    m.box('hose_clip', [-2, -5, BACK_Z], [2, -4, BACK_Z + 4], 'steel', 'cradle', part='hose')
    m.box('hose_ring_cuff', [-2, 1, BACK_Z], [2, 4, BACK_Z + 2], 'brass', 'cradle', part='hose')
    # the Jet Bellows: a deep brass flange that fills the aperture, four folds, a nozzle ring and the jet
    m.bone('bellows', list(BODY_PIVOT))
    m.box('flange', [-6, FEET_Y, 7], [6, LEDGE_Y, 13], 'brass', 'bellows')
    # an accordion: lit ridges (10 x 6) between deep valleys (8 x 4), so the folds read from 10 blocks
    m.box('fold_a', [-5, -17, 13], [5, -11, 14], 'fold', 'bellows', part='folds')
    m.box('fold_b', [-4, -16, 14], [4, -12, 15], 'rubber', 'bellows', part='folds')
    m.box('fold_c', [-5, -17, 15], [5, -11, 16], 'fold', 'bellows', part='folds')
    m.box('fold_d', [-4, -16, 16], [4, -12, 17], 'rubber', 'bellows', part='folds')
    m.box('nozzle_ring', [-3, -17, 17], [3, -11, 18], 'brass', 'bellows', part='nozzle')
    m.box('nozzle', [-2, -16, 18], [2, -12, 19], 'steel', 'bellows', part='nozzle')
    # stand-ins for the review renders: the shell and the jar
    m.group('standin_shell', None)
    m.box('ss_upper', [-7, -10, -8], [7, 0, 8], 'stand', 'standin_shell')
    m.box('ss_lower', [-7, -18, -8], [7, -10, 12], 'standi', 'standin_shell')
    m.group('standin_jar', None)
    m.box('sj_base', [-7, 1, -7], [7, 2, 7], 'stand', 'standin_jar')
    m.box('sj_glass', [-6, 2, -6], [6, 14, 6], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 14, -7], [7, 15, 7], 'stand', 'standin_jar')
    m.box('sj_valve', [-2, 15, -2], [2, 17, 2], 'standi', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'nautilus_mount.bbmodel'))
