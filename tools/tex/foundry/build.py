"""Build Head in a Jar's optional Foundry resource pack. Run with Python and Pillow.

python -I -B tools/tex/foundry/build.py path/to/Foundry.zip [--baseline path/to/original.jar]
"""
import argparse
import csv
import hashlib
import io
import json
from pathlib import Path
import sys
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

from PIL import Image

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
sys.path.insert(0, str(HERE))
sys.path.insert(1, str(HERE.parent))
from workshop_pack import PREFIX, SHEETS, TEXTURES

PILOT = {s + '.png' for s in SHEETS}
EFFECT = ('jar_cracks_', 'jar_breath', 'jar_leak_', 'jar_lamp', 'jar_puddle', 'jar_splat_')
# The labelled tear stacks this string and tag over Minecraft's own sprite.
# Keep the source map's clear gap to the tear (layer 0).
TECH = ('block/separation_chair_glowmask.png', 'gui/scanlines.png', 'gui/static.png',
        'entity/copper_looks/golem_flash.png', 'item/ghast_tear_tag.png')


def palette(root=ROOT):
    raw = json.loads((root / 'art/palette.json').read_bytes())
    result = {}
    for group, style in [('house', 'D'), ('shared', 'ramp')]:
        for entry in raw[group].values():
            alias = entry['alias']
            prev = None
            for ix, value in enumerate(entry[style]):
                rgb = tuple(bytes.fromhex(value))
                result[f'{alias}{ix}'] = rgb
                if prev is not None:
                    result[f'{alias}{ix-1}.5'] = tuple((x+y)//2 for x, y in zip(prev, rgb))
                prev = rgb
    return result


def family(key):
    if key in PILOT:
        return 'pilot'
    if key in TECH or key.endswith('_glowmask.png'):
        return 'technical'
    if key.startswith(('placard/', 'picket/', 'gui/')):
        return 'signage'
    if key.startswith(('entity/host_fit/', 'entity/ghast/', 'entity/copper_looks/', 'models/armor/')) or key == 'item/hard_hat_model.png':
        return 'hosts'
    if key.startswith('item/'):
        if key.startswith('item/mecha_') or key.endswith(('_frame.png', '_chassis.png')):
            return 'gear'
        return 'icons'
    if key.startswith('block/machine/'):
        return 'machine'
    if key.startswith('block/'):
        return 'tiles'
    if key.startswith(('entity/mecha/', 'entity/shell/')):
        return 'frames'
    if key.startswith(('particle/', 'fx/')) or Path(key).stem.startswith(EFFECT):
        return 'effects'
    if key.startswith('entity/') and key.count('/') == 1:
        return 'characters'
    raise ValueError(f'No painter assigned to {key}')


def encode(im):
    data = io.BytesIO()
    im.save(data, format='PNG', compress_level=9)
    return data.getvalue()


def decode(data):
    with Image.open(io.BytesIO(data)) as im:
        im.load()
        return im.convert('RGBA')


def draw(key, data, colors):
    role = family(key)
    if role in ('technical', 'pilot'):
        return data
    painter = __import__(role)
    original = decode(data)
    canvas = painter.paint(key, original.copy(), colors, ROOT)
    if canvas.size != original.size or canvas.mode != 'RGBA':
        raise ValueError(f'Size or mode mismatch in {key}')
    if canvas.getchannel('A').tobytes() != original.getchannel('A').tobytes():
        if not (role in ('icons', 'gear') and original.size == (16, 16)):
            raise ValueError(f'Alpha channel mismatch in {key}')
        if not canvas.getbbox():
            raise ValueError(f'Empty item {key}')
    if canvas.tobytes() == original.tobytes():
        return data
    return encode(canvas)


def digest(data):
    return hashlib.sha256(data).hexdigest()


def check_strip(key, data, frame):
    meta = json.loads(data)
    if 'animation' not in meta:
        return
    info = meta['animation']
    w, h = frame.size
    fw = info.get('width', w if 'height' in info else min(w, h))
    fh = info.get('height', h if 'width' in info else min(w, h))
    if w % fw or h % fh:
        raise ValueError(f'Broken animation strip {key}')
    count = (w//fw) * (h//fh)
    for entry in info.get('frames', []):
        idx = entry if isinstance(entry, int) else entry['index']
        if not 0 <= idx < count:
            raise ValueError(f'Frame {idx} missing from {key}')


def build(archive, baseline=None):
    index = json.loads((ROOT/'art/textures/manifest.json').read_bytes())['textures']
    sources = {p.relative_to(TEXTURES).as_posix(): p for p in TEXTURES.rglob('*') if p.is_file()}
    if set(index) != set(sources):
        raise ValueError(f'Texture inventory mismatch: {sorted(set(index)^set(sources))}')
    if baseline:
        with ZipFile(baseline) as jar:
            prior = {name[len(PREFIX):]: jar.read(name) for name in jar.namelist()
                     if name.startswith(PREFIX) and name.endswith(('.png', '.png.mcmeta'))}
        if set(prior) != set(sources):
            raise ValueError(f'Baseline texture inventory differs by {sorted(set(prior)^set(sources))}')
    else:
        prior = {k: v.read_bytes() for k, v in sources.items()}
    colors = palette()
    payload = {}
    rows = []
    for key, path in sorted(sources.items()):
        incoming = path.read_bytes()
        if index[key]['sha256'] != digest(incoming):
            raise ValueError(f'Unrecorded source changes: {key}')
        if key.endswith('.png.mcmeta'):
            check_strip(key, incoming, decode(payload[PREFIX + key[:-7]]))
            if incoming != prior[key]:
                raise ValueError(f'Animation metadata changed: {key}')
            payload[PREFIX + key] = incoming
            continue
        result = draw(key, incoming, colors)
        old, new = decode(prior[key]), decode(result)
        if new.size != old.size:
            raise ValueError(f'Baseline size differs for {key}')
        if family(key) == 'technical' and prior[key] != result:
            raise ValueError(f'Changed protected channel: {key}')
        alpha = old.getchannel('A').tobytes() != new.getchannel('A').tobytes()
        different = old.tobytes() != new.tobytes()
        rows.append([key, family(key), *old.size, int(different), int(alpha), digest(prior[key]), digest(result)])
        payload[PREFIX + key] = result
    payload['pack.mcmeta'] = json.dumps({'pack': {
        'pack_format': 34, 'description': 'Noggin & Sons • Foundry | Head in a Jar • 1.21.1'
    }}, ensure_ascii=False, indent=2).encode('utf8')
    icon = decode(payload[PREFIX+'item/life_support_jar.png'])
    payload['pack.png'] = encode(icon.resize((128, 128), Image.Resampling.NEAREST))
    with ZipFile(archive, 'x') as pack:
        for name, data in sorted(payload.items()):
            pack.writestr(ZipInfo(name), data, compress_type=ZIP_DEFLATED, compresslevel=9)
    with ZipFile(archive) as pack:
        if len(pack.namelist()) != len(payload) or any(pack.read(k) != v for k, v in payload.items()):
            raise ValueError('Archive contents mismatch')
    with archive.with_suffix('.csv').open('w', newline='', encoding='utf8') as stream:
        writer = csv.writer(stream)
        writer.writerow(['path', 'family', 'width', 'height', 'changed', 'alpha_changed', 'source_sha256', 'pack_sha256'])
        writer.writerows(rows)
    print(f'{len(rows)} textures, {sum(r[4] for r in rows)} changed relative to {baseline or "working tree"}, '
          f'{len(sources)-len(rows)} animation files. SHA256 {digest(archive.read_bytes())}')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('output', type=Path)
    parser.add_argument('--baseline', type=Path, help='Optional original Head in a Jar JAR for the comparison CSV')
    args = parser.parse_args()
    if args.output.suffix.lower() != '.zip' or args.output.exists() or args.output.with_suffix('.csv').exists():
        parser.error('Choose a fresh .zip and adjacent .csv path')
    build(args.output, args.baseline)
