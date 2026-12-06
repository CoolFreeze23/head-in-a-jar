"""Cerebral Array (design B, the Board Room Stand, 0.8.4 at true size): geometry.

    python art/machines/cerebral_array/array_geo.py      # writes cerebral_array.bbmodel and its placeholder PNG
    python art/machines/cerebral_array/array_anim.py     # then writes the clips into it (and the review copies)

A jury box of three raked rows, three seats a row. 0.8.4: each member sits in the real Life Support Jar at 1:1 (drawn
by the game: 14.3 px across the base, 15.95 to the valve, the side pipes out to 7.8), so the box is three blocks by
three (48 x 48 px, centred on its block) and stands three blocks tall to the back boards (the chairman's urn and gavel
on their name rail above, 58 px). Faces -Z; +X is the machine's right (the viewer's left).

Rows (front to back): jar base centre z ROW_Z = -16, 0, 16; floor top y H = 2, 15, 29. Each row stands 13-14 px over
the one in front, so the heads of the row behind clear the lids in front: from the front every face is seen whole,
only the valves stand before the chins. Each row has a 2 px wood rail at its front edge (the jury box's rail; it hides
the jars' base plates), the tiers under the rows are the dark bay, an ivory cheek strip runs up each tier's ends.

The back row's centre seat is the Gallery (CerebralArrayBlockEntity.GALLERY). A head that comes in an Overflow Bell
sits there and nowhere else, one at a time; its bell stands back over the open centre bay (no back board in the
middle), BELL_Z by bell, and the two gallery seats beside it are withdrawn: the bone `withdrawn` holds a yellow placard
for each, shown by the code while the bell sits (and the seat is empty).

The chairman's furniture: on the gallery's back boards (x 8..23 each side, to y 48) the broth gauge (a 2x3 window on
the left board, the `state_broth` face) and the lamp (the right board); above them the bone `chair` (no motion: it
only carries what stands over 48 px, past a block model's reach): the brass name rail, the tea urn on the left, the
gavel's sound block on the right; and on the block the gavel (its own bone, `gavel`).

Voting cards: one bone per seat (card_1..9), a 6x1x4 card lying on the jar's lid at its front edge, hinged there; it
flips up to stand in front of the valve. The Gallery's card is moved by the code onto a bell's lid.

Seats are numbered 1-9 as the ripple runs: front row first, from the viewer's left (+X) to the right, then the middle
and back rows. Seat i: row (i-1)//3, x = SEAT_X[(i-1)%3].
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
_kit = os.path.join(HERE, '..', 'kit')
if not os.path.exists(os.path.join(_kit, 'kit.py')):       # the worktree checkout fallback (a scratch copy)
    _kit = 'build/machines-review/scratch-cerebral_array/kitcopy'
sys.path.insert(0, _kit)
import kit  # noqa: E402

PATH = os.path.join(HERE, 'cerebral_array.bbmodel')
REVIEW = 'build/machines-review/cerebral_array_review.bbmodel'
REVIEW_VOTE = 'build/machines-review/cerebral_array_review_vote.bbmodel'

SEAT_X = [16, 0, -16]    # left to right as the viewer sees it
ROW_Z = [-16, 0, 16]     # jar base centre z, front row first
H = [2, 15, 29]          # floor top y (the jar's foot), rows 0-2
LID = 14.3               # the jar's lid top over its foot (JarModel at JarRenderer.WIDE)
LID_HALF = 7.15          # half the jar's lid
BELL_Z = {16: 16, 24: 17}   # the Gallery bell's foot centre z, by its room (Bell S, Bell M)
TOP = 48                 # the back boards' top: everything over it is in the bone `chair`
NAYS_REVIEW = (2, 6, 7)  # seats shown red in the vote review copy (the rest green)

GAVEL_PIVOT = (-13, 51.5, 21.5)
kit.MATERIALS.setdefault('paper', ('efe6d2', 255))     # the voting cards' pale card (tinted green or red in game)
if 'paper' not in kit.ORDER:
    kit.ORDER.insert(kit.ORDER.index('glass'), 'paper')
kit.MATERIALS.setdefault('yellow', ('f2c94c', 255))    # the withdrawn seats' placards
if 'yellow' not in kit.ORDER:
    kit.ORDER.insert(kit.ORDER.index('glass'), 'yellow')


def seats():
    for i in range(9):
        r, c = divmod(i, 3)
        yield i + 1, r, SEAT_X[c]


def standin_jar(m, i, x, y, z):
    """The Life Support Jar the game draws, to the whole pixel (stand-in, never exported)."""
    g = m.group('standin_seat%d' % i, None)
    p = 'sj%d_' % i
    m.box(p + 'base', [x - 7, y, z - 7], [x + 7, y + 1, z + 7], 'stand', g)
    m.box(p + 'glass', [x - 6.5, y + 1, z - 6.5], [x + 6.5, y + 13, z + 6.5], 'glass', g)
    m.box(p + 'head', [x - 4, y + 2, z - 4], [x + 4, y + 10, z + 4], 'standi', g)
    m.box(p + 'lid', [x - 7, y + 13, z - 7], [x + 7, y + 14, z + 7], 'stand', g)
    m.box(p + 'valve', [x - 2, y + 14, z - 2], [x + 2, y + 16, z + 2], 'stand', g)


def model(card_mats=None, standins=False):
    m = kit.Model('cerebral_array', budget=12)
    m.max_height = 58

    # ---- the tiers (the dark bay), the rails at their front edges, the cheeks at their ends --------------------------
    m.box('tier_0', [-23, 0, -24], [23, 2, -8], 'rubber', part='tier_0')
    m.box('tier_1', [-23, 0, -8], [23, 15, 8], 'rubber', part='tier_1')
    m.box('tier_2', [-23, 0, 8], [23, 29, 24], 'rubber', part='tier_2')
    for r, (z0, z1) in enumerate(((-24, -8), (-8, 8), (8, 24))):
        h = H[r]
        m.box('rail_%d' % r, [-23, h, z0], [23, h + 2, z0 + 1], 'enamel2', part='rail_%d' % r)
        m.box('cheek_l%d' % r, [23, 0, z0], [24, h + 2, z1], 'enamel', part='cheek_l%d' % r)
        m.box('cheek_r%d' % r, [-24, 0, z0], [-23, h + 2, z1], 'enamel', part='cheek_r%d' % r)

    # ---- the gallery's back boards each side of the open centre bay ------------------------------------------------
    m.box('board_l', [8, H[2], 23], [23, TOP, 24], 'enamel2', part='board_l')
    m.box('board_r', [-23, H[2], 23], [-8, TOP, 24], 'enamel2', part='board_r')
    # the broth gauge on the left board, over the left seat's lid and clear of its valve: a brass frame round a 2x3
    # window recessed 1 px, whose face is the `state_broth` element (five textures, levels 0-4)
    m.box('gauge_l', [18, 44, 21], [19, TOP, 23], 'brass', part='gauge')
    m.box('gauge_r', [21, 44, 21], [22, TOP, 23], 'brass', part='gauge')
    m.box('gauge_t', [19, 47, 21], [21, TOP, 22], 'brass', part='gauge')
    m.group('state_broth', 'static')
    m.box('broth_face', [19, 44, 22], [21, 47, 23], 'saline', 'state_broth')
    # the lamp on the right board: bezel x -23..-19, y 44-48, z 22..23; lens z 21..22
    kit.lamp(m, 'north', 23, -23, 44)

    # ---- the chair: what stands over the boards (name rail, urn, sound block) -----------------------------------------
    m.bone('chair', [0, TOP, 23])
    m.box('namerail_l', [8, TOP, 22], [23, TOP + 1, 24], 'brass', 'chair', part='namerail_l')
    m.box('namerail_r', [-23, TOP, 22], [-8, TOP + 1, 24], 'brass', 'chair', part='namerail_r')
    m.box('urn_body', [12, TOP + 1, 19], [18, TOP + 9, 24], 'copper', 'chair', part='urn')
    m.box('urn_lid', [13, TOP + 9, 20], [17, TOP + 10, 23], 'brass', 'chair', part='urn_lid')
    m.box('urn_tap', [14, TOP + 3, 17], [16, TOP + 5, 19], 'brass', 'chair', part='urn_tap')
    m.box('sound_block', [-22, TOP + 1, 19], [-12, TOP + 3, 24], 'dsteel', 'chair', part='sound_block')
    m.locator('urn', [15, TOP + 10, 21.5], None)          # steam while fed

    # ---- the gavel: lying on the sound block, its head at the viewer's right (-X), hinged at its handle's end --------
    m.bone('gavel', list(GAVEL_PIVOT))
    m.box('gavel_handle', [-17, TOP + 3, 21], [-13, TOP + 4, 22], 'steel', 'gavel', part='gavel')
    m.box('gavel_head', [-21, TOP + 3, 20], [-17, TOP + 6, 23], 'dsteel', 'gavel', part='gavel')
    m.locator('gavel', [-19, TOP + 3, 20], None)          # the strike (a puff of dust off the block)

    # ---- the voting cards: one bone per seat, a 6x1x4 card lying on the jar's lid at its front edge, hinged there ----
    for i, r, cx in seats():
        b = 'card_%d' % i
        lid, front = H[r] + LID, ROW_Z[r] - LID_HALF
        m.bone(b, [cx, lid, front])
        mat = (card_mats or {}).get(i, 'paper')
        m.box(b + '_card', [cx - 3, lid, front], [cx + 3, lid + 1, front + 4], mat, b, part=b)
        m.locator('seat_%d' % i, [cx, H[r] + LID + 1, ROW_Z[r]], None)      # over the lid (eureka glyph, speaker)

    # ---- the withdrawn seats' placards (bone `withdrawn`, shown by the code while a bell sits in the Gallery): each a
    # yellow board on a foot, standing in its empty seat outboard of a Bell M's collar (x 15)
    m.bone('withdrawn', [0, H[2], 10.5])
    for side, s in (('l', 1), ('r', -1)):
        x0, x1 = sorted((s * 16, s * 23))
        m.box('placard_' + side, [x0, H[2] + 2, 10], [x1, H[2] + 9, 11], 'yellow', 'withdrawn', part='placard_' + side)
        f0, f1 = sorted((s * 19, s * 20))
        m.box('placard_%s_foot' % side, [f0, H[2], 10], [f1, H[2] + 2, 11], 'dsteel', 'withdrawn',
              part='placard_%s_foot' % side)

    # ---- the heads: drawn by the game in their jars at each seat (stand-ins, never exported) -------------------------
    for i, r, cx in seats():
        m.anchor('head_%d' % i, [cx, H[r], ROW_Z[r]],
                 'seat %d (slot %d): the Life Support Jar\'s foot, drawn by JarredHeadRenderer.drawJar' % (i, i - 1))
        if standins:                    # review copies only: nine jars would triple the shipped sheet
            standin_jar(m, i, cx, H[r], ROW_Z[r])

    # ---- the cell shapes (Java cell coordinates; the box reaches a block past its own cell each side: a large
    # collision shape; upper = the machine_top cell, its own reach a block over the top too) ------------------------
    m.shape('lower', (-16, 0, -16, 32, 16, 32))      # the three rows and the jars to y 16
    m.shape('upper', (-16, 0, -16, 32, 2, 0))        # the front row's lids and valves (to y 18)
    m.shape('upper', (-16, 0, 0, 32, 15, 16))        # the middle row's jars (to y 31)
    m.shape('upper', (-16, 0, 16, 32, 32, 32))       # the back row, its boards (to y 48)
    return m


def java_reach(m):
    """Every baked element within a block model's reach (-16..32 of its cell: x and z -24..24 here, y up to 48 over
    the two cells); returns the ones past it."""
    out = []
    for name, f, t, mat, parent, kw in m.drawn():
        if kit.is_static(m, parent) and (min(f[0], f[2]) < -24 or max(t[0], t[2]) > 24 or t[1] > TOP):
            out.append(name)
    return out


def paint_glass(m, offs, png):
    """Cutout clear glass on the placeholder (the palette's rule): a jar face keeps its two side columns and its foot
    row (a 2 px window, PAINT 'small canisters'); a face 2 px wide or less keeps one glint pixel; up/down faces a frame."""
    from PIL import Image
    im = Image.open(png).convert('RGBA')
    px = im.load()
    lit, shade = (196, 232, 226, 255), (150, 200, 194, 255)
    for name, f, t, mat, parent, kw in m.cubes:
        if mat != 'glass':
            continue
        w, h, d = [max(1, round(abs(t[i] - f[i]))) for i in range(3)]
        ox, oy = offs[name]
        sides = [(ox + d, oy + d, w, h), (ox, oy + d, d, h), (ox + 2 * d + w, oy + d, w, h), (ox + d + w, oy + d, d, h)]
        caps = [(ox + d, oy, w, d), (ox + d + w, oy, w, d)]
        for (x0, y0, fw, fh) in sides + caps:
            for yy in range(y0, y0 + fh):
                for xx in range(x0, x0 + fw):
                    px[xx, yy] = (0, 0, 0, 0)
        for (x0, y0, fw, fh) in sides:
            if fw <= 2:
                px[x0, y0] = lit
                continue
            for yy in range(y0, y0 + fh):
                px[x0, yy] = lit
                px[x0 + fw - 1, yy] = shade
            for xx in range(x0, x0 + fw):
                px[xx, y0 + fh - 1] = shade
        for (x0, y0, fw, fh) in caps:
            for xx in range(x0, x0 + fw):
                px[xx, y0] = lit
                px[xx, y0 + fh - 1] = shade
            for yy in range(y0, y0 + fh):
                px[x0, yy] = lit
                px[x0 + fw - 1, yy] = shade
    im.save(png)


def write(m, path, check=True):
    """kit.Model.write, with the clear-glass placeholder painted in before the texture is embedded."""
    if check:
        m.check()
    offs, regions, tex_h = kit.pack(m.cubes, m.tex_w)
    png = os.path.splitext(path)[0] + '_placeholder.png'
    kit.draw(m.cubes, offs, png, m.tex_w, tex_h)
    paint_glass(m, offs, png)
    kit.build(path, m, offs, png, (m.tex_w, tex_h), True)
    sys.stderr.write('%s: %d bones (budget %d), %d cubes (%d drawn), %d locators, sheet %dx%d\n' % (
        m.name, len(m.bone_names()), m.budget, len(m.cubes), len(m.drawn()), len(m.locators), m.tex_w, tex_h))
    return path


if __name__ == '__main__':
    m = model()
    past = java_reach(m)
    if past:
        sys.exit('baked past a block model reach: %s' % past)
    write(m, PATH)
    print(kit.shapes_java(m))
