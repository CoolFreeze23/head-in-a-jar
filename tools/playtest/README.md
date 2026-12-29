# The first shift

A new employee has half an hour to find one ingot. Payroll has allotted several meetings to discuss it.

Run these playtests on a local copy of Head in a Jar for Minecraft Java 1.21.1. The controller, checks and recordings live in the development client. The production JAR must exclude them.

## What counts

| Session | Give the tester | Evidence required |
| --- | --- | --- |
| Survival | Normal survival, standard initial inventory and all in-game help | Within 30 minutes, take a Surgical Steel ingot, find the Separation Chair recipe and explain how to get the next parts. |
| No handbook | Identical opening, written and Patchouli handbooks closed | Same milestones. Advancements, recipes, tooltips and the world remain available. |
| Workshop | A separate survival world with two chests of raw materials and ordinary tools | Within 20 minutes, sign, separate, change control, fit a module and demonstrate what it does. |

Give each session to a different first-time player. Send only the neutral tester brief so the milestones stay a surprise.

Match the seed, preset, time and starting position in the two survival worlds. Reset the spawn radius to ten before play. Keep workshop times separate. The flat, daylight workshop has mob spawning disabled so players can focus on the controls.

### Split the work

1. The coordinator freezes the source, names a candidate and assigns one owner per change. Keep the last accepted build and evidence. Use at most four active workers including the coordinator.
2. Independently ask a progression designer, a vanilla player and a lore reader for the first confusing step, its consequence and a measurable repair. Compare notes only after each files a proposal.
3. Engineers reproduce the failure and add a regression test. A different reviewer checks the implementation, saves, ownership and optional integrations. A reader checks English and Brazilian Portuguese in both editions, including short screens and rebound controls.
4. Fresh testers play with no inherited context. The coordinator records visible evidence and asks for an unaided debrief. Use one independent judge at a time after the runs. Never give the judge a target score to award.

## Preflight

Use a JDK 21 development environment, Python 3.10 or newer, Gradle wrapper dependencies and FFmpeg with libx264 and ffprobe. The examples use PowerShell at the repository root. Choose a new output directory outside the checkout for every session. The code never needs an existing world, launcher profile, external server or physical mouse.

- Use a clean development copy with no optional JARs in `libs/` for the baseline. The wrapper records the contents of `libs/` in the manifest. For Patchouli add its NeoForge 1.21.1 JAR only. Reserve an extra 1.2 GB for its full language reload. For supplier checks add the matching Vanilla Backport and Platform JARs and use `-Psupplier`.
- Run one client at a time or use separate development copies with matching `src/main` fingerprints. Check available RAM, commit headroom and disk first. At 20 frames per second a half hour is roughly 36,000 PNGs. Reserve 20 GB per client plus space for the game and encoding. Avoid other memory-intensive jobs. Keep the hotbar, GUI scale, difficulty and seed the same across a pair.
- Keep a pre-change transcript, screenshots and checksums. Record Minecraft, loader, dependencies, build ID, source revision plus local diff and active config. Flag every change after a test and repeat the checks it affects.

```powershell
$lab = 'D:/jar-trials/example'
python -B -X utf8 tools/gen_p27_clarity.py fit
python -B -X utf8 tools/print_handbook.py --check
python -B -X utf8 tools/check_docs.py
.\gradlew.bat --no-daemon build runGameTestServer
python -B tools/playtest/run.py controls "$lab/controls"
python -B tools/playtest/run.py survey "$lab/survey"
python -B tools/playtest/run.py review "$lab/review"
python -B tools/playtest/run.py signing "$lab/signing"
python -B tools/playtest/run.py onboarding "$lab/onboarding"
python -B tools/playtest/run.py materials "$lab/materials"
python -B tools/playtest/run.py discovery "$lab/discovery"
python -B tools/playtest/run.py discovery_ui "$lab/discovery_ui"
python -B tools/playtest/run.py ponder "$lab/ponder"
python -B tools/playtest/run.py patchouli "$lab/patchouli"
```

Run the last command in the Patchouli copy. Use `--offline` with an already populated Gradle cache. Read `report.txt`, the client log and screenshots for each scenario. A successful process exit alone does not verify a screen.

