"""The Stables & Pens fittings, painted from the palette (art/palette.json). No randomness anywhere.

    python art/entity/host_fit/stables/paint_stables.py            # writes every sheet
    python art/entity/host_fit/stables/paint_stables.py --check    # repaints in memory and compares with the files

Writes, under textures/entity/host_fit/ (one texel to a pixel of the model):
- stables_yoke.png: the Equine Depot yoke. A leather cap (the palette's manila browns) with a lit crown edge, a brass
  band with rivets round its foot and stitching down its corners; leather straps with a stitched middle and a steel
  buckle; a brass socket plate with a lit, riveted rim and a brass riser with a dark seam under the plate.
- stables_yoke_pack.png: the same yoke for the pack animals (donkey, mule): hemp webbing for the leather, steel for
  the brass.
- stables_cuff.png: the Caravan Department cuffs. The llama's is woven hemp in caravan stripes (red and blue bands,
  each a lit and a dark row, the weave a checker of half steps), the camel's a sand canvas with fewer, wider bands;
  their woven bands are red with a hemp zigzag; the collars brass.
- stables_cuff_husk.png: the camel husk's, in tarred grey wrapping (iron greys) with black bands and a steel collar.
- stables_bracket.png: the Dairy & Pork bracket. A riveted brass shelf and bib (the bib with a dark recessed border
  and a rivet in each corner), steel gussets with a lit edge, a leather girth with stitching and a steel buckle.
- stables_harness_small.png: the Small Animals' small harness for a downsized head: a brass cup round the Reduced
  Jar's foot (a lit rim with a dark inner edge, a dark band at its foot, a rivet each side), a brass crossbar with lit
  edges and its ends' bolts, a stitched leather pad, leather girth (with a steel buckle) and breast straps.
- stables_harness.png: the Small Animals carrying yoke. A brass socket, a steel post and cross-arm with lit edges and
  bolts, brass horns and trestle legs, a stitched leather pad, leather girth (with a steel buckle) and breast straps.
"""
import hashlib
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
import saddlery  # noqa: E402
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..', '..'))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import boxuv_paint as P  # noqa: E402

TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'headinajar', 'textures', 'entity', 'host_fit')
OUT = {}


def lit_sides(f, field, top, bottom):
    """A side face: its field, a lit top row and a dark bottom row (the house's way of giving a slab its edge)."""
    f.fill(field)
    if f.H >= 2:
        f.row(0, top)
        f.row(f.H - 1, bottom)


def brass_plate(S, name, rivets=True):
    """A brass plate: a lit rim on top with a rivet in each corner, lit-edged sides, a dark underside."""
    for f in S.faces(name):
        if f.side == 'up':
            f.fill('b3')
            f.row(0, 'b4')
            f.col(0, 'b4')
            f.row(f.H - 1, 'b2')
            f.col(f.W - 1, 'b2')
            if rivets and f.W >= 6 and f.H >= 6:
                for c, r in ((1, 1), (f.W - 3, 1), (1, f.H - 3), (f.W - 3, f.H - 3)):
                    P.rivet(f, c, r, 'b5', 'b1')
        elif f.side == 'down':
            f.fill('b1')
        else:
            f.fill('b3' if f.H < 2 else 'b2')
            if f.H >= 2:
                f.row(0, 'b4')
                f.row(f.H - 1, 'b1')


def leather(f, field='m1', lit='m2', dark='m0'):
    """Leather: a field, a lit top edge, a dark bottom edge, stitching (dark dots) one texel in from the side edges."""
    f.fill(field)
    if f.H >= 3:
        f.row(0, lit)
        f.row(f.H - 1, dark)
    if f.W >= 4:
        for r in range(1, f.H - 1, 2):
            f.put(1, r, dark)
            f.put(f.W - 2, r, dark)


