"""The Aerial Survey Division's fittings, painted from the palette (art/palette.json). No randomness anywhere.

    python art/entity/host_fit/aerial/paint_aerial.py            # writes every sheet
    python art/entity/host_fit/aerial/paint_aerial.py --check    # repaints in memory and compares with the files

Writes, under textures/entity/host_fit/ (each model's numbers are in aerial_neck_geo.py):
- aerial_neck.png: the Lookout Neck. A black rubber pad; a steel turret drum with a brass band, rivets and bolted
  lugs, strapped to the crown with steel straps and brass buckles; steel knuckles with a brass hinge pin each side;
  brass sleeves with a lit streak down each face, a ring of rivets near each end and a dark ring at each end; steel collars and rams; the
  lantern cage: a brass socket plate and ring on a steel frame, steel posts and top rail, a brass hood and cap with a
  steel carrying bail.
- aerial_neck_happy.png: the Rideshare issue. Its sleeves safety orange with a reflector band near each end, its
  straps leather, its slewing ring, hood and cap steel (brass beside a harness's leather reads as mustard).
At our normal density: one texel to a pixel of the model (the model is built at our own 16 px to a block).
"""
import hashlib
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..', '..'))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import boxuv_paint as P  # noqa: E402
sys.path.insert(0, HERE)
import aerial_neck_geo as N  # noqa: E402

TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'headinajar', 'textures', 'entity', 'host_fit')
OUT = {}
FIELD = {'b': 3, 's': 2, 'r': 1, 'h': 2, 'x': 2, 'm': 1}
LETTER = {'brass': 'b', 'steel': 's', 'leather': 'm'}


def k(m, i, field=None):
    return P.st('%s%d' % (m, FIELD[m] if field is None else field), i)


def base(S, cube, m, field=None):
    """Every face of a part in its material: the top a step up with a lit edge, the sides edged, the underside dark."""
    for f in S.faces(cube):
        if f.side == 'up':
            f.fill(k(m, 1, field))
            if f.H >= 3 and f.W >= 3:
                f.row(0, k(m, 2, field))
                f.col(0, k(m, 2, field))
                f.row(f.H - 1, k(m, 0, field))
                f.col(f.W - 1, k(m, 0, field))
        elif f.side == 'down':
            f.fill(k(m, -1, field))
        else:
            f.fill(k(m, 0, field))
            if f.H >= 2:
                f.row(0, k(m, 1, field))
                f.row(f.H - 1, k(m, -1, field))


def rivets(f, m, rows, step=3):
    for r in rows:
        for c in range(1, f.W - 1, step):
            P.rivet(f, c, r, k(m, 2), k(m, -2))


def drum(S):
    base(S, 'drum', 's')
    for f in S.faces('drum', P.SIDES):
        # a brass band round the drum's middle, rivets along it
        r = f.H // 2
        f.row(r, k('b', 0))
        f.row(r - 1, k('b', 1))
        for c in range(1, f.W - 1, 4):
            f.put(c, r - 1, k('b', 2))
    for n in S.names('lug_'):
        P.small(S, n, 's', 2, bolt=False)
        S.face(n, 'up').put(0, 0, k('s', 3))


def knuckle(S, cube):
    base(S, cube, 's', 1)
    # the hinge pin: a brass boss on each end face (east and west, across the neck)
    for side in ('east', 'west'):
        f = S.face(cube, side)
        cx, cy = f.W // 2 - 1, f.H // 2 - 1
        f.rows(['%s %s' % (k('b', 1), k('b', 2)), '%s %s' % (k('b', 0), k('b', 1))], cx, cy)


def sleeve(S, cube, m):
    """A length's sleeve: its field, a riveted seam down each side (brass) or reflector bands (hi-vis), dark ends."""
    for f in S.faces(cube):
        if f.side in ('up', 'down'):
            f.fill(k(m, -2))
            continue
        f.fill(k(m, 0))
        f.col(0, k(m, 1))
        f.col(f.W - 1, k(m, -1))
        f.row(0, k(m, -2))
        f.row(f.H - 1, k(m, -2))
        if m == 'b':
            # a rolled tube, not staves: one lit streak down the face, a ring of rivets 2 px in from each end
            if f.W >= 6:
                f.col(2, k(m, 1), 1, f.H - 1)
            for r in (2, f.H - 4):
                if 2 <= r < f.H - 3:
                    for c in range(1, f.W - 2, 4):
                        P.rivet(f, c, r, k(m, 2), k(m, -2))
        else:
            # two reflector bands, 2 px each, 2 px in from each end
            for r0 in (2, f.H - 4):
                if 2 <= r0 < f.H - 2:
                    f.row(r0, 'x2')
                    f.row(r0 + 1, 'x1')