- **Controls** checks the opening book in both languages, recipe placement with a potion and then water, and one post-death recovery message. Look for zero output and a disabled craftable filter with only a healing potion, then two saline bottles with water. Verify that no replacement book appears automatically.
- **Materials** uses twelve named shots in a fresh flat world. Run the same script for each build with separate session folders, the same resolution and the same client settings. Compare the chair, occupied jar and Pile at a distance, in close-up, at night and by lantern light. Check the hotbar and the free jar separately. Keep these screenshots out of survival scoring.
- **Onboarding** stages a two-by-two blend recipe, the five training scenes, machine panels and signing. Check that the iron clue survives an early visit and disappears after steel. Read each sign, inspect the ghost items, then compare the empty aisle with a blocked ceiling. Check that releasing Sign halfway cancels it. These are operator screenshots. They do not show what an unprompted player will notice.
- **Review** stages a Pile tooltip, two potion types, placement from the recipe book, a satchel pickup and a carried swap. Inspect the actual tooltip, output, pickup hint, body spacing and successful return. This footage is an operator demonstration, excluded from scoring.
- **Signing** shows the revised Pile warning, the steel advancement, empty sequencer and a stocked chair. Inspect the terms on hover, an unobstructed progress bar while held, terms again after cancellation and a completed signature. Check the Pile and sequencer in both languages.
- **Discovery** is a staged walkthrough in a separate flat world, excluded from survival scoring. The runner sets 1280 × 720 and GUI scale 2. Check the folded corner after reopening Orientation Day, all seven results for `27-B`, the Servo quantities and the chair recipe. Compare both fittings with the empty table after expiry. Inspect the tray and overhead warnings, rear Pile contact, chair screen, all five demonstrations and the first five Creative rows. The runner checks the bookmark file, screens, supply responses and screenshot files. It cannot tell whether the pictures look right.
- **Discovery UI** repeats the first bookmark, then clears it at GUI scale 3. Check both instructions below the advancement panel. Verify that aiming at the crafting table shows no chalk and opens the table. Aiming at stone should show a footprint that matches where the chair lands.
- **Ponder** takes about 150 seconds after entering a fresh Survival world. Use English, 1280 × 720, GUI scale 2, the default W binding and a closed recipe book. The script stages six workshop items and eight frames. It checks each W transition, the visible Related buttons against `guide.json`, the frame tag round trip, 80 named screenshots and 41 short timing logs. Inspect the pictures separately.
  1. Compare the chair’s prompt and W progress with the first recipe page. Hovering and clicking the first Related icon should lead to the Excision Head. Check the return to the chair, then the two right-arrow clicks for placement and signing. Look for the green clearance outline and the jar on the tray.
  2. Check the steel recipe, Pile fuel and power, rolling jar, cow and blood sample, and the pig beside the Time Clock. For each of the eight frames compare the `drive` and `motion` poses and inspect the intervening strip. On Wheelhouse, verify the Gantry and frames tag lists the other frames and Backspace returns to the chapter.
  3. The `_tNNNN` suffix records the client tick requesting each screenshot. Match it to `INPUT` in the report and the tick column in `recording/*/frames.csv`. Milliseconds start at zero in each strip. Timeline clicks skip ahead, so these samples cannot establish uninterrupted playback or reading time.
  4. Check packaging separately. First test the built JAR without loose Ponder or Flywheel libraries, then with Create installed. Verify the mod list contains one copy of each library.
- **Survey** tests valid normal-world starts for seeds 10000 through 10023. Record nearest branch type, distance and misses within 1,024 blocks. Distances are horizontal from the climate spawn target to structure locate coordinates. Check terrain, visibility, barrel loot and buttons separately in play.
- **Patchouli** shows both spreads of Welcome and Shopping List in both languages. Use a full resource reload for language changes. Inspect for clipping, broken links or a fallback page. Wait for the steel memo and check both translations. Check the written edition and previously issued books separately.
- **GameTests** cover the core progression and the new saline, death, Pile and carried-swap paths. Check ownership, saved-state reload, small jars, blocked space, diagonals, potions in either grid, shift-clicks and a replaced recipe. Confirm the expected count for the selected integration profile and zero required failures.

## Run a blind session

In one terminal run a single command and keep it running. In another, give a new tester access only to the copied controller, the opening screenshot and their own returned screenshots. The controller writes input through the dev client's local file queue. Treat it as a collaboration tool for trusted testers, never a sandbox for untrusted scripts.

```powershell
python -B tools/playtest/run.py survival "$lab/open" --seed 2026121301
python -B tools/playtest/run.py survival "$lab/closed" --seed 2026121301
python -B tools/playtest/run.py workshop "$lab/shop"
```

Pass `--version` if the build identifier differs from the wrapper default. The clock begins at the opening screenshot. Queue the tester before that frame. The controller ends at the deadline between batches or after six minutes without input. To end a completed run early, pause with Escape, let the last screenshot finish, then run `python -B tools/playtest/run.py stop "$lab/shop"`. Wait for the client to flush both the report and the PNG writers.

### Neutral tester brief

> You are trying a Minecraft mod for the first time. Discover what it adds and get as far as you can using only what you see in the game. Use ordinary survival controls. No outside links, commands, guides, logs, source files or other sessions. Start at the supplied screenshot. Your time includes thinking and deaths. Play actively. At the end describe what you achieved, what you think comes next and why, and what confused you. Include screenshot names for important moments.

