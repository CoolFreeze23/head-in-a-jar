"""Check shipped geometry, including each machine's baked body and moving parts together.

    python -B tools/check_model_faces.py

Check same-facing faces in each shared, unrotated local frame at rest. A face
behind other solid boxes is ignored only where the entire overlap is covered.
Treat each host fitting, module mount and costume variant as its own placement.
Also check animation names, timing and values against the shipped bones.

This is a geometry preflight. It treats cubes as opaque, doesn't infer runtime
transforms across different frames and doesn't simulate animation blending.
Always inspect glass, moving joints and code-driven poses in a client too.
"""
import json
import math
from collections import Counter, defaultdict
from itertools import combinations
from pathlib import Path
from typing import NamedTuple

ASSETS = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/headinajar'
DIRECTIONS = (('west', 'east'), ('down', 'up'), ('north', 'south'))
ALL_FACES = frozenset(face for pair in DIRECTIONS for face in pair)
EPS = 1e-6


class Box(NamedTuple):
    name: str
    low: tuple
    high: tuple
    faces: frozenset
    frame: tuple


def load(path):
    return json.loads(path.read_text(encoding='utf-8'))


def baked_boxes(path):
    for i, element in enumerate(load(path).get('elements', [])):
        rotation = element.get('rotation')
        frame = (json.dumps(rotation, sort_keys=True),) if rotation else ()
        yield Box(element.get('name', f'element[{i}]'), tuple(element['from']), tuple(element['to']),
                  frozenset(element['faces']), frame)


def geo_boxes(path, bones):
    # Convert Bedrock coordinates to the same 16px cell as the Java model.
    frames = {}
    for bone in bones:
        name = bone['name']
        if 'parent' in bone:
            frame = frames[bone['parent']]
        elif path.parent.name in ('module', 'host_fit', 'copper_looks'):
            # Separate host sockets / variants in HostFitLayer, MechaRig and StatueLooks.
            frame = (name,)
        elif path.name == 'cradle.geo.json' and name.startswith('chart_'):
            frame = (name,)  # MachineRenderers shows one chart at a time.
        else:
            frame = ()
        if any(bone.get('rotation', ())):
            frame += (name,)
        frames[name] = frame

        sleeve = False
        for i, cube in enumerate(bone.get('cubes', [])):
            x, y, z = cube['origin']
            w, h, d = cube['size']
            if (path.name == 'gantry.geo.json' and name in ('upper', 'fore', 'fore_t2')
                    and not sleeve and w == d == 3):
                # GantryClient.sleeveIndex hides this donor and draws just the extension.
                sleeve = True
                continue
            if path.name == 'separation_chair.geo.json' and name == 'scan_plane' and h == 0:
                # Translucent sweep, hidden at rest by scan_plane.scale.
                continue
            off = cube.get('inflate', 0)
            faces = frozenset(cube['uv']) if isinstance(cube['uv'], dict) else ALL_FACES
            local = frame
            if any(cube.get('rotation', ())):
                local += (tuple(cube['pivot']), tuple(cube['rotation']))
            yield Box(f'{name}[{i}]', (8-x-w-off, y-off, z+8-off), (8-x+off, y+h+off, z+8+d+off),
                      faces, local)


def exposed(boxes, axis, plane, side, u, v, left, right, bottom, top):
    # Partition at every occluder edge. A one-pixel sampling grid misses thin
    # exposed strips along inflated lamps, rails and articulated fittings.
    xs, ys = {left, right}, {bottom, top}
    covers = []
    for box in boxes:
        lo, hi = box.low, box.high
        if side:
            covers_face = lo[axis] <= plane + EPS < hi[axis]
        else:
            covers_face = lo[axis] < plane - EPS <= hi[axis]
        if not covers_face:
            continue
        x0, x1 = max(left, lo[u]), min(right, hi[u])
        y0, y1 = max(bottom, lo[v]), min(top, hi[v])
        if x1 - x0 > EPS and y1 - y0 > EPS:
            xs.update((x0, x1))
            ys.update((y0, y1))
            covers.append((x0, x1, y0, y1))
    xs, ys = sorted(xs), sorted(ys)
    for x0, x1 in zip(xs, xs[1:]):
        for y0, y1 in zip(ys, ys[1:]):
            if x1-x0 <= EPS or y1-y0 <= EPS:
                continue
            if not any(l <= x0 and r >= x1 and b <= y0 and t >= y1 for l, r, b, t in covers):
                return True
    return False


