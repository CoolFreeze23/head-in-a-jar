# How Head in a Jar's textures are made

Every texture in `src/main/resources/assets/headinajar/textures/` has exactly one source, and
`art/textures/manifest.json` says which:

| source | what is edited | who writes the PNG |
|---|---|---|
| `map` | a pixel map, `art/textures/<same path>.txt` | `tools/tex/tex.py build` |
| `painted` | the PNG itself, in any pixel editor or Blockbench | the painter |
| `legacy` | nothing yet: an early placeholder | `tools/draw_textures.py` (and `draw_p2.py` to `draw_p6.py`) |

The manifest also records the SHA-256 of what the tools last wrote. If a PNG differs from that record, the map
compiler refuses to overwrite it and suggests adopting the file as `painted`. The old draw scripts write only
`legacy` files, and only while they are unchanged.

## The palette

`art/palette.json` holds every colour the mod uses, as named ramps from darkest (step 0) to lightest: enamel,
brass, steel, teal glass, rubber, warning yellow, jar glass, saline, flesh, bone, plus copper, clear glass and
iron taken unchanged from vanilla, and the emissive ramps for indicator lights and screens. A colour is named
`brass.3` or by its alias `b3`. The house materials come in four style sets (A, B, C, D) with the same names, so
one command recolours every pixel-mapped texture:

    python tools/tex/tex.py set-default B

Print the palette with `python tools/tex/tex.py palette` (add `--set B` to see another set).

## Foundry resource pack

Foundry extends the 17 Workshop textures across the whole mod as a client-side resource pack for Minecraft Java 1.21.1. See the [reference study and art direction](../tools/tex/foundry/STYLE-GUIDE.md) for measurements and the [family dispatch](../tools/tex/foundry/build.py) for the painter of each file. The pack is independent of the normal Gradle build.

Run the commands below from the repository root with Python 3.11 or later and Pillow. Use the original 0.8.5 JAR for `$original` and a fresh ZIP path for `$out`. The CSV beside the ZIP compares every sheet to the supplied baseline. Without `--baseline`, the report uses the checkout, which already has the pilot.

```powershell
python -I -B tools/tex/tex.py check
python -I -B tools/tex/foundry/build.py $out --baseline $original
python -I -B tools/tex/foundry/verify.py $out $original
```

The painters use palette D plus adjacent half steps. They read the named parts in the art models and never write into the mod assets. Edit the corresponding painter and rebuild the archive. Keep sign lettering and slot positions aligned, compare the alpha of each sheet to its source, and check the 16×16 items at native size. The only intentional alpha changes relative to 0.8.5 are cutouts for item sprites and the five pilot jar sheets. The 11 images under `assets/headinajar/mecha/dents/` are renderer data outside the texture tree. Leave those with the underlying mod.

For a fresh texture survey, pass the namespace and its own JAR to `python -I -B tools/tex/foundry/study.py`. For example, use `create` with the Create JAR. This computes the summary from local files without copying reference pixels.

## Workshop textures · 0.8.5

The workshop uses [palette D, Separation](palette.json). Keep the face clear through the glass. Use ivory enamel
on the lid, dark petrol and steel at the base, and brass and copper on fittings. Keep the lamp and warning colours
for working signals. The 17 textures share the original models and UVs.

### Repaint the eight sheets

Run from the repository root with Python 3 and Pillow. These painters write directly to the mod assets.
Save any hand edits first. Paint the **Life Support Jar** before the next three scripts, which read
`entity/jar.png`. The bell painter writes both sizes. Add `--check` to any of the first four commands to
compare its output in memory.

```sh
python -I art/entity/jar/paint_jar.py
python -I art/entity/jar_intake/paint_jar_intake.py
python -I art/entity/jar_reduced/paint_jar_reduced.py
python -I art/entity/jar_bell/paint_jar_bell.py
python -I art/machines/jarred_head/paint/paint_jarred.py
python -I art/chair/paint/paint_chair.py
python -I art/machines/galvanic_pile/paint/paint_pile.py
```

The last three paint the Jarred Head plinth, Separation Chair and Galvanic Pile independently.
After reviewing the changes, record the painted sheets in the manifest. The chair glow mask and animated
Pile felt are also regenerated. They should stay unchanged and are excluded from the preview.