Tell the tester their time budget and controller path. For the closed condition add only “Keep the written and Patchouli handbooks closed. The ordinary crafting recipe book is available.” For the workshop mention stocked supplies. Provide no goal checklist or hint. Ask about the next step **before** revealing the objectives.

```powershell
python -B "$lab/open/play.py" "turn 30 0; press w hold 16"
python -B "$lab/open/play.py" "hotbar 2; click left hold 24"
python -B "$lab/open/play.py" "press e"
python -B "$lab/open/play.py" "mouse 480 210"
python -B "$lab/open/play.py" "at 480 210 shift; press escape"
```

The result is one screenshot path per batch. Read and display it in the same tool call when possible. Use 960 × 540 screenshot pixels. Holds and waits count ticks. Release keys before thinking. Keep batches short near ledges, water and mobs. Use the same controls for every tester. If testing a pathfinder, inventory query or autonomous mining tool, label it as assisted and run it separately. Such tools can answer a discovery question for the player.

## Review the film

Save continuous footage, including menus, hesitation, mistakes, recovery and death. Never join partial runs to claim a completed session. A clean recording has one `recording/*/frames.csv`, sequential PNGs, a report with `commands=false`, no exceptions and matching frame counts. During capture `frames.partial.csv` checkpoints the monotonic clock every 20 frames. An interruption can leave a partial row or unwritten PNGs. Preserve originals, verify consecutive decodable frames, mark the last known good time and repeat the full run with a fresh tester. Separate control delays from progression problems.

Write a `chapters.json` in each session with the first entry at zero, in strictly increasing seconds. Check chapter times against what is actually on screen.

```json
[{"t":0,"title":"An ordinary morning"},{"t":12.5,"title":"Opening Advancements"}]
```

Create an `index.json` in the lab. Each session has a unique lowercase ID, a source folder relative to the index and an MP4 beside the player. Optional `aha` and `snag` entries are jumps in seconds. Omit an unobserved event. Set `recording` to false for a historical film without input metadata and provide an accurate `method` and `format`. Comparisons take two session IDs and verified times, for example `{"title":"First clue","note":"Compare the wording.","before":["previous",12],"after":["open",6]}`.

```json
{
  "sessions": [{
    "id":"open", "source":"open", "file":"Open.mp4", "label":"Survival",
    "premise":"Normal difficulty, handbook available",
    "result":"Describe the furthest verified milestone.",
    "hesitation":"Describe a specific wrong turn.",
    "aha":[12.5,"Open the clue"]
  }],
  "comparisons":[]
}
```

```powershell
python -B tools/playtest/encode.py "$lab/open" "$lab/watch/Open.mp4" --jobs 2
python -B tools/playtest/viewer.py "$lab/index.json" "$lab/watch"
```

Repeat encoding for each film before building the player. The encoder verifies every presentation timestamp, keyframe at chapter boundaries and final duration. It resolves duplicate millisecond stamps by moving a collision forward one millisecond. Open `Watch.html` offline, check all chapters, click rings, next input, playback speeds and comparison jumps. Zip it with the MP4s. A ring marks a menu click, never a world target.

## Decide what changes

| Step | If the tester stalls | Cross-check |
| --- | --- | --- |
| Spawn or death | Missed memo, lost book, death loop | Check first hotbar, Advancements, recovery and whether another book was issued. |
| First ingot | No iron, bone meal, coal or charcoal | Record time spent obtaining each, deaths and navigation costs. Check crafting, smelting and taking the output separately. |
| Chair recipe | Search returns unrelated items | Verify the steel unlock, crafting table, show-all filter, 27-B, component names and language. |
| Parts | Cannot find amethyst or a seal | Ask for an explanation in their own words. Check geodes, slime, honeycomb, optional branches and environmental clues. |
| Workshop | Machine appears inert | Check orientation, clearances, power transferred to the chair, queued fuel, actual water bottles, load checklist and signature. |
| After signing | Unable to act | Verify swap, signal, jar menu, module power, an actual interaction, pickup, safe placement and recovery. |

Log elapsed time, screenshot or chapter, what the player expected, what happened, the first missed clue, recovery and impact. Separate critical loss or a blocked route from repeatable confusion, minor friction and controller failures. Include misses and incomplete runs in the record. Do not count a toast alone as comprehension.

**Balance decision.** Freeze candidate A with original costs and world generation. If repeated evidence isolates an ingredient or access problem, change exactly one variable in a separate candidate B. Pick two unseen seeds before testing. Use a new tester for each build on each seed, with identical conditions. Keep B only if it goes farther or reaches the same milestone at least three minutes sooner on **both** seeds with no regressions. Otherwise keep A. One walk, one death or three demonstration runs cannot establish population-level behavior.

