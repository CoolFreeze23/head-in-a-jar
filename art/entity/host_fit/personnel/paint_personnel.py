"""Personnel & Heavy Plant's fittings, painted from the palette (art/palette.json). No randomness anywhere: every
speck of rust or sculk comes from a hash of the texel's place on the model.

    python art/entity/host_fit/personnel/paint_personnel.py            # writes every sheet
    python art/entity/host_fit/personnel/paint_personnel.py --check    # repaints in memory and compares with the files

The rusted, gilt, wood and polished finishes also come in a _small cut with a clasp on the bib.
Writes, under textures/entity/host_fit/ (one texel to a pixel of the model):
- personnel_gorget_rusted.png (the gorget, for the dead): grey iron gone to rust, blooms on the plate, streaks run
  down the lames from rusted rivets.
- personnel_gorget_gilt.png (the gorget, for the piglin): brass, lit rims, bright rivets, a little tarnish.
- personnel_gorget_wood.png (the gorget, for the creaking): planks with their grain, two iron bands nailed across.
- personnel_gorget_polished.png (the robed gorget, for villagers and witches): bright steel, a brass rim, brass rivets.
- personnel_gorget_tall.png and personnel_gorget_tall_small.png (the tall gorget, for endermen): blued steel with a violet enamel inlay.
- personnel_boiler_collar.png: riveted steel drum, a lit rim, a dark floor plate, a brass pressure gauge.
- personnel_copper_bracket.png: a steel deck with a hazard edge and copper rivets, the carrier frame, the battery box.
- personnel_ravager_cage.png: steel posts and hoop, a tread-plate floor with a hazard-striped edge, bolted bands.
- personnel_sculk_collar.png: a blackened riveted flange, sculk gasket and growth flecked with its bright spots,
  sensor fins with lit edges.
- personnel_saddle_plate.png: a felt blanket with a stitched border, a riveted brass plate, leather pommel, cantle
  and girths with stitching, steel buckles.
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


def noise(x, y, z, salt=0):
    """0..99 from a texel's place (its centre, model px)."""
    ix, iy, iz = int(x * 2) + 1000, int(y * 2) + 1000, int(z * 2) + 1000
    h = (ix * 73856093) ^ (iy * 19349663) ^ (iz * 83492791) ^ (salt * 2654435761)
    return (h ^ (h >> 13)) % 100


def sheet(geo):
    return P.Sheet(os.path.join(HERE, geo + '.bbmodel'))


def slab(f, field, lit, dark, deep):
    """A slab's face: the top a field with a lit near rim and a dark far rim; the sides a field with a lit top row and
    a dark bottom row; the underside its deepest step."""
    if f.side == 'up':
        f.fill(field)
        f.row(0, lit)
        f.col(0, lit)
        f.row(f.H - 1, dark)
        f.col(f.W - 1, dark)
    elif f.side == 'down':
        f.fill(deep)
    else:
        f.fill(field)
        if f.H >= 2:
            f.row(0, lit)
            f.row(f.H - 1, dark)


def corners(f, lit, dark, inset=1):
    """Four rivets on a top face, `inset` texels in."""
    for c, r in ((inset, inset), (f.W - 2 - inset, inset), (inset, f.H - 2 - inset), (f.W - 2 - inset, f.H - 2 - inset)):
        P.rivet(f, c, r, lit, dark)


def end_rivets(f, lit, dark):
    """A rivet near each end of a lame's long face."""
    if f.W >= 6:
        P.rivet(f, 1, 0, lit, dark)
        P.rivet(f, f.W - 3, 0, lit, dark)


# --- the gorgets -------------------------------------------------------------------------------------------------
def gorget(geo, out, field, lit, dark, deep, rivet_lit, rivet_dark, extra=None):
    S = sheet(geo)
    for n in S.names(''):
        for f in S.faces(n):
            slab(f, field, lit, dark, deep)
            if n in ('plate', 'yoke') and f.side == 'up':
                corners(f, rivet_lit, rivet_dark)
            if n.startswith('lame') and f.side in ('north', 'south'):
                if n == 'lame1' or not geo.endswith('_small'):
                    end_rivets(f, rivet_lit, rivet_dark)
            if extra:
                extra(S, n, f)
            if n.startswith('rim_') and f.side in P.SIDES and f.W >= 9:
                # Narrow folded tabs over the ends of each band.
                for c in (1, f.W - 2):
                    f.col(c, rivet_dark)
                    f.put(c, 0, rivet_lit)
            if n == 'bib' and f.side == 'north':
                # A square buckle with an open centre.
                f.fill(rivet_dark)
                f.row(0, rivet_lit)
                f.col(0, rivet_lit)
                f.put(1, 1, deep)
                f.put(2, 1, rivet_lit)
    miss = S.missing()
    assert not miss, (out, miss)
    OUT[out] = S.img