def plate(S, cube, m='b'):
    base(S, cube, m)
    up = S.face(cube, 'up')
    for r in (1, up.H - 3):
        for c in range(1, up.W - 2, 4):
            P.rivet(up, c, r, k(m, 2), k(m, -2))


def strap(S, cube, m):
    """A crown strap: its field with a darker edge each side (stitched leather, or a pressed steel band)."""
    base(S, cube, m)
    for f in S.faces(cube):
        if f.side in ('up', 'down') or f.W < 3:
            continue
        if f.H >= f.W:
            f.col(0, k(m, -1))
            f.col(f.W - 1, k(m, -1))
            if m == 'm':
                for r in range(1, f.H - 1, 2):
                    f.put(1, r, k(m, 1))
        else:
            f.row(0, k(m, 1))


def neck(name, m):
    spec = N.SPECS[name]
    t, st = LETTER[spec['trim']], LETTER[spec['strap']]
    S = P.Sheet(os.path.join(HERE, name + '.bbmodel'))
    base(S, 'pad', 'r')
    drum(S)
    base(S, 'slew', t, 2)
    for f in S.faces('slew', P.SIDES):
        for c in range(1, f.W - 1, 3):
            f.put(c, 0, k(t, 1))
    for n in S.names('strap_'):
        strap(S, n, st)
    for n in S.names('buckle_'):
        # a brass buckle: lit on top, its tongue a dark pixel across the middle
        P.small(S, n, 'b', 3, bolt=False)
        up = S.face(n, 'up')
        up.fill(k('b', 2))
        if up.W > up.H:
            up.col(up.W // 2, k('b', -1))
        else:
            up.row(up.H // 2, k('b', -1))
    for n in sorted(S.names('neck_')) + ['cradle_knuckle']:
        if n.endswith('_knuckle'):
            knuckle(S, n)
        elif n.endswith('_sleeve'):
            sleeve(S, n, m)
        elif n.endswith('_collar'):
            base(S, n, 's', 1)
            for f in S.faces(n, P.SIDES):
                f.row(0, k('s', 2))
        elif n.endswith('_ram'):
            P.post(S, n, 's', 3)
            for f in S.faces(n, P.SIDES):
                f.col(0, k('s', 2))
        elif n.endswith('_lug'):
            P.small(S, n, 's', 1)
    # the lantern cage
    plate(S, 'floor')
    for n in S.names('ring_'):
        base(S, n, 'b', 4)
    base(S, 'rail', 's', 1)
    for f in S.faces('rail', ('north', 'south')):
        for c in range(2, f.W - 2, 5):
            f.put(c, 0, k('s', 2))
    for n in S.names('bar_') + S.names('spoke_'):
        P.small(S, n, 's', 1)
    for n in S.names('post_'):
        P.post(S, n, 's', 2)
    base(S, 'hood', t)
    for f in S.faces('hood', P.SIDES):
        f.row(f.H - 1, k(t, -2))
    plate(S, 'cap', t) if t == 'b' else base(S, 'cap', t, 3)
    for n in S.names('bail_'):
        P.small(S, n, 's', 3, bolt=False)
    base(S, 'bracket', 's', 1)
    OUT[name + '.png'] = S


def _bytes(img):
    b = io.BytesIO()
    img.save(b, format='PNG')
    return b.getvalue()


def main():
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    neck('aerial_neck', 'b')
    neck('aerial_neck_happy', 'h')
    check = '--check' in sys.argv
    bad = 0
    for name, S in sorted(OUT.items()):
        miss = S.missing()
        assert not miss, (name, miss)
        path = os.path.join(TEX, name)
        if check:
            have = open(path, 'rb').read() if os.path.exists(path) else b''
            if hashlib.sha256(have).digest() != hashlib.sha256(_bytes(S.img)).digest():
                print('DIFF', name)
                bad += 1
        else:
            os.makedirs(TEX, exist_ok=True)
            with open(path, 'wb') as fh:
                fh.write(_bytes(S.img))
    if check:
        print('aerial sheets: %d differ' % bad if bad else 'aerial sheets: all match')
        sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
