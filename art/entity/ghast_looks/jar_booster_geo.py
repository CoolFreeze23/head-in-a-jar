"""The Jar Booster Seat: where a jar rides when it drives a happy ghast, strapped in. Geometry, UV layout, placeholder.

    python art/entity/ghast_looks/jar_booster_geo.py        # writes jar_booster.bbmodel, its placeholder and UV map

Unlike the other looks this is at our normal scale (it is the jar's size, not the ghast's): our px, origin at the
jar's feet (the bottom centre of its base plate, where the game draws the jar), y up, the jar's front toward -Z.
GhastLooks draws it under the first passenger when that passenger is a player in jar form, turned with the ghast.

The jar it fits (JarModel, at the house size): base plate 11 x 1, glass 10 x 11, lid 11 x 1 at y 12..13, valve
3 x 2 (y 12.5..14.5, x and z -1.5..1.5), side pipes at x +-5..6. Nothing of the seat enters the jar, and the jar is
not moved (its seat is frozen): the seat is built round it.

The read, close up and from the seat behind: "a child's car seat, for a head". A squat ring of the Cradle's dark
rubber round the jar's foot with a brass lip, a padded high back, and a webbing strap over the lid that buckles on
top beside the valve. The strap is two bones hinged at the ring: open, each half hangs outside the ring; on boarding
they swing up over the lid and click shut (GhastLooks, easeInQuad into the buckle, then a 1 px settle).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, 'kit'))
sys.path.insert(0, HERE)
import bbkit  # noqa: E402

MATS = {'rubber': ('27262d', 255), 'pad': ('3a3941', 255), 'brass': ('d99a35', 255), 'webbing': ('42464f', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}

RING_IN, RING_OUT, RING_TOP = 6, 8, 3
STRAP_Z = (3, 5)


def build():
    m = bbkit.Model('jar_booster', MATS, budget=3, tex_w=64, glass=('glass_s',))
    m.bone('seat', [0, 0, 0])
    # the ring round the jar's foot (a half pixel clear of its 11 x 11 base plate)
    m.box('ring_front', [-RING_OUT, 0, -RING_OUT], [RING_OUT, RING_TOP, -RING_IN], 'rubber', 'seat', part='ring')
    m.box('ring_back', [-RING_OUT, 0, RING_IN], [RING_OUT, RING_TOP, RING_OUT], 'rubber', 'seat', part='ring')
    m.box('ring_w', [-RING_OUT, 0, -RING_IN], [-RING_IN, RING_TOP, RING_IN], 'rubber', 'seat', part='ring')
    m.box('ring_e', [RING_IN, 0, -RING_IN], [RING_OUT, RING_TOP, RING_IN], 'rubber', 'seat', part='ring')
    # the padded high back, behind the ring, a pixel taller than the lid
    m.box('back', [-7, 0, RING_OUT], [7, 14, RING_OUT + 3], 'pad', 'seat')
    m.box('back_rail', [-8, 14, RING_OUT - 1], [8, 15, RING_OUT + 4], 'brass', 'seat')
    # the strap: two halves hinged at the ring's top, each up the jar's side and over the lid to the buckle
    z0, z1 = STRAP_Z
    m.bone('strap_a', [-7, RING_TOP, (z0 + z1) / 2])
    m.box('strap_a_side', [-7, RING_TOP, z0], [-6, 14, z1], 'webbing', 'strap_a', part='strap_a')
    m.box('strap_a_top', [-6, 13, z0], [0, 14, z1], 'webbing', 'strap_a', part='strap_a')
    m.bone('strap_b', [7, RING_TOP, (z0 + z1) / 2])
    m.box('strap_b_side', [6, RING_TOP, z0], [7, 14, z1], 'webbing', 'strap_b', part='strap_b')
    m.box('strap_b_top', [0, 13, z0], [6, 14, z1], 'webbing', 'strap_b', part='strap_b')
    m.box('buckle', [-2, 14, z0 - 1], [2, 15, z1 + 1], 'brass', 'strap_b')
    # the jar, for the review renders only
    m.group('standin_jar', None)
    m.box('sj_base', [-5.5, 0, -5.5], [5.5, 1, 5.5], 'stand', 'standin_jar')
    m.box('sj_glass', [-5, 1, -5], [5, 12, 5], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-5.5, 12, -5.5], [5.5, 13, 5.5], 'stand', 'standin_jar')
    m.box('sj_valve', [-1.5, 13, -1.5], [1.5, 14.5, 1.5], 'standi', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'jar_booster.bbmodel'))
