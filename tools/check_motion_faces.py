"""Audit the shipped motion clips for exposed coplanar faces.

    python -B tools/check_motion_faces.py --output path/to/motion.json
    python -B tools/check_motion_faces.py --sweeps-only --output path/to/sweeps.json

Requires NumPy. Samples the shipped animation JSON, all keys and GeckoLib's
pre/post ramps. Use --sweeps-only separately for selected code-controlled
rotations. Reports peak area (square model pixels), axis of each local face,
first-to-last span of the longest run, and time of the largest exposed area
in ticks (degrees for rotation sweeps). Uses the rest checker's
coordinate convention and includes a block's baked body. Tests oriented face
polygons and clips away the portions covered by other solids.

This is a geometric diagnostic, not a render. It assumes opaque cubes. It
checks individual clips, not every controller blend, attachment, player,
camera or game state. "Exposed" means not inside another solid at this face.
Look at the reported instants in a client before judging a visual defect.
"""
import argparse
from collections import defaultdict
import json
import math
from pathlib import Path
import re

import numpy as np

from check_model_faces import ASSETS, ALL_FACES, DIRECTIONS, Box, baked_boxes, geo_boxes, load


EPS = 1e-6  # pixels
CELL = np.array([8., 0., 8.])
X_SIGN = np.array([-1., 1., 1.])
ROT_SIGN = np.array([-1., -1., 1.])
IDENTITY = np.eye(3)


def easing(t, name, args):
    # GeckoLib 4.9.3 EasingType. Only curves used by the shipped clips.
    if not name or name == 'linear':
        return t
    family = re.sub('^ease(InOut|In|Out)', '', name)
    arg = args[0] if args else 1

    def base(x):
        if family == 'Sine':
            return 1 - np.cos(x * np.pi / 2)
        if family == 'Quad':
            return x*x
        if family == 'Cubic':
            return x*x*x
        if family == 'Expo':
            return np.exp2(10 * (x - 1))
        if family == 'Back':
            k = 1.70158 * arg
            return x*x*((k + 1)*x - k)
        if family == 'Elastic':
            return 1 - np.cos(x * np.pi / 2)**3 * np.cos(x * arg * np.pi)
        if family == 'Bounce':
            b = args[0] if args else .5
            return np.minimum.reduce([121/16*x*x, 121/4*b*(x-6/11)**2 + 1-b,
                                      121*b*b*(x-9/11)**2 + 1-b*b, 484*b**3*(x-10.5/11)**2 + 1-b**3])
        raise ValueError(name)

    if name.startswith('easeInOut'):
        return np.where(t < .5, base(2*t)/2, 1 - base(2-2*t)/2)
    if name.startswith('easeOut'):
        return 1 - base(1 - t)
    return base(t)


def keys(track):
    if 'vector' in track:
        track = {'0': track}
    for time, key in sorted(track.items(), key=lambda item: float(item[0])):
        t = float(time) * 20
        if 'pre' in key:
            # A step becomes a 1 ms linear transition, not a pose held
            # indefinitely on either side of the boundary.
            yield t - .02, key['pre'], None, ()
            yield t, key['post'], None, ()
        else:
            yield t, key['vector'], key.get('easing'), tuple(key.get('easingArgs', ()))


def sample(track, ticks):
    times, vectors, names, args = zip(*keys(track))
    times = np.array(times)
    values = np.array(vectors, dtype=float)
    if len(times) == 1:
        return np.broadcast_to(values[0], (len(ticks), 3))
    if not (np.diff(times) > 0).all():
        raise ValueError(f'non-increasing keys: {times}')
    end = np.searchsorted(times, ticks).clip(1, len(times)-1)
    start = end - 1
    alpha = ((ticks - times[start]) / (times[end] - times[start])).clip(0, 1)
    curves = defaultdict(list)
    for i, pair in enumerate(zip(names, args)):
        if pair[0]:
            curves[pair].append(i)
    for (name, arg), indices in curves.items():
        active = np.isin(end, indices) & (alpha > 0) & (alpha < 1)
        alpha[active] = easing(alpha[active], name, arg)
    return values[start] + alpha[:, None] * (values[end] - values[start])


