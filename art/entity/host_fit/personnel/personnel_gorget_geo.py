"""The Personnel Gorget: the company's fitting for its walking staff (Personnel Department). Geometry, UV layout,
placeholder sheet, for three bodies.

    python art/entity/host_fit/personnel/personnel_gorget_geo.py   # writes the three .bbmodel files, placeholders, UV maps

A head in a jar weighs more than the head did, so Personnel spreads it over the shoulders: a socket plate under the
jar's bayonet ring, and below it a stack of overlapping lames (an armourer's gorget) that steps down the chest and the
back, each lame narrower than the one above. Seen from the front it tapers from the jar to the body like a collar; seen
from the side the lames are corbels under the plate's overhang. Three cuts of one design:

- `personnel_gorget`: the standard body (vanilla HumanoidModel: body 8 x 12 x 4 at the shoulders, arms 4 wide out to
  x 8, or 2 wide out to x 6 on skeletons). Zombie, husk, drowned, skeleton, stray, parched, piglin; the creaking too.
- `personnel_gorget_robe`: the robed body (VillagerModel: body 8 x 12 x 6, the jacket inflated 0.5, so 9 x 7 at the
  shoulders). Villager and witch: the lames are a pixel deeper, so they clear the robe.
- `personnel_gorget_tall`: the tall staff (EndermanModel: body 8 x 4, arms 2 wide out to x 6, shoulders 38 px over the
  feet). The plate is the same, but under it the lames close to a 4 px neck on a shoulder yoke, so the jar stands on
  a neck as long as the rest of it instead of a plate wider than the body. The seat is 5 px over the shoulders.

Frame: our px, y up, the creature's front toward -Z, origin at the seat (the jar's base centre). The plate's top is
the seat; the bayonet ring (16 px, 2 px tall, from half a pixel below the seat) stands on it, a pixel of plate showing
round it (the compact jar's 13 px ring shows two and a half). The plate is 18 px, never 16, so its sides never lie in
the ring's planes; the lames never lie in the arms' outer planes (x 4, 6, 8) or the body's (z 2, 3.5).

Where each seat is (fit_personnel.py): the standard and robed cuts' seat is 1 px over the shoulder tops (on a villager
over the jacket's top, which is half a pixel over the body's); the tall cut's 5 px.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'plate': ('7b818b', 255), 'lame': ('5c616b', 255), 'stand': ('eba688', 255), 'standi': ('a44d4b', 255),
        'glass_s': ('8bc987', 120)}

LAME = 2   # each lame's height
# (name, the lames under the plate: (half width, half depth) each LAME px tall, the neck and yoke for the tall cut,
#  the body stand-in: half width, half depth, how far under the seat its top is)
CUTS = {
    'personnel_gorget': dict(lames=((7, 6), (5, 4), (3, 3)), body=(4, 2, 1), arms=(4, 8)),
    'personnel_gorget_robe': dict(lames=((7, 7), (5, 5), (3, 4)), body=(4, 3, 1.5), arms=(4, 8)),
    'personnel_gorget_tall': dict(lames=((6, 6), (3, 3)), neck=(2, 2, 1), yoke=(5, 4), bib=(3, 3), body=(4, 2, 7),
                                  arms=(4, 6)),
}


def build(name):
    cut = CUTS[name]
    m = bbkit.Model(name, MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('gorget', [0, 0, 0])
    # the socket plate: 18 x 18, its top the seat
    m.box('plate', [-9, -1, -9], [9, 0, 9], 'plate', 'gorget')
    y = -1
    for i, (hw, hd) in enumerate(cut['lames']):
        m.box('lame%d' % (i + 1), [-hw, y - LAME, -hd], [hw, y, hd], 'lame', 'gorget')
        y -= LAME
    if 'neck' in cut:
        hw, hd, tall = cut['neck']
        m.box('neck', [-hw, y - tall, -hd], [hw, y, hd], 'lame', 'gorget')
        y -= tall
        hw, hd = cut['yoke']
        m.box('yoke', [-hw, y - 1, -hd], [hw, y, hd], 'plate', 'gorget')
        y -= 1
        hw, hd = cut['bib']
        m.box('bib', [-hw, y - LAME, -hd], [hw, y, hd], 'lame', 'gorget')
    # stand-ins for the review renders: the shoulders and the jar
    bw, bd, drop = cut['body']
    a0, a1 = cut['arms']
    m.group('standin_body', None)
    m.box('sb_body', [-bw, -drop - 12, -bd], [bw, -drop, bd], 'standi', 'standin_body')
    m.box('sb_arm_r', [-a1, -drop - 12, -2], [-a0, -drop, 2], 'stand', 'standin_body')
    m.box('sb_arm_l', [a0, -drop - 12, -2], [a1, -drop, 2], 'stand', 'standin_body')
    m.group('standin_jar', None)
    m.box('sj_ring', [-8, -0.5, -8], [8, 1.5, 8], 'standi', 'standin_jar')
    m.box('sj_base', [-7, 0, -7], [7, 1, 7], 'stand', 'standin_jar')
    m.box('sj_glass', [-6, 1, -6], [6, 13, 6], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 13, -7], [7, 14, 7], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    for n in CUTS:
        build(n).write(os.path.join(HERE, n + '.bbmodel'))
