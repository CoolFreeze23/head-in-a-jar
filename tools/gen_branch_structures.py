#!/usr/bin/env python3
"""Build the Noggin & Sons branch templates for Java 1.21.1.

Run python tools/gen_branch_structures.py [--check]. Standard library only.
Both entrances look north (-Z). A rigid single pool with WORLD_SURFACE_WG
and absolute start height 0 puts y=0 in the top ground block. Omitted cells
leave the world alone. Only the rooms and covered openings contain explicit air.
"""
import argparse
import gzip
import json
from collections import Counter
from pathlib import Path
from struct import pack

ROOMS = ('clinic', 'canteen', 'research', 'garage', 'containment')


def office_name(room):
    return 'field_office' if room == 'clinic' else 'field_office_' + room


OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/data/headinajar/structure'
VERSION = 3955
RECORDS = 'headinajar:archaeology/branch_records'
TEAL = 'waxed_oxidized_cut_copper'
LOG = 'stripped_spruce_log'
BRICK = 'stone_bricks'
GLASS = 'light_blue_stained_glass'
PLASTER = 'white_terracotta'
MOSS = 'mossy_stone_bricks'


# The structure format uses only compounds, ints, ASCII strings and homogeneous
# lists here. Empty entity lists must be typed as lists of compounds.
def nbt(value):
    if isinstance(value, int):
        return 3, pack('>i', value)
    if isinstance(value, str):
        data = value.encode('ascii')
        return 8, pack('>H', len(data)) + data
    if isinstance(value, list):
        entries = [nbt(v) for v in value]
        kind = entries[0][0] if entries else 10
        assert all(t == kind for t, _ in entries)
        return 9, pack('>Bi', kind, len(entries)) + b''.join(data for _, data in entries)
    if isinstance(value, dict):
        payload = bytearray()
        for key, child in value.items():
            kind, data = nbt(child)
            payload.extend(bytes([kind]) + nbt(key)[1] + data)
        return 10, bytes(payload) + b'\0'
    raise TypeError(value)


