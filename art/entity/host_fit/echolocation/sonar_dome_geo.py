"""The Sonar Dome: the Echolocation Department's fitting for a downsized head on a bat.

    python art/entity/host_fit/echolocation/sonar_dome_geo.py      # writes sonar_dome.bbmodel

"The bat came to us with ears. The head did not. Both now have brass ones." The bat's head comes off with its ears;
a steel receiver takes the head's place on the shoulders, the Reduced Jar stands level on it in a steel cup, and two
brass ear horns are clamped to the back of its lid where the ears stood. The jar is 9 px across and 10 tall; the bat is
3 px wide. The receiver carries the bat's outline up into the cup, so the bat, the mount and the jar are one column:
a body, a head that is a receiver with a jar on it, and two ears too big for the head.

Numbers (vanilla 1.21.1 BatModel and BatAnimation, model space, y down, front -z): `head` and `body` both pivot at
(0, 17, 0); the body is 3 x 5 x 2 below it, the head was 4 x 3 x 2 above it (y 14..17), the wings hang from the body's
sides (x +-1.5). Flying, the body pitches 40 to 52.5 degrees and the head 0 to 20, both about the pivot, and both bob
2 px; the wing tips sweep up to model y 10 behind the shoulders and forward to z -6.7. Roosting, both turn half over
about x.
So the jar's base sits at model (0, 13, -6), 4 px over the pivot and 6 ahead, the lowest place the cup (11 px across)
clears every wing pose (by a third of a pixel, checked against the flying clip, sampled 48 times a beat): the cup's
floor at the head's top (y 14), its back edge over the head's middle.

The pieces (each its own root bone):
- `receiver` (on `head`, so it nods and bobs as the head did): a steel block where the head was, the head's own width
  (4 px, the wing roots brush it as they brushed the head), 3 tall from the shoulders (y 17) to the cup's floor
  (y 14), 6 deep (z -4.5 to 1.5: under the cup's back half and out over the neck behind it). As the head nods 20
  degrees in the beat, the part under the cup rocks up into the cup's floor and the jar's base plate (at most 1.9 px
  of their 2) inside the cup's ring, and the part behind it rises past the cup's back: the cup rocks on it, no gap
  opens.
- `harness` (on `body`): a black rubber strap round the chest just under the receiver (model y 18..20), a brass buckle.
  Origin: the pivot.
- `socket` (seat: drawn in the seat's frame, kept level): the steel cup round the Reduced Jar's 9 x 9 foot, a floor
  and a ring 11 across and 2 px tall (its top flush with the base plate's, so the jar stands in it, not on a slab),
  with a brass rim.
- `horns` (seat): a steel strap over the back of the lid, two horns on it, each a steel foot, a brass stem, a throat
  3 across and a bell 4 across (a stepped flare, 5 px tall in all), splayed 24 degrees out and 12 forward like the ears. `horn_l` and `horn_r` turn in code (HostFitMotion): they lean back as the bat flies, swing toward a turn
  and twitch in turn, slowly, while it listens.
The read: a bat flying with a jar for a head and brass ears on the jar.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'special'))
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402

# the jar's base centre (model space at rest, on `head`), and the pivot of head and body
SEAT = (0, 13, -6)
PIVOT = (0, 17, 0)
# the receiver (model space, on `head`): the head's own width (4 px), from the shoulders up to the cup's floor, from
# under the cup's middle back over the neck
RECEIVER = ((-2, 14, -4.5), (2, 17, 1.5))
# where each horn stands on the lid (geo, y up, the jar's base centre at the origin) and how it is splayed
HORN_FOOT = (2.5, 10, 2.5)
HORN_SPLAY, HORN_TIP = 24, -12


def geo_box(m, name, at, lo, hi, mat, bone, **kw):
    """A box given in the MODEL's space (y down, x the creature's left) for a piece whose origin is model point `at`:
    the piece is drawn turned half over about z (x and y flip), z kept."""
    ax, ay, az = at
    xs = sorted([-(lo[0] - ax), -(hi[0] - ax)])
    ys = sorted([-(lo[1] - ay), -(hi[1] - ay)])
    zs = sorted([lo[2] - az, hi[2] - az])
    m.box(name, [xs[0], ys[0], zs[0]], [xs[1], ys[1], zs[1]], mat, bone, **kw)


def build():
    m = bbkit.Model('sonar_dome', K.MATS, budget=6, tex_w=64, glass=('glass_s',))
    m.separate_roots = True
    # the receiver, in the head's frame: the bat's head's place, filled from the shoulders to the cup's floor
    m.bone('receiver', [0, 0, 0])
    geo_box(m, 'receiver', SEAT, RECEIVER[0], RECEIVER[1], 'steel', 'receiver')
    # the harness, in the body's frame: a strap round the chest under the receiver, its buckle in front
    m.bone('harness', [0, 0, 0])
    geo_box(m, 'strap', PIVOT, (-2, 18, -1.5), (2, 20, 1.5), 'rubber', 'harness')
    geo_box(m, 'buckle', PIVOT, (-1, 18.5, -2.5), (1, 19.5, -1.5), 'brass', 'harness')
    # the cup round the jar's foot (seat: level): a floor under the foot and a ring 2 px tall round it, its top flush
    # with the base plate's
    m.bone('socket', [0, 0, 0])
    i = K.REDUCED_FOOT / 2.0
    m.box('socket_floor', [-i, -1, -i], [i, 0, i], 'steel', 'socket')
    K.ring(m, 'socket_ring', K.REDUCED_FOOT, K.REDUCED_FOOT + 2, -1, 1, 'steel', 'socket')
    # the horns on the lid's back edge (seat), each turned in code about its foot
    m.bone('horns', [0, 0, 0])
    x0, y0, z0 = HORN_FOOT
    m.box('lid_strap', [-4.5, 9, z0 - 1], [4.5, 10, z0 + 1], 'steel', 'horns')
    for side, sx in (('l', 1), ('r', -1)):
        cx = sx * x0
        b = m.bone('horn_' + side, [cx, y0, z0], 'horns', rot=[HORN_TIP, 0, -sx * HORN_SPLAY])
        m.box('foot_' + side, [cx - 1.5, y0, z0 - 1.5], [cx + 1.5, y0 + 1, z0 + 1.5], 'steel', b)
        m.box('stem_' + side, [cx - 1, y0 + 1, z0 - 1], [cx + 1, y0 + 3, z0 + 1], 'brass', b)
        K.ring(m, 'throat_' + side, 1, 3, y0 + 3, y0 + 4, 'brass', b, cx, z0)
        K.ring(m, 'bell_' + side, 2, 4, y0 + 4, y0 + 5, 'brass', b, cx, z0)
    m.group('standin_bat', None)
    K.reduced_jar(m, 'sj')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'sonar_dome.bbmodel'))
