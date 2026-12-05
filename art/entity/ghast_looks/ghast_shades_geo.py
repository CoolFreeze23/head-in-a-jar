"""Executive Shades: the sunglasses that drop onto each entourage ghast's face when the Executive plays its premium
jingle. Geometry, UV layout, placeholder sheet.

    python art/entity/ghast_looks/ghast_shades_geo.py       # writes ghast_shades.bbmodel, its placeholder and UV map

The frame is ghast_frame's (our px, origin at the cube's bottom centre, y up, face toward -Z). The read: "four
bouncers": a black bar across a white face. One dark mass (two tapered lenses 5 x 3 texels over the closed eyes on row 5,
under a heavier brow bar), one light accent (the brass bridge, set back between the lenses), and the arms running
back along both flanks, so the side view reads as glasses too. Nothing moves inside it: the drop, the bob and the
lift are the whole piece (GhastLooks, from the jingle's start tick), so it is one bone, pivoted at the lenses.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, 'kit'))
sys.path.insert(0, HERE)
import bbkit  # noqa: E402
import ghast_frame as G  # noqa: E402

MATS = {'lens': ('27262d', 255), 'frame': ('141318', 255), 'brass': ('d99a35', 255)}
MATS.update(G.STANDIN_MATS)

FACE = -G.HALF        # the face's plane, z -32


def build():
    m = bbkit.Model('ghast_shades', MATS, budget=1, tex_w=256)
    m.bone('shades', [0, 42, FACE - 2])
    for side, s in (('a', -1), ('b', 1)):
        x0, x1 = sorted((s * 4, s * 24))
        m.box('lens_%s' % side, [x0, 38, FACE - 2], [x1, 46, FACE], 'lens', 'shades', part='lens_%s' % side)
        # the wayfarer's lower edge, a half texel in at each end: the lens tapers
        l0, l1 = sorted((s * 6, s * 22))
        m.box('lens_low_%s' % side, [l0, 34, FACE - 2], [l1, 38, FACE], 'lens', 'shades', part='lens_%s' % side)
        # the arm: along the face to the corner, then back along the flank
        a0, a1 = sorted((s * 26, s * G.HALF))
        m.box('arm_front_%s' % side, [a0, 44, FACE - 2], [a1, 48, FACE], 'frame', 'shades', part='arm_%s' % side)
        f0, f1 = sorted((s * G.HALF, s * (G.HALF + 2)))
        m.box('arm_flank_%s' % side, [f0, 44, FACE - 2], [f1, 48, FACE + 20], 'frame', 'shades', part='arm_%s' % side)
    m.box('brow', [-26, 46, FACE - 4], [26, 50, FACE], 'frame', 'shades')
    m.box('bridge', [-4, 40, FACE - 1], [4, 44, FACE], 'brass', 'shades')
    G.ghast_standin(m, with_tentacles=False)
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'ghast_shades.bbmodel'))
