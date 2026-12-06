"""The Small Animals Unit carrying yoke: the company's fitting for a cat, ocelot, fox, wolf or chicken host. Geometry,
UV layout, placeholder sheet.

    python art/entity/host_fit/stables/stables_harness_geo.py  # writes stables_harness.bbmodel, its placeholder and UV map

The head in the jar is issued at its own size, whatever it is carried by. A small animal therefore carries a full-size
jar, and the Unit fits it a yoke to carry it with: a leather saddle pad along the back, a brass trestle standing on
the pad, a steel cross-arm across the trestle as wide as the jar, a brass horn at each end of the arm under the jar's
ring, and a post up the middle to a brass socket the jar's foot turns in; a leather girth round the chest behind the
front legs and a breast strap across the chest front. The socket keeps the jar level (the seat is kept upright) while
the animal under it walks, crouches or sits.

Why a post and not a deck: a cat sits by tipping its body 45 degrees, a fox 60. A deck bolted to the back would tip
with it, and so must the jar on it (it read as a jar sliding off); a level jar over a tipping deck would cut into it.
Everything here stays clear of the level jar as the back tips: the arm and horns run across the body (a pitch does not
lift them), the horns are 1 px deep either side of the seat (lifted at most 0.9 px at 60 degrees) and stop 1 px
under the jar's foot, the arm (1.5 px either side) 4 px under it; the socket is under the ring. The seat is 8 px over the back, so the chest, rising in front as
the animal sits, stays under the jar's foot (worst, the fox: 1.4 px under it).

One bone per species, each sized to its body (vanilla 1.21.1, model px, y down, the front -z; the body boxes turned 90
degrees as the models turn them):
- cat and ocelot (OcelotModel; the cat drawn 0.8x, so its yoke is 1.25x wider in its own px to fit the same jar):
  body x -2..2, y 14..20, z -7..9; front legs z -5..-3.
- fox (FoxModel): body x -3..3, y 13.5..19.5, z -2..9; front legs z -1..1.
- wolf (WolfModel): the shoulders (`upper_body`, the mane) x -4..4, y 10..17, z -6..0; front legs z -5..-3. All of
  the yoke rides the shoulders, so the hips can sit under it.
- chicken (ChickenModel): body x -3..3, y 13..19, z -4..4; the wings flat on its sides (x 3..4), so no girth: the
  pad, the trestle inside the wings' line and a breast strap.
Each bone's origin is the jar's base centre (y up here): socket -2.5..-0.5 (the ring reaches half a pixel under the
base), post down to the arm, arm -5..-4, horns -6..-1, trestle legs from the pad to the arm, pad 1 px on the back.

The read, close up and from 10 blocks: "a small animal carrying a company jar on a yoke strapped to its back": the jar
first, the animal under it second (all of it shows under the arm), the brass horns, arm and trestle third.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'brass': ('d99a35', 255), 'leather': ('86613a', 255), 'steel': ('42464f', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}

# per species, in model px: body top, bottom, half width, chest front z, the seat's z, girth z (front edge, or None),
# the trestle legs' half spread, the arm's half length (the horns' outer edge), the pad's z span
SPECIES = {
    'cat': dict(top=14, bottom=20, w=2, front=-7, seat=-2, girth=-2, legs=1.5, arm=9, pad=(-4, 6)),
    'fox': dict(top=13.5, bottom=19.5, w=3, front=-2, seat=1, girth=2, legs=2.5, arm=7, pad=(-1, 7)),
    'wolf': dict(top=10, bottom=17, w=4, front=-6, seat=-3, girth=-2, legs=3.5, arm=7, pad=(-6, 0)),
    'chicken': dict(top=13, bottom=19, w=3, front=-4, seat=0, girth=None, legs=2, arm=7, pad=(-4, 4)),
}
RISE = 8                            # the seat over the back
SOCKET, POST, ARM, HORN = (-2.5, -0.5), (-4, -2), (-5, -4), (-6, -1)


def yoke(m, sp, d):
    m.bone(sp, [0, 0, 0])
    p = sp + '_'
    w, s, A, L = d['w'], d['seat'], d['arm'], d['legs']

    def zz(z):
        """A model z in this bone's frame (its origin at the seat)."""
        return z - s

    back = -RISE                    # the body's top, in this frame (y up)
    m.box(p + 'socket', [-1.5, SOCKET[0], -1.5], [1.5, SOCKET[1], 1.5], 'brass', sp)
    m.box(p + 'post', [-1, POST[0], -1], [1, POST[1], 1], 'steel', sp)
    m.box(p + 'arm', [-A + 1, ARM[0], -1.5], [A - 1, ARM[1], 1.5], 'steel', sp)
    for side, sx in (('l', 1), ('r', -1)):
        x0, x1 = sorted((sx * A, sx * (A - 1)))
        m.box(p + 'horn_' + side, [x0, HORN[0], -1], [x1, HORN[1], 1], 'brass', sp, part=p + 'horns')
        x0, x1 = sorted((sx * L, sx * (L - 1)))
        m.box(p + 'leg_' + side, [x0, back + 1, -0.5], [x1, ARM[0], 0.5], 'brass', sp, part=p + 'legs')
    pz0, pz1 = zz(d['pad'][0]), zz(d['pad'][1])
    assert pz0 <= -0.5 and 0.5 <= pz1, sp
    m.box(p + 'pad', [-w, back, pz0], [w, back + 1, pz1], 'leather', sp)
    depth = d['bottom'] - d['top']
    # the breast strap across the chest front, 2 px tall, 2 px under the back line
    fz = zz(d['front'])
    m.box(p + 'breast', [-w, back - 4, fz - 1], [w, back - 2, fz], 'leather', sp)
    if d['girth'] is not None:
        g0 = zz(d['girth'])
        for side, sx in (('l', 1), ('r', -1)):
            x0, x1 = sorted((sx * w, sx * (w + 1)))
            m.box(p + 'girth_' + side, [x0, back - depth, g0], [x1, back, g0 + 1], 'leather', sp,
                  part=p + 'girth')
        # it buckles to the pad's sides, under its edge
        assert pz0 <= g0 and g0 + 1 <= pz1, sp
        m.box(p + 'girth_belly', [-w - 1, back - depth - 1, g0], [w + 1, back - depth, g0 + 1], 'leather', sp,
              part=p + 'girth')


def build():
    m = bbkit.Model('stables_harness', MATS, budget=len(SPECIES), tex_w=64, glass=('glass_s',))
    m.separate_roots = True
    for sp, d in SPECIES.items():
        yoke(m, sp, d)
    # stand-ins: a fox's body and a full-size wide jar on the socket
    m.group('standin_fox', None)
    m.box('sf_body', [-3, -14, -3], [3, -8, 8], 'standi', 'standin_fox')
    m.group('standin_jar', None)
    m.box('sj_ring', [-8, -0.5, -8], [8, 1.5, 8], 'stand', 'standin_jar')
    m.box('sj_glass', [-7, 1.5, -7], [7, 16, 7], 'glass_s', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'stables_harness.bbmodel'))
