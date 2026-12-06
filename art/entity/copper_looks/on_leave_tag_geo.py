"""On Leave Tags: the manila tag under every Jarred Head on a shelf. Geometry, UV layout, placeholder sheet.

    python art/entity/copper_looks/on_leave_tag_geo.py   # writes on_leave_tag.bbmodel, its placeholder and UV map

"Heads on leave do not take lunch. HR checked. HR tagged them."

The frame is the shelf block's (our px, its bottom centre, y up, its open front toward -Z, as 26.2's
template_shelf_body faces north): the bottom ledge is x -8..8, y 0..4, z 3..5 (the back board z 5..8, the top ledge
y 12..16), so the tag hangs on the ledge's front face (z 3) below a slot. The code moves it to each slot's centre
(x -5, 0 and 5: the shelf's slots are 5 px apart) and turns it with the shelf's facing.

The read: from 10 blocks a pale speck under every jar on a dark shelf (a wall of them reads as lost property); within a
few blocks the code writes ON LEAVE on its face, in the game's own font.

Bones (1): tag (the card, 3 x 2 x 1, its punched hole on the thread side; the thread 1 x 1 x 1 up to the ledge's top
edge, where it is tied off).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'manila': ('e2c387', 255), 'thread': ('b59a5a', 255), 'wood': ('6e5532', 255)}

LEDGE_FRONT = 3
TAG = ((-1.5, 1, LEDGE_FRONT - 1), (1.5, 3, LEDGE_FRONT))


def build():
    m = bbkit.Model('on_leave_tag', MATS, budget=1, tex_w=16)
    m.bone('tag', [0, 4, LEDGE_FRONT])
    (x0, y0, z0), (x1, y1, z1) = TAG
    m.box('tag_card', [x0, y0, z0], [x1, y1, z1], 'manila', 'tag')
    m.box('tag_thread', [-0.5, y1, z0], [0.5, y1 + 1, z1], 'thread', 'tag')
    # a slot's width of the shelf's bottom ledge, for review renders only
    m.group('standin_shelf', None)
    m.box('ss_ledge', [-3, 0, LEDGE_FRONT], [3, 4, 5], 'wood', 'standin_shelf')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'on_leave_tag.bbmodel'))
