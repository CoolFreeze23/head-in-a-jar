# Head in a Jar sound pipeline

The Workshop mix layers close recordings, designed mechanical effects and the mod's original synthesis.
It keeps the timing of the existing voices, the company jingles, desk bell and feedback signals.
The compiled game only needs the OGG files, event definitions and the usual mod dependencies.

DOLORES uses a [separate voice pipeline](../voice/README.md).

## Rebuild the Workshop mix

The build uses Python 3.11 or later, NumPy, SciPy, soundfile, and ffmpeg with libvorbis on PATH.
Run from the root of the checkout. Gradle packages the checked-in assets directly.

```
python tools/snd/workshop.py
python tools/snd/check_workshop.py
```

The renderer reads the premix from Git commit `498aa2a05ddbdf8894ed0641c782b40b4b4588ba`
(0.8.6-rc.1) and combines it with `foley/*.flac`. Keep that revision accessible. In a shallow
checkout, both scripts accept `--base PATH` pointing to an extracted RC1 `assets/headinajar`
folder containing `sounds.json` and `sounds/`. Never use the rendered bank as its own premix.

- To audition just a few changes, pass `--only chair.cut gantry.weld`. This leaves the event table alone.
- Use a full render for changes to take counts, aliases or shared paths. It updates `workshop_routes.json`,
  which `tools/gen_data.py` applies after the last event generator has run. Regenerating data preserves
  subtitles, including those shared across multiple variants.
- To test a clean render, supply `--out PATH` and then check it with `check_workshop.py --bank PATH`.
  The output includes the unchanged signatures and legacy takes. The language files and credits come
  from the checkout. The full renderer also refreshes the checkout's route table.
- The checker verifies registered IDs, routing, English and Brazilian Portuguese subtitles, references,
  source credits, peak headroom and timing. Any changed take must decode as finite mono 44.1 kHz Vorbis.
  A routing or sample check cannot tell whether an action feels right. Listen in motion too.

## Update subtitles without replacing the audio

After editing the subtitles in the sound recipes, run both commands from the repository root.

```sh
python tools/snd/build.py --events-only
python tools/gen_data.py
```

The first command rewrites `events.json` without rendering any audio. The second regenerates the game data,
including the translated subtitles, and applies the Workshop routes. The existing Workshop takes stay in place.

## Editing and listening

`workshop.py` gives specific actions their own material combinations in `DETAIL`. The remaining
families select materials in `materials()`. Timing offsets are measured from contact. For sustained
sounds use a continuous source with the cue's loop flag or an entry in `BEDS`. Check the loop with
headphones for a periodic click. Review the blade, latch, voice and drain together in both languages.
For a mech, compare unloaded movement, hauling, a damaged limb and running down the battery.
For machine rooms, listen on both sides of a solid wall and with more than six machines in earshot.

Source names and credits are in [WORKSHOP-SOUNDS.txt](../../src/main/resources/META-INF/WORKSHOP-SOUNDS.txt).
The source directory includes trimmed CC0 recordings and effects made with OpenAI Sound. The game
loads the final mix. The raw recordings and Python tools stay out of the JAR.

## Original synthesis recipes

**Warning.** Running the full legacy sound build (`python tools/snd/build.py`) replaces the finished Workshop takes
with the original RC1 premix. Building a single event or family also overwrites the corresponding audio. Use a separate checkout for recipe development. The Workshop renderer always uses
the pinned original premix. To adopt a new premix, explicitly update the reference and validate all routes.

### Recipe files

| File | What it is |
|---|---|
| `nsynth.py` | The kit: struck modes (metal, glass), filtered noise, swept and FM oscillators, the motor model, bubbles, crackle; the finishing chain (rumble high-pass, DC removal, edge fades, loudness normalisation, -1.5 dBFS limiter); bit-exact OGG export. `place()` refuses to cut a layer off while it is still above -60 dB. |
| `recipes_feedback.py` | The feedback family: refused, done, warning, danger. |
| `recipes_jar.py` | The bare jar: tink, glug. |
| `recipes_chair.py` | The Separation Chair's operation, keyed to its animation. |
| `build.py` | Renders the original sounds and writes `events.json` as UTF-8 without a BOM. Use `--events-only` to skip rendering. The script rejects garbled text. Read the file with `encoding='utf-8'`. |
| `measure.py` | Checks every file against its loudness class and its named vanilla reference; draws spectrogram pairs. |
| `events.json` | Generated event list with files, volume, pitch range, attenuation, category, timing and subtitles. |

### Running the original recipes

Use Python 3 with NumPy and SciPy. Put ffmpeg with libvorbis on PATH. `measure.py --spectro` also uses Pillow.

```
python tools/snd/build.py                     # every sound, then events.json
python tools/snd/build.py chair.cut           # one event (events.json is always rewritten in full)
python tools/snd/build.py --family chair      # one family
python tools/snd/build.py --help              # usage; builds nothing
python tools/snd/measure.py --refs DIR [--spectro]
```

`--refs` is a folder of vanilla reference files for measuring only (copied from the game's asset store, named as in the
recipes, for example `block__iron_trapdoor__close1.ogg`). They never go into the repository.

Output goes to `src/main/resources/assets/headinajar/sounds/<family>/<name>_<take>.ogg`. Each take uses seed
`1000 x take + crc32(event id) % 1000` and is encoded with ffmpeg's bit-exact flags, so a rebuild gives the same bytes.
The older files directly in `sounds/` come from `tools/make_sounds.py` and are not touched here.

### Original synthesis targets

- Mono OGG Vorbis, 44.1 kHz, quality 5. Sample peak at or below -1 dBFS after decoding.
- Starts and ends at silence: exactly zero at both ends before encoding; the last 50 ms at least 40 dB under the
  loudest 10 ms; no 5 ms frame that falls 30 dB from the one before (no hard cuts).
- Loudness: the maximum momentary loudness (K-weighted, 400 ms) sits within 2 LU of its class target and of its named
  vanilla reference as the game plays it. The file carries the loudness; code plays it at volume 0.8-1.0.

| Class | Target | Vanilla neighbour |
|---|---|---|
| Signature moment (the cut) | -18 | smithing table, beacon deactivate |
| Clamp, latch, alarm | -22 | iron door and iron trapdoor closing |
| Hiss, glug, clamp release | -24 | fire extinguish, bottle fill |
| Servo, hydraulic, glass clink | -27 | piston |
| Done chime, warning | -28 | note block, beacon ambient |
| Tick, relay, blip | -31 | crafter |

- Spectral centroid within an octave of the reference's; heard length (to -40 dB) inside the range for its kind
  (click 0.03-0.15 s, clamp or latch 0.15-0.40, a move as long as the move plus its stop, hiss 0.6-1.6, glug 0.4-0.8,
  stinger 0.6-1.5).
- Every file states where its hit lands. A sound played from an animation keyframe has its hit at 0-5 ms; a sound
  played by the server may start a whole number of ticks early (`contact_offset_ticks`) so its hit lands on the
  contact tick.
- Takes of one event differ by at least 5 % in centroid or length, by construction (per-take tables), not by chance.

## The house sound

1950s industrial-domestic: enamel and brass machines that work well and are a little pleased with themselves.
Mechanisms are crisp and dry, built from the same parts (clamp, servo, hydraulic, hiss, ratchet, relay, arc), so every
machine in the mod sounds like the same company made it. One FM voice, a vibraphone-like bell with carrier and
modulator at 1:3.5, is reserved for the company talking to the player: the done chime, the refusal, the warning, the
alarm's strike, the chair's countdown and ding. Their intervals come from the company's four-note motif, C E G C.