def overlaps(boxes):
    planes = defaultdict(list)
    frames = defaultdict(list)
    for box in boxes:
        frames[box.frame].append(box)
        for axis, pair in enumerate(DIRECTIONS):
            for side, direction in enumerate(pair):
                if direction in box.faces:
                    at = (box.low, box.high)[side][axis]
                    planes[box.frame, axis, side, round(at, 6)].append(box)
    for (frame, axis, side, plane), group in planes.items():
        u, v = (axis + 1) % 3, (axis + 2) % 3
        for a, b in combinations(group, 2):
            left, right = max(a.low[u], b.low[u]), min(a.high[u], b.high[u])
            bottom, top = max(a.low[v], b.low[v]), min(a.high[v], b.high[v])
            if right-left <= EPS or top-bottom <= EPS:
                continue
            if exposed(frames[frame], axis, plane, side, u, v, left, right, bottom, top):
                yield f'{a.name} and {b.name}, {DIRECTIONS[axis][side]} at {plane:g}'


def chair_sweep(boxes, clips):
    # The scan band rides up into the hood. Their ±Z faces are clear of one
    # another in the rest pose even when their planes would fight in motion.
    assembly = [b for b in boxes if b.name.startswith(('boom[', 'scan_ring['))]
    poses = set()
    for data in clips.values():
        keys = data.get('bones', {}).get('scan_ring', {}).get('position', {})
        heights = [entry['vector'][1] for _, entry in sorted(keys.items(), key=lambda k: float(k[0]))]
        poses.update(heights)
        poses.update((a + b) / 2 for a, b in zip(heights, heights[1:]))
    for dy in sorted(poses):
        def shift(p):
            return p[0], p[1] + dy, p[2]
        moved = [b._replace(low=shift(b.low), high=shift(b.high)) if b.name.startswith('scan_ring[') else b
                 for b in assembly]
        for err in overlaps(moved):
            yield f'chair scan band at Y offset {dy:g}: {err}'


def check_clips(path, bones, totals):
    model = path.relative_to(ASSETS / 'animations').as_posix().removesuffix('.animation.json')
    names = bones[model]
    for clip, data in load(path)['animations'].items():
        totals['clips'] += 1
        duration = data['animation_length']
        if not math.isfinite(duration) or duration < 0:
            raise ValueError(f'{path} {clip} invalid duration {duration}')
        for bone, tracks in data.get('bones', {}).items():
            if bone not in names:
                raise ValueError(f'{path} {clip} unknown bone {bone}')
            for channel, keys in tracks.items():
                if 'vector' in keys:
                    keys = {'0': keys}
                seen = set()
                for key, value in keys.items():
                    totals['keys'] += 1
                    time = float(key)
                    where = f'{model} {clip} {bone}.{channel} at {key}'
                    if time in seen or not 0 <= time <= duration + EPS:
                        raise ValueError(f'{where} duplicate or out of range')
                    seen.add(time)
                    vectors = [value['vector']] if 'vector' in value else [value['pre'], value['post']]
                    if not all(len(v) == 3 and all(map(math.isfinite, v)) for v in vectors):
                        raise ValueError(f'{where} invalid vector {vectors}')


def main():
    totals, bones = Counter(), {}
    problems = []
    for path in sorted((ASSETS / 'models').rglob('*.json')):
        totals['models'] += 1
        boxes = list(baked_boxes(path))
        totals['elements'] += len(boxes)
        problems.extend(f'{path.name}: {err}' for err in overlaps(boxes))
    for path in sorted((ASSETS / 'geo').rglob('*.geo.json')):
        totals['geos'] += 1
        model = path.relative_to(ASSETS / 'geo').as_posix().removesuffix('.geo.json')
        [geometry] = load(path)['minecraft:geometry']
        names = [b['name'] for b in geometry['bones']]
        if len(set(names)) != len(names):
            raise ValueError(f'{path} duplicate bone names')
        bones[model] = set(names)
        boxes = list(geo_boxes(path, geometry['bones']))
        totals['cubes'] += len(boxes)
        if model == 'block/separation_chair':
            clips = load(ASSETS / 'animations' / (model + '.animation.json'))['animations']
            problems.extend(chair_sweep(boxes, clips))
        if path.parent.name == 'block':
            # Use the unsplit model so the Y=16 cut doesn't invent or remove an occluder.
            body = ASSETS / 'models' / model
            whole = body.with_name(body.name + '_whole.json')
            boxes.extend(baked_boxes(whole if whole.exists() else body.with_suffix('.json')))
        problems.extend(f'{path.name}: {err}' for err in overlaps(boxes))
    for path in sorted((ASSETS / 'animations').rglob('*.animation.json')):
        totals['animation files'] += 1
        check_clips(path, bones, totals)
    print(', '.join(f'{count} {label}' for label, count in totals.items()))
    if problems:
        raise SystemExit('\n'.join(problems))
    print('No exposed same-facing overlaps found at rest or in sampled chair scan poses.')


if __name__ == '__main__':
    main()
