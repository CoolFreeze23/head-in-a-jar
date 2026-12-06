"""The Night Shift carrier: Night Shift Aviation's fitting for a bat host.

    python art/entity/host_fit/special/special_cradle_geo.py      # writes special_cradle.bbmodel

"Night Shift Aviation regrets the payload." The bat's head (ears and all) comes off and the jar, full size, takes its
place: a steel mast on the neck, a brass tray on the mast with the jar in a steel ring, and a red flag on a rod at the
tray's back corner, as on any load that overhangs. The jar is 14.3 px across and 16.5 tall; the bat is 3 px wide. The
company knows. The bat flies it anyway.

Frame: our px, y up, front -Z, the origin the head's pivot (model (0, 17, 0), where head and body meet). Numbers from
vanilla's BatModel (1.21.1), in the model's space (y down): head (hidden) and body both pivot at (0, 17, 0); the head's
box x -2..2, y 14..17; the body's x -1.5..1.5, y 17..22, z -1..1; the wings hang from the body's sides from 2 px above
the pivot down. The flying clip pitches the body 40 to 52 degrees and the head 0 to 20, both about that pivot, and bobs
them together; the resting clip turns both upside down. So:
- `cup` is drawn in the head's frame (the jar's seat too): the load rides where the head did, nodding as it nodded and
  hanging upside down when the bat hangs. The mast is 2 x 3 x 2 under a 4 x 1 x 4 collar, so the tray (19 x 1 x 19)
  stands 4 px over the pivot, clear of the wings' tops; the ring 14 inside, 16 outside, 1 px; the jar's base centre is
  model (0, 13, 0). The flag rod rises 8 px from the tray's back-left corner; the flag (1 x 3 x 4) flies off its back.
- `band` is drawn in the body's frame: a 4 x 2 x 3 band round the chest just under the pivot. Both turn about the
  same pivot, so the mast stays on the chest.
The read: a bat flying a jar five times its width on a pole, a warning flag on the load.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import special_kit as K  # noqa: E402
from special_kit import bbkit  # noqa: E402

def build():
    m = bbkit.Model('special_cradle', K.MATS, budget=2, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    cup = m.bone('cup', [0, 0, 0])
    m.box('mast', [-1, -4, -1], [1, -1, 1], 'steel', cup)
    m.box('collar', [-2, -2, -2], [2, -1, 2], 'brass', cup)
    m.box('tray', [-9.5, -1, -9.5], [9.5, 0, 9.5], 'brass', cup)
    K.ring(m, 'ring', 14, 16, 0, 1, 'steel', cup)
    # the overhang flag, on the left back corner (the model's -x is the creature's left)
    m.box('flag_rod', [-9, 0, 8], [-8, 8, 9], 'steel', cup)
    m.box('flag', [-9.5, 4.5, 9], [-8.5, 7.5, 13], 'lamp', cup)
    band = m.bone('band', [0, 0, 0])
    m.box('chest_band', [-2, -7, -1.5], [2, -5, 1.5], 'canvas', band)
    m.group('standin_bat', None)
    m.box('sb_body', [-1.5, -9, -1], [1.5, -4, 1], 'stand', 'standin_bat')
    K.jar(m, 'sj', (0, 0, 0))
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'special_cradle.bbmodel'))
