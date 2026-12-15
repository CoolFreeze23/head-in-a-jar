"""Workshop fittings from the original named box UVs.

Brass sockets and end caps stand off the petrol support metal. The bearings
and seals stay dark. Saddles keep their own leathers, timber and woven bands.
Large ghast accessories are painted in two-pixel cells.
"""
import json
from pathlib import Path


def _boxes(root, name):
    model = name.replace('_gorget_polished', '_gorget_robe')
    for suffix in ('_wood','_gilt','_rusted','_husk','_pack','_glow'):
        model = model.replace(suffix, '')
    directory = root / 'art/entity'
    if name in ('mascot','retiree','on_leave_tag'):
        directory /= 'copper_looks'
    elif name.startswith(('ghast_', 'hivis_', 'cargo_', 'jar_booster')):
        directory /= 'ghast_looks'
    else:
        directory /= 'host_fit'
        part = name.split('_')[0]
        if part in ('aerial', 'special', 'personnel', 'stables'):
            directory /= part
        if name == 'sonar_dome':
            directory /= 'echolocation'
    data = json.loads((directory / (model+'.bbmodel')).read_text(encoding='utf-8'))
    for e in data['elements']:
        if e.get('type','cube') != 'cube' or 'uv_offset' not in e:
            continue
        if not any(f.get('texture') in (0,'0') for f in e['faces'].values()):
            continue
        dims = tuple(round(abs(b-a)) for a,b in zip(e['from'],e['to']))
        yield e['name'], *map(int, e['uv_offset']), dims


def _faces(u,v,dims):
    w,h,d = dims
    return (('U',u+d,v,w,d), ('D',u+d+w,v,w,d),
            ('E',u,v+d,d,h), ('N',u+d,v+d,w,h),
            ('W',u+d+w,v+d,d,h), ('S',u+2*d+w,v+d,w,h))


# Underside, shade, field, edge and polish.
_METALS = {
    'b': ('b1','b2','b3','b4','b5'),
    's': ('s0','s1','s2.5','s3.5','s5'),
    't': ('s0','t0','t1','t1.5','t2.5'),
    'e': ('e0','e1','e2','e3.5','e5'),
    'c': ('b0','c0','c3','c6','f4'),
}


def _finish(m, face, x, y, w, h):
    dark, shade, field, edge, glint = _METALS[m]
    if face == 'D':
        return dark
    if face == 'U':
        if min(w,h) == 1:
            return glint if x+y == 1 and max(w,h) >= 5 else edge
        if y == h-1 or not x:
            return glint if x < 2 and y > h-3 else edge
        if not y or x == w-1:
            return shade
        if w >= 6 and h >= 5 and x+y in (h-2,h-1) and x < w//2:
            return glint if x == 2 and y == h-3 else edge
        return field
    if h == 1:
        if w < 4:
            return field
        if x == w-1:
            return shade
        return edge if 1 <= x < min(4,w-1) else field
    if y == h-1:
        return dark if h >= 3 else shade
    if not y:
        return glint if x == 1 and w > 5 else edge
    if w >= 4 and x == w-1:
        return shade
    if w >= 6 and x+y in (3,4) and x:
        return edge
    return field


def _deck(face, x, y, w, h, m='b', paint='t', bolt='b'):
    # Cast edge with metal end caps. Bolt heads outside the jar's seating gasket.
    if face == 'D':
        return _METALS[m][0]
    if face != 'U':
        if w >= 8 and 2 <= x < w-2:
            return _finish(paint, face, x-2, y, w-4, h)
        return _finish(m, face, x, y, w, h)
    dx, dy = min(x,w-1-x), min(y,h-1-y)
    if dx == 1 and dy == 1:
        return _METALS[bolt][4]
    if dx == 1 and y in (2,h-1):
        return _METALS[bolt][0]
    if min(dx,dy) == 2 and min(w,h) >= 10:
        return _METALS[paint][1]
    return _finish(m if min(dx,dy) < 2 else paint, face, x, y, w, h)


