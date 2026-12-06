"""Employee Mount (design C, the Cubicle, 0.8.4 at true size): geometry.

    python art/machines/employee_mount/mount_geo.py      # writes employee_mount.bbmodel and its placeholder PNG
    python art/machines/employee_mount/mount_anim.py     # then the clips (--review: the review copy and variants)

An office cubicle bolted to the machine it staffs (the machine is behind it, at +Z). 0.8.4: the employee sits in the
real Life Support Jar at 1:1 (drawn by the game, 14.3 px across the base, 15.95 to the valve), which takes the whole
desk, so the cubicle's parts move off the desk and up the partition, and the Mount stands two blocks tall (31 px).
The Mount takes villagers only, and every villager fits the jar's own glass: no Overflow Bell ever stands here.

Partition: 16 wide, up to y 30: ivory frame strips 2 deep (z 6..8) round a dark felt field set 1 px back (face at
z 7), a rubber kick under it, a brass cap rail on top (y 30-31, overhanging 1 px in front). Desk: 16 x 2 x 14 (y 4-6,
z -8..6) on two steel brackets; the jar stands on it at JAR, its back status light 0.2 px clear of the felt. On the
desk's front edge the brass nameplate (left of centre as seen) and the staff badge (code, the viewer's left); a copper
pay cup clipped to the front edge at the viewer's right, where the day's emerald stands.
Up the felt: the telephone over the jar's left shoulder (+X, the viewer's left: a dark wall set, y 22-26) with its
ivory handset hanging on its front (bone `receiver`); a steel shelf at the right (-X, y 21-22, over the lid) with the
rubber stamp on it (bone `stamp`); between them a memo, pinned; and the banker's lamp hung from the cap rail over the
lid, its 4x2x4 green shade the lamp lens (green paid, dark unpaid, amber nitwit), lighting the employee from above.

Ten-block motions: paid, the stamp lifts 6 px and thumps at every profession tic; unpaid, every 2,400 ticks the
handset is taken off the wall set, carried forward over the lid and down in front of the glass at the head's cheek,
held while the line is said, then hung up again.

The head (code, never modelled): the villager's head at 1:1 in the real jar, JarredHeadRenderer.drawJar at JAR (the
jar turns with the head past a little turn, as a player's does). The stand-in `standin_head` is its size.

Coordinates: px, origin at the block's bottom centre, y up, front -Z, +X is the mount's right (the viewer's left).
Rest height 31 (one block position, no top cell: the partition stands in the cell above, drawn and solid there).
"""
import base64
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
KIT = os.path.join(HERE, '..', 'kit')
if not os.path.exists(os.path.join(KIT, 'kit.py')):          # worktree disturbed: the scratch copy
    KIT = 'build/machines-review/scratch-employee_mount/kit'
sys.path.insert(0, KIT)
import kit  # noqa: E402

PATH = os.path.join(HERE, 'employee_mount.bbmodel')

JAR = (0, 6, -1)              # the Life Support Jar's base centre on the desk top (base 6-7.1, lid to 20.3, valve to 22)
HEAD_NECK = (0, 8.1, -1)      # the villager head's bottom centre in the jar (the stand-in's), facing -Z
HEAD_PIVOT = (0, 12.1, -1)    # the head's centre: the stand-in's review turns are about this point
HEAD_SCALE = 1.0              # 0.8.4: the head at its true size (8x10x8 + nose 2x4x2)
RECEIVER_PIVOT = (6, 24, 3)   # the hanging handset's centre
STAMP_PIVOT = (-5.5, 22, 1.5)  # the stamp die's bottom centre on the shelf


