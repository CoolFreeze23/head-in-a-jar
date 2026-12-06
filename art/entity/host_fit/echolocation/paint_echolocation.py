"""The Echolocation Department's fitting, painted from the palette (art/palette.json). No randomness anywhere.

    python art/entity/host_fit/echolocation/paint_echolocation.py            # writes the sheet
    python art/entity/host_fit/echolocation/paint_echolocation.py --check    # repaints in memory and compares

Writes textures/entity/host_fit/sonar_dome.png, the Sonar Dome (its numbers are in sonar_dome_geo.py): a steel
receiver with a brass band round its top, a rivet each side and a brass grille in front; a black rubber chest strap
with a brass buckle; a steel cup round the jar's foot with a brass rim and a dark floor; a steel strap over the
lid with a rivet at each end; two brass ear horns, each on a bolted steel foot, the stem lit down one edge, a stepped
throat and bell, the bell's rim lit, its outside one brass with a lit lip, its inside and the stem's mouth dark.
At our normal density: one texel to a pixel of the model.
"""
import hashlib
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..', '..'))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import boxuv_paint as P  # noqa: E402

TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'headinajar', 'textures', 'entity', 'host_fit')
OUT = {}
FIELD = {'b': 3, 's': 2, 'r': 1}
# each side of a four-part ring, and which of its faces looks into the hole
INNER = {'front': 'south', 'back': 'north', 'w': 'east', 'e': 'west'}


def k(m, i, field=None):
    return P.st('%s%d' % (m, FIELD[m] if field is None else field), i)


def base(S, cube, m, field=None):
    """Every face of a part in its material: the top a step up with a lit edge, the sides edged, the underside dark."""
    for f in S.faces(cube):
        if f.side == 'up':
            f.fill(k(m, 1, field))
            if f.H >= 3 and f.W >= 3:
                f.row(f.H - 1, k(m, 2, field))
                f.col(f.W - 1, k(m, 2, field))
                f.row(0, k(m, 0, field))
                f.col(0, k(m, 0, field))
        elif f.side == 'down':
            f.fill(k(m, -1, field))
        else:
            f.fill(k(m, 0, field))
            if f.H >= 2:
                f.row(0, k(m, 1, field))
                f.row(f.H - 1, k(m, -1, field))


def ring(S, prefix, m, rim, hole):
    """A four-part ring: its outsides in the material, its top a lit rim, every face into the hole dark."""
    for part, inner in INNER.items():
        n = '%s_%s' % (prefix, part)
        base(S, n, m)
        S.face(n, 'up').fill(rim)
        S.face(n, inner).fill(hole)
        if S.face(n, inner).H >= 2:
            S.face(n, inner).row(0, k(m, -1))


def bolt(f, c, r, m='s'):
    f.put(c, r, k(m, 2))
    f.put(c + 1, r + 1, k(m, -2))


def sonar_dome():
    S = P.Sheet(os.path.join(HERE, 'sonar_dome.bbmodel'))
    # the receiver: steel, a brass band round its top under the cup, a rivet each side, a brass grille in front
    base(S, 'receiver', 's', 3)
    for f in S.faces('receiver', ('east', 'west', 'south')):
        f.row(0, 'b3')
        if f.W >= 4:
            P.rivet(f, 1, 1, 's4', 's0')
    S.face('receiver', 'north').rows(['b4 b4 b4 b4', 'b2 r0 r0 b2', 's1 s1 s1 s1'])
    # the chest strap and its buckle
    for f in S.faces('strap'):
        f.fill('r1' if f.side != 'down' else 'r0')
        if f.side in P.SIDES and f.H >= 2:
            f.row(0, 'r2')
    P.small(S, 'buckle', 'b', 3, top='b5')
    # the cup: a dark floor, the steel ring with a brass rim
    for f in S.faces('socket_floor'):
        f.fill('s0')
    ring(S, 'socket_ring', 's', 'b4', 's0')
    # the strap over the lid, a rivet at each end of its long faces
    base(S, 'lid_strap', 's')
    for f in S.faces('lid_strap', ('up',)):
        bolt(f, 0, 0)
        f.put(f.W - 1, f.H - 1, 's0')
        f.put(f.W - 2, f.H - 2, 's4')
    # the horns
    for side in ('l', 'r'):
        P.small(S, 'foot_' + side, 's', 2, bolt=True)
        for f in S.faces('stem_' + side, P.SIDES):
            f.fill('b3')
            f.col(0, 'b4')
        S.face('stem_' + side, 'up').fill('r0')
        S.face('stem_' + side, 'down').fill('b1')
        # the throat and the bell: their outsides one brass with a lit lip (not banded), the bell's rim lit, dark inside
        for ring_name, rim in (('throat_', 'b4'), ('bell_', 'b5')):
            ring(S, ring_name + side, 'b', rim, 'r0')
            for part, inner in INNER.items():
                for f in S.faces('%s%s_%s' % (ring_name, side, part), P.SIDES):
                    if f.side != inner:
                        f.fill('b3')
                        f.row(0, 'b4')
    OUT['sonar_dome.png'] = S


def _bytes(img):
    b = io.BytesIO()
    img.save(b, format='PNG')
    return b.getvalue()


def main():
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    sonar_dome()
    check = '--check' in sys.argv
    bad = 0
    for name, S in sorted(OUT.items()):
        miss = S.missing()
        assert not miss, (name, miss)
        path = os.path.join(TEX, name)
        data = _bytes(S.img)
        if check:
            same = os.path.exists(path) and hashlib.sha256(open(path, 'rb').read()).digest() == hashlib.sha256(data).digest()
            if not same:
                print('DIFF', name)
                bad += 1
        else:
            os.makedirs(TEX, exist_ok=True)
            with open(path, 'wb') as fh:
                fh.write(data)
    if check:
        print('echolocation sheets: %d differ' % bad if bad else 'echolocation sheets: all match')
        sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