def yoke():
    S = P.Sheet(os.path.join(HERE, 'stables_yoke.bbmodel'))
    for f in S.faces('cap'):
        if f.side == 'up':
            f.fill('m2')
            f.row(0, 'm3')
            f.col(0, 'm3')
            f.row(f.H - 1, 'm1')
            f.col(f.W - 1, 'm1')
        elif f.side == 'down':
            f.fill('m0')
        else:
            leather(f)
            # the brass band round the cap's foot, a rivet in it every third texel
            f.row(f.H - 2, 'b3')
            f.row(f.H - 1, 'b1')
            for c in range(1, f.W - 1, 3):
                f.put(c, f.H - 2, 'b5')
    for n in ('strap_l', 'strap_r'):
        for f in S.faces(n):
            f.fill('m1')
            if f.side in P.SIDES:
                f.col(0, 'm2')
                f.col(f.W - 1, 'm0')
                for r in range(0, f.H - 2, 2):
                    f.put(f.W // 2, r, 'm0')
                # the buckle: a steel frame round the strap's last two texels
                f.row(f.H - 2, 's4')
                f.row(f.H - 1, 's1')
            elif f.side == 'down':
                f.fill('s1')
    brass_plate(S, 'plate')
    for f in S.faces('riser'):
        if f.side in P.SIDES:
            f.fill('b2')
            f.row(0, 'b0')          # the seam under the plate
            f.row(1, 'b3')
            f.col(0, 'b3')
            f.col(f.W - 1, 'b1')
            if f.W >= 5:
                P.rivet(f, 1, 2, 'b5', 'b1')
                P.rivet(f, f.W - 3, 2, 'b5', 'b1')
        else:
            f.fill('b1')
    saddlery.finish(P, S)
    miss = S.missing()
    assert not miss, miss
    OUT['stables_yoke.png'] = S.img


def swap(img, ramps):
    """A copy of a sheet with every colour of one ramp moved to another's same step ({'m': 'q', 'b': 's'})."""
    pairs = {}
    for a, b in ramps.items():
        i = 0
        while '%s%d' % (a, i) in P.COL:
            src = P.rgba('%s%d' % (a, i))
            j = i
            while '%s%d' % (b, j) not in P.COL:
                j -= 1
            pairs[src[:3]] = P.rgba('%s%d' % (b, j))[:3]
            if '%s%dh' % (a, i) in P.COL:
                k = i if '%s%dh' % (b, i) in P.COL else j
                pairs[P.rgba('%s%dh' % (a, i))[:3]] = P.rgba(('%s%dh' if '%s%dh' % (b, k) in P.COL else '%s%d') % (b, k))[:3]
            i += 1
    out = img.copy()
    px = out.load()
    for y in range(out.size[1]):
        for x in range(out.size[0]):
            r, g, b_, a = px[x, y]
            if a and (r, g, b_) in pairs:
                px[x, y] = pairs[(r, g, b_)] + (a,)
    return out


def weave(f, stripes, field, period):
    """A woven field: rows by height in the world (so stripes run round the cuff and line up across faces), each row a
    checker of the stripe's colour and its half step (the weave), stripes every `period` px."""
    def key(c, r, x, y, z):
        k = stripes.get(int(y // 1) % period, field)
        if (int(x + z + y) % 2) == 0 and k + 'h' in P.COL:
            return k + 'h'
        return k
    f.by_world(key)


def band(f, field, zig, dark):
    """A woven band: its field, a zigzag of another yarn along it, a dark edge row top and bottom."""
    f.fill(field)
    if f.side in P.SIDES and f.H >= 2:
        for c in range(f.W):
            f.put(c, (c // 1) % 2 if f.H > 2 else 0, zig)
        f.row(f.H - 1, dark)
    elif f.side == 'up':
        f.row(0, zig)


def cuff():
    S = P.Sheet(os.path.join(HERE, 'stables_cuff.bbmodel'))
    # the llama: caravan stripes, a red and a blue band each 2 rows, every 7 px
    for f in S.faces('llama_cuff'):
        if f.side in P.SIDES:
            weave(f, {0: 'd1', 1: 'd2', 3: 'k1', 4: 'k2'}, 'q3', 7)
        else:
            f.fill('q2')
    for f in S.faces('llama_band'):
        band(f, 'd1', 'q4', 'd0')
    brass_plate(S, 'llama_collar', rivets=False)
    # the camel: sand canvas, a single wide blue band every 9 px
    for n in ('camel_low', 'camel_column'):
        for f in S.faces(n):
            if f.side in P.SIDES or f.side == 'up':
                weave(f, {0: 'k1', 1: 'k2', 2: 'k1'}, 'q4', 9)
            else:
                f.fill('q2')
    for n in ('camel_band', 'camel_band_low'):
        for f in S.faces(n):
            band(f, 'd1', 'q4', 'd0')
    brass_plate(S, 'camel_collar', rivets=False)
    for n in ('llama_pin', 'camel_pin'):
        for f in S.faces(n):
            lit_sides(f, 's2', 's3', 's0')
    miss = S.missing()
    assert not miss, miss
    OUT['stables_cuff.png'] = S.img
    # the husk's: tarred grey wrapping, black bands and a tarnished collar, as dull as the husk itself
    OUT['stables_cuff_husk.png'] = swap(S.img, {'q': 'i', 'k': 'r', 'd': 'r', 'b': 's'})


def bracket():
    S = P.Sheet(os.path.join(HERE, 'stables_bracket.bbmodel'))
    for n in S.names(''):
        if n.startswith('kit_'):
            continue
        part = n.split('_', 1)[1]
        if part == 'shelf':
            brass_plate(S, n)
        elif part == 'bib':
            for f in S.faces(n):
                if f.side == 'north':
                    f.fill('b3')
                    f.row(0, 'b4')
                    f.col(0, 'b4')
                    f.row(f.H - 1, 'b1')
                    f.col(f.W - 1, 'b2')
                    # a recessed border one in from the rim, a rivet in each corner
                    for c in range(1, f.W - 1):
                        for r in (1, f.H - 2):
                            f.put(c, r, 'b2')
                    for r in range(1, f.H - 1):
                        for c in (1, f.W - 2):
                            f.put(c, r, 'b2')
                    for c, r in ((0, 0), (f.W - 2, 0), (0, f.H - 2), (f.W - 2, f.H - 2)):
                        P.rivet(f, c, r, 'b5', 'b1')
                else:
                    f.fill('b2')
                    if f.side == 'up':
                        f.fill('b4')
        elif part.startswith('gusset'):
            for f in S.faces(n):
                lit_sides(f, 's2', 's4', 's0')
                if f.side == 'up':
                    f.fill('s4')
        else:
            # leather: the girth, its belly band and the back strap
            for f in S.faces(n):
                leather(f)
                if f.side in P.SIDES and part == 'girth_l' and f.H >= 6:
                    # the buckle, half way down the left side: a steel frame with its tongue
                    r = f.H // 2 - 1
                    f.rows(['s4 s4', 's4 s1', 's3 s1'][:3], c0=0, r0=r) if f.W >= 2 else None
    saddlery.finish(P, S)
    miss = S.missing()
    assert not miss, miss
    OUT['stables_bracket.png'] = S.img


def harness():
    S = P.Sheet(os.path.join(HERE, 'stables_harness.bbmodel'))
    for n in S.names(''):
        if n.startswith('kit_'):
            continue
        part = n.split('_', 1)[1]
        if part == 'socket':
            brass_plate(S, n, rivets=False)
            for f in S.faces(n):
                if f.side in P.SIDES:
                    f.row(f.H - 1, 'b1')
        elif part in ('post', 'arm'):
            for f in S.faces(n):
                lit_sides(f, 's2', 's4', 's0')
                if f.side in P.SIDES and part == 'arm' and f.W >= 6:
                    # a bolt at each end and either side of the post
                    for c in (1, f.W - 2, f.W // 2 - 2, f.W // 2 + 1):
                        f.put(c, 0, 's5' if 's5' in P.COL else 's4')
                elif f.side == 'down':
                    f.fill('s1')
                elif f.side == 'up':
                    f.fill('s3')
        elif part.startswith('horn') or part.startswith('leg'):
            for f in S.faces(n):
                f.fill('b2')
                if f.side in P.SIDES:
                    f.col(0, 'b4')
                    f.col(f.W - 1, 'b1')
                    if part.startswith('horn'):
                        f.row(0, 'b4')
                        f.row(f.H - 1, 'b1')
                elif f.side == 'up':
                    f.fill('b4')
                elif f.side == 'down':
                    f.fill('b1')
        elif part == 'pad':
            for f in S.faces(n):
                f.fill('m1')
                if f.side == 'up':
                    f.fill('m2')
                    f.col(0, 'm3')
                    f.col(f.W - 1, 'm1')
                    # a stitched seam down each edge
                    for r in range(1, f.H - 1, 2):
                        f.put(1, r, 'm0')
                        f.put(f.W - 2, r, 'm0')
                elif f.side == 'down':
                    f.fill('m0')
                else:
                    f.row(0, 'm2')
        else:
            for f in S.faces(n):
                f.fill('m1')
                if f.side in P.SIDES:
                    f.col(0, 'm2')
                    f.col(f.W - 1, 'm0')
                    if part == 'girth_l' and f.H >= 5:
                        # the buckle, half way down: a steel frame
                        r = f.H // 2 - 1
                        f.put(0, r, 's4')
                        f.put(0, r + 1, 's1')
                elif f.side == 'down':
                    f.fill('m0')
    saddlery.finish(P, S)
    miss = S.missing()
    assert not miss, miss
    OUT['stables_harness.png'] = S.img


def harness_small():
    S = P.Sheet(os.path.join(HERE, 'stables_harness_small.bbmodel'))
    for n in S.names(''):
        if n.startswith('kit_'):
            continue
        if n.startswith('socket_ring'):
            for f in S.faces(n):
                if f.side == 'up':
                    f.fill('b4')
                    # the inner edge, beside the jar's foot, a step darker
                    if n.endswith('front'):
                        f.row(f.H - 1, 'b2')
                    elif n.endswith('back'):
                        f.row(0, 'b2')
                    elif n.endswith('_w'):
                        f.col(f.W - 1, 'b2')
                    else:
                        f.col(0, 'b2')
                elif f.side == 'down':
                    f.fill('b1')
                else:
                    f.fill('b3')
                    f.row(0, 'b5' if 'b5' in P.COL else 'b4')
                    f.row(f.H - 1, 'b1')
                    if f.W >= 9 and f.H >= 3:
                        P.rivet(f, f.W // 2 - 1, 1, 'b5' if 'b5' in P.COL else 'b4', 'b1')
            continue
        part = n.split('_', 1)[1]
        if part == 'floor':
            for f in S.faces(n):
                f.fill('b1')
        elif part == 'crossbar':
            for f in S.faces(n):
                lit_sides(f, 'b3', 'b4', 'b1')
                if f.side == 'up':
                    f.fill('b3')
                    f.row(0, 'b4')
                    # a bolt at each end, where the girth hangs
                    for c in (0, f.W - 1):
                        f.put(c, f.H // 2, 'b5' if 'b5' in P.COL else 'b4')
                elif f.side == 'down':
                    f.fill('b1')
        elif part == 'pad':
            for f in S.faces(n):
                f.fill('m1')
                if f.side == 'up':
                    f.fill('m2')
                    f.col(0, 'm3')
                    f.col(f.W - 1, 'm1')
                    for r in range(1, f.H - 1, 2):
                        f.put(1, r, 'm0')
                        f.put(f.W - 2, r, 'm0')
                elif f.side == 'down':
                    f.fill('m0')
                else:
                    f.row(0, 'm2')
        else:
            for f in S.faces(n):
                f.fill('m1')
                if f.side in P.SIDES:
                    f.col(0, 'm2')
                    f.col(f.W - 1, 'm0')
                    if part == 'girth_l' and f.H >= 5:
                        r = f.H // 2 - 1
                        f.put(0, r, 's4')
                        f.put(0, r + 1, 's1')
                elif f.side == 'down':
                    f.fill('m0')
    saddlery.finish(P, S)
    miss = S.missing()
    assert not miss, miss
    OUT['stables_harness_small.png'] = S.img


def _bytes(img):
    b = io.BytesIO()
    img.save(b, format='PNG')
    return b.getvalue()


def main():
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    yoke()
    OUT['stables_yoke_pack.png'] = swap(OUT['stables_yoke.png'], {'m': 'q', 'b': 's'})
    cuff()
    bracket()
    harness()
    harness_small()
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
        print('stables sheets: %d differ' % bad if bad else 'stables sheets: all match')
        sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
