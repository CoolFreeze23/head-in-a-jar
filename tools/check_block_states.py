"""Audit the block states players see together. Run with python -B tools/check_block_states.py.

Use the Java property domains (including zero levels with no layer and properties
drawn only in the cell above) rather than inferring legal states from selectors.
Check every rotation, then test north-facing assemblies once per distinct model
combination. Like check_model_faces, this is a bind-pose, same-frame check,
not a renderer. It does not predict animations, glass or shader behaviour.
"""
from functools import lru_cache
from itertools import product
from math import cos, radians, sin
from pathlib import Path
from struct import unpack

from check_model_faces import ASSETS, DIRECTIONS, Box, geo_boxes, load, overlaps

FACING = ('north', 'east', 'south', 'west')
LAMP = ('off', 'ready', 'wait', 'work', 'low', 'fault')
TALL = (
    'galvanic_pile', 'saline_mixer', 'centrifuge', 'life_support_cradle', 'body_printer', 'gene_splicer',
    'cerebral_array', 'dna_sequencer', 'injection_rig', 'tesla_node', 'charging_dock', 'relay_mast',
    'relay_mast_mk2', 'turret_pedestal', 'body_locker', 'leyden_jar', 'leech_jar', 'downsizing_tank',
)
SINGLE = ('signal_jammer', 'time_clock', 'neural_socket', 'employee_mount', 'assembly_gantry')
WITH_GEO = (set(TALL + SINGLE) - {'leyden_jar'}) | {'separation_chair'}
ALIAS = {'life_support_cradle': 'cradle', 'assembly_gantry': 'gantry'}
MODELS = ASSETS / 'models/block'
PREFIX = 'headinajar:block/'


def numbers(high, low=0):
    return tuple(map(str, range(low, high + 1)))


def domains():
    props = {name: dict(facing=FACING, lamp=LAMP) for name in TALL + SINGLE}
    for name, levels in {
        'saline_mixer': dict(saline=4, water=4), 'body_printer': dict(saline=4),
        'gene_splicer': dict(stitch=3, stab=2), 'injection_rig': dict(serum=7, counter=1),
        'time_clock': dict(cards=8), 'leyden_jar': dict(level=4), 'leech_jar': dict(samples=3),
        'life_support_cradle': dict(saline=4), 'cerebral_array': dict(broth=4),
    }.items():
        props[name].update({key: numbers(n) for key, n in levels.items()})
    # The tank uses the original NONE enum slot. The single-cell Jammer has no top.
    props.update(
        machine_top=dict(facing=FACING, machine=tuple(map(kind, TALL)), lamp=LAMP, saline=numbers(7), stab=numbers(2)),
        treadmill=dict(facing=FACING, part=('foot', 'head'), running=('false', 'true'), dial=numbers(4)),
        safety_placard=dict(facing=FACING, notice=numbers(20)),
        safety_placard_addendum=dict(facing=FACING, notice=numbers(52, 21)),
        training_model=dict(facing=FACING, room=('clinic', 'canteen', 'research', 'garage', 'containment')),
        separation_chair=dict(facing=FACING), jarred_head=dict(facing=FACING), surgical_steel_block={},
        cranial_saline=dict(level=numbers(15)), nutrient_broth=dict(level=numbers(15)),
    )
    return props


def kind(name):
    return 'none' if name == 'downsizing_tank' else name


def top_state(name, state):
    # TallMachine.topState: four names share one level, two share the secondary level.
    level = next((state[key] for key in ('saline', 'broth', 'serum', 'level') if key in state), '0')
    above = ('body_printer', 'cerebral_array', 'charging_dock', 'downsizing_tank',
             'leyden_jar', 'life_support_cradle', 'relay_mast')
    return dict(facing=state['facing'], machine=kind(name), saline=level,
                lamp=state['lamp'] if name in above else 'off', stab=state.get('stab', state.get('counter', '0')))


def require(condition, message):
    if not condition:
        raise ValueError(message)


@lru_cache(None)
def sprite(texture):
    if texture.startswith('minecraft:'):
        return
    require(texture.startswith('headinajar:'), f'Unknown texture {texture}')
    path = texture.split(':')[1] + '.png'
    # PlacardNotices stitches these at atlas reload.
    paths = [path]
    if path.startswith('block/placard/'):
        paths = ['placard/' + language + '/' + Path(path).name for language in ('en_us', 'pt_br')]
    for rel in paths:
        with (ASSETS / 'textures' / rel).open('rb') as file:
            head = file.read(24)
        require(head[:8] == b'\x89PNG\r\n\x1a\n' and min(unpack('>II', head[16:24])) > 0, rel)


