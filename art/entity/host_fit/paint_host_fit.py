"""The host fittings, painted from the palette (art/palette.json). No randomness anywhere.

    python art/entity/host_fit/paint_host_fit.py            # writes every sheet
    python art/entity/host_fit/paint_host_fit.py --check    # repaints in memory and compares with the files

Writes, under textures/entity/host_fit/:
- nautilus_mount.png: the Shell Mount (nautilus_mount_geo.py). A brass saddle with a riveted rim; a black rubber
  gasket ring with a brass lip; brass straps down the coil to steel clamps with a bolt; a black siphon hose with
  steel and brass cuffs; and the Jet Bellows, a brass flange with rivets round a dark seam, dark rubber folds lit on
  their top edges, a brass nozzle ring and a steel nozzle with its black jet hole.
- nautilus_mouth.png: the Mouth Mount (nautilus_mouth_geo.py). A riveted brass frame round the opening, a brass belt
  round the coil with steel clamps, a brass sled with riveted rails, two brass hoops and a ribbed black rubber boot.
- reducer_bushing.png: the Reducer Bushing (reducer_bushing_geo.py), for a downsized head on a body fitted for a
  full-size one. Two brass steps round the jar's foot, light brass tops and sides (the higher step lighter),
  dark inside the bore (the gap round the jar); under them a blued steel flange whose top shows only as a black line
  between the ring and the lower step; four blued steel cap screws with bright heads.
At our normal density: one texel to a pixel of the model.
"""
import hashlib
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import boxuv_paint as P  # noqa: E402

TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'headinajar', 'textures', 'entity', 'host_fit')
OUT = {}


def lit_sides(f, field, top, bottom):
    """A side face: its field, a lit top row and a dark bottom row (the house's way of giving a slab its edge)."""
    f.fill(field)
    if f.H >= 2:
        f.row(0, top)
        f.row(f.H - 1, bottom)