def timeline(clip, step):
    duration = clip['animation_length'] * 20
    # The clock dial is a single constant-speed turn over a Minecraft day.
    ticks = set(np.arange(0, duration, step))
    ticks.update([0., duration])
    for tracks in clip.get('bones', {}).values():
        for track in tracks.values():
            for t, _, _, _ in keys(track):
                if t >= 0:
                    ticks.add(t)
            for time, key in track.items():
                if 'pre' in key:
                    ticks.add(float(time)*20 - .01)
    return np.unique(np.round(list(ticks), 8))


def rotation(degrees):
    # Z Y X about the bind pivot, column vectors.
    x, y, z = np.moveaxis(np.deg2rad(degrees), -1, 0)
    cx, cy, cz = np.cos(x), np.cos(y), np.cos(z)
    sx, sy, sz = np.sin(x), np.sin(y), np.sin(z)
    return np.stack([cz*cy, cz*sy*sx - sz*cx, cz*sy*cx + sz*sx,
                     sz*cy, sz*sy*sx + cz*cx, sz*sy*cx - cz*sx,
                     -sy, cy*sx, cy*cx], axis=-1).reshape((*x.shape, 3, 3))


def mv(mat, vec):
    return (mat @ np.asarray(vec)[..., None])[..., 0]


def local_geometry(model):
    path = ASSETS / 'geo' / (model + '.geo.json')
    bones = load(path)['minecraft:geometry'][0]['bones']
    cubes = {}
    boxes = []
    for bone in bones:
        name = bone['name']
        for i, cube in enumerate(bone.get('cubes', ())):
            cubes[f'{name}[{i}]'] = cube
    for box in geo_boxes(path, bones):
        name = box.name.split('[')[0]
        # The five charts are identical placements with different UVs.
        if model == 'block/cradle' and name.startswith('chart_') and name != 'chart_0':
            continue
        cube = cubes[box.name]
        angles = ROT_SIGN * cube.get('rotation', [0, 0, 0])
        pivot = CELL + X_SIGN * cube.get('pivot', [0, 0, 0])
        boxes.append((name, box, pivot, rotation(angles)))
    if model == 'block/gantry':
        # GantryClient.sleeve draws a side-only section of a donor, never
        # the full cube. Restore it here and resize it from the stage below.
        for name in ('upper', 'fore', 'fore_t2'):
            bone = next(b for b in bones if b['name'] == name)
            i, cube = next((i, c) for i, c in enumerate(bone['cubes']) if c['size'][0::2] == [3, 3])
            x, y, z = cube['origin']
            height = cube['size'][1]
            box = Box(f'{name}[{i}]:sleeve', (5-x, y, z+8), (8-x, y+height, z+11), ALL_FACES - {'up', 'down'}, ())
            boxes.append((name, box, CELL, IDENTITY))
    if model.startswith('block/'):
        base = ASSETS / 'models' / model
        whole = base.with_name(base.name + '_whole.json')
        for box in baked_boxes(whole if whole.exists() else base.with_suffix('.json')):
            pivot, r = CELL, IDENTITY
            if box.frame:
                rot = json.loads(box.frame[0])
                if rot.get('rescale'):
                    raise ValueError('rescaled Java elements are unsupported')
                pivot = np.array(rot['origin'])
                r = rotation(IDENTITY['xyz'.index(rot['axis'])] * rot['angle'])
            boxes.append((None, box, pivot, r))
    return bones, boxes


