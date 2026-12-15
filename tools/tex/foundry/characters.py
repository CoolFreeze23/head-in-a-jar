"""Paint the legacy box UVs and wearable accessories still used by the Java renderers.

Dimensions follow JarModel.wheels, CollarLayer, HrCard, CollarCanister and the older
frame painters in draw_p3 to draw_p6. Each line starts on a particular face or
material swatch. No assumed gutters between cubes. Alpha belongs to the model.
"""

# Origin, width, height and depth in the texture, then material, dark to light.
_SMALL = [(44, 0, 8, 2, 8, 'steel'), (0, 40, 4, 16, 4, 'steel'), (24, 40, 5, 22, 5, 'steel')]
_LARGE = [(64, 0, 10, 2, 10, 'steel'), (0, 40, 6, 22, 6, 'steel'), (24, 40, 7, 24, 7, 'steel')]
_PLATES = {
    'bulwark': [(0, 0, 20, 22, 12, 'olive'), *_LARGE],
    'colossus': [(0, 0, 20, 22, 12, 'graphite'), *_LARGE],
    'executive': [(0, 0, 20, 22, 12, 'brass'), _LARGE[0], (0, 40, 6, 22, 6, 'brass'), _LARGE[2]],
    'hopper': [(0, 0, 14, 14, 8, 'safety'), *_SMALL],
    'chimera': [(0, 0, 14, 14, 8, 'wine'), _SMALL[0], (0, 40, 4, 16, 4, 'wine'), _SMALL[2]],
    'kite': [(0, 0, 12, 10, 8, 'blue'), _SMALL[0], (0, 40, 3, 14, 3, 'steel'),
             (24, 40, 4, 20, 4, 'steel'), (64, 20, 20, 1, 10, 'ivory')],
    'wheelhouse': [(0, 0, 26, 10, 36, 'teal'), (0, 48, 10, 2, 10, 'steel'),
                   (48, 48, 4, 12, 12, 'tyre'), (88, 48, 6, 6, 10, 'graphite')],
    'skitter': [(0, 0, 16, 8, 20, 'copper'), (0, 30, 8, 2, 8, 'steel'),
                (40, 30, 12, 2, 2, 'copper'), (40, 36, 2, 16, 2, 'steel'), (80, 30, 2, 2, 6, 'ivory')],
    'lunk': [(0, 0, 16, 24, 8, 'steel'), (48, 0, 6, 2, 6, 'brass'),
             (0, 32, 4, 22, 6, 'graphite'), (20, 32, 5, 14, 5, 'graphite')],
    'rover': [(0, 0, 16, 6, 20, 'safety'), (0, 26, 6, 3, 6, 'brass'), (40, 26, 3, 6, 6, 'tyre')],
    'spider_walker': [(0, 0, 12, 6, 12, 'graphite'), (0, 18, 6, 2, 6, 'brass'), (24, 18, 14, 2, 2, 'steel')],
    'jar_wheels': [(0, 0, 2, 4, 4, 'tyre'), (0, 10, 1, 2, 2, 'brass'), (0, 16, 9, 1, 9, 'teal')],
    'collar_cam': [(0, 0, 6, 2, 5, 'brass')],
}
_RAMPS = {k: v.split() for k, v in {
    'graphite': 'r0 r1 r2 s1 s1.5 s2 s3', 'steel': 's0 s1 s1.5 s2 s2.5 s3 s4',
    'teal': 's0 t0 t0.5 t1 t1.5 t2 t3', 'copper': 'b0 c0 c1 c3 c4 c6 c7',
    'safety': 'b0 w0 w0.5 w1 w1.5 w2 w3', 'ivory': 's1 e0 e1 e2 e3 e4 e5',
    'olive': 'r1 z0 z0.5 z1 z1.5 z2 z3', 'blue': 's0 k0 k0.5 k1 k1.5 k2 k3',
    'brass': 'b0 b1 b1.5 b2 b2.5 b3 b4', 'wine': 'r1 f0 f0.5 f1 f1.5 f2 f3',
    'tyre': 'r0 r0.5 r1 r1.5 r2 r2.5 r3', 'amber': 'b0 A0 A0.5 A1 A1.5 A2 A3',
    'red': 'r0 R0 R0.5 R1 R1.5 R2 R3', 'violet': 's0 v0 v0.5 v1 v1.5 v2 v3',
    'cyan': 's0 y0 y0.5 y1 y1.5 y2 y3', 'green': 'r0 G0 G0.5 G1 G1.5 G2 G3'
}.items()}