def nautilus_mount():
    S = P.Sheet(os.path.join(HERE, 'nautilus_mount.bbmodel'))
    # the saddle: brass, a lit rim on top with a rivet at each corner and two down each long edge, dark underneath
    for f in S.faces('saddle'):
        if f.side == 'up':
            f.fill('b3')
            f.row(0, 'b4')
            f.col(0, 'b4')
            f.row(f.H - 1, 'b2')
            f.col(f.W - 1, 'b2')
            for c, r in ((1, 1), (f.W - 2, 1), (1, f.H - 2), (f.W - 2, f.H - 2), (1, f.H // 3), (f.W - 2, f.H // 3),
                         (1, 2 * f.H // 3), (f.W - 2, 2 * f.H // 3)):
                P.rivet(f, c, r, 'b5', 'b1')
        elif f.side == 'down':
            f.fill('b1')
        else:
            f.fill('b2')
            f.by_world(lambda c, r, x, y, z: 'b3' if (int(x + z) % 4) == 0 else 'b2')
    # the gasket ring: black rubber, a brass lip round its top outer edge
    for n in S.names('gasket_'):
        for f in S.faces(n):
            if f.side == 'up':
                f.by_world(lambda c, r, x, y, z: 'b4' if max(abs(x), abs(z)) > 7.5 else 'r2')
            elif f.side == 'down':
                f.fill('r0')
            else:
                lit_sides(f, 'r1', 'b3', 'r0')
    # the straps: brass, a dark stitched line down the middle, lit edge toward the light
    for n in S.names('strap_'):
        for f in S.faces(n):
            f.fill('b3')
            if f.side in P.SIDES and f.H > 2:
                f.col(0, 'b4')
                f.col(f.W - 1, 'b2')
                for r in range(1, f.H - 1, 2):
                    f.put(f.W // 2, r, 'b2')
    # the clamps: steel blocks, a bolt head on the outer face
    for n in S.names('clamp_'):
        for f in S.faces(n):
            lit_sides(f, 's2', 's4', 's0')
            if f.side in P.SIDES and f.W >= 3:
                f.col(0, 's3')
                f.col(f.W - 1, 's1')
            if f.side in ('east', 'west') and f.W >= 3:
                P.rivet(f, f.W // 2 - 1, 0, 's5', 's1')
                P.rivet(f, f.W // 2 + 1, 0, 's5', 's1')
            if f.side == 'up':
                f.fill('s4')
                f.row(0, 's5')
    # the siphon hose: black rubber with a lit ridge, the cuffs steel (rim, clip) and brass (at the ring)
    for n in ('hose_ledge', 'hose_back'):
        for f in S.faces(n):
            f.fill('r1')
            if f.side in P.SIDES or f.side == 'up':
                f.col(0, 'r2')
    for n in ('hose_rim_cuff', 'hose_clip'):
        for f in S.faces(n):
            lit_sides(f, 's2', 's3', 's1')
            if f.side == 'up':
                f.fill('s3')
    for f in S.faces('hose_ring_cuff'):
        lit_sides(f, 'b3', 'b4', 'b1')
        if f.side == 'up':
            f.fill('b4')
            f.put(1, 0, 'b5')
    # the bellows: a brass flange (rivets round the face, a dark seam where it meets the folds), rubber folds lit on top,
    # a brass nozzle ring, a steel nozzle plate with its black jet hole
    for f in S.faces('flange'):
        # brass, the house's slab edges; a rivet row along each long side face; the back face a brass rim with rivets
        # round a dark gasket line where the folds go in
        lit_sides(f, 'b3', 'b4', 'b1')
        if f.side in ('east', 'west'):
            for c in range(1, f.W - 1, 2):
                P.rivet(f, c, 2, 'b5', 'b1')
            f.row(f.H - 2, 'b2')
        elif f.side == 'up':
            f.fill('b4')
            f.row(f.H - 1, 'b3')
        elif f.side == 'down':
            f.fill('b1')
        if f.side == 'south':
            f.fill('b3')
            f.row(0, 'b4')
            f.col(0, 'b4')
            f.row(f.H - 1, 'b1')
            f.col(f.W - 1, 'b2')
            for c, r in ((1, 1), (f.W - 3, 1), (1, f.H - 3), (f.W - 3, f.H - 3)):
                P.rivet(f, c, r, 'b5', 'b1')
            for c in range(1, f.W - 1):
                for r in range(1, f.H - 1):
                    if c in (1, f.W - 2) or r in (1, f.H - 2):
                        continue
                    if c in (2, f.W - 3) or r in (2, f.H - 3):
                        f.put(c, r, 'r0')
    for n in ('fold_a', 'fold_c'):
        # the ridges: rubber lit along the crest (the top and the outer edges), darker toward the valleys
        for f in S.faces(n):
            f.fill('r2')
            if f.side in P.SIDES:
                f.row(0, 'r3')
                f.row(f.H - 1, 'r1')
                if f.side in ('north', 'south'):
                    f.col(0, 'r3')
                    f.col(f.W - 1, 'r1')
            elif f.side == 'up':
                f.fill('r3')
            elif f.side == 'down':
                f.fill('r1')
    for n in ('fold_b', 'fold_d'):
        # the valleys: the darkest rubber, a little lift on top
        for f in S.faces(n):
            f.fill('r0')
            if f.side == 'up':
                f.fill('r1')
    for f in S.faces('nozzle_ring'):
        lit_sides(f, 'b3', 'b4', 'b1')
        if f.side == 'up':
            f.fill('b4')
        elif f.side == 'south':
            f.fill('b2')
            f.row(0, 'b4')
            f.col(0, 'b4')
            f.row(f.H - 1, 'b1')
            f.col(f.W - 1, 'b1')
    for f in S.faces('nozzle'):
        lit_sides(f, 's3', 's4', 's1')
        if f.side == 'up':
            f.fill('s4')
        elif f.side == 'south':
            # the jet: a steel lip round a black bore
            f.rows(['s4 s4 s4 s3', 's4 r0 r0 s1', 's4 r0 r0 s1', 's3 s1 s1 s1'])
    miss = S.missing()
    assert not miss, miss
    OUT['nautilus_mount.png'] = S.img


def nautilus_mouth():
    S = P.Sheet(os.path.join(HERE, 'nautilus_mouth.bbmodel'))
    # the frame: brass, lit top edges, a rivet down each post's outer face and along the lintel
    for f in S.faces('lintel'):
        lit_sides(f, 'b3', 'b4', 'b1')
        if f.side == 'up':
            f.fill('b4')
            for c in range(1, f.W - 1, 3):
                P.rivet(f, c, 0, 'b5', 'b2')
    for n in ('post_w', 'post_e'):
        for f in S.faces(n):
            f.fill('b3')
            if f.side in P.SIDES:
                f.col(0, 'b4')
                f.col(f.W - 1, 'b1')
                f.row(f.H - 1, 'b1')
            if f.side in ('east', 'west'):
                for r in range(1, f.H - 1, 3):
                    P.rivet(f, f.W // 2, r, 'b5', 'b1')
            elif f.side == 'up':
                f.fill('b4')
            elif f.side == 'down':
                f.fill('b1')
    # the belt: brass, lit top row, a stitch line along its middle; the clamps steel with two bolts
    for n in ('belt_w', 'belt_e', 'belt_front'):
        for f in S.faces(n):
            lit_sides(f, 'b3', 'b4', 'b1')
            if f.side in P.SIDES and f.W > 2:
                for c in range(1, f.W - 1, 2):
                    f.put(c, f.H // 2, 'b2')
            elif f.side == 'up':
                f.fill('b4')
    for n in ('clamp_w', 'clamp_e'):
        for f in S.faces(n):
            lit_sides(f, 's2', 's4', 's0')
            if f.side in P.SIDES and f.W >= 2:
                f.col(0, 's3')
                f.col(f.W - 1, 's1')
            if f.side in ('east', 'west'):
                P.rivet(f, 0, 1, 's5', 's1')
                P.rivet(f, f.W - 1, f.H - 2, 's5', 's1')
            elif f.side == 'up':
                f.fill('s4')
    # the sled: brass, a lit rim round its top and two rivets at its outer end; its side faces dark under the rails
    for f in S.faces('tray'):
        if f.side == 'up':
            f.fill('b3')
            f.row(0, 'b2')
            f.col(0, 'b4')
            f.col(f.W - 1, 'b2')
            f.row(f.H - 1, 'b4')
            for c, r in ((2, f.H - 2), (f.W - 3, f.H - 2)):
                P.rivet(f, c, r, 'b5', 'b1')
        elif f.side == 'down':
            f.fill('b1')
        else:
            f.fill('b1')
            if f.side == 'south':
                f.fill('b2')
    # the rails: brass, lit on top, a rivet every four pixels down their outer faces
    for n in ('rail_w', 'rail_e'):
        for f in S.faces(n):
            lit_sides(f, 'b3', 'b5', 'b2')
            if f.side in ('east', 'west'):
                for c in range(1, f.W - 1, 4):
                    P.rivet(f, c, 1, 'b5', 'b1')
            elif f.side == 'up':
                f.fill('b4')
    # the hoops: brass straps, lit edge toward the light, a dark stitch down the middle, a bolt where they meet the sled
    for n in S.names('hoop_'):
        for f in S.faces(n):
            f.fill('b3')
            if f.side in P.SIDES:
                if f.W >= f.H:
                    f.row(0, 'b4')
                    f.row(f.H - 1, 'b1')
                else:
                    f.col(0, 'b4')
                    f.col(f.W - 1, 'b1')
                    if f.side in ('east', 'west'):
                        f.put(f.W // 2, f.H - 2, 'b5')
            elif f.side == 'up':
                f.fill('b4')
            elif f.side == 'down':
                f.fill('b1')
    # the boot: black rubber, ribbed across (a lit rib every other row) so it reads as a seal
    for f in S.faces('boot'):
        f.fill('r1')
        if f.side in P.SIDES:
            for r in range(0, f.H, 2):
                f.row(r, 'r2')
        elif f.side == 'up':
            f.fill('r3')
        elif f.side == 'down':
            f.fill('r0')
    miss = S.missing()
    assert not miss, miss
    OUT['nautilus_mouth.png'] = S.img


def small_cup(S, ring_m):
    """A downsized head's cup round the Reduced Jar's foot: a dark floor; the ring in rubber (a brass lip round its top
    outer edge, as the Crown Cradle's gasket) or brass (a lit top, rivets on its sides)."""
    for f in S.faces('socket_floor'):
        f.fill('r0' if ring_m == 'r' else 'b1')
    for n in S.names('socket_ring_'):
        for f in S.faces(n):
            if ring_m == 'r':
                if f.side == 'up':
                    f.by_world(lambda c, r, x, y, z: 'b4' if max(abs(x), abs(z)) > 5 else 'r2')
                elif f.side == 'down':
                    f.fill('r0')
                else:
                    lit_sides(f, 'r1', 'b3', 'r0')
            else:
                if f.side == 'up':
                    f.fill('b4')
                elif f.side == 'down':
                    f.fill('b1')
                else:
                    lit_sides(f, 'b3', 'b5', 'b1')
                    if f.W >= 9 and f.H >= 3:
                        P.rivet(f, f.W // 2 - 1, 1, 'b5', 'b1')


def nautilus_mount_small():
    """The Crown Cradle cut down for a downsized head: the full mount's saddle, straps, clamps and hose, and a rubber cup."""
    S = P.Sheet(os.path.join(HERE, 'nautilus_mount_small.bbmodel'))
    for f in S.faces('saddle'):
        if f.side == 'up':
            f.fill('b3')
            f.row(0, 'b4')
            f.col(0, 'b4')
            f.row(f.H - 1, 'b2')
            f.col(f.W - 1, 'b2')
            for c, r in ((1, 1), (f.W - 2, 1), (1, f.H - 2), (f.W - 2, f.H - 2)):
                P.rivet(f, c, r, 'b5', 'b1')
        elif f.side == 'down':
            f.fill('b1')
        else:
            f.fill('b2')
            f.row(0, 'b4')
    for n in S.names('strap_'):
        for f in S.faces(n):
            f.fill('b3')
            if f.side in P.SIDES and f.H > 2:
                f.col(0, 'b4')
                f.col(f.W - 1, 'b2')
                for r in range(1, f.H - 1, 2):
                    f.put(f.W // 2, r, 'b2')
    for n in S.names('clamp_'):
        for f in S.faces(n):
            lit_sides(f, 's2', 's4', 's0')
            if f.side in P.SIDES and f.W >= 3:
                f.col(0, 's3')
                f.col(f.W - 1, 's1')
            if f.side in ('east', 'west') and f.W >= 3:
                P.rivet(f, f.W // 2 - 1, 0, 's5', 's1')
                P.rivet(f, f.W // 2 + 1, 0, 's5', 's1')
            if f.side == 'up':
                f.fill('s4')
                f.row(0, 's5')
    for n in ('hose_ledge', 'hose_back'):
        for f in S.faces(n):
            f.fill('r1')
            if f.side in P.SIDES or f.side == 'up':
                f.col(0, 'r2')
    for n in ('hose_rim_cuff', 'hose_clip'):
        for f in S.faces(n):
            lit_sides(f, 's2', 's3', 's1')
            if f.side == 'up':
                f.fill('s3')
    for f in S.faces('hose_cuff'):
        lit_sides(f, 'b3', 'b4', 'b1')
        if f.side == 'up':
            f.fill('b4')
            f.put(1, 0, 'b5')
    small_cup(S, 'r')
    miss = S.missing()
    assert not miss, miss
    OUT['nautilus_mount_small.png'] = S.img


def nautilus_mouth_small():
    """The first cut's Mouth Mount for a downsized head: a brass frame and belt, steel clamps, a brass tray, a ribbed
    rubber bulkhead in the opening and rubber cheeks, and a brass cup."""
    S = P.Sheet(os.path.join(HERE, 'nautilus_mouth_small.bbmodel'))
    for f in S.faces('lintel'):
        lit_sides(f, 'b3', 'b4', 'b1')
        if f.side == 'up':
            f.fill('b4')
            for c in range(1, f.W - 1, 3):
                P.rivet(f, c, 0, 'b5', 'b2')
    for n in ('post_w', 'post_e'):
        for f in S.faces(n):
            f.fill('b3')
            if f.side in P.SIDES:
                f.col(0, 'b4')
                f.col(f.W - 1, 'b1')
                f.row(f.H - 1, 'b1')
            if f.side in ('east', 'west'):
                for r in range(1, f.H - 1, 3):
                    P.rivet(f, f.W // 2, r, 'b5', 'b1')
            elif f.side == 'up':
                f.fill('b4')
            elif f.side == 'down':
                f.fill('b1')
    for n in ('belt_w', 'belt_e', 'belt_front'):
        for f in S.faces(n):
            lit_sides(f, 'b3', 'b4', 'b1')
            if f.side in P.SIDES and f.W > 2:
                for c in range(1, f.W - 1, 2):
                    f.put(c, f.H // 2, 'b2')
            elif f.side == 'up':
                f.fill('b4')
    for n in ('clamp_w', 'clamp_e'):
        for f in S.faces(n):
            lit_sides(f, 's2', 's4', 's0')
            if f.side in P.SIDES and f.W >= 2:
                f.col(0, 's3')
                f.col(f.W - 1, 's1')
            if f.side in ('east', 'west'):
                P.rivet(f, 0, 1, 's5', 's1')
                P.rivet(f, f.W - 1, f.H - 2, 's5', 's1')
            elif f.side == 'up':
                f.fill('s4')
    for f in S.faces('tray'):
        if f.side == 'up':
            f.fill('b3')
            f.col(0, 'b4')
            f.col(f.W - 1, 'b2')
            f.row(f.H - 1, 'b4')
        elif f.side == 'down':
            f.fill('b1')
        else:
            f.fill('b2')
    for f in S.faces('bulkhead'):
        # ribbed rubber across, so it reads as a seal in the opening
        f.fill('r1')
        if f.side in P.SIDES:
            for r in range(0, f.H, 2):
                f.row(r, 'r2')
        elif f.side == 'up':
            f.fill('r3')
        elif f.side == 'down':
            f.fill('r0')
    for n in ('cheek_w', 'cheek_e'):
        for f in S.faces(n):
            f.fill('r1')
            if f.side in P.SIDES:
                for c in range(0, f.W, 2):
                    f.col(c, 'r2')
                f.row(f.H - 1, 'r0')
            elif f.side == 'up':
                f.fill('r3')
            elif f.side == 'down':
                f.fill('r0')
    small_cup(S, 'b')
    miss = S.missing()
    assert not miss, miss
    OUT['nautilus_mouth_small.png'] = S.img


def reducer_bushing():
    S = P.Sheet(os.path.join(HERE, 'reducer_bushing.bbmodel'))
    bore = 4.5

    def inner(f):
        """A face of the bore (toward the jar), by its plane."""
        x, y, z = f.world(0, 0)
        return ((f.side in ('north', 'south') and abs(abs(z) - bore) < 1e-6)
                or (f.side in ('east', 'west') and abs(abs(x) - bore) < 1e-6))

    # the flange: blued steel in the socket, its top (seen only between the ring and the step) black
    for n in S.names('flange_'):
        for f in S.faces(n):
            if f.side in ('up', 'down') or inner(f):
                f.fill('s0')
            else:
                f.fill('s1')
    # the two brass steps: lit tops (the boss's, higher, a step lighter than the lower step's), dark in the bore; their
    # sides light brass too, the boss's a step lighter than the step's, so seen level (where the game shades the sides)
    # they stay two brass bands over the dark flange and never merge into one brown slab
    for prefix, top, side in (('step_', 'b4', 'b3'), ('boss_', 'b5', 'b4')):
        for n in S.names(prefix):
            for f in S.faces(n):
                if f.side == 'up':
                    f.fill(top)
                elif f.side == 'down' or inner(f):
                    f.fill('b0')
                else:
                    f.fill(side)
    # the cap screws: blued steel, bright heads
    for n in S.names('bolt_'):
        for f in S.faces(n):
            f.fill('s5' if f.side == 'up' else 's2')
    miss = S.missing()
    assert not miss, miss
    OUT['reducer_bushing.png'] = S.img


def _bytes(img):
    b = io.BytesIO()
    img.save(b, format='PNG')
    return b.getvalue()


def main():
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    nautilus_mount()
    nautilus_mouth()
    nautilus_mount_small()
    nautilus_mouth_small()
    reducer_bushing()
    check = '--check' in sys.argv
    bad = 0
    for name, img in sorted(OUT.items()):
        path = os.path.join(TEX, name)
        if check:
            same = os.path.exists(path) and hashlib.sha256(open(path, 'rb').read()).digest() == hashlib.sha256(_bytes(img)).digest()
            if not same:
                print('DIFF', name)
                bad += 1
        else:
            os.makedirs(TEX, exist_ok=True)
            with open(path, 'wb') as fh:
                fh.write(_bytes(img))
    if check:
        print('host fit sheets: %d differ' % bad if bad else 'host fit sheets: all match')
        sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
