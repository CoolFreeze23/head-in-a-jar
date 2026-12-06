"""The copper golem every look is worn on, in the looks' own frame, and its stand-in for review renders.

The frame (every geometry script under art/entity/copper_looks/ uses it): our pixels, 16 to a block; the origin at the
golem's feet (the bottom centre of its legs), y up, the golem's face toward -Z, x as the model's x (the golem's own
right is -x). One golem texel is one pixel: the golem's sheet is 64 x 64 for a 64 x 64 layout, 1 texel = 1 px.

Numbers (vanilla 26.2 `CopperGolemModel.createBodyLayer`; the supplier's layer definition has the same parts, boxes and
pivots, without 26.2's mesh-wide translation by 24 px: its renderer moves the model down 1.5 blocks instead, so every
part's own space is the same in both):
- body: pivot 5 px up, box 8 x 6 x 6 (x -4..4, y 5..11, z -3..3);
- head (a child of the body): pivot on the body's top (y 11); its boxes, head-local y down:
  the head 8 x 5 x 10 (x -4..4, y -5..0, z -5..5, inflated 0.015: it overhangs the body 2 px front and back),
  the nose 2 x 3 x 2 (x -1..1, y -2..1, z -6..-4: 1 px out and dangling 1 px under the jaw),
  the antenna stalk 2 x 4 x 2 (y -9..-5, deflated 0.015) and the bulb 4 x 4 x 4 (y -13..-9, deflated 0.015);
  so the head is y 11..16 here, the stalk 16..20 and the bulb 20..24;
- arms 3 x 10 x 4 hanging from the body's top corners (pivots (+-4, 11, 0)), from y 12 down to y 2;
- legs 4 x 5 x 4 under the body (y 0..5), side by side (x -4..0 and 0..4).
- The eyes: 2 x 2 texels on the head's front face (columns 1-2 and 5-6 of 8, rows 2-3 of 5): x +-1..+-3,
  head-local y -3..-1 (y 12..14 here). The supplier's `*_eyes.png` (26.2: `*_eyes` too) lights the same texels:
  ffa851 / ffdd99 / fff7d2.

The house rule for things worn on it (rel84-creative "What I checked first"): at 10 blocks one texel is about 5 screen
pixels, so nothing smaller than 2 texels is relied on to read, and nothing worn is copper-coloured (the golem goes
orange, brown, green and teal; navy, white, red, yellow and the employer's colour always contrast).
"""
# the body, the head's frame, the bulb, the arms (y up, this frame)
BODY = ((-4, 5, -3), (4, 11, 3))
HEAD = ((-4, 11, -5), (4, 16, 5))
NOSE = ((-1, 10, -6), (1, 13, -4))
STALK = ((-1, 16, -1), (1, 20, 1))
BULB = ((-2, 20, -2), (2, 24, 2))
ARMS = (((-7, 2, -2), (-4, 12, 2)), ((4, 2, -2), (7, 12, 2)))
LEGS = (((-4, 0, -2), (0, 5, -2 + 4)), ((0, 0, -2), (4, 5, 2)))
EYES = (((-3, 12, -5), (-1, 14, -5)), ((1, 12, -5), (3, 14, -5)))
HEAD_TOP = 16

STANDIN_MATS = {'copper': ('c26b4c', 255), 'copper_d': ('7b3720', 255), 'copper_l': ('e3826c', 255),
                'eye': ('ffdd99', 255)}


def golem_standin(m, arms=True):
    """The golem at rest in a standin_golem group (never exported)."""
    m.group('standin_golem', None)
    m.box('sgl_body', *BODY, 'copper', 'standin_golem')
    m.box('sgl_head', *HEAD, 'copper_l', 'standin_golem')
    m.box('sgl_nose', *NOSE, 'copper', 'standin_golem')
    m.box('sgl_stalk', STALK[0], STALK[1], 'copper_d', 'standin_golem')
    m.box('sgl_bulb', *BULB, 'copper', 'standin_golem')
    if arms:
        for i, (a, b) in enumerate(ARMS):
            m.box('sgl_arm%d' % i, a, b, 'copper', 'standin_golem')
    for i, (a, b) in enumerate(LEGS):
        m.box('sgl_leg%d' % i, a, b, 'copper_d', 'standin_golem')
    for i, (a, b) in enumerate(EYES):
        m.box('sgl_eye%d' % i, (a[0], a[1], a[2] - 0.5), b, 'eye', 'standin_golem')
