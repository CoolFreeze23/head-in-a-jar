"""The happy ghast every look is worn on, in the looks' own frame, and its stand-in for review renders.

The frame (every geometry script under art/entity/ghast_looks/ uses it): our pixels, 16 to a block; the origin at the
bottom centre of the ghast's cube, y up, the ghast's face toward -Z. The game draws the ghast's model 4x (the
supplier's HappyGhastRenderer.scale, and vanilla 26.2's MeshTransformer.scaling(4)), so one ghast texel is 4 of our
pixels and the cube is 64 px (4 blocks) on a side. GhastLooks enters the model's `body` part, undoes the 4x, and
draws these models from the cube's bottom centre, so they follow the body's harness squeeze (0.9375 while harnessed).

Numbers (the layer definition is the same in the supplier and in vanilla 26.2; texel rows count down from the top):
- the cube: x and z -32..32, y 0..64; face rows: the closed eyes on row 5 (y 40..44), the smile on rows 11.5-13.5
  (y 10..18), read off happy_ghast.png (128 x 128 for a 64 x 64 UV layout: two sheet pixels to a texel);
- the tentacles hang from row 15 (y 4), 2 x 2 texels, at model (x, z) texels (-3.75, -5) (1.25, -5) (6.25, -5)
  (-6.25, 0) (-1.25, 0) (3.75, 0) (-3.75, 5) (1.25, 5) (6.25, 5), lengths 5 7 4 5 5 7 8 8 5 (TENTACLES below has them
  in this frame); they stream back (+z) 0.2-0.6 rad (`xRot = 0.2 sin(age 0.3 + i) + 0.4`);
- the harness is a 16-texel box round the unsqueezed cube (its skirt covers the sides and back to row 11.5; the
  front is open below the saddle flap); the goggles sit on the forehead unless ridden;
- the seats are on the top edges (the first passenger, the driver, at the front).

The house rule for things worn on it: sizes in whole half-texels (2 px), painted in 2 x 2 cells (the ghast's own
sheet has two pixels to a texel, 8 to a block), so a look reads as painted by the ghast's own hand.
"""
TEXEL = 4
HALF = 32                       # the cube's half width, px
TOP = 64
EYE_Y = (40, 44)
SMILE_Y = (10, 18)
TENTACLE_Y = 4                  # where the tentacles hang from (row 15)
# the tentacles' (x, z) in THIS frame: the model's x mirrored (the layer turns the model's y-down frame upright with a
# half turn about z, so this frame's +x is the model's -x: the ghast's own right), then their lengths in texels
TENTACLES = [((3.75, -5), 5), ((-1.25, -5), 7), ((-6.25, -5), 4), ((6.25, 0), 5), ((1.25, 0), 5), ((-3.75, 0), 7),
             ((3.75, 5), 8), ((-1.25, 5), 8), ((-6.25, 5), 5)]

STANDIN_MATS = {'ghast_w': ('f0f0f0', 255), 'ghast_d': ('737373', 255), 'ghast_t': ('dddada', 255),
                'stand': ('eba688', 255), 'standi': ('a44d4b', 255)}


def ghast_standin(m, with_tentacles=True):
    """The ghast's cube, its eyes and smile, and its tentacles at rest, in a standin_ghast group (never exported)."""
    m.group('standin_ghast', None)
    m.box('sg_cube', [-HALF, 0, -HALF], [HALF, TOP, HALF], 'ghast_w', 'standin_ghast')
    for s in (-1, 1):
        x0, x1 = sorted((s * 8, s * 20))          # the eyes: texels 3..6 and 10..13 across the face
        m.box('sg_eye_%s' % ('a' if s < 0 else 'b'), [x0, 42, -HALF - 1], [x1, 44, -HALF], 'ghast_d', 'standin_ghast')
    m.box('sg_smile', [-8, 12, -HALF - 1], [8, 16, -HALF], 'ghast_d', 'standin_ghast')
    if with_tentacles:
        for i, ((tx, tz), n) in enumerate(TENTACLES):
            x, z = tx * TEXEL, tz * TEXEL
            m.box('sg_tentacle%d' % i, [x - 4, TENTACLE_Y - n * TEXEL, z - 4], [x + 4, TENTACLE_Y, z + 4], 'ghast_t',
                  'standin_ghast')
