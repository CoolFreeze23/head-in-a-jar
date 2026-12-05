"""The Team Lead's tie, ghast size: the navy tie a Team Lead happy ghast wears under its smile, beside its ID card.
Geometry, UV layout, placeholder sheet.

    python art/entity/ghast_looks/ghast_tie_geo.py          # writes ghast_tie.bbmodel, its placeholder and UV map

The frame is ghast_frame's (our px, origin at the cube's bottom centre, y up, face toward -Z). Every species' tie is
two flat quads on the lanyard's hang (a 1 px blade and a 3 x 2 broad end); drawn at the ghast's scale that read as a
cross, a hilt with a blade, when seen in the game. So the happy ghast's is a model:
a knot over the lanyard's cord (row 13), a blade that widens as it falls and ends in a point, 2 px thick, a regimental
stripe across it. It hangs on the ghast's left of the card (this frame's -x), in the gap between the front tentacles
(x -21..-9 here), so it can swing back without meeting them; the card hangs at the front centre (x -10..10).

One bone, `tie`, pivoted at the knot: GhastLooks swings it (a pendulum behind the ghast's travel).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, 'kit'))
sys.path.insert(0, HERE)
import bbkit  # noqa: E402
import ghast_frame as G  # noqa: E402

MATS = {'navy': ('4f6087', 255), 'knot': ('34405e', 255)}
MATS.update(G.STANDIN_MATS)

X = -16              # the tie's middle
FACE = -G.HALF
PIVOT = (X, 12, FACE - 2)
# (half width, top, bottom) of each step of the blade, top to bottom: it widens, then comes to a point
BLADE = [(3, 4, -4), (4, -4, -18), (2, -18, -22), (1, -22, -24)]


def build():
    m = bbkit.Model('ghast_tie', MATS, budget=1, tex_w=256)
    m.bone('tie', list(PIVOT))
    # the knot sits over the cord (y 8..12), a texel proud of it
    m.box('knot', [X - 4, 4, FACE - 4], [X + 4, 12, FACE], 'knot', 'tie')
    for i, (hw, top, bottom) in enumerate(BLADE):
        m.box('blade_%d' % i, [X - hw, bottom, FACE - 2], [X + hw, top, FACE], 'navy', 'tie', part='blade')
    G.ghast_standin(m)
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'ghast_tie.bbmodel'))