def poses(model, bones, boxes, tracks, count):
    # Rigid frames with a uniform positive scale. Only zero-scale bones and
    # their descendants disappear. Keep the rotation independent of scale.
    eye = np.broadcast_to(IDENTITY, (count, 3, 3))
    unit = np.ones((count, 1))
    zeros = np.zeros((count, 3))
    frames = {None: (eye, zeros, unit)}
    roots = {None: None}
    for bone in bones:
        name = bone['name']
        parent = bone.get('parent')
        roots[name] = roots[parent] if parent else name
        pr, pt, ps = frames[parent]
        keys = tracks.get(name, {})
        angles = ROT_SIGN * (np.asarray(bone.get('rotation', [0, 0, 0])) + keys.get('rotation', 0))
        pivot = CELL + X_SIGN * bone['pivot']
        shift = X_SIGN * keys.get('position', 0)
        scale = keys.get('scale', unit)
        if not np.all(scale == scale[:, :1]) or np.any(scale < -EPS):
            raise ValueError(f'{name}: expected uniform nonnegative scale')
        if not np.any(angles) and not np.any(shift) and np.all(scale == 1):
            frames[name] = frames[parent]
            continue
        r = pr @ rotation(angles)
        s = ps * scale[:, :1]
        t = pt + ps * mv(pr, pivot + shift) - s * mv(r, pivot)
        frames[name] = r, t, s

    centers = np.empty((count, len(boxes), 3))
    basis = np.empty((count, len(boxes), 3, 3))
    half = np.empty_like(centers)
    for i, (name, box, pivot, rot) in enumerate(boxes):
        r, t, s = frames[name]
        size = (np.subtract(box.high, box.low)) / 2
        center = box.low + size
        if box.name.endswith(':sleeve'):
            stage = {'upper': 'upper_t', 'fore': 'fore_t1', 'fore_t2': 'fore_t2'}[name]
            extension = tracks.get(stage, {}).get('position', zeros)[:, 1]
            length = np.where(extension < .02, 0, np.minimum(extension, 2*size[1]))
            center = np.tile(center, (count, 1))
            size = np.tile(size, (count, 1))
            center[:, 1] = box.high[1]-length/2 if name == 'fore_t2' else box.low[1]+length/2
            size[:, 1] = length/2
        centers[:, i] = t + s * mv(r, pivot + mv(rot, center - pivot))
        basis[:, i] = (r @ rot).swapaxes(-1, -2)  # rows are the three axes
        half[:, i] = s * size

    mounts = np.array([roots[b[0]] if '/module/' in model else '' for b in boxes])
    return centers, basis, half, mounts


def clip_polygon(poly, x, y, c):
    """Half plane x*u + y*v <= c. Edge and point contacts have zero area."""
    if not poly:
        return []
    out = []
    a, b = poly[-1]
    old = x*a + y*b - c
    for u, v in poly:
        new = x*u + y*v - c
        if (old > 0) != (new > 0):
            f = old / (old - new)
            out.append((a + (u-a)*f, b + (v-b)*f))
        if new <= 0:
            out.append((u, v))
        a, b, old = u, v, new
    return out


def area(poly):
    if len(poly) < 3:
        return 0.
    return abs(sum(x*v-y*u for (x, y), (u, v) in zip(poly, poly[1:] + poly[:1]))) / 2


def planes(basis, half, origin, u, v, skip=-1):
    # In face coordinates, a 3D oriented box is six half-planes.
    for k, (x, y, z) in enumerate((basis @ np.array([u, v, origin]).T).tolist()):
        if k != skip:
            yield x, y, half[k] - z
            yield -x, -y, half[k] + z


def visible_area(center, basis, half, mounts, a, b, axis, other, side):
    i, j = (axis+1) % 3, (axis+2) % 3
    u, v = basis[a, i], basis[a, j]
    normal = basis[a, axis] * side
    origin = center[a] + normal * half[a, axis]
    w, h = half[a, i], half[a, j]
    poly = [(-w, -h), (w, -h), (w, h), (-w, h)]
    for plane in planes(basis[b], half[b], origin - center[b], u, v, other):
        poly = clip_polygon(poly, *plane)
    if area(poly) <= EPS:
        return 0.

    # Cut a cross section just outside the common plane. Split into convex
    # pieces along each edge of an occluder, keeping only the outside pieces.
    probe = origin + 2*EPS * normal
    offsets = probe - center
    near = (np.abs(offsets @ normal) < (abs(basis @ normal) * half).sum(axis=1))
    for tangent, coords in zip((u, v), zip(*poly)):
        pos = -(offsets @ tangent)
        extent = (abs(basis @ tangent) * half).sum(axis=1)
        near &= (pos + extent > min(coords) + EPS) & (pos - extent < max(coords) - EPS)
    near &= (mounts == mounts[a]) & (half > EPS).all(axis=1)
    near[a] = near[b] = False
    pieces = [poly]
    for k in np.flatnonzero(near):
        outside = []
        for piece in pieces:
            for x, y, c in planes(basis[k], half[k], offsets[k], u, v):
                remainder = clip_polygon(piece, -x, -y, -c)
                if area(remainder) > EPS:
                    outside.append(remainder)
                piece = clip_polygon(piece, x, y, c)
                if area(piece) <= EPS:
                    break
        pieces = outside
        if not pieces:
            break
    return sum(map(area, pieces))


