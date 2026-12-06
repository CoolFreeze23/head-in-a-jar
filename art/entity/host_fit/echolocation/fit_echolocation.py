"""The Echolocation Department: how the company fits a downsized head to a bat (fit_table.py picks this up).

A downsized head on a bat wears the Sonar Dome (sonar_dome_geo.py has its numbers and the read): a steel receiver
where the head was, the Reduced Jar level in a cup on it, two brass ear horns on its lid. A full-size
head on a bat keeps the Night Shift carrier (special/).

The seat is on the head's part and kept level while the head nods in flight (`upright`), so the jar rides the beat's
bob without tipping; past 90 degrees (`upright_within`), when a seconded bat turns over to roost, the jar goes over
with the head and hangs under the bat, head down, as a bat's own head does. The horns move in code (HostFitMotion):
they sweep back with the bat's speed, swing toward a turn, and twitch in turn, slowly, while it listens.

Model space: vanilla 1.21.1 BatModel, px, y down, front -z; `head` and `body` pivot at (0, 17, 0).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.normpath(os.path.join(HERE, '..')))
sys.path.insert(0, HERE)
import fit_kit  # noqa: E402
import sonar_dome_geo as G  # noqa: E402

FITTINGS = ('sonar_dome',)

BONES = {'bat': {'head': [[0, 17, 0, 0, 0, 0]], 'body': [[0, 17, 0, 0, 0, 0]]}}

# the horns: a light spring (they are small), leaning back with speed and over into a turn, and a slow listening
# twitch, the right horn a little under half a period behind the left
MOTION = dict(lean=24, turn=0.9, spring=[0.09, 0.32], max=14, bob=[4, 46], sway=[3, 64],
              joints={'horn_l': [1, 1, 1, 0], 'horn_r': [1, 1, 1, 19]})


def _sonar():
    name, (ent, make) = fit_kit.entry(
        'bat', None, access='root', bones=BONES, collar='none', size='reduced',
        seat=dict(path='head', at=G.SEAT, upright=1),
        pieces=[dict(geo='sonar_dome', path='head', at=G.SEAT, bones=['receiver']),
                dict(geo='sonar_dome', path='body', at=G.PIVOT, bones=['harness']),
                dict(geo='sonar_dome', bones=['socket'], seat=True),
                dict(geo='sonar_dome', bones=['horns'], seat=True)])

    def full():
        f = make()
        f['seat']['upright_within'] = 90
        f['pieces'][3]['motion'] = MOTION
        return f
    return name + '.reduced', (ent, full)


FITS = dict([_sonar()])
