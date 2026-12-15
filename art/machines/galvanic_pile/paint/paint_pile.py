"""Galvanic Pile (the Volta Press): the painted sheet, every pixel placed from palette keys by the kit's constructions.

    python -I art/machines/galvanic_pile/paint/paint_pile.py                # writes the textures into the mod assets
    python -I art/machines/galvanic_pile/paint/paint_pile.py --preview DIR  # also DIR/pile_rest.png, pile_work.png:
                                                                           # stand-ins filled, lens shown ready / work
Then: python -I tools/tex/tex.py adopt block/machine/galvanic_pile.png block/machine/galvanic_pile_felt.png
      block/machine/galvanic_pile_felt.png.mcmeta

Writes block/machine/galvanic_pile.png (128x128: the baked model and the GeckoLib bones share it) and
block/machine/galvanic_pile_felt.png (+ .mcmeta), the felt grooves' glisten for felt_1 and felt_2's side faces.

Palette D · the foundry run. Petrol enamel carries the weight at the foot and at the yoke. A brass lip
identifies the moving plate, while white ceramic collars isolate the posts. The copper and zinc laminations
are the brightest large shapes, with the same window reflection running down the stack. The clear pan,
live indicator and animated felt keep the kit's exact masks and timing.
"""
import argparse
import os
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'kit', 'paint'))
import kitpaint as K  # noqa: E402

MDIR = os.path.join(HERE, '..')
BBMODEL = os.path.join(MDIR, 'galvanic_pile.bbmodel')
PLACEHOLDER = os.path.join(MDIR, 'galvanic_pile_placeholder.png')
SHEET = os.path.join(K.OUT, 'galvanic_pile.png')
FELT = os.path.join(K.OUT, 'galvanic_pile_felt.png')

RODS = [(-7, -7, -5, -5), (5, -7, 7, -5), (-7, 5, -5, 7), (5, 5, 7, 7)]
SCREW = [(-1, -1, 1, 1)]


def disc(S, n, metal):
    """The polished discs reflect a window in one broad step. Second copper edge has a tiny oxidised patch."""
    copper = metal == 'cu'
    rim, body = (('c4 c6 c7 c7 c6 c6 c5 c3', 'c1 c5 c6 c3 c3 c2 c1 c0') if copper else
                 ('s4 s5 e5 s5 s5 s5 s4 s3', 's3 s4 s5 s4 s4 s3 s3 s2'))
    for f in S.faces(n, K.SIDES):
        f.rows([rim, body])
    if copper:
        S.face(n, 'up').fill('c5')
        S.face(n, 'up').row(7, 'c7', 1, 6)
        S.face(n, 'down').fill('c1')
        if n == 'disc_cu_1':
            S.face(n, 'west').rows(['t2 t1', 't1 c2'], 5)
    else:
        S.face(n, 'up').fill('s4')
        S.face(n, 'up').row(7, 's5', 1, 6)
        S.face(n, 'down').fill('s2')


def felt(S, n, glint):
    """A felt groove 6x1x6 set 1 px into the column: the recess's darkest step r0; one r2 bead of electrolyte on the
    front face (on the sheet; the baked felts glisten through the animated texture)."""
    K.recess(S, n, 'r0')
    if glint is not None:
        S.face(n, 'north').put(glint, 0, 'r2')


def casing(S):
    """Kiln-fired enamel on the two fixed plates. A pair of rising brass slashes identifies the front."""
    K.plinth(S)
    K.feet(S)
    for n in S.names('foot_'):
        for f in S.faces(n, K.SIDES):
            f.rows(['s3 s2 s1', 'r1 r1 r0'])
    for f in S.faces('plinth', K.SIDES):
        f.rows(['t0 t1 t1 t1 t0 t0 t0 t0 t0 t0 t1 t1 t1 t0'])
    for n in ('plinth', 'base_plate'):
        top = S.face(n, 'up')
        top.fill('t1')
        top.row(0, 't0')
        top.col(top.W - 1, 't0')
        top.row(top.H - 1, 't2')
        top.col(0, 't2')
        top.row(top.H - 1, 't3', 2, 5)
    up = S.face('base_plate', 'up')
    # Square blued-steel seat below the electrolyte stack, with a pale front bevel.
    for c, r in up.each():
        edge = max(abs(c - 7.5), abs(r - 7.5))
        if edge < 5:
            up.put(c, r, 's1' if edge < 4 or r < 4 or c > 11 else 's3')
    K.bushing(up, RODS, 's1')
    S.face('base_plate', 'down').fill('s0')
    for f in S.faces('base_plate', K.SIDES):
        f.rows(['t1 t2 t3 t3 t2 t2 t2 t2 t2 t2 t2 t2 t2 t2 t2 t1',
                't0 t1 t1 t1 t1 t1 t1 t1 t1 t1 t1 t1 t1 t1 t1 t0'])
    S.face('base_plate', 'north').rows(['t2 b4 b4 t2 b4 b4', 'b3 b3 t1 b3 b3 t1'], 5)
    # A chipped lower corner where a bucket can catch the return side.
    S.face('base_plate', 'south').rows(['s3 s4', 's1 t0'], 13)


