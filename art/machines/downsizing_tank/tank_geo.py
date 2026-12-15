"""Downsizing Tank: geometry.

    python art/machines/downsizing_tank/tank_geo.py      # writes downsizing_tank.bbmodel and its placeholder PNG
    python art/machines/downsizing_tank/tank_anim.py     # then the clips (--review: a review copy)

A tall glass vat on a dark steel plinth; the game stands a jar (or a player in jar form) on the vat's grate and draws
it. Hypertonic brine from the drum on top draws the water out of the head through a dry sponge: over a minute the head
goes from 1.0 to 0.6, the pressure gauge falls, the brine bubbles in the drum's sight glass and the sponge swells.
The head is smaller; the company is not. Faces -Z; +X is the machine's right (the viewer's left).

Numbers from the game (not to be changed here):
  * the vat's floor (the grate's bars) tops at y 3; the jar stands there at x 0, z 0 (locator `vat`). A Life Support
    jar is about 14.3 px wide (side pipes to x +-7.8) and 16 px tall (its valve tops at about y 19 here); a Reduced
    Jar 9 x 10; a player in jar form 13.8 x 15.2 (y 3..18.2). So the vat's clear inside is x -7..7, z -7..7,
    y 3..22: no cube there. The panes are 1 px at the cell's edges; the corner posts sit outside x/z +-7.
  * collision (Java cell coordinates, front z 0): lower plinth 0..3, the left, right and back panes to the cell's top;
    upper panes to y 6, solid above (model y 22..32). The front pane is drawn and does not collide (a jar walks out).

The read at ten blocks: an aquarium-like glass box framed in dark steel, standing on a dark plinth, with the jar in
it; on top, under a dull brass lid ring, an ivory instrument housing (a brass gauge on the viewer's right, the lamp
on the left) with a yellow sponge brick on a dark tray, and a squat enamel drum behind with dark hoops and a teal sight
glass: housing and drum one ivory head unit.
  DARK   the plinth and grate, the frame round the glass, the drum's hoops
  LIGHT  the ivory housing and the drum (one step under it): one head unit
  ACCENT the gauge's brass bezel (the ring and plate a dull step lower); the yellow sponge; the teal brine in the
         sight glass; the lamp. The head unit is two colours, ivory with dark steel (hoops, tray, jambs, gauge case);
         the brine goes into the vat through the drum's foot (no pipe outside: one machine, not a kit of parts)

Bones (six; only what moves):
  needle     the gauge's needle, pivot at the dial's centre (-4, 26, -7.5), turns about Z (the front's normal). It is
             built pointing up and the bone carries a rest rotation of z +50 (clockwise seen from the front: the high
             mark, on the viewer's right); the clips key it relative to that (the low mark is -100).
  sponge     a compressed sponge on the tray (dry: 4x2x3, x 2..6, y 28..30, z -5..-2) and, under it, its wet layer
             (4x2x3, y 26..28), hidden at rest inside the tray and the housing. Swollen = the bone 2 px up: the wet layer shows as a
             dark band under the dry top (4x4x3, y 28..32). Every cube of the sponge is in this bone.
  bubbles    a plain parent (no cubes, never keyed) of bubble_1..bubble_3: 1x1x1 bubbles hidden at rest inside the drum
             under the sight glass; each rises up the window (y 27..30), goes on into the body above it, and returns
             down behind the brine face (z 3..4) where nothing can see it.
"""
import base64
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'kit'))
import kit  # noqa: E402

PATH = os.path.join(HERE, 'downsizing_tank.bbmodel')

NEEDLE_PIVOT = (-4, 26, -7.5)     # the dial's centre (the face is x -6..-2, y 24..28)
NEEDLE_REST = 50                  # degrees about Z: the high mark (clockwise seen from the front)
SPONGE_PIVOT = (4, 28, -3.5)      # the tray's top, under the sponge's centre
BUBBLE_X = 0                      # the sight glass's slot is x -1..1; a bubble is 1 px, centred
BUBBLE_REST_Y = 24                # inside the drum, under the window
BUBBLE_Z = (1, 2)                 # behind the window's glass (z 0..1), in front of the brine face (z 2)

