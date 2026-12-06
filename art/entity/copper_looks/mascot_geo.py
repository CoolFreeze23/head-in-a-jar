"""Week Dressing: what a site's Mascot statue wears for the week the Time Clock read at dawn, and the clock's week
card. Geometry, UV layout, placeholder sheet.

    python art/entity/copper_looks/mascot_geo.py         # writes mascot.bbmodel, its placeholder and UV map

"Crunch Week has begun. It ends when you turn the statue round. Nobody has ever turned the statue round."

The statue pieces are in statue_frame's frame (the standing golem, the statue block's bottom centre, y up, face -Z,
+X the golem's right); StatueFrames draws each in its pose's head or body frame. The week card is in the Time Clock's
own frame (art/machines/time_clock: its block's bottom centre, front -Z; the cabinet is x -6..6, y 7..15, z -2..4 under
a 1 px awning at y 15..16 out to x +-7; the punch station is on the x -6 flank, so the card hangs on the x +6 flank).

The read from 10 blocks: a red band round a running statue's head; a white towel round a sitting one's shoulders with
its two ends down its front; a striped paper hat on the star's antenna bulb and a line of bunting from its raised
right hand to the clock; a coloured card on the clock's flank (red, green, gold). Standing (business as usual) wears
nothing.

Bones (8, none animated; one or two drawn at a time):
    sweatband         head: a 2 px red band round the head over the eyes (the head's box grown half a pixel, top
                      and bottom left out)
    towel             body: a white towel round the sitting statue's deeper body under the head (grown half a
                      pixel, top and bottom left out), with a blue hotel stripe
    towel_ends        body: its two ends hanging down the chest, 2 x 3 each, half a pixel proud of the towel
    party_hat         head: a stepped paper cone on the antenna bulb (4 x 2 x 4 then 2 x 2 x 2, red and white rows, a
                      yellow tip), tipped 12 degrees to the golem's left
    pennant           one bunting pennant (4 wide, 4 deep at its point, a 1 px card), drawn along the bunting's line by
                      code at each point, tinted in turn red, yellow and blue (painted in the tint ramp)
    week_crunch       the clock's card for Crunch Week: red, a white stopwatch
    week_wellness     Wellness Week: green, a pale leaf
    week_celebration  Celebration: gold, a white star
    (each card hangs on a 1 px string from the awning; the bunting's own line is a code-drawn cord)
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
sys.path.insert(0, HERE)
import bbkit  # noqa: E402
import statue_frame as G  # noqa: E402

MATS = {'band': ('bd5444', 255), 'towel': ('fdf9eb', 255), 'hat': ('bd5444', 255), 'pennant': ('d2d2d2', 255),
        'card': ('bd5444', 255), 'string': ('b59a5a', 255)}
MATS.update(G.STANDIN_MATS)

WEEKS = ('crunch', 'wellness', 'celebration')
# the card on the clock's x +6 flank: 4 wide (z), 5 tall, 1 px off the flank; its string to the awning's underside
CARD = ((6, 9, -1), (7, 14, 3))


def build():
    m = bbkit.Model('mascot', MATS, budget=9, tex_w=64)
    # ---- the head: the sweatband, the party hat
    (hx0, _hy0, hz0), (hx1, _hy1, hz1) = G.HEAD
    m.bone('sweatband', list(G.HEAD_PIVOT))
    m.box('band', [hx0, 14, hz0], [hx1, 16, hz1], 'band', 'sweatband', off=('up', 'down'), inflate=0.5)
    top = G.BULB[1][1]
    m.bone('party_hat', [0, top, 0], rot=[0, 0, 12])
    m.box('hat_base', [-2, top, -2], [2, top + 2, 2], 'hat', 'party_hat', part='hat')
    m.box('hat_top', [-1, top + 2, -1], [1, top + 4, 1], 'hat', 'party_hat', part='hat')
    # ---- the body (sitting): the towel round the deeper body, its ends down the chest
    (sx0, _sy0, sz0), (sx1, _sy1, sz1) = G.SIT_BODY
    m.bone('towel', list(G.BODY_PIVOT))
    m.box('towel_wrap', [sx0, 8, sz0], [sx1, 11, sz1], 'towel', 'towel', off=('up', 'down'), inflate=0.5)
    m.bone('towel_ends', list(G.BODY_PIVOT))
    for i, x in enumerate((-3, 1)):
        m.box('towel_end_%d' % i, [x, 5, sz0 - 1], [x + 2, 8, sz0], 'towel', 'towel_ends')
    # ---- a pennant, at the origin (code places each one on the line, its top edge on the line)
    m.bone('pennant', [0, 0, 0], hidden=True)
    m.box('pennant_card', [-2, -4, 0], [2, 0, 1], 'pennant', 'pennant')
    # ---- the clock's week cards (the clock's frame), each on its string
    (cx0, cy0, cz0), (cx1, cy1, cz1) = CARD
    for w in WEEKS:
        m.bone('week_' + w, [cx0, cy1, (cz0 + cz1) / 2], hidden=w != 'crunch')
        m.box('week_%s_card' % w, [cx0, cy0, cz0], [cx1, cy1, cz1], 'card', 'week_' + w, part='week_' + w)
        m.box('week_%s_string' % w, [cx0, cy1, 0.5], [cx1, cy1 + 1, 1.5], 'string', 'week_' + w, part='week_' + w)
    G.golem_standin(m)
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'mascot.bbmodel'))
