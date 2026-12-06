"""Downsizing Tank: every clip, keyed by game tick, written into downsizing_tank.bbmodel (hand edits are overwritten).

    python art/machines/downsizing_tank/tank_anim.py [--review OUT.bbmodel]

--review writes a copy with every eased segment baked per tick (for renders and pose sampling).

Clips (GeckoLib easings on the arriving key):
  run      1200 ticks, hold: played seeked (the game sets the tick each frame from the run's start). The gauge's
           needle falls from the high mark to the low mark (-100 degrees about Z from its rest of +50), with a
           small rise first and two catches on the way; the sponge swells 2 px, most of it in the second half.
  wet      1 tick, hold: the sponge swollen, the needle at rest (a wet sponge in the tray, nothing running).
  bubbles  40 ticks, loop: three bubbles rise up the drum's sight glass at staggered times; each starts hidden in the
           drum under the window, rises into the drum over it, and goes back down behind the brine face.
  idle     100 ticks, loop: powered and waiting: the needle quivers 1-1.5 degrees, one lone bubble rises.
  refuse   8 ticks, once: the needle kicks and settles (the house refusal; the rattle).
Rest (no clip): the sponge dry, the needle at the high mark, the bubbles hidden.

The sponge and the needle are keyed by run, wet, idle (needle) and refuse; bubble_1..3 by bubbles and idle
(bubble_1). A machine playing bubbles beside idle on two controllers would key bubble_1 twice: play idle's bubble or
the bubbles loop, not both.
"""
import json
import os
import sys
import uuid as uuidlib

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'kit'))
import kit  # noqa: E402
from kit import k, R  # noqa: E402
import tank_geo  # noqa: E402

PATH = tank_geo.PATH
P = lambda x=0, y=0, z=0: [x, y, z]  # noqa: E731

LOW = -100          # the needle's low mark, relative to its rest (the high mark)
SWELL = 2           # px the sponge rises when swollen (the wet layer shows under the dry top)
RISE = 6            # px a bubble rises: from hidden under the window (y 24) to hidden over it (y 30)
BACK = 2            # px a bubble goes back (into the drum, behind the brine face) to return down unseen


def bubble_keys(s, rise, sway=0.4, down=4):
    """One bubble's trip, starting at tick s: up the window in `rise` ticks with a small sway, on into the drum over
    the window, back 2 px behind the brine face (1 tick), down (`down` ticks), forward to rest (1 tick)."""
    y = lambda f: round(RISE * f ** 1.6, 3)  # noqa: E731
    keys = [k(0, P())] if s > 0 else []
    keys += [k(s, P()),
             k(s + round(rise * 0.4), P(sway, y(0.4)), 'easeInSine'),
             k(s + round(rise * 0.7), P(-sway, y(0.7)), 'easeInOutSine'),
             k(s + rise, P(0, RISE), 'easeInOutSine'),
             k(s + rise + 1, P(0, RISE, BACK), 'easeInOutSine'),
             k(s + rise + 1 + down, P(0, 0, BACK), 'easeInOutSine'),
             k(s + rise + 2 + down, P(), 'easeInOutSine')]
    return keys


def loop_close(keys, length):
    if keys[-1][0] < length:
        keys.append(k(length, P()))
    return keys


CLIPS = []