class Branch:
    def __init__(self, name, size):
        self.name, self.size = name, size
        self.cells = {}

    def put(self, x, y, z, block, *, entity=None, **props):
        pos = (x, y, z)
        assert all(0 <= i < limit for i, limit in zip(pos, self.size)), (pos, self.size)
        state = {'Name': block if ':' in block else 'minecraft:' + block}
        if props:
            state['Properties'] = {k: str(v).lower() for k, v in sorted(props.items())}
        self.cells[pos] = state, entity

    def box(self, lo, hi, block, **props):
        for y in range(lo[1], hi[1]+1):
            for z in range(lo[2], hi[2]+1):
                for x in range(lo[0], hi[0]+1):
                    self.put(x, y, z, block, **props)

    def post(self, x, z, height):
        self.put(x, 1, z, 'andesite')
        self.box((x, 2, z), (x, height, z), LOG, axis='y')

    def slab(self, x, y, z, wood='spruce', top=False):
        self.put(x, y, z, wood + '_slab', type='top' if top else 'bottom', waterlogged=False)

    def stair(self, x, y, z, facing, material='spruce', top=False):
        self.put(x, y, z, material + '_stairs', facing=facing, half='top' if top else 'bottom',
                 shape='straight', waterlogged=False)

    def lamp(self, x, y, z, hanging=False):
        self.put(x, y, z, 'lantern', hanging=hanging, waterlogged=False)

    def shutter(self, x, y, z, facing):
        self.put(x, y, z, 'spruce_trapdoor', facing=facing, half='bottom', open=True,
                 powered=False, waterlogged=False)

    def button(self, x, y, z, floor=False):
        self.put(x, y, z, 'stone_button', face='floor' if floor else 'wall', facing='north', powered=False)

    def finds(self, barrel, gravel):
        self.put(*barrel, 'barrel', facing='north', open=False,
                 entity={'id': 'minecraft:barrel', 'LootTable': 'headinajar:chests/' + self.name})
        self.put(*gravel, 'suspicious_gravel', dusted=0,
                 entity={'id': 'minecraft:brushable_block', 'LootTable': RECORDS})

    def encode(self):
        blocks, states, indices = [], [], {}
        counts = Counter(s['Name'] for s, _ in self.cells.values())
        assert counts['minecraft:barrel'] == counts['minecraft:suspicious_gravel'] == 1
        office = self.name.startswith('field_office')
        assert sum(e is not None for _, e in self.cells.values()) == (3 if office else 2)
        assert counts['headinajar:training_model'] == int(office)

        def at(x, y, z):
            return self.cells.get((x, y, z), ({'Name': ''}, None))[0]['Name']

        # The entire approach must work when the original slope fills the first two blocks of headroom.
        approach = ([(x, z) for z in range(3) for x in (3, 4)] + [(9, 6), (3, 6)] if office else
                    [(x, 0) for x in range(7)] + [(x, z) for x in (0, 6) for z in (1, 2)] + [(5, 2)])
        for x, z in approach:
            assert at(x, 0, z) and at(x, 1, z) == at(x, 2, z) == 'minecraft:air', (self.name, x, z)
        if office:
            assert all(at(x, y, 1) == 'minecraft:air' for x in range(7, 11) for y in (2, 3))
        for (x, y, z), (state, entity) in sorted(self.cells.items(), key=lambda p: (p[0][1], p[0][0], p[0][2])):
            if state['Name'] == 'minecraft:suspicious_gravel':
                assert y == 1 and at(x, y-1, z) == 'minecraft:coarse_dirt'
                assert at(x, y+1, z) == 'minecraft:air'
                # Keep the top face brushable even when the biome places snow after the structures.
                assert any(at(x, h, z) not in ('', 'minecraft:air') for h in range(y+2, self.size[1]))
            if state['Name'] == 'minecraft:barrel':
                assert at(x, y, z-1) == 'minecraft:air'
            if state['Name'] == 'minecraft:air':
                assert y > 0
                # Even a hillside is cut only directly above a constructed surface. At the
                # template edge the eaves must cover it, so no rectangular air trench surrounds a building.
                assert any(at(x, h, z) not in ('', 'minecraft:air') for h in range(y))
                if x in (0, self.size[0]-1) or z in (0, self.size[2]-1):
                    assert any(at(x, h, z) not in ('', 'minecraft:air') for h in range(y+1, self.size[1]))
            if state['Name'] == 'minecraft:stone_button':
                assert at(x, y, z+1) in ('minecraft:' + LOG, 'minecraft:note_block') or (
                    state['Properties']['face'] == 'floor' and at(x, y-1, z) == 'minecraft:' + TEAL)
            key = (state['Name'], tuple(state.get('Properties', {}).items()))
            if key not in indices:
                indices[key] = len(states)
                states.append(state)
            block = {'pos': [x, y, z], 'state': indices[key]}
            if entity:
                block['nbt'] = entity
            blocks.append(block)
        _, data = nbt({'size': list(self.size), 'entities': [], 'blocks': blocks, 'palette': states,
                       'DataVersion': VERSION})
        # gzip.compress(..., mtime=0) used a platform-specific OS byte on Python 3.11 and 3.12.
        gz = bytearray(gzip.compress(b'\x0a\0\0' + data, compresslevel=9, mtime=0))
        gz[9] = 255
        return bytes(gz)