def model():
    m = kit.Model('employee_mount', budget=2)

    # ---- the partition, 16 wide and 30 tall: frame strips round a felt field set 1 px back, a kick, the cap rail.
    # One part (the frame).
    F = lambda n, f, t, mat='enamel': m.box(n, f, t, mat, part='frame')   # noqa: E731
    F('frame_l', [-8, 1, 6], [-7, 30, 8])
    F('frame_r', [7, 1, 6], [8, 30, 8])
    F('frame_b', [-7, 1, 6], [7, 2, 8])
    F('frame_t', [-7, 28, 6], [7, 30, 8])
    m.box('felt', [-7, 2, 7], [7, 28, 8], 'rubber')
    m.box('kick', [-8, 0, 7], [8, 1, 8], 'rubber')
    m.box('rail', [-8, 30, 5], [8, 31, 8], 'brass')

    # ---- the desk on two brackets (into the felt); the nameplate and the pay cup on its front edge
    m.box('desk', [-8, 4, -8], [8, 6, 6], 'enamel2')
    m.box('bracket_l', [3, 2, 2], [5, 4, 7], 'steel')
    m.box('bracket_r', [-5, 2, 2], [-3, 4, 7], 'steel')
    m.box('nameplate', [-3, 3, -9], [2, 5, -8], 'brass')
    m.box('pay_cup', [-7, 3, -10], [-3, 6, -8], 'copper')

    # ---- the telephone on the felt over the jar's left shoulder (+X): a dark wall set 4x4x3
    m.box('phone', [3, 22, 4], [7, 26, 7], 'rubber')

    # ---- the stamp's shelf on the felt at the right (-X), over the jar's lid (0.7 px clear of it), 7 deep so the
    # lifted stamp stays in front of the cap rail
    m.box('shelf', [-7, 21, 0], [-3, 22, 7], 'steel')

    # ---- the banker's lamp hung from the cap rail over the lid: a brass arm and the 4x2x4 shade that IS the lamp
    # lens (the `state_lamp` element: green paid, dark unpaid, amber nitwit); it lights the employee from above
    m.box('lamp_arm', [-1, 28, 1], [1, 30, 6], 'brass')
    m.group('state_lamp', 'static')
    m.box('lamp_lens', [-2, 26, -2], [2, 28, 2], 'lens', 'state_lamp')
    m.locator('lamp', [0, 26, 0])

    # ---- a memo pinned to the felt between the telephone and the shelf, above the valve
    m.box('memo', [-2, 23, 6], [1, 26, 7], 'zinc')

    # ---- bone 1, the receiver: an ivory handset hanging on the wall set's front (two 2x2x1 cups facing the set,
    # joined by a 2x2x1 grip in front of them, 6 tall); taken down to the glass at the head's cheek
    m.bone('receiver', list(RECEIVER_PIVOT))
    m.box('receiver_ear', [5, 25, 3], [7, 27, 4], 'enamel', 'receiver', part='receiver')
    m.box('receiver_mouth', [5, 21, 3], [7, 23, 4], 'enamel', 'receiver', part='receiver')
    m.box('receiver_grip', [5, 23, 2], [7, 25, 3], 'enamel', 'receiver', part='receiver')

    # ---- bone 2, the rubber stamp on the shelf: a dark rubber die 3x1x3, a copper neck 1x3x1, a brass knob 3x2x3;
    # lifts 6 px and thumps down at every profession tic while paid
    m.bone('stamp', list(STAMP_PIVOT))
    m.box('stamp_die', [-7, 22, 0], [-4, 23, 3], 'rubber', 'stamp', part='stamp')
    m.box('stamp_neck', [-6, 23, 1], [-5, 26, 2], 'copper', 'stamp', part='stamp')
    m.box('stamp_knob', [-7, 26, 0], [-4, 28, 3], 'brass', 'stamp', part='stamp')

    # ---- locators (static points: particles and sounds)
    m.locator('jar_top', [JAR[0], JAR[1] + 16.5, JAR[2]])   # payday sparkles over the valve
    m.locator('ear', [4, 12.5, -9])          # where the taken-down receiver is held, in front of the glass
    m.locator('phone', [6, 24, 4])           # the wall set (lift, clack, refusal rattle)
    m.locator('tray', [-5, 6, -9])           # the coin's clink in the pay cup
    m.locator('stamp', [-5.5, 22.5, 1.5])    # the stamp's thump

    # ---- contents drawn by the game (stand-ins never exported)
    m.anchor('pay', [-5, 6, -9], 'the emerald (FIXED, upright facing -Z, scale 0.25) while paid for today',
             standin=((3, 3, 1), 'lens_ready'))
    # the real Life Support Jar at 1:1 (drawn by JarredHeadRenderer.drawJar at JAR), to the whole pixel (the game's
    # is 14.3 across the base and lid, 13 the glass, to 15.95 at the valve; pipes out to 7.8 each side)
    x, y, z = JAR
    g = m.group('standin_jar', None)
    m.box('sj_base', [x - 7, y, z - 7], [x + 7, y + 1, z + 7], 'stand', g)
    m.box('sj_glass', [x - 6.5, y + 1, z - 6.5], [x + 6.5, y + 13, z + 6.5], 'glass', g)
    m.box('sj_lid', [x - 7, y + 13, z - 7], [x + 7, y + 14, z + 7], 'stand', g)
    m.box('sj_valve', [x - 2, y + 14, z - 2], [x + 2, y + 16, z + 2], 'stand', g)
    m.box('sj_pipe_l', [x + 6.5, y + 3, z - 0.5], [x + 7.5, y + 10, z + 0.5], 'stand', g)
    m.box('sj_pipe_r', [x - 7.5, y + 3, z - 0.5], [x - 6.5, y + 10, z + 0.5], 'stand', g)
    # the head: its own stand-in group pivoted at the head's centre (review clips turn it to show the tics)
    m.bone('standin_head', list(HEAD_PIVOT))
    # (its boxes are injected after the checks by post(); head_boxes() gives them)
    m.group('standin_mats', None, hidden=True)
    for i, mat in enumerate(('stand', 'standi')):
        m.box('si_mat_' + mat, [20 + 4 * i, 0, 20], [22 + 4 * i, 2, 22], mat, 'standin_mats')

    # ---- shapes (Java cell coordinates; one block position, the partition, the shelf, the phone and the lamp solid
    # in the cell above too: a large collision shape)
    m.shape('lower', (0, 0, 14, 16, 30, 16))      # partition
    m.shape('lower', (0, 30, 13, 16, 31, 16))     # cap rail
    m.shape('lower', (0, 4, 0, 16, 6, 14))        # desk
    m.shape('lower', (3, 2, 10, 13, 4, 15))       # its brackets
    m.shape('lower', (1, 6, 0, 15, 20, 14))       # the jar
    m.shape('lower', (6, 20, 5, 10, 22, 9))       # its valve
    m.shape('lower', (11, 21, 10, 15, 27, 15))    # phone and receiver
    m.shape('lower', (1, 21, 8, 5, 28, 15))       # shelf and stamp
    m.shape('lower', (6, 26, 6, 10, 30, 14))      # lamp
    return m