# run: 1200 ticks, held at its end. Needle: up 4 degrees as the brine opens, then down in eased stages, two catches
# (a 1.5-2 degree kick back and a hold), a small overshoot past the low mark and a settle. Sponge: 2 px up, eased in
# stages, 0.5 px by the half way, a 0.1 px over-swell and a settle.
CLIPS.append(('run', {'length': 1200, 'loop': 'hold', 'bones': {
    'needle': {'rotation': [k(0, R()), k(30, R(z=4), 'easeOutQuad'), k(240, R(z=-16), 'easeInOutSine'),
                            k(252, R(z=-14), 'easeOutQuad'), k(300, R(z=-14)), k(420, R(z=-34), 'easeInOutSine'),
                            k(600, R(z=-50), 'easeInOutSine'), k(612, R(z=-48.5), 'easeOutQuad'),
                            k(660, R(z=-48.5)), k(900, R(z=-78), 'easeInOutSine'),
                            k(1140, R(z=LOW + 1), 'easeInOutSine'), k(1160, R(z=LOW - 1.5), 'easeOutQuad'),
                            k(1200, R(z=LOW), 'easeInOutSine')]},
    'sponge': {'position': [k(0, P()), k(300, P(y=0.15), 'easeInOutSine'), k(600, P(y=0.5), 'easeInOutSine'),
                            k(900, P(y=1.3), 'easeInOutSine'), k(1150, P(y=SWELL + 0.1), 'easeInOutSine'),
                            k(1200, P(y=SWELL), 'easeInOutSine')]}},
    'effects': []}))

# wet: one pose, held.
CLIPS.append(('wet', {'length': 1, 'loop': 'hold', 'bones': {
    'needle': {'rotation': [k(0, R()), k(1, R())]},
    'sponge': {'position': [k(0, P(y=SWELL)), k(1, P(y=SWELL))]}},
    'effects': []}))

# bubbles: 40 ticks, loop; starts 2, 14, 25, rises of 12, 11, 9 ticks.
CLIPS.append(('bubbles', {'length': 40, 'loop': 'loop', 'bones': {
    'bubble_1': {'position': loop_close(bubble_keys(2, 12, 0.4), 40)},
    'bubble_2': {'position': loop_close(bubble_keys(14, 11, -0.4), 40)},
    'bubble_3': {'position': loop_close(bubble_keys(25, 9, 0.3), 40)}},
    'effects': []}))

# idle: 100 ticks, loop: a slow quiver of the needle, one bubble at 50.
CLIPS.append(('idle', {'length': 100, 'loop': 'loop', 'bones': {
    'needle': {'rotation': [k(0, R()), k(30, R(z=-1.5), 'easeInOutSine'), k(60, R(z=1), 'easeInOutSine'),
                            k(80, R(z=-0.5), 'easeInOutSine'), k(100, R(), 'easeInOutSine')]},
    'bubble_1': {'position': loop_close(bubble_keys(50, 14, 0.4), 100)}},
    'effects': []}))

# refuse: 8 ticks: the needle kicks 12 degrees up the dial and settles in two smaller swings (tiny part: 2-tick moves).
CLIPS.append(('refuse', {'length': 8, 'loop': 'once', 'bones': {
    'needle': {'rotation': [k(0, R()), k(2, R(z=12), 'easeOutQuad'), k(4, R(z=-5), 'easeInOutSine'),
                            k(6, R(z=2), 'easeInOutSine'), k(8, R(), 'easeInOutSine')]}},
    'effects': [(0, 'sound', 'headinajar:machine.rattle|0.4|1.0', None)]}))


def stable_uuids(path):
    """Keyframe and effect uuids from their clip, animator and order, so a rerun writes the same file."""
    with open(path, encoding='utf-8') as fh:
        d = json.load(fh)
    for a in d['animations']:
        for an in a['animators'].values():
            for i, kf in enumerate(an['keyframes']):
                kf['uuid'] = str(uuidlib.uuid5(kit.NS, '%s/kf/%s/%s/%s/%d' % (d['name'], a['name'], an['name'],
                                                                              kf['channel'], i)))
    with open(path, 'w', encoding='utf-8') as fh:
        json.dump(d, fh, indent=1)


def main():
    review = sys.argv[sys.argv.index('--review') + 1] if '--review' in sys.argv else None
    kit.write_clips(PATH, CLIPS, review=review)
    stable_uuids(PATH)
    for name, clip in CLIPS:
        print('%-8s %5d ticks  %s  bones: %s' % (name, clip['length'], clip['loop'], ', '.join(clip['bones'])))


if __name__ == '__main__':
    main()