@lru_cache(None)
def model(name):
    data = load(MODELS / (name + '.json'))
    parent = data.get('parent', '')
    if parent.startswith(PREFIX):
        base = model(parent.removeprefix(PREFIX))
        data = {**base, **data, 'textures': {**base['textures'], **data.get('textures', {})}}
    else:
        require(parent in ('', 'minecraft:block/block', 'minecraft:block/cube_all'), f'{name}: {parent}')
    for texture in data.get('textures', {}).values():
        sprite(texture)
    return data


@lru_cache(None)
def boxes(name, dy=0, dz=0):
    data = model(name)
    result = []
    for i, e in enumerate(data.get('elements', [])):
        label = f"{name}[{i}] {e.get('name', '')}"
        lo, hi = e['from'], e['to']
        require(all(-16 <= a < b <= 32 for a, b in zip(lo, hi)), label)
        for side, f in e['faces'].items():
            key = f['texture'].removeprefix('#')
            require(key in data['textures'], f'{label}: {key}')
            if 'uv' in f:
                u, v, x, y = f['uv']
                require(u != x and v != y and min(u, v, x, y) >= 0 and max(u, v, x, y) <= 16, f'{label} {side} UV')
            if 'cullface' in f:
                axis, end = next((i, pair.index(side)) for i, pair in enumerate(DIRECTIONS) if side in pair)
                require(f['cullface'] == side and (lo, hi)[end][axis] == end * 16 and 'rotation' not in e,
                        f'{label}: invalid cullface {side}')
        if '_lamp_' in name:
            lit = e.get('neoforge_data') == {'block_light': 15, 'sky_light': 15} and not e.get('shade', True)
            require(lit == (not name.endswith('_off')), f'{label}: bad lamp light')
        frame = (str(e['rotation']),) if 'rotation' in e else ()
        result.append(Box(label, (lo[0], lo[1]+dy, lo[2]+dz), (hi[0], hi[1]+dy, hi[2]+dz),
                          frozenset(e['faces']), frame))
    # Both fluids use the fluid renderer. The turret's moving head owns the top cell.
    require(result or name in ('cranial_saline', 'nutrient_broth', 'turret_pedestal_top', 'surgical_steel_block'),
            f'{name}: empty model')
    return result


def states(path, props):
    data = load(path)
    if 'variants' in data:
        rules = [(dict(entry.split('=') for entry in key.split(',') if entry), value)
                 for key, value in data['variants'].items()]
    else:
        rules = [(part.get('when', {}), part['apply']) for part in data['multipart']]
    selectors = []
    for when, apply in rules:
        condition = {k: set(v.split('|')) for k, v in when.items()}
        for key, values in condition.items():
            require(values.issubset(props[key]), f'{path.stem}: {when}')
        require(apply['model'].startswith(PREFIX) and not apply.get('x'), str(apply))
        selectors.append((condition, apply['model'].removeprefix(PREFIX), apply.get('y', 0)))
    for tv in product(*props.values()):
        state = dict(zip(props, tv))
        names = []
        for condition, name, turn in selectors:
            if all(state[k] in values for k, values in condition.items()):
                # The jar is authored facing the opposite direction, as in JarredHeadBlock.getShape.
                expected = FACING.index(state.get('facing', 'north')) * 90 + (180 if path.stem == 'jarred_head' else 0)
                require(turn == expected % 360, f'{name}: {state} rotated {turn}')
                names.append(name)
        require(names and len(set(names)) == len(names) and ('variants' not in data or len(names) == 1),
                f'{path.stem}: {state} selects {names}')
        yield state, tuple(names)


def instruments(name, state):
    """State layers that may legitimately disappear at zero or depend on the other cell."""
    base = ALIAS.get(name, name)
    if name == 'time_clock':
        for i in range(1, int(state['cards']) + 1):
            yield f'time_clock_card_{i}'
    if name == 'treadmill':
        end = 'treadmill_' + state['part']
        yield end
        yield end + ('_belt_running' if state['running'] == 'true' else '_belt')
        if state['part'] == 'head':
            yield 'treadmill_dial_' + state['dial']
    if name == 'training_model':
        yield 'training_' + state['room']
    if 'notice' in state:
        # IDs 30..52 are reserved for future releases.
        yield 'safety_placard_' + (state['notice'] if int(state['notice']) < 30 else '0')
    if name == 'injection_rig':
        yield base + '_counter_' + ('rolling' if state['counter'] == '1' else 'still')
    if name == 'leyden_jar':
        yield base + '_top_knob' + ('_spark' if state['level'] == '4' else '')
    if name in ('relay_mast', 'signal_jammer'):
        yield base + ('_top' if name == 'relay_mast' else '') + '_own_' + state['lamp']
    if name not in TALL:
        return
    for key in ('broth', 'level', 'samples', 'saline', 'serum', 'stab', 'stitch', 'water'):
        if key not in state or state[key] == '0' and (key in ('level', 'samples') or
                                                     key == 'saline' and name == 'saline_mixer'):
            continue
        suffix = '_' + key + '_' + state[key]
        if key not in ('broth', 'serum', 'stab') and name != 'life_support_cradle':
            yield base + suffix
        if key in ('broth', 'saline', 'serum', 'stab'):
            yield base + '_top' + suffix


