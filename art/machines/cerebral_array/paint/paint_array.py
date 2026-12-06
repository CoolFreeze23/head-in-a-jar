"""Cerebral Array (the jury box): the painted sheet and the broth level, every pixel placed from palette keys.

    python -I art/machines/cerebral_array/paint/paint_array.py                # writes the textures into the assets
    python -I art/machines/cerebral_array/paint/paint_array.py --preview DIR  # also DIR/array_rest.png, _work.png
Then adopt what it prints with tools/tex/tex.py adopt.

Writes, under textures/block/machine/:
  cerebral_array.png             128x256, the baked stand and the bones (nine cards, the gavel, the chair, the
                                 withdrawn seats' placards)
  cerebral_array_broth_0..4.png  the broth gauge's window (element 2x3x1), one per `broth` level, box-UV at (0, 0)

The value plan (110 px first), 0.8.4 at true size: the jars are the game's (real glass, real heads), so the stand
is a dark courtroom box that lets nine lit jars be the bright things:
  DARK   the three tiers' rubber risers and floors (r0, r1): a dark bay under each row; the polished wood rails (b1, b2)
         along each row's front; the gavel's dark wood head and its sound block
  LIGHT  the ivory cheeks up each tier's ends (the raked silhouette at ten blocks), the buff back boards of the gallery
  ACCENT the brass name rail, broth gauge and lamp; the copper urn; the nine vote cards (a neutral light base for the
         code's green, red and buff tints); the yellow withdrawn-seat placards (only while a bell sits)
Story marks, once each: the sound block worn pale at its centre; the polished brass bands on the gavel head; the
maker's plate on the back.
"""
import argparse
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'kit', 'paint'))
import kitpaint as K  # noqa: E402

MDIR = os.path.join(HERE, '..')
BBMODEL = os.path.join(MDIR, 'cerebral_array.bbmodel')
PLACEHOLDER = os.path.join(MDIR, 'cerebral_array_placeholder.png')
SHEET = os.path.join(K.OUT, 'cerebral_array.png')


def stand(S):
    # the tiers: the dark bay (r0 risers, a r1 top row where the light falls on the floor's edge), their tops the
    # rows' floors (r1), their undersides unseen
    for n in S.names('tier_'):
        for f in S.faces(n, K.SIDES):
            f.fill('r0')
        S.face(n, 'up').fill('r1')
        S.face(n, 'down').fill('r0')
    # the maker's plate, painted on the back of the top tier, low and centred (a 4x2 brass plate, N&S's name)
    back = S.face('tier_2', 'south')

    def plate(c, r, x, y, z):
        if -2 <= x < 2 and 4 <= y < 6:
            return 'b5' if (y == 5 and x in (-2, 1)) else ('b1' if y == 5 else 'b3')
        return None
    back.by_world(plate)
    # the jury-box rails: polished wood (b1, the lit top b2)
    for n in S.names('rail_'):
        for f in S.faces(n, K.SIDES):
            K.wood(f)
        K.wood_top(S.face(n, 'up'))
        S.face(n, 'down').fill('b0')
    # the ivory cheeks up each tier's ends: the raked silhouette, lit lip on top
    for n in S.names('cheek_'):
        for f in S.faces(n, K.SIDES):
            for c, r in f.each():
                f.put(c, r, 'e3' if r == 0 else ('e1' if r == f.H - 1 else 'e2'))
        K.enamel_top(S.face(n, 'up'))
        S.face(n, 'down').fill('e0')
    # the gallery's back boards: buff panels (e1 field, e2 lit top row), a recessed rubber rectangle low on the front
    for n in ('board_l', 'board_r'):
        for f in S.faces(n, K.SIDES):
            for c, r in f.each():
                f.put(c, r, 'e2' if r == 0 else 'e1')
        S.face(n, 'up').fill('e2')
        S.face(n, 'down').fill('e0')
    # the withdrawn seats' placards: yellow with a dark band of lettering (SEAT WITHDRAWN at a glance), steel feet
    for side in ('l', 'r'):
        n = 'placard_' + side
        for f in S.faces(n, K.SIDES):
            f.fill('w2')
            f.row(0, 'w3')
        for face in ('north', 'south'):
            f = S.face(n, face)
            for c in range(1, f.W - 1):
                f.put(c, 2, 'r1' if c % 2 else 'w1')
                f.put(c, 4, 'r1' if c % 3 else 'w1')
        S.face(n, 'up').fill('w3')
        S.face(n, 'down').fill('w1')
        K.small(S, 'placard_%s_foot' % side, 's', 1, top='s2', bottom='s0')
    for i in range(1, 10):
        n = 'card_%d_card' % i
        for f in S.faces(n):
            K.tint_base(f)


