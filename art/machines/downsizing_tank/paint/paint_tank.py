"""Downsizing Tank: the painted sheet, every pixel placed from palette keys.

    python -I art/machines/downsizing_tank/paint/paint_tank.py                # writes block/machine/downsizing_tank.png
    python -I art/machines/downsizing_tank/paint/paint_tank.py --preview DIR  # also DIR/tank_rest.png (stand-ins on)
Then: python -I tools/tex/tex.py adopt block/machine/downsizing_tank.png

One sheet for the baked body (the lamp's lens island included; the game swaps the lens by blockstate) and the six
bones (needle, sponge, bubbles, bubble_1..3). Dry and funny, not horror.

The value plan (110 px first):
  DARK   the plinth, its grate's gaps (r0 between steel bars), the frame round the glass (s1 posts and rails), the
         drum's hoops, the sponge tray
  LIGHT  the ivory housing (K2 faces, e2 field under an e3 lip) and the drum; the glass is cutout clear (a 1 px
         g2/g1 frame, one g3 diagonal glint at the upper left, clear inside) so the jar inside reads
  ACCENT the gauge's brass bezel (the lid ring and plate in dull brass, b2); the yellow sponge (w2, w3 top, placed
         pores) and its dark wet layer (w0, q1 pores); the teal brine in the sight glass (l1 under an l3 meniscus); the
         lamp. The head unit is two colours: ivory, with dark steel hoops, tray, jambs, bung and gauge case
"""
import argparse
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'kit', 'paint'))
import kitpaint as K  # noqa: E402

MDIR = os.path.join(HERE, '..')
BBMODEL = os.path.join(MDIR, 'downsizing_tank.bbmodel')
PLACEHOLDER = os.path.join(MDIR, 'downsizing_tank_placeholder.png')
SHEET = os.path.join(K.OUT, 'downsizing_tank.png')
GLASS = ('pane_f', 'pane_b', 'pane_l', 'pane_r', 'sight_glass')
WINDOW = (27, 30)          # the sight glass's rows (world y)


def base(S):
    K.feet(S, 'foot_')
    # the slab: s1 sides with no lit row (the rails and rim above make the edge), its top the grate's gaps (r0)
    for f in S.faces('slab', K.SIDES):
        f.fill('s1')
    S.face('slab', 'up').fill('r0')
    S.face('slab', 'down').fill('s0')
    for n in ('rim_l', 'rim_r', 'rim_b', 'rim_f', 'rail_l', 'rail_r', 'rail_f', 'rail_b'):
        for f in S.faces(n, K.SIDES):
            f.fill('s1')
        S.face(n, 'up').fill('s2')
        S.face(n, 'down').fill('s0')
    # the grate: steel bars, lit tops (the jar stands on them), a darker front so they read as bars over a pit
    for n in S.names('bar_'):
        for f in S.faces(n, K.SIDES):
            f.fill('s2')
        up = S.face(n, 'up')
        up.fill('s3')
        up.by_world(lambda c, r, x, y, z: 's4' if x > 6 else None)        # the lit west end
        S.face(n, 'down').fill('s0')
    dull_plate(S)


def vat(S):
    for n in S.names('post_'):
        for f in S.faces(n, K.SIDES):
            f.fill('s2' if f.side in ('north', 'west') else 's1')
        S.face(n, 'up').fill('s2')
        S.face(n, 'down').fill('s0')
    for n in ('pane_f', 'pane_b', 'pane_l', 'pane_r'):
        for f in S.faces(n):
            if f.W >= 4 and f.H >= 4:
                pane(f)
            else:
                f.fill('g1')                                  # the 1 px edges, pressed against posts and rails
    # the lid ring: dull brass, 1 px tall, a step under the field brass so it does not take the eye from the jar:
    # sides b2 (b3 on the lit front and left), its top (the ledge before the housing) b2 with a b3 lit edge, its
    # underside (the vat's ceiling) b0
    for f in S.faces('ring', K.SIDES):
        f.fill('b3' if f.side in ('north', 'west') else 'b2')
    K.brass_top(S.face('ring', 'up'), edge='b3', field='b2', band=False)
    S.face('ring', 'down').fill('b0')


def pane(f):
    """Cutout clear glass with the jar to show: a 1 px frame a step under the glint (g2 top and left, g1 bottom and
    right), clear inside, and one diagonal glint 4 px long at the upper left in the lightest step (g3), as vanilla's
    glass has its shine."""
    for c, r in f.each():
        k = '.'
        if r == 0 or c == 0:
            k = 'g2'
        elif r == f.H - 1 or c == f.W - 1:
            k = 'g1'
        f.put(c, r, k)
    if f.W >= 8 and f.H >= 8:
        for i in range(4):
            f.put(2 + i, 5 - i, 'g3')


def dull_plate(S, cube='makers_plate', face='north'):
    """K7 in dull brass (a step under the kit's): rivets b3 at the top corners, the engraved name b0 between them,
    the lower row b2 with a b1 right end; top b3, sides b1, underside b0."""
    f = S.face(cube, face)
    f.rows(['b3 b0 b0 b3', 'b2 b2 b2 b1'])
    for s in K.SIDES:
        if s != face:
            S.face(cube, s).fill('b1')
    S.face(cube, 'up').fill('b3')
    S.face(cube, 'down').fill('b0')