def field_office(room='clinic'):
    b = Branch('field_office', (13, 10, 11))
    # A masonry sill and small apron, worn through at the entrance and below the roof break.
    for x in range(1, 12):
        for z in range(2, 10):
            rim = x in (1, 11) or z in (2, 9)
            b.put(x, 0, z, (MOSS if (x + 2*z) % 5 == 0 else BRICK) if rim else 'spruce_planks')
    for x in range(1, 7):
        for z in range(2):
            b.put(x, 0, z, 'andesite' if (x+z) % 3 else 'cobblestone')
    for x, z in [(3, 2), (4, 3), (3, 4), (2, 6), (2, 7), (3, 7), (4, 7), (3, 8)]:
        b.put(x, 0, z, 'coarse_dirt')
    b.box((2, 1, 3), (10, 4, 8), 'air')
    for z in (2, 9):
        b.box((1, 1, z), (11, 1, z), BRICK)
        b.box((1, 2, z), (11, 3, z), PLASTER)
        b.box((1, 4, z), (11, 4, z), LOG, axis='x')
        for x in (1, 5, 6, 11):
            b.post(x, z, 3)
    for x in (1, 11):
        for z in range(3, 9):
            b.put(x, 1, z, MOSS if (x+z) % 4 == 0 else BRICK)
            for y in range(2, 5 + min(z-1, 10-z, 3)):
                b.put(x, y, z, LOG if y == 4 else PLASTER, **({'axis': 'z'} if y == 4 else {}))
        b.box((x, 2, 5), (x, 6, 5), LOG, axis='y')
    for x in (3, 4, 7, 8):
        b.box((x, 2, 9), (x, 3, 9), GLASS)
    for z in (3, 4, 6, 7):
        b.box((1, 2, z), (1, 3, z), 'glass')
    for x, y, z in [(1, 1, 4), (11, 1, 3), (9, 1, 9), (2, 1, 9), (10, 1, 2)]:
        b.put(x, y, z, 'cracked_stone_bricks')
    # Small side window looking onto the flue. Only one of its shutters still reaches the sill.
    b.box((11, 2, 7), (11, 3, 7), 'glass')
    for z, y in [(6, 2), (6, 3), (8, 3)]:
        b.shutter(12, y, z, 'east')
    b.slab(12, 1, 7, top=True)
    b.put(12, 2, 7, 'potted_dead_bush')
    b.shutter(12, 5, 5, 'east')
    b.shutter(12, 5, 6, 'east')
    b.put(11, 2, 3, 'mud_bricks')
    b.put(1, 2, 8, 'mud_bricks')
    b.slab(0, 1, 4, top=True)
    b.put(0, 2, 4, 'potted_fern')
    for x in (2, 5, 9):
        b.shutter(x, 2, 10, 'south')
        if x != 5:
            b.shutter(x, 3, 10, 'south')
    # Open entrance and the outside service window. A wall button powers the solid pier next to the bell.
    # Carve the covered apron too. Without this the door can open directly into a hillside.
    b.box((3, 1, 0), (4, 3, 2), 'air')
    b.box((7, 2, 1), (10, 3, 1), 'air')
    b.box((7, 1, 2), (10, 1, 2), 'spruce_planks')
    b.box((7, 2, 2), (10, 3, 2), 'air')
    b.button(6, 2, 1)
    b.put(7, 2, 2, 'bell', attachment='floor', facing='north', powered=False)
    b.put(10, 2, 2, 'flower_pot')
    for x in range(7, 11):
        b.slab(x, 1, 1, top=True)
        b.slab(x, 4, 1, TEAL)
    # Keep a clear sightline to the service button from the street. The former post at
    # (6, 0) left the control accessible only through a narrow side angle.
    b.box((6, 1, 0), (6, 3, 0), 'air')
    for x in (1, 5):
        b.post(x, 0, 4)
    b.box((1, 4, 0), (6, 4, 0), LOG, axis='x')
    b.box((1, 4, 1), (6, 4, 1), 'spruce_planks')
    b.lamp(2, 3, 1, hanging=True)
    # A dark ridge, short overhangs and a daylight hole above the spill. Exposed rafters cross the breach.
    for z in range(1, 11):
        rise = min(z-1, 10-z, 3)
        for x in range(13):
            if x <= 6 and z < 4 and min(x, 6-x) >= rise:
                continue
            if (x, z) in {(2, 6), (3, 6), (4, 6), (2, 7), (3, 7), (3, 8)}:
                continue
            if rise == 3:
                b.slab(x, 8, z, 'deepslate_tile')
            else:
                b.stair(x, 5+rise, z, 'south' if z < 5 else 'north', 'deepslate_tile')
    for z in (3, 8):
        b.box((1, 5, z), (11, 5, z), LOG, axis='x')
    b.box((1, 6, 6), (6, 6, 6), LOG, axis='x')
    # A surviving joist bridges the breach. Daylight still gets in on either side,
    # but snow can't settle directly on the suspicious gravel below.
    b.box((3, 6, 7), (3, 6, 8), LOG, axis='z')
    b.box((10, 5, 8), (10, 8, 8), 'bricks')
    b.slab(10, 9, 8, 'stone_brick')
    # Projecting timber gable. A lamp shines through the jar outline. The top button is the lid's valve.
    for z in range(4):
        for x in range(7):
            rise = min(x, 6-x)
            if rise < 3:
                b.stair(x, 5+rise, z, 'east' if x < 3 else 'west', 'spruce')
            else:
                b.slab(x, 8, z)
            for y in range(5, 5+rise):
                if z == 0 or z == 2:
                    b.put(x, y, z, 'spruce_planks')
    for x in range(2, 5):
        b.put(x, 5, 0, 'yellow_terracotta')
        b.put(x, 6, 0, GLASS)
        b.put(x, 7, 0, GLASS)
        b.slab(x, 8, 0, TEAL)
    b.put(3, 8, 0, TEAL)
    b.button(3, 9, 0, floor=True)
    b.lamp(3, 6, 1)
    b.put(3, 5, 1, 'spruce_planks')
    # Closed payroll desk, a form left out, a stool pushed aside and a cold stove.
    b.put(2, 1, 4, 'cartography_table')
    b.stair(3, 1, 5, 'west')
    b.put(7, 1, 4, 'crafting_table')
    b.slab(8, 1, 4, top=True)
    b.put(9, 1, 4, 'spruce_planks')
    b.put(7, 2, 4, 'air')
    b.put(9, 2, 4, 'potted_dead_bush')
    b.stair(8, 1, 3, 'north')
    b.put(10, 1, 8, 'furnace', facing='north', lit=False)
    b.box((10, 2, 8), (10, 4, 8), 'bricks')
    # The founder once took calls on the third shelf. Keep it conspicuously empty.
    for y in (1, 3, 5):
        for z in range(4, 7):
            b.slab(10, y, z, top=True)
    b.put(10, 2, 4, 'flower_pot')
    b.put(10, 2, 6, 'potted_fern')
    b.put(10, 4, 5, 'candle', candles=3, lit=False, waterlogged=False)
    b.put(10, 4, 6, 'flower_pot')
    b.lamp(7, 4, 8, hanging=True)
    b.put(2, 1, 7, 'gravel')
    b.put(2, 1, 8, 'moss_block')
    b.put(2, 2, 8, 'cobweb')
    b.put(4, 1, 8, 'gravel')
    b.put(3, 1, 8, 'moss_carpet')
    b.finds((9, 1, 7), (3, 1, 7))
    # Preserve the desk, approach, salvage, and DORIS coordinates for every rotation.
    b.name = office_name(room)
    training_bay(b, room)
    return b


