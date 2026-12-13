"""The Small Animals Unit's small harness: the company's fitting for a downsized head on a cat, ocelot, fox, wolf or
chicken. Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/stables/stables_harness_small_geo.py  # writes stables_harness_small.bbmodel, its placeholder and UV map

The first cut's harness (a leather pad on the shoulders, a brass crossbar on it, girth and breast straps), brought
back for the Reduced Jar: a downsized head is small, so its jar rides on the animal's back as the first cut's did, and
the full-size yoke (stables_harness) stays for a full-size head. The jar's lugs and the tines they sat between are gone
(the Reduced Jar has none): the jar stands in a brass cup, a socket round its own 9 x 9 foot.

Two kinds of bone:
- one carrier per species (`cat`, which the ocelot shares, `fox`, `wolf`, `chicken`), drawn on the body in the model's
  own px (so at the renderer's scale: a cat's 0.8), its origin at the seat (the jar's base centre). The back's top is
  3 px under the seat: the pad (1 px) on the back, the crossbar (1 px) on the pad, the socket's floor on the crossbar.
- `socket`, drawn in the seat's own frame (`seat: true` in the fit): rigid, at the jar's own size whatever the
  renderer's scale, kept upright with the jar. Its origin is the jar's base centre: a 9 x 9 floor under the foot
  (y -1..0) and a ring round it, 9 px inside and 11 outside, from y -1 to 2, so it shows a pixel over the 1 px base
  plate and leaves a half-pixel dark gap round the 8 px glass.

Bodies (vanilla 1.21.1, model px, y down, the front -z; the body boxes turned 90 degrees as the models turn them):
- cat and ocelot (OcelotModel; the cat drawn 0.8x): body x -2..2, y 14..20, z -7..9; front legs z -5..-3.
- fox (FoxModel): body x -3..3, y 13.5..19.5, z -2..9; front legs z -1..1.
- wolf (WolfModel): the shoulders (`upper_body`) x -4..4, y 10..17, z -6..0; front legs z -5..-3.
- chicken (ChickenModel): body x -3..3, y 13..19, z -4..4; the wings flat on its sides (x 3..4), so no girth: a
  breast strap and the pad only.

The read, close up and from 10 blocks: "a small animal in a harness with a small jar in a brass cup on its back": the
animal first, the cup and crossbar second.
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

# the Reduced Jar's foot (JarModel.reduced(): base plate 9 x 9, 1 px; glass 8 x 8 over it)
FOOT = 9
# per species, in model px: body top, bottom, half width, chest front z, the seat's z, girth z (front edge, or None),
# the crossbar's half length, the pad's half length
SPECIES = {
    'cat': dict(top=14, bottom=20, w=2, front=-7, seat=-3, girth=-2, bar=6, pad=3),
    'fox': dict(top=13.5, bottom=19.5, w=3, front=-2, seat=1.5, girth=2, bar=6, pad=3),
    'wolf': dict(top=10, bottom=17, w=4, front=-6, seat=-3, girth=-2, bar=6, pad=3),
    'chicken': dict(top=13, bottom=19, w=3, front=-4, seat=-0.5, girth=None, bar=5, pad=2.5),
}
BACK = 3    # the back's top, px under the seat


def harness(m, sp, d):
    m.bone(sp, [0, 0, 0])
    p = sp + '_'
    w = d['w']
    m.box(p + 'pad', [-w, -BACK, -d['pad']], [w, -BACK + 1, d['pad']], 'leather', sp)
    m.box(p + 'crossbar', [-d['bar'], -BACK + 1, -2], [d['bar'], -BACK + 2, 2], 'brass', sp)
    depth = d['bottom'] - d['top']
    # the breast strap across the chest front, 2 px tall, 1 px under the back line
    fz = d['front'] - d['seat']
    m.box(p + 'breast', [-w, -BACK - 3, fz - 1], [w, -BACK - 1, fz], 'leather', sp)
    if d['girth'] is not None:
        saddlery.chest(m, sp, d, -BACK, small=True)
        g0 = d['girth'] - d['seat']
        for side, sx in (('l', 1), ('r', -1)):
            x0, x1 = sorted((sx * w, sx * (w + 1)))
            m.box(p + 'girth_' + side, [x0, -BACK - depth, g0], [x1, -BACK + 1, g0 + 1], 'leather', sp, part=p + 'girth')
        # over the back it runs under the pad
        assert -d['pad'] <= g0 and g0 + 1 <= d['pad'], sp
        m.box(p + 'girth_belly', [-w - 1, -BACK - 1 - depth, g0], [w + 1, -BACK - depth, g0 + 1], 'leather', sp,
              part=p + 'girth')


def socket(m):
    """The brass cup round the Reduced Jar's foot, in the seat's frame (origin: the jar's base centre)."""
    m.bone('socket', [0, 0, 0])
    i, o = FOOT / 2.0, FOOT / 2.0 + 1
    m.box('socket_floor', [-i, -1, -i], [i, 0, i], 'brass', 'socket')
    for name, f, t in (('front', [-o, -1, -o], [o, 2, -i]), ('back', [-o, -1, i], [o, 2, o]),
                       ('w', [-o, -1, -i], [-i, 2, i]), ('e', [i, -1, -i], [o, 2, i])):
        m.box('socket_ring_' + name, f, t, 'brass', 'socket', part='socket_ring')


def build():
    m = bbkit.Model('stables_harness_small', MATS, budget=len(SPECIES) + 1, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    for sp, d in SPECIES.items():
        harness(m, sp, d)
    socket(m)
    # stand-ins: an ocelot's body and the Reduced Jar
    m.group('standin_cat', None)
    m.box('sc_body', [-2, -9, -4], [2, -3, 12], 'standi', 'standin_cat')
    m.group('standin_jar', None)
    m.box('sj_base', [-4.5, 0, -4.5], [4.5, 1, 4.5], 'stand', 'standin_jar')
    m.box('sj_glass', [-4, 1, -4], [4, 8, 4], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-4.5, 8, -4.5], [4.5, 9, 4.5], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'stables_harness_small.bbmodel'))
