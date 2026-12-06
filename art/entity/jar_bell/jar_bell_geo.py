"""The Overflow Bells (0.8.4, big heads at true size): a painter's and reviewer's copy of the game's two models.

    python art/entity/jar_bell/jar_bell_geo.py      # writes jar_bell_s/m.bbmodel, their placeholders and UV maps

The game draws the bells from client/JarModel.bell(n) (vanilla ModelParts, 256x256 sheets), n = 16, 24 px of room
(Bell S, M: one block, one and a half; there is no Bell L, see client/JarModel). That method is the source of the cubes and their UV offsets; this script
reads its boxes from the Java and works them out for each n, so the two can never disagree. Blockbench's frame is the
one the bell is drawn in once JarRenderer has flipped the model (scale -1, -1, 1): x_bb = -x, y_bb = 24 - y, z_bb = z.

A bell, from the ground up: a steel collar n+6 across, 3 tall (y 0..3; the head's neck stands on its top), n+2 of
glass on it (y 3..n+5), a 1 x 1 steel post up each corner outside the glass (1 px in from the collar's edge), a lid n+6 across (y n+5..n+6) and the jar's
copper valve on it, 4 x 2 (to y n+8). The saline: 1 px in from the glass, from the collar to 1 px under the glass's top.
The head inside (a stand-in) is the biggest the bell takes: n+0.5 across and tall, standing on the collar.

The glass and the saline are drawn translucent; their bottoms lie flush on the collar and the glass's top under the
lid: those faces are left out of the face checks and painted clear.
"""
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

JAVA = os.path.join(ROOT, 'src', 'main', 'java', 'com', 'coolfreeze23', 'headinajar', 'client', 'JarModel.java')
MATS = {'steel': ('7b818b', 255), 'copper': ('b4613c', 255), 'glass': ('c8f1fa', 90), 'saline': ('48c578', 105),
        'stand': ('eba688', 255)}
SIZES = {'s': 16, 'm': 24}
NAMES = {'collar': ('collar', 'steel'), 'lid': ('lid', 'steel'), 'valve': ('valve', 'copper'),
         'post, back left': ('post_bl', 'steel'), 'post, back right': ('post_br', 'steel'),
         'post, front left': ('post_fl', 'steel'), 'post, front right': ('post_fr', 'steel')}


def _num(s, env):
    s = re.sub(r'(\d)f\b', r'\1', s.strip())
    return float(eval(s, {}, dict(env)))  # the Java's own arithmetic, with n and its c, g and top


def cubes(n):
    """[(name, material, (u, v), from, to)] of JarModel.bell(n), in Blockbench's frame."""
    src = open(JAVA, encoding='utf-8').read()
    body = src[src.index('public static LayerDefinition bell(int n)'):]
    body = body[:body.index('\n    }\n')]
    env = {'n': n}
    m = re.search(r'float c = ([^,]+), g = ([^,]+), top = ([^;]+);', body)
    env['c'] = _num(m.group(1), env)
    env['g'] = _num(m.group(2), env)
    env['top'] = _num(m.group(3), env)
    out = []
    for pname, chain in re.findall(r'addOrReplaceChild\("(\w+)", CubeListBuilder\.create\(\)(.*?)PartPose', body, re.S):
        for mm in re.finditer(r'\.texOffs\((\d+), (\d+)\)\.addBox\(([^\n]*?)\)[,)]?\s*(?://\s*([^\n]+))?\n', chain):
            u, v = int(mm.group(1)), int(mm.group(2))
            x, y, z, w, h, d = [_num(a, env) for a in mm.group(3).split(',')]
            if pname == 'frame':
                name, mat = NAMES[mm.group(4).strip()]
            else:
                name, mat = pname, ('saline' if pname == 'fluid' else 'glass')
            out.append((name, mat, (u, v), (-(x + w), 24 - (y + h), z), (-x, 24 - y, z + d)))
    return out


def build(n, key):
    m = bbkit.Model('jar_bell_' + key, MATS, budget=0, tex_w=256, glass=('glass', 'saline'))
    offs = {}
    for name, mat, uv, f, t in cubes(n):
        m.box(name, list(f), list(t), mat)
        offs[name] = uv
    m.group('standin_head', None)
    hh = n + 0.5
    m.box('sh_head', [-hh / 2, 3, -hh / 2], [hh / 2, 3 + hh, hh / 2], 'stand', 'standin_head')
    return m, offs


def write(n, key, path):
    m, offs = build(n, key)
    m.check(exempt=('glass', 'fluid'))
    cs = [c for c in m.cubes if not m.is_standin(c[4])]
    si = [c for c in m.cubes if m.is_standin(c[4])]
    png = os.path.splitext(path)[0] + '_placeholder.png'
    bbkit.draw(cs, offs, png, 256, 256, m.mats)
    bbkit.draw_uvmap(cs, offs, png, os.path.splitext(path)[0] + '_uv.png', scale=4)
    s_offs, s_h = bbkit.pack(si, 256, m.order)
    allo = dict(offs)
    allo.update(s_offs)
    standins = (bbkit.draw(si, s_offs, None, 256, max(s_h, 256), m.mats), (256, max(s_h, 256)))
    bbkit.build(path, m, allo, png, (256, 256), True, 'auto', standins)
    return m


if __name__ == '__main__':
    for key, n in SIZES.items():
        write(n, key, os.path.join(HERE, 'jar_bell_%s.bbmodel' % key))
