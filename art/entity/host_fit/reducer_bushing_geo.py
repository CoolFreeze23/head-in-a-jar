"""The Reducer Bushing (0.8.4, Downsizing): the one fitting that seats a Reduced Jar's foot in a socket built for a
full-size jar. Geometry, UV layout, placeholder sheet.

    python art/entity/host_fit/reducer_bushing_geo.py      # writes reducer_bushing.bbmodel, its placeholder and UV map

Drawn by HostFitLayer.bushing() at a host's default seat whenever the head on it is downsized and its species has no
small fitting of its own (a horse, a zombie, an iron golem, a ravager ...). One size for every socket: whatever is under
the seat was built for the Life Support Jar's 14.3 px base inside the 16 px bayonet ring, and the Reduced Jar's foot is
9 px. Without something in the gap a small jar on a big body reads as a rendering bug; with it, it reads as Facilities
making do: a stepped collar, brass where it sits in the socket and blued steel where it grips the jar.

Frame: our px, y up, the jar's base centre at the origin, its front toward -Z (the seat's frame). What it sits among:
- the Reduced Jar (JarModel.reduced()): base plate 9 x 9 at y 0..1, glass 8 x 8 from y 1 to 8, the head in it from
  about y 1.2;
- the bayonet ring (CollarRing, drawn round every fitted jar that has no 'none' collar): 16 x 16, a 1 px wall, from
  y -0.5 to 1.5, its lugs outside x 8..9 at y 0..1; it twists a quarter turn as the jar seats (the bushing does not:
  it is fixed in the socket and the jar turns in it);
- the fitting's own top under the seat (y 0 and down).

The bushing, built on the ring's half-pixel grid in y so its steps line up with the ring's top. It steps 16 (the ring)
to 13 to 11 to the jar's 8 of glass, so its outline says "reducer", in brass with lit tops (never the jar's dark steel
base, or the jar would sit on a black slab), with black between the steps:
- `flange`: blued steel, 15 x 15 with a 9 x 9 bore, y -0.5..0.5. It fills the socket under everything: its outer faces
  (x, z = +-7.5) lie inside the ring's wall, so with the ring drawn only a half-pixel line of its top shows, black,
  between the ring and the step; on a ringless fitting it shows whole. The jar's foot stands in its bore.
- `step`: brass, 13 x 13 with the bore, y 0.5..1.5: its top level with the ring's top, a pixel of it showing round the
  boss.
- `boss`: brass, 11 x 11 with the bore, y 1.5..2.5: a 1 px wall round the jar, a pixel proud of the ring, half a pixel
  clear of the glass, so a black gap shows round the jar where it is gripped.
- `bolt_*`: four blued steel cap screws with bright heads on the step's corners (y 1.5..2.5), clear of the boss: the
  one bright pixel each that is still there at night.
Nothing lies in the ring's planes (x, z = +-7, +-8; y -0.5, 1.5 except the step's top, which meets the ring's top
edge to edge, never over it) and nothing is flush and same-facing with the jar. The screws' outer faces continue the
step's (the check warns of four flush joints); the change from brass to bright steel marks the joint.

Bones: one, `bushing`, fixed.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'brass': ('d99a35', 255), 'steel': ('42464f', 255), 'bolt': ('a1a7af', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}

BORE = 4.5            # the Reduced Jar's foot: 9 x 9
FLANGE = (7.5, -0.5, 0.5)   # half width, bottom, top
STEP = (6.5, 0.5, 1.5)
BOSS = (5.5, 1.5, 2.5)


def square_ring(m, name, half, bore, y0, y1, mat, parent):
    """A square ring of four bars (front and back full width, the sides between them)."""
    m.box(name + '_n', [-half, y0, -half], [half, y1, -bore], mat, parent, part=name)
    m.box(name + '_s', [-half, y0, bore], [half, y1, half], mat, parent, part=name)
    m.box(name + '_w', [-half, y0, -bore], [-bore, y1, bore], mat, parent, part=name)
    m.box(name + '_e', [bore, y0, -bore], [half, y1, bore], mat, parent, part=name)


def build():
    m = bbkit.Model('reducer_bushing', MATS, budget=1, tex_w=64, glass=('glass_s',))
    m.bone('bushing', [0, 0, 0])
    square_ring(m, 'flange', FLANGE[0], BORE, FLANGE[1], FLANGE[2], 'steel', 'bushing')
    square_ring(m, 'step', STEP[0], BORE, STEP[1], STEP[2], 'brass', 'bushing')
    square_ring(m, 'boss', BOSS[0], BORE, BOSS[1], BOSS[2], 'brass', 'bushing')
    for sx, sz, n in ((-1, -1, 'nw'), (1, -1, 'ne'), (-1, 1, 'sw'), (1, 1, 'se')):
        x0, x1 = sorted((sx * BOSS[0], sx * STEP[0]))
        z0, z1 = sorted((sz * BOSS[0], sz * STEP[0]))
        m.box('bolt_' + n, [x0, STEP[2], z0], [x1, STEP[2] + 1, z1], 'bolt', 'bushing', part='bolts')
    # stand-ins for the review renders: the bayonet ring, the Reduced Jar and a fitting's top under the seat
    m.group('standin_ring', None)
    m.box('sr_n', [-8, -0.5, -8], [8, 1.5, -7], 'standi', 'standin_ring')
    m.box('sr_s', [-8, -0.5, 7], [8, 1.5, 8], 'standi', 'standin_ring')
    m.box('sr_w', [-8, -0.5, -7], [-7, 1.5, 7], 'standi', 'standin_ring')
    m.box('sr_e', [7, -0.5, -7], [8, 1.5, 7], 'standi', 'standin_ring')
    m.group('standin_jar', None)
    m.box('sj_base', [-4.5, 0, -4.5], [4.5, 1, 4.5], 'stand', 'standin_jar')
    m.box('sj_glass', [-4, 1, -4], [4, 8, 4], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-4.5, 8, -4.5], [4.5, 9, 4.5], 'stand', 'standin_jar')
    m.group('standin_plate', None)
    m.box('sp_plate', [-7, -1.5, -7], [7, -0.5, 7], 'standi', 'standin_plate')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'reducer_bushing.bbmodel'))