def candidates(center, basis, half, mounts, boxes):
    # Broad phase: swept and per-sample world-space AABBs. Positive overlap
    # in all three axes is required for a same-facing conflict.
    ext = (abs(basis) * half[..., None]).sum(axis=-2)
    lo, hi = center - ext, center + ext
    low, high = lo.min(axis=0), hi.max(axis=0)
    a, b = np.triu_indices(len(boxes), 1)
    allowed = (mounts[a] == mounts[b]) & ((low[a] < high[b]-EPS) & (low[b] < high[a]-EPS)).all(axis=1)
    a, b = a[allowed], b[allowed]
    active = (half > EPS).all(axis=-1)
    hit = active[:, a] & active[:, b]
    for k in range(3):
        hit &= (lo[:, a, k] < hi[:, b, k] - EPS) & (lo[:, b, k] < hi[:, a, k] - EPS)
    t, pair = np.nonzero(hit)
    a, b = a[pair], b[pair]
    # Prune disjoint oriented boxes on each face axis, then compare face
    # normals. Exclude contacts with zero penetration before clipping.
    ra, rb = basis[t, a], basis[t, b]
    axes = ra @ rb.swapaxes(1, 2)
    ha, hb = half[t, a], half[t, b]
    delta = center[t, b] - center[t, a]
    da = mv(ra, delta)
    db = mv(rb, delta)
    size_b_in_a = mv(abs(axes), hb)
    size_a_in_b = mv(abs(axes).swapaxes(1, 2), ha)
    overlap = (abs(da) < ha + size_b_in_a - EPS).all(axis=1)
    overlap &= (abs(db) < hb + size_a_in_b - EPS).all(axis=1)
    # An inactive tool parked entirely inside a housing cannot contribute
    # an exposed face. Keep flush contacts for the polygon-level test.
    inside = np.zeros_like(active)
    covered = (abs(da) + size_b_in_a < ha - EPS).all(axis=1)
    inside[t[covered], b[covered]] = True
    covered = (abs(db) + size_a_in_b < hb - EPS).all(axis=1)
    inside[t[covered], a[covered]] = True
    overlap &= ~(inside[t, a] | inside[t, b])
    p, i, j = np.nonzero((abs(axes) > 1-1e-13) & overlap[:, None, None])
    align = np.sign(axes[p, i, j]).astype(int)
    for side in (-1, 1):
        on_plane = abs(da[p, i] + side*(hb[p, j] - ha[p, i])) < EPS
        for n in np.flatnonzero(on_plane):
            q, ax, bx = p[n], i[n], j[n]
            left, right = boxes[a[q]][1], boxes[b[q]][1]
            f, g = DIRECTIONS[ax][int(side > 0)], DIRECTIONS[bx][int(align[n]*side > 0)]
            if f not in left.faces or g not in right.faces:
                continue
            k = t[q]
            visible = visible_area(center[k], basis[k], half[k], mounts, a[q], b[q], ax, bx, side)
            if visible > EPS:
                yield (left.name, f, right.name, g), k, visible


def summarize(hits, ticks):
    for (a, f, b, g), events in sorted(hits.items()):
        events.sort()
        index, peak_area = max(events, key=lambda event: event[1])
        runs = []
        for t, _ in events:
            if not runs or runs[-1][1] + 1 != t:
                runs.append([t, t])
            else:
                runs[-1][1] = t
        span, start, end = max((ticks[j]-ticks[i], ticks[i], ticks[j]) for i, j in runs)
        yield dict(left=f'{a}.{f}', right=f'{b}.{g}', samples=len(events), runs=len(runs),
                   longest=[float(start), float(end)], span=round(float(span), 6),
                   peak=round(float(peak_area), 6), at=float(ticks[index]))


