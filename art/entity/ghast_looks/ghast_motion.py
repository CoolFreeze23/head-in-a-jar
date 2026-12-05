"""The company ghast's looks' motion: the reference twin of client/airship/GhastMotion.java (ported as it is), with a
lint for steps and a plot of every curve.

    python art/entity/ghast_looks/ghast_motion.py               # lints every curve at 60 frames a second
    python art/entity/ghast_looks/ghast_motion.py --plot OUT.png

The lint samples each curve every 1/3 tick (60 frames a second at 20 ticks) and fails on a jump between samples larger
than the curve's own limit: nothing may step. Times are ticks since each look's moment.
"""
import math
import sys

BEAT = 20 * 0.333
DROP, DROP_FROM, LIFT, BOB, SETTLE = 6, 16, 7, 0.25, 2
FLIGHT = 15
STRAP_WAIT, STRAP_SHUT, STRAP_OPEN_DEG = 4, 12, 110


def clamp(v, a, b):
    return max(a, min(b, v))


def in_quad(u):
    u = clamp(u, 0, 1)
    return u * u


def in_cubic(u):
    u = clamp(u, 0, 1)
    return u * u * u


def out_quad(u):
    u = 1 - clamp(u, 0, 1)
    return 1 - u * u


def out_cubic(u):
    u = 1 - clamp(u, 0, 1)
    return 1 - u * u * u


def in_out_sine(u):
    return 0.5 - 0.5 * math.cos(math.pi * clamp(u, 0, 1))


def shades(t, length=30):
    if t < 0 or t >= length:
        return None
    lift_at = length - LIFT
    if t < DROP:
        return DROP_FROM * (1 - in_quad(t / DROP)), clamp(t / 3, 0, 1)
    if t < DROP + SETTLE:
        return -math.sin(math.pi * (t - DROP) / SETTLE), 1
    if t < lift_at:
        return 0, 1
    u = (t - lift_at) / LIFT
    return DROP_FROM * in_cubic(u), 1 - in_quad(clamp((u - 0.4) / 0.6, 0, 1))


def bob(t, length=30):
    last = length - LIFT
    dip = BEAT * 0.45
    if t < BEAT - dip or t > last + BEAT * 0.55:
        return 0
    nxt = math.ceil(t / BEAT)
    before, at_next = (nxt - 1) * BEAT, nxt * BEAT
    if at_next - t <= dip and at_next <= last:
        f = in_quad(1 - (at_next - t) / dip)
    elif nxt - 1 >= 1 and before <= last:
        f = 1 - out_quad((t - before) / (BEAT - dip))
    else:
        f = 0
    return BOB * clamp(f, 0, 1)


def caught(t):
    if t < 0 or t >= 26:
        return None
    if t < 4:
        e = out_cubic(t / 4)
        sy, sxz = 1 - 0.10 * e, 1 + 0.05 * e
    elif t < 8:
        e = in_out_sine((t - 4) / 4)
        sy, sxz = 0.90 + (1.07 - 0.90) * e, 1.05 + (0.965 - 1.05) * e
    elif t < 12:
        e = in_out_sine((t - 8) / 4)
        sy, sxz = 1.07 + (1 - 1.07) * e, 0.965 + (1 - 0.965) * e
    else:
        sy, sxz = 1, 1
    roll = 0
    if t >= 6:
        u = (t - 6) / 20
        roll = 6 * math.sin(u * 4 * math.pi) * (1 - in_quad(u))
    return sy, sxz, roll


def strap(t):
    if t < STRAP_WAIT:
        return 1
    if t < STRAP_SHUT:
        return 1 - in_quad((t - STRAP_WAIT) / (STRAP_SHUT - STRAP_WAIT))
    if t < STRAP_SHUT + 4:
        return (6 / STRAP_OPEN_DEG) * math.sin(math.pi * (t - STRAP_SHUT) / 4)
    return 0


# (name, function of t returning a number, range of t, the largest step allowed between frames 1/3 tick apart)
CURVES = [
    ('shades: px above the face', lambda t: (shades(t) or (0, 0))[0], (0, 29.9), 2.0),
    ('shades: alpha', lambda t: (shades(t) or (0, 0))[1], (0, 29.9), 0.15),
    ('bob: blocks down', bob, (0, 40), 0.06),
    ('catch: y scale', lambda t: (caught(t) or (1, 1, 0))[0], (0, 30), 0.03),
    ('catch: roll degrees', lambda t: (caught(t) or (1, 1, 0))[2], (0, 30), 1.6),
    ('strap: open (1) .. shut (0)', strap, (0, 20), 0.15),
]


def lint():
    bad = 0
    for name, fn, (t0, t1), limit in CURVES:
        n = int((t1 - t0) * 3)
        values = [fn(t0 + i / 3) for i in range(n + 1)]
        worst = max(abs(b - a) for a, b in zip(values, values[1:]))
        ok = worst <= limit
        bad += not ok
        print('%-30s largest step a frame %.3f (limit %.3f) %s' % (name, worst, limit, 'ok' if ok else 'STEPS'))
    return bad


def plot(out):
    from PIL import Image, ImageDraw
    w, h = 900, 120
    img = Image.new('RGB', (w, h * len(CURVES)), (24, 24, 28))
    d = ImageDraw.Draw(img)
    for row, (name, fn, (t0, t1), _) in enumerate(CURVES):
        vals = [fn(t0 + (t1 - t0) * i / (w - 1)) for i in range(w)]
        lo, hi = min(vals), max(vals)
        span = (hi - lo) or 1
        y0 = row * h
        d.text((6, y0 + 4), '%s  (t %g..%g ticks)' % (name, t0, t1), fill=(220, 220, 220))
        pts = [(i, y0 + h - 12 - (v - lo) / span * (h - 30)) for i, v in enumerate(vals)]
        d.line(pts, fill=(255, 166, 74), width=2)
    img.save(out)


if __name__ == '__main__':
    if '--plot' in sys.argv:
        plot(sys.argv[sys.argv.index('--plot') + 1])
    sys.exit(1 if lint() else 0)
