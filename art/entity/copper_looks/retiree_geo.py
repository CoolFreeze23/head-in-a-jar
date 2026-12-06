"""The Badge Stays On: what a retired staff golem's statue still wears. Geometry, UV layout, placeholder sheet.

    python art/entity/copper_looks/retiree_geo.py        # writes retiree.bbmodel, its placeholder and UV map

"Retired: Gary (Copper Golem), Team Lead, 1,204 tasks. Gary is still wearing his lanyard. Nobody has asked for it back."

The frame is statue_frame's (our px, the statue block's bottom centre, y up, the golem's face toward -Z, +X its right),
authored on the standing golem; StatueFrames moves each bone into the pose the statue petrified in (the body bones on
the pose's body, so a running statue's badge tilts with its body and a sitting one's rides its front plate).

The read from 10 blocks (a texel is about 5 screen px there): a white card on the chest of a green statue, a red
ribbon across it, the cord a coloured line under the head's overhang. Nothing is copper-coloured.

Bones (9, none animated: a statue does not sway; the alternatives, `cord_sit` and `card_1..3`, are hidden in the file
so the face checks compare only what is drawn together; the code picks one of each):
    cord          the lanyard's loop round the body's top, under the head's overhang (the body's box grown by half a
                  pixel, its top and bottom faces left out: the top is inside the head); tinted the employer's colour
    cord_sit      the same loop round the sitting statue's deeper body (9 deep): drawn instead of `cord` when sitting
    strands       the two short strands from the loop down to the card's top corners; tinted with the cord
    card_0..3     the card by grade, one drawn (as the worn badge: an Intern's plain white card; an Associate's brass
                  foot; a Senior's brass head too; a Team Lead's brass all round): 4 x 4 on the chest, 1 px proud,
                  off the middle to the golem's left so the tie has room on its right; the face (2 x 2 in the employer's colour)
                  is drawn on it by code, as the worn badge's is
    ribbon        RETIRED: a red ribbon corner to corner across the card, 1 px proud of it (turned 45 degrees)
    tie           a Team Lead's navy tie beside the card: a 2 px knot at the loop, a 1 px blade, a 2 px broad end
The closed eyes are not in this model: they are drawn by code from the statue's own texture (the stage's copper), two
2 x 2 lids over the eye texels with a dark lash row, so they match the statue under any stage or resource pack.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
sys.path.insert(0, HERE)
import bbkit  # noqa: E402
import statue_frame as G  # noqa: E402

MATS = {'cord': ('adadad', 255), 'card': ('efe9d8', 255), 'ribbon': ('bd5444', 255), 'navy': ('4f6087', 255)}
MATS.update(G.STANDIN_MATS)

CARD = ((-3, 5, -4), (1, 9, -3))           # x, y, z from and to; its face (code) at x -2..0, y 6..8
CARD_CENTRE = (-1, 7)
CORD_Y = (10, 11)                            # the loop: the body's top row (the head's underside is at y 11)


def build():
    m = bbkit.Model('retiree', MATS, budget=9, tex_w=64)
    body = G.BODY_PIVOT
    (bx0, _by0, bz0), (bx1, _by1, bz1) = G.BODY
    m.bone('cord', list(body))
    m.box('cord_loop', [bx0, CORD_Y[0], bz0], [bx1, CORD_Y[1], bz1], 'cord', 'cord', off=('up', 'down'), inflate=0.5)
    (sx0, _sy0, sz0), (sx1, _sy1, sz1) = G.SIT_BODY
    m.bone('cord_sit', list(body), hidden=True)
    m.box('cord_sit_loop', [sx0, CORD_Y[0], sz0], [sx1, CORD_Y[1], sz1], 'cord', 'cord_sit', off=('up', 'down'), inflate=0.5)
    m.bone('strands', list(body))
    (cx0, cy0, cz0), (cx1, cy1, cz1) = CARD
    m.box('strand_a', [cx0, cy1, cz0], [cx0 + 1, CORD_Y[0], cz1], 'cord', 'strands')
    m.box('strand_b', [cx1 - 1, cy1, cz0], [cx1, CORD_Y[0], cz1], 'cord', 'strands')
    for g in range(4):
        m.bone('card_%d' % g, list(body), hidden=g > 0)
        m.box('card_%d_box' % g, [cx0, cy0, cz0], [cx1, cy1, cz1], 'card', 'card_%d' % g)
    m.bone('ribbon', list(body))
    m.box('ribbon_band', [CARD_CENTRE[0] - 3, CARD_CENTRE[1] - 0.5, cz0 - 1], [CARD_CENTRE[0] + 3, CARD_CENTRE[1] + 0.5, cz0],
          'ribbon', 'ribbon', rotation=[0, 0, 45], origin=[CARD_CENTRE[0], CARD_CENTRE[1], cz0 - 0.5])
    m.bone('tie', list(body))
    m.box('tie_knot', [2, 9, cz0], [4, CORD_Y[0], cz1], 'navy', 'tie', part='tie')
    m.box('tie_blade', [2, 6, cz0], [3, 9, cz1], 'navy', 'tie', part='tie')
    m.box('tie_end', [2, 5, cz0], [4, 6, cz1], 'navy', 'tie', part='tie')
    G.golem_standin(m)
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'retiree.bbmodel'))
