"""The Equine Depot yoke: the company's fitting for a horse, donkey or mule host. Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/stables/stables_yoke_geo.py     # writes stables_yoke.bbmodel, its placeholder and UV map

The company keeps the neck and takes the skull. What is left of a horse is a long neck leaning forward over the chest,
so the jar goes where the skull was, on the top of the neck: a riveted leather cap pulled over the cut, two straps down
the neck's sides, and on the cap a brass riser and socket plate, built level so the jar stands upright on a neck that
leans 30 degrees forward.

Numbers from the horse model (vanilla 1.21.1 HorseModel.createBodyMesh; the donkey's and mule's ChestedHorseModel uses
the same mesh, smaller in their renderers):
- `head_parts` at (0, 4, -12), turned 30 degrees forward (x), carries the neck itself: a box x -2.05..1.95, y -6..6,
  z -2..5. The skull (`head`, y -11..-6), muzzle (`upper_mouth`), mane (`mane`, down the neck's back, z 5..7) and the
  bridle pieces are its children, so they can be hidden while the neck stays.
- The neck's top centre is (0, -6, 1.5) in that part; its top face is 4 x 7 px.

Three bones, each a separate piece in the game:
- `yoke`, in the neck's own frame (origin at the neck's top centre, y up along the neck, front -Z): a leather cap
  6 x 6 x 9 over the top 5 px of the neck (1 px proud of the cut, so the cap's crown is its own face), and two
  straps 1 x 5 x 2 down the neck's sides under it.
- `socket`, on the neck, holds a brass riser and a pair of steel cheeks with brass pivot pins.
- `crown`, on the seat, keeps the 10 x 1 x 10 plate level with the jar as the neck leans.
The jar stands on the plate (the seat, 1 px above the riser's top), held by its bayonet ring. Nothing enters the jar,
and the jar is not scaled.

The read, close up and from 10 blocks: "a horse whose head was replaced by a jar on a post": a dark leather cap where
the skull was, the brass plate under the jar.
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

CAP = (3, 5, 4.5)      # the cap's half width, depth into the neck, half length
PLATE, RISER = 5, (2.5, 3)


def build():
    m = bbkit.Model('stables_yoke', MATS, budget=3, tex_w=64, glass=('glass_s',))
    m.separate_roots = True
    m.bone('yoke', [0, 0, 0])
    w, d, l = CAP
    m.box('cap', [-w, -d, -l], [w, 1, l], 'leather', 'yoke', part='yoke')
    for side, sx in (('l', 1), ('r', -1)):
        x0, x1 = sorted((sx * 2, sx * 3))
        m.box('strap_' + side, [x0, -d - 5, -1], [x1, -d, 1], 'leather', 'yoke', part='yoke')
    m.bone('socket', [0, 0, 0])
    # The pivot follows the neck. Its cap follows the jar's stabilised frame.
    saddlery.buckle(m, 'socket', 2.5, -3.5, 0)
    m.bone('crown', [0, 0, 0])
    m.box('kit_iron_pivot', [-2, -2, -2], [2, -1, 2], 'steel', 'crown')
    m.box('plate', [-PLATE, -1, -PLATE], [PLATE, 0, PLATE], 'brass', 'crown')
    m.box('riser', [-RISER[0], -5, -RISER[1]], [RISER[0], -1, RISER[1]], 'brass', 'socket')
    # stand-ins for the review renders: the neck (in the yoke's frame) and the wide jar (in the socket's)
    m.group('standin_neck', None)
    m.box('sn_neck', [-2, -12, -3.5], [2, 0, 3.5], 'stand', 'standin_neck')
    m.group('standin_jar', None)
    m.box('sj_base', [-7, 0, -7], [7, 1, 7], 'stand', 'standin_jar')
    m.box('sj_glass', [-6, 1, -6], [6, 13, 6], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 13, -7], [7, 14, 7], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'stables_yoke.bbmodel'))
