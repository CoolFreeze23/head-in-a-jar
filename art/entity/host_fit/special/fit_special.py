"""The Special Cases: how the company fits a jar to the wet, the winged and the odd (fit_table.py picks this up).

Every number is in the creature's model space at rest (px, y down, front -z, x the creature's left); each fitting's
own script (special_*_geo.py) has its model's numbers and the read. All of them hold the jar themselves (no collar).

- spider, cave spider: the Arachnid Annexe on the thorax (`body0`), the jar where the head was. The cave spider's
  renderer draws it at 0.7 and the jar is never shrunk with it, so it wears the annexe's larger issue, built round a
  full-size jar.
- squid, glow squid: the Marine Wing mantle seal on the top of the mantle (`body`).
- dolphin: the Marine Wing hull where the head was, on `body`.
- phantom: the Night Shift harness on the back (`body`).
- bat: the Night Shift carrier where the head was (on `head`, so it hangs as the head hangs), the jar on a mast.
- creeper: the blast collar on the shoulders (`body`), with shorter rails for the Reduced Jar at the same height.
- blaze: the heat ring on the model's root, over the turning rods.
- breeze: the tether cage on the head's place (`body/head`), sat down into the top of the wind.
- frog, turtle: saddles on the back (`root/body`, `body`), wider than the creature.
- strider: the insulator on the top of the body.
(The ghasts moved to the Aerial Survey Division in 0.8.4: art/entity/host_fit/aerial/.)
- A downsized head (`<species>.reduced`) on the cave spider, frog and turtle: the first cuts brought back round
  the Reduced Jar (special_*_small): the carrier where the first cut's was, and a cup round the jar's own 9 x 9 foot
  drawn in the seat's frame (at the jar's size on the cave spider's 0.7 too). No seat scale: the jar is small because
  the head is. A downsized head on a bat wears the Echolocation Department's Sonar Dome (echolocation/).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.normpath(os.path.join(HERE, '..')))
import fit_kit  # noqa: E402

FITTINGS = ('special_annexe', 'special_mantle', 'special_hull', 'special_harness', 'special_cradle',
            'special_blast_collar', 'special_heat_ring', 'special_cage', 'special_frog_saddle', 'special_turtle_saddle',
            'special_insulator', 'special_annexe_cave', 'special_annexe_small',
            'special_frog_saddle_small', 'special_turtle_saddle_small', 'special_blast_collar_small')

_REST = [0, 0, 0, 0, 0, 0]

# rest chains the lanyard's table has not got (vanilla 1.21.1 model parts, px, y down)
BONES = {
    'spider': {'body0': [[0, 15, 0, 0, 0, 0]]},
    'cave_spider': {'body0': [[0, 15, 0, 0, 0, 0]]},
    'creeper': {'body': [[0, 6, 0, 0, 0, 0]]},
    'blaze': {'': [_REST]},
    'breeze': {'body/head': [_REST, [0, 4, 0, 0, 0, 0]]},
    'bat': {'head': [[0, 17, 0, 0, 0, 0]], 'body': [[0, 17, 0, 0, 0, 0]]},
}


def _bones(species):
    out = dict(fit_kit.BONES.get(species, {}))
    out.update(BONES.get(species, {}))
    return {species: out}


def _model(species, path, local):
    """A point given in a bone's own space at rest, in model space; and the bone's rest turn."""
    m = fit_kit.bone_matrix(species, path, _bones(species))
    p = [sum(m[i][k] * local[k] for k in range(3)) + m[i][3] for i in range(3)]
    return [round(v, 4) for v in p], [round(v, 4) for v in fit_kit._euler(m)]


def _entry(species, entity=None, neck=None, **kw):
    """fit_kit.entry with this family's chains; `neck(fit)` corrects the neck for a renderer that moves the model."""
    kw.setdefault('bones', _bones(species))
    kw.setdefault('collar', 'none')
    name, (ent, make) = fit_kit.entry(species, entity, **kw)
    if neck is None:
        return name, (ent, make)

    def fixed():
        f = make()
        f['neck'] = fit_kit._r(neck(f), 4)
        return f
    return name, (ent, fixed)


def _piece(geo, path, at, rot=(0, 0, 0), bones=None):
    p = dict(geo=geo, path=path, at=at, rot=rot)
    if bones is not None:
        p['bones'] = bones
    return p


