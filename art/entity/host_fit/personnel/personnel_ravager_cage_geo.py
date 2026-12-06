"""The Cage Bracket: Heavy Plant's fitting for a ravager host. Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/personnel/personnel_ravager_cage_geo.py

A ravager leads with its head, so Heavy Plant puts the jar where the head was, out in front of the shoulders, and
holds it there in a steel cage bracket clamped round the stub of the neck: a floor plate with a hazard-striped edge,
four corner posts and a top hoop, a back plate bolted to the neck's front, and a clamp band over the neck. The cage is
drawn in the neck's own frame, so the jar lunges with the bite (the neck runs 12 px forward and back), shakes with
the stun and stands with the roar.

Numbers (vanilla 1.21.1 RavagerModel.createBodyLayer; the renderer does not scale it): `neck` at (0, -7, 5.5), its box
(-5, -1, -18) 10 x 10 x 18, so model x -5..5, y -8..2, z -12.5..5.5; the body's front face is z -8 (its top y -12),
so 4.5 px of neck stand proud of it. The head (gone, with its horns and mouth) hung off the neck at (0, 9, -11.5), its
box 16 x 20 x 16 reaching z -25.5.

Frame: our px, y up, front -Z, origin at the seat (the jar's base centre), model (0, 2, -21.5): at the neck's
underside, 9 px in front of the neck's front face. Here the neck's front is z 9, its top y 10, its sides x +-5; the
body's front z 13.5. The ring (16 px) stands on the floor plate, a pixel off the back plate.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'floor': ('42464f', 255), 'post': ('5c616b', 255), 'band': ('7b818b', 255), 'stand': ('eba688', 255),
        'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}
NECK_FRONT, NECK_TOP, POST = 9, 10, 14


def build():
    m = bbkit.Model('personnel_ravager_cage', MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('cage', [0, 0, 0])
    # the floor runs back under the neck's stub to the chest
    m.box('floor', [-9, -1, -9], [9, 0, 13], 'floor', 'cage')
    m.box('backplate', [-7, 0, NECK_FRONT - 1], [7, 8, NECK_FRONT], 'band', 'cage')
    for name, x, z in (('post_nw', -9, -9), ('post_ne', 8, -9), ('post_sw', -9, 7), ('post_se', 8, 7)):
        m.box(name, [x, 0, z], [x + 1, POST, z + 1], 'post', 'cage')
    m.box('hoop_n', [-8, POST - 1, -9], [8, POST, -8], 'post', 'cage', part='hoop')
    m.box('hoop_s', [-8, POST - 1, 7], [8, POST, 8], 'post', 'cage', part='hoop')
    m.box('hoop_w', [-9, POST - 1, -8], [-8, POST, 7], 'post', 'cage', part='hoop')
    m.box('hoop_e', [8, POST - 1, -8], [9, POST, 7], 'post', 'cage', part='hoop')
    # the clamp band round the neck's stub
    m.box('clamp_w', [-6, 0, 10], [-5, NECK_TOP + 1, 12], 'band', 'cage', part='clamp')
    m.box('clamp_e', [5, 0, 10], [6, NECK_TOP + 1, 12], 'band', 'cage', part='clamp')
    m.box('clamp_top', [-5, NECK_TOP, 10], [5, NECK_TOP + 1, 12], 'band', 'cage', part='clamp')
    m.group('standin_neck', None)
    m.box('sn_neck', [-5, 0, NECK_FRONT], [5, NECK_TOP, 13.5], 'standi', 'standin_neck')
    m.box('sn_body', [-7, -6, 13.5], [7, 14, 20], 'stand', 'standin_neck')
    m.group('standin_jar', None)
    m.box('sj_ring', [-8, -0.5, -8], [8, 1.5, 8], 'standi', 'standin_jar')
    m.box('sj_glass', [-6.5, 1, -6.5], [6.5, 14, 6.5], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 14, -7], [7, 15, 7], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'personnel_ravager_cage.bbmodel'))