def porcelain(S, n):
    """A single porcelain insulator at the top leaves the indicator end clear."""
    S.face(n, 'up').fill('b4')
    S.face(n, 'down').fill('b1')
    for f in S.faces(n, K.SIDES):
        f.fill('b3')
        f.rows(['b2 b2', 'b2 b2', 'b2 b2', 'e3 e2', 'e2 e1'])
        f.col(1, 'b2', 12, 15)
        f.row(15, 'b1')


def yoke(S):
    """A petrol casting bolted through the four rods, with a dark inset steel collar over the screw."""
    for n in ('yoke_l', 'yoke_r', 'yoke_c'):
        for f in S.faces(n, K.SIDES):
            f.row(0, 't2')
            f.row(1, 't1')
            if f.W == 16:
                f.row(0, 't3', 2, 5)
                f.put(0, 1, 't0')
                f.put(15, 1, 't0')
            elif f.W == 4:
                f.rows(['t2 t3 t2 t2', 't0 t1 t1 t0'])
        S.face(n, 'down').fill('s0')
        f = S.face(n, 'up')
        f.fill('t1')
        f.row(f.H - 1, 't2')
        f.col(0, 't2')
        if n == 'yoke_c':
            # A round bearing in the transverse bridge. Keep the cut-in readable below the bar.
            f.rows(['s1 s1 s1 s1', 's2 s0 s0 s1', 's3 s0 s0 s1', 's2 s3 s3 s2'], 2)
            continue
        f.col(3, 't0', 3, 13)
        f.col(0, 't3', 9, 12)
        # Each 2×2 fastener sits directly over a through rod. The outer steel rim returns on all sides.
        for r in (0, 12):
            f.rows(['s2 s2 s1 s1', 's2 b2 b1 s1', 's2 b3 b2 s1', 's3 s3 s2 s2'], 0, r)


def press(S):
    """A thin brass rim around a blued steel saddle. The two terminals sit on warm ivory sockets."""
    K.brass_plate(S, 'press_plate')
    for f in S.faces('press_plate', K.SIDES):
        f.rows(['b3 b4 b4 b4 b5 b4 b4 b4 b4 b4 b4 b4 b4 b4 b4 b3',
                'b2 b2 b3 b4 b3 b3 b3 b3 b3 b3 b3 b3 b3 b2 b2 b1'])
    up = S.face('press_plate', 'up')
    for r in range(1, 15):
        up.row(r, 's1' if r == 1 else 's2', 1, 15)
    up.row(14, 's3', 2, 14)
    up.col(1, 's3', 2, 14)
    # Short clamp scuffs on the exposed half of the saddle.
    up.row(4, 's3', 5, 8)
    up.row(5, 's3', 4, 6)
    K.bushing(up, RODS, 't0')
    K.bushing(up, SCREW, 'b2')
    for r in range(10, 14):
        up.row(r, 's0' if r == 10 else 's1', 4, 12)
    up.rows(['b1 b0', 'b0 b1'], 7, 11)
    for n in ('term_l', 'term_r'):
        S.face(n, 'down').fill('c2')
        for f in S.faces(n, K.SIDES):
            f.rows(['c6 c3', 'c4 c1', 'e4 e2'])
        S.face(n, 'up').rows(['c5 c4', 'b5 c7'])


