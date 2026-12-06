"""The copper golem's looks' motion: the reference twin of GolemMotion.java, sampled at 60 frames a second.

    python art/entity/copper_looks/golem_motion.py          # prints each move's largest step a frame, fails on a snap

Every move a look plays is a weight or an angle that GolemMotion computes from ticks since it began (the client's
partial tick included), so the game draws it at whatever frame rate it runs. The art's motion rule is that nothing that
moves snaps: here each curve is sampled every third of a tick (60 frames a second at 20 ticks) across its whole length,
and its largest change in one frame is held under a limit by kind of move:
- a weight (0..1) that eases a pose in or out: at most 0.2 a frame (a pose arriving over 4 ticks and no faster);
- an angle (radians, on the part as posed: the weight times the pose's angle): at most 0.13 a frame (about 7.5
  degrees: a quick move of the golem's arm is 2 radians in 6 ticks);
- a lid (texels of the two-texel eye): at most 0.5 a frame (a blink shuts in 2 ticks).
Two moves are steps on purpose and are named, not linted: the struck flash (on for two ticks, white, once: well inside
the photosensitivity rule of at most three flashes a second) and the strike's eyes going wide (a snap is the joke: they
come back eased).

The numbers below are GolemMotion's; a change there is made here too (the check is that both say the same).
"""
import math
import os
import re
import sys

TICK_FRAMES = 3  # 60 frames a second

# --- GolemMotion's numbers ---
LEAN_TICKS, LEAN_IN, LEAN_OUT = 15, 4, 6
LEAN_BODY_X, LEAN_HEAD_X, LEAN_TURN = 0.35, 0.44, 0.8
SHRUG_TICKS, SHRUG_IN, SHRUG_OUT = 24, 7, 7
SHRUG_ARM_X, SHRUG_ARM_Y, SHRUG_SHAKE = -1.6, -0.5, 0.436
SHAKE_FROM, SHAKE_TO = 5, 19
SCAB_EASE, SCAB_HEAD_X, SCAB_ARM_Z = 6, 0.6, -0.15
WELL_EASE, WELL_ARM_Z, WELL_ARM_X, WELL_HEAD_X = 8, 1.2, -0.2, -0.15
SIT_EASE, SIT_DROP, SIT_BACK, SIT_LEG_X, SIT_ARM_X = 10, 5, 2.3, -math.pi / 2, -1.0
FLASH, FADE = 2, 40
WIDE_HOLD, WIDE_BACK = 60, 40
LID = [0, 0.4, 0.8, 1.2]
LID_STEP, GLARE = 0.5, 1.0
BLINK_CLOSE, BLINK_HOLD, BLINK_OPEN = [2, 2, 4, 4], [1, 1, 3, 3], [2, 3, 5, 5]
SIDE_MAX, SIDE_RATE = math.radians(60), math.radians(90) / 20
CARRY_EASE_K = 12

LIMIT = {'weight': 0.2, 'angle': 0.13, 'lid': 0.5, 'px': 1.0}


def smooth(x):
    x = min(1.0, max(0.0, x))
    return x * x * (3 - 2 * x)


def envelope(t, length, i, o):
    if t < 0 or t >= length:
        return 0.0
    return min(smooth(t / i), smooth((length - t) / o))


def lean(t):
    return envelope(t, LEAN_TICKS, LEAN_IN, LEAN_OUT)


def shrug_arm(t):
    return envelope(t, SHRUG_TICKS, SHRUG_IN, SHRUG_OUT)


def shake(t):
    if t <= SHAKE_FROM or t >= SHAKE_TO:
        return 0.0
    u = (t - SHAKE_FROM) / (SHAKE_TO - SHAKE_FROM)
    return SHRUG_SHAKE * math.sin(u * 2 * math.pi * 2) * math.sin(u * math.pi)


def toggle(on, since, ease):
    k = smooth(since / ease)
    return k if on else 1 - k


def fade(since):
    return 0.0 if since < 0 or since >= FADE else 1 - smooth(since / FADE)


def wide(since):
    if since < 0 or since >= WIDE_HOLD + WIDE_BACK:
        return 0.0
    return 1.0 if since < WIDE_HOLD else 1 - smooth((since - WIDE_HOLD) / WIDE_BACK)


def blink(t, stage):
    c, h, o = BLINK_CLOSE[stage], BLINK_HOLD[stage], BLINK_OPEN[stage]
    if t < 0 or t >= c + h + o:
        return 0.0
    if t < c:
        return smooth(t / c)
    if t < c + h:
        return 1.0
    return 1 - smooth((t - c - h) / o)


def lid(stage, grievance, w, b):
    base = LID[stage]
    if grievance:
        base = max(base, GLARE)
    base = max(0.0, base - LID_STEP * w)
    return base + (2 - base) * b


def carry(on_at, off_at, frames):
    """The carry blend chased frame by frame (1 - e^(-k t), t in seconds), switched on and off at those ticks."""
    out, v = [], 0.0
    for f in range(frames):
        t = f / TICK_FRAMES
        target = 1.0 if on_at <= t < off_at else 0.0
        v += (target - v) * (1 - math.exp(-(1 / TICK_FRAMES) / 20 * CARRY_EASE_K))
        out.append(v)
    return out


