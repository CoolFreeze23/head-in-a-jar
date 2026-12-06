"""The Reduced Jar (0.8.4, Downsizing): a painter's and reviewer's copy of the game's model, for its UV sheet.

    python art/entity/jar_reduced/jar_reduced_geo.py      # writes jar_reduced.bbmodel, its placeholder and UV map

The game draws the Reduced Jar from client/JarModel.reduced() (vanilla ModelParts, 64x64 sheet); that method is the
source of the cubes and their UV offsets, and this script reads them from it, so the two can never disagree. It turns
them into Blockbench's frame (y up, the base's underside at y 0, the front -Z), which is the frame the jar is drawn in
once JarRenderer has flipped the model (scale -1, -1, 1): x_bb = -x, y_bb = 24 - y, z_bb = z.

The jar: a 9 x 9 steel base plate (y 0..1), 8 x 7 x 8 of glass on it (y 1..8), a 9 x 9 lid (y 8..9) and a 2 x 2 valve
(y 9..10, so 10 px to the valve's top); a 1 x 4 side pipe each side (y 2..6), a 2 x 1 status light on the back
(z 4..5, y 1..2); the saline 7 x 5 x 7 (y 1..6). The charge lamp (JarLife, its own texture) lies on the lid's top at
its front left (x -4.5..-2.5, z -4.5..-2.5), and is drawn here as a stand-in so the paint keeps clear of it. The head
inside (a stand-in) is the player's head at 0.6: 4.8 px, its neck 1.2 px over the base's underside.

The glass and the saline are drawn translucent, and their bottoms (and the glass's top) lie flush on the base and
under the lid: those faces are left out of the face checks and painted clear.
"""
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

JAVA = os.path.join(ROOT, 'src', 'main', 'java', 'com', 'coolfreeze23', 'headinajar', 'client', 'JarModel.java')
MATS = {'steel': ('7b818b', 255), 'copper': ('b4613c', 255), 'light': ('6ad884', 255),
        'glass': ('c8f1fa', 90), 'saline': ('48c578', 105), 'stand': ('eba688', 255), 'standi': ('23a04a', 255)}
# each cube of reduced(), by its comment in the Java, and its material
NAMES = {'base plate': ('base', 'steel'), 'lid': ('lid', 'steel'), 'valve': ('valve', 'copper'),
         'side pipe, right': ('pipe_right', 'steel'), 'side pipe, left': ('pipe_left', 'steel'),
         'status light': ('light', 'light')}


def _num(s, consts):
    s = s.strip().rstrip('f')
    for k, v in consts.items():
        s = s.replace(k, repr(v))
    return float(eval(s, {}, {}))  # the Java's own arithmetic (23 - REDUCED_SALINE_TOP)


def cubes():
    """[(name, material, (u, v), from, to)] of JarModel.reduced(), in Blockbench's frame."""
    src = open(JAVA, encoding='utf-8').read()
    consts = {'REDUCED_SALINE_TOP': float(re.search(r'REDUCED_SALINE_TOP = ([\d.]+)f', src).group(1))}
    body = src[src.index('public static LayerDefinition reduced()'):]
    body = body[:body.index('\n    }\n')]
    out = []
    for part in re.findall(r'addOrReplaceChild\("(\w+)", CubeListBuilder\.create\(\)(.*?)PartPose', body, re.S):
        pname, chain = part
        for m in re.finditer(r'\.texOffs\((\d+), (\d+)\)\.addBox\(([^)]*)\)[,)]?\s*(?://\s*([^\n(]+))?', chain):
            u, v = int(m.group(1)), int(m.group(2))
            x, y, z, w, h, d = [_num(a, consts) for a in m.group(3).split(',')]
            if pname == 'frame':
                label = m.group(4).strip()
                label = next(k for k in NAMES if label.startswith(k))
                name, mat = NAMES[label]
            else:
                name, mat = pname, ('saline' if pname == 'fluid' else 'glass')
            f = (-(x + w), 24 - (y + h), z)
            t = (-x, 24 - y, z + d)
            out.append((name, mat, (u, v), f, t))
    return out


def build():
    m = bbkit.Model('jar_reduced', MATS, budget=0, tex_w=64, glass=('glass', 'saline'))
    offs = {}
    for name, mat, uv, f, t in cubes():
        m.box(name, list(f), list(t), mat)
        offs[name] = uv
    m.group('standin_lamp', None)
    m.box('sl_lamp', [-4.5, 9, -4.5], [-2.5, 9.1, -2.5], 'standi', 'standin_lamp')
    m.group('standin_head', None)
    m.box('sh_head', [-2.4, 1.2, -2.4], [2.4, 6.0, 2.4], 'stand', 'standin_head')
    return m, offs


def write(path):
    m, offs = build()
    # the jar's own glass and saline lie flush on the base and under the lid (translucent, their flush faces clear)
    m.check(exempt=('glass', 'fluid'))
    cs = [c for c in m.cubes if not m.is_standin(c[4])]
    si = [c for c in m.cubes if m.is_standin(c[4])]
    png = os.path.splitext(path)[0] + '_placeholder.png'
    bbkit.draw(cs, offs, png, 64, 64, m.mats)
    bbkit.draw_uvmap(cs, offs, png, os.path.splitext(path)[0] + '_uv.png', scale=8)
    s_offs, s_h = bbkit.pack(si, 64, m.order)
    allo = dict(offs)
    allo.update(s_offs)
    standins = (bbkit.draw(si, s_offs, None, 64, max(s_h, 64), m.mats), (64, max(s_h, 64)))
    bbkit.build(path, m, allo, png, (64, 64), True, 'auto', standins)
    return m


if __name__ == '__main__':
    write(os.path.join(HERE, 'jar_reduced.bbmodel'))