kit.MATERIALS['sponge'] = ('f4bd1e', 255)       # the dry sponge (w2)
kit.MATERIALS['wet'] = ('9a6806', 255)          # the wet layer (w0)
kit.MATERIALS['bubble'] = ('b4ede2', 255)       # a brine bubble (l3)
for _m in ('sponge', 'wet', 'bubble'):
    if _m not in kit.ORDER:
        kit.ORDER.insert(kit.ORDER.index('glass'), _m)


def P(m, name, f, t, mat, part, parent='static', **kw):
    return m.box(name, f, t, mat, parent, part=part, **kw)


def model():
    m = kit.Model('downsizing_tank', budget=6)

    # ---- the plinth: rubber feet under a dark steel slab whose front is 1 px back (the maker's plate stands in
    # the notch), a rim round the grate, six bars over the slab (the gaps are the dark), the vat's bottom rails ---
    for tag, fx, fz in [('fl', -7, -6), ('fr', 4, -6), ('bl', -7, 4), ('br', 4, 4)]:
        P(m, 'foot_' + tag, [fx, 0, fz], [fx + 3, 1, fz + 3], 'rubber', 'feet')
    P(m, 'slab', [-8, 1, -7], [8, 2, 8], 'dsteel', 'vat')
    P(m, 'rim_l', [-8, 2, -7], [-7, 3, 8], 'dsteel', 'vat')
    P(m, 'rim_r', [7, 2, -7], [8, 3, 8], 'dsteel', 'vat')
    P(m, 'rim_b', [-7, 2, 7], [7, 3, 8], 'dsteel', 'vat')
    P(m, 'rim_f', [-7, 2, -7], [7, 3, -6], 'dsteel', 'vat')
    for i, z in enumerate((-5, -3, -1, 1, 3, 5)):
        P(m, 'bar_%d' % i, [-7, 2, z], [7, 3, z + 1], 'steel', 'vat')
    kit.makers_plate(m, 'north', -7, -2, 1)                      # x -2..2, y 1..3, z -8..-7
    P(m, 'rail_l', [-8, 3, -8], [-7, 4, 8], 'dsteel', 'vat')
    P(m, 'rail_r', [7, 3, -8], [8, 4, 8], 'dsteel', 'vat')
    P(m, 'rail_f', [-7, 3, -8], [7, 4, -7], 'dsteel', 'vat')
    P(m, 'rail_b', [-7, 3, 7], [7, 4, 8], 'dsteel', 'vat')

    # ---- the vat: four corner posts outside x/z +-7, four 1 px panes (cutout clear glass), the brass lid ring ----
    for tag, x, z in [('fl', -8, -8), ('fr', 7, -8), ('bl', -8, 7), ('br', 7, 7)]:
        P(m, 'post_' + tag, [x, 4, z], [x + 1, 22, z + 1], 'dsteel', 'vat')
    P(m, 'pane_f', [-7, 4, -8], [7, 22, -7], 'glass', 'pane_f')
    P(m, 'pane_b', [-7, 4, 7], [7, 22, 8], 'glass', 'pane_b')
    P(m, 'pane_l', [-8, 4, -7], [-7, 22, 7], 'glass', 'pane_l')
    P(m, 'pane_r', [7, 4, -7], [8, 22, 7], 'glass', 'pane_r')
    P(m, 'ring', [-8, 22, -8], [8, 23, 8], 'brass', 'vat')

    # ---- the instrument housing (K2, ivory), front half of the cap: front plane z -6 -------------------------------
    kit.casing(m, 'housing', -7, 7, -6, 0, 23, 27)
    kit.lamp(m, 'north', -6, 1, 23)                               # bezel x 1..5, y 23..27, z -7..-6; lens z -8..-7
    # the gauge: a brass bezel 6x6 with its corners cut (four strips that do not meet, so it reads round), 2 px deep,
    # standing on the ring's front ledge against the housing (its top 2 px over the housing's top); the dial face 4x4
    # 1 px back inside it. The needle is a bone.
    P(m, 'gauge_bezel_t', [-6, 28, -8], [-2, 29, -6], 'brass', 'gauge_bezel')
    P(m, 'gauge_bezel_b', [-6, 23, -8], [-2, 24, -6], 'brass', 'gauge_bezel')
    P(m, 'gauge_bezel_l', [-7, 24, -8], [-6, 28, -6], 'brass', 'gauge_bezel')
    P(m, 'gauge_bezel_r', [-2, 24, -8], [-1, 28, -6], 'brass', 'gauge_bezel')
    P(m, 'gauge_face', [-6, 24, -7], [-2, 28, -6], 'gauge', 'gauge_face')
    P(m, 'gauge_back', [-6, 27, -6], [-2, 29, -5], 'dsteel', 'gauge_back')   # the case behind the dial
    # the sponge tray: a dark steel mat on the housing's top, 1 px wider than the sponge all round
    P(m, 'tray', [1, 27, -6], [7, 28, -1], 'dsteel', 'tray')

    # ---- the brine drum (back half): a stepped enamel drum, A x -6..4, B steps x -7..-6 and 4..5, y 23..32. The
    # sight glass is a slot x -1..1 through A's front, 2 px deep: glass z 0..1, the bubbles z 1..2, the brine face z 2 --
    P(m, 'drum_l', [-6, 23, 0], [-1, 32, 7], 'enamel2', 'drum')
    P(m, 'drum_r', [1, 23, 0], [4, 32, 7], 'enamel2', 'drum')
    P(m, 'drum_mb', [-1, 23, 2], [1, 32, 7], 'enamel2', 'drum')    # its north face, y 27..30, is the brine (painted)
    P(m, 'drum_mlo', [-1, 23, 0], [1, 27, 2], 'enamel2', 'drum')   # under the window: the bubbles wait here
    P(m, 'drum_mhi', [-1, 30, 0], [1, 32, 2], 'enamel2', 'drum')   # over the window: the bubbles vanish here
    P(m, 'drum_sl', [-7, 23, 1], [-6, 32, 6], 'enamel2', 'drum')
    P(m, 'drum_sr', [4, 23, 1], [5, 32, 6], 'enamel2', 'drum')
    P(m, 'sight_glass', [-1, 27, 0], [1, 30, 1], 'glass', 'sight_glass')
    P(m, 'jamb_l', [-2, 27, -1], [-1, 30, 0], 'dsteel', 'jamb_l')
    P(m, 'jamb_r', [1, 27, -1], [2, 30, 0], 'dsteel', 'jamb_r')

    def hoop(tag, y, front=True):
        """A dark hoop 1 px proud all round the stepped drum (its outline offset 1 px: x -7..5 for z -1..8, x -8..6
        for z 0..7)."""
        part = 'hoop_' + tag
        if front:
            P(m, part + '_f', [-7, y, -1], [5, y + 1, 0], 'dsteel', part)
        P(m, part + '_b', [-7, y, 7], [5, y + 1, 8], 'dsteel', part)
        P(m, part + '_w', [-8, y, 0], [-7, y + 1, 7], 'dsteel', part)
        P(m, part + '_e', [5, y, 0], [6, y + 1, 7], 'dsteel', part)
        for c, (x, z) in enumerate([(-7, 0), (4, 0), (-7, 6), (4, 6)]):
            P(m, '%s_c%d' % (part, c), [x, y, z], [x + 1, y + 1, z + 1], 'dsteel', part)
    hoop('lo', 24, front=False)            # its front would be inside the housing
    hoop('hi', 30)                         # over the sight glass: the window's top


    # ---- bones -----------------------------------------------------------------------------------------------------
    m.bone('needle', list(NEEDLE_PIVOT), rot=[0, 0, NEEDLE_REST])
    nx, ny, nz = NEEDLE_PIVOT
    # Keep the outer corner inside the 2 px dial radius as the needle sweeps.
    ny -= 5 / 64
    P(m, 'needle', [nx - 0.5, ny, -8], [nx + 0.5, ny + 2, -7], 'rubber', 'needle', 'needle')

    m.bone('sponge', list(SPONGE_PIVOT))
    P(m, 'sponge_dry', [2, 28, -5], [6, 30, -2], 'sponge', 'sponge', 'sponge')
    P(m, 'sponge_wet', [2, 26, -5], [6, 28, -2], 'wet', 'sponge', 'sponge')
    m.locator('sponge', [4, 30, -3.5], 'sponge')

    m.bone('bubbles', [BUBBLE_X, BUBBLE_REST_Y + 0.5, 1.5])
    for i in (1, 2, 3):
        b = 'bubble_%d' % i
        m.bone(b, [BUBBLE_X, BUBBLE_REST_Y + 0.5, 1.5], 'bubbles')
        # Let each bubble finish just inside the drum above the window.
        y = BUBBLE_REST_Y + 1 / 16
        P(m, b, [BUBBLE_X - 0.5, y, BUBBLE_Z[0]], [BUBBLE_X + 0.5, y + 1, BUBBLE_Z[1]],
          'bubble', b, b)

    # ---- locators (root ones are for the game code's numbers; the sponge's rides its bone) ----------------------
    m.locator('vat', [0, 3, 0], None)
    m.locator('drum_top', [-1, 32, 3.5], None)

    # ---- stand-ins (never exported): a Life Support jar on the grate, its head inside ---------------------------
    g = m.group('standin_jar', None)
    P(m, 'si_jar_base', [-7, 3, -7], [7, 4, 7], 'stand', 'si', g)
    P(m, 'si_jar_glass', [-6, 4, -6], [6, 17, 6], 'jglass', 'si', g)
    P(m, 'si_jar_head', [-3, 7, -3], [3, 13, 3], 'stand', 'si', g)
    P(m, 'si_jar_lid', [-7, 17, -7], [7, 18, 7], 'steel', 'si', g)
    P(m, 'si_jar_valve', [-1, 18, -1], [1, 19, 1], 'brass', 'si', g)

    # ---- cell shapes (Java cell coordinates; the game's, recorded here) --------------------------------------------
    m.shape('lower', (0, 0, 0, 16, 3, 16))
    m.shape('lower', (0, 3, 0, 1, 16, 16))
    m.shape('lower', (15, 3, 0, 16, 16, 16))
    m.shape('lower', (1, 3, 15, 15, 16, 16))
    m.shape('upper', (0, 0, 0, 1, 6, 16))
    m.shape('upper', (15, 0, 0, 16, 6, 16))
    m.shape('upper', (1, 0, 15, 15, 6, 16))
    m.shape('upper', (0, 6, 0, 16, 16, 16))
    return m


