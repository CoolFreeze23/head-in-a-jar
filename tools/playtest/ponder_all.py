"""Expand the smoke walkthrough to one named still per caption. No game or server is started."""
import json
import sys
from pathlib import Path


def build():
    here = Path(__file__).resolve().parent
    guide = json.loads((here.parents[1] / 'src/main/resources/assets/headinajar/ponder/guide.json').read_bytes())
    original = (here / 'ponder-qc.txt').read_text(encoding='utf8')
    opening, marker, _ = original.partition('ponderstage surgical_steel_blend ')
    assert marker
    yield opening.rstrip()
    yield 'report Begin caption sweep'
    # Item scenes start at time zero. Three process tours include an explicit
    # opening keyframe before their first line instead.
    subjects = dict(site='separation_chair', separation='separation_chair', recovery='life_support_cradle',
                    modules='wheels', dispatch='time_clock', assignments='clipboard',
                    research='syringe', garage='assembly_gantry')
    assert subjects.keys() == guide['tours'].keys()
    for tour, count in guide['tours'].items():
        subject = subjects[tour]
        assert tour in guide['items'][subject]['pages']
        for number in range(count):
            step = number + int(tour in ('modules', 'dispatch', 'garage'))
            yield f'ponderstage {subject} {tour} {step} 48'
            yield f'pondergrab {tour} {number + 1}'
    for name, item in guide['items'].items():
        for i, step in enumerate(item['steps']):
            # Allow time for the subject to come into view and the icon to settle.
            offset = 57 if i == 0 else 47
            yield f'ponderstage {name} item_{name} {i} {offset}'
            yield f'pondergrab item_{name} {i + 1}'
    yield 'screen none'
    yield 'report End of caption sweep'


if __name__ == '__main__':
    output = Path(sys.argv[1])
    with output.open('x', encoding='utf8', newline='\n') as f:
        for line in build():
            print(line, file=f)