def training_bay(b, room):
    """The rear counter shows an actual arrangement at model scale, with a different scene around it."""
    b.box((5, 1, 7), (7, 1, 7), 'spruce_planks')
    b.put(6, 2, 7, 'headinajar:training_model', facing='north', room=room)
    messages = [json.dumps({'translate': f'branch.headinajar.sign.{room}.{i}'}) for i in range(4)]
    b.put(6, 3, 8, 'birch_wall_sign', facing='north', waterlogged=False,
          entity={'id': 'minecraft:sign', 'front_text': {'messages': messages, 'color': 'black'}})
    if room == 'clinic':
        b.box((5, 1, 7), (7, 1, 7), 'smooth_stone')
        b.put(5, 2, 7, 'flower_pot')
        b.put(7, 2, 7, 'white_candle', candles=2, lit=False, waterlogged=False)
        b.put(5, 1, 6, 'redstone_wire', power=0)
        b.put(7, 1, 8, 'water_cauldron', level=1)
    elif room == 'canteen':
        b.put(5, 2, 7, 'cake', bites=4)
        b.put(7, 2, 7, 'brown_carpet')
        b.stair(6, 1, 6, 'south')
        b.put(7, 1, 8, 'composter', level=2)
        b.put(5, 1, 8, 'hay_block', axis='x')
    elif room == 'research':
        b.box((5, 1, 7), (7, 1, 7), 'polished_diorite')
        b.put(5, 2, 7, 'potted_red_mushroom')
        b.put(7, 2, 7, 'potted_brown_mushroom')
        b.put(5, 1, 8, 'bookshelf')
        b.put(7, 1, 8, 'water_cauldron', level=2)
    elif room == 'garage':
        b.box((5, 1, 7), (7, 1, 7), 'polished_andesite')
        b.put(5, 2, 7, 'grindstone', face='floor', facing='east')
        b.put(7, 2, 7, 'chain', axis='x', waterlogged=False)
        b.put(7, 1, 8, 'smithing_table')
        b.put(5, 1, 6, 'rail', shape='north_south', waterlogged=False)
    elif room == 'containment':
        b.box((5, 1, 7), (7, 1, 7), 'cracked_stone_bricks')
        for y in (1, 2, 3):
            b.put(5, y, 8, 'iron_bars', north=False, south=True, east=False, west=False, waterlogged=False)
        b.put(7, 2, 7, 'light_blue_stained_glass')
        b.put(5, 2, 7, 'chain', axis='y', waterlogged=False)
        b.put(7, 1, 6, 'moss_carpet')
        b.put(7, 3, 8, 'cobweb')
    else:
        raise ValueError(room)


