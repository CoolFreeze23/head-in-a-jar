"""Measure a local 1.21.1 client or mod JAR without extracting its art.

python -I tools/tex/foundry/study.py create path/to/create.jar
"""
import argparse
import io
from pathlib import Path
import statistics
import sys
from zipfile import ZipFile

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
from measure import metrics


def measure(jar, namespace, group):
    prefix = f'assets/{namespace}/textures/{group}/'
    results = []
    for key in jar.namelist():
        if not key.startswith(prefix) or '/' in key[len(prefix):] or not key.endswith('.png'):
            continue
        if key + '.mcmeta' in jar.NameToInfo:
            continue
        with Image.open(io.BytesIO(jar.read(key))) as im:
            if im.size != (16, 16):
                continue
            record = metrics(im)
            if record['opaque'] >= 32:
                results.append(record)
    if not results:
        raise ValueError(f'No 16px sample under {prefix}')
    medians = [statistics.median(r[k] for r in results) for k in ('colours', 'top_share', 'jumps')]
    print(f'{namespace} {group} | {len(results)} | {medians[0]:g} | {medians[1]:.1%} | {medians[2]:.1%}')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('namespace')
    parser.add_argument('jar', type=Path)
    args = parser.parse_args()
    with ZipFile(args.jar) as ref:
        for directory in ('block', 'item'):
            measure(ref, args.namespace, directory)
