"""The Special Cases' fittings, painted from the palette (art/palette.json). No randomness anywhere.

    python art/entity/host_fit/special/paint_special.py            # writes every sheet
    python art/entity/host_fit/special/paint_special.py --check    # repaints in memory and compares with the files

Writes, under textures/entity/host_fit/, one sheet per fitting (each model's numbers are in its *_geo.py):
- special_annexe.png, special_annexe_cave.png: the Arachnid Annexe (the cave spider's is the larger issue). A riveted brass saddle, a black gasket, steel clamps with their bolts, a
  louvred steel housing with two red working lamps where the eyes were, hemp webbing with brass buckles.
- special_mantle.png: the Marine Wing mantle seal. A black rubber cap and skirt, a brass clamp ring with its bolt
  heads, brass straps down the mantle to steel clamp blocks.
- special_hull.png: the Marine Wing hull. A riveted steel nose with a black bumper, a brass saddle and collar, steel
  lugs, a depth gauge on the left, a black rubber belly belt.
- special_harness.png: the Night Shift harness. A brass saddle, a hemp pad and belly straps, a steel ring, a brass
  nose cap; the running lights red to port, green to starboard.
- special_cradle.png: the Night Shift carrier. A steel mast with a brass collar, a riveted brass tray, a steel ring,
  a red overhang flag with a warning stripe, a hemp chest band.
- special_blast_collar.png and special_blast_collar_small.png: padded side rails, copper catches and a small green grille.
- special_heat_ring.png: the heat ring. A ceramic-tiled shield, scorched underneath; a brass ring; a finned steel
  heat sink.
- special_cage.png: the tether cage. A brass grating over the wind, brass posts and hoop, a steel line and sinker.
- special_frog_saddle.png, special_turtle_saddle.png: the saddles. Hemp, brass and steel.
- special_insulator.png: the insulator. A quilted hemp pad, a brass ring, steel corner clamps.
- special_annexe_small.png, special_frog_saddle_small.png, special_turtle_saddle_small.png:
  the first cuts brought back for a downsized head, each with its cup round the Reduced Jar's foot (a dark floor, the
  ring in the fitting's own metal or rubber with a lit top, the annexe's steel clamps bolted).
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
FIELD = {'b': 3, 's': 2, 'r': 1, 'q': 3}


def k(m, i, field=None):
    return P.st('%s%d' % (m, FIELD[m] if field is None else field), i)


def lit_sides(f, field, top, bottom):
    """A side face: its field, a lit top row and a dark bottom row (the house's way of giving a slab its edge)."""
    f.fill(field)
    if f.H >= 2:
        f.row(0, top)
        f.row(f.H - 1, bottom)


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
            lit_sides(f, k(m, 0, field), k(m, 1, field), k(m, -1, field))


def ring(S, prefix, m, field=None):
    """A four-part ring in its material."""
    for n in S.names(prefix + '_'):
        base(S, n, m, field)


def rivets_round(f, m, step=3):
    """Rivets 1 px in from the rim, every `step`, on a face of 5 px or more."""
    if f.W < 5 or f.H < 5:
        return
    for c in range(1, f.W - 2, step):
        P.rivet(f, c, 1, k(m, 2), k(m, -2))
        P.rivet(f, c, f.H - 3, k(m, 2), k(m, -2))


def stitched(S, cube, m='q'):
    """A hemp strap or pad: its field, a stitched line a texel in from each long edge."""
    for f in S.faces(cube):
        if f.side == 'down':
            f.fill(k(m, -1))
            continue
        f.fill(k(m, 0) if f.side != 'up' else k(m, 1))
        if f.side in P.SIDES and f.H >= 2:
            f.row(0, k(m, 1))
            f.row(f.H - 1, k(m, -1))
        if f.W >= 4 and f.H >= 4:
            for c in range(1, f.W - 1, 2):
                f.put(c, 1, k(m, -1))
                f.put(c, f.H - 2, k(m, -1))


QUILTS = {'hemp': ('q3', 'q1', 'q2', 'q4'), 'oxblood': ('d1', 'd0', 'd0', 'd2')}


def quilted(S, cube, kind='hemp'):
    """Quilted padding: panels 4 px wide between dark seams, a stitch every other texel down each seam, the top edge
    lit. Hemp, or the oxblood leather of the blast collar."""
    field, seam, stitch, lit = QUILTS[kind]
    for f in S.faces(cube):
        if f.side == 'down':
            f.fill(seam)
            continue
        f.fill(field)
        if f.side == 'up':
            f.by_world(lambda c, r, x, y, z: stitch if int(x + 100) % 4 == 0 or int(z + 100) % 4 == 0 else lit)
            continue
        f.by_world(lambda c, r, x, y, z: (seam if int(y * 2) % 2 == 0 else stitch) if int(x + z + 200) % 4 == 0 else None)
        if f.H >= 2:
            f.row(0, lit)
            f.row(f.H - 1, seam)


def bolt(f, c, r, m='s'):
    f.put(c, r, k(m, 2))
    f.put(c + 1, r + 1, k(m, -2))


def annexe(name='special_annexe'):
    S = P.Sheet(os.path.join(HERE, name + '.bbmodel'))
    base(S, 'saddle', 'b')
    for f in S.faces('saddle', ('up',)):
        for c, r in ((1, 1), (f.W - 3, 1), (1, f.H - 3), (f.W - 3, f.H - 3), (1, f.H // 2), (f.W - 3, f.H // 2)):
            P.rivet(f, c, r, 'b5', 'b1')
    ring(S, 'gasket', 'r')
    for n in S.names('clamp_'):
        base(S, n, 's')
        for f in S.faces(n, P.SIDES):
            if f.W >= 3 and f.H >= 3:
                bolt(f, f.W // 2 - 1, 1)
    base(S, 'housing', 's')
    for f in S.faces('housing', P.SIDES):
        # louvres: dark slots every other row
        for r in range(2, f.H - 1, 2):
            f.row(r, 's0', 1, f.W - 1)
    for f in S.faces('lamps'):
        f.fill('r1')
    S.face('lamps', 'north').rows(['r2 r2 r2 r2 r2 r2', 'R3 R2 r0 r0 R3 R2', 'R2 R1 r0 r0 R2 R1'])
    for n in ('web_w', 'web_e'):
        stitched(S, n)
    for n in ('buckle_w', 'buckle_e'):
        P.small(S, n, 'b', 3, bolt=False)
    OUT[name + '.png'] = S


def annexe_cave():
    annexe('special_annexe_cave')


def mantle():
    S = P.Sheet(os.path.join(HERE, 'special_mantle.bbmodel'))
    base(S, 'cap', 'r')
    ring(S, 'skirt', 'r')
    ring(S, 'clamp_ring', 'b')
    for n in S.names('clamp_ring_'):
        for f in S.faces(n, P.SIDES):
            if f.W >= 8 and f.H >= 2:
                for c in range(2, f.W - 2, 4):
                    f.put(c, 0, 'b5')
                    f.put(c, 1, 'b1')
    for n in S.names('strap_'):
        base(S, n, 'b')
        for f in S.faces(n, P.SIDES):
            f.col(0, 'b4')
            f.col(f.W - 1, 'b2')
    for n in ('clamp_n', 'clamp_s', 'clamp_e', 'clamp_w'):
        base(S, n, 's')
        for f in S.faces(n, P.SIDES):
            if f.W >= 3:
                bolt(f, f.W // 2 - 1, 0)
    OUT['special_mantle.png'] = S


def hull():
    S = P.Sheet(os.path.join(HERE, 'special_hull.bbmodel'))
    # the nose a lighter steel than the clamps' field, so it reads as plate and not as a dark box under water
    base(S, 'hull', 's', 3)
    for f in S.faces('hull', P.SIDES + ('up',)):
        rivets_round(f, 's', 3)
    base(S, 'bumper', 'r')
    base(S, 'saddle', 'b')
    for f in S.faces('saddle', ('up',)):
        for c, r in ((1, 1), (f.W - 3, 1), (1, f.H - 3), (f.W - 3, f.H - 3)):
            P.rivet(f, c, r, 'b5', 'b1')
    ring(S, 'collar', 'b')
    for n in S.names('lug_'):
        P.small(S, n, 's', 2, bolt=True)
    base(S, 'gauge', 'b')
    # the depth gauge's dial faces forward: enamel, a red needle
    S.face('gauge', 'north').rows(['b4 b4 b4', 'b4 e4 b2', 'b3 R1 b2'])
    for n in S.names('belt_'):
        base(S, n, 'r')
    OUT['special_hull.png'] = S


def harness():
    S = P.Sheet(os.path.join(HERE, 'special_harness.bbmodel'))
    base(S, 'saddle', 'b')
    for f in S.faces('saddle', ('up',)):
        for c, r in ((1, 1), (f.W - 3, 1), (1, f.H - 3), (f.W - 3, f.H - 3)):
            P.rivet(f, c, r, 'b5', 'b1')
    stitched(S, 'pad')
    ring(S, 'ring', 's')
    for n in S.names('strap'):
        stitched(S, n)
    base(S, 'nose_cap', 'b')
    for f in S.faces('nose_cap', ('north',)):
        P.rivet(f, 0, 0, 'b5', 'b1')
        P.rivet(f, f.W - 2, 0, 'b5', 'b1')
    # the running lights: a lens lit at its top, darker below; red to port, green to starboard
    for n, m in (('light_port', 'R'), ('light_starboard', 'G')):
        for f in S.faces(n):
            f.fill(m + '1')
            if f.side in P.SIDES:
                f.row(0, m + '3')
                f.row(1, m + '2')
            elif f.side == 'up':
                f.fill(m + '3')
    OUT['special_harness.png'] = S


def cradle():
    S = P.Sheet(os.path.join(HERE, 'special_cradle.bbmodel'))
    base(S, 'mast', 's')
    P.small(S, 'collar', 'b', 3)
    base(S, 'tray', 'b')
    for f in S.faces('tray', ('up',)):
        for c, r in ((1, 1), (f.W - 3, 1), (1, f.H - 3), (f.W - 3, f.H - 3)):
            P.rivet(f, c, r, 'b5', 'b1')
    ring(S, 'ring', 's')
    base(S, 'flag_rod', 's', 3)
    # the overhang flag: the company's red, a yellow-and-black stripe down its fly end
    for f in S.faces('flag'):
        f.fill('R2')
        if f.side in ('east', 'west'):
            f.row(0, 'R3')
            f.row(f.H - 1, 'R1')
            f.by_world(lambda c, r, x, y, z: ('w2' if int(y + z + 100) % 2 else 'r1') if z >= 12 else None)
    P.small(S, 'chest_band', 'q', 2)
    OUT['special_cradle.png'] = S


def blast_collar(name='special_blast_collar'):
    """A compact padded rest. The little grille on the chest borrows the creeper's face."""
    S = P.Sheet(os.path.join(HERE, name + '.bbmodel'))
    base(S, 'plate', 's')
    for f in S.faces('neck_band'):
        f.fill('r1')
        if f.side in P.SIDES:
            f.row(0, 's2')
            f.row(3, 'r0')
            for c in range(1, f.W, 2):
                f.put(c, 2, 's3')
    for f in S.faces('spine'):
        f.fill('s1')
        if f.side == 'south':
            f.row(2, 'c5')
            f.row(3, 'b2')
    for f in S.faces('buckle'):
        f.fill('s1')
    S.face('buckle', 'north').rows([
        's4 s3 s3 s3 s4', 'r1 z3 s1 z3 r1', 's2 s1 r0 s1 s2',
        's1 r0 r0 r0 s1', 's0 r0 s1 r0 s0'])
    for n in S.names('pad_'):
        for f in S.faces(n):
            f.fill('m0')
            if f.side in P.SIDES:
                f.row(0, 'm1')
                if f.W >= 4:
                    f.row(0, 'm2', 2, f.W - 2)
    for n in S.names('clamp_'):
        for f in S.faces(n):
            f.fill('c3')
            if f.side in P.SIDES:
                f.row(0, 'c7')
                f.row(2, 'c0')
                if f.W == 2:
                    f.put(0, 1, 'b4')
    for n in S.names('rivet_'):
        base(S, n, 's')
        for f in S.faces(n, ('west', 'east')):
            f.rows(['c4 c7 c3', 'c2 b4 c4', 'c0 c2 c0'])
    OUT[name + '.png'] = S


def heat_ring():
    S = P.Sheet(os.path.join(HERE, 'special_heat_ring.bbmodel'))
    for f in S.faces('shield'):
        if f.side == 'up':
            # ceramic tiles, 3 px with a grout line, the jar's foot over the middle
            f.by_world(lambda c, r, x, y, z: 'e1' if int(x + 100) % 4 == 0 or int(z + 100) % 4 == 0 else
                       ('e4' if (int(x + 100) // 4 + int(z + 100) // 4) % 2 else 'e3'))
        elif f.side == 'down':
            # the face toward the fire: the tiles scorched, soot toward the middle
            f.by_world(lambda c, r, x, y, z: 's0' if max(abs(x), abs(z)) < 4 else
                       ('e0' if int(x + 100) % 4 == 0 or int(z + 100) % 4 == 0 else 's1'))
        else:
            f.fill('e2')
            f.put(0, 0, 'e1')
    # steel, not brass: the blaze is all yellow and orange, and the ring has to read as metal put there
    ring(S, 'ring', 's', 3)
    for n in ('sink_a', 'sink_b'):
        base(S, n, 's')
        for f in S.faces(n, P.SIDES):
            # fins: dark grooves every other column
            for c in range(1, f.W - 1, 2):
                f.col(c, 's0', 0, f.H)
        for f in S.faces(n, ('down',)):
            f.fill('s0')
    OUT['special_heat_ring.png'] = S


def cage():
    S = P.Sheet(os.path.join(HERE, 'special_cage.bbmodel'))
    # aged brass, a step darker than the other fittings' brass, so the cage reads against the pale wind
    base(S, 'grating', 'b', 2)
    for f in S.faces('grating', ('up', 'down')):
        # the grating: brass bars with the wind seen through dark holes between them
        f.by_world(lambda c, r, x, y, z: 'r0' if (int(x + 100) % 3 == 1 and int(z + 100) % 3 == 1 and max(abs(x), abs(z)) < 8)
                   else None)
    for n in S.names('post_') + S.names('bar_'):
        P.small(S, n, 'b', 2)
        for f in S.faces(n, P.SIDES):
            f.row(0, 'b3')
    ring(S, 'hoop', 'b', 2)
    P.small(S, 'tether', 's', 2)
    base(S, 'sinker', 's')
    OUT['special_cage.png'] = S


def frog_saddle():
    S = P.Sheet(os.path.join(HERE, 'special_frog_saddle.bbmodel'))
    base(S, 'tray', 'b')
    for f in S.faces('tray', ('up',)):
        for c, r in ((1, 1), (f.W - 3, 1), (1, f.H - 3), (f.W - 3, f.H - 3), (f.W // 2 - 1, 1), (f.W // 2 - 1, f.H - 3)):
            P.rivet(f, c, r, 'b5', 'b1')
    stitched(S, 'pad')
    # a steel ring and stiffeners under the overhang
    ring(S, 'ring', 's')
    for n in S.names('stiff_'):
        base(S, n, 's', 1)
    for n in S.names('girth'):
        P.small(S, n, 'q', 3)
    OUT['special_frog_saddle.png'] = S


def turtle_saddle():
    S = P.Sheet(os.path.join(HERE, 'special_turtle_saddle.bbmodel'))
    base(S, 'plate', 'b')
    for f in S.faces('plate', ('up',)):
        for c, r in ((1, 1), (f.W - 3, 1), (1, f.H - 3), (f.W - 3, f.H - 3)):
            P.rivet(f, c, r, 'b5', 'b1')
    ring(S, 'ring', 's')
    for n in S.names('belt') + S.names('drop'):
        stitched(S, n)
    OUT['special_turtle_saddle.png'] = S


def insulator():
    S = P.Sheet(os.path.join(HERE, 'special_insulator.bbmodel'))
    quilted(S, 'pad')
    ring(S, 'ring', 'b')
    for n in S.names('clamp_'):
        base(S, n, 's')
        for f in S.faces(n, P.SIDES):
            if f.H >= 4:
                f.put(0, 1, 's4')
                f.put(1, 2, 's0')
    OUT['special_insulator.png'] = S


def small_socket(S, bone, m, field=None):
    """A downsized head's cup (special_kit.small_socket): a dark floor, the ring in its material, the clamps bolted."""
    for f in S.faces(bone + '_floor'):
        f.fill(k(m, -1, field))
    ring(S, bone + '_ring', m, field)
    for n in S.names(bone + '_clamp_'):
        base(S, n, 's')
        for f in S.faces(n, P.SIDES):
            if f.H >= 4:
                f.put(0, 1, 's4')
                f.put(f.W - 1, f.H - 2, 's0')


def annexe_small():
    S = P.Sheet(os.path.join(HERE, 'special_annexe_small.bbmodel'))
    base(S, 'saddle', 'b')
    for f in S.faces('saddle', ('up',)):
        for c, r in ((1, 1), (f.W - 3, 1), (1, f.H - 3), (f.W - 3, f.H - 3)):
            P.rivet(f, c, r, 'b5', 'b1')
    small_socket(S, 'socket', 'r')
    base(S, 'housing', 's')
    for f in S.faces('housing', P.SIDES):
        for r in range(2, f.H - 1, 2):
            f.row(r, 's0', 1, f.W - 1)
    for f in S.faces('lamps'):
        f.fill('r1')
    S.face('lamps', 'north').rows(['r2 r2 r2 r2 r2 r2', 'R3 R2 r0 r0 R3 R2', 'R2 R1 r0 r0 R2 R1'])
    for n in ('web_w', 'web_e'):
        stitched(S, n)
    for n in ('buckle_w', 'buckle_e'):
        P.small(S, n, 'b', 3, bolt=False)
    OUT['special_annexe_small.png'] = S


def frog_saddle_small():
    S = P.Sheet(os.path.join(HERE, 'special_frog_saddle_small.bbmodel'))
    stitched(S, 'pad')
    small_socket(S, 'socket', 'b')
    for n in S.names('girth'):
        P.small(S, n, 'q', 3)
    OUT['special_frog_saddle_small.png'] = S


def turtle_saddle_small():
    S = P.Sheet(os.path.join(HERE, 'special_turtle_saddle_small.bbmodel'))
    base(S, 'plate', 'b')
    for f in S.faces('plate', ('up',)):
        for c, r in ((1, 1), (f.W - 3, 1), (1, f.H - 3), (f.W - 3, f.H - 3)):
            P.rivet(f, c, r, 'b5', 'b1')
    small_socket(S, 'socket', 's')
    for n in S.names('belt') + S.names('drop'):
        stitched(S, n)
    OUT['special_turtle_saddle_small.png'] = S


def _bytes(img):
    b = io.BytesIO()
    img.save(b, format='PNG')
    return b.getvalue()


def main():
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    for paint in (annexe, annexe_cave, mantle, hull, harness, cradle, blast_collar, heat_ring, cage, frog_saddle, turtle_saddle,
                  insulator, annexe_small, frog_saddle_small, turtle_saddle_small):
        paint()
    blast_collar('special_blast_collar_small')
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
        print('special sheets: %d differ' % bad if bad else 'special sheets: all match')
        sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
