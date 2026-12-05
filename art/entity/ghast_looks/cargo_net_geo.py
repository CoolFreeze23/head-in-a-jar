"""The Cargo Net: the rope net slung under a hauling Air Freight ghast, showing up to four of what it carries.
Geometry, UV layout, placeholder sheet.

    python art/entity/ghast_looks/cargo_net_geo.py          # writes cargo_net.bbmodel, its placeholder and UV map

The frame is ghast_frame's (our px, origin at the cube's bottom centre, y up, face toward -Z). The read, from below
where everyone stands: "it is carrying our stuff in a string bag". One big shape (a net bag 3 blocks across and
1.5 deep, its sides a diamond mesh you see the cargo through), one dark line (the rope collar round its mouth and the
knots at its corners), the four lines up to brass eyes on the cube's bottom corners.

Where it hangs (the tentacles decide it): the nine tentacles hang from row 15 down to 8 texels and stream back up to
0.6 rad, so nothing can hang from the belly between them. The lines leave from eyes just outside the cube's bottom
corners (x and z +-34) and run in to the bag's mouth corners (+-24, 44 px below the cube): at every depth they stay
outside the outer tentacles' sweep (x 21..29, swung back up to 0.6 rad), checked in check_lines() below.

Bones: `hooks` (the four eyes, fixed to the ghast) and `bag` (the bag, swung by GhastLooks about the cube's bottom
centre, its pivot). The lines are drawn by code from each eye to the bag's corner as it swings, in the line texture
(cargo_net_line.png, repeating); the items by the item renderer on the bag's floor.
"""
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, 'kit'))
sys.path.insert(0, HERE)
import bbkit  # noqa: E402
import ghast_frame as G  # noqa: E402

MATS = {'net': ('93763f', 160), 'rope': ('6e5532', 255), 'knot': ('4a3720', 255), 'brass': ('d99a35', 255)}
MATS.update(G.STANDIN_MATS)

EYE = 36              # the eyes' x and z (just outside the cube's corners)
MOUTH = 26            # the bag's mouth corners' x and z
SWING = 0.25          # the most the bag swings fore and aft, radians (GhastLooks clamps to it)
ROLL = 0.1            # and side to side (the tentacles' rows are not centred, so less)
MOUTH_Y = -44         # the mouth, below the cube's bottom
DEPTH = 24            # the bag's depth
FLOOR_Y = MOUTH_Y - DEPTH


def build():
    m = bbkit.Model('cargo_net', MATS, budget=2, tex_w=256, glass=('net',))
    m.bone('hooks', [0, 0, 0])
    for name, (sx, sz) in (('fa', (-1, -1)), ('fb', (1, -1)), ('ba', (-1, 1)), ('bb', (1, 1))):
        # a brass bracket under the cube's corner, its eye overhanging the corner where the line ties on
        x0, x1 = sorted((sx * (G.HALF - 4), sx * (EYE + 2)))
        z0, z1 = sorted((sz * (G.HALF - 4), sz * (EYE + 2)))
        m.box('eye_%s' % name, [x0, -2, z0], [x1, 0, z1], 'brass', 'hooks')
    m.bone('bag', [0, 0, 0])
    m.box('mesh', [-MOUTH, FLOOR_Y, -MOUTH], [MOUTH, MOUTH_Y, MOUTH], 'net', 'bag', off=('up',))
    m.box('belly', [-18, FLOOR_Y - 4, -18], [18, FLOOR_Y, 18], 'net', 'bag', off=('up',))
    # the rope collar round the mouth, a half texel outside the mesh, and a knot at each corner
    r = MOUTH + 2
    m.box('collar_n', [-r, MOUTH_Y - 2, -r], [r, MOUTH_Y, -MOUTH], 'rope', 'bag', part='collar')
    m.box('collar_s', [-r, MOUTH_Y - 2, MOUTH], [r, MOUTH_Y, r], 'rope', 'bag', part='collar')
    m.box('collar_w', [-r, MOUTH_Y - 2, -MOUTH], [-MOUTH, MOUTH_Y, MOUTH], 'rope', 'bag', part='collar')
    m.box('collar_e', [MOUTH, MOUTH_Y - 2, -MOUTH], [r, MOUTH_Y, MOUTH], 'rope', 'bag', part='collar')
    for name, (sx, sz) in (('fa', (-1, -1)), ('fb', (1, -1)), ('ba', (-1, 1)), ('bb', (1, 1))):
        x0, x1 = sorted((sx * (MOUTH - 2), sx * (MOUTH + 4)))
        z0, z1 = sorted((sz * (MOUTH - 2), sz * (MOUTH + 4)))
        m.box('knot_%s' % name, [x0, MOUTH_Y, z0], [x1, MOUTH_Y + 4, z1], 'knot', 'bag')
    G.ghast_standin(m)
    return m


def check_lines(swing=0.0, roll=0.0):
    """Every line keeps clear of every tentacle's sweep (streamed back 0.2-0.6 rad), at rest and at a swing (radians:
    pitch, then roll, about the cube's bottom centre). Returns the smallest gap in px (rope half width 1 taken off)."""
    best = 99.0
    for sx in (-1, 1):
        for sz in (-1, 1):
            a = (sx * EYE, -2.0, sz * EYE)
            by, bz = MOUTH_Y, sz * MOUTH
            y1, z1 = by * math.cos(swing) - bz * math.sin(swing), by * math.sin(swing) + bz * math.cos(swing)
            x0 = sx * MOUTH
            b = (x0 * math.cos(roll) - y1 * math.sin(roll), x0 * math.sin(roll) + y1 * math.cos(roll), z1)
            for i in range(41):
                u = i / 40
                p = [a[k] + (b[k] - a[k]) * u for k in range(3)]
                for (tx, tz), n in G.TENTACLES:
                    x, z, top = tx * G.TEXEL, tz * G.TEXEL, G.TENTACLE_Y
                    depth = top - p[1]
                    if depth < 0 or depth > n * G.TEXEL:
                        continue
                    for rot in (0.2, 0.4, 0.6):
                        zc = z + depth * math.sin(rot)
                        dx = max(abs(p[0] - x) - 4, 0)
                        dz = max(abs(p[2] - zc) - 4, 0)
                        best = min(best, max(dx, dz) - 1)
    return best


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'cargo_net.bbmodel'))
    for s, r in [(a, b) for a in (0, SWING, -SWING) for b in (0, ROLL, -ROLL)]:
        gap = check_lines(s, r)
        print('lines clear of the tentacles by %.1f px at a swing of %.2f, %.2f rad' % (gap, s, r))
        assert gap > 0, 'a line meets a tentacle'