def handle(S):
    """Thread ridges on the screw, paired rubber grips and a nickel hub."""
    for f in S.faces('screw', K.SIDES):
        f.rows(['s3 s2', 's1 s0', 's4 s3', 's1 s0', 's4 s3'])
    S.face('screw', 'up').fill('s4')
    S.face('screw', 'down').fill('s1')
    for f in S.faces('bar', K.SIDES):
        K.brass_rail(f)
        if f.W == 12:
            f.rows(['b3 b4 b5 b4 b4 s4 s3 b4 b4 b4 b4 b3',
                    'b2 b4 b3 b3 b2 s2 s1 b2 b3 b3 b3 b2'])
    S.face('bar', 'up').fill('b4')
    S.face('bar', 'up').rows(['s2 s1', 's4 s3'], 5)
    S.face('bar', 'down').fill('b1')
    for n in ('grip_l', 'grip_r'):
        S.face(n, 'up').fill('r3')
        S.face(n, 'down').fill('r1')
        for f in S.faces(n, K.SIDES):
            f.rows(['r3 r2', 'r1 r0', 'r2 r1'])


def paint(S):
    casing(S)
    # Keep the pan's aperture, glass and the lamp lens unchanged.
    for n in ('pan_front', 'pan_back', 'pan_left', 'pan_right'):
        for f in S.faces(n, K.SIDES):
            if f.W >= 4:
                K.glass_window(f)
            else:
                f.fill('g2')
        S.face(n, 'up').fill('g3')
        S.face(n, 'down').fill('g1')
    K.fill(S, 'pan_floor', 'r1')
    S.face('pan_floor', 'up').fill('r0')
    for n in S.names('pan_post_'):
        S.face(n, 'up').fill('s3')
        S.face(n, 'down').fill('s1')
        for f in S.faces(n, K.SIDES):
            f.rows(['s1', 's3', 's2', 's1'])
    for port, side in (('port_l', 'west'), ('port_r', 'east')):
        K.side_port(S, port, side)
        S.face(port + '_frame_t', side).rows(['b3 b5 b4 b4 b4 b3'])
        S.face(port + '_frame_r', side).rows(['b2', 'b3', 'b2', 'b1'])
    K.makers_plate(S, 'makers_plate', 'south')
    for n in S.names('rod_'):
        porcelain(S, n)
    yoke(S)
    # A blued-steel surround separates the green status from the brass post, especially at distance.
    K.fill(S, 'lamp_bezel', 's1')
    S.face('lamp_bezel', 'up').fill('s3')
    S.face('lamp_bezel', 'north').rows(['s2 s3 s3 s2', 's1 r0 r0 s0', 's1 r0 r0 s0', 's0 s0 s0 s0'])
    K.lens_on_sheet(S, 'lamp_lens', 'ready')
    for metal in ('cu', 'zn'):
        for index in (1, 2):
            disc(S, 'disc_%s_%d' % (metal, index), metal)
    felt(S, 'felt_1', None)
    felt(S, 'felt_2', None)
    felt(S, 'felt_3', 2)
    press(S)
    handle(S)


def felt_texture(path):
    """16x16 frames, 8 frames of 10 ticks (an 80-tick loop). Row 0 cols 0-5: felt_1's side faces; row 2 cols 0-5:
    felt_2's. Everything else r0. A bead of electrolyte catches the light and runs 3 px along felt_1 (frames 1-3),
    then along felt_2 the other way (frames 5-7): slow, one pixel, never both at once."""
    seq = {1: (0, 1, 'r2'), 2: (0, 2, 'r3'), 3: (0, 3, 'r2'), 5: (2, 4, 'r2'), 6: (2, 3, 'r3'), 7: (2, 2, 'r2')}
    img = Image.new('RGBA', (16, 16 * 8), K.rgba('r0'))
    px = img.load()
    for fr, (row, col, key) in seq.items():
        px[col, 16 * fr + row] = K.rgba(key)
    img.save(path)
    K.write_mcmeta(path, frametime=10)
    return path


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--preview')
    a = ap.parse_args()
    S = K.Sheet(BBMODEL)
    paint(S)
    miss = S.missing(clear_ok=('pan_front', 'pan_back', 'pan_left', 'pan_right'))
    if miss:
        sys.exit('unpainted faces: %s' % miss)
    S.save(SHEET)
    felt_texture(FELT)
    print('wrote', SHEET, FELT)
    if a.preview:
        os.makedirs(a.preview, exist_ok=True)
        for state, name in (('ready', 'pile_rest.png'), ('work', 'pile_work.png')):
            K.standins_from(S, PLACEHOLDER)
            K.lens_on_sheet(S, 'lamp_lens', state)
            S.save(os.path.join(a.preview, name))
        print('previews in', a.preview)


if __name__ == '__main__':
    main()