def side_eye(frames):
    """The head's yaw chasing a golem that walks past from 60 degrees one side to 60 the other in 2 s, then back home."""
    out, yaw = [], 0.0
    for f in range(frames):
        t = f / TICK_FRAMES
        target = SIDE_MAX - 2 * SIDE_MAX * min(1.0, t / 40) if t < 50 else 0.0
        step = SIDE_RATE / TICK_FRAMES
        yaw += max(-step, min(step, target - yaw))
        out.append(yaw)
    return out


def series(fn, ticks):
    return [fn(f / TICK_FRAMES) for f in range(int(ticks * TICK_FRAMES) + 1)]


def moves():
    """(name, kind, values a frame)."""
    m = []
    m.append(('lean weight', 'weight', series(lean, LEAN_TICKS + 2)))
    m.append(('lean head', 'angle', [LEAN_HEAD_X * v for v in series(lean, LEAN_TICKS + 2)]))
    m.append(('lean turn', 'angle', [LEAN_TURN * v for v in series(lean, LEAN_TICKS + 2)]))
    m.append(('lean arm x (held)', 'angle', [0.87266463 * v for v in series(lean, LEAN_TICKS + 2)]))
    m.append(('shrug arm x', 'angle', [SHRUG_ARM_X * v for v in series(shrug_arm, SHRUG_TICKS + 2)]))
    m.append(('shrug arm y', 'angle', [SHRUG_ARM_Y * v for v in series(shrug_arm, SHRUG_TICKS + 2)]))
    m.append(('shrug head shake', 'angle', series(shake, SHRUG_TICKS + 2)))
    for name, ease, amp in (('scab head', SCAB_EASE, SCAB_HEAD_X), ('wellness arm z', WELL_EASE, WELL_ARM_Z),
                            ('sit leg x', SIT_EASE, SIT_LEG_X), ('sit arm x', SIT_EASE, SIT_ARM_X)):
        on = series(lambda t: toggle(True, t, ease), ease + 2)
        off = series(lambda t: toggle(False, t, ease), ease + 2)
        m.append((name + ' in', 'angle', [amp * v for v in on]))
        m.append((name + ' out', 'angle', [amp * v for v in off]))
    m.append(('sit drop', 'px', [SIT_DROP * toggle(True, f / TICK_FRAMES, SIT_EASE) for f in range((SIT_EASE + 2) * TICK_FRAMES)]))
    m.append(('old stage fading off', 'weight', series(fade, FADE + 2)))
    m.append(('eyes back from wide', 'lid', [LID_STEP * wide(t) for t in
                                              [WIDE_HOLD + f / TICK_FRAMES for f in range((WIDE_BACK + 2) * TICK_FRAMES)]]))
    for stage in range(4):
        m.append((f'blink, stage {stage}', 'lid', [lid(stage, False, 0, b) for b in series(lambda t: blink(t, stage), 14)]))
    m.append(('carry on and off', 'weight', carry(2, 30, 60 * TICK_FRAMES)))
    m.append(('side-eye', 'angle', side_eye(80 * TICK_FRAMES)))
    return m


JAVA = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', '..', 'src', 'main', 'java', 'com', 'coolfreeze23',
                    'headinajar', 'client', 'copper', 'GolemMotion.java')


def java_numbers():
    """GolemMotion.java's scalar constants by name (each `NAME = number` in a `static final` line)."""
    out = {}
    with open(JAVA, encoding='utf-8') as fh:
        for line in fh:
            if 'static final' not in line or '[]' in line:
                continue
            for name, val in re.findall(r'([A-Z_]+) = (-?[0-9.]+)f?[,;]', line):
                out[name] = float(val)
    return out


def check_twin():
    """The numbers here are GolemMotion's: every scalar this file names and Java has, equal."""
    java, bad = java_numbers(), []
    for name, val in globals().items():
        if name.isupper() and isinstance(val, (int, float)) and name in java and abs(java[name] - val) > 1e-6:
            bad.append(f'{name}: here {val}, GolemMotion {java[name]}')
    for name, val in (('LID', LID), ('BLINK_CLOSE', BLINK_CLOSE), ('BLINK_HOLD', BLINK_HOLD), ('BLINK_OPEN', BLINK_OPEN)):
        with open(JAVA, encoding='utf-8') as fh:
            text = fh.read()
        m = re.search(name + r' = \{([^}]*)\}', text)
        got = [float(x.strip().rstrip('f')) for x in m.group(1).split(',')] if m else None
        if got != [float(v) for v in val]:
            bad.append(f'{name}: here {val}, GolemMotion {got}')
    shared = sorted(n for n in java if n in globals())
    print(f'twin: {len(shared)} numbers shared with GolemMotion.java, {len(bad)} different')
    for b in bad:
        print('  DIFF', b)
    return not bad


def main():
    bad = 0 if check_twin() else 1
    for name, kind, vals in moves():
        step = max(abs(b - a) for a, b in zip(vals, vals[1:]))
        ok = step <= LIMIT[kind] + 1e-9
        bad += not ok
        print(f'{"ok  " if ok else "SNAP"} {name:28s} {kind:6s} largest step a frame {step:.3f} (limit {LIMIT[kind]})')
    sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
