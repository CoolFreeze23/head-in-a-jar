# Foundry • art direction and measurements

Foundry is an optional client resource pack for Head in a Jar 0.8.5 on Java 1.21.1. The workshop needs to read as one maker's equipment. A jar still needs to show the face, a Pile still needs a visible charge indicator, and a desk notice still needs to be funny at a glance.

## What the source textures show

These are observations from the shipped pixels, separate from the artists' own descriptions. The references stay outside the project. The pack contains only Head in a Jar art and pack metadata.

- **Create.** The [brass casing model](https://github.com/Creators-of-Create/Create/blob/mc1.21.1/dev/src/generated/resources/assets/create/models/block/brass_casing.json) names a shared texture for its faces. In [6.0.10](https://modrinth.com/mod/create/version/6.0.10%2Bmc1.21.1?dep=1), that 16px casing uses 17 visible colors. A dark outer contour, narrow bright metal band and deep inner shadow frame a broad, subtly striped wooden field. The brass ingot has nine colors. It concentrates the brightest reflection on a corner, and the dark outline stays warm. The contrast and placement of the glint explain the material at a glance. The reference here is the base face, excluding connected variants.
- **Farmer's Delight.** The [stove and cookware](https://github.com/vectorwing/FarmersDelight) use different amounts of contrast for lit openings, dark iron, brick and wood. On the stove front, 183 of 256 pixels match between the idle state and the first lit frame. The original frame remains recognizable while fire draws the eye to the opening. The [project changelog](https://github.com/vectorwing/FarmersDelight/blob/1.21/changelog.md) also documents consistency work across lit and unlit textures.
- **Supplementaries.** The [1.21.1 release](https://modrinth.com/mod/supplementaries/version/rWq0ko29) shows how far a small ramp can go. Its key has seven visible colors. A yellow bow, bright lip and brown cutout keep it legible. Quiet wood on the casing of a clock leaves space for the face and hands.
- **Vanilla.** Iron block, cut copper, barrel side, blast furnace and crafting table show how the spacing of highlights describes different materials at the same pixel scale. In the spyglass and shears, a handle, working end and strong silhouette survive even at inventory scale.

## Measurement

The sample includes direct children of each namespace's block and item texture directories. It excludes subfolders, non-16×16 images, files with animation metadata, and sprites with fewer than 32 nontransparent pixels. Transparent pixels do not count. Each entry is a median over textures, with every file weighted equally. A jump means adjacent visible pixels differ by at least 25 on a 0–255 luma scale using Rec. 709 weights on stored RGB. The count includes both horizontal and vertical neighbors.

| Source and release | Type | Files | Colors | Largest color share | Jumps |
| --- | --- | ---: | ---: | ---: | ---: |
| Minecraft 1.21.1 | Block | 905 | 8 | 25.8% | 24.1% |
| Minecraft 1.21.1 | Item | 591 | 10 | 22.0% | 47.2% |
| Create 6.0.10 | Block | 260 | 17 | 17.4% | 30.8% |
| Create 6.0.10 | Item | 108 | 10 | 21.7% | 54.1% |
| Farmer's Delight 1.3.4 | Block | 190 | 8 | 26.7% | 32.6% |
| Farmer's Delight 1.3.4 | Item | 143 | 13 | 18.8% | 57.0% |
| Supplementaries 4.0.2 | Block | 266 | 7 | 25.0% | 24.3% |
| Supplementaries 4.0.2 | Item | 71 | 8 | 23.8% | 47.1% |

These 2,534 files cover many materials. Comparing a block face to a complete machinery atlas would distort the result. Treat the medians as a guide to how much information fits on a face. Keep the number of abrupt changes low in broad surfaces. Let outlines and symbols carry stronger contrast on an item.

## Decisions for Noggin & Sons

1. **Separate the structure, fasteners and action.** Dark petrol paint belongs on cast members and punched recesses. Ivory identifies clinical panels. Copper and brass draw attention to fittings. Maintain separate colors for leather, wood, copper, cold steel, rubber and electrical states. The dark base anchors the glass. Keep the central glass at 28/255 alpha on the standard jar.
2. **Give each face one primary read.** Place short highlights on a top or leading edge, a shadow under an overhang and controlled clusters on exposed surfaces. Keep breaks in bright lines. Avoid repeating a bright border around every cube. Use named steps or half steps from palette D, with the original tint and display channels where required.
3. **Draw the object at 16 pixels first.** Reuse silhouettes between related items only when the material or emblem remains unmistakable. The Workbench echoes its vise. The Battery Rack repeats its three copper cells. The reduced jar keeps its stencil, and similar lenses have individual fittings. Inspect inventory icons at native resolution.
4. **Respect display surfaces.** Preserve both language variants and the shapes of all letters. Leave a background row below each lower caption before starting the border. Preserve slot frames, ghost silhouettes and the positions of code-drawn meters. Test short or narrow lettering as well as long words.
5. **Keep signals stable.** Preserve original animation metadata, sheet dimensions, lamp meaning and the mask under each glow. Give the heavy assemblies additional braces or catches to distinguish them from standard ones. Preserve all data-driven dent maps in the underlying mod.
6. **Review in context.** Judge front and side views at the same scale as the original. Check small fittings and look for loss of contrast in dim light. Software previews show rest poses and an illustrative head. Live world lighting, shaders, tint multiplication and motion still require a Minecraft client.