def bench(S):
    """The chairman's furniture: the broth gauge's brass frame, the lamp, the brass name rail, the copper urn with a
    brass lid and tap, the dark sound block (worn pale at its centre), the gavel (a dark wood head with polished brass
    bands at its ends, a steel handle)."""
    for n in ('gauge_l', 'gauge_r', 'gauge_t', 'urn_lid', 'urn_tap'):
        K.small(S, n, 'b', 3, top='b4', bottom='b1')
    for n in ('namerail_l', 'namerail_r'):
        for f in S.faces(n, K.SIDES):
            K.brass_rail(f)
        K.brass_top(S.face(n, 'up'), band=False)
        S.face(n, 'down').fill('b1')
    u = 'urn_body'
    for f in S.faces(u, K.SIDES):
        for c, r in f.each():
            f.put(c, r, 'c6' if r == 0 else ('c5' if c == 1 else ('c2' if r == f.H - 1 else 'c4')))
    S.face(u, 'up').fill('c5')
    S.face(u, 'down').fill('c1')
    sb = 'sound_block'
    for f in S.faces(sb, K.SIDES):
        f.fill('b0')
        f.row(0, 'b1')
    up = S.face(sb, 'up')
    up.fill('b1')
    for c in range(1, 4):
        up.put(c, 2, 'b2')
    S.face(sb, 'down').fill('b0')
    h = 'gavel_head'
    for f in S.faces(h, K.SIDES):
        K.wood(f, grain=False)
        if f.W >= 4:
            f.col(0, 'b4')
            f.col(f.W - 1, 'b3')
    S.face(h, 'up').fill('b1')
    S.face(h, 'down').fill('b0')
    K.small(S, 'gavel_handle', 's', 3, top='s4', bottom='s1')
    K.lamp_bezel(S, face='north')
    K.lens_on_sheet(S, 'lamp_lens', 'ready')
    rows = broth_rows(2)
    for f in S.faces('broth_face'):
        for c, r in f.each():
            f.put(c, r, rows[r] if f.H == 3 else 't1')


def broth_rows(level):
    """The urn's 2x3 window, top to bottom: empty rows dark glass (t0, a t4 glint at the top left), the broth from the
    bottom, its top row the meniscus (f3), the body f2. Levels 0-4 fill 0, 1, 2, 3 rows; level 4 is full to the brim,
    its top row the froth (f4)."""
    fill = {0: 0, 1: 1, 2: 2, 3: 3, 4: 3}[level]
    out = []
    for r in range(3):
        if r >= 3 - fill:
            out.append(('f4' if level == 4 else 'f3') if r == 3 - fill else 'f2')
        else:
            out.append('t4' if r == 0 else 't0')
    return out


def broth_textures():
    paths = []
    for lv in range(5):
        rows = broth_rows(lv)

        def face(fr, side, c, r, W, H, rows=rows):
            if side == 'north':
                return 't0' if (rows[r] == 't4' and c == 1) else rows[r]
            return 't1'
        p = os.path.join(K.OUT, 'cerebral_array_broth_%d.png' % lv)
        paths.append(K.state_sprite(p, 2, 3, 1, face, fill='t1'))
    return paths


def paint(S):
    stand(S)
    bench(S)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--preview')
    a = ap.parse_args()
    S = K.Sheet(BBMODEL)
    paint(S)
    miss = S.missing()
    if miss:
        sys.exit('unpainted faces: %s' % miss)
    out = [S.save(SHEET)] + broth_textures()
    for p in out:
        print('wrote', p)
    if a.preview:
        os.makedirs(a.preview, exist_ok=True)
        K.standins_from(S, PLACEHOLDER)
        S.save(os.path.join(a.preview, 'array_rest.png'))
        K.lens_on_sheet(S, 'lamp_lens', 'work')
        S.save(os.path.join(a.preview, 'array_work.png'))
        print('previews in', a.preview)


if __name__ == '__main__':
    main()