def rust(S, n, f):
    """The dead's gorget: rust blooms on the tops, streaks down the sides from the top row."""
    if f.side == 'up':
        def k(c, r, x, y, z):
            v = noise(x, y, z, 1)
            return 'b2' if v < 7 else 'b1' if v < 22 else 'b0' if v < 27 else None
        f.by_world(k)
    elif f.side in P.SIDES:
        def k(c, r, x, y, z):
            v = noise(x, 0, z, 2)
            if v < 18 and r >= 1:
                return 'b1' if r < f.H - 1 else 'b0'
            return 'b2' if noise(x, y, z, 3) < 6 else None
        f.by_world(k)


def tarnish(S, n, f):
    if f.side == 'up':
        f.by_world(lambda c, r, x, y, z: 'b2' if noise(x, y, z, 4) < 8 and 0 < c < f.W - 1 and 0 < r < f.H - 1 else None)


def grain(S, n, f):
    """Planks running across the body (along x), every third texel a dark grain line; two iron bands across the plate."""
    if f.side == 'up':
        f.by_world(lambda c, r, x, y, z: 'q1' if int(z + 100) % 3 == 0 and noise(x, 0, z, 5) < 70 else None)
        if n == 'plate':
            for c in range(f.W):
                x = f.world(c, 0)[0]
                if abs(abs(x) - 5.5) < 0.6:
                    f.col(c, 's1')
                    for r in (2, f.H // 2, f.H - 3):
                        f.put(c, r, 's4')
    elif f.side in P.SIDES:
        f.by_world(lambda c, r, x, y, z: 'q1' if noise(x, y, z, 6) < 12 else None)


def brass_rim(S, n, f):
    """The polished gorget: the plate's edge a brass band."""
    if (n == 'plate' or n.startswith('rim_')) and f.side in P.SIDES:
        f.fill('b3')
        f.row(0, 'b4')


def tall_gorget(name='personnel_gorget_tall'):
    """Obsidian shoes and two fine violet lines. Leave the black between them unpainted by highlights."""
    S = sheet(name)
    for n in S.names(''):
        for f in S.faces(n):
            f.fill('r1')
            if f.side == 'up':
                f.fill('s2')
            elif f.side == 'down':
                f.fill('r0')
            elif n.startswith('claw'):
                f.fill('v1')
                f.row(0, 'v3')
                f.row(f.H - 1, 'v0')
            elif n.startswith('fork'):
                f.fill('s2')
                f.col(0, 'v2')
                f.row(f.H - 1, 'v0')
            elif n.startswith('socket'):
                if f.W == 3:
                    f.rows(['s1 s3 s1', 'v1 v4 v1', 'r0 v1 r0'])
                else:
                    f.row(0, 's3')
            elif n.startswith('shoe'):
                f.row(0, 's2')
                if f.W == 6:
                    f.row(1, 'v2', 1, 5)
            elif n == 'seal' and f.side == 'north':
                f.rows(['s2 v1 v1 s2', 'v2 v4 v3 v2', 'r0 v1 v1 r0'])
            elif n == 'collar' and f.W == 9:
                f.row(0, 'v1')
            elif n == 'nape' and f.side == 'south':
                f.col(0, 'v1')
                f.put(0, 3, 'v3')
            elif n.startswith('rail') or n == 'cradle':
                f.fill('s1')
    assert not S.missing(), S.missing()
    OUT[name + '.png'] = S.img


# --- the golems ---------------------------------------------------------------------------------------------------
def boiler_collar():
    S = sheet('personnel_boiler_collar')
    for n in S.names('wall_') + S.names('corner_'):
        for f in S.faces(n):
            slab(f, 's2', 's4', 's0', 's0')
            if f.side in P.SIDES and f.H >= 4:
                # a rivet row under the lit rim, a seam above the foot
                for c in range(1, f.W - 1, 3):
                    P.rivet(f, c, 1, 'b4', 's0')
                f.row(f.H - 2, 's1')
            if f.side == 'up':
                f.fill('s4')
                f.row(0, 's5')
    for f in S.faces('floor'):
        slab(f, 's1', 's2', 's0', 's0')
        if f.side == 'up':
            f.by_world(lambda c, r, x, y, z: 's0' if (int(x + 100) % 4 == 0 or int(z + 100) % 4 == 0) else None)
    for f in S.faces('gauge'):
        slab(f, 'b3', 'b4', 'b1', 'b1')
        if f.side == 'north':
            f.rows(['e5 e4', 'd1 e4'])
    for n in S.names('gusset_'):
        for f in S.faces(n):
            f.fill('s2' if f.side in ('east', 'west') else 's1')
            if f.side == 'up':
                f.fill('s3')
            elif f.side == 'down':
                f.fill('s0')
    miss = S.missing()
    assert not miss, miss
    OUT['personnel_boiler_collar.png'] = S.img


def copper_bracket():
    S = sheet('personnel_copper_bracket')
    for f in S.faces('deck'):
        if f.side == 'up':
            slab(f, 's3', 's5', 's1', 's0')
            corners(f, 'c7', 'c1')
        elif f.side == 'down':
            f.fill('s0')
        else:
            # the load's hazard edge, as on the heavy plant
            for c, r in f.each():
                f.put(c, r, 'w2' if ((f.strip0 + c + r) // 2) % 2 == 0 else 'r0')
    for f in S.faces('riser'):
        f.fill('s1')
        if f.side in P.SIDES:
            f.row(0, 's0')
    for f in S.faces('strap'):
        slab(f, 's2', 's4', 's1', 's0')
        if f.side == 'north':
            P.rivet(f, f.W // 2 - 1, f.H - 3, 'c7', 'c1')
    for n in ('rail_w', 'rail_e'):
        for f in S.faces(n):
            f.fill('s2')
            if f.side in P.SIDES and f.W >= 2:
                f.col(0, 's4')
                f.col(f.W - 1, 's1')
            elif f.side == 'down':
                f.fill('s0')
    for n in ('bar_lo', 'bar_hi'):
        for f in S.faces(n):
            f.fill('s1')
            if f.side == 'up':
                f.fill('s2')
    for f in S.faces('battery'):
        slab(f, 's2', 's4', 's0', 's0')
        if f.side == 'south':
            # the cell's label: a warning-yellow band with a dark mark, copper terminals over it
            f.row(f.H // 2, 'w2')
            f.put(f.W // 2, f.H // 2, 'r0')
        if f.side == 'up':
            f.put(0, f.H // 2, 'c6')
            f.put(f.W - 1, f.H // 2, 'c3')
    miss = S.missing()
    assert not miss, miss
    OUT['personnel_copper_bracket.png'] = S.img


def copper_bracket_small():
    """The first cut's bracket for a downsized head: a brushed steel plate with copper rivets on a dark riser, steel
    straps riveted at their feet, and a steel cup round the Reduced Jar's foot (a lit rim, a dark floor)."""
    S = sheet('personnel_copper_bracket_small')
    for f in S.faces('plate'):
        slab(f, 's3', 's5', 's1', 's0')
        if f.side == 'up':
            corners(f, 'c7', 'c1')
    for f in S.faces('riser'):
        f.fill('s1')
        if f.side in P.SIDES:
            f.row(0, 's0')
    for n in ('tongue_n', 'tongue_s'):
        for f in S.faces(n):
            slab(f, 's2', 's4', 's1', 's0')
            if f.side in ('north', 'south') and f.W >= 3 and f.H >= 4:
                P.rivet(f, f.W // 2 - 1, f.H - 3, 'c7', 'c1')
    for f in S.faces('socket_floor'):
        f.fill('s0')
    for n in S.names('socket_ring_'):
        for f in S.faces(n):
            slab(f, 's3', 's5', 's1', 's0')
            if f.side in P.SIDES and f.H >= 3:
                f.row(f.H - 2, 's2')
    miss = S.missing()
    assert not miss, miss
    OUT['personnel_copper_bracket_small.png'] = S.img


# --- Heavy Plant ----------------------------------------------------------------------------------------------------
def ravager_cage():
    S = sheet('personnel_ravager_cage')
    for n in S.names('post_') + S.names('hoop_'):
        for f in S.faces(n):
            f.fill('s3')
            if f.side == 'up':
                f.fill('s4')
            elif f.side == 'down':
                f.fill('s1')
            elif f.W >= 2:
                f.col(0, 's4')
                f.col(f.W - 1, 's1')
    for f in S.faces('floor'):
        if f.side == 'up':
            # tread plate: raised diamonds on a dark field
            f.by_world(lambda c, r, x, y, z: 's3' if (int(x + 100) + int(z + 100)) % 3 == 0 else 's1')
            f.row(0, 's3')
        elif f.side == 'down':
            f.fill('s0')
        else:
            # the hazard edge: yellow and black in diagonal bars
            for c, r in f.each():
                f.put(c, r, 'w2' if ((f.strip0 + c + r) // 2) % 2 == 0 else 'r0')
    for n in ('backplate', 'clamp_w', 'clamp_e', 'clamp_top'):
        for f in S.faces(n):
            slab(f, 's2', 's4', 's0', 's0')
            if f.side in P.SIDES and f.W >= 4 and f.H >= 4:
                corners(f, 's5', 's0')
    miss = S.missing()
    assert not miss, miss
    OUT['personnel_ravager_cage.png'] = S.img


def sculk(f, field, salt):
    """Sculk: a dark teal field mottled darker and lighter, flecked with its bright cyan spots."""
    def k(c, r, x, y, z):
        v = noise(x, y, z, salt)
        return 'y3' if v < 6 else 'y2' if v < 10 else 't1' if v < 34 else 'y0' if v < 50 else field
    f.by_world(k)


def sculk_collar():
    S = sheet('personnel_sculk_collar')
    for f in S.faces('flange'):
        slab(f, 'i2', 'i5', 'i0', 'i0')
        if f.side == 'up':
            corners(f, 'i7', 'i0')
    for n in S.names('gasket_'):
        for f in S.faces(n):
            sculk(f, 't0', 11)
            if f.side == 'up':
                f.by_world(lambda c, r, x, y, z: 'y2' if noise(x, y, z, 12) < 25 else 't1')
    for n in S.names('lump_') + S.names('crust_') + S.names('drip_'):
        for f in S.faces(n):
            sculk(f, 'y0', 13)
    for n in ('fin_w', 'fin_e'):
        for f in S.faces(n):
            f.fill('t1')
            if f.side in ('north', 'south'):
                f.col(0, 'y3')
            elif f.side in ('east', 'west'):
                f.by_world(lambda c, r, x, y, z: 't2' if r % 2 == 0 and 0 < c < f.W - 1 else None)
                f.row(0, 'y3')
            elif f.side == 'up':
                f.fill('y3')
    miss = S.missing()
    assert not miss, miss
    OUT['personnel_sculk_collar.png'] = S.img


def saddle_plate():
    S = sheet('personnel_saddle_plate')
    for f in S.faces('blanket'):
        slab(f, 'm3', 'm4', 'm1', 'm1')
        if f.side == 'up':
            # a stitched border a texel in
            for c in range(1, f.W - 1):
                if c % 2:
                    f.put(c, 1, 'm1')
                    f.put(c, f.H - 2, 'm1')
            for r in range(1, f.H - 1):
                if r % 2:
                    f.put(1, r, 'm1')
                    f.put(f.W - 2, r, 'm1')
    for f in S.faces('plate'):
        slab(f, 'b3', 'b4', 'b1', 'b1')
        if f.side == 'up':
            corners(f, 'b5', 'b1')
    for n in ('pommel', 'cantle'):
        for f in S.faces(n):
            slab(f, 'm1', 'm2', 'm0', 'm0')
            if f.side == 'up':
                f.fill('m2')
    for n in S.names('girth_'):
        for f in S.faces(n):
            f.fill('m1')
            if f.side in ('east', 'west', 'up'):
                for r in range(0, f.H, 2):
                    f.put(f.W // 2, r, 'm3')
            if f.side == 'down':
                f.fill('m0')
    for n in S.names('buckle_'):
        for f in S.faces(n):
            slab(f, 's3', 's5', 's1', 's1')
            if f.side in ('east', 'west') and f.W >= 4:
                f.row(1, 's0', 1, f.W - 1)
    miss = S.missing()
    assert not miss, miss
    OUT['personnel_saddle_plate.png'] = S.img


def paint_all():
    for cut in ('', '_small'):
        def finish(material, *palette, robe=False):
            geo = 'personnel_gorget_robe' if robe else 'personnel_gorget'
            gorget(geo + cut, 'personnel_gorget_' + material + cut + '.png', *palette)

        finish('rusted', 's2', 's3', 's1', 's0', 'b2', 'b0', rust)
        finish('gilt', 'b3', 'b4', 'b1', 'b0', 'b5', 'b1', tarnish)
        finish('wood', 'q2', 'q3', 'q1', 'q0', 's4', 's0', grain)
        finish('polished', 's3', 's5', 's2', 's1', 'b4', 'b1', brass_rim, robe=True)
    tall_gorget()
    tall_gorget('personnel_gorget_tall_small')
    boiler_collar()
    copper_bracket()
    copper_bracket_small()
    ravager_cage()
    sculk_collar()
    saddle_plate()


def _bytes(img):
    b = io.BytesIO()
    img.save(b, format='PNG')
    return b.getvalue()


def main():
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    paint_all()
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
        print('personnel sheets: %d differ' % bad if bad else 'personnel sheets: all match')
        sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