```sh
python -I tools/tex/tex.py adopt entity/jar.png entity/jar_intake.png entity/jar_reduced.png entity/jar_bell_s.png entity/jar_bell_m.png
python -I tools/tex/tex.py adopt block/machine/jarred_head.png block/separation_chair.png block/machine/galvanic_pile.png
```

### Edit the nine icons

Edit the 16×16 [item maps](textures/item/) for the four Life Support Jar tiers, Reduced Jar and four Jarred Head
variants. Keep them as maps. Build just the icons you changed, for example
`python -I tools/tex/tex.py build item/life_support_jar.png`. The [pack list](../tools/tex/workshop_pack.py)
gives all nine names. Each `item/<name>` uses `art/textures/item/<name>.txt`.

### Preview without rebuilding the mod

```sh
python -I tools/tex/tex.py check
python -I tools/tex/workshop_pack.py Workshop.zip
```

Use a new ZIP filename. The packer checks all 17 hashes before writing. Put the ZIP in the 0.8.5 client's
`resourcepacks/` folder and enable it under **Options → Resource Packs**. Disable it to restore the underlying
textures. The JAR and server stay untouched.

## Pixel maps

A pixel map is a small text file: a header, a key from aliases to palette colours, and one row of aliases per
pixel row. It is mirrored under `art/textures/`: `art/textures/block/foo.txt` makes `block/foo.png`.

    texture: block/foo.png
    size: 16x16
    key:
      ..  clear
      s3  steel.3
      s4  steel.4
      tb  teal_glass.1 @110      # alpha after @
      R3  indicator_red.3  glow  # also written to foo_glowmask.png
    pixels:
    s4 s4 s4 s4 s4 s4 s4 s4 s4 s4 s4 s4 s4 s4 s4 s3
    ...

- Aliases are one or two characters, all the same length within a file. Two-character rows may be spaced for
  reading; one-character keys (`a  steel.3`) keep wide entity and model sheets compact.
- A key value is a palette key (`steel.3`), a palette alias (`s3`), `clear`, or `#rrggbb` for a deliberate
  exception to the palette (the build and the checker flag it).
- `size:` is any width and height. Entity and GeckoLib sheets work the same way as 16x16 faces.
- `glow` on a key line writes those pixels into a `_glowmask.png` companion, the way GeckoLib draws emissive
  parts.
- `frames: N` with N frames stacked top to bottom (and optional `frametime:` in ticks and `interpolate: true`)
  makes an animated strip and its `.png.mcmeta`.
- Lines starting with `#` are comments. Files and folders whose names start with `_` are never built;
  `art/textures/_templates/` holds commented examples of each kind.

The compiler is deterministic: there is no randomness anywhere in it, and the same map and palette always give
the same bytes.

## Commands

Run from the repository root with Python 3 and Pillow.

| command | does |
|---|---|
| `tex.py build` / `tex.py build block/foo.png` | compile every map, or one |
| `tex.py check` | no writes; fails if a mapped PNG does not match its map, a PNG is not in the manifest, or a tracked PNG changed by hand |
| `tex.py adopt item/foo.png` | make a PNG `painted` (after painting over a compiled file, or for a new painted file) |
| `tex.py import block/foo.png` | start a map from an existing PNG by nearest palette colour, reporting how far each colour moved |
| `tex.py render art/textures/block/foo.txt --out preview.png --scale 8 --set C` | look at a map without touching the mod |
| `tex.py swap --set B --out some/folder` | recolour mapped and painted textures to another style set in a separate folder |
| `tex.py measure block/foo.png` | the style-rule measurements (colour count, largest colour share, neighbour jumps, regions, lone pixels, palette membership, alpha, emissive share) with pass or fail |

All commands are `python tools/tex/tex.py <command>`.

## Painting by hand

Paint the PNG, then run `tex.py adopt` on it. From then on the PNG is the source; delete its map or rename it to
start with `_` if you want to keep it for reference. Variants of a painted texture (another paint colour, an
on and off state) are best made as an exact colour swap between two ramps of the palette.