def _socket(face, x, y, w, h, old):
    if old in ('r0','s0','b0') or face in ('U','D') or w < 5:
        return None
    if old[0] == 'r':
        return 't0' if not y else 'r1'
    if x in (1,w-2):
        return ('b5','b3','b1')[min(2,y)]
    if not y:
        return 'b4' if old[0] == 'b' else 's4'
    return 't1' if y < h-1 else 't0'


def _gorget(name,n,face,x,y,w,h,old):
    if 'tall' in name:
        if old.startswith('v'):
            return 'v3' if old == 'v2' and y == 1 and x in (1,2) else None
        if n.startswith(('claw','fork','socket')) and face == 'U':
            return 'v2'
        if n in ('cradle','collar') or n.startswith(('rail','shoe')):
            if face == 'U':
                return 'v1' if x+y in (2,3) or x == 0 else 'v0'
            if face != 'D' and w >= 5 and x in (0,w-1):
                return 's3'
        return None
    if n == 'bib':
        return 't0' if face == 'N' and x == y == 1 else None
    dx, dy = min(x,w-1-x), min(y,h-1-y)
    rivet = ((n == 'plate' and face == 'U' and dx == 1 and y in (1,h-3)) or
             (face in ('N','S') and n.startswith('lame') and dx == 1 and not y) or
             (n.startswith('rim') and w >= 8 and dx == 1 and not y))
    if 'wood' in name:
        if rivet:
            return 's4'
        if n == 'plate' and dx == (3 if w >= 14 else 2) and face in ('N','S','U'):
            return 's4' if y in (2,h-3) else 's1'
        if face == 'D':
            return 'q0'
        if face == 'U':
            if y % 4 == 0:
                return 'q1'
            knot = abs(x-(3 if y < 5 else w-4)) + abs(y % 4-2)
            if knot == 0:
                return 'q1'
            if knot == 1:
                return 'q3'
            return 'q2.5' if (x < w//2) == (y % 4 == 1) else 'q2'
        if y:
            return 'q0' if dx < 2 else 'q1'
        return 'q3' if x in (2,3,4,w-2) else 'q2'
    if rivet:
        return 'c6' if 'rusted' in name else 'b5'
    if 'rusted' in name:
        # Corrosion blooms cross the folded edge at two different lengths.
        if face == 'D':
            return 's0'
        a = abs(x-(w-4)) + abs((h-1-y) if face == 'U' else y)
        b = abs(x-1) + abs((h-2-y) if face == 'U' else y+1)
        if a <= 2 or b <= 1:
            return 'c4' if a == 1 else ('c0' if a == 2 else 'b1')
        return _finish('s',face,x,y,w,h)
    polished = 'polished' in name
    if face == 'D':
        return 's1' if polished else 'b0'
    if n.startswith(('plate','rim')) and face != 'U' and w >= 6:
        if dx < 2 or abs(2*x-w+1) <= 1:
            return 'b4' if not y else 'b2'
        return 't1' if not y else 't0'
    if face == 'U' and min(dx,dy) == 2 and min(w,h) >= 8:
        return 't0' if polished else 'b2'
    if polished and face == 'U' and dx and dy:
        return 's4.5' if x+y in (h-1,h) else 's3.5'
    return _finish('s' if polished else 'b',face,x,y,w,h)


def _stables(name,n,face,x,y,w,h,old):
    pack = name.endswith('_pack')
    husk = name.endswith('_husk')
    if name.startswith('stables_cuff'):
        if n.endswith('_collar'):
            return _deck(face,x,y,w,h,'s' if husk else 'b','s' if husk else 't')
        if n.endswith('_pin'):
            return _finish('s',face,x,y,w,h)
        if face == 'D':
            return None
        if '_band' in n:
            if face == 'U' or y == 0:
                return 'i5' if husk else 'q4'
            if y == h-1:
                return 'r0' if husk else 'd0'
            if w > 4 and min(x,w-1-x) == 1:
                return 'r2' if husk else 'd2'
            return 'r1' if husk else 'd1'
        # Caravan blanket. Preserve stripe heights and weave a light lozenge
        # into the centre of each coloured band.
        if old[0] in 'dkr':
            if abs(2*x-w+1) <= 1 and old[1] == '2':
                return 'i5' if husk else 'q4'
            return old[0]+('1' if old[1] == '1' else '2')
        if x in (0,w-1):
            return 'i2' if husk else 'q2'
        return 'i4' if husk else ('q3.5' if n.startswith('llama') else 'q4')
    if n.endswith(('_shelf','_crossbar')) or n == 'plate':
        return _deck(face,x,y,w,h,'s' if pack else 'b','s' if pack else 't')
    if n.endswith('_bib') and face == 'N':
        if x in (0,w-1) or y in (0,h-1):
            return _finish('b',face,x,y,w,h)
        if x in (1,w-2) and y in (1,h-2):
            return 'b5' if y == 1 else 'b2'
        if abs(2*x-w+1) <= 1 and y == 2:
            return 'b4'
        return 't0' if y == h-2 else 't1.5' if y <= 2 else 't1'
    if n.endswith(('_arm','_post')) or '_gusset' in n:
        return 'b4' if old == 's5' else _finish('t',face,x,y,w,h)
    if n.startswith('kit_clasp') and face == 'N':
        return (('b5','b4','b3'),('b3','t0','b2'),('b2','b2','b1'))[y][x]
    if n.startswith(('kit_pin','kit_rim')):
        return _finish('s' if pack else 'b',face,x,y,w,h)
    if n == 'riser' and face not in ('U','D') and y == 1:
        return 's3' if pack else 't1'
    if old[0] in ('m','q'):
        leather = old[0]
        if face == 'D':
            return leather+'0'
        if n.endswith('_pad') and face == 'U':
            if x in (1,w-2) and y % 3 == 1:
                return leather+'3'
            return leather+'1' if min(x,w-1-x) == 0 else leather+'1.5'
        if n == 'cap':
            if face == 'U':
                return leather+('2.5' if x+y in (4,5) else '2')
            return leather+('2' if not y else '1.5' if x < w-2 else '1')
        if w >= 2 and h >= 4 and not x and y % 3 == 2:
            return leather+'2.5'
        if old[1] != '0':
            return leather+('1.5' if x < max(1,w//2) else '1')
    return None


def _aerial(name, n, face, x, y, w, h, old):
    happy = name.endswith('happy')
    dx, dy = min(x,w-1-x), min(y,h-1-y)
    if n.endswith('_sleeve'):
        if face in ('U', 'D') or old[0] == 'x':
            return None
        if dy == 0:
            return 's0'
        if dy == 1:
            return 's3' if y == 1 else 's1'
        if happy:
            # The white reflective bands remain intact, clear of the orange fold.
            return 'h3.5' if x == 1 else 'h1.5' if x == w-1 else 'h2.5'
        if dy in (2, 3):
            if dx in (1, 2):
                return 'b5' if dy == 2 else 'b2'
            return 'b4' if dy == 2 else 'b3'
        if dx == 0:
            return 'b3' if not x else 'b2'
        if dx == 1:
            return 'b4' if x == 1 else 'b1'
        if y == 4:
            return 't0'
        if y == h-5:
            return 't1.5'
        if x+y in (w//2+2, w//2+3):
            return 't2'
        return 't1'
    if n.endswith('_knuckle') and face in ('W', 'E'):
        # Cast collar around the axle, inner steel land, copper bushing, brass pin.
        radius = max(abs(x-w//2+.5), abs(y-h//2+.5))
        if radius < 1:
            return old
        if radius < 2:
            return 'c6' if y < h//2 else 'c0'
        if radius < 3:
            return 's0'
        return _finish('s', face, x, y, w, h)
    if n == 'drum':
        if face == 'U':
            if min(dx, dy) <= 1:
                return 't1.5' if x <= 1 or y >= h-2 else 't1'
            return 's1'
        if old[0] == 'b':
            return 'b4' if y == h//2-1 else 'b2'
        return _finish('t', face, x, y, w, h)
    if n == 'pad':
        if face == 'U' and min(dx, dy) < 2:
            return 'r2' if x < 2 or y > h-3 else 'r1'
        return 'r1' if face == 'U' else 'r0'
    if n in ('cap', 'floor', 'hood', 'slew'):
        if n == 'hood':
            return _deck(face, x, y, w, h, 't', 'e')
        if n == 'cap':
            return _deck(face, x, y, w, h, 'b', 't')
        return _deck(face, x, y, w, h, 's' if happy else 'b', 't')
    if n.endswith('_collar') or n.startswith('bar_'):
        return _finish('t', face, x, y, w, h)
    if n.startswith('post_') and face not in ('U', 'D'):
        if dy in (1, 2):
            return 'b3' if dy == 1 else 'b1'
    return None


def _nautilus(n, face, x, y, w, h, old):
    if n in ('saddle', 'tray'):
        return _deck(face, x, y, w, h)
    if n in ('flange', 'bulkhead') and old[0] == 'b':
        if face in ('E','W','N','S') and min(x, w-1-x, y, h-1-y) == 1:
            return 'c6' if x == 1 or y == 1 else 'c0'
        if face in ('E','W') and 1 < x < w-2 and 1 < y < h-2:
            return 't1'
        if face == 'U':
            return _finish('b', face, x, y, w, h)
    if n.startswith(('hoop_', 'rail_', 'post_', 'belt_', 'strap_')) or n == 'lintel':
        if old in ('b5','b0'):
            return None
        if h >= 7 and face not in ('U', 'D'):
            if y in (1,h-2):
                return 'b4'
            if y == h-1:
                return 'b1'
            return 't1.5' if not x else 't0'
        if w >= 6 and x in (1, w-2):
            return 'b5' if not y else 'b2'
        return _finish('b' if n.startswith(('rail_', 'belt_')) else 't', face, x, y, w, h)
    if n.startswith('clamp_') and old == 's5':
        return 'b5'
    if n in ('hose_ring_cuff','hose_cuff','hose_clip','nozzle_ring'):
        return _finish('c', face, x, y, w, h)
    if n.startswith('fold_') or n in ('boot', 'hose_back'):
        if old == 'r2':
            return 's1' if x < w//2 else 'r1.5'
    if n.startswith('cheek'):
        return _finish('t', face, x, y, w, h)
    return None


def _personnel(name, n, face, x, y, w, h, old):
    dx = min(x, w-1-x)
    if 'sculk' in name:
        if n == 'flange':
            return _deck(face, x, y, w, h, 's', 's', 't')
        if n.startswith('fin'):
            return None
        # Consecutive pairs of luminous spores rather than independent bright dots.
        if face == 'D':
            return 'y0'
        if n.startswith('gasket'):
            if x in (2, 3, w-4) and y == 0:
                return 'y3' if x == 2 else 'y2'
            return 't1' if face == 'U' else ('t0' if x+y <= w-2 else 'y0')
        if n.startswith('drip'):
            return 'y2' if y == h-1 and face != 'U' else 't0'
        if x+y == 1 and min(w, h) >= 2:
            return 'y2'
        return 't1' if face == 'U' else 't0' if x < 2 else 'y0'
    if n in ('gauge', 'battery') or old[0] == 'w' or old == 'r0':
        return None
    if n in ('plate', 'deck'):
        return _deck(face, x, y, w, h, 's', 't', 'c') if 'copper' in name else _deck(face, x, y, w, h)
    if n == 'blanket':
        if face == 'U' and min(dx, y, h-1-y) == 1:
            return 'm4' if (x+y)%3 == 0 else 'd1'
        return 'm2' if face == 'U' else 'm0' if face == 'D' else 'd0'
    if n in ('pommel', 'cantle') or n.startswith('girth_'):
        if old == 'm3':
            return 'm2.5'
        if old == 'm1':
            return 'm1.5' if x < 2 else 'm1'
    if n.startswith('buckle_') and old != 's0':
        return _finish('b', face, x, y, w, h)
    if n.startswith('wall_'):
        if face in ('U','D'):
            return _finish('s', face, x, y, w, h)
        if y == 1 and dx in (1,2):
            return 'b4' if dx == 1 else 'b2'
        if y == 2 and dx in (1,2):
            return 's0'
        if y in (1,2):
            return 't1' if y == 1 else 't0'
        return 's4' if not y else 's0'
    if n.startswith(('gusset', 'corner')):
        return _finish('c' if 'corner' in n else 's', face, x, y, w, h)
    if n in ('strap', 'tongue_n', 'tongue_s'):
        if old[0] != 'c':
            return _finish('t', face, x, y, w, h)
    if n.startswith('rail_') or n in ('bar_lo', 'bar_hi'):
        return _finish('c', face, x, y, w, h)
    if n == 'floor' and face == 'U':
        if min(dx, y, h-1-y) < 2:
            return _finish('t', face, x, y, w, h)
        if old == 's3':
            return 's2'
    if n == 'backplate':
        if dx == 1 and y in (1,h-2):
            return 'b4'
        if y in (3, 5) and 2 < x < w-3 and face in ('N','S'):
            return 's0'
        return _finish('t', face, x, y, w, h)
    if n.startswith('clamp_'):
        return _finish('s' if y not in (1, h-2) else 'b', face, x, y, w, h)
    return None


def _special(name, n, face, x, y, w, h, old):
    # The lamp colours and nautical conventions, gauges and red overhang flag are signals.
    if n in ('lamps', 'gauge', 'flag') or n.startswith('light_'):
        return None
    if 'blast' in name:
        if n == 'buckle' and face == 'N':
            if old == 's4':
                return 'c7'
            if old == 's3':
                return 't1'
            return None
        if n == 'neck_band':
            if y == 0 and face not in ('U', 'D'):
                return 't1'
            if old == 's3':
                return 'c5' if x in (1, w-2) else 's1'
        if n == 'plate':
            return _deck(face, x, y, w, h, 's', 't', 'c')
        if n.startswith('clamp') and old != 'b4':
            return _finish('c', face, x, y, w, h)
        return None
    if n in ('saddle', 'tray', 'plate'):
        enamel = 'e' if 'turtle' in name else 't'
        return _deck(face, x, y, w, h, 'b', enamel)
    if n == 'housing' and old != 's0':
        if y in (1,3) and 0 < x < w-1 and face not in ('U','D'):
            return 't1.5'
        return _finish('t', face, x, y, w, h)
    if n == 'hull':
        if old in ('s5','s1') and face not in ('U','D'):
            return 'c7' if old == 's5' else 's0'
        return _finish('e' if y < h-2 and face != 'D' else 't', face, x, y, w, h)
    if n in ('nose_cap','chest_band'):
        return _finish('c', face, x, y, w, h)
    if n.startswith(('ring_', 'collar_', 'clamp_ring_')):
        if old == 'b5':
            return None
        if face in ('U', 'D'):
            return _finish(old[0], face, x, y, w, h)
        if x in (1, 2, w-3, w-2) and w > 7 and h <= 2:
            return _finish('b' if old[0] == 's' else 'c', face, x, y, w, h)
        return _finish('s' if 'heat' in name else 't', face, x, y, w, h)
    if n.startswith('clamp_') and old[0] == 's' and old not in ('s0','s4'):
        return _finish('t', face, x, y, w, h)
    if n == 'shield':
        if face == 'D':
            return None
        if face != 'U':
            return 'e3' if x < w-2 else 'e1'
        return 'e0' if old == 'e1' else ('e4' if y%4 == 1 else 'e2.5')
    if n.startswith('sink_') and old != 's0':
        return _finish('s', face, x, y, w, h)
    if n == 'grating' and old != 'r0':
        return _deck(face, x, y, w, h, 'b', 'c')
    if n.startswith(('post_', 'bar_', 'hoop_')):
        if h >= 6 and y in (1, h-2):
            return 't1'
        return _finish('b' if n.startswith(('post_', 'hoop_')) else 'c', face, x, y, w, h)
    if n == 'cap' and face == 'U':
        return 'r1' if min(x,y,w-1-x,h-1-y) < 2 else 'r2'
    if old[0] == 'q' and (n == 'pad' or n.startswith(('web_', 'belt', 'drop', 'girth', 'strap'))):
        if n == 'pad' and face == 'U' and min(w,h) >= 5:
            dx, dy = min(x, w-1-x), min(y,h-1-y)
            if min(dx,dy) == 0:
                return 'q1'
            if min(dx,dy) == 1:
                return 'q4' if (x+y)%3 == 0 else 'q2'
            if 'insulator' in name:
                return 'q2' if old == 'q1' else 'q3'
            return 'q2.5' if x+y < h else 'q3'
        if face not in ('U','D') and y == 1 and h > 2:
            return 'm4' if x == 0 else 'q3'
        return {'q4':'m4', 'q3':'m2', 'q2':'q1.5'}.get(old)
    return None


def _hardware(name, n, face, x, y, w, h, old):
    if name == 'sonar_dome':
        if n.startswith('bell_') and face == 'U':
            return 'b5' if x == 1 else 'b4'
        if n.startswith('throat_') and old == 'b4':
            return 'c6'
        if n == 'receiver' and old.startswith('s') and old not in ('s0','s4'):
            return _finish('t', face, x, y, w, h)
        if n in ('lid_strap','foot_l','foot_r') and old != 's0':
            return 'b4' if old == 's4' else _finish('t', face, x, y, w, h)
    if name == 'reducer_bushing':
        if old in ('b0','s0'):
            return None
        if n.startswith('bolt_'):
            return 'e5' if face == 'U' else 's3'
        if n.startswith('step_') and face != 'D':
            return _finish('t', face, x, y, w, h)
        if n.startswith('boss_') and face != 'D':
            return _finish('b', face, x, y, w, h)
    return None


def _ghast(name, n, face, x, y, w, h, old):
    if name == 'jar_booster':
        if n == 'back' and face in ('N','S'):
            if y in (0,h-1):
                return 't2' if not y else 'r0'
            if y == 6:
                return 'b3' if x in (2, w-3) else 'r1'
            if x in (0, w-1):
                return 't0'
            if x in (4, 9):
                return 't0'
            if x in (1, 5, 10) and y in (1, 2, 7, 8):
                return 't1.5'
            return 't1' if y < h-2 else 't0.5'
        if n.startswith('strap') and face != 'D':
            return 'm2' if old == 's2' else 'm0'
        if n == 'back_rail':
            return _finish('b', face, x, y, w, h)
        return None
    # Giant accessories are drawn to the ghast's own scale.
    x, y, w, h = x//2, y//2, w//2, h//2
    if name == 'ghast_shades':
        if n.startswith('lens') and face == 'N':
            if n.startswith('lens_low'):
                return 'r0' if y else ('t0' if x == 1 else 's0')
            if not y:
                return 'r1'
            if x+y in (4, 5):
                return 'g2' if x+y == 4 and y == 1 else 't1'
            if x+y == 8 and y in (1, 2):
                return 't0'
            return 's0' if y >= 2 else 'r2'
        if n == 'brow':
            if face == 'N' and x in (1,w-2):
                return 'b4' if y == 0 else 'b2'
            if face == 'U':
                return 't1.5' if x < 4 else 't1'
        if n == 'bridge':
            return _finish('b', face, x, y, w, h)
        if n.startswith('arm_') and face != 'D' and y == 0:
            return 't0'
    if name == 'ghast_tie':
        if n == 'knot' and face in ('N','S'):
            return (('k2','k2','k1','k1'), ('k1','k2','k1','k0'),
                    ('k1','k1','k0','k0'), ('k0','k0','k0','k0'))[y][x]
        if n.startswith('blade') and face in ('N','S'):
            if old == 'k3':
                return 't2.5'
            if n == 'blade_1' and y == 2:
                return ('b5','b4','b3','b2')[x]
            return 'k1.5' if x == 0 else 'k0.5'
    if name.startswith('hivis_band'):
        # Preserve every reflective texel, matching bright spots in both passes.
        if old.startswith('x'):
            return 'x3' if (x+y) % 19 in (0,1,2) else 'x2.5' if old == 'x3' else old
        if n.startswith('buckle'):
            if face in ('E','W') and y in (2,3) and 1 < x < w-2:
                return 'b1'
            return _finish('b', face, x, y, w, h)
        if n.startswith('lever'):
            return _finish('t', face, x, y, w, h)
        if old in ('h2.5','h3') and face in ('E','W'):
            return 'h2' if y in (1, h-2) else 'h3' if x in (2,3) else 'h2.5'
        if old == 'h4':
            return 'h3.5' if 3 <= x < w-3 else 'h3'
    if name == 'cargo_net':
        if n.startswith('eye_'):
            if face == 'D':
                return 'b1' if min(x,y,w-1-x,h-1-y) else 'b3'
            return _finish('b', face, x, y, w, h)
        if n.startswith('knot_'):
            return 't1' if face == 'U' else 't0' if y == 0 else 'q1'
        if old == 'q1' and n in ('mesh', 'belly'):
            return 'q0'
        if old == 'q2' and n in ('mesh', 'belly'):
            return 'q1.5'
        if old == 'q3':
            return 'q3.5'
    return None


def _copper(name, n, face, x, y, w, h, old):
    # The n ramp is multiplied by the employer's colour. Leave all portraits,
    # cords, pennants, grade positions and week symbols to the original renderer.
    if old.startswith('n') or n.startswith(('pennant', 'week_')):
        return None
    if name == 'on_leave_tag':
        if n == 'tag_card' and face == 'N':
            return (('m6', 'm0', 'm5'), ('m5','m5','m4'))[y][x]
        if n == 'tag_card' and face == 'S':
            return (('m4','m0','m3'), ('m3','m3','m2'))[y][x]
        if n == 'tag_thread':
            return 'q4' if face == 'U' else 'q1'
    if name == 'retiree':
        if n.startswith('card_'):
            if face == 'N' and old.startswith('b'):
                return 'b5' if not x and not y else 'b3.5' if y == 3 else old
            if face == 'N' and not x:
                return 'e5' if not y else 'e4'
            if face in ('E', 'W'):
                return 'e1.5'
        if n == 'ribbon_band' and face == 'N':
            return 'd1' if x in (0, w-1) else 'd2'
        if n == 'tie_blade' and face == 'N' and y == 1:
            return 't2.5'
        if n == 'tie_end' and face == 'N' and x == 0:
            return 't1'
    if name == 'mascot':
        if n == 'band' and face not in ('U','D') and old.startswith('d'):
            return 'd1' if y == 0 and x >= w-2 else 'd0' if y and x >= w-2 else old
        if n.startswith('towel') and face not in ('U','D'):
            if old == 'k2':
                return 'k1' if x >= w-2 else 'k2.5'
            if x == w-1:
                return 'e3' if not y else 'e2'
        if n.startswith('hat_'):
            if face == 'U' and old == 'w3':
                return 'A3' if not x and not y else 'w3'
            if face not in ('U','D') and x == w-1:
                return 'd1' if old == 'd2' else 'e3'
    return None


def _hat_layout(root, armor):
    # Baked models give us all five original sizes. The armour model packs the
    # same L boxes on a separate, narrower sheet, by decreasing island height.
    boxes = []
    for size in (('l',) if armor else ('xs', 's', 'm', 'l', 'xl')):
        path = root / 'src/main/resources/assets/headinajar/models/entity' / ('hard_hat_' + size + '.json')
        for e in json.loads(path.read_text(encoding='utf-8'))['elements']:
            dims = tuple(round(b-a) for a, b in zip(e['from'], e['to']))
            uv = e['faces']['north']['uv']
            u, v = (round(i*8)-dims[2] for i in uv[:2])
            if not armor:
                yield e['name'], u, v, dims
            else:
                w, h, d = dims
                boxes.append((-(h+d), -2*(w+d), e['name'], dims))
    u = v = shelf = 0
    for mh, mw, n, dims in sorted(boxes):
        if u-mw > 64:
            v, u, shelf = v+shelf, 0, 0
        yield n, u, v, dims
        u -= mw
        shelf = max(shelf, -mh)


def _hat(n, face, x, y, w, h, old):
    if face == 'D':
        return 't0' if n == 'brim' and min(x,y,w-1-x,h-1-y) else 'w0'
    if n == 'ridge':
        if face == 'U':
            return 'A3' if x == 0 and y >= h-2 else 'w3' if not x else 'w2.5'
        return 'w1.5'
    if n.startswith('brim'):
        if face == 'U':
            return 'w3' if y == h-1 or x == 0 else 'w2'
        return 'w1.5' if x < w-2 else 'w1'
    if n.startswith('dome'):
        # Match the original brass badge and keep the two-pixel teal emblem.
        if old in ('b4', 'b3', 't2', 't1'):
            return {'b4':'b5','b3':'b2','t2':'t3','t1':'t0'}[old]
        if face == 'U':
            return 'w3' if x < 2 or y == h-1 else 'w2'
        if y == h-1:
            return 'w1' if x < w-2 else 'w0'
        if n == 'dome_back' and face == 'S' and old == 'w1':
            return 'w1'
        return 'w3' if (x+y in (1,2) or not y and x < w//2) else 'w2'
    if face == 'U':
        return 'w3' if x+y in (h-1,h) or not x or y == h-1 else 'w2.5'
    return 'w2'


def paint(key, im, colors, root):
    name = Path(key).stem
    root = Path(root)
    out = im.copy()
    px = out.load()
    source = {tuple(rgb): k for k, rgb in colors.items()}

    def put(x, y, k):
        if k is not None and px[x, y][3]:
            px[x, y] = tuple(colors[k]) + (px[x, y][3],)

    # This is a uniform, full-model additive flash passed to RenderType.eyes.
    if name == 'golem_flash':
        return out
    if name == 'golem_lamp':
        for y, row in enumerate(('2332','2332','2332','1221')):
            for x, step in enumerate(row):
                put(x, y, 'A' + step)
        return out
    if name.startswith('tear_tracks_'):
        # All four stages share the track. The moving foot is still dark and
        # the last frame alone has the wet glint on the hanging droplet.
        for x0 in (40, 54):
            for y in range(44, 56):
                if px[x0,y][3]:
                    if y == 54:
                        put(x0, y, 'a6')
                    elif y < 54 and px[x0,y+1][3]:
                        put(x0, y, 'g2' if y < 46 else 'g0' if y < 49 else 'a1')
                        put(x0+1, y, 'a1' if y < 46 else 'a0')
        return out
    if name == 'cargo_net_line':
        for y in range(8):
            for x in range(4):
                put(x, y, ('q3.5','q2','q0.5','q1.5')[(x+y//2)%4])
        return out
    hat = name in ('hard_hat_model', 'hard_hat_layer_1')
    parts = _hat_layout(root, name.endswith('_1')) if hat else _boxes(root, name)
    if key.startswith('entity/ghast/'):
        painter = _ghast
    elif key.startswith('entity/copper_looks/'):
        painter = _copper
    elif name.startswith('personnel_gorget'):
        painter = _gorget
    else:
        painter = {'personnel':_personnel, 'special':_special, 'stables':_stables,
                   'aerial':_aerial}.get(name.split('_')[0], _hardware)
    for n, u, v, dims in parts:
        for face, left, top, w, h in _faces(u, v, dims):
            for y in range(h):
                for x in range(w):
                    i, j = left+x, top+y
                    pixel = px[i,j]
                    if not pixel[3]:
                        continue
                    args = face, x, y, w, h, source[pixel[:3]]
                    if hat:
                        k = _hat(n, *args)
                    elif n.startswith('socket_ring'):
                        k = _socket(*args)
                    elif name.startswith('nautilus'):
                        k = _nautilus(n, *args)
                    else:
                        k = painter(name, n, *args)
                    put(i, j, k)
    return out
