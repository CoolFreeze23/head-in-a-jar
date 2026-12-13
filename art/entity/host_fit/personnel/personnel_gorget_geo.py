"""The Personnel Gorget: the company's fitting for its walking staff (Personnel Department). Geometry, UV layout,
placeholder sheet, for three bodies.

    python art/entity/host_fit/personnel/personnel_gorget_geo.py   # writes the .bbmodel files, placeholders, UV maps

A head in a jar weighs more than the head did, so Personnel spreads it over the shoulders: a socket plate under the
jar's bayonet ring, and below it a stack of overlapping lames (an armourer's gorget) that steps down the chest and the
back, each lame narrower than the one above. Seen from the front it tapers from the jar to the body like a collar; seen
from the side the lames are corbels under the plate's overhang. Three cuts of one design:

- `personnel_gorget`: the standard body (vanilla HumanoidModel: body 8 x 12 x 4 at the shoulders, arms 4 wide out to
  x 8, or 2 wide out to x 6 on skeletons). Zombie, husk, drowned, skeleton, stray, parched, piglin; the creaking too.
- `personnel_gorget_robe`: the robed body (VillagerModel: body 8 x 12 x 6, the jacket inflated 0.5, so 9 x 7 at the
  shoulders). Villager and witch: the lames are a pixel deeper, so they clear the robe.
- `personnel_gorget_tall`: the tall staff (EndermanModel: body 8 x 4, arms 2 wide out to x 6, shoulders 38 px over the
  feet). Slender forks rise from the shoulders to two separate shoes. The seat stays five pixels above the shoulders.
  The Reduced Jar takes the same collar with steeper forks and inboard catches.

Frame: pixels, Y up, front -Z, origin at the jar base. The two broad cuts take the brass bayonet ring in full size,
an eleven-pixel cup in reduced size. The tall cut has four small catches of its own. Stand-ins are excluded from the export.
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
    'personnel_gorget_small': dict(body=(4, 2, 1), arms=(4, 8), small=True, bib_depth=3),
    'personnel_gorget_robe_small': dict(body=(4, 3, 1.5), arms=(4, 8), small=True, bib_depth=4),
    'personnel_gorget_tall': dict(body=(4, 2, 5), arms=(4, 6)),
    'personnel_gorget_tall_small': dict(body=(4, 2, 5), arms=(4, 6), small=True),
}


def small_gorget(m, depth):
    """Two short overlapping lames, a clasp over their seam and a close cup for the nine-pixel foot.
    Keep the front lip below the status light. The raised back takes the Secondment Collar's canister.
    """
    def cube(name, low, high, material='plate'):
        m.box(name, low, high, material, 'gorget')

    cube('plate', [-4.5, -1, -4.5], [4.5, 0, 4.5])
    cube('rim_front', [-5.5, -1, -5.5], [5.5, 1, -4.5])
    cube('rim_back', [-5.5, -1, 4.5], [5.5, 2, 5.5])
    for side, k in (('l', 1), ('r', -1)):
        cube('rim_' + side, [k * 4.5, -1, -4.5], [k * 5.5, 1, 4.5])
    cube('lame1', [-5, -3, -depth - .5], [5, -1, depth + .5], 'lame')
    cube('lame2', [-3.5, -5, -depth], [3.5, -3, depth], 'lame')
    cube('bib', [-1.5, -4.75, -depth - 1], [1.5, -1.75, -depth])


def tall_gorget(m, small=False):
    """Enderman. Five pixels from the shoulder to the glass. Two thin forks rise around a dark central spine.
    A split yoke leaves daylight either side of the stem. The violet inserts run into the jaw of each fork.
    Its own steel shoes replace the brass ring, which is wider than both shoulders together.
    """
    def cube(n, a, b, mat='lame', **kw):
        m.box(n, a, b, mat, 'gorget', **kw)

    cube('spine', [-1.5, -5, -1.5], [1.5, -1, 1.5])
    cube('collar', [-4.5, -6, -2.5], [4.5, -5, 2.5])
    cube('seal', [-2, -8, -3.5], [2, -5, -2.5], 'plate')
    cube('nape', [-1, -11, 2], [1, -6, 3], 'plate')
    shoe, depth, jaw = (4, 4, 4.5) if small else (6, 5, 7.25)
    pivot, height, angle = (2.75, 5, 23) if small else (3, 6, 31)
    for x in (-shoe, 2):
        cube('rail' + str(x), [x, -1, -2], [x + shoe - 2, 0, 2])
    cube('cradle', [-2, -1, -depth], [2, 0, depth], 'plate')
    for side, k in (('l', 1), ('r', -1)):
        # Seat both ends of the diagonal inside the collar and the shoe.
        cube('fork_' + side, [k * (pivot - .5), -5.5, -1], [k * (pivot + .5), height - 5.5, 1],
             origin=[k * pivot, -5, 0], rotation=[0, 0, -k * angle])
        cube('socket_' + side, [k * 3.75, -6.5, -1.5], [k * 5.75, -3.5, 1.5], 'plate')
        cube('shoe_' + side, [k * shoe, -2, -3], [k * (shoe + 2), 0, 3], 'plate')
        for z in (-3, 2):
            cube('claw_' + side + str(z), [k * jaw, 0, z], [k * (jaw + 1), 3, z + 1], 'plate')


def build(name):
    cut = CUTS[name]
    m = bbkit.Model(name, MATS, budget=1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    m.bone('gorget', [0, 0, 0])
    small = cut.get('small', False)
    if 'bib_depth' in cut:
        small_gorget(m, cut['bib_depth'])
    elif 'lames' not in cut:
        tall_gorget(m, small)
    else:
        m.box('plate', [-9, -1, -9], [9, 0, 9], 'plate', 'gorget')
        y = -1
        for i, (hw, hd) in enumerate(cut['lames']):
            m.box('lame%d' % (i + 1), [-hw, y - LAME, -hd], [hw, y, hd], 'lame', 'gorget')
            y -= LAME
    # stand-ins for the review renders: the shoulders and the jar
    bw, bd, drop = cut['body']
    a0, a1 = cut['arms']
    m.group('standin_body', None)
    m.box('sb_body', [-bw, -drop - 12, -bd], [bw, -drop, bd], 'standi', 'standin_body')
    m.box('sb_arm_r', [-a1, -drop - 12, -2], [-a0, -drop, 2], 'stand', 'standin_body')
    m.box('sb_arm_l', [a0, -drop - 12, -2], [a1, -drop, 2], 'stand', 'standin_body')
    m.group('standin_jar', None)
    if small:
        m.box('sj_base', [-4.5, 0, -4.5], [4.5, 1, 4.5], 'stand', 'standin_jar')
        m.box('sj_glass', [-4, 1, -4], [4, 8, 4], 'glass_s', 'standin_jar')
        m.box('sj_lid', [-4.5, 8, -4.5], [4.5, 9, 4.5], 'stand', 'standin_jar')
        return m
    m.box('sj_ring', [-8, -0.5, -8], [8, 1.5, 8], 'standi', 'standin_jar')
    m.box('sj_base', [-7, 0, -7], [7, 1, 7], 'stand', 'standin_jar')
    m.box('sj_glass', [-6, 1, -6], [6, 13, 6], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 13, -7], [7, 14, 7], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    for n in CUTS:
        build(n).write(os.path.join(HERE, n + '.bbmodel'))
