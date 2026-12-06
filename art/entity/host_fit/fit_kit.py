"""The Host Fit's shared kit: turns a fitting placed in a creature's MODEL space at rest into a species' entry for
fit_table.py (which writes `assets/headinajar/host_fit/<species>.json`; see that file and HostFit.java for each key).

Each family's script (art/entity/host_fit/<family>/fit_<family>.py) builds its species with `entry(...)` and exports
`FITS = dict(entries)` and `FITTINGS` (its models' names, each `<family>/<name>.bbmodel` beside it); fit_table.py and
tools/gen_p48_hostfit.py pick every family up by itself.

Model space at rest: px, y down, the front is -z, x to the creature's left (the space vanilla's model parts are built
in, before the renderer flips it), as art/entity/lanyard/fit_table.py places the lanyard. Positions given there are
moved into the named bone's own space with the bone chains of art/entity/lanyard/vanilla_bones.py, or with the chains a
family script adds (`bones=`, for creatures that file has not got).

How a bone is reached (`access=`, as fit_table.ACCESS): 'root' (HierarchicalModel.root(), the path below it),
'root_child' (the root's child "root"; the path drops "root/"), or ('fields', {first path part: Java field name}).
"""
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(ROOT, 'art', 'entity', 'lanyard'))
from vanilla_bones import BONES  # noqa: E402

# how each species' model parts are reached from the Java model (the staff fit's table: 'root', 'root_child' or fields)
_spec = __import__('importlib.util').util.spec_from_file_location('lanyard_fit_table', os.path.join(ROOT, 'art', 'entity', 'lanyard', 'fit_table.py'))
_lanyard = __import__('importlib.util').util.module_from_spec(_spec)
_spec.loader.exec_module(_lanyard)
ACCESS = {k: v[0] for k, v in _lanyard.ACCESS.items()}


def _mul(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(4)) for j in range(4)] for i in range(4)]


def _t(x, y, z):
    return [[1, 0, 0, x], [0, 1, 0, y], [0, 0, 1, z], [0, 0, 0, 1]]


def _rx(d):
    c, s = math.cos(math.radians(d)), math.sin(math.radians(d))
    return [[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1]]


def _ry(d):
    c, s = math.cos(math.radians(d)), math.sin(math.radians(d))
    return [[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1]]


def _rz(d):
    c, s = math.cos(math.radians(d)), math.sin(math.radians(d))
    return [[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]]


def rot(r):
    """ZYX like ModelPart.translateAndRotate: R = Rz Ry Rx (x applied first)."""
    return _mul(_rz(r[2]), _mul(_ry(r[1]), _rx(r[0])))


def _inv(m):
    r = [[m[j][i] for j in range(3)] for i in range(3)]
    t = [-sum(r[i][k] * m[k][3] for k in range(3)) for i in range(3)]
    return [r[0] + [t[0]], r[1] + [t[1]], r[2] + [t[2]], [0, 0, 0, 1]]


def _euler(m):
    b = math.asin(max(-1.0, min(1.0, -m[2][0])))
    a = math.atan2(m[2][1], m[2][2])
    c = math.atan2(m[1][0], m[0][0])
    return [math.degrees(a), math.degrees(b), math.degrees(c)]


def _r(v, n=3):
    return [0.0 if round(x, n) == 0 else round(x, n) for x in v]


def chain(species, path, bones=None):
    table = (bones or {}).get(species) or BONES.get(species)
    if table is None or path not in table:
        raise KeyError(f'no rest chain for {species} {path}: add it to the family script\'s bones')
    return table[path]


def bone_matrix(species, path, bones=None):
    m = _t(0, 0, 0)
    for x, y, z, rx, ry, rz in chain(species, path, bones):
        m = _mul(m, _mul(_t(x, y, z), rot((rx, ry, rz))))
    return m


def bone_ref(access, path):
    if access == 'root':
        return {'field': 'root', 'path': path}
    if access == 'root_child':
        assert path.startswith('root/'), path
        return {'field': 'root', 'path': path[5:]}
    fields = access[1]
    first, _, rest = path.partition('/')
    return {'field': fields[first], 'path': rest}


def frame(species, access, path, at, r=(0, 0, 0), bones=None):
    """A frame given in model space at rest as {bone, at, rot} in the bone's own space."""
    f = _mul(_t(*at), rot(r))
    local = _mul(_inv(bone_matrix(species, path, bones)), f)
    return {'bone': bone_ref(access, path), 'at': _r([local[0][3], local[1][3], local[2][3]]), 'rot': _r(_euler(local), 2)}


def fit(species, seat, pieces=(), hide=(), access=None, bones=None, collar='ring', head=True, render_scale=1.0, size=None):
    """One species' fit, as fit_table's FITS functions return it.
    seat: dict(path=bone path, at=model-space px of the jar's base centre, rot=model-space degrees of the jar's frame
          ((0, 0, 0): standing upright, its front the creature's front), upright=0..1, scale=1).
    pieces: [dict(geo=name, texture=name (default: the geo's), bones=[geo bone names] or None for all, path=bone path,
          at=model-space px of the model's origin, rot=model-space degrees)]: a GeckoLib model built y up, front -Z.
    hide: bone paths left out while it is a host (besides its head part, unless head=False).
    collar: 'ring' (the bayonet ring round the jar) or 'none' (the fitting holds it).
    render_scale: the renderer's own scale of the model (a ghast's 4.5, a horse's 1.1), for the host file's neck.
    size: 'reduced' for a downsized head's small fitting (a small body's, round the Reduced Jar's own foot); it carries
          no seat scale at all: the jar is small because the head is. A piece with seat=True is drawn in the seat's own
          frame (rigid, at the jar's size, its origin the jar's base centre, built y up): its path, at and rot are not used.
    The neck: the seat at rest in the host's frame, blocks (x the creature's left, y over the feet, z forward).
    """
    access = access or ACCESS[species]
    s = frame(species, access, seat['path'], seat['at'], seat.get('rot', (0, 0, 0)), bones)
    if seat.get('upright', 0):
        s['upright'] = seat['upright']
    if size is not None:
        assert size == 'reduced', '%s: size %s' % (species, size)
        assert 'scale' not in seat, '%s: a reduced fit carries no seat scale' % species
    if seat.get('scale', 1) != 1:
        # the head in its jar is always 1:1: a fitting carries a full-size jar, it never shrinks it
        assert seat['scale'] >= 1, '%s: seat scale below 1' % species
        s['scale'] = seat['scale']
    out = {'hide': [bone_ref(access, h) for h in hide], 'seat': s, 'collar': collar, 'pieces': []}
    for p in pieces:
        piece = {'geo': p['geo'], 'texture': p.get('texture', p['geo'])}
        if p.get('bones') is not None:
            piece['bones'] = list(p['bones'])
        if p.get('seat'):
            piece['seat'] = True
        else:
            piece.update(frame(species, access, p['path'], p['at'], p.get('rot', (0, 0, 0)), bones))
        out['pieces'].append(piece)
    if size is not None:
        out['size'] = size
    if not head:
        out['head'] = False
    x, y, z = seat['at']
    k = render_scale / 16.0
    out['neck'] = _r([x * k, (24 - y) * k, -z * k], 4)
    return out


def entry(species, entity=None, **kw):
    """(species, (entity id, make)) for a family's FITS."""
    return species, (entity or 'minecraft:' + species, lambda: fit(species, **kw))