def head_unit(S):
    for n in ('housing_a', 'housing_b'):
        for f in S.faces(n, K.SIDES):
            K.enamel_body(f, 23, 27)
        K.enamel_top(S.face(n, 'up'))
        S.face(n, 'down').fill('e0')
    K.lamp_bezel(S)
    K.lens_on_sheet(S, 'lamp_lens', 'ready')
    # the gauge: the head unit's one brass accent (field b3, lit top strip b4, bottom strip b1 where it stands on the
    # ring); an ivory dial (e4, the housing's own colour a step up) with a dark mark at the low end (top left) and the
    # red mark at the high end (top right), so the dark needle reads on it; the case behind it dark steel
    for n in S.names('gauge_bezel'):
        tag = n[-1]
        for f in S.faces(n, K.SIDES):
            f.fill({'t': 'b4', 'b': 'b1'}.get(tag, 'b3') if f.side == 'north' else {'t': 'b3'}.get(tag, 'b2'))
        S.face(n, 'up').fill('b4' if tag == 't' else 'b3')
        S.face(n, 'down').fill('b1')
    dial = S.face('gauge_face', 'north')
    dial.rows(['s1 e4 e4 R2', 'e4 e4 e4 e4', 'e4 e4 e4 e4', 'e3 e4 e4 e3'])
    for s in ('east', 'west', 'south', 'up', 'down'):
        S.face('gauge_face', s).fill('e2')
    K.small(S, 'gauge_back', 's', 1, top='s2', bottom='s0')
    # the tray: a dark steel mat, its lit front edge on top
    K.small(S, 'tray', 's', 1, top='s2', bottom='s0')
    S.face('tray', 'up').by_world(lambda c, r, x, y, z: 's3' if z < -5 else None)
    drum(S)


def drum(S):
    for n in S.names('drum_'):
        for f in S.faces(n, K.SIDES):
            K.enamel_body(f, 23, 32, bead=False)
        K.enamel_top(S.face(n, 'up'))
        S.face(n, 'down').fill('e0')
    # the bung on the drum's top (where the brine went in): a dark steel cap 2x2 in a dark ring
    for n in ('drum_l', 'drum_mb', 'drum_r'):
        def bung(c, r, x, y, z):
            if -2 < x < 0 and 3 < z < 5:
                return 's3' if (x > -1 and z < 4) else 's2'
            if -3 < x < 1 and 2 < z < 6:
                return 's1'
            return None
        S.face(n, 'up').by_world(bung)
    # the sight glass's inside: the brine face (l1 under an l3 meniscus row, l0 at the foot), the slot's walls l0
    y0, y1 = WINDOW

    def brine(c, r, x, y, z):
        if y0 < y < y1:
            return 'l3' if y > y1 - 1 else ('l0' if y < y0 + 1 else 'l1')
        return None
    S.face('drum_mb', 'north').by_world(brine)
    for n, side in (('drum_l', 'east'), ('drum_r', 'west')):
        S.face(n, side).by_world(lambda c, r, x, y, z: 'l0' if (y0 < y < y1 and z < 2) else None)
    sg = S.face('sight_glass', 'north')
    for c, r in sg.each():
        sg.put(c, r, 'g3' if (r == 0 and c == 0) else '.')   # one glint at the top left: glass, and the bubbles show
    for s in ('east', 'west', 'south', 'up', 'down'):
        S.face('sight_glass', s).fill('.' if s == 'south' else 'g2')
    for n in ('jamb_l', 'jamb_r'):
        K.small(S, n, 's', 1, top='s2', bottom='s0')
    for n in S.names('hoop_'):
        for f in S.faces(n, K.SIDES):
            f.fill('s1')
        S.face(n, 'up').fill('s2')
        S.face(n, 'down').fill('s0')


def bones(S):
    # the needle: rubber, one tone; its tip a step lighter so it reads on the dial
    K.small(S, 'needle', 'r', 1, top='r2', bottom='r0')
    S.face('needle', 'north').rows(['r0', 'r1'])
    # the sponge, dry: w2 sides, a w3 top, pores placed (w1 on the sides, w2 on the top), w1 underside
    for f in S.faces('sponge_dry', K.SIDES):
        f.fill('w2')
        f.row(0, 'w3')
        for (c, r) in ((1, 1), (3, 0)) if f.W >= 4 else ((1, 1),):
            f.put(c, r, 'w1')
    up = S.face('sponge_dry', 'up')
    up.fill('w3')
    for (c, r) in ((0, 0), (2, 1), (1, 2), (3, 2)):
        up.put(c, r, 'w2')
    S.face('sponge_dry', 'down').fill('w1')
    # the wet layer: a dark band (w0) with q1 pores; its top row under the dry top a step darker still (the wet line)
    for f in S.faces('sponge_wet', K.SIDES):
        f.fill('w0')
        f.row(0, 'q2')
        for (c, r) in ((0, 1), (2, 1)) if f.W >= 4 else ((1, 1),):
            f.put(c, r, 'q1')
    S.face('sponge_wet', 'up').fill('w0')
    S.face('sponge_wet', 'down').fill('q1')
    # the bubbles: pale brine, a lit top
    for n in S.names('bubble_'):
        K.small(S, n, 'l', 3, top='l3', bottom='l2')


def paint(S):
    base(S)
    vat(S)
    head_unit(S)
    bones(S)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--preview')
    a = ap.parse_args()
    S = K.Sheet(BBMODEL)
    paint(S)
    miss = S.missing(clear_ok=GLASS)
    if miss:
        sys.exit('unpainted faces: %s' % miss)
    print('wrote', S.save(SHEET))
    if a.preview:
        os.makedirs(a.preview, exist_ok=True)
        K.standins_from(S, PLACEHOLDER)
        S.save(os.path.join(a.preview, 'tank_rest.png'))
        print('previews in', a.preview)


if __name__ == '__main__':
    main()