GLASS = ('pane_f', 'pane_b', 'pane_l', 'pane_r', 'sight_glass')
GLASS_FRAME = (0xa8, 0xd0, 0xd9, 255)
GLASS_DIM = (0x8b, 0xc1, 0xcd, 255)


def clear_glass(path):
    """Cutout clear glass on the placeholder: each glass face a 1 px frame (lit top and left, dim bottom and right)
    and two short streaks, clear inside; the sight glass only its top row."""
    from PIL import Image
    with open(path, encoding='utf-8') as fh:
        d = json.load(fh)
    png = os.path.splitext(path)[0] + '_placeholder.png'
    im = Image.open(png).convert('RGBA')
    px = im.load()
    W, H = im.size
    for e in d['elements']:
        if e.get('type') != 'cube' or e['name'] not in GLASS:
            continue
        for fc in e['faces'].values():
            if fc.get('texture') is None:
                continue
            u0, v0, u1, v1 = fc['uv']
            xa, xb = sorted((int(u0), int(u1)))
            ya, yb = sorted((int(v0), int(v1)))
            for y in range(ya, yb):
                for x in range(xa, xb):
                    if not (0 <= x < W and 0 <= y < H):
                        continue
                    if e['name'] == 'sight_glass':
                        px[x, y] = GLASS_FRAME if y == ya else (0, 0, 0, 0)
                    elif y == ya or x == xa:
                        px[x, y] = GLASS_FRAME
                    elif y == yb - 1 or x == xb - 1:
                        px[x, y] = GLASS_DIM
                    else:
                        px[x, y] = (0, 0, 0, 0)
            if e['name'] != 'sight_glass' and xb - xa >= 6 and yb - ya >= 4:
                for (x, y, c) in [(xa + 2, ya + 2, GLASS_FRAME), (xa + 3, ya + 1, GLASS_FRAME),
                                  (xb - 3, yb - 2, GLASS_DIM), (xb - 2, yb - 3, GLASS_DIM)]:
                    px[x, y] = c
    im.save(png)
    with open(png, 'rb') as fh:
        d['textures'][0]['source'] = 'data:image/png;base64,' + base64.b64encode(fh.read()).decode()
    with open(path, 'w', encoding='utf-8') as fh:
        json.dump(d, fh, indent=1)


if __name__ == '__main__':
    mm = model()
    mm.write(PATH)
    clear_glass(PATH)
    print(kit.shapes_java(mm))
