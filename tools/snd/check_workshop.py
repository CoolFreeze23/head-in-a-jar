"""Offline acceptance checks for the packaged sound bank. Run after workshop.py."""
import argparse
import hashlib
import io
import json
from pathlib import Path
import subprocess
import zipfile

import numpy as np
import soundfile as sf

import workshop as w


def require(ok, what):
    if not ok:
        raise ValueError(what)


def decode(data, path):
    with sf.SoundFile(io.BytesIO(data)) as f:
        require(f.format == 'OGG' and f.subtype == 'VORBIS' and f.channels == 1 and f.samplerate == w.SR, path)
        return f.read()


def check(folder, original):
    events = json.loads((folder / 'sounds.json').read_bytes())
    routes = json.loads((w.HERE / 'workshop_routes.json').read_bytes())
    before = json.loads(original('sounds.json'))
    require(events.keys() == before.keys(), 'Unexpected changes to registered events')
    langs = [json.loads((w.DEST / f'lang/{code}.json').read_bytes()) for code in ('en_us', 'pt_br')]
    credits = (w.DEST.parents[1] / 'META-INF/WORKSHOP-SOUNDS.txt').read_text(encoding='utf8')
    recorded = [p.stem for group in w.SOURCES.values() for p in group]
    credited = [line.rsplit(' → ', 1)[1].strip() for line in credits.splitlines() if ' → ' in line]
    require(recorded and sorted(recorded) == sorted(credited), 'Foley sources and credits do not match')
    require(routes.keys() == {k for k in before if events[k] != before[k]}, 'Stale routing override')
    checked, changed, peaks, files = {}, set(), [], set()
    vanilla = set()
    for key, row in events.items():
        sub = row['subtitle']
        require(sub == before[key]['subtitle'] and all(lang.get(sub) for lang in langs), key)
        require(row['sounds'] and row['sounds'] == routes.get(key, before[key]['sounds']), key)
        checked[key] = set()
        for take in row['sounds']:
            item = take if isinstance(take, dict) else {'name': take}
            ns, name = item['name'].split(':')
            if ns == 'minecraft':
                require(take in before[key]['sounds'], key)
                vanilla.add(key)
                continue
            require(ns == 'headinajar', key)
            if item.get('type') == 'event':
                checked[key].add(name)
                continue
            path = 'sounds/' + name + '.ogg'
            require(path not in files, 'Shared take ' + path)
            files.add(path)
            data = (folder / path).read_bytes()
            new = name.startswith('workshop/')
            old = None if new else original(path)
            if data == old:
                continue
            require(key not in w.KEEP and not key.startswith('gene.quirk.'), key)
            samples = decode(data, path)
            require(samples.size and np.isfinite(samples).all() and samples.any(), path)
            peak = float(np.abs(samples).max())
            require(peak <= .975 and abs(samples.mean()) < .005, path)
            if old is not None:
                require(abs(len(decode(old, path)) - len(samples)) <= 2, 'Timing change ' + path)
            peaks.append(peak)
            changed.add(key)
    require({p.relative_to(folder).as_posix() for p in (folder / 'sounds/workshop').rglob('*.ogg')} <= files,
            'Unreferenced Workshop sounds')

    def resolve(key, seen):
        require(key in checked and key not in seen, 'Invalid event chain ' + str((seen, key)))
        for destination in checked[key]:
            resolve(destination, seen | {key})

    for key in events:
        resolve(key, set())
    require(changed == events.keys() - vanilla - w.KEEP - {k for k, v in checked.items() if v or k.startswith('gene.quirk.')},
            'Unexpected unchanged or unvoiced event')
    return dict(events=len(events), changed_events=len(changed), changed_takes=len(peaks), routes=len(routes),
                voices=sum(k.startswith('dolores.') for k in changed), vanilla_events=len(vanilla),
                peak_dBFS=round(float(20 * np.log10(max(peaks))), 2),
                routing_sha256=hashlib.sha256((folder / 'sounds.json').read_bytes()).hexdigest())


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument('--bank', type=Path, default=w.DEST)
    cli.add_argument('--base', type=Path, help='Extracted RC1 assets/headinajar folder in shallow clones')
    args = cli.parse_args()
    if args.base:
        report = check(args.bank, lambda name: (args.base / name).read_bytes())
    else:
        archive = subprocess.check_output(['git', 'archive', '--format=zip',
                                           w.REFERENCE + ':src/main/resources/assets/headinajar',
                                           'sounds', 'sounds.json'], cwd=w.ROOT)
        with zipfile.ZipFile(io.BytesIO(archive)) as baseline:
            report = check(args.bank, baseline.read)
    print(json.dumps(report, indent=2))


if __name__ == '__main__':
    main()
