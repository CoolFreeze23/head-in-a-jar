"""The host fittings' table: how the company fits a jar to each species' body. Writes
`assets/headinajar/host_fit/<species>.json` (never edited by hand); tools/gen_data.py writes them through here too.

    python art/entity/host_fit/fit_table.py            # writes every file
    python art/entity/host_fit/fit_table.py --check    # rebuilds in memory and compares with the files

The file format (read by client/hostfit/HostFit.java), every number in model px in the named bone's own space (y down,
the front toward -z, as vanilla's model parts are built), bones named as the staff fit names them (`field`: a model
field, or `root` for the model's root; `path`: child names below it):
- `hide`: bones hidden while the creature is a host, besides its head part;
- `seat`: `{bone, at, rot}`, the jar's base centre and its turn (degrees, applied Z, Y, X as a model part's): the jar
  is drawn in that bone's frame, so it moves as the bone does;
- `collar`: `ring` (the bayonet ring round the jar's base, as on every host before) or `none` (the fitting holds it);
- `pieces`: `[{geo, texture, bones, bone, at, rot}]`: a GeckoLib model from art/entity/host_fit/ (geometry exported by
  the generator, sheet by paint_host_fit.py), the named bones of it drawn in that bone's frame, the model's own origin
  at `at`. The models are built y up with their front toward -Z; the layer turns them into the model's space.
- variants: a species' alternative fit is another entry (its name `<species>.<variant>`, the same entity) with
  `variant` and `alternative: True`; the default names its `variant` too. The player picks in the client config
  (Config.HOST_FIT_VARIANTS lists them). An alternative's neck is not the host file's: the server seats the rider by the
  default's.
- optional: in `seat`, `upright` (0-1, how much of its rest angle the jar keeps as the bone tips) and `scale` (never
  below 1: the head in its jar is always 1:1; the renderer's own scale never stretches the seat); `head: false` (the
  head part left on, only `hide` hidden: a horse keeps its neck).
- sizes (0.8.4, Downsizing): a downsized head's small fitting is another entry (`<species>.reduced`, and
  `<species>.reduced.<variant>` for an alternative) with `size: reduced`. It carries no seat `scale` at all: the
  Reduced Jar is small because the head in it is. Its pieces may say `seat: true` (drawn in the seat's own frame, at the
  jar's own size: the socket round the Reduced Jar's 9 x 9 foot, in whole pixels on any body).

The families' fittings each have a folder here (`<family>/fit_<family>.py`, built with fit_kit.py), exporting `FITS`
in the same form; they are added to the table below.

Each species also says the neck its host file must have (`neck`, blocks over the feet, the host's frame: x right,
y up, z forward): the seat at rest, so the server's riding position, the eye and the cut's effects agree with the
drawing. `check_necks()` compares them with the host files.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources')
OUT = 'assets/headinajar/host_fit'
FORMAT = 1


def _nautilus():
    """The Shell Mount (nautilus_mount_geo.py has the model's numbers and the read).

    The nautilus model (vanilla 26.2 NautilusModel, the supplier's the same): `root` at (0, 29, -6) is what the model's
    root() gives, `shell` at (0, -13, 5) under it, `body` (the tentacles and mouths: the head) at (0, -8.5, 12.3).
    The crown (the shell's upper box top, x -7..7, z -7..9 of the shell) has its centre at (0, -10, 1) in the shell's
    space; the mount's origin goes there. The jar stands on the saddle, 1 px up: (0, -11, 1). In the body's space the
    crown is at (0, -10 - 4.5, 1 - 7.3): the body sits 4.5 px down and 7.3 px back of the shell's origin.
    """
    shell = {'field': 'root', 'path': 'shell'}
    body = {'field': 'root', 'path': 'body'}
    crown = [0, -10, 1]
    return {
        'hide': [body],
        'seat': {'bone': shell, 'at': [0, crown[1] - 1, crown[2]], 'rot': [0, 0, 0]},
        'collar': 'none',
        'pieces': [
            {'geo': 'nautilus_mount', 'texture': 'nautilus_mount', 'bones': ['cradle'], 'bone': shell, 'at': crown,
             'rot': [0, 0, 0]},
            {'geo': 'nautilus_mount', 'texture': 'nautilus_mount', 'bones': ['bellows'], 'bone': body,
             'at': [0, crown[1] - 4.5, round(crown[2] - 7.3, 4)], 'rot': [0, 0, 0]},
        ],
        # the seat at rest: model y 29 - 13 - 10 - 1 = 5, which is 24 - 5 = 19 px over the feet (the model's floor is
        # y 24); model z -6 + 5 + 1 = 0, over the entity's middle
        'neck': [0, 1.1875, 0],
        'variant': 'shell',
    }


def _nautilus_mouth():
    """The Mouth Mount (nautilus_mouth_geo.py has the model's numbers and the read), the nautilus's alternative fit: the
    jar, full size, in the shell's opening where the head was, facing out of it as the head did.

    The jar's base centre is (0, -17, 20.75) in the mount's frame (y up, origin at the crown): in the shell's space
    (y down) that is (0, 7, 21.75), and in the head's (`body`, 4.5 px down and 7.3 px back of the shell's origin)
    (0, 2.5, 14.45). It is turned 180 degrees to face out of the opening. The frame and belt are on the shell; the
    sled, boot and hoops on the head, so they pump and turn with its swim, and the jar rides them.
    """
    shell = {'field': 'root', 'path': 'shell'}
    body = {'field': 'root', 'path': 'body'}
    crown = [0, -10, 1]
    return {
        'hide': [body],
        'seat': {'bone': body, 'at': [0, 2.5, 14.45], 'rot': [0, 180, 0]},
        'collar': 'none',
        'pieces': [
            {'geo': 'nautilus_mouth', 'texture': 'nautilus_mouth', 'bones': ['rim'], 'bone': shell, 'at': crown,
             'rot': [0, 0, 0]},
            {'geo': 'nautilus_mouth', 'texture': 'nautilus_mouth', 'bones': ['mouth'], 'bone': body,
             'at': [0, crown[1] - 4.5, round(crown[2] - 7.3, 4)], 'rot': [0, 0, 0]},
        ],
        # where the drawn jar sits at rest (1 px over the feet, 20.75 px behind the middle); not the host file's neck,
        # which stays the Shell Mount's: the server seats the rider there whichever fit a player draws
        'neck': [0, 0.0625, -1.296875],
        'variant': 'mouth',
        'alternative': True,
    }


def _nautilus_small():
    """A downsized head's Shell Mount (nautilus_mount_small_geo.py): the cut-down Crown Cradle on the crown, the jar in
    a rubber cup on its saddle (the cup drawn in the seat's own frame), the full mount's Jet Bellows in the aperture.
    The jar's base is 2 px over the crown (the saddle, then the cup's floor): model y 29 - 13 - 12 = 4, 20 px over the
    feet."""
    shell = {'field': 'root', 'path': 'shell'}
    body = {'field': 'root', 'path': 'body'}
    crown = [0, -10, 1]
    return {
        'hide': [body],
        'seat': {'bone': shell, 'at': [0, crown[1] - 2, crown[2]], 'rot': [0, 0, 0]},
        'collar': 'none',
        'pieces': [
            {'geo': 'nautilus_mount_small', 'texture': 'nautilus_mount_small', 'bones': ['cradle'], 'bone': shell,
             'at': crown, 'rot': [0, 0, 0]},
            {'geo': 'nautilus_mount', 'texture': 'nautilus_mount', 'bones': ['bellows'], 'bone': body,
             'at': [0, crown[1] - 4.5, round(crown[2] - 7.3, 4)], 'rot': [0, 0, 0]},
            {'geo': 'nautilus_mount_small', 'texture': 'nautilus_mount_small', 'bones': ['socket'], 'seat': True},
        ],
        'neck': [0, 1.25, 0],
        'variant': 'shell',
        'size': 'reduced',
    }


def _nautilus_mouth_small():
    """A downsized head's Mouth Mount (nautilus_mouth_small_geo.py), the alternative: the Reduced Jar in the shell's
    mouth, its back to a rubber bulkhead in the opening (it is 9 px to its lid, the opening 8), facing out as the head
    did, on a brass tray between rubber cheeks. Its base centre is (0, -16, 17) in the mount's frame: in the head's
    space (`body`, 4.5 px down and 7.3 px back of the shell's origin, y down) (0, 1.5, 10.7)."""
    shell = {'field': 'root', 'path': 'shell'}
    body = {'field': 'root', 'path': 'body'}
    crown = [0, -10, 1]
    return {
        'hide': [body],
        'seat': {'bone': body, 'at': [0, 1.5, 10.7], 'rot': [0, 180, 0]},
        'collar': 'none',
        'pieces': [
            {'geo': 'nautilus_mouth_small', 'texture': 'nautilus_mouth_small', 'bones': ['rim'], 'bone': shell, 'at': crown,
             'rot': [0, 0, 0]},
            {'geo': 'nautilus_mouth_small', 'texture': 'nautilus_mouth_small', 'bones': ['mouth'], 'bone': body,
             'at': [0, crown[1] - 4.5, round(crown[2] - 7.3, 4)], 'rot': [0, 0, 0]},
            {'geo': 'nautilus_mouth_small', 'texture': 'nautilus_mouth_small', 'bones': ['socket'], 'seat': True},
        ],
        # where the drawn jar sits at rest (2 px over the feet, 17 px behind the middle); not the host file's
        # neck_reduced, which is the Shell Mount's: the server seats the rider there whichever fit a player draws
        'neck': [0, 0.125, -1.0625],
        'variant': 'mouth',
        'alternative': True,
        'size': 'reduced',
    }


FITS = {
    'nautilus': ('minecraft:nautilus', _nautilus),
    'zombie_nautilus': ('minecraft:zombie_nautilus', _nautilus),
    'nautilus.mouth': ('minecraft:nautilus', _nautilus_mouth),
    'zombie_nautilus.mouth': ('minecraft:zombie_nautilus', _nautilus_mouth),
    'nautilus.reduced': ('minecraft:nautilus', _nautilus_small),
    'zombie_nautilus.reduced': ('minecraft:zombie_nautilus', _nautilus_small),
    'nautilus.reduced.mouth': ('minecraft:nautilus', _nautilus_mouth_small),
    'zombie_nautilus.reduced.mouth': ('minecraft:zombie_nautilus', _nautilus_mouth_small),
}


def families():
    """The family scripts (`<family>/fit_<family>.py`), loaded, by folder name."""
    import importlib.util
    out = {}
    for family in sorted(os.listdir(HERE)):
        path = os.path.join(HERE, family, 'fit_%s.py' % family)
        if os.path.isfile(path):
            spec = importlib.util.spec_from_file_location('host_fit_' + family, path)
            mod = importlib.util.module_from_spec(spec)
            spec.loader.exec_module(mod)
            out[family] = mod
    return out


for _family in families().values():
    _clash = set(FITS) & set(_family.FITS)
    assert not _clash, _clash
    FITS.update(_family.FITS)


def files():
    """{resource path: json} for every species."""
    out = {}
    for name, (entity, make) in FITS.items():
        fit = make()
        data = {'format': FORMAT, 'entity': entity, 'hide': fit['hide'], 'seat': fit['seat'], 'collar': fit['collar'],
                'pieces': fit['pieces']}
        if fit.get('head') is False:
            data['head'] = False
        if fit.get('size'):
            # a downsized head's fit: never a seat scale (the jar is small because the head is)
            assert 'scale' not in (fit['seat'] or {}), '%s: a reduced fit carries no seat scale' % name
            data['size'] = fit['size']
        # the owner's rule: the head in its jar is always 1:1, so no fit draws a smaller jar
        scale = fit['seat'].get('scale', 1) if fit['seat'] else 1
        assert scale >= 1, '%s: seat scale %s is below 1 (the head is always 1:1)' % (name, scale)
        if fit.get('variant'):
            data['variant'] = fit['variant']
            if fit.get('alternative'):
                data['alternative'] = True
        out['%s/%s.json' % (OUT, name)] = data
    return out


def _species(name):
    return name.split('.')[0]


def necks():
    """{species: neck} the host files must have."""
    # an alternative fit (a variant the player picks) keeps the default's neck: the server never sees the choice
    return {name: fit['neck'] for name, fit in ((n, make()) for n, (_entity, make) in FITS.items())
            if not fit.get('alternative') and not fit.get('size')}


def reduced_necks():
    """{species: neck_reduced} the host files must have: each reduced default fit's rest seat (0.8.4)."""
    return {_species(name): fit['neck'] for name, fit in ((n, make()) for n, (_entity, make) in FITS.items())
            if fit.get('size') == 'reduced' and not fit.get('alternative')}


def check_necks(reduced=True):
    """The host files' necks against the fits' seats; with `reduced`, their neck_reduced too (written after the necks,
    by tools/gen_p49_downsizing.py, which checks them itself)."""
    bad = []
    small = reduced_necks()
    for name, neck in necks().items():
        path = os.path.join(RES, 'data', 'headinajar', 'headinajar', 'host', name + '.json')
        with open(path, encoding='utf-8') as f:
            have = json.load(f)
        if have.get('neck') != neck:
            bad.append('%s: host file neck %s, fit seat %s' % (name, have.get('neck'), neck))
        if reduced and have.get('neck_reduced') != small.get(name):
            bad.append('%s: host file neck_reduced %s, reduced fit seat %s' % (name, have.get('neck_reduced'), small.get(name)))
    for name in small:
        if name not in necks():
            bad.append('%s: a reduced fit with no default fit' % name)
    return bad


def _text(data):
    return json.dumps(data, indent=2, ensure_ascii=False) + '\n'


def main():
    check = '--check' in sys.argv
    bad = 0
    for path, data in sorted(files().items()):
        full = os.path.join(RES, path)
        if check:
            have = open(full, encoding='utf-8').read() if os.path.exists(full) else None
            if have != _text(data):
                print('DIFF', path)
                bad += 1
        else:
            os.makedirs(os.path.dirname(full), exist_ok=True)
            with open(full, 'w', encoding='utf-8', newline='\n') as f:
                f.write(_text(data))
    for line in check_necks():
        print('NECK', line)
        bad += 1
    if check:
        print('host fits: %d differ' % bad if bad else 'host fits: all match')
        sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