def returns_kiosk():
    b = Branch('returns_kiosk', (7, 7, 6))
    # A three-sided roadside hatch. One rail, no door, and a lean-to roof rather than another house.
    b.box((1, 0, 1), (5, 0, 4), 'spruce_planks')
    for x, z in [(1, 1), (1, 2), (2, 1), (4, 1), (5, 1)]:
        b.put(x, 0, z, 'coarse_dirt')
    # Join the two side hatches under the eaves. Both the brush spot on the left
    # and the barrel on the right need their own standing room on uneven terrain.
    for x in range(7):
        for z in range(4 if x in (0, 6) else 1):
            b.put(x, 0, z, 'andesite' if (x + z) % 3 == 1 else 'coarse_dirt')
            b.box((x, 1, z), (x, 3, z), 'air')
    b.box((1, 1, 1), (5, 3, 4), 'air')
    for x in (1, 5):
        for z in (1, 4):
            b.post(x, z, 3)
    b.box((2, 1, 4), (4, 2, 4), 'spruce_planks')
    b.box((2, 3, 4), (4, 3, 4), 'yellow_terracotta')
    b.put(3, 3, 4, GLASS)
    b.put(1, 1, 3, 'gravel')
    b.put(1, 2, 3, 'cobweb')
    b.put(4, 1, 2, 'spruce_planks')
    b.put(4, 2, 2, 'white_carpet')
    b.put(2, 1, 3, 'composter', level=0)
    b.slab(3, 1, 2, top=True)
    # A cheaper chime than Head Office's bell. The note block needs open air above and ice below.
    b.put(2, 1, 2, 'packed_ice')
    b.put(2, 2, 2, 'note_block', instrument='chime', note=14, powered=False)
    b.button(2, 2, 1)
    b.box((1, 4, 1), (5, 4, 1), LOG, axis='x')
    b.lamp(4, 3, 1, hanging=True)
    for z in range(6):
        for x in range(7):
            if z == 5 and x in (0, 1):
                continue
            if z == 0:
                b.stair(x, 4, z, 'south', 'deepslate_tile')
            elif z <= 2:
                b.slab(x, 5, z, 'deepslate_tile')
            elif z == 3:
                b.stair(x, 4, z, 'north', 'spruce')
            else:
                b.slab(x, 4, z, 'spruce')
    # Small version of the window's three-colour jar badge.
    for x in (2, 3, 4):
        b.put(x, 4, 0, 'yellow_terracotta')
        b.put(x, 5, 0, GLASS)
        b.slab(x, 6, 0, TEAL)
    b.put(3, 6, 0, TEAL)
    b.finds((5, 1, 3), (1, 1, 2))
    return b


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--check', action='store_true', help='fail on differences without writing')
    args = ap.parse_args()
    for branch in (*map(field_office, ROOMS), returns_kiosk()):
        payload = branch.encode()
        path = OUT / (branch.name + '.nbt')
        if args.check:
            if not path.is_file() or path.read_bytes() != payload:
                raise SystemExit('Stale structure: ' + str(path))
        else:
            OUT.mkdir(parents=True, exist_ok=True)
            path.write_bytes(payload)
        print(f'{branch.name} {branch.size}: {len(branch.cells)} cells, {len(payload)} bytes')


if __name__ == '__main__':
    main()
