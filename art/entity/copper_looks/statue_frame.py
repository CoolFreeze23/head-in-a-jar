"""The copper golem every statue look is worn on, in the looks' own frame, and its stand-in for review renders.

The frame (the statue looks' geometry scripts under art/entity/copper_looks/ use it): our pixels, 16 to a block; the origin at the
foot of the golem standing (the statue block's bottom centre), y up, the golem's face toward -Z, +X the golem's own
right. This is the statue's space once the block's turn by its facing is applied: vanilla 26.2's
CopperGolemStatueBlockRenderer (and the supplier's, the same numbers) turns the model a half turn about z, so this
frame's (x, y, z) is the model's (-x, -y, z).

Numbers, read off 26.2's CopperGolemModel.createBodyLayer (the supplier's layer definition is the same), standing:
- body 8 x 6 x 6: x -4..4, y 5..11, z -3..3; its part's pivot (0, 5, 0);
- head 8 x 5 x 10: x -4..4, y 11..16, z -5..5 (it overhangs the body 2 px front and back); pivot (0, 11, 0);
  the nose 2 x 3 x 2 at x -1..1, y 10..13, z -6..-4 (1 px proud, 1 px below the jaw); the antenna stalk 2 x 4 x 2 at
  y 16..20 and the bulb 4 x 4 x 4 at y 20..24;
- the eyes: 2 x 2 texels on the head's front at x +-1..+-3, y 12..14 (the sheet's u 11-12 and 15-16, v 12-13);
- arms 3 x 10 x 4 hanging from the body's top corners (pivots (+-4, 11, 0)) to y 2; legs 4 x 5 x 4, y 0..5.
The statue's other three poses move these parts; StatueFrames (the mod's code) carries each pose's frames, measured
from 26.2's createRunningPoseBodyLayer / createSittingPoseBodyLayer / createStarPoseBodyLayer, and draws every look
authored here (in the standing pose) in the pose's own body or head frame.

The house rules for things worn on it (the creative pass): nothing smaller than 2 texels is relied on to read from 10
blocks, and nothing worn is copper-coloured (the golem goes orange, brown, green and teal).
"""
BODY = ((-4, 5, -3), (4, 11, 3))
BODY_PIVOT = (0, 5, 0)
HEAD = ((-4, 11, -5), (4, 16, 5))
HEAD_PIVOT = (0, 11, 0)
NOSE = ((-1, 10, -6), (1, 13, -4))
STALK = ((-1, 16, -1), (1, 20, 1))
BULB = ((-2, 20, -2), (2, 24, 2))
EYES_Y = (12, 14)
# the sitting statue's body, in THIS frame's standing body coordinates (StatueFrames moves the standing body's box onto
# the sitting one's front plate: its front face, its height): 9 deep instead of 6, so a ring round it runs to z 6
SIT_BODY = ((-4, 5, -3), (4, 11, 6))

STANDIN_MATS = {'golem_c': ('c87456', 255), 'golem_d': ('7b3720', 255), 'golem_e': ('3e190c', 255),
                'stand': ('eba688', 255)}


def golem_standin(m):
    """The standing golem's parts, in a standin_golem group (never exported, never on the shipped sheet)."""
    m.group('standin_golem', None)
    g = 'standin_golem'
    m.box('sg_body', *BODY, 'golem_c', g)
    m.box('sg_head', *HEAD, 'golem_c', g)
    m.box('sg_nose', *NOSE, 'golem_d', g)
    m.box('sg_stalk', *STALK, 'golem_d', g)
    m.box('sg_bulb', *BULB, 'golem_c', g)
    for s in (-1, 1):
        x0, x1 = sorted((s * 1, s * 3))
        m.box('sg_eye_%s' % ('r' if s > 0 else 'l'), [x0, EYES_Y[0], -6], [x1, EYES_Y[1], -5], 'golem_e', g)
        ax0, ax1 = sorted((s * 4, s * 7))
        m.box('sg_arm_%s' % ('r' if s > 0 else 'l'), [ax0, 2, -2], [ax1, 12, 2], 'golem_c', g)
        lx0, lx1 = sorted((0, s * 4))
        m.box('sg_leg_%s' % ('r' if s > 0 else 'l'), [lx0, 0, -2], [lx1, 5, 2], 'golem_d', g)
