"""The statues' and the furniture's looks, painted from the palette (art/palette.json). No randomness anywhere.

    python art/entity/copper_looks/paint_copper_looks.py            # writes every sheet
    python art/entity/copper_looks/paint_copper_looks.py --check    # repaints in memory and compares with the files

Writes, under textures/entity/copper_looks/:
- retiree.png: the retiree's lanyard loop and strands (the tint ramp: the game multiplies them by the employer's
  colour, as the worn lanyard's cord), the card by grade (the worn badge's white card: an Associate's brass foot, a
  Senior's brass head, a Team Lead's brass sides; the face's 2 x 2 is left dark, the code draws it in the employer's
  colour), the RETIRED ribbon (red office ink), the Team Lead's navy tie (office ink, the knot a step darker);
- mascot.png: the red sweatband, the white hotel towel with its blue stripe, the striped party hat with its yellow tip,
  the bunting pennant (the tint ramp: tinted red, yellow and blue in turn), the clock's three week cards (red with a
  white dial, green with a pale leaf, gold with a white star) on their hemp strings;
- on_leave_tag.png: a manila tag (the punched hole by the thread; its words are the game's), its hemp thread.

Lit and shaded the house way: the face toward the viewer at the field step, tops a step up, undersides and the faces
that turn away a step down. Everything is at the golem's own scale: one texel to a pixel.
"""
import hashlib
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import boxuv_paint as P  # noqa: E402

TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'headinajar', 'textures', 'entity', 'copper_looks')
OUT = {}


def shaded(S, cube, field, up=None, down=None, sides=None):
    """Each face one tone: the sides at `field` (or per side from `sides`), the top `up`, the underside `down`."""
    for f in S.faces(cube):
        if f.side == 'up':
            f.fill(up or field)
        elif f.side == 'down':
            f.fill(down or field)
        else:
            f.fill((sides or {}).get(f.side, field))


# --------------------------------------------------------------------------------------------- the retiree
def retiree():
    S = P.Sheet(os.path.join(HERE, 'retiree.bbmodel'))
    # the loop and the strands: lit on the outward faces, a step down below (n is multiplied by the employer's colour)
    for n in ('cord_loop', 'cord_sit_loop'):
        shaded(S, n, 'n4', up='n5', down='n3')
    for n in ('strand_a', 'strand_b'):
        shaded(S, n, 'n4', up='n5', down='n3', sides={'east': 'n3', 'west': 'n3'})
    for g in range(4):
        n = 'card_%d_box' % g
        shaded(S, n, 'e3', up='e4', down='e2')
        f = S.face(n, 'north')
        f.fill('e4')
        # the card's own shading: the foot a step down, the far edge (the golem's left) a step down
        f.row(3, 'e2')
        f.col(3, 'e3', 0, 3)
        # the face's place, left dark under the code-drawn face (so a gap never shows white)
        for c, r in ((1, 1), (2, 1), (1, 2), (2, 2)):
            f.put(c, r, 'n1')
        # the grade, as the worn badge shows it (an Intern's card is plain)
        if g >= 1:
            f.row(3, 'b2')
        if g >= 2:
            f.row(0, 'b4')
            f.put(3, 0, 'b3')
        if g >= 3:
            f.col(0, 'b3', 1, 3)
            f.col(3, 'b2', 1, 3)
        if g >= 1:
            for s in ('down',):
                S.face(n, s).fill('b1')
    # RETIRED: red office ink, the face toward the viewer at the brightest step, its edges a step down
    shaded(S, 'ribbon_band', 'd1', up='d2', down='d0', sides={'north': 'd2', 'south': 'd0'})
    # the tie: navy, the knot a step darker (it is tied), a lighter stripe across the broad end
    shaded(S, 'tie_knot', 'k0', up='k1', down='k0')
    shaded(S, 'tie_blade', 'k1', up='k1', down='k0', sides={'east': 'k0', 'west': 'k0'})
    shaded(S, 'tie_end', 'k1', up='k1', down='k0', sides={'east': 'k0', 'west': 'k0'})
    S.face('tie_end', 'north').put(0, 0, 'k2')
    return S