def scan(model, bones, boxes, tracks, ticks):
    hits = defaultdict(list)
    # Long holds and simultaneous controller rests share the exact same
    # pose. Scan them once, then restore every sample before counting spans.
    inputs = [values for channels in tracks.values() for values in channels.values()]
    poses_key = np.concatenate(inputs, axis=1) if inputs else np.zeros((len(ticks), 1))
    _, unique, inverse = np.unique(poses_key, axis=0, return_index=True, return_inverse=True)
    occurrences = defaultdict(list)
    for k, pose in enumerate(inverse.reshape(-1)):
        occurrences[pose].append(k)
    for start in range(0, len(unique), 256):
        part = unique[start:start+256]
        batch = {name: {channel: value[part] for channel, value in keys.items()} for name, keys in tracks.items()}
        for pair, t, visible in candidates(*poses(model, bones, boxes, batch, len(ticks[part])), boxes):
            hits[pair].extend((k, visible) for k in occurrences[t+start])
    return list(summarize(hits, ticks))


def procedural(model):
    """Separate range probes, with paths in degrees unless marked in ticks.

    Rotations here are renderer angles, converted back to the input convention
    before passing through poses(). These are not additional animation clips.
    """
    angles = np.arange(361., dtype=float)

    def rotate(x=0., y=0., z=0.):
        a = np.stack(np.broadcast_arrays(x, y, z, angles), axis=1)[:, :3]
        return {'rotation': a * ROT_SIGN}

    # MachineRenderers, MachineRenderers3/4/5 and GantryClient.
    axes = {
        'block/charging_dock': {'needle': (0, 0, .5)},
        'block/gantry': {'turntable': (0, 1, 0), 'reel': (1, 0, 0)},
        'block/gene_splicer': {f'spool_{i}': (0, 1, 0) for i in range(1, 4)},
        'block/leech_jar': {'carrier': (0, -1, 0)},
        'block/saline_mixer': {'paddle': (0, -1, 0)},
        'block/signal_jammer': {'rotor': (0, 1, 0)},
        'entity/mecha/module/drill': {'bit': (0, 0, 1)},
    }
    if model in axes:
        tilts = axes[model]
        yield 'rotation', angles, {n: rotate(*(angles*f for f in xyz)) for n, xyz in tilts.items()}
    if model in ('block/relay_mast', 'block/relay_mast_mk2'):
        for pitch in (0, -20, 18):
            for extension in ((0, 4) if model.endswith('mk2') else (0,)):
                bones = {'dish': rotate(x=pitch, y=angles)}
                if extension:
                    bones['stage2'] = {'position': np.tile([0., extension, 0.], (len(angles), 1))}
                yield f'yaw_pitch_{pitch}_rise_{extension}', angles, bones
    if model == 'block/tesla_node':
        yield 'spin_and_aim', angles, {'torus': rotate(y=angles), 'pointer': rotate(y=-angles)}
    if model == 'block/turret_pedestal':
        for pitch in (0, -20, 20):
            yield f'yaw_pitch_{pitch}', angles, {'yaw': rotate(y=angles), 'pitch': rotate(x=pitch)}
    if model == 'block/centrifuge':
        # LabMachines.Centrifuge.clientTick, full load then coast down.
        speed = angle = swing = velocity = 0.
        samples = [(speed, angle, swing)]
        for t in range(260):
            target = float(t < 130)
            speed += (target - speed) * .0625
            if not target and speed < .005:
                speed = 0.
            angle += 45*speed
            velocity = .88*velocity + .08*(60*speed*speed - swing)
            swing += velocity
            if not speed and abs(swing) < .05 and abs(velocity) < .05:
                swing = velocity = 0.
            samples.append((speed, angle, swing))
        angles = np.arange(0, 260.01, .25)
        speed, angle, swing = (np.interp(angles, np.arange(len(samples)), values) for values in zip(*samples))
        for tilt in (0., 3.5):
            yield f'spin_ticks_tilt_{tilt}', angles, {
                'rotor': rotate(x=tilt*speed, y=angle),
                'hanger_n': rotate(x=swing), 'hanger_s': rotate(x=-swing),
                'hanger_e': rotate(z=swing), 'hanger_w': rotate(z=-swing)}
    if model in ('entity/shell/rover', 'entity/mecha/wheelhouse'):
        # WheelBones.apply, RoverAnimation.SPEC and MechaRig.wheels.
        rover = model.endswith('rover')
        front, rear, ratio = (35, -12, 0) if rover else (30, -9, 4)
        for direction in (0, -1, 1):
            bones = {'helm': rotate(z=direction*front*ratio)}
            for corner in ('fl', 'fr', 'rl', 'rr'):
                steer = front if corner[0] == 'f' else rear
                bones['steer_'+corner] = rotate(y=direction*steer)
                bones['wheel_'+corner] = rotate(x=angles)
            yield f'spin_steer_{direction*front}', angles, bones