**Judgment.** Score discoverability 25%, vanilla integration 20%, progression and balance 20%, reliability 15%, lore and identity 10%, visual and interaction polish 10%. Cite a time or a test for each finding. A pass requires at least 9.5/10 weighted, every category at least 9, all blind milestones, all required tests and zero open critical progression issues. Return failed criteria to their owner and independently retest changes. Publish the measured result even when the target is missed.

**Package locally.** Inspect the JAR for required assets, mixins and translations and exclude smoke and GameTest classes. Verify the pack index, dependency hashes and exact embedded JAR. Launch the packaged JAR in a clean production profile and join a disposable world. Keep the candidate, source diff, SHA-256 sums, test record and player together. Leave the public release untouched.

## Ponder motion review

Run [ponder-qc.txt](ponder-qc.txt) as the smoke script with `-Dheadinajar.smoke.ponder=true`, English, a fresh flat world, 1280 × 720 and GUI scale 2. Put the packaged mod on the smoke path with its embedded dependencies. Keep the recipe book closed. Use a fresh output folder.

- The opening inputs hold W on the Time Clock, follow its next arrow to Dispatch and click the tabs on Creative page 2. Compare the seven department slot lists to the registered items, allowing the copper conditions and numbered records.
- In the report, check both `PONDER SCAN` and `PONDER MOTION SCAN`. The first checks native routes. The second replays movement one tick at a time. Inspect the raw trajectories for physical contact, heading and a zero stride after each stop. A wheel-supported jar rides above its bare collision box.
- The rest uses `ponderstage ITEM SCENE STEP OFFSET` to seek from a zero-based step, then `pondergrab SCENE` to verify the active chapter and capture a frame. This gives one image per item and tour for visual review. Keep this separate from held-W coverage.
- For every caption, run `python tools/playtest/ponder_all.py path/to/new-scenario.txt` after regenerating the guide. Run that scenario with the same client settings. Match each `pondergrab SCENE NUMBER` to a unique `qc_SCENE_NUMBER.png` and check the end marker. These are sampled stills. Use the moving sequences to check foot contact and timing.
- Hover over the chapter count to check the active page, titles and bound navigation keys. The walkthrough follows the first Related icon from Dispatch into Staff Lanyard. Check both the screen and the matching `PONDER OPEN` line.
- Review the six pig strips and Spider Walker at normal speed and frame by frame. Watch the snout at both barrels, the load on the back, the whistle icon during Follow, and the feet through the wall transition. The recorder runs concurrently with the script, so keep the waits following each `frames` command.

### Recipe navigation regression

Run [ponder-recipe.txt](ponder-recipe.txt) with the same 1280 × 720 client settings. The script stages the chair at the white wool instruction and uses actual mouse clicks for the round trip. Check these frames together.

- `chair_closed` should show the small crafting grid. In `recipe_narrow`, only the interactive grid should remain. The Servo hint and the white wool caption must have space between them. Check the department button above the grid too.
- `linked_servo` should say “Build three Servos.” In `back_tooltip`, the pointer should be on the chair icon at bottom left. Check that `back_actual` returns to “Build your first chair.” Esc closes the entire Ponder screen.
- For a wide comparison, use GUI scale 2, stage the same chair step, click Recipe at (35, 64) and hover the Servo at (92, 124). Close Recipe and confirm the animated grid returns. Repeat with the gantry in the Hydraulic Legs lesson to check the machine inset.

### Final review order

1. **Lesson authors** split the nine departments across the workshop, clinic and jar team, the network, staff and lab team, and the garage, drive and equipment team. Check both languages against live recipes, ingredient quantities, default key bindings, resource costs, successful actions and recovery after failure. Follow the arrows from steel to surgery and back to a body, then follow the alternate items without opening a book.
2. **Rendering and gameplay reviewers** check the same actions from outside the lesson. Run `python -B tools/check_model_faces.py`, compare rest and moving joints in the game, and inspect world-space glass and lighting from multiple angles. Check that the player's distance from world spawn does not change a Ponder prop. Compare predicted chair placement with Use on a clear floor and on a vanilla control. Run the packaged server GameTests and the full caption sweep separately.
3. **One independent judge** gets the resulting build, logs and captured screens. Try a recipe ingredient link, a second-page shortcut, a long route and a compact department page. Inspect whether each lesson actually shows the outcome it describes. Return defects with the subject, step, camera and evidence file. A successful timeline seek says nothing about the pixels it produced.
4. **The lead** checks each finding against the implementation, reruns affected cases, and records the artifact hash, supported configurations, outstanding risks and exact coverage. Keep original failure shots alongside the corrected ones. Distinguish direct timeline seeks, live input, scripted setup and survival play.
