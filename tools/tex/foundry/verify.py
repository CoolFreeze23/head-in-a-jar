"""Independent checks on a Foundry archive, using an original release JAR.

python -I -B tools/tex/foundry/verify.py Foundry.zip original.jar [--client-jar minecraft-1.21.1-client.jar]
"""
import argparse
from collections import Counter
import csv
import hashlib
import io
import json
from pathlib import Path
from zipfile import ZipFile

from PIL import Image, ImageChops

PREFIX = 'assets/headinajar/textures/'
JAR_GLASS = {'entity/' + variant + '.png' for variant in
             ('jar', 'jar_reduced', 'jar_intake', 'jar_bell_s', 'jar_bell_m')}


def check(condition, message):
    if not condition:
        raise ValueError(message)


def image(raw):
    with Image.open(io.BytesIO(raw)) as img:
        check(img.format == 'PNG', 'Expected PNG')
        return img.convert('RGBA')


def composite(img):
    base = Image.new('RGBA', img.size, '#67717a')
    return Image.alpha_composite(base, img).convert('RGB')


def check_tear_layers(pack, client):
    tear = image(client.read('assets/minecraft/textures/item/ghast_tear.png')).getchannel('A')
    tag = image(pack.read(PREFIX + 'item/ghast_tear_tag.png')).getchannel('A')
    check(tear.size == tag.size == (16, 16), 'Labelled tear layer dimensions')
    covered = sum(bool(a and b) for a, b in zip(tear.tobytes(), tag.tobytes()))
    check(not covered, f'Tag covers {covered} vanilla tear pixels')
    # The string meets the neck. The hanging label leaves a clear column on the right.
    for y in range(5, 11):
        edge = max(x for x in range(16) if tear.getpixel((x, y)))
        start = min(x for x in range(16) if tag.getpixel((x, y)))
        check(start - edge >= 2, f'No label clearance on row {y}')
    print('Labelled tear: zero covered pixels and a clear gap beside the hanging label.')


def compare(pack, original, report):
    expected = {p for p in original.namelist() if p.startswith(PREFIX) and not p.endswith('/')}
    files = pack.namelist()
    check(len(files) == len(set(files)), 'Duplicate archive entries')
    check(set(files) == expected | {'pack.png', 'pack.mcmeta'}, 'Archive inventory differs from the mod')
    check(pack.testzip() is None, 'Failed CRC')
    check(json.loads(pack.read('pack.mcmeta'))['pack']['pack_format'] == 34, 'Wrong resource pack version')
    check(image(pack.read('pack.png')).size == (128, 128), 'Wrong pack icon dimensions')
    check(len(report) == len(set(row['path'] for row in report)), 'Duplicate rows in CSV')
    index = {row['path']: row for row in report}
    paths = {k[len(PREFIX):] for k in expected if k.endswith('.png')}
    check(set(index) == paths, 'Incomplete CSV')
    for path in expected:
        if path.endswith('.mcmeta'):
            check(original.read(path) == pack.read(path), 'Changed animation timing ' + path)
    sprites, counts = {}, Counter()
    for key, record in sorted(index.items()):
        old = original.read(PREFIX + key)
        new = pack.read(PREFIX + key)
        for raw, tag in [(old, 'source_sha256'), (new, 'pack_sha256')]:
            check(hashlib.sha256(raw).hexdigest() == record[tag], 'Mismatched hash ' + key)
        before, after = image(old), image(new)
        check(before.size == after.size == (int(record['width']), int(record['height'])), 'UV dimensions ' + key)
        check(after.getbbox() or not before.getbbox(), 'Empty asset ' + key)
        changed = bool(ImageChops.difference(composite(before), composite(after)).getbbox())
        check(changed == bool(int(record['changed'])), 'No visible change for reported edit ' + key)
        check(changed or old == new, 'Unnecessary edit to protected asset ' + key)
        counts['changed' if changed else 'preserved'] += 1
        sprite = key.startswith('item/') and after.size == (16, 16)
        alpha = before.getchannel('A').tobytes() != after.getchannel('A').tobytes()
        check(not alpha or sprite or key in JAR_GLASS, 'Unexpected alpha change ' + key)
        check(alpha == bool(int(record['alpha_changed'])), 'Unreported alpha difference ' + key)
        if sprite:
            pixels = after.tobytes()
            check(pixels not in sprites, f'Duplicate icon {key} and {sprites.get(pixels)}')
            sprites[pixels] = key
        if key.endswith(('_glowmask.png', '_charge.png', '_firing.png', '_veins.png')):
            check(old == new, 'Changed renderer mask ' + key)
        if key in ('gui/scanlines.png', 'gui/static.png', 'entity/jar_lamp.png', 'item/ghast_tear_tag.png',
                   'entity/copper_looks/golem_flash.png') or key.startswith(('entity/jar_cracks_', 'entity/jar_leak_')):
            check(old == new, 'Changed overlay ' + key)
    band = image(pack.read(PREFIX + 'entity/ghast/hivis_band.png'))
    light = image(pack.read(PREFIX + 'entity/ghast/hivis_band_glow.png'))
    check(band.size == light.size, 'Mismatched reflective band')
    delta = ImageChops.difference(band, light).convert('RGB')
    check(ImageChops.multiply(delta.convert('L'), light.getchannel('A')).getbbox() is None, 'Misaligned reflective band')
    print(f"{len(paths)} textures, {counts['changed']} changed and {counts['preserved']} preserved. "
          f"{len(sprites)} unique inventory sprites. All {len(expected)-len(paths)} animation files identical.")


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('pack', type=Path)
    parser.add_argument('original', type=Path)
    parser.add_argument('--client-jar', type=Path, help='Validate the layered tag against the vanilla client texture')
    args = parser.parse_args()
    with args.pack.with_suffix('.csv').open(encoding='utf8', newline='') as file:
        rows = list(csv.DictReader(file))
    with ZipFile(args.pack) as pack, ZipFile(args.original) as original:
        if args.client_jar:
            with ZipFile(args.client_jar) as client:
                check_tear_layers(pack, client)
        compare(pack, original, rows)
