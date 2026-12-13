"""Mirrored tack and pixel treatments shared by the Stables fittings. Units are model pixels."""


def pair(m, bone, part, lo, hi, material, group=None):
    """Mirrored boxes. The material is the placeholder. The first word determines the face treatment."""
    for side, k in (('l', 1), ('r', -1)):
        m.box('kit_' + part + '_' + bone + '_' + side, [k * lo[0], *lo[1:]], [k * hi[0], *hi[1:]],
              material, bone, part=group or bone + '_' + part)


def buckle(m, bone, w, y, z):
    """Low iron frame over the girth with a solid brass stud."""
    pair(m, bone, 'iron', (w, y - 2, z - 2), (w + 1, y + 2, z + 2), 'steel')
    pair(m, bone, 'pin', (w + 1, y - 1, z - 1), (w + 2, y + 1, z + 1), 'brass')


def chest(m, bone, d, back, small=False):
    """Join the ends of the breast strap to the girth and fasten at the chest."""
    w, front = d['w'], d['front'] - d['seat']
    cy = back - (2 if small else 3)
    g = d['girth'] - d['seat']
    pair(m, bone, 'strap', (w, cy - 1, front - 1), (w + 1, cy + 1, g), 'leather', bone + '_girth')
    buckle(m, bone, w + 1, cy, g + .5)
    m.box('kit_clasp_' + bone, [-1.5, cy - 1.5, front - 2], [1.5, cy + 1.5, front - 1], 'brass', bone)


def finish(P, S):
    """Give the buckles raised edges, dark recesses and a brass tongue."""
    for n in S.names('kit_'):
        part = n.split('_')[1]
        for f in S.faces(n):
            if part in ('strap', 'flap', 'cushion'):
                field, light, dark = 'm1', 'm2', 'm0'
            elif part in ('pin', 'clasp', 'rim'):
                field, light, dark = 'b3', 'b4', 'b1'
            else:
                field, light, dark = 's2', 's4', 's0'
            f.fill(light if f.side == 'up' else dark if f.side == 'down' else field)
            if f.side not in P.SIDES:
                continue
            if f.H >= 2:
                f.row(0, light)
                f.row(f.H - 1, dark)
            if part in ('strap', 'flap', 'cushion'):
                if f.H >= 3:
                    for x in range(1, f.W - 1, 2):
                        f.put(x, 1, 'm3')
                elif f.W > 2:
                    for x in range(1, f.W - 1, 2):
                        f.put(x, 0, 'm1')
            elif part == 'clasp' and f.W >= 3:
                f.col(0, 'b2')
                f.put(0, 0, 'b5')
                f.put(f.W - 1, 0, 'b3')
                f.put(f.W // 2, f.H // 2, 'm0')
            elif part == 'iron' and f.W >= 3 and f.H >= 3:
                f.col(0, 's1')
                f.col(f.W - 1, 's1')
                f.put(0, 0, 's5')
                f.put(f.W - 1, f.H - 1, 's3')
            elif part == 'rim' and f.W >= 4:
                f.put(1, 0, 'b5')
                f.put(f.W - 2, 0, 'b5')
