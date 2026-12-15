"""Workshop liveries for the eight frames, three shells, and their interchangeable modules.

Read the declared Blockbench UVs. Keep the existing recesses, lamps, stamps, glass,
tinted fills, warning paint and wear layers. Primary panel colours are selected per
casting. All distances below are in texels on a face (16 per block).
"""
import json
from pathlib import Path

from PIL import Image


MASKS = ('_glowmask', '_veins', '_charge', '_firing')

# Named parts with fired petrol enamel. Keeping this list short leaves generous
# ivory, metal or fabric areas on either side. Names with a final "_" match pairs.
LIVERY = {
    'hopper': ('hull', 'flank_rim_', 'sensor_rim_', 'forearm_', 'hatch', 'beam_'),
    'bulwark': ('body', 'sensor_head', 'upper_arm_', 'lift_shoe_', 'rim_'),
    'colossus': ('cornice', 'shoulder_', 'face_t_', 'face_b_', 'merlon_', 'course'),
    'wheelhouse': ('guard_', 'bonnet', 'stern_', 'post_knuckle_'),
    'executive': ('roof_', 'lapel_', 'cuff_', 'hip_drum_'),
    'kite': ('tail_fan_', 'head_brow', 'ring_', 'shoulder_', 'neck'),
    'skitter': ('pod_b', 'brow', 'femur_', 'cuff_', 'ring_'),
    'chimera': ('ring_', 'forearm_', 'thigh_brace_', 'shoulder_', 'gill_cover_'),
    'lunk': ('carcass', 'shoulder_block_', 'forearm_', 'back_rim_', 'plinth'),
    'rover': ('tray', 'fork_', 'shelf_lip', 'lamp_housing_', 'rail_'),
    'spider_walker': ('visor', 'knee_', 'collar_', 'gland'),
}
# Module mounts have a shared finish. The accent sits on the support frame,
# leaving the functional tips, optics, indicators and material colours distinct.
SUPPORTS = (
    'plate', 'hatch', 'body', 'housing', 'tube', 'emitter_box', 'housing_',
    'yoke', 'backing', 'shoulder', 'rack', 'rack_', 'arm', 'saddle', 'boom',
    'skirt_panel', 'spine', 'fork', 'base', 'box', 'dish_back',
    'muffler', 'motor', 'motor_', 'hub', 'brace', 'cylinder', 'handle',
    'frame', 'frame_', 'bracket', 'flange', 'wrist', 'palm', 'hinge', 'post',
    'damper', 'ram_clamp_', 'line_clip', 'thigh_root', 'fin_root', 'shin_guard',
    'jaw_fixed', 'jaw_moving', 'stub', 'stem', 'pod_band_', 'jaw', 'clamp',
    'flap_plate', 'manifold', 'grip', 'collar', 'lid_band', 'slab',
)
ENGRAVED = ('label_', 'asset_tag', 'flag_plate', 'number_plate', 'nameplate',
            'badge', 'sensor_lens', 'vial_', 'blood', 'serum', 'eye_lens',
            'lamp_', 'lens', 'vein_', 'stalk_vein', 'thigh_vein', 'reticle',
            'cross', 'needle_bar', 'level_', 'glow', 'arc_', 'pilot_', 'flame_')
PETROL = {
    'e': ('t0', 't0.5', 't1', 't1.5', 't2', 't3'),
    's': ('s0', 't0', 't1', 't1.5', 't2.5', 't3'),
    'r': ('r0', 't0', 't0.5', 't1'),
}
# Each ramp is indexed in half steps.
MAX = {'s':10, 'r':6, 't':8, 'e':10, 'c':14, 'b':10, 'o':6, 'f':8, 'w':6}