def sweep(model):
    results = {}
    for name, samples, tracks in procedural(model):
        if not results:
            bones, boxes = local_geometry(model)
        missing = tracks.keys() - {bone['name'] for bone in bones}
        if missing:
            raise KeyError(f'{model}: {missing}')
        # On the tilted centrifuge one sample tube is loaded. MachineRenderers
        # omits its glass and sample on the three empty hangers.
        selected = boxes
        if name == 'spin_ticks_tilt_3.5':
            selected = [row for row in boxes if not re.fullmatch(r'hanger_[esw]\[[23]\]', row[1].name)]
        hits = scan(model, bones, selected, tracks, samples)
        results[name] = dict(samples=len(samples), hits=hits, unit='ticks' if '_ticks_' in name else 'degrees')
        print(model, name, len(samples), 'poses', len(hits), 'hits', flush=True)
    return results


def run(model, clips, step):
    bones, boxes = local_geometry(model)
    results = {}
    for name, clip in clips.items():
        pace = 10 if model == 'block/time_clock' and name == 'dial' else step
        ticks = timeline(clip, pace)
        tracks = {b: {ch: sample(k, ticks) for ch, k in channels.items()}
                  for b, channels in clip.get('bones', {}).items()}
        selected = boxes
        # Parachute.choose and walk leave the tied parcel behind on landing.
        if model.startswith('entity/redundancy_package') and name in ('land', 'water'):
            selected = [row for row in boxes if row[0] not in ('harness', 'pack', 'flap', 'tag')]
        if model == 'block/dna_sequencer':
            # MachineRenderers3 draws the normal plate or its alternate banner.
            variants = ('flag[1]', 'flag[0]') if name.startswith('tally') else ('flag[1]',)
            pairs = {}
            for omitted in variants:
                visible = [row for row in boxes if row[1].name != omitted]
                for hit in scan(model, bones, visible, tracks, ticks):
                    pair = hit['left'], hit['right']
                    if pair not in pairs or hit['peak'] > pairs[pair]['peak']:
                        pairs[pair] = hit
            hits = list(pairs.values())
        else:
            hits = scan(model, bones, selected, tracks, ticks)
        if hits:
            print(model, name, len(hits), 'hits', max(hits, key=lambda h: (h['span'], h['peak'])), flush=True)
        results[name] = dict(samples=len(ticks), hits=hits)
    print(model, len(results), 'clips', sum(x['samples'] for x in results.values()), 'poses', flush=True)
    return results


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--match', default='.', help='regex on model name')
    parser.add_argument('--step', type=float, default=.5, help='maximum ticks per sample except slow clock dial')
    parser.add_argument('--sweeps-only', action='store_true', help='sample code-driven rotations instead of clips')
    args = parser.parse_args()
    if not math.isfinite(args.step) or args.step <= 0:
        parser.error('--step must be finite and positive')
    args.output.parent.mkdir(exist_ok=True, parents=True)
    results = {}
    for path in sorted((ASSETS / 'animations').rglob('*.animation.json')):
        model = path.relative_to(ASSETS / 'animations').as_posix().removesuffix('.animation.json')
        if re.search(args.match, model):
            records = sweep(model) if args.sweeps_only else run(model, load(path)['animations'], args.step)
            if records:
                results[model] = records
    args.output.write_text(json.dumps(results, indent=2), encoding='utf-8')


if __name__ == '__main__':
    main()

