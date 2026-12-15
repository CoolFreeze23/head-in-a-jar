"""Workshop finishes for the machine family, from the project's box-UV models.

Ivory glazed instruments, dark running gear and petrol-painted castings. Brass
pins and lamp clips catch the light. Split castings use world texels so a
stripe or a recess continues cleanly over the adjoining box. Small moving
parts retain their original silhouettes and signals.
"""
import json
from pathlib import Path


# Undercut, shaded return, enamel, lit arris, polish. Each row is a material.
METALS = {
    'sea': ('t0', 't0.5', 't1', 't1.5', 't2.5'),
    'deep': ('s0', 't0', 't0.5', 't1', 't1.5'),
    'milk': ('e0', 'e1.5', 'e2.5', 'e3.5', 'e4.5'),
    'gold': ('b1', 'b2', 'b3', 'b4', 'b5'),
    'wire': ('b0.5', 'c0', 'c4', 'c6', 'f4'),
    'iron': ('r0.5', 's0', 's1', 's2', 's3'),
    'chrome': ('s1', 's2', 's3', 's4', 's5'),
    'wine': ('f0', 'f1', 'f1.5', 'f2', 'f3'),
}


def _casting(material, face, x, y, w, h):
    dark, shade, field, light, glint = METALS[material]
    if face == 'down':
        return dark
    if face == 'up':
        if min(w, h) > 3:
            if x == 0 or y == h-1:
                return glint if x == 0 and y == h-1 else light
            if x == w-1 or y == 0:
                return shade
            if 2 <= x <= 4 and x+y in (h-1, h):
                return light
        return light if min(w, h) <= 3 else field
    if h == 1:
        if w >= 5 and x in (0, w-1):
            return shade
        return light if w >= 6 and 1 <= x <= 2 else field
    if y == 0:
        return glint if x == 1 and w >= 4 else light
    if y == h-1 and h > 2:
        return dark
    if w > 3 and x == w-1:
        return shade
    if w > 4 and x == 0 and 0 < y <= 2:
        return light
    if w >= 5 and h >= 4 and x+y in (4, 5) and 1 <= x <= 3:
        return light
    return field


def _cabinet(x, y, w, h, trim='sea'):
    """Enamel door with a pressed reveal, kick rail, and two brass screws."""
    dark, shade, field, light, glint = METALS[trim]
    if y >= h-2:
        return (field if x > 1 else light) if y == h-2 else dark
    if y == 0:
        return 'e4' if x < w//2 else 'e3'
    if x in (1, w-2) and y == 1:
        return 'b2'
    if 2 <= x <= w-3 and 2 <= y <= h-4:
        if x == 2 or y == 2:
            return 'e1'
        if x == w-3 or y == h-4:
            return 'e3.5'
        return 'e2' if x+y > w//2 else 'e2.5'
    return 'e2.5' if x != w-1 else 'e1.5'