def tone(m, step):
    i = max(0, min(MAX[m], step))
    return m + str(i // 2) + ('.5' if i % 2 else '')


def matches(name, parts):
    return any(name.startswith(p) if p.endswith('_') else p == name for p in parts)


def finish(model, n, side, x, y, w, h, k, enamel, heavy):
    """Place the local design before highlighting the underlying materials."""
    m = k[0]
    if m not in MAX:
        return k
    v = int(k[1:])
    edge = min(x, w - 1 - x)
    end = min(y, h - 1 - y)
    vertical = side not in ('up', 'down')
    top = side == 'up'
    large = w >= 5 and h >= 5
    if model == 'bulwark' and n == 'body_cross' and side == 'south':
        # Paired shutters, with an iron track down the middle. The light
        # nameplate above still stands proud of the inset.
        if 5 <= y <= 11 and edge >= 3:
            if edge == 11:
                return 's0' if x == 11 else 's2'
            if 5 <= edge <= 9 and 6 <= y <= 9:
                return ('t0', 't1', 's0', 't1')[y-6]
            if edge == 4 and y == 10:
                return 'c5'
            return 's1' if y != 11 else 's2'
    if model == 'bulwark' and n == 'body_cross' and side == 'north':
        # A broad twin-plate breastpiece with a central cast lock.
        if 2 <= y <= 8 and edge >= 2:
            if edge >= 9 and (edge >= 10 or 3 <= y <= 7):
                lock = ('000', '134', '232', '200', '200', '232', '010')
                return 'b' + lock[y-2][edge-9] if edge >= 10 else 's0'
            if edge == 2 or y == 2:
                return 't0'
            if y == 8:
                return 't2'
            if 4 <= edge <= 7 and y in (4, 6):
                return 's0' if edge != 7 else 's1'
            if 4 <= edge <= 7 and y in (5, 7):
                return 't2' if edge != 7 else 't1.5'
            return 't1' if edge > 3 else 't0.5'
    if model == 'hopper' and n == 'slab_f' and side == 'north':
        if 1 <= edge <= 4 and 1 <= y <= 4:
            return ('s0' if edge < 4 else 't0') if y % 2 else ('t2' if edge > 1 else 't1')
        if y == 5 and edge <= 1:
            return 'c5' if edge else 'b1'
    if model == 'hopper' and n == 'slab_b' and side == 'south':
        if k == 'e0' and edge >= 3:
            return 't0' if edge > 3 else 's1'
    if model == 'wheelhouse':
        if n.startswith('fender_') and top:
            # The dark stripe hugs the outer edge of each ivory wheel arch.
            outside = x if n.endswith('r') else w-1-x
            if outside == 0:
                return 'e4'
            if outside == 1:
                return 't1' if end >= 2 else 'c3'
            if outside == 2 and end >= 2:
                return 't1.5'
            if outside >= w-2 and end == 1:
                return 'b4' if outside == w-2 else 'b2'
        if n.startswith('guard_') and vertical and y == 0:
            return 'e4' if edge else 'e3'
        if n == 'bonnet' and top:
            # Twin ivory racing stripes and heat slots either side of the hood.
            if edge in (5, 6):
                return 'e4' if y >= h-2 else 'e3' if edge == 5 else 'e2'
            if 1 <= edge <= 3 and 2 <= y <= 7:
                return ('s0' if y % 2 else 't2') if edge > 1 else 't0'
        if n == 'tub' and vertical and y >= h-2:
            enamel = True
        if n.startswith('rim_') and m == 's' and edge > 0 and end > 0:
            enamel = True
    if model == 'kite':
        if n.startswith('membrane_'):
            if vertical:
                return 't1' if side == 'south' else k
            # Mirror the paired pennants across the bird's spine. The last two
            # rows trail the spar. Up and down face rows run opposite directions.
            dx = x if n.endswith('_l') else w-1-x
            dy = y if top else h-1-y
            outer = n.startswith('membrane_out')
            cut = (2 + dx//3) if outer else (1 + dx//5)
            if dy < cut:
                return ('t0.5' if not top or v <= 1 else 't1.5' if dy else 't1')
            if dy == cut:
                return 'b3' if top else 'b2'
            if outer and dx >= w-2:
                return 't2' if top else 't1'
        if n.startswith('fuselage_') and vertical and y >= h-3 and m == 'e':
            enamel = True
    if model == 'executive':
        if n.startswith('roof_') and top:
            # Ivory and gold piping matches the dress cuffs.
            if n in ('roof_f', 'roof_b'):
                trim = min(edge, y if n == 'roof_b' else h-1-y)
            else:
                trim = x if n == 'roof_r' else w-1-x
            if trim == 1:
                return 'b3' if edge <= 2 and w >= 16 else 'e3'
            if trim == 2:
                return 't0'
        if n.startswith('shoulder_pad_') and vertical:
            if y == 1:
                return 'b4' if x in (1, 2) else 'b3' if edge else 'b2'
            if y in (2, 3):
                return 't0' if y == 3 else 't1'
        if n.startswith(('thigh_', 'shin_')) and vertical and side in ('west', 'east'):
            if x == w//2:
                return 't1' if end > 1 else 't0'
            if x == w//2 + 1:
                return 'r1'
        if n.startswith('shoe_') and top and y > h-5:
            return 'r3' if 3 <= x+y-h <= 4 else 'r2'
    if model == 'chimera':
        if n == 'bulge_f' and side == 'north':
            if y in (1, 2, 3) and edge < 5:
                # A pair of short recessed, scalloped folds.
                return 'f' + ('34444', '23344', '32334')[y-1][edge]
        if n == 'hat_band' and vertical:
            return 't1' if edge > 1 else 't0'
        if n.startswith('hat_') and m == 'w' and top:
            return tone('w', 2*v + (1 if 2 <= x+y <= 6 else -1 if x+y > w+h-7 else 0))
        if m in 'fo' and large and side != 'down':
            # Small pinched folds beside the existing lobes and capillaries.
            if (x, y) in ((1, 2), (2, 2), (2, 1), (3, 1)):
                return tone(m, 2*v+1)
            if (w-x, h-y) in ((2, 3), (3, 2), (4, 2), (3, 3)):
                return tone(m, 2*v-1)
    if model == 'colossus':
        if n.startswith(('pylon_', 'jamb_')) and m == 'e' and vertical:
            enamel = y >= h-5 or y < 2
        if n.startswith('knee_pad_') and side == 'north' and 2 <= y < h-2 and edge >= 3:
            return ('s1' if y == 2 else 't2' if y == h-3 else 't1') if edge == 3 else 't0'
        if n.startswith('forearm_') and vertical and y >= h-3:
            enamel = True
    if model == 'skitter':
        if n == 'pod_a' and vertical and m == 'e':
            enamel = y >= h-3 or edge <= 2
        if n.startswith('femur_') and top and h >= 6 and y in (2, 3):
            return 'e3' if y == 2 else 'e2'
    if model == 'lunk':
        if n.startswith('drawer_') and side == 'north' and w == 16:
            # Three separate drawer tabs, a different tab colour on each.
            if x in (1, 2, 3):
                return {'drawer_1': ('c7','c4','c0'), 'drawer_2': ('b4','b3','b1'),
                        'drawer_3': ('t2','t1','t0')}[n][y]
        if n.startswith('pull_'):
            return 'b4' if top else 'b1' if side == 'down' else 'b3'
        if n.startswith('clip_lever_') and vertical and y <= 2:
            return 'c6' if y == 0 else 'c3'
        if n.startswith('forearm_') and vertical and y in (2, 3):
            return 's2' if y == 2 else 's1'
        if n.startswith('fist_') and m == 'r' and vertical and y == 0:
            return 's2' if edge else 's1'
    if model == 'rover':
        if n.startswith('strap') and m == 'o':
            if top or (vertical and y in (0, 1, 2, h-2, h-1)):
                return 'c6' if top else 'c3' if end == 1 else 'c1'
        if n.startswith(('hub_', 'knob', 'handle_')) and m == 's':
            return 'b4' if top else 'b1' if side == 'down' else 'b3'
        if n == 'tray' and top:
            if edge <= 1 and end <= 1:
                return 'b3' if end else 'b2'
            if edge == 2 or end == 2:
                return 't0'
    if model == 'spider_walker':
        if n.startswith('tin_') and m == 'e' and vertical and y >= h-2:
            enamel = True
        if n.startswith('lid_') and m == 'b' and vertical:
            return 't1.5' if edge else 't0'
    # Sleeve, split steel runners, sunken guide and small clips. Break the
    # guide early so it does not read as a continuous stripe top to bottom.
    if n.startswith(('thigh_', 'shin_', 'forearm_')) and vertical and large and m == 's':
        if h >= 11:
            if h-5 <= y <= h-3:
                if y == h-3:
                    return 's0'
                return ('t2' if y == h-5 else 't1') if edge else 't0'
            if 2 <= y < h-6 and side in ('north','south') and w >= 7:
                if edge == 1:
                    return 's1.5' if v >= 3 else 's0'
                if edge == 2:
                    return 's4.5' if v >= 3 else 's2'
                if edge >= 3 and y == 2:
                    return 'c5'
    if n.startswith(('tibia_', 'femur_')) and max(w, h) >= 8 and m in 'sb':
        d = edge if w > h else end
        if d in (1, 2):
            return ('c3' if d == 2 else 'b3') if m == 's' else ('t0' if d == 1 else 't1')
    if model not in LIVERY:
        # The large battery has a continuous retainer just below its charge
        # indicators. Centre it on the assembly so the band meets across the
        # different heights of the cells, uprights and back plate.
        if heavy and model == 'battery_rack' and vertical:
            if n.startswith('cell_') or n in ('rack_l', 'rack_r', 'plate'):
                row = y - h//2 + 1
                if 0 <= row < 5:
                    if n == 'cell_1c' and side == 'north' and edge >= 1:
                        if edge == 1:
                            return ('b3', 'b2', 'b2', 'b1', 'b0')[row]
                        return ('s3', 's1', 's1', 's0', 'b0')[row]
                    if n.startswith('rack_') and w == 2 and row in (1, 2):
                        return 'b5' if row == 1 and x == 0 else 'b2'
                    return ('b4', 'b3', 'b3', 'b2', 'b0')[row]
        if heavy and model == 'armor_plating' and n.startswith('plate_'):
            # A cast brass middle course with the same dark centre catch.
            if n == 'plate_1':
                if vertical:
                    if side in ('north', 'south') and x == w//2:
                        return ('s3', 's1', 's1', 's0')[y]
                    return ('b4', 'b3', 'b3', 'b1')[y]
                return ('b4' if edge == 0 or y == h-1 else 'b3') if top else 'b1'
            if vertical and y == 0:
                return 'e3' if edge else 'e2'
            if top:
                return 'e3' if y == h-1 else 'e2'
        # The common core hatch. Each gauge stays in its own original colours.
        if n == 'housing' and m == 'r' and side == 'north' and model != 'stealth_field':
            if edge >= 1 and 1 <= y < h-1:
                if w >= 8 and edge == 1:
                    return 't0'
                if y == h-2:
                    return 't1'
                return 's0' if y % 2 else 's1.5'
        if n.startswith('tile_') and m == 'w' and vertical:
            if side == 'north':
                return 'w3' if y == 0 and x < w-1 else 'w1' if y == h-1 else 'w2'
            return 'b2' if y < h-1 else 'b1'
        if n.startswith('cell_') and model == 'solar_skin' and side == 'north':
            return 't2' if x == y == 0 else 't1' if y == 0 else 't0'
        if n.startswith('disc_') and side == 'north' and edge == 1 and 1 <= y < h-1:
            return 'b1' if y == 1 else 'b4' if y == h-2 else 'b2'
        if n.startswith('coil_') and m == 'w' and vertical:
            return 'w1' if edge == 0 else 'w3' if x == 1 else 'w2'
        if n == 'spike_rod' and vertical and y in (h-3, h-2):
            return 'c5' if y == h-3 else 'b1'
        if n.startswith('cell_') and model == 'battery_rack' and vertical and y >= h-3:
            return 'b1' if y == h-1 else 'c0' if y == h-2 else 'c6'
        if n.startswith('fin_c') and model == 'radiator_fins' and side == 'north':
            if edge == 0:
                return 'c3'
            return 's3' if edge == 1 else 's5' if w//3 <= x < w//2 else 's4'
        if n == 'engine' and model == 'chainsaw' and m == 'w':
            if vertical and y >= h-2:
                return 't0' if y == h-1 else 't1'
            if top and 0 < edge and end == 1:
                return 'w1'
        if n in ('skirt_panel', 'slab', 'tub', 'box') and vertical and large:
            if y == h-2 and m in 'es':
                return 't1.5' if edge else 't0'
            if y == 1 and edge == 1:
                return 'b4'
        if n == 'shutter_plate' and m == 'w' and vertical and y == h-2:
            return 's1'
        if n in ('hatch', 'plate') and side == 'north' and w >= 4 and h >= 3:
            margin = int(w >= 6)
            if edge == margin and end == margin:
                return 'b4' if y < h//2 else 'b2'
        if n == 'tank' and m == 's' and vertical and h >= 8:
            if end <= 1:
                return 't0' if end == 0 else 't1'
            if x == 1 and y < h//2:
                return 's4'
        if n == 'crate' and m == 's':
            enamel = edge <= 1 or end <= 1
            if edge == 1 and end == 1 and vertical:
                return 'b4' if y == 1 else 'b2'
        if n == 'face' and model == 'riot_shield' and m == 'e':
            enamel = edge == 0 or y >= h-3 or (y < 2 and vertical)
        if n.startswith('plate_') and model == 'armor_plating':
            enamel = n != 'plate_1'
        if n.startswith('web_'):
            enamel = y >= h-2
        if n.startswith(('fin_blade', 'thigh_fin')) and m == 't':
            if y >= h-2:
                return 't0.5'
            if x == w//2 and 0 < y < h-3:
                return 't3'
        if n == 'bag' and vertical and m == 'r' and end == 1:
            return 'v1' if edge else 'v0'
        if n.startswith('rocket_') and vertical and m == 'e':
            if y == 1:
                return 'c3'
            if y >= h-3:
                enamel = True
    # Leave warnings, glass and emissive pixels alone. Only large uninterrupted
    # areas take a diagonal reflection or a die impression.
    if enamel and m in PETROL and not (m == 'r' and v == 0):
        k = PETROL[m][v]
        m, amount = k[0], int(float(k[1:])*2)
    else:
        amount = 2*v
    if side == 'down' or m not in 'ebtscr':
        return k
    if m == 'b':
        if amount <= 2:
            return k
        if w >= 8 and h <= 3:
            # Warm copper straps over long, cast-brass rails.
            if edge == 1:
                return 'c6' if y == 0 else 'c2'
            if edge == 2:
                return 'b2'
        if h >= 8 and w <= 3 and end == 1:
            return 'c5' if x == 0 else 'c2'
        if x+y in (max(1, w//3), max(1, w//3)+1) and y <= 3:
            return tone('b', min(10, amount+1))
        if amount == 6 and x > w*2//3 and y > 0:
            return 'b2.5'
        return k
    if m == 'r':
        if n.startswith(('tyre_', 'boot_', 'sole_', 'foot_')) and amount >= 2:
            if max(w,h) >= 6 and (x if w > h else y) % 4 == 1:
                return tone(m, amount-1)
        return k
    if m == 'c':
        if x == 1 and y < h-1:
            return 'c7' if y == 0 else 'c5.5'
        if x == w-1 and w >= 3:
            return tone('c', amount-2)
        if x+y == 3 and amount >= 6:
            return tone('c', amount+2)
        return k
    if w < 2 or h < 2 or amount == 0:
        return k
    if m == 't' and enamel and large and vertical and edge == 1 and y == 1 and w >= 8:
        return 'b4' if x == 1 else 'b3'
    if y == 0 and w >= 3:
        return tone(m, amount + (1 if 1 <= x <= w//2 else -1 if x >= w-2 else 0))
    if x == 0 and h >= 4 and 1 <= y < h//2:
        return tone(m, amount+1)
    if w >= 4 and h >= 3 and amount >= 2:
        if x+y in (w//3, w//3+1) and x >= 1 and 1 <= y <= min(4, h-2):
            return tone(m, amount+1)
        if (w-x,h-y) in ((2,2),(3,2),(2,3),(4,2)) and w >= 6 and h >= 5:
            return tone(m, amount-1)
        if x == w-1 and 1 <= y < h-1:
            return tone(m, amount-1)
    return k


def paint(key, im, colors, root):
    result = im.copy()
    stem = Path(key).stem
    if stem.endswith(MASKS):
        return result
    model = stem.removesuffix('_heavy')
    heavy = stem != model
    folder = root / 'art' / key.split('/')[1]
    if '/module/' in key:
        folder = folder / 'modules'
    path = folder / model / (stem + '.bbmodel')
    if not path.exists():  # the first three modules are beside modules_geo.py
        path = folder / (stem + '.bbmodel')
    doc = json.loads(path.read_bytes())
    assert im.size == (doc['resolution']['width'], doc['resolution']['height']), key
    src, dst = im.load(), result.load()
    reverse = {rgb: k for k, rgb in colors.items() if '.' not in k}
    parts = LIVERY.get(model, SUPPORTS)
    for cube in doc['elements']:
        if cube.get('type') != 'cube':
            continue
        name = cube['name']
        if name.startswith(('standin', 'si_')) or matches(name, ENGRAVED):
            continue
        enamel = matches(name, parts)
        for side, face in cube['faces'].items():
            if face.get('texture') != 0:
                continue
            a, b, c, d = map(int, face['uv'])
            u, v, w, h = min(a,c), min(b,d), abs(c-a), abs(d-b)
            for y in range(h):
                for x in range(w):
                    pixel = src[u+x, v+y]
                    if pixel[3] != 255:
                        continue
                    old = reverse.get(pixel[:3])
                    if old is None:
                        continue
                    new = finish(model, name, side, x, y, w, h, old, enamel, heavy)
                    if new != old:
                        dst[u+x, v+y] = (*colors[new], pixel[3])
    # Some glow and firing overlays cover only selected pixels of a larger
    # part. Restore their exact source under the mask, even for mixed faces.
    atlas = root / 'src/main/resources/assets/headinajar/textures' / key
    for suffix in MASKS:
        path = atlas.with_name(stem + suffix + '.png')
        if path.exists():
            with Image.open(path) as mask:
                alpha = mask.convert('RGBA').getchannel('A').point(lambda n: 255 if n else 0)
            result.paste(im, mask=alpha)
    return result
