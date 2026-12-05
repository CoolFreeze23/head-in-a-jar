"""The Company Airship (0.8.3): Cloud Nine's cost, the hum.

A body, host or mecha carrying Cloud Nine hums the company jingle in the rain: the motif C E G C (the handshake's
notes and the premium jingle's, here an octave and a half lower) with the mouth shut, by someone who does not know the
words because there are none. A voice, not the house's FM bell: a breathy glottal source (a harmonic series falling
about 12 dB an octave, a little jitter and a slow 5 Hz vibrato that only arrives on the held note), shaped as a nasal
murmur (one strong resonance near 270 Hz, a weaker one near 2.2 kHz, the nasal zero near 1.1 kHz pulled down, nothing
much above 3 kHz), with soft legato glides between the notes and a small sag on the last one, as a hum trails off.
Two takes with different note lengths and breath, so a repeated hum is not the same file. The code sets the pitch
per carrier (its UUID picks one of six steps), so a squad in the rain hums in rough chords; heard to 16 blocks.

Built from nothing recorded: every layer is synthesised here with the kit (nsynth.py). Nobody listened to it; it was
checked by measurement only (loudness to its class, no hard cuts, length).
"""
import numpy as np
from nsynth import *

C3 = 130.81
E3 = C3 * 2 ** (4 / 12)
G3 = C3 * 2 ** (7 / 12)
C4 = C3 * 2

# per take: each note's length (s), the gap of legato glide (s), the breath level, the last note's sag (semitones)
HUM = [dict(lengths=(0.30, 0.30, 0.32, 0.95), glide=0.045, breath=0.050, sag=-0.35),
       dict(lengths=(0.27, 0.33, 0.29, 1.10), glide=0.060, breath=0.075, sag=-0.55)]


def _peak(x, f, q, gain_db):
    """A peaking filter at `f` (Hz) with quality `q` and `gain_db` (negative for a notch-like dip)."""
    a = 10 ** (gain_db / 40)
    w = 2 * np.pi * f / SR
    alpha = np.sin(w) / (2 * q)
    b = [1 + alpha * a, -2 * np.cos(w), 1 - alpha * a]
    den = [1 + alpha / a, -2 * np.cos(w), 1 - alpha / a]
    return signal.lfilter(np.array(b) / den[0], np.array(den) / den[0], x)


def hum(take, r):
    """The company jingle hummed: C3 E3 G3 legato, then C4 held with a late vibrato and a sag, about 2.1 s."""
    q = HUM[take - 1]
    notes = (C3, E3, G3, C4)
    total = sum(q['lengths']) + 0.35
    n = int(round(total * SR))
    t = np.arange(n) / SR
    # the pitch line: each note's frequency, joined by smooth glides (a raised-cosine step of `glide` seconds)
    f = np.full(n, notes[0])
    at = 0.0
    starts = []
    for i, length in enumerate(q['lengths']):
        starts.append(at)
        if i > 0:
            g = np.clip((t - at + q['glide'] / 2) / q['glide'], 0, 1)
            f = f + (notes[i] - notes[i - 1]) * (0.5 - 0.5 * np.cos(np.pi * g))
        at += length
    last = starts[-1]
    # the held note sags a little as the breath runs out, and its vibrato arrives late (5 Hz, +-0.6%)
    held = np.clip((t - last) / q['lengths'][-1], 0, 1)
    f = f * 2 ** (q['sag'] * held ** 2 / 12)
    vib = 0.006 * np.clip((t - last - 0.25) / 0.3, 0, 1) * np.sin(2 * np.pi * 5.0 * t + r.uniform(0, 2 * np.pi))
    jitter = lowpass(r.standard_normal(n), 30) * 0.004
    f = f * (1 + vib + jitter)
    # the source: a glottal-like harmonic series, a little breath noise riding on it
    src = osc_harm(f, 24, r, tilt=2.0)
    breath = bandpass(r.standard_normal(n), 200, 2500) * q['breath']
    x = src + breath * (0.6 + 0.4 * np.abs(src) / (np.max(np.abs(src)) + 1e-9))
    # the closed mouth: a nasal murmur
    x = _peak(x, 270, 1.6, 12.0)
    x = _peak(x, 1100, 2.0, -14.0)
    x = _peak(x, 2200, 3.0, 4.0)
    x = lowpass(x, 3000, order=4)
    # the loudness line: each note swells in a little (a hum is not struck), dips slightly at each change, and the last
    # one fades over its second half
    env = np.clip(t / 0.08, 0, 1)
    for s in starts[1:]:
        env = env * (1 - 0.25 * np.exp(-((t - s) / 0.035) ** 2))
    end = last + q['lengths'][-1]
    env = env * np.where(t < last + q['lengths'][-1] * 0.4, 1.0,
                         np.clip(1 - (t - last - q['lengths'][-1] * 0.4) / (end + 0.25 - last - q['lengths'][-1] * 0.4), 0, 1) ** 1.6)
    return norm(x * env)


BASE = dict(fixed_range=False, volume=1.0, muffled=False)


def ev(**kw):
    d = dict(BASE)
    d.update(kw)
    return d


SOUNDS = [
    ev(id='gene.quirk.hum', file='gene/hum', fn=hum, takes=2, target=-27.0, cls='done chime (a hummed jingle)',
       kind=('hum', 2.1), fade_ms=60, hit_ms=40, pitch=[1.0, 1.0], attenuation=16, category='PLAYERS',
       subtitle_en='Someone hums the jingle', subtitle_pt='Alguém cantarola o jingle',
       play='Server, at the carrier, every 20 s while Cloud Nine heals it (rain, snow or the cloud band). Pitch per carrier from its UUID (one of six steps), never random per play; volume 1.0. A quirk: the client option geneQuirks mutes other people\'s.'),
]