# --------------------------------------------------------------------------------------------- the Mascot
def mascot():
    S = P.Sheet(os.path.join(HERE, 'mascot.bbmodel'))
    # Crunch Week: a red terry band, its upper row catching the light
    for f in S.faces('band'):
        if f.side in P.SIDES:
            f.row(0, 'd2')
            f.row(1, 'd1')
            # a white maker's stripe at the front centre (it reads as a sweatband, not a bandage)
            if f.side == 'north':
                f.put(3, 0, 'e5')
                f.put(4, 0, 'e5')
    # Wellness Week: a white hotel towel with a blue stripe round its middle row
    for f in S.faces('towel_wrap'):
        if f.side in P.SIDES:
            f.row(0, 'e5')
            f.row(1, 'k2')
            f.row(2, 'e3')
    for n in ('towel_end_0', 'towel_end_1'):
        shaded(S, n, 'e3', up='e5', down='e2', sides={'north': 'e4'})
        f = S.face(n, 'north')
        f.row(0, 'e5')
        f.row(1, 'k2')
        f.row(2, 'e4')
    # Celebration: the paper hat, red and white rows (the base white over red, the top red over white), a yellow tip
    for f in S.faces('hat_base', P.SIDES):
        f.row(0, 'e5')
        f.row(1, 'd2')
    S.face('hat_base', 'up').fill('d1')
    S.face('hat_base', 'down').fill('d0')
    for f in S.faces('hat_top', P.SIDES):
        f.row(0, 'd2')
        f.row(1, 'e5')
    S.face('hat_top', 'up').fill('w3')
    S.face('hat_top', 'down').fill('d0')
    # the pennant: a pale triangle point down (the game tints it), its edges a step down
    tri = ['n5 n5 n5 n5', 'n4 n5 n5 n4', '. n4 n4 .', '. n4 n4 .']
    for side in ('north', 'south'):
        f = S.face('pennant_card', side)
        for r, line in enumerate(tri):
            for c, k in enumerate(line.split()):
                f.put(c, r, None if k == '.' else k)
                if k == '.':
                    S.px[f.x0 + c, f.y0 + r] = (0, 0, 0, 0)
    for side in ('east', 'west'):
        f = S.face('pennant_card', side)
        f.row(0, 'n4')
        f.row(1, 'n3')
    S.face('pennant_card', 'up').fill('n5')
    d = S.face('pennant_card', 'down')
    d.put(1, 0, 'n3')
    d.put(2, 0, 'n3')
    # the week cards: the face toward the viewer is the card's east face (4 wide, 5 tall)
    icons = {
        # a white stopwatch: its winder on top, the dial with a dark hand
        'crunch': ('d1', 'd0', 'd2', ['d1 e5 d1 d1', 'e4 e5 e5 d1', 'e5 k0 e5 d1', 'e4 e5 e4 d1', 'd0 d0 d0 d0']),
        # a pale leaf, its stem to the lower left
        'wellness': ('z1', 'z0', 'z2', ['z1 z1 z3 z3', 'z1 z3 z3 z3', 'z1 z3 z3 z1', 'z2 z1 z1 z1', 'z0 z0 z0 z0']),
        # a white star
        'celebration': ('b3', 'b2', 'b4', ['b3 e5 b3 b3', 'e5 e5 e5 b3', 'b3 e5 b3 b3', 'e4 b3 e4 b3', 'b2 b2 b2 b2']),
    }
    for w, (field, dark, lit, rows) in icons.items():
        n = 'week_%s_card' % w
        shaded(S, n, dark, up=lit, down=dark, sides={'west': field})
        S.face(n, 'east').rows(rows)
        shaded(S, 'week_%s_string' % w, 'q2', up='q3', down='q1')
    return S


# --------------------------------------------------------------------------------------------- the tag
def tag():
    S = P.Sheet(os.path.join(HERE, 'on_leave_tag.bbmodel'))
    shaded(S, 'tag_card', 'm3', up='m5', down='m2')
    # the face: card stock and the punched hole under the thread; the words (ON LEAVE) are written by the game, in its
    # own font, on the lower row, so from across the room it is a plain pale tag
    S.face('tag_card', 'north').rows(['m5 m1 m5', 'm4 m4 m4'])
    S.face('tag_card', 'south').rows(['m4 m1 m4', 'm3 m3 m3'])
    shaded(S, 'tag_thread', 'q2', up='q3', down='q1')
    return S


SHEETS = {'retiree.png': retiree, 'mascot.png': mascot, 'on_leave_tag.png': tag}


def main():
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    check = '--check' in sys.argv
    bad = []
    for name, fn in SHEETS.items():
        S = fn()
        clear_ok = ('pennant_card',)
        miss = S.missing(clear_ok=clear_ok)
        assert not miss, (name, miss)
        path = os.path.join(TEX, name)
        if check:
            buf = io.BytesIO()
            S.img.save(buf, 'PNG')
            want = hashlib.sha256(buf.getvalue()).hexdigest()
            have = hashlib.sha256(open(path, 'rb').read()).hexdigest() if os.path.exists(path) else None
            if want != have:
                bad.append(name)
        else:
            S.save(path)
            print('wrote', os.path.relpath(path, ROOT))
    if bad:
        sys.exit('differs from the paint script: %s' % bad)


if __name__ == '__main__':
    main()