# This sheet is a set of swatches sampled by many small, overlapping UVs. Keep
# the material boundaries from draw_p4, replace the old isolated specks.
_SWATCHES = [
    (0, 0, 16, 12, 'brass'), (16, 0, 16, 12, 'steel'), (32, 0, 32, 12, 'graphite'),
    (0, 12, 16, 12, 'copper'), (16, 12, 16, 12, 'violet'), (32, 12, 32, 12, 'steel'),
    (0, 24, 28, 20, 'graphite'), (28, 24, 16, 14, 'amber'), (44, 24, 20, 16, 'red'),
    (0, 44, 50, 6, 'ivory'), (28, 38, 22, 14, 'safety'), (50, 40, 14, 10, 'steel'),
    (50, 50, 14, 14, 'green'), (0, 50, 26, 14, 'steel'), (26, 56, 10, 8, 'cyan'),
    (36, 56, 8, 8, 'amber'), (44, 56, 6, 8, 'graphite'),
]


def _box(u, v, w, h, d):
    return [('top', u+d, v, w, d), ('underside', u+d+w, v, w, d),
            ('east', u, v+d, d, h), ('front', u+d, v+d, w, h),
            ('west', u+d+w, v+d, d, h), ('back', u+d+w+d, v+d, w, h)]


def _panel(dot, u, v, w, h, mat, side, main=False):
    ramp = _RAMPS[mat]
    top = side == 'top'
    face = side in ('front', 'back')
    wide = min(w, h) >= 6
    for y in range(h):
        for x in range(w):
            # A folded, thin, bright leading edge against a darker floor.
            border = min(x, y, w-1-x, h-1-y)
            value = 3 + int(top) - int(side == 'underside')
            if x + y//2 < w//3:
                value += 1
            elif x + y//2 >= w:
                value -= 1
            if border == 0:
                value = 5 if x == 0 or y == 0 else 1
                if x == w-1 or y == h-1:
                    value = 1 if wide else 2
                elif x in (1, 2) and y == 0:
                    value = 6
            elif wide and border == 1:
                value = 1 if x == 1 or y == 1 else 4
            elif not wide and h > 8 and y in (2, h-3):
                value = 1
            color = ramp[value]
            if wide and x in (1, w-2) and y in (1, h-2):
                color = 'b3' if main and face else ramp[2]
            if main and wide and face:
                if 2 <= y <= 3 and w//2-3 <= x < w//2+3:
                    color = 'r1'
                    if y == 2 and side == 'front' and w//2-2 <= x < w//2+2:
                        color = ('t2', 't4', 't3', 't2')[x - w//2+2]
                if h >= 10 and y in (h-5, h-4) and 3 <= x < w-3:
                    color = ('b2' if y == h-5 else 'b1') if x in (3, w-4) else ('t1' if y == h-5 else 't0')
            if mat == 'tyre' and side in ('east', 'west') and border > 0:
                color = 's1' if border == 1 else 's3'
                if min(w,h) >= 6 and border == 2 and x in (2,3):
                    color = 's4'
            dot(u+x, v+y, color)


def _wearables(name, im, colors, dot):
    def rows(u, v, *lines):
        for j, line in enumerate(lines):
            for i, pigment in enumerate(line.split()):
                dot(u+i, v+j, pigment)

    if name == 'relay_goggles':
        # Brown leather folds on the band. The 3px eyepieces read at a distance.
        for y in range(10):
            for x in range(33):
                shade = 'b1' if y < 9 else 'b0'
                if y == 8 and x in (2, 3, 6, 10, 11, 12, 16, 17, 21, 29, 30):
                    shade = 'c2'
                dot(x, y, shade)
        for x in (0, 8):
            _panel(dot, x, 12, 8, 4, 'copper', 'edge')
            rows(x+1, 13, 'b4 c6 c3', 'c6 y4 c1', 'c2 b1 b0')
        rows(16, 13, 'R1 R2 R1 R0', 's2 s4 s2 s1', 's1 s2 s1 s0')
    elif name == 'collar_cam':
        rows(0, 9, 's1 g3 t2 s2 s1 s1', 's0 t1 t0 s0 s0 s0')
    elif name == 'hr_card':
        rows(0, 0, 't0 t1 t1 t0 t0 t0 t0 t0', 'e4 b3 e2 e1 e3 e4 e3 e2', 'e3 e3 e2 e1 e2 e2 e1 e1')
    elif name == 'staff_lanyard':
        # The 3x2 team overlay and the cord at x=14..15 are vertex tinted.
        for x, y in ((0, 0), (0, 10), (5, 10), (7, 5)):
            rows(x+1, y, 's2 s4 s1')
        rows(0, 4, 'e1 e2 e2 e2 e0')
        rows(10, 13, 'd2 d1 d0', 'd1 d0 d0')
    elif name == 'secondment_canister':
        for x in (0, 8):
            rows(x, 2, 'b3 b1 b4 b3 b2 b0 b2 b1', 's2 s0 s4 s3 s2 s0 s2 s1', 's1 s0 s3 s2 s1 s0 s1 s0')
            glass = 'd1 d2' if x == 0 else 't1 t3'
            rows(x, 7, 's0 s1 s3 s2 s1 s0 s2 s1', 's1 s2 '+glass+' s1 s0 s2 s3', 's1 s0 s2 s1 s0 s0 s1 s0')
    elif name == 'neck_stump':
        rows(4, 0, 'f3 f3 f2 f2 f1', 'f3 f2 f1 f2 f2', 'f2 f2 f2 f1 f1', 'f1 f2 f1 f1 f0')
        rows(2, 5, 'o3 o2 o1', 'o2 o1 o1')
    elif name == 'host_collar':
        # Different circumferences use their own UV runs. Follow the metal
        # itself, including the two short side clips.
        for (x, y), key in _tinted(im, colors, {'b1':'b0.5','b2':'b1.5','b3':'b2.5','b4':'b3.5','b5':'b4.5'}):
            dot(x, y, key)
        rows(1, 0, 'b2 b4 b4 b3 b2')
        rows(56, 2, 's0 b2 b4 b3 s0 b1')
        rows(56, 6, 's0 b2 b4 b3 s0 b1')
    elif name in ('golden_parachute', 'redundancy_package'):
        # Preserve the stitched lettering, folds and burgundy weave. Ivory
        # facets on the clasp; push the gold toward honey in the midtones.
        change = {'b1':'b0.5','b2':'b1.5','b3':'b2.5','b4':'b4','b5':'e5',
                  's1':'t0','s2':'s1.5','s3':'s3.5','s4':'s4.5'}
        for (x, y), key in _tinted(im, colors, change):
            dot(x, y, key)


def _tinted(im, colors, changes):
    table = {colors[k]: v for k, v in changes.items()}
    for y in range(im.height):
        for x in range(im.width):
            at = im.getpixel((x, y))
            if at[3] and at[:3] in table:
                yield (x, y), table[at[:3]]


def paint(key, im, colors, root):
    name = key.split('/')[-1][:-4]
    out = im.copy()
    pixels = out.load()

    def dot(x, y, code):
        if 0 <= x < im.width and 0 <= y < im.height:
            alpha = pixels[x, y][3]
            if alpha:
                pixels[x, y] = (*colors[code], alpha)

    for idx, (u, v, w, h, d, material) in enumerate(_PLATES.get(name, ())):
        for side, col, row, fw, fh in _box(u, v, w, h, d):
            _panel(dot, col, row, fw, fh, material, side, idx == 0)
    if name == 'mecha_modules':
        for x, y, w, h, material in _SWATCHES:
            _panel(dot, x, y, w, h, material, 'swatch')
    _wearables(name, im, colors, dot)
    return out