# ---------------------------------------------------------------------------------------------------------------------
# Clear glass placeholder (the Mixer's and Cradle's): frame and streaks opaque, the rest clear (cutout)
# ---------------------------------------------------------------------------------------------------------------------
GLASS_FRAME = (0xa8, 0xd0, 0xd9, 255)
GLASS_STREAK = (0xd0, 0xea, 0xe9, 255)


def clear_glass(d, png, names):
    from PIL import Image
    im = Image.open(png).convert('RGBA')
    px = im.load()
    for e in d['elements']:
        if e.get('type') != 'cube' or e['name'] not in names:
            continue
        for fname, face in e['faces'].items():
            u0, v0, u1, v1 = face['uv']
            xa, xb = sorted((int(u0), int(u1)))
            ya, yb = sorted((int(v0), int(v1)))
            for yy in range(ya, yb):
                for xx in range(xa, xb):
                    edge = xx in (xa, xb - 1) or yy in (ya, yb - 1)
                    px[xx, yy] = GLASS_FRAME if edge else (0, 0, 0, 0)
            if xb - xa >= 6 and yb - ya >= 6:
                for (sx, sy) in [(xa + 2, ya + 1), (xa + 1, ya + 2), (xb - 2, yb - 3)]:
                    px[sx, sy] = GLASS_STREAK
    im.save(png)


def head_boxes():
    """The villager head at HEAD_SCALE: (name, from, to, material) in model px, facing -Z. The head part's box is
    (-4, 0, -4)..(4, 10, 4) above the neck; the nose (-1, -1, -6)..(1, 3, -4) (vanilla: offset (0, -2, 0), box
    (-1, -1, -6) 2x4x2, model y down)."""
    s = HEAD_SCALE
    x, y, z = HEAD_NECK
    return [('si_head', [x - 4 * s, y, z - 4 * s], [x + 4 * s, y + 10 * s, z + 4 * s], 'stand'),
            ('si_nose', [x - 1 * s, y - 1 * s, z - 6 * s], [x + 1 * s, y + 3 * s, z - 4 * s], 'standi')]


def inject_head(d, m):
    els = {e['name']: e for e in d['elements'] if e.get('type') == 'cube'}
    gu = kit.nid(m.name, 'group', 'standin_head')
    node = next(n for n in d['outliner'] if isinstance(n, dict) and n['uuid'] == gu)
    for name, f, t, mat in head_boxes():
        sw = els['si_mat_' + mat]['faces']
        u = kit.nid(m.name, 'cube', name)
        d['elements'].append({'uuid': u, 'name': name, 'origin': [(f[i] + t[i]) / 2 for i in range(3)], 'color': 0,
                              'type': 'cube', 'from': [round(v, 4) for v in f], 'to': [round(v, 4) for v in t],
                              'box_uv': False, 'faces': {kk: {'uv': list(sw[kk]['uv']), 'texture': 0} for kk in sw},
                              'rescale': False, 'locked': False, 'light_emission': 0, 'render_order': 'default',
                              'allow_mirror_modeling': True, 'autouv': 0, 'visibility': True})
        node['children'].append(u)


def post(path, m):
    with open(path, encoding='utf-8') as fh:
        d = json.load(fh)
    png = os.path.splitext(path)[0] + '_placeholder.png'
    clear_glass(d, png, {c[0] for c in m.cubes if c[3] == 'glass'})
    with open(png, 'rb') as fh:
        d['textures'][0]['source'] = 'data:image/png;base64,' + base64.b64encode(fh.read()).decode()
    inject_head(d, m)
    with open(path, 'w', encoding='utf-8') as fh:
        json.dump(d, fh, indent=1)


if __name__ == '__main__':
    m = model()
    m.write(PATH)
    post(PATH, m)
    print(kit.shapes_java(m))