def layers(name, state, table):
    lower = table[name][tuple(sorted(state.items()))]
    upper = head = ()
    if name in TALL:
        upper = table['machine_top'][tuple(sorted(top_state(name, state).items()))]
    if name == 'treadmill' and state['part'] == 'foot':
        head = table[name][tuple(sorted(dict(state, part='head').items()))]
    if name in TALL + SINGLE:
        all_layers = lower + upper
        base = ALIAS.get(name, name)
        require(base in lower and (not upper or base + '_top' in upper), f'{name}: missing body in {all_layers}')
        lamps = [layer for layer in all_layers if '_lamp_' in layer]
        require(len(lamps) == 1 and lamps[0].endswith('_lamp_' + state['lamp']), f'{name} {state}: {lamps}')
    for layer in instruments(name, state):
        require(layer in lower + upper, f'{name} {state}: missing {layer}')
    return lower, upper, head


def check_meter():
    # The 4 x 4 opening on the console is flush with the needle. Its rotated
    # corners can enter the brass rim even when the upright box fits exactly.
    for dial in range(5):
        name = f'treadmill_dial_{dial}'
        [needle] = model(name)['elements']
        rotation = needle.get('rotation', {})
        require(rotation.get('axis', 'z') == 'z', f'{name}: wrong pivot axis')
        angle = radians(rotation.get('angle', 0))
        cx, cy, _ = rotation.get('origin', (8, 10.5, 2.5))
        for x, y in product(*list(zip(needle['from'], needle['to']))[:2]):
            u = cx + (x - cx) * cos(angle) - (y - cy) * sin(angle)
            v = cy + (x - cx) * sin(angle) + (y - cy) * cos(angle)
            require(6 < u < 10 and 9 < v < 13, f'{name}: needle touches bezel at {u:g}, {v:g}')


def main():
    props = domains()
    sources = {p.stem: p for p in (ASSETS / 'blockstates').glob('*.json')}
    require(sources.keys() == props.keys(), f'Block schema changed: {sources.keys() ^ props.keys()}')
    table = {}
    for name in props:
        table[name] = {tuple(sorted(st.items())): models for st, models in states(sources[name], props[name])}
    used = {m for states_ in table.values() for names in states_.values() for m in names}
    for m in sorted(used):
        boxes(m)
    for path in sorted(MODELS.glob('*.json')):
        model(path.stem)
    check_meter()
    seen = set()
    for name in props:
        if name == 'machine_top':
            continue
        geo = ASSETS / 'geo/block' / (ALIAS.get(name, name) + '.geo.json')
        moving = []
        if name in WITH_GEO:
            [geometry] = load(geo)['minecraft:geometry']
            moving = list(geo_boxes(geo, geometry['bones']))
        for key, models in table[name].items():
            state = dict(key)
            lower, upper, head = layers(name, state, table)
            if state.get('facing', 'north') != 'north':
                require(models == table[name][tuple(sorted(dict(state, facing='north').items()))],
                        f'{name}: different parts on rotation {state}')
                continue
            for bowl in range(5 if name == 'jarred_head' else 1):
                base = lower
                if name == 'jarred_head':
                    base += ('plinth_bowl', 'plinth_broth_' + str(bowl), 'plinth_spoon')
                assembly = base, upper, head
                if assembly in seen:
                    continue
                seen.add(assembly)
                cubes = moving.copy()
                for group, dy, dz in ((base, 0, 0), (upper, 16, 0), (head, 0, -16)):
                    for part in group:
                        cubes.extend(boxes(part, dy, dz))
                for error in overlaps(cubes):
                    raise ValueError(f'{name} {state}: {error}')
    print(f'{len(table)} blocks, {sum(map(len, table.values()))} states, {len(used)} selected models, '
          f'{model.cache_info().currsize} block models, {len(seen)} distinct assemblies')
    print('All selectors resolved. No exposed same-facing overlaps in the checked local frames.')


if __name__ == '__main__':
    main()
