"""The Small Animals Unit carrying yoke: the company's fitting for a cat, ocelot, fox, wolf or chicken host. Geometry,
UV layout, placeholder sheet.

    python art/entity/host_fit/stables/stables_harness_geo.py  # writes stables_harness.bbmodel, its placeholder and UV map

A leather pad supports a trestle and cross-arm. Two stepped forks and a central bearing support the plate
under the glass. That plate moves with the jar so it stays level while a cat or fox tips its back to sit.
The chicken keeps its two outer horns and a narrow central socket to leave room for the wings.

One bone per species, each sized to its body (vanilla 1.21.1, model px, y down, the front -z; the body boxes turned 90
degrees as the models turn them):
- cat and ocelot (OcelotModel; the cat drawn 0.8x, so its yoke is 1.25x wider in its own px to fit the same jar):
  body x -2..2, y 14..20, z -7..9; front legs z -5..-3.
- fox (FoxModel): body x -3..3, y 13.5..19.5, z -2..9; front legs z -1..1.
- wolf (WolfModel): the shoulders (`upper_body`, the mane) x -4..4, y 10..17, z -6..0; front legs z -5..-3. All of
  the yoke rides the shoulders, so the hips can sit under it.
- chicken (ChickenModel): body x -3..3, y 13..19, z -4..4; the wings flat on its sides (x 3..4), so no girth: the
  pad, the trestle inside the wings' line and a breast strap.
Each bone starts at the jar's base centre, Y up. The top of the pad is at -7 and the arm spans -5 to -4.
The chicken's washer and the larger animals' turntable are separate bones in the level seat frame.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
import saddlery  # noqa: E402
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'brass': ('d99a35', 255), 'leather': ('86613a', 255), 'steel': ('42464f', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}

# per species, in model px: body top, bottom, half width, chest front z, the seat's z, girth z (front edge, or None),
# the trestle legs' half spread, the arm's half length including end clearance, the pad's z span
SPECIES = {
    'cat': dict(top=14, bottom=20, w=2, front=-7, seat=-2, girth=-2, legs=1.5, arm=9, pad=(-4, 6)),
    'fox': dict(top=13.5, bottom=19.5, w=3, front=-2, seat=1, girth=2, legs=2.5, arm=7, pad=(-1, 7)),
    'wolf': dict(top=10, bottom=17, w=4, front=-6, seat=-3, girth=-2, legs=3.5, arm=7, pad=(-6, 0)),
    'chicken': dict(top=13, bottom=19, w=3, front=-4, seat=0, girth=None, legs=2, arm=7, pad=(-4, 4)),
}
RISE = 8                            # the seat over the back
SOCKET, POST, ARM = (-3, -1), (-4, -2), (-5, -4)


def yoke(m, sp, d):
    m.bone(sp, [0, 0, 0])
    p = sp + '_'
    w, s, A, L = d['w'], d['seat'], d['arm'], d['legs']

    def zz(z):
        """A model z in this bone's frame (its origin at the seat)."""
        return z - s

    back = -RISE                    # the body's top, in this frame (y up)
    if sp == 'chicken':
        # Leave this narrow trestle and the outer horns clear of both wings.
        m.box(p + 'socket', [-1.5, -2.5, -1.5], [1.5, -0.5, 1.5], 'brass', sp)
        m.box(p + 'post', [-1, POST[0], -1], [1, POST[1], 1], 'steel', sp)
        m.box(p + 'arm', [-A + 1, ARM[0], -1.5], [A - 1, ARM[1], 1.5], 'steel', sp)
        for side, sx in (('l', 1), ('r', -1)):
            x0, x1 = sorted((sx * A, sx * (A - 1)))
            m.box(p + 'horn_' + side, [x0, -6, -1], [x1, -1, 1], 'brass', sp, part=p + 'horns')
            x0, x1 = sorted((sx * L, sx * (L - 1)))
            m.box(p + 'leg_' + side, [x0, back + 1, -0.5], [x1, ARM[0], 0.5], 'brass', sp, part=p + 'legs')
    else:
        # Sitting tips a fox by 60 degrees. Keep the high corner inside the jar's metal foot.
        reach = 1.5 if sp == 'fox' else 2
        m.box(p + 'socket', [-2.5, SOCKET[0], -reach], [2.5, SOCKET[1], reach], 'brass', sp)
        m.box(p + 'post', [-2, POST[0], -1.5], [2, SOCKET[0], 1.5], 'steel', sp)
        m.box(p + 'arm', [-A + 1, ARM[0], -1.5], [A - 1, ARM[1], 1.5], 'steel', sp)
        for side, sx in (('l', 1), ('r', -1)):
            x0, x1 = sorted((sx * L, sx * (L - 1)))
            m.box(p + 'leg_' + side, [x0, back + 1, -1], [x1, -6, 1], 'brass', sp, part=p + 'legs')
            # Each foot bears on the pad and steps out under the steel arm.
            m.box('kit_iron_brace_' + p + side, [sx * (L - 1), -6, -1.5], [sx * (L + 1), -5, 1.5],
                  'steel', sp, part=p + 'legs')
        # Both forks meet a swivel captive in the top plate as the animal sits.
        saddlery.pair(m, sp, 'iron_fork', (2.5, -4, -1), (5.5, -3, 1), 'steel')
        saddlery.pair(m, sp, 'rim', (3, -3, -1.5), (5, -1, 1.5), 'brass')
        # A stepped plinth spreads the weight fore and aft, clear of the jar when the animal sits.
        # The cat and fox pads start 2px ahead of the pivot. The wolf has 3px each way.
        hub = L - 1
        front = -3 if sp == 'wolf' else -2
        m.box('kit_iron_' + sp, [-hub, -7, front], [hub, -6, 3], 'steel', sp)
        m.box('kit_rim_' + sp, [-hub, -6, -2], [hub, -5, 2], 'brass', sp)
        saddlery.chest(m, sp, d, back)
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
    m = bbkit.Model('stables_harness', MATS, budget=len(SPECIES) + 2, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    for sp, d in SPECIES.items():
        yoke(m, sp, d)
    # A recessed washer closes the gap between the original chicken socket and the jar.
    m.bone('button', [0, 0, 0])
    m.box('kit_iron_washer', [-1, -1, -1], [1, 0, 1], 'steel', 'button')
    m.bone('turntable', [0, 0, 0])
    m.box('kit_iron_turntable', [-5.5, -1, -3], [5.5, 0, 3], 'steel', 'turntable')
    m.box('kit_rim_bearing', [-1.5, -2, -1.5], [1.5, -1, 1.5], 'brass', 'turntable')
    # stand-ins: a fox's body and a full-size wide jar on the socket
    m.group('standin_fox', None)
    m.box('sf_body', [-3, -14, -3], [3, -8, 8], 'standi', 'standin_fox')
    m.group('standin_jar', None)
    m.box('sj_ring', [-8, -0.5, -8], [8, 1.5, 8], 'stand', 'standin_jar')
    m.box('sj_glass', [-7, 1.5, -7], [7, 16, 7], 'glass_s', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'stables_harness.bbmodel'))
