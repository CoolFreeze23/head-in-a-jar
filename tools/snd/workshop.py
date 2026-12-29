"""Render the Workshop edition from the immutable RC1 premix and our dry foley.

Run from any directory with Python 3.11+, NumPy, SciPy, soundfile and ffmpeg.
See README.md for the optional extracted bank and the contract with gen_data.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
from functools import lru_cache
import copy
import json
from pathlib import Path
import random
import re
import shutil
import subprocess
import tempfile
import zipfile

import numpy as np
import soundfile as sf
from scipy import signal

import nsynth as ns

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
DEST = ROOT / 'src/main/resources/assets/headinajar'
SR = ns.SR
REFERENCE = '498aa2a05ddbdf8894ed0641c782b40b4b4588ba'
CUES = {e['id'].split(':')[1]: e for e in json.loads((HERE / 'events.json').read_bytes())['events']}
BEDS = {'mecha.colossus.siege_hum', 'mecha.bulwark.motor', 'mecha.wheelhouse.motor', 'mecha.motor', 'treadmill.run'}
# Deliberate continuity. Other equipment shouldn't sound as if it is addressing the player.
KEEP = {'house.jingle', 'house.jingle_shutdown', 'house.jingle_botch', 'house.desk_ding',
        'mecha.executive.premium_jingle', 'mecha.premium_jingle', 'body.note', 'body.miss', 'chair.ding', 'chair.bow_chime',
        'mecha_boot', 'chair.beep', 'feedback.refused', 'feedback.done', 'feedback.warning',
        'feedback.danger', 'memo.beep', 'time_clock.bell', 'head.desk_bell',
        'head.chicken_hour', 'head.ghast_weep', 'head.frog_forecast', 'socket.zombie_groan',
        'body.flies', 'gene.tongue', 'gene.spit', 'gene.phase', 'gene.puff', 'gene.pounce',
        'gene.frost', 'gene.regrowth', 'quantum.entangle', 'emp.throw', 'module.ore_scan'}
# Vanilla aliases made physical. Lengths in seconds, target maximum momentary level in dB.
ALIASES = {
    'jar.glug_texture': (.48, -31), 'chair.saline_glug': (.64, -26), 'chair.plop': (.42, -24),
    'gantry.strip': (.49, -24), 'body.syringe_jab': (.23, -29), 'body.snip': (.24, -24),
    'body.clothes': (.46, -29), 'body.slump': (.56, -24), 'body.suture': (.35, -26),
    'body.detach': (.43, -26), 'body.lace': (.38, -26), 'jar.knock': (.32, -24),
    'jar.shatter': (.8, -21), 'jar.patch': (.41, -27), 'jar.bagged': (.39, -29),
    'jar.goggles': (.27, -29), 'jar.plug_in': (.36, -25), 'gene.accepted': (.46, -26),
    'gene.rejected': (.41, -26), 'centrifuge.settle': (.64, -28), 'sequencer.read': (.27, -28),
    'courier.booked': (.36, -27), 'turret.dry_click': (.18, -29), 'turret.thump': (.42, -22),
    'turret.fit': (.32, -26), 'dock.charging': (.57, -28), 'emp.burst': (.55, -24),
    'chair.new_blade': (.57, -25), 'chair.pipe_away': (.65, -25), 'collar.install': (.38, -26),
    'printer.squelch': (.41, -26), 'mount.work': (.39, -27), 'mecha.fist_strike': (.52, -21),
    'module.grapple_fire': (.47, -23), 'module.rivet_fire': (.27, -23), 'module.chainsaw': (.64, -24),
    'mecha.jets': (.78, -23), 'mecha.vent_steam': (.82, -25), 'module.medical': (.48, -27),
    'module.mortar': (.71, -21), 'module.missiles': (.69, -22), 'mecha.cargo_open': (.54, -25),
    'mecha.shell_crash': (.87, -21), 'mecha.line_shot': (.32, -24), 'mecha.line_anchor': (.43, -25),
    'mecha.line_snip': (.19, -28), 'head.slurp': (.42, -27), 'head.nod': (.21, -28)
}
EXTRA = {'gantry.weld': 8, 'gantry.arc': 5, 'mecha.build_seat': 6, 'chair.cut': 4,
         'body.bayonet': 5, 'body.unseat': 4, 'jar.tink': 5, 'locker.ratchet': 5}
SOURCES = {}
for f in sorted((HERE / 'foley').glob('*.flac')):
    SOURCES.setdefault(f.stem.rstrip('0123456789'), []).append(f)


@lru_cache(maxsize=None)
def read(path):
    a, sr = sf.read(path)
    if sr != SR or a.ndim != 1 or not np.isfinite(a).all() or not a.any():
        raise ValueError(path)
    return a


def shape(a, lo=42, hi=15300):
    return signal.sosfilt(signal.butter(2, (lo, hi), btype='bandpass', fs=SR, output='sos'), a)


def gain(a, db):
    return a * 10 ** ((db - ns.m_max(a)) / 20)


def stretch(x, speed):
    # Tactile size changes also change resonances. Prefilter when speeding up.
    if speed > 1:
        x = ns.lowpass(x, 19600 / speed, 3)
    return np.interp(np.arange(0, len(x) - 1, speed), np.arange(len(x)), x)


def bed(x, n):
    # Continue material around the loop boundary. The first sample follows the
    # last inside one recording. The edit sits inside the fade, never at a click.
    lap = min(int(.060 * SR), n // 5, len(x) // 5)
    fade = np.linspace(0, np.pi / 2, lap)
    part = x[lap:].copy()
    part[-lap:] = part[-lap:] * np.cos(fade) + x[:lap] * np.sin(fade)
    y = np.resize(part, n + lap)
    y[-lap:] = y[-lap:] * np.cos(fade) + y[:lap] * np.sin(fade)
    return y[lap:]


# Each tuple is (material, relative dB, playback speed, seconds after contact).
DETAIL = {
    'body.suture': [('cloth', -2, 1.5, 0), ('knife', -4, 1.55, .044), ('belt', -1, 1.4, .121)],
    'body.lace': [('scrape', -4, 1.36, 0), ('lid', -5, 1.1, .054), ('switch', 0, 1.16, .125)],
    'jar.patch': [('glass', -3, .86, 0), ('cloth', -4, 1.05, .03), ('pop', 0, 1.27, .12)],
    'jar.plug_in': [('latch', -1, .89, 0), ('brass', -3, .78, .039), ('switch', -2, .93, .13)],
    'body.bayonet': [('lid', 0, .87, 0), ('glass', -6, .83, .009), ('latch', 0, .89, .076)],
    'body.unseat': [('latch', -1, 1.13, 0), ('pop', -2, .98, .047), ('glass', -6, 1.2, .052)],
    'body.detach': [('pop', -1, .89, 0), ('liquid', -2, 1.37, .01), ('bubble', -3, 1.4, .045)],
    'body.cork': [('pop', 0, .85, 0), ('bubble', -4, 1.12, .01)],
    'body.reattach': [('pop', -1, .74, 0), ('cloth', -3, .92, .055), ('belt', -5, .89, .074)],
    'body.syringe_jab': [('key', -2, 1.3, 0), ('pop', -3, 1.55, .021)],
    'body.snip': [('knife', 0, 1.51, 0), ('key', -2, .96, .016)],
    'body.slump': [('thud', 0, .65, 0), ('cloth', -2, .81, .071), ('belt', -3, .8, .14)],
    'body.clothes': [('cloth', 0, .94, 0), ('belt', -4, .91, .034)],
    'jar.knock': [('jar', 0, .88, 0), ('lid', -3, .8, .004)],
    'jar.shatter': [('glass', 0, .68, 0), ('jar', -2, 1.38, .034), ('glass', -3, 1.73, .082),
                    ('glass', -4, 1.18, .146), ('water', -4, 1.21, .094), ('glass', -7, 1.6, .252)],
    'jar.bagged': [('cloth', 0, .75, 0), ('glass', -4, .82, .073)],
    'jar.goggles': [('belt', 0, 1.18, 0), ('key', -4, 1.04, .026), ('glass', -5, 1.35, .054)],
    'chair.plop': [('pop', -2, .73, 0), ('water', -2, 1.09, .02), ('bubble', 0, .86, .032)],
    'chair.saline_glug': [('water', 0, 1, 0), ('bubble', -4, .89, .05)],
    'chair.cut': [('knife', 0, 1.26, 0), ('tin', -4, .84, .011), ('thud', -6, 1.24, .029)],
    'chair.new_blade': [('knife', 0, .79, 0), ('ring', -3, .96, .081), ('switch', -5, .83, .151)],
    'chair.pipe_away': [('press', -2, 1.4, 0), ('pop', 0, .81, .026), ('water', -4, .85, .09)],
    'booth_cut': [('knife', -1, .9, 0), ('tin', -4, 1.03, .008), ('thud', -3, 1.19, .027)],
    'jar.glug_texture': [('bubble', 0, 1.23, 0), ('liquid', -5, 1.12, .042)],
    'gantry.stamp': [('plate', -2, .72, 0), ('piston', -2, .74, .007), ('steel', -3, .69, .027)],
    'gantry.strip': [('tin', 0, 1.25, 0), ('coin', -3, .84, .028), ('plate', -3, .94, .081)],
    'gantry.patch': [('steel', -2, .82, 0), ('latch', -1, .94, .035)],
    'mecha.build_seat': [('latch', 0, .91, 0), ('steel', -3, .78, .012), ('switch', -5, .91, .047)],
    'mecha.shell_crash': [('steel', 0, .64, 0), ('plate', -3, .51, .017), ('tin', -3, .85, .071),
                          ('ring', -5, 1.08, .126), ('thud', -2, .54, .087)],
    'mecha.cargo_open': [('hinge', -3, .78, 0), ('latch', -1, .82, 0), ('slam', -2, .93, .091)],
    'mecha.line_anchor': [('tin', -3, .86, 0), ('steel', -1, .94, .017), ('coin', -4, .76, .029)],
    'turret.dry_click': [('switch', 0, .82, 0), ('type', -3, .74, .033)],
    'turret.fit': [('brass', -2, .92, 0), ('latch', 0, .73, .056)],
    'collar.install': [('lid', 0, 1.18, 0), ('toggle', -2, 1.03, .081)],
    'head.nod': [('wood', 0, 1.18, 0), ('hinge', -6, 1.27, .012)],
    'head.slurp': [('bubble', -2, 1.45, 0), ('pop', 0, 1.28, .076)],
    'module.chainsaw': [('idle', 0, 2.41, 0), ('scrape', -4, 1.28, .024), ('sizzle', -4, .75, .021)],
    'dock.charging': [('switch', 0, .84, 0), ('whirr', -6, 1.19, .064)],
    'emp.burst': [('arc', -1, .91, 0), ('press', -1, .72, .028), ('thud', -1, .61, .002)],
    'centrifuge.settle': [('bubble', -1, .72, 0), ('liquid', -3, 1.1, .054)],
    'gene.accepted': [('bubble', -1, 1.24, 0), ('glass', -4, 1.41, .077)],
    'gene.rejected': [('pop', 0, .79, 0), ('air', -4, .83, .014)],
    'head.warden_shush': [('whirr', -11, 1.22, 0)],
}


def materials(key, take):
    """Select the dry material, retain a quieter layer of the original choreography."""
    group, action = key.split('.')[0], key.split('.')[-1]
    if key in DETAIL:
        return DETAIL[key]
    if key == 'gantry.weld':
        # Leave tightly spaced welds room to cool between contacts.
        return [('arc', 0, 1.14, 0), ('ring', -14, 1.36, .006), ('sizzle', -6, 1.02, .021)]
    if key in ('gantry.arc', 'arms.arc_crack', 'fx.tesla.arc', 'arms.weld_hiss'):
        return [('sizzle', 0, .88, 0), ('arc', -4, .98, .01)]
    if key in ('mecha.motor', 'mecha.bulwark.motor', 'mecha.wheelhouse.motor', 'treadmill.run'):
        speed = {'mecha.motor': 1.42, 'mecha.bulwark.motor': .79, 'mecha.wheelhouse.motor': 1.09,
                 'treadmill.run': 1.64}[key]
        return [('idle', -2, speed, 0), ('lift', -6, speed * 1.15, 0)]
    if key in ('mixer.paddle', 'centrifuge.whine', 'printer.whirr', 'array.steam', 'tesla.hum',
               'jammer.whirr', 'fx.tk.hold', 'jar.drive', 'jar.roll', 'jar.propeller'):
        mat = {'mixer.paddle': 'water', 'array.steam': 'sizzle', 'jar.roll': 'liquid',
               'jar.drive': 'idle', 'printer.whirr': 'lift'}.get(key, 'whirr')
        return [(mat, -1, 1.26 if group == 'jar' else .93, 0)]
    if key == 'mecha.colossus.siege_hum':
        return [('whirr', -12, .52, 0), ('idle', -8, .61, 0)]
    if key in ('arms.lance_hum', 'arms.tractor_hum'):
        return [('whirr', -8, .79 if key == 'arms.tractor_hum' else 1.39, 0)]
    if key in ('chair.curtain', 'machine.flag_down', 'machine.flag_up', 'mecha.chimera.shiver'):
        return [('cloth', -1, 1.18, 0), ('belt', -6, 1.3, .026)]
    if key in ('jar.crack_long', 'jar.tip_over', 'jar.hop_land', 'chair.plonk'):
        return [('jar', -2, .78, 0), ('glass', -5, .84, .023), ('thud', -4, 1.19, .008)]
    if key in ('cradle.seal_pfff', 'rig.plunge', 'splicer.hic', 'leech.bite', 'gene_splice', 'gene_mutation'):
        return [('pop', -2, .86, 0), ('bubble', -4, 1.18, .019)]
    if key == 'mecha.skitter.reel':
        return [('coin', -2, .77, 0), ('scrape', -3, .61, .022)]
    if key == 'mecha.spider_walker.key_wind':
        return [('switch', -2, .73, 0), ('hinge', -3, 1.6, .024)]
    if group == 'mecha':
        size = 1.30 if re.search('hopper|skitter|lunk|kite', key) else .70 if re.search(
            'bulwark|colossus|executive|siege', key) else .98
        if 'drag' in action or 'scrape' in action or 'skid' in action or 'scrub' in action:
            return [('scrape', -1, .61, 0), ('stone', -2, .8, 0), ('tin', -6, size, .021)]
        if re.search('^step|^land|stomp|floor_blow', action):
            return [('thud', -1, .9 * size, 0), ('steel', -8, .79 * size, .008),
                    ('stone', -5, .87 * size, .016), ('switch', -10, size * 1.14, .048)]
        if action in ('hurt', 'clunk', 'collapse', 'hard_hat_clonk', 'backfire_pop'):
            return [('plate', -1, size * .91, 0), ('thud', -2, size * .78, .004),
                    ('tin', -6, size, .034), ('ring', -13, size * .89, .055)]
        if re.search('engine|motor_rev|exhaust|cough|retch|wind_down|ram_stroke', action):
            return [('idle', -1, size * 1.11, 0), ('press', -3, size * .83, .012)]
        if re.search('wing|brocade|parachute|feather|cloth|pilot|flag', action):
            return [('cloth', -1, .79 * size, 0), ('belt', -4, .72, .027)]
        if re.search('anchor|rush_ram|ring_blow|bar_blow|knuckle|grab_close', action):
            return [('plate', -2, .78 * size, 0), ('thud', -1, .72 * size, .009)]
        if re.search('talon|clip|grab_dry|cable|brake|suspension|key_rundown', action):
            return [('hinge', -2, 1.11 * size, 0), ('latch', -4, size, .026)]
    if key in ('turret.thump', 'mecha.fist_strike', 'arms.fist_strike', 'module.mortar', 'module.missiles'):
        return [('thud', 0, .55, 0), ('steel', -3, .62, 0), ('press', -2, 1.03, .015)]
    if re.search('clink|glass|knock|crack$|^tink|drip|vials|plink', action):
        return [('glass', -2, .93, 0), ('jar', -4, 1.18, .006)]
    if re.search('stitch|snip|cut|holster|grip', action):
        return [('knife', -1, 1.2, 0), ('switch', -3, .97, .013)]
    if re.search('breathe|suction|puff|sigh|hiss|inhale|exhale|deflate|steam|jets|vent_blast|whoosh|wind_rush', action):
        return [('air', -3, .92, 0), ('whirr', -5, 1.64, .004)]
    if re.search('clothes|flump|slap|blanket|strap|tug|rustle', action):
        return [('cloth', -1, .96, 0), ('felt', -4, .83, .01)]
    if re.search('paper|read|portrait|booked|card|ticket|tear|envelope', action):
        return [('paper', 0, 1.19, 0), ('type', -5, .98, .028)]
    if re.search('slide|drawer|door|swing|crank|shut|creak|squeak|unfurl|hatch', action):
        return [('hinge', -3, 1.21, 0), ('scrape', -3, .75, 0), ('wood', -5, .87, .027)]
    if re.search('hydraulic|gas_|throw|charge|retract|extend|pressure|nozzle|fire|^burst|prime|line_shot', action):
        return [('press', -2, 1.12, 0), ('air', -3, 1.23, .018), ('piston', -6, 1.13, .003)]
    if re.search('thunk|stamp|gavel|clank|plug|latch|clunk|slam|clamp|set_down|punch|seat|thump|drop|settle|stop', action):
        return [('slam' if group in ('machine', 'locker', 'printer') else 'steel', -2, .94, 0),
                ('piston' if group in ('gantry', 'mecha', 'chair') else 'latch', -3, .94, .005),
                ('wood' if group == 'array' else 'brass', -5, 1.14, .038)]
    if re.search('rattle|ratchet|tassel|clatter|windup|reel', action):
        return [('coin', -1, .82, 0), ('tin', -4, .74, .011)]
    if re.search('spark|arc|zap|static|fizzle|link_|shock|crackle|bzzt|flame|laser|ignite|^phase', key):
        return [('sizzle', -3, .94, 0), ('arc', -6, .84, .006)]
    if re.search('servo|motor|whirr|whine|zip|whir|turntable|spin|coast|scan|propeller|stutter|develop|wind|drive', action):
        return [('lift' if group in ('mecha', 'gantry') else 'whirr', -2, 1.18, 0),
                ('key', -7, 1.26, .008)]
    if re.search('glug|saline|regrowth|fill|drain|wash|paddle|medical|squelch|plip|plop|^stir', action):
        return [('water', -2, 1.2, 0), ('bubble', -3, .97, .026)]
    if re.search('pop|release|jab|snick|squeeze|embalm|gulp|eject|syringe|flop|burp', action):
        return [('pop', -1, 1.11, 0), ('lid', -4, .87, .017)]
    if re.search('bell|ding|chime|horn|beep|alarm|klaxon|whistle|ringback|mumble|murmur|chirp|chant', key):
        return [('switch', -18, 1.07, 0)]
    if group in ('sequencer', 'socket', 'locker', 'time_clock', 'printer', 'machine', 'mount', 'array', 'lanyard'):
        return [('type', -1, .9, 0), ('paper' if group == 'sequencer' else 'switch', -4, .81, .023)]
    if group in ('jar', 'leech', 'gene', 'body', 'cradle', 'splicer', 'mixer', 'rig'):
        return [('lid', -4, 1.21, 0), ('toggle', -5, .97, .01)]
    if group in ('turret', 'chair', 'gantry', 'mecha', 'arms', 'mast', 'dock', 'pile'):
        return [('toggle', -3, .97, 0), ('brass', -5, 1.16, .008)]
    return [('key', -10, 1.2, 0)]


def render(key, take, orig):
    cue = CUES.get(key, {})
    rng = random.Random(f'workshop-1/{key}/{take}')
    if orig is None:
        seconds, target = ALIASES[key]
        samples = int(seconds * SR)
        dry = np.zeros(samples)
    else:
        samples = len(orig)
        target = ns.m_max(orig)
        dry = gain(orig, -24)
    if key.startswith('dolores.'):
        # Preserve speech, timing and both casts. A parallel small paper speaker
        # with light drive, leaving the patient mix's low-pass intact.
        clean = shape(dry, 125, 3400 if key.endswith('.muffled') else 7900)
        box = shape(clean, 290, 3180)
        return ns.finish(.67 * clean + .33 * np.tanh(box * 3.9) / 2.82, target,
                         fade_in_ms=.5, fade_out_ms=4, ceiling_db=-2.6)
    loop = cue.get('loop') or key in BEDS
    contact = round((cue.get('hit_ms') or 0) * SR / 1000)
    if orig is not None and key not in BEDS and key not in ('gantry.weld', 'gantry.arc'):
        # Preserve old timing contours; the mechanics drive the foreground.
        mix = dry * (.56 if key.startswith(('fx.', 'link.', 'staff.', 'gene.')) else .31)
    else:
        mix = dry * (.33 if loop else .065)
    foot = key.startswith('mecha.') and re.search(r'\.(?:step|land|stomp|floor_blow)', key) and 'drag' not in key
    if foot or key.endswith(('.hurt', '.siege_hum', '.lance_hum', '.tractor_hum')):
        mix = dry * .94
    if re.search('bell|ding|chime|horn|beep|alarm|klaxon|whistle|ringback|mumble|murmur|chirp|chant', key):
        mix = dry.copy()
    for i, (pool, db, pitch, delay) in enumerate(materials(key, take)):
        paths = SOURCES[pool]
        idx = (take + i + sum(key.encode())) % len(paths)
        source = read(paths[idx])
        if pool == 'pop':
            # The release is at the very end of the recording. Use one of the
            # preceding suction cuts under it, never a hiss in place of a pop.
            hiss = read(paths[idx % 2])
            source = read(paths[2]).copy()
            length = min(int(.082 * SR), len(hiss), len(source))
            source[:length] += .15 * hiss[:length] * ns.fade_curve(length)
        elif pool == 'liquid' and idx == 0:
            source = source[int(1.14 * SR):]
        elif pool == 'idle' and key == 'mecha.colossus.siege_hum':
            # Only the unloaded rev. A full piston strike repeats conspicuously at idle.
            source = read(paths[1])[-int(.79 * SR):]
        a = stretch(source, pitch * rng.uniform(.92, 1.085))
        if loop:
            x = shape(bed(a, samples), 60, 7600 if pool == 'idle' else 10900)
            mix += gain(x, -24 + db)
            continue
        start = contact + int(SR * delay)
        if start > samples - 80:
            continue
        n = min(samples - start, len(a))
        if key == 'gantry.weld':
            n = min(n, int(SR * (.115 + .018 * (take % 6))))
        if key == 'gantry.arc':
            n = min(n, int(SR * .4))
        muted = (foot or key == 'mecha.build_seat') and pool == 'steel'
        if muted:
            n = min(n, int(SR * .105))
        a = shape(a[:n], 48 if foot else 62, 1650 if muted else 11300)
        end = min(n // 2, int(SR * (.05 if n > .1 * SR else .009)))
        a[-end:] *= ns.fade_curve(end)
        if key == 'gantry.weld':
            a *= np.exp(-np.arange(n) / (.103 * SR))
        if np.max(np.abs(a)) > .0001:
            mix[start:start + n] += gain(a, -24 + db + rng.uniform(-1, 1))
    adjust = {'gantry.weld': -3.2, 'gantry.arc': -2.6, 'mecha.build_seat': -3.4,
              'mecha.bulwark.step_heavy': -.8, 'chair.gas_hiss': -1.8,
              'chair.hydraulic': -3.2, 'chair.hydraulic_short': -2.6, 'chair.servo': -4,
              'chair.scan_chirp': -2.2, 'gantry.turntable': -1.1}
    return ns.finish(mix, target + adjust.get(key, 0), fade_in_ms=.3 if loop else .54,
                     fade_out_ms=.5 if loop else min(13, samples * 210 / SR), ceiling_db=-2.6)


def bake(base, out, quick, workers):
    definitions = json.loads((base / 'sounds.json').read_bytes())
    if quick and (unknown := set(quick) - definitions.keys()):
        raise ValueError(f'Unknown event(s): {sorted(unknown)}')
    premix = copy.deepcopy(definitions)
    routes, jobs, owned = {}, [], set()
    for key, definition in definitions.items():
        inputs = definition['sounds']
        if key in KEEP or key.startswith('gene.quirk.'):
            continue
        if key in ('booth_oopsie', 'head.lookout_alarm', 'array_murmur'):
            continue
        alias = isinstance(inputs[0], dict) and inputs[0].get('type') == 'event' and inputs[0]['name'].startswith('headinajar:')
        if alias:
            inputs = premix[inputs[0]['name'].split(':')[1]]['sounds']
        mapped = key in ALIASES
        count = 3 if mapped else EXTRA.get(key, len(inputs))
        if re.search(r'\.step(_light|_heavy|_drag)?$|\.hurt$', key):
            count = max(count, 5)
        slots = []
        for i in range(count):
            before = inputs[i % len(inputs)]
            item = dict(before) if isinstance(before, dict) else {'name': before}
            old = item['name']
            if not mapped and not old.startswith('headinajar:'):
                raise ValueError(f'Unclassified {key} {old}')
            if mapped:
                item.pop('type', None)
                item.setdefault('attenuation_distance', 16)
            if alias or mapped or i >= len(inputs) or old in owned:
                item['name'] = f"headinajar:workshop/{key.replace('.', '/')}_{i + 1}"
            name = item['name']
            owned.add(name)
            slots.append(item)
            if not quick or key in quick:
                jobs.append((key, i, None if mapped else old, name))
        if slots != inputs:
            routes[key] = slots
            definition['sounds'] = slots

    def file(bank, name):
        return bank / 'sounds' / (name.split(':')[1] + '.ogg')

    def process(job):
        key, i, old, new = job
        x = read(file(base, old)) if old else None
        mix = render(key, i, x)
        if not np.isfinite(mix).all() or not mix.any():
            raise ValueError(job)
        path = file(out, new)
        ns.export(mix, str(path))
        test, rate = sf.read(path)
        if rate != SR or test.ndim != 1 or abs(test).max() > .975 or abs(len(test) - len(mix)) > 2:
            raise ValueError((path, rate, abs(test).max(), len(test), len(mix)))
        return key

    print(f'Baking {len(jobs)} takes from {len(definitions)} events', flush=True)
    with ThreadPoolExecutor(max_workers=workers) as pool:
        for i, key in enumerate(pool.map(process, jobs)):
            if i % 150 == 0:
                print(i, key, flush=True)
    if quick:
        return
    # Ship the signatures and legacy paths too, even for a completely empty --out.
    for f in (base / 'sounds').rglob('*.ogg'):
        relative = f.relative_to(base / 'sounds')
        if 'headinajar:' + relative.with_suffix('').as_posix() not in owned:
            target = out / 'sounds' / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(f, target)
    for path, value in [(out / 'sounds.json', definitions), (HERE / 'workshop_routes.json', routes)]:
        path.write_text(json.dumps(value, indent=2, ensure_ascii=False) + '\n', encoding='utf8',
                        newline='\r\n' if path.name == 'sounds.json' else '\n')
    print(f'{len(owned)} files. {len(routes)} events have updated sample selections.')


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument('--base', type=Path, help='Extracted RC1 assets/headinajar directory')
    cli.add_argument('--out', type=Path, default=DEST)
    cli.add_argument('--only', nargs='+', help='Render just these events, leaving sound definitions alone')
    cli.add_argument('--workers', type=int, choices=(1, 2, 3, 4), default=2)
    args = cli.parse_args()
    with tempfile.TemporaryDirectory() as temp:
        base = args.base
        if base is None:
            archive = Path(temp) / 'original.zip'
            subprocess.run(['git', 'archive', '--format=zip', '-o', str(archive),
                            REFERENCE + ':src/main/resources/assets/headinajar', 'sounds', 'sounds.json'],
                           cwd=ROOT, check=True)
            with zipfile.ZipFile(archive) as z:
                z.extractall(temp)
            base = Path(temp)
        if base.resolve() == args.out.resolve():
            cli.error('The premix must be separate from the output')
        bake(base, args.out, args.only, args.workers)


if __name__ == '__main__':
    main()