def _spider(species, fitting, scale):
    # the jar's base on the annexe's saddle, over where the head met the thorax
    at = (0, 10, -3)
    return _entry(species, access='root', seat=dict(path='body0', at=at),
                  pieces=[_piece(fitting, 'body0', at)], render_scale=scale)


def _squid(species):
    # SquidRenderer.setupRotations moves the model up half a block, turns it, and down 1.2: at rest 0.7 lower than the
    # model's own feet line
    at = (0, -1, 0)
    return _entry(species, seat=dict(path='body', at=at),
                  pieces=[_piece('special_mantle', 'body', (0, 0, 0))],
                  neck=lambda f: [0, (24 - at[1]) / 16.0 - 0.7, 0])


def _phantom():
    # the harness's origin on the middle of the back, in the body's (pitched) frame; the jar's base 3 px over it
    origin, rot = _model('phantom', 'body', (-0.5, -2, -3.5))
    at, _ = _model('phantom', 'body', (-0.5, -5, -3.5))

    # PhantomRenderer.scale: after the flip, up 1.3125 and back 0.1875 (size 0)
    def neck(_f):
        return [at[0] / 16.0, (3 - at[1]) / 16.0, -(at[2] + 3) / 16.0]
    return _entry('phantom', seat=dict(path='body', at=at, rot=rot),
                  pieces=[_piece('special_harness', 'body', origin, rot)], neck=neck)


FITS = dict([
    _spider('spider', 'special_annexe', 1.0),
    _spider('cave_spider', 'special_annexe_cave', 0.7),
    _squid('squid'),
    _squid('glow_squid'),
    _entry('dolphin', seat=dict(path='body', at=(0, 14, -7)),
           pieces=[_piece('special_hull', 'body', (0, 14, -7))]),
    _phantom(),
    # the jar's base on the carrier's tray, 4 px over the head's pivot
    _entry('bat', access='root', seat=dict(path='head', at=(0, 13, 0)),
           pieces=[_piece('special_cradle', 'head', (0, 13, 0), bones=['cup']),
                   _piece('special_cradle', 'body', (0, 13, 0), bones=['band'])]),
    _entry('creeper', access='root', seat=dict(path='body', at=(0, 5, 0)),
           pieces=[_piece('special_blast_collar', 'body', (0, 6, 0))]),
    _entry('blaze', seat=dict(path='', at=(0, 0, 0)), pieces=[_piece('special_heat_ring', '', (0, 0, 0))]),
    _entry('breeze', access='root', seat=dict(path='body/head', at=(0, 4, 0)),
           pieces=[_piece('special_cage', 'body/head', (0, 4, 0))]),
    _entry('frog', seat=dict(path='root/body', at=(0, 19, 0.5)),
           pieces=[_piece('special_frog_saddle', 'root/body', (0, 19, 0.5))]),
    _entry('turtle', seat=dict(path='body', at=(0, 14, 3)),
           pieces=[_piece('special_turtle_saddle', 'body', (0, 14, 3))]),
    _entry('strider', seat=dict(path='body', at=(0, -7, 0)),
           pieces=[_piece('special_insulator', 'body', (0, -7, 0))]),
])


# The blast collar's shoulders and catches move together in the seat's frame.
_name, _made = _entry('creeper', access='root', size='reduced', seat=dict(path='body', at=(0, 5, 0)),
                      pieces=[dict(geo='special_blast_collar_small', seat=True)])
FITS[_name + '.reduced'] = _made


def _small(species, geo, seat, carriers, **kw):
    """A downsized head's fit: the first cut's carrier (`carriers`: [(bone of the model, path)]) at the seat, the cup in
    the seat's own frame."""
    path, at = seat
    pieces = [_piece(geo, p, at, bones=[b]) for b, p in carriers]
    pieces.append(dict(geo=geo, bones=['socket'], seat=True))
    name, made = _entry(species, seat=dict(path=path, at=at), pieces=pieces, size='reduced', **kw)
    return name + '.reduced', made


# each a pixel over where the first cut's jar stood (the cup's floor), on the first cut's carrier
FITS.update([
    _small('cave_spider', 'special_annexe_small', ('body0', (0, 9, -3)), [('annexe', 'body0')], access='root',
           render_scale=0.7),
    _small('frog', 'special_frog_saddle_small', ('root/body', (0, 18, 0.5)), [('saddle', 'root/body')]),
    _small('turtle', 'special_turtle_saddle_small', ('body', (0, 13, 3)), [('saddle', 'body')]),
])