def _cushion(x, y, w, h):
    """Tufted, piped upholstery. The rolled edge catches light on the left."""
    if y == 0 or x == 0:
        return 't1.5'
    if y == h-1 or x == w-1:
        return 't0'
    if y in (h//3, 2*h//3) and x in (w//4, w-1-w//4):
        return 't0'
    if y in (h//3+1, 2*h//3+1) and x in (w//4, w-1-w//4):
        return 't1.5'
    return 't0.5' if x in (1, w-2) or y == h-2 else 't1'


def _surface(m, n, face, x, y, w, h, k, X, Y, Z):
    side = face not in ('up', 'down')
    top = face == 'up'
    front = face == 'north'
    back = face == 'south'
    lateral = face in ('west', 'east')
    def cast(material):
        return _casting(material, face, x, y, w, h)

    # Shared hardware. The bezel has a dark gasket and brass tabs, so even
    # a dim amber lens stays distinct. Keep the actual lens pixels untouched.
    if n == 'lamp_bezel':
        if w == h == 4:
            if y == 0:
                return ('b4', 's3', 's2', 'b3')[x]
            if y == 3:
                return ('b2', 's0', 'r1', 'b1')[x]
            return 's1' if x == 0 else 's0' if x == 3 else 'r0'
        return 's3' if top else 's0' if not side else 's1'
    if n in ('plinth', 'reg_plinth', 'island', 'slab') and m != 'neural_socket':
        return cast('iron')
    if n.startswith('foot_') and y == 0 and h > 1 and side:
        return 'r2'
    if n.startswith('bench_end'):
        if side and lateral:
            return _cabinet(x, y, w, h)
        if side:
            return ('e3.5', 'e2.5', 'e2.5', 'e2.5', 'e2.5', 'e2.5',
                    'e2', 'e2', 't1', 't0')[y]
    if n == 'bench_worktop':
        if top:
            return 's2' if y == h-1 and 4 <= x <= 9 else 's1' if min(x,y,w-x-1,h-y-1) == 0 else 'r1'
        if side:
            if x in (1,w-2):
                return 'b3' if y == 0 else 'b1.5'
            return ('t1.5' if 2 <= x < 6 else 't1') if y == 0 else 't0'
    if n in ('drawer_box', 'bench_band'):
        return cast('milk')
    if n == 'bench_shelf' and top:
        return 's1' if y == h-1 else 's0.5'
    if n.startswith('port_frame_') and k == 'b3':
        return 'c4' if y > 0 else 'b4'

    if m == 'body_printer':
        if n.startswith(('wall_l_', 'wall_r_')) and side:
            if k[0] != 'e':  # PHOTO lettering and the coin plate
                return k
            if Y >= 28 or Y < 6:
                return {30:'t2', 29:'t1.5', 28:'t0.5', 5:'b3', 4:'t1', 3:'t0'}[Y]
            if front or back:
                return 't1.5' if front else 't0.5'
            if (face == 'west') == n.startswith('wall_r'):
                return 's1' if Y in (6,27) else 's2'
            if n.startswith('wall_l'):
                # Upright behind the feed window, continuous over seven boxes.
                if Z in (-6,-5):
                    return 't1' if Z == -5 else 't0.5'
                if Z == -4:
                    return 'e3.5'
                if 12 <= Y <= 23 and 0 <= Z <= 5:
                    return 'e1' if Y == 23 or Z == 0 else 'e3'
                if (Z,Y) in ((-2,26), (5,26), (-2,7)):
                    return 'b2'
            return 'e3' if Y+Z in (22,23) and Z>-3 else 'e2.5'
        if n == 'marquee' or n == 'marquee_rim_l':
            if front and k == 'r1':
                return 'r1'
            if front and (k == 'e5' or (x in (9,10) and y in (1,2))):
                return k
            if front and n == 'marquee' and 5 <= x <= 14:
                return ('b4', 'b3.5', 'b3.5', 'b3')[y]
            return cast('wire') if n == 'marquee_rim_l' else cast('sea')
        if n == 'roof':
            if top and 2 <= x <= w-3 and 2 <= y <= h-3:
                return _cabinet(x-2, y-2, w-4, h-4, 'milk')
            return cast('sea')
        if n.startswith('curtain_') and front:
            if y in (0, h-1):
                return 'f0'
            if y == h-3:
                return 'b2' if k == 'f2' else 'f1.5'
            if k == 'f2' and x == 0 and y in range(2,8):
                return 'f2.5'
        if n == 'wall_back' and back:
            return _cabinet(x, y, w, h, 'deep') if y < 8 else cast('iron')
        if n.startswith('door_stile') and side:
            return 'c4' if y in (2,3,h-4,h-3) else 't1.5' if front else 't0'
        if n in ('bar','sleeve','head'):
            return cast({'bar':'gold','sleeve':'deep','head':'wire'}[n])

    if m == 'gantry':
        if n.startswith('slab_'):
            if 'rail' in n:
                return cast('chrome')
            if top:
                return 't1.5' if n.endswith('_top') else 't0'
            if side:
                if Y in (13,12,5,4,3):
                    return {13:'t2', 12:'t1', 5:'e1.5', 4:'t1', 3:'t0'}[Y]
                return 'e3' if Y == 11 else 'e2.5' if w>1 else 'e1.5'
        if n in ('upper_bar', 'fore_bar') and side:
            # Fixed enamel links. The scaled sleeves keep uniform columns.
            d = min(y,h-1-y)
            if d < 4:
                return ('s0','t0.5','t1.5','b3')[d]
            if x == 1 and y in (5,6,7):
                return 't1'
            return ('e4', 'e3', 'e2')[x]
        if n.startswith('tt_') and top:
            a,b=abs(X+.5),abs(Z+.5)
            if max(a,b) > 3:
                return 'b3' if a==b else 's2'
            if a == 2.5 and -2 <= Z <= 1:
                return 's3'
            return 't0' if a == 1.5 else 's1'
        if n == 'shade' and k != 'r0':
            return cast('gold') if not side or y <= 1 else cast('deep')
        if n == 'elbow' and k[0] == 's':
            return cast('deep')
        if n.startswith('reel_cap'):
            return cast('wire')

    if m == 'centrifuge':
        if n.startswith('canopy_'):
            if n.startswith('canopy_deck') and top and k[0] == 'e':
                # Small rotating-feed aperture retains its original brass lip.
                return 'e4' if X+Z in (-3,-2) else 'e3'
            if n.startswith(('canopy_ceiling', 'canopy_deck')):
                return k
            if not side:
                return cast('sea' if k[0] == 'w' else 'milk')
            if k.startswith('w'):
                if n.endswith(('_2','1')) and y == 2 and w == 2:
                    return 'b3'
                return ('t2','t1','t1','t0')[y]
            return ('e4','e3','e3','e1.5')[y]
        if n in ('drum_a','drum_b','housing'):
            if side:
                return ('t1.5','t0')[y] if n != 'housing' else ('e3','e1.5')[y]
            return 's2' if top else 's0'
        if n == 'post' and side and y >= 8:
            return 'b3' if y in (9,12) else 't1' if x == 0 else 't0'
        if n == 'hub':
            return cast('gold')
        if n.endswith('_sample') and side and x == y == 0:
            return 'f3'

    if m in ('relay_mast', 'relay_mast_mk2'):
        mk2 = m.endswith('mk2')
        if n == 'bowl' and front:
            # Pale stepped dish and a socket at the focus. Its dark back stays
            # dark so the rotation is legible even at distance.
            a,b = abs(x+.5-w/2), abs(y+.5-h/2)
            if max(a,b) < 2:
                return 't1' if mk2 else 'b3'
            if max(a,b) > w/2-1 or a+b >= w-3:
                return 'e2' if x+y < w else 'e3.5'
            if mk2 and (a == .5 or b == .5):
                return 'g2' if max(a,b) > 4 else 'e4'
            return 'e4' if x+y < w-1 else 'e5'
        if n.startswith('rim_') and not back:
            if len(n) == 6:
                return cast('wire' if mk2 else 'sea')
            if mk2:
                return cast('sea')
            if front and y == 0 and x in (1,2):
                return 'b5'
        if n == 'back_can' and back:
            if y in (2,h-3) and 1 < x < w-2:
                return 'r0'
            return cast('iron')
        if n == 'feed_horn':
            if front and x == y == 1:
                return 'r0'
            return cast('gold' if mk2 else 'chrome')
        if n.startswith('leg_'):
            if n == 'leg_collar':
                return cast('sea')
            if side and y in (1,2,h-3,h-2):
                return 'c5' if y == h-3 else 't0.5'
        if n in ('flange_lo','flange_hi','beacon_base'):
            return cast('deep' if n != 'beacon_base' else 'gold')

    if m == 'saline_mixer':
        if n.startswith(('fs_', 'k_', 'ws_','wing_')) or n == 'bs':
            if side:
                if Y in (13,12,4,3):
                    return {13:'t2',12:'t1',4:'t1',3:'t0'}[Y]
                if front and n == 'fs_r':
                    return 't0.5' if Y < 9 and 2<=X<=5 else 'e3'
                if lateral:
                    if Y in (6,8,10) and -4 <= Z <= -2 and X>0:
                        return 's1'
                    return 'e3' if Z in (-5,3) else 'e2.5'
                if back and n == 'bs':
                    return _cabinet(x,y,w,h)
            return cast('sea')
        if n == 'niche_back' and front:
            return 't0' if x in (1,w-2) and y>=2 else 's0' if y>3 else 'r0'
        if n.startswith('post_') and side:
            return 'c3' if y in (1,9) else 'b4' if x == 0 and y < 6 else 'b3'
        if n == 'lid':
            if top:
                if max(abs(X+.5),abs(Z+.5)) < 4:
                    return 't0'
                return cast('sea')
            if side and front and x in (6,7):
                return 'b4' if y == 0 else 'b2'
            return cast('sea')
        if n.startswith('cap_'):
            return cast({'cap_k_lid':'wire','cap_s_lid':'gold','cap_r_lid':'sea'}[n])
        if n == 'tap_knob':
            return cast('wine')
        if n == 'tap_housing':
            return cast('wire' if 1<=y<=3 and side else 'gold')
        if n.startswith('saline_') and k == 'l1' and side:
            return 'l0.5' if x == w-1 else 'l1.5' if x==1 and y<4 else k


    if m == 'body_locker':
        if n == 'counter' and side:
            if front:
                if 2 <= x < w-2 and 2 <= y < h-2:
                    return 't0.5' if x >= 3 and y >= 3 else 't0'
                return cast('milk')
            return _cabinet(x,y,w,h,'wire')
        if n == 'countertop':
            if top and 2 <= x < w-2 and 2 <= y < h-2:
                return 'm0' if y == 2 else 'b1' if x+y < 10 else 'b1.5'
            return cast('gold')
        if n.startswith('cheek_') or n == 'booth_back':
            if side and lateral:
                if 23 <= Y <= 24:
                    return 'b3' if Y == 24 else 'b1'
                if 15 <= Y <= 21 or 26 <= Y <= 30:
                    return 't1.5' if Z == 4 else 't0' if Z == -2 else 't1'
            return cast('sea')
        if n.startswith('portrait_'):
            return cast('gold')
        if n == 'staff_door' and back:
            return _cabinet(x,y,w,h,'wire')
        if n == 'awning':
            return cast('milk')
        if n == 'header' and side and not front:
            return cast('sea')

    if m == 'cerebral_array':
        if n.startswith('tier_'):
            if top:
                # Three dark work pads separated by exposed boards.
                u = int((X+24) % 16)
                if u in (0,15):
                    return 'b1'
                if y in (0,1,h-1):
                    return 'b0.5' if y==0 else 'b1.5'
                if u in (1,14) or y in (2,h-2):
                    return 't0.5'
                return 't0' if u <= 6 or y < 5 else 's0'
            if front and Y > 0 and h >= 12:
                if y in (0,1):
                    return 'b0' if y else 'b1.5'
                if y < 12 and int((X+24)%16) in (0,15):
                    return 's0'
                if 3 <= y < 10 and 2 <= (X+24)%16 <= 13:
                    return 's0' if y == 3 else 'r1'
            if back and k[0] != 'b' and h > 10:
                if (X+24)%16 in (0,15) or Y in (1,14,27):
                    return 'm0'
                return 'r1' if X < 0 else 'r1.5'
        if n.startswith('rail_') and side:
            if (X+24)%16 in (0,15):
                return 'b4' if y == 0 else 'b2.5'
            return 'b1.5' if y == 0 else 'b0.5'
        if n.startswith('cheek_') and lateral:
            if h > 6:
                if y < 3:
                    return ('e3.5','e2.5','b2')[y]
                if x in (0,w-1) or y==h-1:
                    return 't0'
                if x in (1,w-2) or y in (4,h-2):
                    return 't1' if y == 4 or x == 1 else 't0.5'
                return 't0' if x+y>12 else 't0.5'
            return cast('sea')
        if n.startswith('board_') and (front or back):
            return _cabinet(x,y,w,h)
        if n == 'urn_body':
            return cast('wire')

    if m == 'charging_dock':
        if n == 'column' and side:
            if y in (4,5,20,21,h-4,h-3):
                return 'b3' if y in (4,20,h-4) else 'c0'
            if y >= h-2:
                return 's1'
            if w == 4 and x in (1,2) and y > 12:
                return 't0' if x==1 else 't0.5'
            return 'e3' if x==0 else 'e2'
        if n.startswith('riser_'):
            return cast('deep')
        if n.startswith('rim_'):
            if top and abs(X+.5)>5 and abs(Z+.5)>5:
                return 'b4' if X>0 else 'b2'
            return cast('sea')
        if n == 'board':
            return cast('deep')
        if n == 'mat' and top and max(abs(X+.5),abs(Z+.5)) < 2:
            return 's1' if x in (3,6) else 's0'
        if n.startswith(('jaw_', 'cheek_')):
            return cast('wire')
        if n == 'blade' and side and y in (1,2):
            return 'c2'

    if m == 'cradle':
        if n == 'back_cushion' and front:
            return _cushion(x,y,w,h)
        if n == 'seat' and top:
            if x in (1, w-2) or y in (2,h-3):
                return 't0'
            return 't1.5' if y == h-2 or x == 2 else 't1' if y > 1 else 't0.5'
        if n == 'headrest':
            if front:
                return 't0' if y in (1, h-2) else 't1.5' if y == 0 else 't0.5'
            return cast('deep')
        if n.startswith('arm_top') or n == 'front_rail':
            if front and n == 'front_rail' and x in (1,2,w-2,w-3):
                return 'b4' if y == 0 else 'b2'
            return cast('sea')
        if n.startswith('arm_core') and side and lateral:
            if 2 <= x <= w-3 and 2 <= y <= h-3:
                return 'e1' if x == 2 or y == 2 else 'e3.5' if x==w-3 or y==h-3 else 'e2'
            return cast('milk')
        if n.startswith('stile_') and side and Y in (1,2,10,11,24,25):
            return 't1' if Y % 2 else 't0'
        if n == 'rear_board' and back:
            return _cabinet(x,y,w,h)
        if n == 'crest' and front and 6<=x<=11:
            return 'c5' if x in (6,11) else 'b4' if y == 0 else 'b2'

    if m == 'dna_sequencer':
        if n in ('body','disp_back'):
            if lateral and w>=6 and h>=6:
                if 1<=x<=w-2 and 1<=y<=h-2:
                    return 't0' if y == 1 or x == 1 else 't1.5' if y==h-2 else 't0.5'
                return cast('gold')
            return cast('sea')
        if n == 'keybed':
            if top and 1 <= x < w-1 and 1 <= y <= h-2:
                return 's0'
            return cast('gold')
        if n.startswith('disp_side_'):
            return cast('milk')
        if n.startswith('key_') and n.endswith('_cap') and top:
            if x == 0 and y == 1:
                return {'a':'j4','c':'t4','g':'A2','t':'R2'}[n[4]]

    if m == 'downsizing_tank':
        if n.startswith('post_'):
            if side and y in (1,2,h-3,h-2):
                return 'c6' if y in (1,h-3) else 'c0'
            return cast('deep')
        if n in ('ring','rail_f','rail_b','rail_l','rail_r'):
            if side and n == 'ring' and x in (0,1,w-2,w-1):
                return 'b3'
            return cast('sea')
        if n.startswith('drum_'):
            if side and Y in (25,26,27):
                return ('t0','t1','t1.5')[Y-25]
            if top and k[0]=='e':
                return 'e4' if X-Z in (-2,-3) else 'e3'
        if n.startswith('hoop_'):
            return cast('wire')

    if m == 'employee_mount':
        if n.startswith('frame_'):
            if side and Y in (2,3,25,26):
                return 'b2' if Y in (2,25) else 'b3'
            return cast('sea')
        if n == 'desk':
            if top:
                if min(x,y,w-x-1,h-y-1)==0:
                    return 'b2.5' if x==0 or y==h-1 else 'b1'
                if 2<=x<w-2 and 2<=y<h-2:
                    return 't0' if x==2 or y==2 else 't0.5'
                return 'b0.5'
            if side and x in (0,w-1):
                return 'b4' if y == 0 else 'b2'
        if n == 'felt' and front and x in (1,w-2):
            return 't0.5'
        if n == 'pay_cup':
            return cast('wire')

    if m == 'gene_splicer':
        if n in ('head','arm','pillar') and k[0] == 'r':
            if side and w > 3 and y == h-2 and 1<=x<w-1:
                return 'b2'
            return cast('deep')
        if n == 'deck' or n == 'cassette_body':
            return cast('chrome' if n == 'deck' else 'milk')
        if n.startswith('wheel_rim_') and lateral:
            return 'c6' if Y >= 25 or Z < -3 else 'c1' if Y < 19 else 'c4'
        if n.startswith('spool_') and 'flange' in n:
            return cast('wire' if n.startswith('spool_2') else 'gold')

    if m == 'injection_rig':
        if n in ('core','skin_low') or n.startswith(('skin_', 'side_')):
            if side:
                if 4 <= Y <= 8:
                    return 't1.5' if Y==8 else 't0' if Y==4 else 't1'
                if Y in (3,10):
                    return 't0'
                if Y == 18:
                    return 'e3.5'
                if k[0]=='e':
                    return 'e2.5'
        if n.startswith('belt_'):
            return cast('wire')
        if n == 'sheath':
            return k if k == 'r0' else cast('sea')
        if n == 'barrel' and front and x == 0 and y in (1,3,5,7):
            return 's2'

    if m == 'leech_jar':
        if n.startswith(('ped_a_', 'ped_b_')):
            if side and Y in (3,4,10,11):
                return {3:'t0',4:'t1',10:'t1',11:'t1.5'}[Y]
            if lateral and w >= 9:
                return _cabinet(x,y,w,h,'wine')
        if n in ('base','collar'):
            if side and x in (1,2,w-2,w-3):
                return 'b4' if y == 0 else 'b2'
            return cast('deep' if n=='base' else 'sea')
        if n == 'cap':
            return cast('wire')

    if m == 'leyden_jar':
        if n.startswith('strap_') and side:
            if y in (2,3,14,15,h-2):
                return 'b3' if y in (2,14) else 'b1'
            return 't1.5' if x == 0 and face in ('north','west') else 't0.5'
        if n.startswith(('ring_','bail_up')):
            return cast('sea')
        if n == 'bail_top' and side and 4<=x<=w-5:
            return 's2' if y == 0 else 'r1'
        if n == 'jar_south_all' and back:
            return cast('wire')
        if n.startswith('jar_') and k[0]=='c' and side:
            if Y in (4,12):
                return 'c1'
            if Y in (5,13):
                return 'c6'
        if n == 'base':
            return cast('iron')

    if m == 'neural_socket':
        if n.startswith('skin_') and side:
            if Y in (3,4,11,12):
                return {3:'t0',4:'t1',11:'e2',12:'e4'}[Y]
            if w >= 4 and x in (1, w-2) and y==2:
                return 'e1.5'
            return 'e2.5'
        if n.startswith(('nose_', 'deck_')):
            if top and max(abs(X+.5),abs(Z+.5))>7 and min(abs(X+.5),abs(Z+.5))<1:
                return 'b3'
            return cast('sea' if n.startswith('nose_') else 'deep')
        if n.startswith('claw_') and side:
            if y in (2,3):
                return 'c5' if y == 2 else 'c0'
            if x == 0 and y in (4,5):
                return 'b4'
        if n == 'plug':
            return cast('gold')

    if m == 'safety_placard':
        if n.startswith('frame_'):
            if front and (X in (-8,-7,6,7) and Y in (0,1,14,15)):
                return 'b4' if Y>=14 else 'b2'
            return cast('sea')
        if n == 'backplate':
            return cast('iron')

    if m == 'signal_jammer':
        if n.startswith('drum_') and 'rim' not in n:
            if side and Y in (3,4,8):
                return {3:'t0',4:'t1',8:'t1.5'}[Y]
            if lateral and 2<=x<=w-3 and y in (2,3):
                return 's0' if y == 2 else 's2'
        if n == 'band':
            if side and k[0]=='w' and y==0:
                return 'w3' if x<5 else 'w2'
            if top:
                return cast('deep')
        if n.startswith('fin_') and k[0]=='s':
            return 's4' if y==0 else 's3' if y==1 else 's2'
        if n == 'back_hatch':
            return cast('sea')

    if m in ('tesla_node','relay_mast','turret_pedestal') and n in ('base_a','base_b'):
        if side:
            # Intersecting cuboids share a band at the same world heights.
            if y in (0,4):
                return 't1.5' if y==0 else 't0'
            if y==3:
                return 't1'
            if x in (1,w-2) and y==1:
                return 'b3'
            if m=='tesla_node':
                return 'e3' if y==1 else 'e2'
            if m=='relay_mast':
                return 'e2.5' if x+y < w else 'e2'
            return 's3' if x+y in (4,5) else 's2'
        if top:
            a,b=abs(X+.5),abs(Z+.5)
            return 't1' if max(a,b)>4 else 's1'

    if m == 'tesla_node':
        if n.startswith('turn_'):
            return cast('wire')
        if n == 'collar_lo':
            return cast('gold')
        if n.startswith('ball_') and side and k=='b3':
            return 'b4' if X-Z+Y in (23,24) else 'b3'
        if n.startswith('torus_mid_') and side and k[0]=='s' and w>=8:
            return 's5' if x+y in (2,3) else 's4' if y==0 else 's3.5'

    if m == 'time_clock':
        if n=='cabinet' and k in ('s1','s0','s2'):
            if front and 2<=x<w-2:
                return k
            return cast('sea')
        if n == 'awning':
            if top and k[0]=='s' and 2 <= x < w-2 and 2 <= y < h-2:
                return 't0.5' if x+y>9 else 't1'
            return cast('deep')
        if n.startswith(('wing_', 'step_')):
            return cast('deep')
        if n.startswith('lip_'):
            return cast('wire')

    if m == 'treadmill':
        if n == 'hood_a' and front and x in (1,2,3,10,11,12) and 2 <= y <= 5:
            return 's1' if y in (2,4) else 'e3.5'
        if n in ('hood_a','hood_b') and k[0]=='e':
            if side and y in (0,h-2,h-1):
                return 't1.5' if y==0 else 't1' if y == h-2 else 't0'
            return 'e3' if top else 'e2.5'
        if n.startswith('rail_'):
            if side and w>=9 and Z in (-16,-15,4,5):
                return 'b3' if y<2 else 'b1'
            if top and abs(X+.5)>7:
                return 't1.5'
            if top:
                return 't0.5'
            if side:
                return ('t1','t0.5','s0')[y]
        if n.startswith('post_') and side and y in (2,3):
            return 't1.5' if y==2 else 't0'
        if n=='console' and k in ('s1','s2') and (not front or x<3 or x>=w-3):
            return cast('sea')

    if m == 'turret_pedestal':
        if n == 'tray':
            if top:
                if 1<=x<w-1 and 1<=y<h-1:
                    return 't0' if x in (1,w-2) or y in (1,h-2) else 't0.5'
                return cast('gold')
            return cast('sea')
        if n.startswith('jaw_'):
            return cast('gold' if y==0 else 'sea')
    return k



def _atlas(stem, model, out, colors, keys):
    px = out.load()
    for box in model['elements']:
        name = box['name']
        if ('uv_offset' not in box or box.get('type') != 'cube'
                or name.startswith(('si_', 'sj_', 'standin_'))):
            continue
        x0, y0, z0 = box['from']
        x1, y1, z1 = box['to']
        for face, info in box['faces'].items():
            if info.get('texture') != 0:
                continue
            u, v, end_u, end_v = map(round, info['uv'])
            w, h = abs(end_u-u), abs(end_v-v)
            u, v = min(u, end_u), min(v, end_v)
            for y in range(h):
                for x in range(w):
                    p = px[u+x, v+y]
                    if not p[3]:
                        continue
                    k = keys[p[:3]]
                    # Texel centres. Only the integer cell is used for stamping.
                    X = x0+x+.5 if face=='south' else x1-x-.5
                    Y = y1-y-.5
                    Z = z0+x+.5 if face=='west' else z1-x-.5
                    if face in ('up','down'):
                        Z = z1-y-.5 if face=='up' else z0+y+.5
                        Y = y1 if face=='up' else y0
                    elif face in ('north','south'):
                        Z = z0 if face=='north' else z1
                    else:
                        X = x0 if face=='west' else x1
                    value = _surface(stem, name, face, x, y, w, h, k,
                                     int(X//1), int(Y//1), int(Z//1))
                    if value != k:
                        px[u+x,v+y] = (*colors[value], p[3])


def paint(key, im, colors, root):
    stem = Path(key).stem
    keys = {tuple(v):k for k,v in colors.items()}
    out = im.copy()
    model = root/'art'/'machines'/stem/(stem+'.bbmodel')
    if model.is_file():
        _atlas(stem, json.loads(model.read_bytes()), out, colors, keys)
    else:
        _instrument(stem, out, colors, keys)
    return out



def _instrument_pixel(stem, x, y, frame, k):
    """The renderer samples small islands in 16px tiles. Keep the original
    borders, needle trajectories, lamp encodings and frame displacements."""
    if stem.startswith('lamp_') and 1<=x<=2 and 1<=y<=2:
        if x == 2 and y == 1:
            return {'r1':'s1', 'G2':'G2.5', 'R2':'R2.5', 'A2':'A2.5',
                    'A1':'A0.5'}.get(k,k)
        if x == 1 and y == 2 and k == 'r1':
            return 's0'
    elif stem.startswith('employee_mount_lamp_'):
        # Polished bevel over the banker's shade.
        if (y == 4 and x%4 == 1) or (x,y) in ((5,1),(6,2)):
            return {'G1':'G1.5','A1':'A1.5','A0':'A0.5','j1':'j1.5','R1':'R1.5',
                    'G2':'G2.5','A2':'A2.5','j2':'j2.5','R2':'R2.5'}.get(k,k)
        if y == 5 and x%4 == 3:
            return {'G1':'G0.5','A1':'A0.5','j1':'j0.5','R1':'R0.5'}.get(k,k)
    elif stem.startswith('gauge_') and 1<=x<=4 and 1<=y<=4:
        if k == 's1':
            return 'b2' if x==2 else 'b1'
        if k == 't3':
            return 'e3.5' if x+y<5 else 'e3'
        return {'t4':'e5','t2':'e1.5'}.get(k,k)
    elif stem.startswith('body_printer_saline_') and x<6 and 2<=y<12:
        if x in (0,3):
            return {'t0':'t0.5','l1':'l1.5','l0':'l0.5'}.get(k,k)
        if k == 't4':
            return 't2.5'
    elif stem.startswith(('cerebral_array_broth_', 'saline_mixer_water_')) and x in (1,2) and y>0:
        if x == 2:
            return {'t0':'s0', 't3':'t2.5', 't2':'t1.5',
                    'f2':'f1.5', 'f3':'f2.5', 'f4':'f3.5'}.get(k,k)
        if k == 't3':
            return 'l3'
    elif stem == 'centrifuge_balance' and x < 6 and y < 2:
        # Keep all the engraved marks in place.
        if k[0]=='w':
            return 'b4' if y == 0 else 'b3'
    elif stem.startswith('gene_splicer_stab_') and 1<=x<=4 and y<2:
        if k[0]=='t' and x in (1,4):
            return 't2' if y == 0 else 't1.5'
        if k == 'A0' and x == 4:
            return 'b0'
    elif stem.startswith('gene_splicer_stitch_') and 2<=x<=9 and y<=2:
        # Preserve every success stitch and the bright thread between them.
        if k == 'b4':
            return 'b4.5' if y == 0 else 'b3.5'
        if k == 's3':
            return 't1.5' if y==1 else 't0.5'
        if k == 's4' and y == 0:
            return 't2.5'
    elif stem.startswith('injection_rig_counter_') and 1<=x<=6 and 1<=y<=3:
        if k[0]=='e':
            return {'e2':'e1.5','e3':'e2.5','e4':'e3.5'}.get(k,k) if x%2==0 else k
    elif stem.startswith('injection_rig_globe_') and 12<=x<=35 and 6<=y<=8:
        # The lit globe receives a serum tint. Keep the white substrate.
        if x in (16,23,28,35) and k.startswith('e'):
            return 'e4' if stem.endswith('lit') else 'e3'
        if (x,y) in ((18,7),(19,7)) and stem.endswith('off'):
            return 'e5'
    elif stem == 'leyden_jar_knob_spark' and 4<=y<=7 and k[0]=='b':
        if y in (4,5) and x%4+y==6:
            return 'b5' if y==4 else 'b4'
        if x%4==3 and y>4:
            return 'b2'
    elif stem == 'neural_socket_level' and k == 'R2':
        if x in (1,14) or y in (1,14):
            return 'R1.5'
        if x+y in (6,7) and x<=5:
            return 'R2.5'
    elif stem.startswith('relay_mast_beacon_') and x<8 and y==3 and x%2==0:
        return 'R1.5' if stem.endswith('lit') else 'R0.5'
    elif stem.startswith('signal_jammer_grille_') and 1<=x<=3 and 1<=y<=4:
        if k=='r1':
            return 's1' if x==1 else 's0'
        if k=='r0' and x == 1:
            return 'r0.5'
    elif stem in ('saline_mixer_swirl','saline_mixer_ripple'):
        if k == 'l1' and (x in (0,7) or y in (0,5)):
            return 'l0.5'
        if k == 'l2' and stem.endswith('ripple'):
            return 'l2.5' if 1<=x<=3 else 'l1.5'
        if k == 'l3' and stem.endswith('swirl') and (x>5 or y>4):
            return 'l2.5'
    elif stem.startswith('treadmill_belt'):
        # The splice and all wear move together, one texel per frame.
        v = (y-frame)%16
        if x in (3,12):
            return ('s1','r1','r1.5','r1.5')[v%4] if v not in (8,9) else k
        if 4<=x<=11 and v==8 and k=='s3':
            return 'b3' if x in (5,11) else 's4'
        if 4<=x<=11 and v not in (8,9):
            if v%4==0:
                return 's2' if x in (4,5,6) else 's1.5'
            if v%4==3:
                return 'r2.5'
    elif stem == 'galvanic_pile_felt':
        # Same single moving bead, reflected in cool metal.
        return {'r2':'s0.5','r3':'s2'}.get(k,k)
    return k


def _instrument(stem, out, colors, keys):
    if stem.endswith('_glowmask'):
        return
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x,y]
            if p[3]:
                k = keys[p[:3]]
                v = _instrument_pixel(stem,x,y%16,y//16,k)
                if v != k:
                    px[x,y] = (*colors[v], p[3])
