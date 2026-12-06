"""The Hard Hat, Antenna Edition: the Hard Hat a copper golem wears, with the antenna through its crown.

    python art/entity/copper_looks/golem_hat_geo.py      # writes golem_hat.bbmodel, its placeholder and UV map
    python art/entity/copper_looks/paint_golem_looks.py  # paints the sheet from the islands in that file

The data generator writes what `java_models()` returns (a baked Java block model, `entity/hard_hat_golem`, drawn by
StaffLayer at the golem fit's `hat` frame like every other species' hat) from golem_hat.bbmodel's cubes and islands;
it never edits the model by hand.

Why it is its own size: every house hat (art/item/hard_hat/hard_hat_geo.py) is a square dome a pixel clear of a square
head, and four of them would bury the golem's antenna. The golem's head is 8 x 10 and its antenna rises from the middle
of its top: a 2 x 2 stalk 4 px tall (y 16..20 in golem_frame) under a 4 x 4 bulb (y 20..24). So this hat is low:
- a brim 10 x 12 on the head's top, one pixel over its sides and back, the peak one more at the front (as the house
  hats' peaks);
- a dome only 2 px tall, 6 x 8 with stepped corners, so the hat's top (y 19) stops a pixel under the bulb and the last
  pixel of the stalk shows between them: the antenna visibly comes up through the crown ("Facilities drilled a hole");
- the drilled hole's rough edge painted on the dome's top round the stalk; a hazard band (black and yellow) round the
  dome's foot; the brass company plate on its front step.
The bulb sits on top like a miner's lamp; at night GolemLayer lights its front (a 2 x 2 amber lens, `golem_lamp`).

Frames. Hat space (BOXES): px, origin at the centre of the brim's underside, y up, the front is -z. The .bbmodel has
the golem stand-in (golem_frame) and the hat on its head (hat space + (0, 16, 0)). The baked model is Java block space,
origin at (8, 0, 8): StaffLayer turns it upright and centres it at the fit's frame (head-local (0, -5, 0): the head's
top centre).
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(ROOT, 'art', 'entity', 'ghast_looks', 'kit'))
sys.path.insert(0, HERE)
import bbkit  # noqa: E402
import golem_frame as F  # noqa: E402

NAME = 'golem_hat'
BBMODEL = os.path.join(HERE, NAME + '.bbmodel')
TEX = 'headinajar:item/hard_hat_golem'
TEX_W = 64
# (name, role, from, to) in hat space
BOXES = [
    ('brim', 'brim', (-5, 0, -5), (5, 1, 5)),
    ('brim_front', 'brim', (-4, 0, -7), (4, 1, -5)),
    ('brim_back', 'brim', (-4, 0, 5), (4, 1, 6)),
    ('dome', 'dome', (-3, 1, -3), (3, 3, 3)),
    ('dome_front', 'dome', (-2, 1, -4), (2, 3, -3)),
    ('dome_back', 'dome', (-2, 1, 3), (2, 3, 4)),
]
ROLE = {n: r for n, r, _f, _t in BOXES}
# the dome's top stops this far under the bulb: the stalk shows for that many pixels
STALK_SHOWS = F.BULB[0][1] - (F.HEAD_TOP + 3)
assert STALK_SHOWS == 1, STALK_SHOWS

MATS = {'yellow': ('e1af34', 255), 'yellow_d': ('c17c18', 255)}
MATS.update(F.STANDIN_MATS)


def build():
    m = bbkit.Model(NAME, MATS, budget=0, tex_w=TEX_W)
    for name, role, f, t in BOXES:
        mat = 'yellow_d' if role == 'brim' else 'yellow'
        m.box(name, (f[0], f[1] + F.HEAD_TOP, f[2]), (t[0], t[1] + F.HEAD_TOP, t[2]), mat, part=role)
    F.golem_standin(m)
    return m


def islands(path=BBMODEL):
    """{cube name: (u, v, (w, h, d))} of the hat's cubes in the .bbmodel, and the sheet's size."""
    with open(path, encoding='utf-8') as fh:
        bb = json.load(fh)
    out = {}
    for el in bb['elements']:
        if el['name'] in ROLE:
            w, h, d = (round(el['to'][i] - el['from'][i]) for i in range(3))
            out[el['name']] = (int(el['uv_offset'][0]), int(el['uv_offset'][1]), (w, h, d))
    res = bb['resolution']
    return out, (res['width'], res['height'])


def _face_uvs(u, v, w, h, d, tw, th):
    """Java face UVs (0..16 of the sheet) for a box-UV island, as vanilla's entity box layout maps it (the same mapping
    as art/item/hard_hat/hard_hat_geo.py): up = the visual top, east = the golem's right (entity WEST island)."""
    ku, kv = 16.0 / tw, 16.0 / th

    def r(a, b, c, e):
        return [round(a * ku, 4), round(b * kv, 4), round(c * ku, 4), round(e * kv, 4)]
    return {
        'up': r(u + d + w, v + d, u + d, v),
        'down': r(u + d + 2 * w, v, u + d + w, v + d),
        'north': r(u + d, v + d, u + d + w, v + d + h),
        'south': r(u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h),
        'east': r(u, v + d, u + d, v + d + h),
        'west': r(u + d + w, v + d, u + 2 * d + w, v + d + h),
    }


def java_models():
    """{resource path: model}: the baked hat StaffLayer draws for a golem (`entity/hard_hat_golem`)."""
    isl, (tw, th) = islands()
    els = []
    for name, role, f, t in BOXES:
        u, v, (w, h, d) = isl[name]
        faces = {}
        for face, uv in _face_uvs(u, v, w, h, d, tw, th).items():
            if face == 'down' and role != 'brim':
                continue  # resting on the box below: never seen
            faces[face] = {'uv': uv, 'texture': '#hat'}
        els.append({'name': name, 'from': [f[0] + 8, f[1], f[2] + 8], 'to': [t[0] + 8, t[1], t[2] + 8], 'faces': faces})
    return {'assets/headinajar/models/entity/hard_hat_golem.json': {
        'textures': {'hat': TEX, 'particle': TEX}, 'elements': els}}


if __name__ == '__main__':
    build().write(BBMODEL, pin_to=BBMODEL if os.path.exists(BBMODEL) else None)
    print(json.dumps(java_models())[:200])
