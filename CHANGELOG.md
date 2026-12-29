# Changelog

What changed for players in each release of Head in a Jar, newest first.

## 0.8.6 · Paid Training

**[Download 0.8.6](https://github.com/CoolFreeze23/head-in-a-jar/releases/tag/v0.8.6)** · [Ready-to-play profile](https://github.com/CoolFreeze23/head-in-a-jar/releases/download/v0.8.6/head-in-a-jar-0.8.6.mrpack) · [Mod JAR](https://github.com/CoolFreeze23/head-in-a-jar/releases/download/v0.8.6/head-in-a-jar-0.8.6.jar) · [Optional Foundry textures](https://github.com/CoolFreeze23/head-in-a-jar/releases/download/v0.8.6/Head-in-a-Jar-Foundry-0.8.6.zip)

*All employees are entitled to a demonstration before signing. Watching the demonstration does not constitute consent. The button still does.*

**Since [0.8.5 · Orientation Day](https://github.com/CoolFreeze23/head-in-a-jar/releases/tag/v0.8.5)** · Minecraft Java 1.21.1 · English and Brazilian Portuguese

Hover over any of the mod’s **190 items** in your inventory and hold <kbd>W</kbd> to see how it works. Follow a part back to its recipe, try on a jar before surgery, or ask a miniature pig to demonstrate the terms of its employment. The handbook is optional.

[First steps](#first-steps) · [Jar fitting](#try-on-a-jar) · [Field Offices](#field-office-training) · [Mecha](#from-the-gantry-to-the-cockpit) · [Fixes](#workshop-and-camera-fixes) · [Updating](#updating-an-existing-world)

### Back in the workshop

The Separation Chair has a little panel that tells you what to put in next. The Saline Mixer shows what’s in the tank and where the bottle goes. The Injection Rig blinks at you. Maintenance says it’s supposed to do that.

| Separation Chair | Saline Mixer |
| --- | --- |
| ![The powered chair asks for a Life Support Jar in the first slot.](docs/images/paid-training/chair.png) | ![A batch of saline in the mixer with a bottle prompt below the gauges.](docs/images/paid-training/saline-mixer.png) |

If you tried [the release candidate](https://github.com/CoolFreeze23/head-in-a-jar/releases/tag/v0.8.6-rc.1), here’s what changed for the full release.

- **Twelve machine screens** have new panels and moving parts. Watch the printer nozzle travel, follow a batch through the mixer or check blade wear before sitting down.
- **The Workshop sound mix** updates 579 sound events. Listen for the chair latch, the cut and the splash. The Gantry welds and the Hopper’s landings have their own weight. DOLORES kept her voice in English and Brazilian Portuguese. [Sound credits](src/main/resources/META-INF/WORKSHOP-SOUNDS.txt)
- **All 190 item lessons and eight tours** got a second look in both languages. Longer translations stay on screen longer. The pig stops short of the clock, the cow walks on the treadmill and the jar climbs onto the dock. A new set of shortcuts ties parts back to the machines that use them.
- **The Gantry tour keeps going after assembly.** See where the pilot goes and how to climb back out. The Personnel department would like you to practice both.

### Ponder comes with the mod

Hover over a **Separation Chair** in your inventory and hold the key shown in its tooltip. Open **Recipe** and click the highlighted **Servo**. When you’ve seen how to build it, click the chair icon at bottom left to return.

![The player holds W on the Separation Chair, opens Recipe, follows a Servo to its own lesson and returns to the chair.](docs/images/paid-training/ponder.gif)

- **Follow a process.** Each item opens its own lesson. Use the arrows to follow three to six chapters. Hover over the chapter count for the route, or click the timeline to replay a step.
- **Follow a part.** Related items at the top right change with the chapter. Nine departments on the left let you browse by subject. The longer lists now fit on smaller screens.
- **Check the recipe.** Click **Recipe** when available to see how to craft the item that started the lesson. The drawer replaces the demonstration grid and shows your world’s shaped or shapeless recipe, including data pack changes. Press <kbd>Esc</kbd> to close Ponder.

<details>
<summary><strong>All eight guided demonstrations and where to find them</strong></summary>

Start on the item in the left column and follow the chapter arrows.

| Hover over | Learn how to |
| --- | --- |
| Separation Chair | Connect a Galvanic Pile and leave room for the tray, seat and hood. |
| Relay Goggles Mk I | Load the four chair slots, sign Form 27-B and find your head afterward. |
| Head Satchel | Pick up your jar and dock it in a powered Life Support Cradle. |
| Manipulator Arm | Fit Wheels and an arm, charge the jar, drive to a chest and open it. |
| Staff Lanyard | Hire a pig, mark two barrels and watch it deliver a stack. |
| Clipboard | Print and post Job Cards for Sorting, Farming, Survey and Security. Contract Sorting uses a copper golem from Vanilla Backport. |
| Syringe | Take a cow sample through the Centrifuge, Sequencer, Splicer and Injection Rig. Enjoy your new ability to eat grass. |
| Assembly Gantry | Supply power, fit a Hopper Frame and Hydraulic Legs, then assemble, board and leave the Hopper. |

The pig now turns, walks and stops at each barrel. The Spider Walker changes surfaces, the Mixer shows its power source and the Tesla Nodes show the transfer arc. Captions have room to fade between steps.

</details>

### First steps

1. Mix **one iron ingot, one bone meal and one coal or charcoal** in your inventory to make **Surgical Steel Blend**. Hover over either edition of the handbook to see the recipe. In Survival, the same hint appears on iron ingots until you unlock the chair recipe.
2. Smelt the blend. Take the steel out of the furnace, open a crafting table, show **all recipes** and search **27-B**. One search now finds the chair and all six parts. You’ll need two Servos for the chair and a third for the Collar Cam.
3. Open Minecraft’s Advancements screen with <kbd>L</kbd> by default and select **Orientation Day**. **Shift-click a goal to bookmark it.** Reopen the tab to center it, or Shift-click it again to clear the bookmark.

![The Steel Yourself advancement explains the 27-B search. A separate hint below the window shows how to bookmark it.](docs/images/paid-training/bookmark.png)

**One vanilla tab, six paths.** Orientation Day sits alongside Minecraft’s own tabs. Empty rows collapse and careers appear as you explore. You can start a career before surgery. Each player gets one bookmark per world or server on this device.

<details>
<summary><strong>Advancement credit, quieter reminders and Creative inventory</strong></summary>

- The handbook still arrives when you join. DOLORES has retired the welcome memo. Advice expires once you’ve solved the problem. A missing-book reminder can appear on respawn after starting orientation, before your first steel. Renamed and older handbooks count.
- Hold <kbd>Shift</kbd> where offered for fuel values, range, power and redstone details. After surgery, hover over **Open Positions** in the overtime memo for unfinished jobs.
- **Open Positions** branches when you hire staff, collect a sample or read DNA by hand, assemble or board a mech, or put a Jarred Head to work. Steel Yourself and Stay Hydrated keep their personal toasts without announcing them to the whole server. Several department pop-ups have been retired.
- Placing or opening a shared Gantry teaches its recipes. Assembling or boarding a mech earns the career credit. **Lab Intake** requires a sample you collected. **Fine Print** requires manual base calls. Auto still advances research.
- **Office Supplies** accepts a Lens and seal in either order. Slimeballs, honeycomb, a Life Support Jar and a Suture Kit all count as seals. **Life in a Jar** unlocks with **Head Start** without a second toast.
- Short actions now count immediately, including boarding a mech or Utility Shell, fitting a module or Manipulator Arm, picking up or undocking your head, stationing a Jarred Head and reattaching.
- **Paid Training** brings the base count to **94 advancements**. Vanilla Backport adds 24 and Brazil Legends adds one when the Headless Mule is available, for up to **119**.
- Creative’s main catalogue starts with five hotbar-sized rows for surgery, jar care, staffing, research and mecha. The first includes fuel. Use the page arrow above the inventory to find **Workshop**, **Jars & Modules**, **Relays & Optics**, **Personnel**, **Genetics**, **Mecha Garage** and **Mecha Gear**. Search lists each item once. Personnel includes the twelve records and shows copper rewards when eligible.

</details>

### Try on a jar

With your head still attached, hold an empty **Life Support Jar** and sneak while using a crafting table with air above it. Keep the jar selected and walk around the table. You get six seconds to see the fit, including any previous downsizing. Only you see the preview.

![The player tries on a Life Support Jar at a crafting table and walks around it. The preview disappears and the player keeps the jar.](docs/images/paid-training/jar-fitting.gif)

*The fitting is free. The operation has a separate billing department.*

The **chair placement preview** marks where the tray slides out. Facing the seat, keep the space on **your right** clear. Red crosses identify obstructions in the eight working spaces. A green tick confirms contact with the Pile’s base, even when the Pile is empty.

| The tray is blocked | The Pile is connected |
| --- | --- |
| ![A red cross marks the block in the tray’s path.](docs/images/paid-training/tray-blocked.png) | ![A tick next to the bolt marks a connected Pile. The cyan arrow points to open space on the right.](docs/images/paid-training/pile-contact.png) |

<details>
<summary><strong>Chair instructions, consent and refunds</strong></summary>

- The preview respects ordinary clicks on chests, crafting tables, doors and switches. You can place a chair in a cramped room and clear the space before operating it.
- The first time you fuel a Pile by hand, DOLORES can say “Thank you” and show written connection instructions. The console identifies blockages by direction and height, distinguishes charging from waiting for power, counts missing saline and tells you when to sit. Hover over an empty slot for help.
- Hover over **Hold to sign** to check when supplies are spent, the energy cost, cancellation window, fee, Suture Kit status and blade risk. Hold for two seconds to sign. Release early or move off the button and there’s no charge.
- A worn blade can’t botch your first separation, even in a shared chair. The blade still wears down. Later visits show your risk when it’s above zero. A fresh blade leaves your spare in your hand.
- The chair checks clearance before payment and again before handing over the jar. If a blockage stops surgery, it restores the parts, saline and pre-payment charge without a cancellation fee. Voluntarily cancelling in the first five seconds still costs a quarter of the energy, **10,000 FE** by default.
- Saline top-ups now save correctly. Shift-clicking respects the slot lock during surgery. The lesson reminds you to pack a Head Satchel if you plan to carry your jar.

</details>

### Field Office training

Look for **Try the model** at the back counter of a newly generated Field Office. Use the model for a clue, then show it the matching item. You keep the item and earn **Paid Training**. Payroll has approved one imaginary raise.

![A player shows a Staff Lanyard to the tiny Time Clock in a Field Office break room. A miniature pig walks across the counter with a barrel.](docs/images/paid-training/field-office.gif)

| Counter | Show the model | Watch for |
| --- | --- | --- |
| Clinic | Pile fuel such as rotten flesh | The chair powers up. |
| Canteen | Staff Lanyard | A pig hauls a barrel. A real hire earns one carrot at dawn. |
| Research | Syringe | A sample separates into DNA and plasma. |
| Garage | Servo or mecha frame | A Hopper assembles and jumps. |
| Containment | Life Support Jar | A jar takes control of a pig. |

Each counter is repeatable. Its outline turns with the display so you can click it from either side. Breaking the model returns one Neuro-Copper Wire. Branch signs, paperwork and phone prompts now point you toward the service button and recordings.

### From the Gantry to the cockpit

Ponder shows where the parts go. The **Assembly Gantry** itself now tells you what’s missing, which legs fit, whether the load is too heavy and what’s blocking the pad.

![The Ponder lesson shows the frame and leg slots. The view switches to gameplay and the player’s jar walks away in the finished Hopper.](docs/images/paid-training/hopper.gif)

**Ready to board?** After surgery, you’re still controlling your body. With a Head Satchel in your inventory, right-click your jar empty-handed. Carry it to the empty Hopper and right-click the mech itself. Your body stays behind. Hold <kbd>Shift</kbd> + <kbd>J</kbd> for one second to climb out as a jar.

![The player’s head is visible inside the Hopper’s cockpit above the Gantry, with the Separation Chair beside it.](docs/images/paid-training/inside-hopper.png)

![The Hopper cockpit opens for its pilot. The next Ponder step shows which two keys to hold to get out.](docs/images/paid-training/boarding.gif)

*Your company vehicle seats one employee from the neck up.*

### Workshop and camera fixes

- **Sneaking in a headless body** lowers the Collar Cam by 0.35 blocks. Body clearance stays the same and your carried jar stays in frame. A Periscope Stalk updates the view immediately.
- **Machine prompts** explain inputs, power, blocked outputs and next steps in the Saline Mixer, Centrifuge, Downsizing Tank, Injection Rig and Cerebral Array.
- **Glass, fittings and moving parts** have cleaner joins. The stopped Signal Jammer keeps its rotor. The chair, machines, mecha, modules, shells and parachutes received seam adjustments to reduce flicker.

<details>
<summary><strong>Research, payroll, controls and artwork</strong></summary>

- The DNA Sequencer clears unfinished calls when the specimen or strand changes. It respects an inventory key rebound to a DNA letter. Auto shows **Reading** only while progressing. Gene Splicer selections, stability and mutation labels fit their panels.
- Once you’ve read DNA by hand and either assembled or boarded a mech, hover over an empty Torso slot for the Bio-Integration Port hint. The port trades 20% of battery capacity for one extra serum slot. The Gantry also checks saved serums.
- Time Clock stack changes now save. Shift-clicking and double-click collection respect inactive racks and hidden wage drawers.
- Changing forms clears stale wheel and tipped-jar poses. Reinstalled Wheels wait for you to engage drive. Leaving a world clears captured swap frames, charge indicators, link warnings and held pilot controls.
- The link display leaves room for translated labels, carried-head status and missed-input warnings. The warning border stays steady in photosensitive mode.
- Resting machines draw a face at a block seam only once. The jar mouth stays open when a host lifts the lid. Other fixes cover the chair’s scanner, treadmill needle, Turret Pedestal turntable, mecha lights and module mounts.
- **18 built-in texture changes** bring ivory enamel, darker steel, copper fittings and clearer glass to the workshop. Stealth Field has its own inventory icon. The separate **Foundry** resource pack changes **632 of 732** mod textures compared with the 0.8.6 JAR. It preserves the other 100 textures and all 17 animation files. It keeps vanilla textures intact and leaves the tagged Ghast Tear visible. To use it, put the Foundry ZIP in `resourcepacks` and enable it under **Options → Resource Packs**.
- Both handbook languages now cover all eight demonstrations and the route back from an ingredient. The Propeller guide lists the correct three iron ingots.

</details>

### Updating an existing world

The [profile](https://github.com/CoolFreeze23/head-in-a-jar/releases/download/v0.8.6/head-in-a-jar-0.8.6.mrpack) uses NeoForge 21.1.262 and GeckoLib 4.9.3. Import it in a compatible launcher, or add the JAR to an existing profile.

- Use **Minecraft Java 1.21.1**, **Java 21**, **NeoForge 21.1.206 or newer** for 1.21.1 and **GeckoLib 4.9.3 or later in the 4.x series**. The previous NeoForge minimum was 21.1.200.
- The mod includes **Ponder 1.0.82** and **Flywheel 1.0.6**. No separate Create, Ponder or Flywheel install is required. JEI and Patchouli remain optional.
- Back up your world and update the server and clients together. Existing advancement progress and learned recipes carry over. Recipe costs and power rates are unchanged.
- Explore new terrain with structures enabled to find the training counters. Existing Field Offices keep their original layouts.

<details>
<summary><strong>What we tested</strong></summary>

The 0.8.6 build passed all 1,615 required GameTests on NeoForge 21.1.262 without Create. The in-game Ponder scan resolved 190 items to 667 chapter entries across 198 timelines. We checked all 913 captions for overlapping text boxes, replayed 51 movement scenes and followed the chair recipe to the Servo and back.

The release candidate’s earlier art checks covered 13,121 block states, 826 animation clips and both texture sets. Some moving surfaces still meet briefly during a Bulwark lift and on both Redundancy Packages. We haven’t confirmed visible flicker there. Foundry was checked offline. The gameplay clips use prepared scenes and supplies.

</details>

## 0.8.5 · Orientation Day

*The branches are closed. Please direct all enquiries to the button by the window.*

- **Start with one ingot.** Mix an iron ingot, bone meal and coal or charcoal. Smelt the blend and take the steel. At a crafting table, show all recipes and search **27-B**. Clear the search between parts. The new advancement tabs guide you from the chair to your first module, a payroll and a laboratory. The handbook is optional.
- **Visit a closed branch.** Look for an amber jar sign in new Overworld terrain or ask a master cartographer for a map. A Field Office has four amethyst shards. A Returns Kiosk has two slimeballs. Check the barrel, brush the gravel and press the button to hear DORIS. File twelve Personnel Records for the Receivers’ Copy.
- **Get the paperwork right.** The chair checks your supplies and shows the optional Suture Kit. Read the terms, then hold Sign for two seconds. Let go early and the terms return. If you lose the handbook before making steel, DOLORES can remind you how to replace it.
- **Bring the right bottle.** The recipe book selects water bottles for Cranial Saline and leaves other potions alone. The Galvanic Pile tells you to split the stack before it takes everything that fits. The DNA Sequencer keeps its instructions inside the panel.
- **Take your head to work.** The Head Satchel shows your placement controls. A carried swap looks for a clear landing beside the body. Full-size and reduced jars have revised fittings, including the creeper’s collar and the enderman’s harness.
- **Updating from 0.8.4?** Back up the world and update both the server and all clients. Explore new chunks with structures enabled to find branches. Existing discoveries stay unlocked. You can still complete the operation in a world without structures.

This stable release includes all four Closed Branches previews below. See the [first-week guide](docs/handbook/en/first-week.md) or [manual em português](docs/handbook/pt-BR/first-week.md).

## 0.8.4-branches.4 · Return Policy

- **Office Supplies** and **Return Policy** join Orientation Day. Collect optics and a seal in either order, then pack a Suture Kit before the operation. Form 27-B tells you whether you have one. Signing still works without it.
- **Master cartographers** can offer a map to a nearby closed branch for eight emeralds and a compass. Follow the cyan banner. Existing trade offers stay as they were.
- **New Field Offices** have a crafting desk and a furnace. The office barrel has charcoal for the supplied steel blend and four amethyst shards for lenses. A Returns Kiosk stocks two slimeballs. Previously opened barrels stay empty.
- **More ways to prepare.** Use charcoal in steel blend, honeycomb instead of slime for jars and kits, or seagrass instead of kelp for hand-mixed saline. The Galvanic Pile can be built around any of its usual fuels. Fourteen raw fish supply enough energy for one operation on default settings.
- **Stranded at your own corpse?** Use it to check for a kit. If you have none, close the inventory, empty both hands and sneak-use your corpse within 15 seconds. You sacrifice the jar to reattach. You keep your modules. A kit always takes priority and saves the jar.
- **Safer deliveries.** The Courier avoids hazardous landing spots. A refused airship seat leaves the body at pickup.
- **Personnel Records** turn up within 20 trail-ruin brushings or 10 sniffer digs while the file is incomplete. Brush up the old branch standard to halve both limits. File all twelve for a signed, readable **Receivers’ Copy**. To replace it, press a branch button with an empty main hand and a plain book in the other.
- **93 base advancements**, 24 more with Vanilla Backport and one more when the Headless Mule is registered. A missing creature no longer leaves an impossible goal. Updated English and Brazilian Portuguese hints cover job assignments, research, hosts, machines and recovery.

## 0.8.4-branches.3 · Fieldwork

- **Open Advancements** with L by default. Start with Orientation Day and hover over the icons. Carry-On Allowance tracks the jar, Mk I goggles and Collar Cam across separate pickups. You also need four saline bottles for the chair.
- Five more tabs open as you play. Try a Staff Lanyard, Syringe or Surgical Saw, open an Assembly Gantry, or finish your first operation. The jar tips follow your key bindings.
- In the base profile, first steel introduces 17 recipes. Collect tools and parts to see their upgrades. Existing discoveries stay unlocked. Guests can learn from a shared Gantry, even with limited crafting.
- Branch barrels now carry a few different supplies. Press the service button twice at a Field Office and once at a Returns Kiosk to file up to three missing Personnel Records. Each visitor has a separate inbox. The remaining records are in trail ruins.
- A comparator reads Galvanic Pile fuel or Life Support Cradle status. For *Travel Expenses*, leave your head docked, mine ore at least 32 blocks away horizontally and bring a drop back while linked.
- The Jar menu and `/headoffice courier quote` show your fee and estimated arrival. A powered relay route can save 15 seconds. Recovering a corpse, crossing dimensions and a shortfall on corpse delivery take longer. Empty jars can still call for help.
- Returning employers can earn *Clocking In* on their worker’s next punch. A Pile retains partial fuel output and a Cradle checks its occupant before using supplies.
- **Multiplayer** uses protocol 8 for the new Courier estimates. Update every client and the server together.

## 0.8.4-branches.2 · First shift

- DOLORES now gives you a shortcut when you find your first steel. Search for **27-B** in the crafting table’s recipe book to find the Separation Chair. Its tooltip separates the equipment you must load from optional supplies. The vanilla recipe book groups the three ways to make a Life Support Jar.
- Lunk, Rover and Spider Walker chassis unlock when you separate. Existing Gantry owners keep their recipes.
- Plugged In now counts even a small top-up at a Dock or Cradle. If your Manipulator Arm is out of power, DOLORES tells you to recharge it.
- Two chairs side by side now recognize their own patients. A sniffer hatching while its owner is offline leaves credit for their next login.
- Branches have clearer approaches, open service windows and shelter for the suspicious gravel. Existing buildings keep their original layout.

## 0.8.4-branches.1 · Closed Branches

- For multiplayer, update every client and the server together. Version 7 of the network protocol prevents older clients from misreading the new chair power display.
- Look for a jar sign above a shuttered Field Office or Returns Kiosk. Check the barrel, read the paperwork and put the brush to work. Both buildings appear in newly generated Overworld terrain with structures enabled. Finding one is optional.
- Earn *Closed for Business* and *Change of Address*. Unearthing an Old Branch Standard doubles your odds of recovering DORIS’s Personnel Records at trail ruins. The company will remember you even if you give the banner away.
- Read twelve different Personnel Records in any order for a closing slip from the receivers. Sneak and use any filed record to read it again. The original staff register, the third shelf and the overdue return are all accounted for. The paperwork is available without Patchouli.
- The Directory counter now matches the 77 sampled species needed for Complete Census. Rare trail fossils favor a missing file. Sample all three redacted species for a final memo.
- Chimeric Harmony adds 10 stability for mutation checks on later injections into the same recipient. A few more Board votes now get a reply from management.
- DOLORES now tells new employees how to make their first steel. Chair tooltips cover clearance, power and supplies. Form 27-B spells out how to sign, when to cancel and what it costs.
- Once your head is safe, DOLORES offers a few unfinished jobs. A Board that votes for a longer lunch saves 1 mB of Nutrient Broth per second for a minute. All requests for a longer minute were denied.
- Chairs can charge to the configured operation cost even above 50,000 FE. The display tracks the exact cost, and cancellation refunds respect the amount originally paid.

- Open the vanilla recipe book for the steel blend. Pick up a Surgical Steel Ingot to learn the chair, its parts and the Manipulator Arm. Separate for the rest of the jar equipment. Place a Gantry to see mecha recipes. Returning employees get credit for earlier milestones.
- The Galvanic Pile rewards fuel it actually accepts. Place the chair against its lower half for power and advancement credit.
- Personal Body Printer jobs wait for their owner. If the world refuses to place a head, it stays with its current holder. DOLORES explains a first practice swap. The jar menu shows the Courier fee and wait before booking.
- Frame upgrades keep saved serums. The Gantry asks for enough Gene Ports before accepting a loaded frame. Reseating a worker preserves the payroll record. Accounting remembers.
- Headless chickens can recover from a stalled route. Kite equipment states where it fits. The host HUD uses a shorter label for locked abilities.
- The Downsizing Tank samples light separately for its cap and base. Copper workers have room for their names. The Bulwark extends supports under a load. Signal Booster and Wheelhouse loops run smoothly, and the picket signs and treadmill use corrected texture coordinates.
- Updated the English and Brazilian Portuguese guides, illustrated handbook and written edition.

## 0.8.4 · The Copper Workforce (2026-12-06)

The company has taken on the copper golem. Nobody asked the copper golem.

**With Vanilla Backport**, hire a copper golem you built to sort mail from its own copper chest for one copper nugget a day. Honeycomb prevents rust. That’s the entire benefits package. A fully green golem can retire as a statue that keeps its file and asks about its pension.

Look for the lanyard, the Hard Hat with an antenna hole and the tired eyes. The union has noticed the golems that work for nothing. The wellness programme runs on lightning, and a statue beside the Time Clock sets the mood for the week.

**With Head in a Jar alone**, you get the Uniform Allowance and three new Safety Placard notices.

The same budget meeting approved three more changes for everyone. Each host gets a fitting made for its body. The Downsizing Tank shrinks a jarred head, yours included, to 60% of its original size. Heads appear at their actual size, with Overflow Bells for larger heads and roomier machines to employ them. The company pays for none of the bells.

<img src="docs/images/hero.gif" width="560" alt="Golden hour, the sun low over a Mailroom: hired copper golems in lanyards and yellow Hard Hats, from copper to green, carry the post between their copper desks and a row of chests, the lids opening as they lean in; a green golem statue sits by the Time Clock on the right">

#### New: the Mailroom and the golem at work

- **The Home Desk.** Hire a copper golem with the Staff Lanyard and the copper chest it was built over becomes its
  desk: "Tink." (HR translates: "My desk is the copper chest at...") Hire your first for **Automation Is Coming**.

  <img src="docs/images/copper-home-desk.gif" width="480" alt="A copper block with a carved pumpkin on it becomes a copper golem standing on a copper chest; hired with the Staff Lanyard, it wears the lanyard and its name, Bessie, and &quot;Tink.&quot; (HR translates: &quot;My desk is the copper chest at 4, -60, 4.&quot;) floats over it">

- **Contract Sorting.** A sixth Job Card, for copper golems only, which sorts the way vanilla's golem does: from its
  desk and any copper chests you mark as Pick-Ups, to the chest that already holds the same item, else an empty one.
  It carries the real item in both hands, leans into every chest and the lid opens. When there is nowhere to put
  something, it holds it up to its face, shakes its head and puts it back.

  <img src="docs/images/copper-contract-sorting.gif" width="480" alt="A hired copper golem in its lanyard and Hard Hat leans into its copper desk, carries a block in both hands to the chest beside it, leans in, and the lid opens and shuts">
  <img src="docs/images/copper-shrug.gif" width="480" alt="A hired copper golem takes a gold ingot out of its copper desk, finds no chest for it and puts it back: &quot;Tonk.&quot; (HR translates: &quot;There is no chest for this. There should be one.&quot;)">

- **The Inbox.** **Sneak** + **Use** the Clipboard on a copper chest you marked as a Drop-Off and it becomes the site's
  in-tray: "All deliveries to the in-tray. The in-tray is copper." A hauler whose Drop-Off is full leaves its load
  there.

  <img src="docs/images/copper-inbox.gif" width="480" alt="Ernest, a villager on staff, carries a load to a full chest, turns away to the copper chest beside it, and &quot;Drop-off full. Left it in the in-tray.&quot; floats over him">

- **Ring a golem.** **Use** an empty hand on a copper golem on staff and it answers by its age: "Tink.", "Tonk.",
  "Tunk." or "Clonk.", a step lower each stage.

  <img src="docs/images/copper-rung.gif" width="560" alt="Four copper golems on staff in a row, from shiny copper to green, each answering in turn a step lower: the first line runs off the left edge, then &quot;Tonk.&quot; (HR translates: &quot;Is this the same as that? It is not. I will keep looking.&quot;), &quot;Tunk.&quot; (HR translates: &quot;I have seen this before.&quot;) and &quot;Clonk.&quot; (HR translates: &quot;I was here before the chests.&quot;), cut at the right edge">

- **The Poppy Commendation.** An iron golem on staff now gives its poppy to a copper golem on staff, who wears it on
  its antenna: +5 morale a dawn. "Please do not shear Gary." Shears withdraw it.

#### New: pay and the union

- **Company Scrip.** Paper and a copper nugget make four Noggin & Sons Scrip. A worker whose wage is missing from the
  Pay Drawer at dawn takes one Scrip instead: it counts as paid, and costs 3 morale. Three dawns running, it asks
  where the company store is. There is no company store. A copper golem paid in Scrip has not noticed.

  <img src="docs/images/copper-scrip.gif" width="480" alt="Dawn by the Time Clock: a cow and copper golems on staff, no wage in the Pay Drawer; &quot;Paid in Scrip.&quot; floats over the cow and &quot;Paid in Scrip. It is paid in copper either way. It has not noticed.&quot; over a copper golem, the lines stacked clear of each other">

- **The Headcount Question.** A wild copper golem sorting chests on your site for nothing is not staff, but the site
  counts it. The Time Clock's Roster lists "Automation: 3 copper golems (unpaid, not on file)", and at dawn staff
  within 8 blocks of one lose 2 morale a golem (4 at most). Every seven days DOLORES posts a Time and Motion Study
  from the real counts, and a worker let go while a golem works its Drop-Off leaves for "position automated".

  <img src="docs/images/automation_roster.gif" width="480" alt="A wild copper golem with no lanyard carries cobblestone from its copper chest into a chest past a cow on staff in its lanyard; then the Time Clock&#x27;s Roster: the staff, &quot;Automation: one copper golem (unpaid, not on file)&quot;, and a Retired section, &quot;Janet, Intern · pension OWED&quot;">

- **The Scab.** During a strike, a wild copper golem that wanders near the picket line is a scab. It ducks its head
  and hurries, the strikers turn to glare at it, angry puffs rise over each one it passes, and the chant becomes each
  striker's own noise, "Moo. Moo." from a cow and "Tink. Tink." from a golem (HR translates: "Scab! Scab!"). The Union
  Rep adds: "And the golem joins the union or the golem goes."

  <img src="docs/images/scab_glare.gif" width="480" alt="Cows and copper golems on strike stand in a picket line holding their signs (WE ARE NOT LUNCH, MOO); a copper golem carrying cobblestone walks past in front of them from left to right, the big cow&#x27;s head turning after it, and &quot;Tink. Tink. (HR translates: &quot;Scab! Scab!&quot;)&quot; floats up over a striking golem">

- **Closed Shop.** Settle it by taking the golem off site, or by hiring it: the Lanyard works on a copper golem even
  through a picket line, and the new member walks into the ring with a little sign of its own, FAIR WAX. Golems on
  strike chant "Tink! Tink!" (HR translates: "Wax! Wax!") under RUST-PROOFING NOW and ONE NUGGET IS NOT A WAGE.
  Settle with a golem in the union for **Closed Shop**: "The golem is now a union member. Its first demand is wax."

  <img src="docs/images/fair_wax.gif" width="480" alt="The scab, now hired and in its lanyard, walks from beside the camera into the picket line as the striking golems chant &quot;Tink! Tink! (HR translates: &quot;Wax! Wax!&quot;)&quot;; then, close, it stands by a cow holding MOO with a little sign of its own: FAIR WAX">

#### New: retirement, the pension and the Mascot

- **Rust-Proofing.** Honeycomb on a copper golem on staff waxes it and enrols it in the company's benefits package: +10
  morale, once, and **Benefits Package**. An axe takes the wax off again (-10), and an axe on an unwaxed golem scrapes
  a stage off it, a spa day nobody asked for (-5).

  <img src="docs/images/copper-rust-proofing.gif" width="480" alt="Honeycomb on Bessie, a green copper golem on staff: orange wax sparkles rise round it, &quot;Bessie is enrolled in Rust-Proofing. +10 morale. It will never retire.&quot; comes up with the advancement Benefits Package, and the panel over it now lists &quot;Benefits: rust-proofing&quot;">

- **Retirement.** A copper golem on staff that is not waxed and goes fully green turns into a statue, as vanilla's do,
  but on staff that is retirement, not a death. Its file goes onto the statue and stays with it when you mine it and
  set it down somewhere else. HR leaves a Long Service Certificate, and the Time Clock's Roster gets a Retired
  section. The statue keeps its lanyard in its employer's colour, its card with a red retirement ribbon across it, and a
  Team Lead keeps the tie. Its eyes are closed.

  <img src="docs/images/copper-retirement.gif" width="480" alt="A green copper golem on staff freezes into a statue where it stands, green sparkles rise and its Long Service Certificate pops out">
  <img src="docs/images/copper_retiree.png" width="600" alt="Four retired copper golem statues side by side, from copper to green, standing, sitting, running and in a star, each with its lanyard and a white card with a red ribbon across it">

- **The Pension.** Every dawn each retiree's statue on its employer's site takes one copper nugget from the Pay
  Drawer. If there isn't one, "What about my pension?" floats over it, and pensions unpaid two dawns running count as
  unpaid staff when your workforce considers a strike.

  <img src="docs/images/copper-pension.gif" width="480" alt="Dawn: &quot;What about my pension? (a copper nugget, in the Pay Drawer)&quot; floats over a retired copper golem statue">

- **Recall.** Scrape a retiree's statue back to bare copper with an axe and wake it with one more: the same golem steps
  out with its file and grade, on 30 morale, and goes back to its clock.

  <img src="docs/images/copper-recall.gif" width="460" alt="An axe on a green statue: three scrapes take it back to copper, the fourth and the golem steps out with its lanyard and walks back to work past the camera">

- **The Mascot.** A copper golem statue within 4 blocks of a Time Clock sets the site's week at dawn by its pose:
  running is Crunch Week (a tenth faster, -2 morale a dawn), sitting is Wellness Week (+2, a tenth slower), the star is
  a Celebration (no strike may start, and every wage costs one more item). It dresses for the week: a sweatband, a
  towel, or a party hat with bunting to the clock, which hangs the week's card on its side. **Sneak** + **Use** the
  Clipboard on it to name an Employee of the Month: +5 for them, -1 for everyone else ("Bessie again.").

  <img src="docs/images/copper_week_dressing.gif" width="480" alt="A copper golem statue with a raised arm, a line of bunting from its hand to a Time Clock swaying, among the site&#x27;s statues and clocks">

#### New: the Wellness Programme

- **The Wellness Point.** Mark a lightning rod on your site with the Clipboard (up to four a site). In a thunderstorm,
  copper golems on staff that have started to go green stop work, walk to the rod and stand round it, arms out, very
  still. When the bolt comes, each one it strikes flashes white and a stage of green comes off it in sparks and smoke:
  "Wellness session complete: Gary is one stage younger." A golem with a Grievance sits it out ("I am not standing in
  the rain for this company."). One that the bolt kills left the company for "Incident 0031: wellness". Advancement
  **Act of God**.

  <img src="docs/images/wellness_bolt.gif" width="480" alt="Dusk and rain: four weathered blue-green copper golems on staff stand round a lightning rod with their arms out; the bolt strikes, they burn for a moment and come out a stage less green, and &quot;Wellness session complete: Maureen is one stage younger.&quot; and Colin&#x27;s line float over them">

#### New: heads at work

- **The Records Clerk.** A copper golem's head, fed, does the filing: every 30 seconds it takes up to 16 of something
  from a copper chest touching its plinth and puts it in a container beside it that already holds that item, or an
  empty one. The item flies across on a little arc with a pneumatic thup, and the head turns to watch it go. Ring it
  with a stack in hand and it counts that item in everything it touches: "Logged: 41 Paper."

  <img src="docs/images/clerk_files.gif" width="400" alt="A Records Clerk, a copper golem&#x27;s head in its jar on a plinth between a chest and a copper chest: a block of cobblestone arcs over from the copper chest and lands on the chest with a puff">

- **Copper ages at its desk.** A Records Clerk goes green in its jar, a stage every 21 to 23 days. Honeycomb waxes it;
  an axe scrapes a stage back. Fully green it stops: "Retired in place." It neither files nor counts, and makes 10 FE/t
  at the Cerebral Array.

- **The Archive.** A Jarred Head on a wooden shelf is on leave: no wage, no broth, no morale, nobody's colleague. It
  stands on the shelf as a small jar with its head dozing inside and a manila tag under it that says ON LEAVE when you
  come close. Take it down and it picks up where it left off. Nine on three shelves side by side is **Extended
  Leave**.

  <img src="docs/images/copper_on_leave.png" width="600" alt="Three oak shelves with five small jarred heads standing on them, a manila tag under each">
  <img src="docs/images/shelf_leave.gif" width="480" alt="First person: a player puts a cow&#x27;s head in its jar on an oak shelf, where the jar stands small, and &quot;On leave: Cow. Ring again when it is back at its desk.&quot; comes up; then takes it down again: &quot;Cow is back from leave. It picks up where it left off.&quot;">

- **The Petty Cash Tin.** A fed piglin head guards every copper chest within 8 blocks. Open one without its employer's
  trust and you glow for five seconds and go in the log: "Accounts has two eyes and no body. Both eyes are on you."
  Ring the head to hear who, and when. Hidden advancement **Petty Cash**.

  <img src="docs/images/tin.gif" width="480" alt="A player opens a copper chest beside a fed piglin head in its jar on a plinth; &quot;Accounts has two eyes and no body. Both eyes are on you.&quot; floats over the jar and the player glows with an outline">

#### New: genetics

- **Two copper genes**, from the copper golem with the Oil Tap. **Filing Instinct**: a new kind of item you pick up
  goes to a pocket, not your hotbar. "Cost: you tink when you file. Everyone hears it." **Patina**: +1 armour for each
  day you are not hurt, up to +4, and you go a shade greener each day; any damage starts it again, and lightning heals
  you instead. Patina with Golem Frame is **Heritage Metal**: one more point of armour.

  <img src="docs/images/patina.gif" width="300" alt="The same player with the Patina gene on five days, from none to the fourth level: the skin and shirt a shade greener each time">

#### New: the looks

- **A staff fit for copper.** A hired copper golem wears the lanyard and card and, if it earned them, the Team Lead tie
  or the Union rosette. A golem on strike holds its sign in front of it with both hands, like post.

  <img src="docs/images/golem_row_day_night.png" width="560" alt="Four hired copper golems in a row by day and by night, from green to shiny, in lanyards and Hard Hats, the hat lamps lit at night">

- **The Hard Hat, Antenna Edition.** "Policy 4.1 now covers antennae. Facilities drilled a hole." The antenna goes
  through the crown, and the hat's lamp comes on at night, because the shift does not end at dusk. One thing on the
  antenna at a time: a commended golem keeps its poppy.

  <img src="docs/images/golem_hard_hat.gif" width="480" alt="Close on a hired copper golem in its yellow and black Hard Hat, the antenna up through the crown, as the sky turns orange and dark; at dusk a lamp on the antenna&#x27;s tip lights up yellow">

- **Tired Eyes.** The older the copper, the lower the lids, and the slower the blink. A golem with a Grievance glares,
  and at night every golem's eyes are half-moons.

  <img src="docs/images/golem_blinks.gif" width="280" alt="Close on a hired copper golem in a Hard Hat blinking quickly, then a green one in a Hard Hat with low lids blinking slowly">

- **Side-Eye.** Staff villagers and animals turn their heads to watch a wild golem carry things past. Nobody says
  anything.

  <img src="docs/images/golem_side_eye.gif" width="440" alt="A villager and a cow on staff turn their heads to follow a copper golem walking past them with a load">

#### New: paperwork

- **Three new notices**, no other mod needed. The Safety Placard goes on to "COPPER IS NOT A PENSION PLAN", "DO NOT
  WAX YOUR COLLEAGUES" and "THE IN-TRAY IS COPPER", each with a picture in copper.

  <img src="docs/images/placard_copper_notices.gif" width="300" alt="A Safety Placard turned through its notices, each with its picture: COPPER IS NOT A PENSION PLAN, DO NOT WAX YOUR COLLEAGUES, THE IN-TRAY IS COPPER and others, in English">

- **The Uniform Allowance**, no other mod needed. **Use** a chestplate, leggings or boots on a zombie, skeleton or
  piglin on staff. Chest, legs and feet of one material is In Uniform: +2 morale a dawn and Security a little
  faster. The head keeps its Hard Hat (Policy 4.1). "A netherite uniform. Someone in Accounts is crying."

  <img src="docs/images/uniform-allowance.gif" width="300" alt="A zombie on staff with its lanyard is issued an iron chestplate, leggings and boots, one by one, until it stands in full iron">

- **The Board discusses automation.** With copper golems about, the Board tables three new motions, among them "a
  statue of the chairman". If it carries, the nearest copper golem statue is turned round to face the Board.

- **Form 52-C**, the Copper Addendum, in the Employee Handbook's Human Resources: hiring, wages, wax, retirement,
  recall and wellness. "Automation does not need dental." Staff who can see a copper golem from their desk complain
  about it now and then; a copper golem's own head complains mostly about the union, which is mostly cows.

#### New: Downsizing

- **The Downsizing Tank.** A glass vat that wrings a jarred head down to 60% through a dry sponge: about a minute at
  20 FE/t and one Cranial Saline a head. Put a creature's head in its slot, or **Use** it as a jar yourself: you are
  stood in the brine and asked to remain still. Smaller head, smaller jar, one module slot fewer, less saline to keep.
  Undone only by Rehydration at a Life Support Cradle. There is a minimum.

  <img src="docs/images/tank_head.gif" width="360" alt="A jarred head sits in the green brine of the Downsizing Tank, bubbles rising from its brass top; the brine drains away and a small Reduced Jar stands in the empty tank">

  <img src="docs/images/tank_self.gif" width="330" alt="A player&#x27;s own head in its jar sits in the Downsizing Tank&#x27;s brine; the brine drains away and the head is left in a small Reduced Jar">

- **The Reduced Jar.** A downsized head is small everywhere it goes: in your hand, on a shelf, on a desk, in a
  satchel, on its own body (helmet and all). It is not drawn small. It is small.

  <img src="docs/images/reduced_jar.png" width="600" alt="A downsized head in a Reduced Jar: in hand beside a full-size jar, on a shelf between a full-size jar and a Compact Jar, on a desk beside them, and small on its own player&#x27;s body under an iron helmet">

- **Rehydration Therapy.** A downsized head used on a powered, saline-fed Life Support Cradle goes through four stages
  and leaves at full size. Your own docked head too: sneak and use the Cradle (you must be online for it to work on
  you). The Reduced Jar is returned to stores.

  <img src="docs/images/rehydration_head.gif" width="560" alt="A Reduced Jar is seated in the Life Support Cradle: &quot;Admitted for Rehydration Therapy. Four stages back to the old size. Hold still.&quot; The Cradle&#x27;s panel counts stages 1 to 4 of 4 as its saline falls, a puff of smoke, &quot;Rehydrated to full size. The Reduced Jar is returned to stores.&quot;, and the head stands in a full-size jar beside the Cradle">

- **Small fittings for small staff.** Cats, ocelots, foxes, wolves, chickens, cave spiders, bats, frogs and turtles
  (and, where the supplier delivers, copper golems and nautiluses) each get a small fitting cut to the Reduced Jar's
  own foot. The bat's is the Sonar Dome: the Echolocation Department bolts a receiver where its head was and gives the
  jar two brass ear horns. A nautilus still asks: Shell or Mouth. Full-size heads keep their full-size yokes. Nobody
  is shrunk to fit the furniture.

  <img src="docs/images/before_after_cat.gif" width="420" alt="A tabby cat wears a full-size Life Support Jar on a tall brass yoke; in one frame it becomes a small Reduced Jar on a low brass tray on the cat&#x27;s back">

  <img src="docs/images/bat_after_turn.gif" width="400" alt="A bat carrying a downsized head flies through a turn, the small jar level on the Sonar Dome&#x27;s receiver and its two brass ear horns on top">

- **The Reducer Bushing.** Big bodies keep their fittings; a downsized head sits in a brass bushing that steps the
  socket down to its size.

  <img src="docs/images/before_after_horse.gif" width="420" alt="A black horse carries a full-size jar on a brass yoke at its neck; in one frame the jar becomes a small Reduced Jar standing on a dark ring, the Reducer Bushing, on the same yoke">

- **Downsized staff** lose some morale once, mention the room, have one complaint more and sound a quarter higher.
  Wages are unchanged. Saline is not.

- The saw will not cut into a Reduced Jar; the Separation Chair puts a downsized patient back into one.

- Jade says "Downsized: 60%" on a placed head and names the fitting a host wears.

#### Changed

- With Vanilla Backport, the Clipboard marks a lightning rod on your site as a Wellness Point instead of a corner.
- A poppy given by hand to a copper golem on staff is refused, even a Team Lead's: "Commendations come from Security,
  not from the garden." Other flowers are still a Team Lead's buttonhole.
- Ninety-four genes now: the handbook's Gene Departments page counts Filing Instinct and Patina.
- **Heads are 1:1 in every jar.** Small heads in ordinary jars are no longer enlarged to fill them. A chicken's head
  is the size of a chicken's head.

  <img src="docs/images/heads_1to1.png" width="600" alt="Eleven small heads (chicken, bat, allay, frog, cat, bee, silverfish, parrot, rabbit, endermite, tadpole) on desks, each in a Compact Jar and a Life Support Jar, each its own size">

- **The Overflow Bell.** Big heads are no longer drawn smaller either. A head too big for its jar's glass stands in a
  steel-framed glass bell on the jar's base, one block across or one and a half: a piglin's, a ravager's, a sniffer's.
  "Exceeds standard enclosure. Overflow Bell fitted, at no cost to the company."

  <img src="docs/images/overflow_bell.gif" width="480" alt="Walking up to a row of jarred heads at true size: a ghast's and a strider's, small, in jars banded with red intake tape; a ravager's in a tall Overflow Bell one and a half blocks across; a piglin's in a one-block bell; a villager's and a chicken's in ordinary jars">

- **Reduced on intake.** The few too big for any bell, the ghast, happy ghast, elder guardian, guardian, warden, giant,
  strider, camel and a size-4 slime, are taken down to a standard jar at the saw, and it goes on file: "Reduced on
  intake to 15%." Their jar wears red intake tape. It is final: no rehydration, no downsizing. "I came in bigger than
  this."

  <img src="docs/images/intake_tape.png" width="480" alt="Three Life Support Jars banded with red intake tape, each tipped to look at the camera: a camel&#x27;s head reduced on intake to 49%, a strider&#x27;s to 39% and a ghast&#x27;s to 15%, each now small enough for a standard jar&#x27;s glass">

- **The Board sits at true size.** The Cerebral Array is now a jury box three by three, on three tiers, each member in
  its own full-size jar. A member in an Overflow Bell sits in the Gallery, the back row's centre, alone, and the seats
  on either side of it are withdrawn while it sits. "The Board has no further overflow seating."

  <img src="docs/images/cerebral_array_jury.gif" width="480" alt="A Cerebral Array three blocks by three on three tiers, nine heads in full-size jars (a villager&#x27;s, a creeper&#x27;s and a pig&#x27;s among them): the gavel on the chairman&#x27;s desk comes down, the members&#x27; cards turn up green or red one after another, then fold away">

- **The Employee Mount is a cubicle.** Two blocks tall: a desk, a partition, a telephone, a stamp and a lamp, the
  villager in its real jar. It still complains by telephone.

  <img src="docs/images/employee_mount_cubicle.gif" width="400" alt="An Employee Mount, a two-block cubicle with a villager&#x27;s head in a full-size jar on the desk: the telephone receiver comes off the partition, is held to the jar while it complains, and is hung up again">

- **The Turret's vise opens for the bell.** The Turret Pedestal holds its head's jar, or its Overflow Bell, S or M, at
  full size in a vise whose jaws stand out to the foot.

  <img src="docs/images/turret_vise.gif" width="480" alt="A Turret Pedestal holding a blaze head&#x27;s jar in its brass vise swings round onto a zombie nine blocks off and fires; the fireballs arc over, the zombie burns and falls">

- **Every jar, fitted.** Forty-two kinds of host, forty-nine with Vanilla Backport, no longer wear the jar on a stock
  collar at a fixed offset; the rest keep the collar until their department gets round to them. Each species is fitted
  by its own department, and the jar rides the part of the body it is fitted to: it nods with a horse's neck, leans
  with a zombie's body, pitches with a phantom's flight. The head in the jar is always its own size.

  <img src="docs/images/horse_tq_before.gif" width="420" alt="0.8.3: a hosted horse walking, seen from three-quarters: the jar sits on a flat collar over where its head was">

  <img src="docs/images/horse_tq_after.gif" width="420" alt="0.8.4: the same walk: the jar rides a riveted leather and brass yoke up the horse&#x27;s neck and nods with it">

- **Stables & Pens.** Horses, donkeys and mules keep their necks under a riveted leather yoke. Llamas and camels are
  issued a woven replacement neck. Cows, sheep, pigs, goats and polar bears get a chest bracket. Cats, ocelots, foxes,
  wolves and chickens carry the full-size jar on a company yoke and keep it level when they sit. The animals were not
  consulted.

  <img src="docs/images/chicken_tq_before.gif" width="420" alt="0.8.3: a hosted chicken walking with the full-size jar on a flat collar where its head was">

  <img src="docs/images/chicken_tq_after.gif" width="420" alt="0.8.4: the chicken walks under the full-size jar, carried on a brass tray held up by struts from its back">

- **Personnel and Heavy Plant.** Walking staff wear a Personnel Gorget: rusted for the dead, polished for the living,
  gilt for piglins, long-necked for endermen, wood for the creaking. Iron golems take the jar down into a boiler
  collar. Copper golems carry theirs on a hazard-striped deck. The ravager's jar rides a cage on its neck, the
  warden's a sculk seal on its shoulders (no longer half a block over them), the sniffer's a saddle plate.

  <img src="docs/images/pair_warden_before.gif" width="420" alt="0.8.3: a hosted warden walking, its jar floating half a block over its shoulders">

  <img src="docs/images/pair_warden_after.gif" width="420" alt="0.8.4: the jar sits down on the warden&#x27;s shoulders in a dark sculk seal with claws gripping round it">

- **Special Cases.** Spiders wear the Arachnid Annexe. Squids get a mantle seal and dolphins a hull. Creepers wear a
  padded blast collar (if it goes off, the jar goes up, not out). Blazes get a heat ring, breezes a cage, frogs and
  turtles a saddle, and striders an insulator. A phantom carries the jar between its wings with running lights. A bat
  carries it on a mast, a red flag on the load; Night Shift Aviation regrets the payload.

  <img src="docs/images/after_phantom_fly.gif" width="420" alt="A hosted phantom flying and banking, its jar strapped flat on its back between the wings">

- **Aerial Survey Division.** "A ghast can see everything except its own top." Ghasts no longer get a plinth. The
  Division bolts a three-length brass Lookout Neck to the crown, straps it down, and hangs the jar out past the brow
  in a lantern, so the head can see what the ghast is crying at. The neck nods with the float, trails in flight and
  swings out on a turn; the lantern stays level. Happy ghasts get the Rideshare issue: shorter, hi-vis orange, ahead
  of the passenger seats, because passengers must be able to see who is driving. The head stays its own size.

  <img src="docs/images/ghast_before.gif" width="420" alt="0.8.3: a hosted ghast turning and flying, a small jar sitting on its crown">

  <img src="docs/images/ghast_after.gif" width="420" alt="0.8.4: the same flight: the jar hangs in a lantern at the end of a curved, jointed brass neck rising from the ghast&#x27;s crown, and swings out on the turn">

- **The nautilus, two ways.** The Shell Mount is the default: a Crown Cradle on the shell and a Jet Bellows where the
  head was. The Mouth Mount carries the jar on a sled in the shell's opening. Pick one per species under Host fittings
  in the mod's options. It changes only how the jar looks, and only for you: where you ride, what you see from and
  where you can be hit stay with the Shell Mount.

- **Options from the mods list.** The client options now open from the mods list, with their names in English and
  Portuguese.

#### Fixed

- **The Shell Mount.** A nautilus host no longer wears its jar on the land collar with its old head trailing behind
  it. Marine Division takes the head out of the shell and fits a Jet Bellows in its place, pumping on the head's old
  schedule. The jar rides the crown in a brass cradle strapped down the coil, with a siphon hose up the back. The
  zombie nautilus gets the same mount. "A nautilus is already a head in a shell. We kept the shell."

  <img src="docs/images/pair_after_swim.gif" width="480" alt="Underwater beside a glass wall: a nautilus host swims along with its jar standing in a brass cradle strapped down its shell">

- A creaking can be sawn into a host. It has one point of health and never loses it, so it could never be worn down
  to half; now it is held still the way vanilla holds it, by being watched. Saw it while you look at it; with a
  carved pumpkin on, or looking away: "It only holds still while someone is watching it. Watch it properly." As in
  vanilla, a player in creative mode does not count as watching.
- A head seconded onto a copper golem's body no longer vanishes, file and all, when the body turns into a statue: the
  body retires in place, and the head comes home in a Redundancy Package, with its collar set down beside the statue.
- A hosted ravager lunges its neck when it bites, as it does when it bites for itself. A hosted iron golem, hoglin,
  zoglin or warden shows its own blow too, with its sound.

#### Updating

- Worlds from 0.8.3 keep their contents with or without Vanilla Backport. A giant’s head from an old world appears reduced on intake, “before records began”. For multiplayer, install Vanilla Backport on both sides or leave it off both.
- **0.8.4 client, 0.8.3 server.** You can connect. The client shows host fittings, full-size heads and Overflow Bells, jars on shelves and a hired copper golem’s lanyard and tired eyes. A held head’s bell and intake lines and the intake band on its icon need a 0.8.4 server. The old server seats you below the fitting, so in first person you can see inside a horse’s yoke or a ghast’s Lookout Neck.
- **0.8.3 client, 0.8.4 server.** You get “Connection Lost”. The server adds Noggin & Sons Scrip, the Long Service Certificate, the Reduced Jar, the Downsizing Tank and its screen, item data for retirees and the Mascot, and Filing Instinct’s tink. Update both sides.
- Old Cerebral Arrays and Employee Mounts keep every head where it was seated, a bell in any seat included. Where the
  bigger model has no room, it is drawn through the blocks in its way; nothing breaks or drops. The bylaws apply from
  the next appointment: a new Array needs three by three clear and four high, a new Mount the block above it.
- Everything about the copper golem, its statue, the copper chest and the shelf needs Vanilla Backport, which stays
  optional; so do the creaking and nautilus fixes. Without it, 0.8.4 brings the host fittings, Downsizing, heads at
  their true size with the Overflow Bell and reduction on intake, the Uniform Allowance and the three new placard
  notices.

<details><summary>Full details</summary>

**The Mailroom**

- The Home Desk is the copper chest a golem was built over. For a golem built before 0.8.4, it is the nearest copper
  chest within 2 blocks of where it stands when hired; with none: "Tink." (HR translates: "I had a desk. Somebody moved
  it.")
- Contract Sorting carries 16 at a time. Its Pick-Ups must be copper chests (the Home Desk counts without marking),
  its Drop-Offs plain or trapped chests; a card can print with no Pick-Ups at all, the desk is enough. Printing is
  refused for a Drop-Off that is not a chest ("Contract Sorting delivers to chests. The golem is very clear on this."),
  a Pick-Up that is not copper ("The in-tray is copper. The golems will not look anywhere else.") or a site with no
  golem. Anyone else given the card: "Zombie cannot sort by looking. It needs labels." A seconded head on a copper
  golem's body can read it: the body knows the method.
- When nothing takes an item, the golem says "Tonk." (HR translates: "There is no chest for this. There should be
  one."), puts it back, and leaves that item alone for 30 seconds. If the site has an Inbox, the item goes
  there first.
- The Inbox: one per site; **Use** on it closes it. Hauling and Sorting cards with nowhere to deliver use it too.
- The rung lines: "Where does this go?", "Is this the same as that? It is not. I will keep looking.", "I have seen this
  before.", "I was here before the chests."
- The Poppy Commendation: the iron golem's poppy goes to the nearest copper golem on staff with a bare antenna. The
  poppy and a Hard Hat share the antenna, one at a time ("One thing on the antenna at a time. Policy 4.1, as
  amended."). Shears: "Commendation withdrawn."

**Pay and the union**

- Scrip is paid from the Pay Drawer to workers, and from a container beside the plinth to heads. A wage is +10 morale,
  Scrip -3; a copper golem paid in Scrip still gets its +10. Scrip by hand is refused ("Scrip goes in the drawer. Even
  HR will not hand it over in person."). Eight staff paid in Scrip on one dawn: **Truck System** (hidden). Scrip to the
  Union Rep: "The union does not accept Scrip. The union has a long memory." and **Funny Money** (hidden). Back pay is
  still real wages.
- A golem counts as working when the stack in its hands changes; the morale loss counts golems that moved items since
  the last dawn within 8 blocks of the worker or plinth head. A server can keep the memo and turn the morale off with
  `staff.automationMorale`.
- The Time and Motion Study goes to the site's owner (held if they are away) and anyone within 32 blocks of the clock,
  only if a golem moved anything; when staff moved more: "Copper golems moved 200 and asked for nothing. This has been
  noted." **Efficiency Savings** (hidden) when the golems are ahead.
- A scab is a wild golem within 6 blocks of the picket ring. It hurries for at most 10 seconds. A cake given while a
  golem is still working anywhere on the site is eaten: "Terms not agreed. The golem is still working." Waxing a scab:
  "Rust-proofing is a benefit, not a settlement." **Crossing the Line** (hidden): a strike names a golem that would not
  stop. A golem hired off the picket line joins the ring at once, owed nothing, and is never the Rep.

**Retirement and the Mascot**

- Honeycomb on a golem already waxed, and an axe on one that is shiny and unwaxed, are refused with their lines.
- Retiring, the golem drops what it carries and its card goes back to the rack. Its statue keeps its number, grade,
  tasks and history. Jade over it shows its plaque and whether its pension is paid; the item of a mined one says
  "Retired: No. 0042, Team Lead". The employer is told "[Long Service]" and gets **Long Service**. There is no
  Condolence Card.
- The pension is paid once a dawn however long the statue was away: a statue in an unloaded chunk is paid once when it
  is back. A nugget put in the drawer later pays an owed pension. "What about my pension?" floats at dawn, then at most
  once a minute while someone is within 12 blocks.
- The Lanyard on a retiree: "An axe will bring it back; HR will not." The Clipboard, sneaking, twice on a retiree
  forgets it: its pension ends and its badge goes back to HR. Bringing back a Team Lead: **Emeritus** (hidden).
- The Mascot's week is read once, at dawn; turning the statue does nothing until the next morning. One Mascot per Time
  Clock, the nearest statue. Strikers cannot be Employee of the Month. A retiree's statue can be the Mascot too, and
  then wears both. The week is told to the owner in chat; **Culture Fit** for any week but business as usual.

**The Wellness Programme**

- A session lasts the storm, or under a minute. Golems under half health, on notice, on a detail or shuttle, seated,
  off site or on strike are not sent; a golem that has not reached the rod in 30 seconds stands where it is. Marking
  again closes a Wellness Point; a rod off the site: "That rod is off site. Not our problem."; a fifth: "4 Wellness
  Points a site. Wellness has a budget."
- Someone else's staff caught by your rod: "Your staff were near someone else's wellness programme." The bolt's white
  flash is one flash of two ticks; the old stage fades over two seconds.

**Heads at work**

- The Records Clerk files from the first copper chest touching its plinth that has anything in it, that chest's first
  stack, at most 16. It never files into a copper chest. Rung unfed, or with nothing in hand, it rings: "Tink." new,
  "Tonk.", "Tunk.", "Clonk." green. Its first filing for you earns **Paper Trail**. It and the allay's head are rivals.
  An axe brings a retired Clerk back: "Scraped. It is filing again. It had plans."
- A head goes on leave when it goes on a shelf, by hand or by a powered shelf's hotbar swap. Its file says "On leave
  from day N." and "Back from leave, day N."; days on a shelf are not owed for, a promoted head keeps its seat ("The
  Board would like it back."), and a Records Clerk's copper does not age there. Broth on a shelf with heads: "Heads on
  leave do not take lunch. HR checked."
- The Tin's log keeps the last eight openings; its employer, anyone they trust and their teammates are never logged.

**Genetics** (ninety-four genes in all)

| Gene | Carried by | Load | What it does | Cost |
|---|---|---|---|---|
| **Filing Instinct** | copper golem | 1 | A pickup tops up a stack you carry; a new kind goes to a pocket, not the hotbar, while one is free. Body or host; nothing in a mecha | you tink when you file |
| **Patina** | copper golem | 2 | Each day unhurt, +1 armour, up to +4 (70% in a body or host); any damage resets it; lightning heals 4 instead of hurting | you go a shade greener a day |

- Named pair: **Heritage Metal** (Patina + Golem Frame): one more point of armour. "Two generations of company metal."
- The tink is a new sound ("Colleague tinks"); the client option `geneQuirks` mutes other people's.

**Paperwork**

- The new notices come after the new starters' ones: twenty-seven notices, thirty with Vanilla Backport. Their
  pictures: a retired golem on a plinth, a red not-equal sign and a piggy bank; a honeycomb, an arrow and the golem in
  a red prohibition ring; the golem beside an open copper chest with a letter going in.
- The Board's motions, with Vanilla Backport: "automate the canteen", "rust-proofing for all" and "a statue of the
  chairman", each with an equal chance. The chairman's statue is the nearest within 32 blocks of the Board; if it
  already faces the Board: "It was already facing the Board. It always was."
- Complaints about automation come one in three, with a copper golem within 16 blocks of the desk: "They said the
  robots would not take the sorting jobs." (a zombie: "Braaains."). Form 52-C is in the handbook with Vanilla Backport
  and Patchouli.
- The Uniform: a worker's own armour is not taken ("HR does not confiscate. Yet."); issued pieces come back on Let
  go. Helmets are still refused, copper ones too: "Copper is still a helmet."
- The memos: hiring a copper golem, Scrip, the first golem doing a job for nothing, rust-proofing, the first
  retirement, the Mascot, the Wellness Programme and a head on leave.

**Advancements**

- Fourteen new, all with Vanilla Backport: Automation Is Coming, Truck System, Funny Money, Benefits Package, Long
  Service, Emeritus, Culture Fit, Efficiency Savings, Crossing the Line, Closed Shop, Act of God, Paper Trail, Extended
  Leave and Petty Cash. Eighty-one in all, a hundred and five with Vanilla Backport.

**Downsizing**

- The Downsizing Tank is a lab machine, made from glass, a Saline Recycler, copper ingots and a cauldron. It takes a
  jarred creature head in a Life Support or Compact Jar; a head that needs a bigger jar (a big slime, a ravager) is
  refused, and so is a player above the standard jar ("Management is not downsized."). The dry sponge comes out wet.
- A Reduced Jar has two module slots, holds 600 mB of saline and has thin glass (6 integrity). An empty one crafts
  back into a Life Support Jar.
- A head on staff loses 15 morale when it is downsized, once.
- Rehydration runs the dried ghast's four stages. Broken off halfway, the head comes out as it went in.
- Operators: `/headoffice downsize <player>` and `/headoffice rehydrate <player>`.
- 0.8.3 heads and jars load at full size.

**Big heads**

- The Overflow Bell comes in two sizes, S (one block across) and M (one and a half). Which one a head gets, or none, is
  measured from the creature's own model in the jar it is in; nothing about it is stored. The bell is drawn only: the
  block is still the jar's one block. There is no Bell L; a two-block bell read as glass you walk through.
- Reduced on intake: ghast 15%, happy ghast 12%, elder guardian 12%, giant 20%, guardian 28%, warden 26%, strider 39%,
  camel and camel husk 49%, a slime or magma cube of size 4 35%. The figure is on the head's item and its placed block;
  a giant's head from before 0.8.4 gets the same figure, "before records began". A creature another mod adds to the
  `headinajar:saw/intake_reduction` tag is reduced by its hitbox; `headinajar:saw/oversize_head` lists the bell heads.
- The Downsizing Tank refuses a head in a bell and a head reduced on intake; the Cradle will not rehydrate a head
  reduced on intake.
- On a shelf, a head in a bell keeps the 0.34 miniature, fitted to its slot. The file card photo frames the bell.

**Heads at work at true size**

- The Cerebral Array takes up three by three and four high, centred on its block, and you cannot walk into it. Placed
  without that room: "The Board needs three by three clear, four high. It does not sit in halls." An Employee Mount
  needs the block above it: "No headroom. Needs two blocks of height."
- The Gallery is the rack's eighth slot, the back row's centre. A head in an Overflow Bell sits only there ("Members in
  a bell sit in the Gallery, centre back row. It is in the bylaws."), one at a time ("The Gallery is occupied. The
  Board has no further overflow seating."), and only with both seats beside it empty ("The bell needs both seats beside
  the Gallery empty. Elbow room is policy."). While it sits, those two seats are withdrawn, a placard on each: "Seat
  withdrawn while a bell sits in the Gallery. Do not lean on the placard." A head reduced on intake is no bell and sits
  anywhere.
- An Array from 0.8.3 keeps its seat order: a bell outside the Gallery stays where it is, and so do heads beside it.
- Heads in the Turret Pedestal, the Employee Mount and the Cerebral Array are drawn as far as the machine is, 32
  blocks, not only within 16.

**Host fittings**

- Necks moved with the fittings, so a rider's eye height on many hosts changed. Examples, in blocks over the feet:
  horse 1.55 to 2.06; warden down to the shoulders; the small animals 0.3 to 0.6 higher; a ghast about 2.7 higher and
  a happy ghast 1.9, the jar ahead of the brow.
- A model-replacing resource pack that renames a creature's parts gets 0.8.3's jar on that creature.
- A 0.8.3 server is unaffected. The fittings are drawn by your game; Network.VERSION is unchanged.

</details>

## 0.8.3 · The Company Airship (2026-12-05)

The company has acquired the happy ghast. Nobody told the happy ghast.

**With Vanilla Backport**, raise a happy ghast from a sad colleague’s tears in a Life Support Cradle. It can carry a jar, haul freight for a snowball a day or cheer up an entire department from inside a jar. You can spot a company ghast across a valley by its band, lanyard and, if it’s earned one, tie.

**With Head in a Jar alone**, the snow golem goes to work, tears remember who cried them, a fence post becomes a line manager and the Safety Placard gains three notices.

<img src="docs/images/hero_dusk.gif" width="480" alt="Dusk over flat grassland: a row of happy ghasts in the air, from the left a privately harnessed one, then three company ghasts in their orange bands and teal lanyards (the first with a cargo net of loads under it, the middle one a Team Lead with a gold card and a navy tie), then a wild one; the sky turns red and dark, and as night comes the company ghasts&#x27; bands show thin glowing white stripes down their sides while the wild one and the harnessed one stay unlit">

#### New

- **The Hi-Vis Band.** Every happy ghast on staff wears a safety-orange band over its back and down both flanks, with
  reflective stripes and a brass buckle on each side. At night the stripes and piping glow, so the band can be
  traced from any side, and a wild ghast has none.

  <img src="docs/images/night_band.gif" width="480" alt="At night, the camera moving round the same row of happy ghasts over flat grassland: the three company ghasts show thin glowing white stripes down the edges of their bands, the wild one at the end shows none">

- **The Lanyard, Ghast Size.** A hired happy ghast wears the staff lanyard round its cube, just under the smile, with
  a card a block and a quarter across. A Team Lead also wears a navy tie, two and a quarter blocks long, that swings
  behind it as it flies and settles when it stops.

  <img src="docs/images/team_lead_tie.gif" width="480" alt="From the front at face height: a happy ghast on staff, a lanyard round its cube with a gold Team Lead card and a navy tie beside it, flies off a stone-brick wall from the far chest with a net of loads swinging under it, comes toward the camera and stops over the near chest, where the net empties; the tie hangs and settles">

- **The Cargo Net.** A happy ghast hauling for you slings a hemp net under its belly, and you can see what is in it:
  up to four of its loads, more copies the more it carries. The net swings as the ghast sets off and stops, and
  settles in two swings. Best seen from underneath.

  <img src="docs/images/net_below.gif" width="480" alt="From the ground just below its path: an Air Freight happy ghast in its orange band and lanyard leaves the chest it loaded at, turns slowly toward the camera and passes low overhead, its cargo net hanging under its belly on its ropes">

- **The Executive's Entourage.** Lead happy ghasts to the Executive and **Sneak** + **Use** the machine to tie them
  on, up to four: "The Executive does not carry things. It has things carried. (1 of 4)" When the Executive plays its
  premium jingle, a pair of Executive Shades drops onto every ghast on its leads and they all bob to the beat, in
  step. Hidden advancement **Entourage**.

  <img src="docs/images/entourage_shades.gif" width="480" alt="A golden Executive mecha on Hydraulic Legs stands on a dirt path with four happy ghasts tied to it on leads, floating in a row behind it: it plays its premium jingle and dances, a pair of black Executive Shades drops onto every ghast&#x27;s face at once and all four dip together on the beat, then the shades lift off and fade">

- **The Rideshare.** A jar can ride a happy ghast. Harness an adult one, take your head off and **Use** it as a jar:
  you take the front seat, a booster seat buckles you in, the goggles come down, and it flies where you look (**Jump**
  climbs). **Sneak** sets you on its roof, and it holds still under you. "A happy ghast has agreed to carry you. It
  has not signed anything. Please keep it that way." Fly 500 blocks for **Commuter**.

  <img src="docs/images/rideshare_booster.gif" width="360" alt="From in front of and above a harnessed happy ghast, its goggles down over its eyes: a jar has just taken the front seat on its top, and the booster seat&#x27;s strap swings up in two halves over the lid and buckles">

- **Air Freight.** Hire a happy ghast with the Staff Lanyard and give it a Hauling card: it flies loads from chest to
  chest, over walls if it must, for a snowball a day. It does not strike ("Happy ghasts do not strike. HR is studying
  this."), it takes a minute's break when the rain starts ("It is standing in the rain. This is its break."), and it
  will not move while someone stands on it: "Please do not stand on colleagues." Fifty trips earn **Airmail**.

  <img src="docs/images/haul_over_wall.gif" width="480" alt="From the side: a happy ghast on staff in its orange band stops over a chest beyond a low stone-brick wall, a cargo net appears under its belly, and it crosses the wall to the near chest, where it unloads and turns slowly round to go back">

- **Payday.** At dawn a happy ghast's snowball is thrown to it, from its Time Clock or by a snow golem on the same
  site. It catches it in its mouth with a puff of snow and a coo, squashes, and wobbles.

  <img src="docs/images/payday_catch.gif" width="480" alt="Payday at dawn, from about 20 blocks: a snow golem on staff throws a big snowball trailing snow up to a happy ghast in its band, lanyard and navy tie; the ghast catches it in its mouth with a puff of snow, squashes and wobbles back, another happy ghast floating beside it">

- **Tear Tracks.** When a happy ghast on staff files a grievance, a tear runs down its smiling face and stays there
  until the grievance is over, then fades over a minute. "It is called a happy ghast. That is a job title, not a
  guarantee."

  <img src="docs/images/tear_tracks.gif" width="420" alt="Close on a happy ghast on staff, unpaid four dawns running, at its own dawn: its line comes up over it and a dark tear runs down from each closed eye, in steps, to the corners of its smile; its lanyard and card hang under it">

- **The Chief Happiness Officer.** A happy ghast's head in an Executive jar, on a fed plinth, keeps everyone within 8
  blocks cheerful: +2 morale at dawn. **Use** a snowball on it when a gloomy head is near and it throws the snowball at
  that head's jar; the snow splats on the glass, the head sits up, and it is Content again, grievance and all: "The
  Chief Happiness Officer has spoken to Sandra. Sandra is fine now. Please do not ask how." It refuses to be
  disengaged itself, and its glass fogs up from the inside every time it breathes.

  <img src="docs/images/cho_cure.gif" width="400" alt="From the side: the Chief Happiness Officer, a happy ghast&#x27;s head in an Executive jar, throws a snowball in an arc to a cow&#x27;s head in a jar on a plinth, which has filed a grievance and faces the wall; then, at a second cure, from in front of the cow&#x27;s jar: the snowball splats white on the glass, the head comes round to face out, crumbs of snow fall and the splat fades">

- **Grief to Joy.** A Grief Counsellor's tears now carry its name, "Ghast Tear (Grief Counsellor No. 0042)", and a
  paper tag on a string. Craft them into a dried ghast and it remembers who cried it. The ghastling that comes out is
  on file from the start, and when it grows up the Counsellor finds out at dawn: "Ooooooh." (HR translates: "Is that
  mine? It looks like me. It looks happy."). Hidden advancement **Turning That Frown**.

  <img src="docs/images/counsellor_joy.gif" width="400" alt="At dawn, a Grief Counsellor, a ghast&#x27;s head in a jar on its plinth, with a grown happy ghast floating behind it: green sparkles rise in the jar and its line comes up over it: &quot;Ooooooh. Is that mine? It looks like me. It looks happy.&quot;">

- **Rehydration Therapy.** **Use** a dried ghast on a Life Support Cradle with power and saline, and the company
  rehydrates it in four stages of about a minute each. You can watch it in the armchair under the blanket: it goes
  from grey and grimacing to white and smiling and floats a little higher each stage, the bellows breathe faster, and
  the chart on the arm gets another red tick. At the end the blanket is flung onto the arm and a ghastling floats
  out: "Your new colleague is ready. It is a little damp."

  <img src="docs/images/cradle_stages.gif" width="480" alt="A dried ghast in the Life Support Cradle&#x27;s armchair under a teal blanket, a short clip from each of the four stages in turn: grey and grimacing at first, then whiter, smiling and sitting higher each stage while the bellows on top pump; at the end the blanket is flung onto the arm, and a ghastling floats up out of the chair in a puff of white and drifts off past the camera">

- **The Graduate Scheme.** A ghastling the company hatched is on Work Experience. With no player in sight it follows
  the nearest grown creature it can see (not the zombie in the Hard Hat: zombies are not on its list), and if that is
  one of your staff with a Job Card, it learns the job. Grown up and hired within a day, it joins as an Associate and
  keeps it: "Shadowed Bessie (Cow), Farming. Joins as an Associate." Advancement **Graduate Scheme**.

  <img src="docs/images/graduate_follow.gif" width="480" alt="From about 20 blocks in low sun: a ghastling drifts down past a zombie in a yellow Hard Hat without stopping and floats on toward a farmer villager">

- **Visitor Hours.** A row of jarred heads turns to watch a ghastling drift by, and the gloomy ones lift their chins.
  A head that can see one at dawn gains 1 morale: "A visitor. How lovely."

  <img src="docs/images/visitor_hours.gif" width="480" alt="A row of five jarred heads on their plinths, seen from in front; a ghastling drifts slowly along above them from right to left, and the heads turn in their jars to follow it">

- **Cloud Nine.** A new gene, the happy ghast's: in rain, in snow or up in the clouds it heals you, 1 health every 2
  seconds in a mecha and every 3 in a body or host, and you steam. "Cost: you hum when it rains. It is the company
  jingle. You do not know the words. There are no words." The hum is a new sound. A Centrifuge spins a dried ghast
  into the fraction: "It rehydrates slightly."

  <img src="docs/images/hopper_rain_steam.gif" width="280" alt="A Hopper mecha standing in the rain with Cloud Nine in its Gene Port, seen from outside: a steady grey column of steam rises off its cab, and white puffs come and go around it">

- **In-Flight Delivery.** Book the Courier while you ride a happy ghast and your body is delivered to the seat behind
  you: "Delivered to seat 2, a little damp. Please keep your arms inside the ghast." With no free seat, it waits until
  you land.

  <img src="docs/images/courier_seat.gif" width="420" alt="From behind a jar riding a harnessed happy ghast above the clouds, the saddle in front of the camera: a puff of smoke and water drops by the jar, and the headless body the Courier brought is sitting in the seat behind and beside it">

- **The Flight Deck.** A Kite can land on a hovering happy ghast, which holds still for it, and take off again: "Kites
  are reminded to land on the ghast, not in it." Advancement **Flight Deck**.

  <img src="docs/images/kite_deck.gif" width="480" alt="From the side: the Kite, a small winged mecha, drops onto the back of a happy ghast hovering still and stands there; then it spreads its wings, flaps up off the ghast and comes back down onto it">

- **The Jar Barge.** A jar in a boat tied to a happy ghast's lead is cargo: up it goes with the ghast, boat and all.
  "Air freight for heads. Please keep your lid inside the boat." Hidden advancement **Cargo Class**.

  <img src="docs/images/barge_lift.gif" width="360" alt="A jar sits in an oak boat on the grass under a happy ghast; the four ropes from the boat to the ghast straighten and the boat rises off the ground with the jar in it, hanging under the ghast">

- **Head in the Clouds**, no other mod needed. The link is measured in a straight line, and up counts: flying
  through the cloud layer, by any means, costs the link a tenth. Standing on a mountain top in the clouds costs
  nothing. Fly linked through the clouds with your head far below for the advancement **Head in the Clouds**.

  <img src="docs/images/head_in_the_clouds.gif" width="480" alt="First person, a linked body flying up by creative flight with its head left on a platform 50 blocks below: the cloud layer drifts past at eye level and the link bar at the top reads LINK 100%, then LINK 90% while the body is in the clouds, where Head in the Clouds pops up, then LINK 100% again once it is above them">

- **The snow golem goes to work**, no other mod needed. A snow golem on staff with a Farming card puts 8 snowballs in
  its Time Clock's Pay Drawer every dawn: the happy ghasts' payroll. Its head on a plinth runs the Cold Room: a
  snowball a day into the chest beside it, two where it snows, none in a desert: "It is melting. Slowly.
  Professionally."

  <img src="docs/images/golem_payroll.gif" width="400" alt="At dawn, without Vanilla Backport: a snow golem on staff, a lanyard round its neck, stands by its Time Clock; a puff of snow and green sparkles come off its head and its line comes up: &quot;8 snowballs, filed under Payroll.&quot;">

- **The Tethered Post**, no other mod needed. Tie a member of staff to a fence post inside its own site and it works
  within 5 blocks of the post. A stop any further off is refused: "Every member of staff has a line manager. Some
  have a line."

  <img src="docs/images/tethered_post.gif" width="480" alt="Without Vanilla Backport: a cow on staff, tied by a lead to a fence post, walks past the post to a chest beside it and stays there; then its line comes up over it: &quot;Every member of staff has a line manager. Some have a line.&quot; A snow golem and a Time Clock stand to the right">

- **Three new notices**, no other mod needed. The Safety Placard goes on past "STAFF ARE NOT LUNCH" to "BRUSH, DO NOT
  BREAK", "MIND THE TENTACLES" and "THE GHAST IS HAPPY. BE LIKE THE GHAST", each with a picture. With Vanilla
  Backport, three more for new starters.

  <img src="docs/images/placard_ghast_notices.gif" width="480" alt="First person, without Vanilla Backport: a Safety Placard on a stone-brick wall reading STAFF ARE NOT LUNCH is used four times; it becomes BRUSH, DO NOT BREAK with a brush beside a struck-out pickaxe, then MIND THE TENTACLES with a ghast patting a figure on the head, then THE GHAST IS HAPPY. BE LIKE THE GHAST with a smiling cube and a jar whose mouth is pushed up into a smile, then back to HEADS MUST BE SECURED AT ALL TIMES; each notice also shows on the action bar">

- Seven new memos from DOLORES. With Vanilla Backport, the Employee Handbook files Form 7-A, the Flight Plan, the Board
  tables two new motions, and the Treadmill has a word for the happy ghast.

#### Changed

- A happy ghast on the Treadmill no longer gets the ghast's line: "Happy ghasts do not do cardio either. They are
  already happy."
- A happy ghast that refuses something shakes its whole body, since it has no head to shake.
- Ninety-two genes now: the handbook's Gene Departments page counts Cloud Nine.

#### Fixed

- Ghasts on staff, happy or not, arrive at a stop when they hover over it or beside it, and punch in from another
  side of the Time Clock when its front has no room. Before, a ghast could skip a stop it was hovering over, or wait
  short of the clock for good.
- A newly hired happy ghast no longer floats on to wherever it was going before it was hired.
- Whatever you leave aboard a happy ghast keeps its seat: a linked body riding one that swaps into its head stays
  seated instead of dropping out of the sky.
- A ghast on staff, happy or not, comes round over about a second when it sets off the other way, instead of
  spinning round in one tick.
- A worker's line shows above whoever is standing on it, so "Please do not stand on colleagues." is no longer hidden
  behind the colleague.

#### Updating

- Worlds from 0.8.2 still open with or without Vanilla Backport. For multiplayer, install Vanilla Backport on both sides or leave it off both.
- **0.8.3 client, 0.8.2 server.** You can connect. The placard cycles through its old notices, tears have no donor and hired happy ghasts can’t work Air Freight. Your client still shows their Hi-Vis Bands and lanyards.
- **0.8.2 client, 0.8.3 server.** You get “Connection Lost”. The server has a new block, item data for the donor of each tear and a new sound, Cloud Nine’s hum. Update both sides.
- Everything about the happy ghast needs Vanilla Backport, which stays optional. Without it, 0.8.3 plays as 0.8.2
  plus the snow golem's jobs, tears that carry their donor (and their paper tag), Head in the Clouds for any flier,
  the Tethered Post and the new placard notices.

<details><summary>Full details</summary>

**The Rideshare**

- Only a bare jar boards, and only an adult happy ghast in a harness. Refusals: "No harness, no seat. Fit one with
  your hands, or ask a colleague.", "That one is still learning to float. Wait until it has grown.", "That ghast is
  on the clock. Staff are not company cars." (a ghast on staff), "That ghast is giving someone else a lift. Ask them
  to trust you." (a player in front who has not trusted you), and, with a trusting rider in front, "The front seat is
  taken. Jars ride at the front, or not at all." A jar never takes a back seat; a second jar is refused.
- The ghast's own riding moves it: the jar steers exactly as a player in the front seat would, at the ghast's own
  speed. A jar flying with the Propeller stops flying when it boards; a seated jar takes no harm from the walls the
  ghast flies into. **Sneak**: you are set down on the roof, and the ghast holds still and solid under you.
- The booster seat is a rubber ring round the jar's foot with a quilted high back and a strap in two halves, which
  swing up over the lid and click into the buckle as you sit down.
- Swapping aboard: as a jar in front you can swap into your body and back; whichever half is left aboard keeps its
  seat, and arriving at a seated half takes its seat.
- **Commuter**: 500 blocks flown as a jar in the front seat.

**In the air**

- **In-Flight Delivery.** Aboard a happy ghast with a free seat, the Courier's body is seated behind the jar (seat 2
  or later; a corpse: "one body, deceased, a little damp."). With no free seat: "No free seat aboard. The Courier will
  deliver once you land." The fee is taken once, and the body is delivered beside you once you are off.
- **Head in the Clouds.** The cloud layer is about y 192 to 196. Flying means creative or Propeller flight, an elytra,
  or riding something off the ground that flies: a happy ghast, a flying host, a mecha in the air. Below, above or
  standing in the clouds, the link is what it always was. The first time it applies: "Staff are reminded that the link
  is measured in a straight line, and up is a direction." **Head in the Clouds**: flying linked in the clouds, your
  head at least 48 blocks below and out of the clouds, the link above 50%. Hidden, with Vanilla Backport: **Headless
  Aviator**, ride a happy ghast into the clouds while linked.
- **The Flight Deck.** A Kite within two blocks over a happy ghast's top holds it still and solid, so it can land
  there. The line comes on every landing; **Flight Deck** on the first take-off after one.
- **The Executive's Entourage.** Only its owner or someone they trust ties ghasts on, from the leads in their hand,
  within the lead's reach (a lead pulled past 16 blocks snaps). A fifth: "Four is an entourage. Five is a parade."
  Any other mecha: "Only the Executive keeps an entourage. Everyone else has colleagues." The ropes run from the
  Executive's torso, and the ghasts are still tied after a reload. A lead that breaks: "Your entourage has lost you. It
  will float about where it is." **Entourage** (hidden): the jingle with four ghasts on the leads.
- **The Jar Barge.** Tied to a happy ghast's lead, the jar cannot paddle the boat; the lead lifts it, jar and all. The
  line shows once a lift. **Cargo Class** (hidden): 100 blocks flown that way.

**Air Freight and the snow golem**

- A happy ghast on staff: title Air Freight, wage one snowball, Hauling only, up to six stacks a trip, flying over
  whatever is in the way. Memo on the first hire: "Your new colleague floats. Please do not tie paperwork to it."
- Its rules: stood on, it holds still, says its line and counts no failed try; rain or snow starting on it on the job
  is a minute's break, once a spell; it never walks out (it still files grievances); it follows the Supervisor's
  Whistle at 0.4 speed. Nobody may ride a working one: "Staff may give lifts. Staff may not be steered." One someone is
  riding cannot be hired: "Someone is riding that candidate. Interviews are held on the ground."
- Payday: the throw comes from the Pay Drawer, or from a lanyarded snow golem of the same site within 16 blocks, at
  dawn and on a late pay at the clock; never on a dawn it went unpaid. **Airmail**: 50 trips.
- A lanyarded snow golem on a Farming card (its own, or the rack posting it would take) puts 8 snowballs in the Pay
  Drawer at its clock's dawn, before the wages: "8 snowballs, filed under Payroll."
- The Cold Room, a fed snow golem head on a plinth: one snowball at dawn into a container touching it ("One snowball,
  filed in the cold store."), two where it snows ("Two snowballs. It is cold today. It is thriving."), none where a
  snow golem would melt; with no room, out of the front.

**The Chief Happiness Officer**

- Saw a happy ghast at half health or less with an Executive jar in your other hand, or promote a Team Lead happy
  ghast. Its desk item is a snowball. Fed: +2 at dawn for staff within 8, heads on plinths and stations and living
  staff alike.
- The snowball, once a day, with a Disengaged or aggrieved plinth head within 8: the gloomiest goes up to 40 and its
  grievance ends; the snowball is spent. The first time the line goes over the jar and into the ringer's chat; after
  that, "Sandra has been cheered up. HR is not asking how." With nobody gloomy, the snowball pays its wage as before.
- Its own morale never falls under 40: "It refuses to be disengaged. HR has tried." A Grief Counsellor within 8 of a
  fed one cries one tear a dawn, never two: "The Grief Counsellor still cries. It cries less." In a Cerebral Array it
  makes 20 FE/t, 40 while rain or snow falls on the Array.
- Its bells: "Oooh!" (HR translates: "Is it Friday?"), "Oooh!" ("I love it here."), "Hoooo." ("I used to be a ghast.
  I did the work."), "Hoooo." ("Every cloud is a meeting room.").
- The fogged glass is on every happy ghast head's jar on a plinth: a breath over the smile every 3 seconds, seen up
  close.

**Grief to Joy**

- A Grief Counsellor's dawn tears (one, two when it is Disengaged) carry its number and name, and whether it was sad;
  sad and content tears do not stack. A Weeping Glands tear names its wearer: "Ghast Tear (Weeping Glands, Gerald)".
  A tear with a donor wears its paper tag in your hand, in a frame and on the ground, with or without Vanilla Backport.
- A dried ghast crafted from them remembers the donor who gave most ("From the tears of Grief Counsellor No. 0042").
  Placed, it is remembered where it stands; broken, the mark goes back on the item. Made only of one sad Counsellor's
  tears, it brings a memo: "Your most productive member of staff is also your least happy. These facts are not
  connected. Please stop connecting them."
- The ghastling it hydrates into is filed at once, on Work Experience, its employer whoever placed the dried ghast:
  "Hydrated day 14, from the tears of Gerald (Ghast)." Memo: "A new colleague has been hydrated from Gerald's tears.
  We have told Gerald. Gerald cried." A dried ghast with no donor is filed only on its placer's site, as sniffer eggs
  are.
- The Counsellor's file gets "Gave rise to No. 0107, day 14." at its next dawn; at the dawn after the ghastling grows
  up, +15 morale, its happy line and green sparkles. **Turning That Frown** (hidden): raise a ghastling from one
  Counsellor's tears.

**Rehydration Therapy and the Graduate Scheme**

- The Cradle must have no head, power and at least 100 mB of saline. Refusals: "One applicant at a time. This one is
  still damp.", "This Cradle is holding Steve's head. One patient at a time.", "The Cradle is dry. Rehydration needs
  saline: fill it with Cranial Saline.", and the Cradle's own lines for power. While a ghast is in therapy, no head
  docks there.
- Four stages of 1,250 ticks, exactly four times faster than water; each stage takes 100 mB as it starts, and the
  Cradle uses 100 FE a second. Dry or unpowered, it waits. **Use** it with an empty hand: "In rehydration: stage 2 of
  4. Please do not tap the glass." Jade shows the stage, or "The Cradle is dry. Rehydration needs saline."; any dried
  ghast: "Applicant. Add water."
- Broken mid-therapy, the dried ghast drops as it went in, donor and all: "Therapy interrupted. It will have to start
  again." The ghastling's file: "Rehydrated in a Life Support Cradle day 3, from the tears of ...". Memo: "A ghastling
  has been born on company premises. It is on work experience. It is not employed. Please do not ask it to do
  anything."
- Every Cradle now has a chart on its arm, blank until a patient comes in.
- Shadowing is checked every 5 seconds while the ghastling is small. A player it can see within 16 blocks counts for
  nobody. Otherwise it counts beside the nearest grown creature of the game's own follow list that it can see within
  16, if that is a worker holding a card. Zombies and golems are not on the list.
- Grown up after at least half its childhood beside one worker, it has learnt that worker's job: "Shadowed Bessie
  (Cow), Farming. Grown up day 9." The employer is told: "Your graduate No. 0107 has grown up. It may now be hired.
  It has been told it is very lucky." Hired within a day, it joins as an Associate with the job; later, it has
  forgotten. Jade on a ghastling: "Graduate. Shadowing Bessie (Cow). Not on the payroll." Memo at the first count: "A
  ghastling is following your staff about. HR calls it the Graduate Scheme. The ghastling calls it nothing; it is
  very small."
- A learnt job comes on top of hauling, unless the species cannot do it: a graduate of a cow farms crops (no hands,
  so no shearing or milking), a graduate of a guard patrols and never fights, and a sniffer's Survey still needs a
  nose.
- Visitors: a head that sees a ghastling within 8 at its dawn gains 1, and now and then says "Visitors grow. Please
  plan." A head turned to the wall by a grievance stays turned.

**Cloud Nine** (ninety-two genes in all)

| Gene | Carried by | Load | What it does | Cost |
|---|---|---|---|---|
| **Cloud Nine** | happy ghast | 3, passive | In rain or snow under open sky, or in the cloud layer: 1 health every 2 s in a mecha, every 3 s in a body or host, with steam off the top | you hum the company jingle when it rains |

- The hum comes every 20 seconds in its weather, each carrier on its own note ("Someone hums the jingle"); the client
  option `geneQuirks` mutes other people's.
- A dried ghast spins in the Centrifuge into a happy ghast DNA Fraction of quality 50, with no vial. A Syringe on a
  ghastling takes half a sample: "Small, and mostly air. Half a sample."
- Named pairs: **Closure** (Cloud Nine + Weeping Glands, +10): "Tears and rain. HR calls it closure."; **Fire and
  Rain** (Cloud Nine + Blaze Core, -15): "Rain and fire do not share a desk."

**The Tethered Post**

- A worker tied to a fence knot inside its own site stays within 5 blocks of the knot each way: on the job, off shift
  and on its way to the clock. A clock more than 5 blocks from the knot cannot be reached, and it says its line. The
  lead no longer walks a tethered worker back to the knot. A knot off site, a player's lead or a Whistle detail is no
  post. Any species.

**The looks**

- The band, the lanyard and the net are worn by happy ghasts on staff; a wild ghast or a ghastling wears none. The
  band's glow is as strong as the light round it is weak, and gone by day. The net shows the four biggest loads, one
  to four copies each.
- The shades go on every ghast tied to the machine playing the jingle and lift away when it ends. The payday snowball
  is four times the size of a thrown one and trails snow, so it can be seen across the yard. A ghast that is being
  ridden does not bob or squash.
- Everything is drawn by a 0.8.3 game; nothing is drawn without Vanilla Backport.

**Paperwork**

- The placard's new notices come after "STAFF ARE NOT LUNCH". Their pictures: a brush on a suspicious block beside a
  struck-out pickaxe in a red ring; the ghast patting the company's standard figure on the head with a tentacle; the
  smiling ghast, an arrow, and a jarred head whose mouth two red arrows push up into a smile. With Vanilla Backport the
  cycle goes on to "NEW STARTERS: DO NOT STARE AT THE NIGHT AUDITOR", "NEW STARTERS: DO NOT FEED THE DEMOLITION CUBE"
  and "DO NOT STAND ON THE CHIEF HAPPINESS OFFICER", then back to the first. Twenty-four notices, twenty-seven with
  Vanilla Backport.
- Form 7-A, the Flight Plan, is in the Staffing chapter after Riding a Host, with Vanilla Backport and Patchouli: the
  fittings, the seats, the Emergency Descent Policy ("there is none"), altitude and snowballs, then Incident 0721: "A
  jar was left on the roof of a ghast overnight. The ghast did not move. Neither did the jar. Both report this as a
  good night. No action required." DOLORES: "Happiness is a job title." The printed handbook has no Form 7-A.
- The Board's two new motions, "a company airship" and "a window seat for every jar", come up only with Vanilla
  Backport; every motion keeps an equal chance of being tabled.
- The memos: the Rideshare, Head in the Clouds, Air Freight, a dried ghast of sad tears, the first hydration, the
  first birth in a Cradle and the first shadowing.

**Advancements**

- Nine new: Commuter, Airmail, Turning That Frown, Graduate Scheme, Head in the Clouds, Headless Aviator, Flight Deck,
  Entourage and Cargo Class. Only Head in the Clouds loads without Vanilla Backport. Eighty-one in all, ninety-one with
  Vanilla Backport.

</details>

## 0.8.2 · The Heritage Department (2026-11-30)

Archaeology joins the company. Brush old ruins for fossils you can spin into DNA, records of the firm that came before Noggin & Sons and sniffer eggs that hatch straight onto the payroll.

Use pottery sherds to label chests and decorate a desk to change its occupant’s mood. Mecha leave finds where they lie. Minecraft 1.21.1 includes archaeology, sherds, decorated pots and sniffer eggs. No extra mod is required.

<img src="docs/images/fossil_brush.gif" width="480" alt="First person in a dug-open trail ruin: a brush works at a block of suspicious gravel among the ruin&#x27;s gravel and terracotta until it turns to plain gravel and two things pop out on top, a pottery sherd and a Fossilised Sample; the label over it reads Fossilised Sample, Sample (Unknown). Estimated age: before the company. Found at: Trail Ruins">

#### New

- **The Fossil Record.** Brush suspicious sand or gravel at a desert well, a desert pyramid, trail ruins or an ocean
  ruin: one time in 15 a **Fossilised Sample** pops out beside the find. A Centrifuge spins it in 12 seconds into a DNA
  Fraction of something that lived there: a husk or a camel from the desert, a sniffer or a turtle from a warm ocean
  ruin, and from trail ruins a land creature your team has not sampled yet. "A sample has arrived from before the
  company. Its employer has not responded to our letters."

  <img src="docs/images/centrifuge_fossil.gif" width="440" alt="The Centrifuge&#x27;s screen: a Fossilised Sample, its tooltip reading Sample (Unknown). Estimated age: before the company. Found at: Desert Well, goes in; the arrow fills green over twelve seconds and a DNA Fraction and an empty glass bottle come out">

- **[REDACTED], filed.** One fossil in 20 is a creature Head Office has no record of: the giant from a desert, the
  illusioner from trail ruins, or, in a world without Vanilla Backport's Mounts of Mayhem content, the zombie horse.
  Read it in the DNA Sequencer and its [REDACTED] cell in the Staff Directory is filed: "Giant: filed by you".

  <img src="docs/images/redacted_filed.gif" width="420" alt="The DNA Sequencer&#x27;s Staff Directory tab: pointed at, the giant&#x27;s black-barred cell reads [REDACTED], Head Office has no record of this creature. On the Sequencer tab a giant&#x27;s DNA Fraction is read by calling twelve bases; back on the Directory, &#x27;Called 12 of 12 bases&#x27; and &#x27;Giant: filed by you&#x27; come up, the cell is now a personnel folder, and pointed at it reads Giant: filed by you, Sampled, Big Boned 10% read, Title: Clerk, Oversized">

- **Two genes from before the company.** **Big Boned**, the giant's: +4 health and 30% more knockback resistance, 10%
  slower. **Mirror Image**, the illusioner's: two images of you stand beside you for 5 seconds and hostiles go for
  them; when they go, you see double for a second. Both are load 4, so hosts and Gene Ports only.

  <img src="docs/images/mirror_image.gif" width="480" alt="Third person behind a Chimera mecha with Mirror Image in a Gene Port: two copies of the machine appear either side of it and burning zombies go for the copies; the copies vanish in a puff and for a second the whole picture is doubled, every edge seen twice, then the zombies turn on the real one">

- **The Previous Tenants.** In trail ruins one brushing in 20, or one dig in 10 by a sniffer host, turns up a
  **Personnel Record (Fragment)**: one of twelve memos of Noggin & Sons (Holdings) Ltd., in liquidation, kept by DORIS,
  the system before DOLORES. Use it to read it. Each one you read becomes a page of the Employee Handbook's new
  appendix, **A Short History of the Company**, filed under Company History. "The Board has voted to dissolve the
  Board. Carried 5 to 4."

  <img src="docs/images/record_appendix.gif" width="560" alt="A Personnel Record is used: the chat reads [Record] DORIS: Fragment 7: The Board has voted to dissolve the Board. Carried 5 to 4., the action bar Filed: Fragment 7. 1 of 12 on record., and Prior Art pops up. The Employee Handbook opens on its new category Company History, whose page begins Appendix: A Short History of the Company; then the entry Noggin &amp; Sons with two pages about the records, then a page Fragment 7 with that line. Fragment 3 is read the same way, and the book opened again shows Fragment 3 and Fragment 7 side by side">

- **Pictogram Filing.** Use a pottery sherd on a Drop-Off you marked with the Clipboard: its picture goes on the face
  you clicked, and the Drop-Off takes that sherd's kind of thing. Miner takes ores and stone, Shelter logs, Angler
  fish, Mourner the company's paperwork, Plenty everything else. On a Sorting card a picture is one of the worker's
  filters, so even an Intern sorts by picture. Sneak and use it with an empty hand to take the sherd back.

  <img src="docs/images/mourner_barrel.gif" width="480" alt="Three barrels with pottery-sherd plaques on their fronts, from left Shelter, Miner and Mourner, a figure with raised arms, and a chest of company paperwork beside them: a lanyarded librarian villager carries Condolence Cards and Performance Reviews from the chest and files them into the Mourner barrel">

- **Zombies can sort.** Zombies, husks, drowned and their kin still cannot read the labels, but they can read
  pictures: they now take a Sorting card that has a pictogram on a Drop-Off, and file only into pictures. Advancement
  **Hieroglyphics**.

  <img src="docs/images/zombie_sort.gif" width="480" alt="Three barrels with pottery-sherd plaques on their fronts and a chest beside them: a zombie in a yellow Hard Hat with a staff lanyard walks between the chest and the barrels, filing coal into the Miner barrel and logs into the Shelter barrel, and the Hieroglyphics advancement pops up">

- **Hatched on Site.** A sniffer egg brushed out of a warm ocean ruin is "Excavated. Provenance: before records
  began." Set it down inside one of your Time Clock sites and the snifflet that hatches is on file at once, on **Work
  Experience**. Hire it within a day of growing up and it starts as an Associate.

  <img src="docs/images/excavated_egg.png" width="510" alt="The tooltip of a sniffer egg brushed out of a warm ocean ruin&#x27;s sand: Sniffer Egg, and in gray, Excavated. Provenance: before records began.">

- **Staff No. 0000.** The first excavated egg to hatch on a site in a world is **Staff No. 0000**: "Joined: before
  records began. Previous employer: unknown." There is only ever one, and at the Board it is always the oldest member.

  <img src="docs/images/staff_zero.gif" width="480" alt="Close up in a small pen on a site: a snifflet hatched from an excavated egg waddles and turns about, and Jade over it reads Sniffer, No. 0000 · Field Office · Work Experience, Bessie (Sniffer), Growing time: 38m 58s">

- **Desk Dressing.** What you put round your staff now counts at dawn. A decorated pot with a sherd of a head's own
  kind within 4 blocks is its family photo: +3, and the head looks at it now and then. A potted plant by a head or a
  Time Clock +2, a potted torchflower +4. Brush a head once a day for +2, and put a flower in your own Team Lead's
  buttonhole for +5. However much you dress a desk, it gains at most +5 a dawn: "Decor is capped at +5. The rest is
  just furniture."

  <img src="docs/images/family_photo.gif" width="440" alt="A cow head in its jar on a plinth, a decorated pot with the Heart sherd beside it: the head looks up at the player, turns aside to the pot for a few seconds, and turns back">

- **The ex on the desk.** Some things cost morale, and penalties are never capped. A Heartbreak sherd on a pot is -3:
  "Someone keeps a picture of their ex on the desk." A potted dead bush is -2. A photo broken with a tool or an arrow
  costs its head 10 at once; by hand it comes away whole.

  <img src="docs/images/heartbreak.gif" width="480" alt="An ocelot head in its jar on a plinth with a decorated pot beside it, the Heartbreak sherd&#x27;s broken heart on every side; the head keeps turning toward the pot. The light changes at dawn and over the jar comes Someone keeps a picture of their ex on the desk.">

- **With Vanilla Backport**, four more: a firefly bush by a Time Clock cheers its Night shift, a potted open eyeblossom
  makes staff work faster and like it less, cinnabar befits a promoted head or a Team Lead, and sulfur smells of eggs
  to everyone but a sulfur cube.

  <img src="docs/images/eyeblossom.gif" width="480" alt="With Vanilla Backport, at night by a lantern: a piglin head in its jar on a plinth, turned toward a potted open eyeblossom beside it. Day comes, and over the jar: It looked at me all night.">

- **Heritage Protection.** The Excavator Scoop and the Drill's 3x3 head now go round suspicious sand and gravel and
  say so: "Skipped 2 suspicious blocks. Those are for a brush." The Drill aimed straight at one refuses, and
  Telekinesis, the Bulwark's lift and the Tractor Beam will not take one: "That is evidence. Brush it where it lies."
  Before, a scooped or drilled one lost its find. They also leave standing the ground a find rests on, so digging
  under one no longer drops it: "Left the ground under a find. That is for a brush." A jar's Manipulator Arm can still
  brush by hand.

  <img src="docs/images/scoop_heritage.gif" width="400" alt="Third person behind a Hopper mecha with an Excavator Scoop sweeping a patch of sand three deep: the sand goes in 3x3 bites, the suspicious gravel and sand stay standing, each on a pillar of the sand under it, while the action bar says Skipped 1 suspicious block. That is for a brush. and then Left the ground under a find. That is for a brush.">

- Seven new memos from DOLORES, and a new Employee Handbook entry, The Fossil Record.

#### Changed

- The Body Printer has a line for a sniffer, "We do not print antiques. Hatch one.", and will not print a fossil
  fraction: "Fossils are for reading. We do not print the extinct."
- A DNA Sequencer read you call yourself is filed in your name, and the Staff Directory says "filed by you".
- Keen Nose bodies sneeze near potted plants as well as flowers.

#### Fixed

- Staff wider than a block, such as a sniffer, stand beside their Time Clock instead of on it.
- A newly placed sniffer head with someone to report gives its Talent Scout report on the first ring, and says "It is a
  snug fit." at a later one.
- A truffle pig's rooting now shows: the jar on its collar dips with each stroke and the soil bursts up.

  <img src="docs/images/truffle_root.gif" width="420" alt="A pig with a sniffer head in a jar on its collar, beside a Time Clock in a fenced meadow: as it roots, the jar dips forward and down with each stroke and clods of dirt spring up round its snout">

#### Updating

- Worlds from 0.8.1 still load with or without Vanilla Backport. For multiplayer, install Vanilla Backport on both sides or leave it off both.
- **0.8.2 client, 0.8.1 server.** You can connect. A sherd still opens a Drop-Off, heads ignore photos, and the Scoop and Drill still dig up suspicious blocks, finds and all.
- **0.8.1 client, 0.8.2 server.** You get “Connection Lost”. The server has new items and a new creature, the Mirror Image’s decoy. Update both sides.
- Archaeology works without Vanilla Backport. Only Desk Dressing's firefly bush, open eyeblossom, cinnabar and sulfur
  need it.

<details><summary>Full details</summary>

**The Fossil Record**

| Where it was brushed | What the fossil was | One in 20 |
|---|---|---|
| Desert well, desert pyramid | a husk, a camel or a rabbit | the giant |
| Trail ruins | a land creature your team has not sampled (any, once you have them all) | the illusioner; without Mounts of Mayhem, half the time the zombie horse |
| Warm ocean ruins | a sniffer, a turtle or a dolphin | - |
| Cold ocean ruins | a drowned, a cod or a squid | - |

- Only the game's own six archaeology sites give fossils, and only from the game's own brushing: the sample drops beside
  the find, never instead of it. A block placed by hand, or one whose find was rolled before 0.8.2, gives nothing
  extra. Its tooltip: "Sample (Unknown). Estimated age: before the company." and where it was found.
- The spin: 12 seconds and 3,000 FE, a DNA Fraction of quality 30 to 50 marked with its site, and the glass bottle
  back. The fraction is chosen as the spin starts and kept while it spins. The Centrifuge works for whoever last opened
  it (fed by a hopper, for whoever brushed the fossil out), and **Carbon Dated** goes to every member of that team
  online. A Blood Sample spins as before.
- A giant's fraction read brings "Big Boned. Found in a desert well. HR does not know how it fitted." Filing any
  [REDACTED] creature earns the hidden **Off the Books**. A filed giant or illusioner shows a personnel folder (the
  game has no spawn egg for either); the zombie horse shows its egg. A zombie horse still carries no gene.
- A syringe used on a Fossilised Sample, in the other hand or dropped on it in your inventory: "It gave blood a very
  long time ago."
- A read you call at the Sequencer is filed in your name; an auto-read is still filed by the machine.

**The two genes** (ninety-one in all)

| Gene | Carried by | Load | What it does | Cost |
|---|---|---|---|---|
| **Big Boned** | giant | 4 | +4 health and 30% more knockback resistance (70% of that on a host) | 10% slower. "Doors are a problem: you duck." |
| **Mirror Image** | illusioner | 4, active | two images of you, your size and in your pose, stand either side for 5 s; hostiles within 24 that were after you go for them instead, and one that is touched vanishes in a puff; 12 s cooldown | you see double for a second when they go |

**The Previous Tenants**

- A record found is one its finder has not read yet, while there is one. Reading it puts "[Record] DORIS: Fragment 7:
  ..." in chat with a page turn and "Filed: Fragment 7. 3 of 12 on record." on the action bar; the record is never
  used up. Again: "Fragment 7 is already on file. Duplicates are paper." Each player's reading is their own, kept
  through death.
- DOLORES on the first: "This record predates me. Please file it under Not Our Problem."; on all twelve: "I have read
  DORIS's file. I would like it noted that I am nothing like DORIS." and **Company History**. Finding or reading a
  record earns **Prior Art**.
- With Patchouli, the appendix (entry Noggin & Sons) opens with two pages and then shows each fragment as you read it.
  The printed handbook has the two opening pages only: "A printed handbook cannot grow: keep the paper."
- A sniffer host's dig counts anywhere inside a trail ruin's bounds, which reach the grass over a buried one.

**Pictogram Filing**

- The 23 pictures: Miner (ores, raw metal, coal and stone), Sheaf (crops and seeds), Shelter (logs, planks and
  saplings), Snort (flowers, ancient seeds and other plants), Skull (mob drops), Danger (gunpowder, TNT and fire
  charges), Archer (bows, crossbows and arrows), Blade (swords and axes), Scrape (pickaxes, shovels, hoes, shears and
  brushes), Arms Up (armour), Brewer (potions and what goes in them), Burn (anything that burns in a furnace), Heart
  (food), Heartbreak (food nobody wants), Angler (fish), Prize (gems and gold), Explorer (maps, compasses and clocks),
  Flow (buckets, full or empty), Guster (wind charges and breeze rods), Howl (bones and meat, for the pets), Friend
  (the payroll: anything staff are paid in), Mourner (Condolence Cards, Notices of Separation and Performance Reviews),
  Plenty (everything else). Each is an item tag, `#headinajar:pictogram/<name>`, and the sherds are matched to them in
  the data map `headinajar:pictogram`, so a data pack can change either.
- A Drop-Off counts as marked when it is on a Clipboard or Job Card you carry, on a card in the rack of your Time Clock,
  or on a card one of its staff holds. One picture a container: "One pictogram a container. Take the old one off
  first." Taken back: "Pictogram taken down. The container is illiterate again." A broken container drops its sherd.
  Refusals: "Pictograms go on marked Drop-Offs. Mark it with the Clipboard first." (only while you carry a Clipboard or
  card, or stand in a site of yours; otherwise the chest just opens), "A brick is not a pictogram. It is a brick.",
  "That container isn't yours to label. Ask its owner." Memo, once: "The filing system now uses pictures. Staff who
  cannot read are delighted. Staff who can read are not consulted."
- A picture is the first of a Drop-Off's filters; the written ones follow as the grade allows. An item two pictures
  take goes to the one nearer the Pick-Up. A Disengaged worker's misfile goes into the wrong picture, where you can see
  it. A Drop-Off with no picture sorts exactly as before.
- Staff who cannot read never fill a Drop-Off whose only label is written; an unlabelled one is open to them. A card
  with no picture still gets "Zombies cannot read the labels. Give Sorting to someone else." **Hieroglyphics** goes to
  the employer when one of them files into a picture.

**Hatched on Site and Staff No. 0000**

- The egg hatches when the game says (20 minutes, 10 on moss); the site is the one it is in when it hatches. Off site
  it hatches as it always did, with no file. Its file reads "Hatched on site, day 12." Jade shows "No. 0042 · Field
  Office · Work Experience", and the Staff Lanyard still says "Child labour is against company policy. Come back when
  it's grown." The snifflet grows up in 40 minutes; hired within a day of that: "Work Experience complete, day 15.
  Joined as an Associate."; later, an Intern.
- Eggs your own sniffers lay, hatched on a site, get the same file, without the excavated mark. Only an excavated egg
  can be No. 0000.
- No. 0000 brings a memo: "Staff No. 0000 has been entered in the register. HR did not issue this number. HR would
  like to know who did." Its file card says it joined "Before records began". When it dies its employer is told "There
  was only ever one.", and the number is never given out again. **Before Records Began**: hatch any excavated egg on
  a site of yours.

**Desk Dressing**

| What | Where | At dawn |
|---|---|---|
| A family photo: a decorated pot with a sherd of the head's kind (Snort for sniffers, Howl wolves, Archer or Skull skeletons, strays and bogged, Danger creepers, Guster breezes, Angler fish, Friend villagers, Heart anyone) | within 4 of a placed head | +3, one photo a head |
| A Heartbreak sherd on any face of the pot | within 4 of a placed head | -3 |
| A potted plant | within 4 of a placed head or a Time Clock | +2; a potted torchflower +4 instead ("An ancient specimen."); one plant counts |
| A potted dead bush | the same | -2, "Facilities has been informed." |
| A brush on a placed head | once a day, one point of the brush's wear | +2, "Dusted. It appreciates the attention." |
| A small flower on your own Team Lead | once a day, worn on its badge until dawn | +5 |
| With Vanilla Backport: a firefly bush | within 8 of a Time Clock, its fireflies showing (light 13 or less) during the Night shift | +2 to the Night shift: "The night shift likes the fireflies. It is the only thing it likes." |
| With Vanilla Backport: a potted open eyeblossom | within 2 of a head or 8 of a Time Clock | staff it watches work 1.2 times as fast, and lose 3: "It looked at me all night." |
| With Vanilla Backport: polished cinnabar, cinnabar bricks or chiseled cinnabar | within 4 of a head that has been promoted, or a Team Lead at its clock | +2, "Befitting." |
| With Vanilla Backport: sulfur or potent sulfur | within 4 | -2, "It smells of eggs."; a sulfur cube +2, "It smells of home." |

- The bonuses add up to at most +5 a dawn; the penalties always count in full. The eyeblossom's speed is not dressing.
- A photo broken with a tool or a projectile (by hand, or with Silk Touch, it comes away whole) costs the head it was
  for 10 at once: "Someone broke Bessie's photo. Bessie has noticed. Bessie will remember."
- The brush on anything else: a trophy "Dusted. Trophies appreciate nothing."; a host "Groomed. It still rots."; a
  mecha or a Utility Shell "Brushing is not repair. It does count as care."; your own headless body "The deceased has
  been tidied." A second time the same day: "Already dusted today. Any more would be polishing." A lanyarded armadillo
  still gives its scute.
- The buttonhole: "Buttonhole for Bessie: Poppy. It has been told it looks nice." Again: "It has a flower today." Your
  staff below Team Lead: "Buttonholes are for Team Leads. Bessie has been told to aspire." At its Promotion the flower
  goes up with the confetti.
- The eyeblossom's memo, the first time: "A plant is supervising your staff. They work faster and like it less. This
  is management."
- Advancements: **Family Values** (give a head a family photo) and **Green Fingers** (cheer a head up with a potted
  torchflower).

**Heritage Protection**

- The Drill's 3x3 head is the one from Torque 50% up. The skipped line comes once a press, however long it is held;
  the Drill aimed at one says "That is a find. Brush it where it lies."
- A suspicious block falls when the block under it goes, and a fallen one keeps no find. So the block a find rests on,
  and any sand or gravel between them, counts as part of it: the Scoop and the 3x3 head go round it, and the Drill aimed
  at it, the Tractor Beam, the Bulwark and Telekinesis refuse it: "That is holding up a find. Brush the find first."

**Advancements**

- Seven new: Carbon Dated, Prior Art, Company History, Hieroglyphics, Before Records Began, Family Values and Green
  Fingers. Eighty in all, eighty-two with Vanilla Backport.

</details>

## 0.8.1 · The Sniffer Division (2026-11-29)

The sniffer goes to work. Ride one as a host, hire one to dig for seeds or give its head a place on a turret or the Board. Minecraft 1.21.1 already includes sniffers, their eggs, torchflowers and pitchers. No extra mod is required.

#### New

- **The sniffer host.** Saw a sniffer at half health and ride it as a jar. From 25% sync its Keen Nose is yours:
  suspicious sand and gravel puff for you. At 50%, **Dig**: it lowers its front and digs where its nose is, as a wild
  sniffer does, and up comes a torchflower seed or a pitcher pod, while the saline in your jar clouds with every sniff.
  It remembers where it dug. At 75%, **Scent**: every suspicious block and sniffer egg within 32 blocks is outlined
  for you alone.

  <img src="docs/images/scent.gif" width="480" alt="At sunset in a spruce forest, from behind a jar riding a sniffer host: it walks a few steps and stops, then pale yellow outlines of buried suspicious blocks appear in the ground to its left, seen through the earth; the view moves into the jar, and the outlines show past the sniffer's green back.">

- **A sniffer dog at last.** A sniffer head on a Turret Pedestal smells hostiles within 12 blocks through walls,
  invisible ones too, and makes them glow for everyone. It never smells players: "It does not smell colleagues. HR has
  asked it not to." A hired sniffer on a Security card, or on your Whistle detail, does the same every 10 seconds and
  points its nose; it never fights, and your guards go for what it pointed at first.

  <img src="docs/images/sniffer_turret.gif" width="480" alt="At dusk, walking up to a sniffer head in a jar on a Turret Pedestal in front of a stone wall: an invisible zombie behind the wall shows through the stone as a glowing white outline, and as the invisible walker comes near, a line over the jar says Hfff. It does not smell colleagues. HR has asked it not to.">

- **The Talent Scout.** A fed sniffer head turns to the nearest creature your Staff Directory has no stamp for, within
  16 blocks. Ring it: "Unfiled: Fox, 10 blocks north." At dawn it files a shortlist. Hire what it pointed at within 5
  minutes and it starts at 60 morale instead of 50.
- **The Head Gardener.** The sniffer head's dawn find goes into a chest touching its plinth, or it plants it on empty
  farmland nearby. Seven happy dawns in a row: "It found a photograph of its grandmother."
- **Survey.** A new Job Card for the one member of staff with a nose. Mark up to 16 by 16 of grass, dirt, moss or mud
  and a Drop-Off: a hired sniffer digs there as a wild one does, once every 8 minutes, never twice in the same spot,
  and carries each find to the Drop-Off.
- **Truffle Season.** A sniffer head seconded onto a pig reads the Survey card too and roots for it; from 50% team sync
  it finds twice as often.
- **Seniority.** A sniffer head on the Board breaks tied votes: "Carried on the casting vote of the oldest member." It
  tables two motions of its own, and a tie on "unionise" that it carries really walks a site out.
- **Ancient Stock.** Torchflower seeds and pitcher pods go in the Gene Splicer's catalyst slot; a pitcher pod is
  heirloom stock, and makes rare mutations twice as likely. Farmers now plant pitcher pods as well as torchflowers.
- Seven new remarks from DOLORES for sniffer heads and sniffer bodies, and a sniffer body on secondment carries three
  stacks.

#### Fixed

- The Portuguese Directory shows its title beside the count again.
- A discontinued head's tooltip no longer files it under General Staff: it says "Discontinued line".
- A jar sitting on dropped items says "No hands to pick that up." once for each item, not over and over.
- Staff wider than a block no longer stop short of a spot beside a chest and give up: "Can't get there. Moving on."
- The pig host's Rooting outlines stay on screen with the HUD hidden (F1), as Scent's do.

#### Updating

- Worlds from 0.8.0 still load. Clients and servers on 0.8.0 and 0.8.1 can connect in either direction if both have Vanilla Backport or both omit it. **Dig**, **Scent** and the **Survey** job require 0.8.1 on both sides.

<details><summary>Full details</summary>

**The sniffer host**

| Sync | What you get |
|---|---|
| 25% | Keen Nose: suspicious sand and gravel within 12 blocks puff for you every 2 seconds |
| 50% | Dig, 2 minutes (1 at 100% sync): the block under its nose, 2.25 blocks ahead, if it is grass, dirt, podzol, moss, mud or (with Vanilla Backport) pale moss. The find comes 6 seconds in, the dig ends at 8 and it rises for 2; it stands still meanwhile and your jar goes down with its front |
| 75% | Scent, 30 seconds: suspicious blocks and sniffer eggs within 32 outlined for 10 seconds and counted |

- Dig uses the game's own sniffer dig and its own memory: a sniffer remembers its last 20 dug spots and the newest,
  host or wild, and the memory is saved with it. Refusals: "Sniffers dig soil: grass, dirt, moss or mud. Look at some."
  / "Sand is for the brush, not the nose." / "It remembers digging there. Try fresh ground." / "Too wet to dig. Get out
  of the water." / "Land first. It digs from the ground."
- The first ride brings a memo ("Sniffers are an endangered species. This one is now a company vehicle. Please drive
  it gently."). Advancements: Nose to the Grindstone (dig up a seed), and a hidden one at 100% sync. Cold blood, rots
  2% a minute, 20 FE/t on the Treadmill as before.

**Sniffers on watch**

- At a Turret Pedestal the head alarms on the nearer of what it sees within 16 and what it smells within 12; the
  comparator reads 15 while it is alarmed. The first hostile it finds without seeing it sends a memo ("Your sniffer
  has found an intruder behind a wall. It cannot tell you which wall. It has pointed.") and the advancement Nose for
  Trouble.
- On Security or a Whistle detail a sniffer sniffs every 10 seconds within 12 blocks; the nearest hostile glows for 5
  seconds and is marked, and the sniffer raises its nose at it. A seconded sniffer head keeps the same post on any body.

**The Talent Scout and the Head Gardener**

- The Scout sniffs every 30 seconds (24 when Engaged, a minute when Disengaged: "I could smell potential. I have
  stopped."). Nothing new: "Nothing new within 16. I have smelled everyone." A creature on no file: "Something here is
  not on any file." The dawn shortlist names one species the Directory lacks with its "Found near" hint. A scouted hire
  gets "Scouted by Bessie (Sniffer)" on its file and the advancement Scouted.
- The Gardener plants on empty farmland within 4 blocks across, from 2 below to 1 above its plinth; the first time:
  "It planted it. Facilities did not ask." and a memo. Everything it finds carries "Found by Bessie, No. 0042." Seven
  Engaged dawns in a row give one Snort Pottery Sherd, then the count starts again. Hidden advancement Self-Funding: pay
  a sniffer head its wage with a seed it found.

**Survey and Truffle Season**

- The Clipboard prints a Survey card only for an area of soil with a Drop-Off on a site with a nose on its roster:
  "Nobody here can read a Survey card. It takes a nose." / "Nothing here to survey. Mark grass, dirt, moss or mud." /
  "A survey needs a Drop-Off for the finds." Given by hand to anyone else: "Only a nose can read a Survey card."; a
  sniffer head on a body other than a pig: "The nose is willing. Only a pig body roots for it."
- A delivered find is a task, and so is every 10 minutes on the card. Its Review: "Strengths: thorough, very old.
  Areas for growth: speed." Memo, once: "Your sniffer is surveying. Everything it finds is company property.
  Everything it finds is a seed." Advancement Field Work.
- A truffle pig roots every 8 minutes, every 4 from 50% team sync, and keeps its own 20-spot memory. DOLORES: "The pig
  has found its calling. The calling is the sniffer's." Advancement Truffle Season.
- Pairings, once each: a sniffer head on a wolf ("It is finally a sniffer dog."), a camel, a chicken; a zombie
  ("Logistics has bought a very old van."), villager, skeleton or warden head on a sniffer body.

**The Board**

- With a sniffer head seated, a tie is decided by its casting vote (the lowest staff number, if there are two): "Not
  carried. The oldest member abstained from progress." when it goes against. Its motions: "a heritage listing for the
  moss" and "restore the old gardens", which it always backs.

**Ancient Stock**

- Torchflower seed +8 stability, pitcher pod +8 and heirloom: rare mutations at injection go from 8% to 16%. The
  cassette says "Catalyst: heirloom stock."

</details>

## 0.8.0 · The Supplier Contract (2026-11-28)

Vanilla Backport brings creatures from newer Minecraft versions to 1.21.1. Head Office calls this optional mod “the supplier”. Install it to give each new arrival a file of its own.

<img src="docs/images/new_arrivals_jars.png" width="560" alt="Eight Life Support Jars on grass, each with a new creature's head floating in green saline: a creaking's bark head with orange eyes, a copper golem's head with its antenna, a nautilus and a zombie nautilus with their tentacles, a camel husk's head and neck, a parched skull, a happy ghast's smiling face in an Executive jar and a whole sulfur cube in a Reinforced jar">

#### New

- **Eight new arrivals on file.** With the supplier installed, the creaking, happy ghast, copper golem, nautilus,
  zombie nautilus, camel husk, parched and sulfur cube each have a title, a department, a blood type, the right jar
  and their own refusals. The happy ghast's head needs an Executive jar, as its sad cousin's does; the sulfur cube is
  all head and goes in a Reinforced jar.
- **Hosts for seven of them.** Saw one at half health and a jar sits on its neck: the jar now sits on top of the happy
  ghast instead of sinking into it.

  <img src="docs/images/new_arrivals_hosts.png" width="560" alt="Five headless host bodies on grass, each with a jar on its neck and a zombie head in the jar: a copper golem, a nautilus standing on its shell, a camel husk, a parched skeleton and a creaking">

- **Hiring.** The Staff Lanyard takes the happy ghast, copper golem, nautilus, zombie nautilus, camel husk and parched,
  each with its own wage. A creaking answers to its heart ("Already employed by its heart."), and a mount with a
  rider already works for the rider.
- **New Arrivals in the Directory.** The DNA Sequencer's Directory gains a last row for them, and a hidden
  advancement, New Starters, for sampling every one. The Complete Census stays at 77, so a finished Directory stays
  finished.
- **Copper chests and shelves are containers to staff.** Mark them with the Clipboard as Pick-Ups or Drop-Offs; hauling
  and sorting use them like any chest.

  <img src="docs/images/copper_hauler.gif" width="420" alt="A hired copper golem named Trevor walks from a copper chest on the left to an oak shelf on the right and back, past a Time Clock standing behind them: first an apple appears on the shelf, then a loaf of bread">

- **The Unseating Policy.** A charging spear knocks riders off. A jar on a host comes off beside the body with one knock
  on the glass, and the body keeps standing. Mecha pilots, the Lunk, the Passenger Pod and Neural Sockets hold. A
  server value turns it off for hosts.

  <img src="docs/images/unseating.gif" width="420" alt="Third person behind a jar riding a headless cow at a gallop across grass toward a zombie horseman in an iron helmet with a spear; the spear strikes, the picture breaks into static for a moment and the jar falls into the grass beside the cow, which keeps standing while the horseman rides past; then the jar's own view from the grass, looking up at the headless cow named Bessie">

- **Discontinued models.** Open a world without the supplier and the heads of its creatures are kept, not lost: they
  say "Discontinued model", cannot be placed, and come back when the supplier does. Staff that vanished with it are
  listed in one memo.
- `/headoffice status` lists the new arrivals on file, or "none. The supplier has not delivered."

#### Updating

- Worlds from 0.7.2 still load. Without Vanilla Backport, gameplay stays the same as in 0.7.2. Clients and servers on 0.7.2 and 0.8.0 can connect in either direction if both have Vanilla Backport or both omit it.
- Vanilla Backport 1.2.2 (with its Platform library) is the version tested. It is never required.

<details><summary>Full details</summary>

**The new arrivals**

| Creature | Title | Department | Blood | Jar |
|---|---|---|---|---|
| Creaking | Night Auditor | The Competition | Sap (drawn with the Oil Tap) | Life Support Jar |
| Happy ghast | Chief Happiness Officer | Logistics | Warm | Executive |
| Copper golem | Records Clerk | Logistics | Oil | Life Support Jar |
| Nautilus | Diving Officer | Marine Division | Cold | Life Support Jar |
| Zombie nautilus | Salvage | Marine Division | Grave | Life Support Jar |
| Camel husk | Desert Operations | Logistics | Grave | Life Support Jar |
| Parched | Compliance (Desert) | Night Shift | Marrow | Life Support Jar |
| Sulfur cube | Containment | Facilities | Brimstone | Reinforced (all head) |

- Wages: a resin clump (creaking), a snowball (happy ghast), a copper nugget (copper golem), any fish (nautilus), two
  rotten flesh (zombie nautilus), a rabbit's foot (camel husk), a bone (parched). The sulfur cube is not hired yet:
  "HR has no job description for a Sulfur Cube yet."
- Babies (the ghastling, a small cube) get the child-labour line. A ridden mount: "Already employed by Husk."
- The parched's head shoots Weakness arrows on a Turret Pedestal; the zombie nautilus's bites.
- New desk rivals and colleagues: the Night Auditor and the Grief Counsellor (-5 morale within 4 blocks), the two
  copper golems if Friends & Foes is also installed ("There are now two copper golem departments. A merger is under
  review. Neither department has been told."), the Chief Happiness Officer and the Sleep Auditor (+2 within 8).
- A staff row can now name its head's Cerebral Array rate, turret attack and Neural Socket program; every existing
  creature's numbers are unchanged.
- At the machines: Embalming Fluid and Neural Lace refuse creaking and camel husk bodies; honeycomb waxes a copper
  golem host as the game does and is refused elsewhere ("Honeycomb is for copper. HR has had to say this more than
  once."); the Body Locker refuses a happy ghast and a creaking bound to its heart, and a stored copper golem stops
  weathering; the Galvanic Pile refuses resin, the Saline Mixer a dried ghast, the Charging Dock copper blocks; the
  Cerebral Array refuses a copper golem statue ("Statues do not attend meetings. They have been to enough."); a mecha
  refuses copper parts, harnesses and nautilus armour; a jarred head will not go in a bundle ("A colleague is not
  luggage. Carry it by hand, like a professional."), and still goes in a shulker box.
- Exit Interview reasons: "dried out" (a nautilus), "its heart was broken" and "wandered too far from its heart" (a
  creaking), "retired in place" (a copper golem that became a statue).
- The Unseating Policy, line by line: a mecha pilot, "Restraint held. The lance has been noted."; a hosted jar,
  "Unseated by Zombie's Iron Spear. Bessie is where you left her." and a first memo with where it happened (the charge
  that takes the jar passes over the body under it, so Bessie is still there); a Rover or
  Spider Walker, "Unseated. The Rover kept going for a bit."; the Lunk, "The Lunk does not do falling over."; the
  Passenger Pod, "The pod is glazed. Passengers stay in."; a Neural Socket, "The clamps held. Please stop stabbing the
  switchboard."; a secondee's head, "The collar holds. Secondees are bolted on."; a patient lanced out of the Separation
  Chair before the cut has the procedure called off. Hidden advancement: Relieved of Your Post. Server value
  `combat.lanceUnseatsHosts` (default true).
- Every stored creature record (jarred heads, the Body Locker, the Assembly Gantry, the company shuttle, the Time Clock's
  arrivals) is now stamped with the game version it was saved in, ready for a future Minecraft version. Records from
  0.7.2 are read exactly as before.
- A placed head of a creature that is no longer installed draws an empty jar; Jade says "On leave."

</details>

## 0.7.2 · The moments (2026-11-22)

Staff earn promotions by completing tasks and attending a Performance Review. They can join the Board in a short ceremony, file grievances over neglect and go on strike when it affects the whole site.

#### New

- **Grades.** Site staff climb by tasks: Intern, Associate at 50, Senior Associate at 300, Team Lead at 1,000. Higher
  grades work faster, Senior Associates and Team Leads carry half again, and a Team Lead makes staff within 8 blocks
  work 10% faster. The badge shows it: brass stripes, a gold card for a Team Lead, and a small navy tie.
- **The Performance Review.** A grade takes effect only when someone presses **Review** on the Time Clock's Roster:
  one Paper becomes a slip with the tasks, the days unpaid, strengths ("punctual, warm"), areas for growth ("hands")
  and a rating. Once a day, +5 morale, and a review can skip grades.
- **Promotion to the Board.** Hold an empty jar in your off hand and use the Surgical Saw on your own Team Lead. In
  eight seconds DOLORES makes the offer aloud, your staff turn to watch, the candidate nods, confetti falls, the jingle
  plays, and you keep both halves: the head, and the body standing as a host already half synced to you.

  <img src="docs/images/promotion.gif" width="420" alt="First person, a Surgical Saw in hand and an empty jar in the off hand, at a work site with a llama, a chest and a Time Clock: a working cow with a gold-edged staff badge turns round to face the camera and nods, teal and gold confetti bursts over its head and flutters down past its face, its head flies out of its neck toward the camera and into the jar in a white puff, and the headless body stays standing beside the llama">

- **Promoted heads make half again** at a Cerebral Array (a cow 15, a villager 60, an evoker 180), three to an Array.
- **Grievances.** Staff under 15 morale at two dawns running file Form 66-G: a stamp, a sigh, and they turn to face
  the wall and stop work until their morale is back to 40. A cake does it nicely, and living staff now take cake too.
- **Strikes.** A neglected site walks out at dawn: a ring of picket signs round a red-lit Time Clock, chanting. The
  Union Rep in a red rosette has the demands: back pay in the Pay Drawer, then a cake. Never in a world's first week.

  <img src="docs/images/strike.gif" width="420" alt="First person behind the Union Rep, a villager holding up a WARMER BROTH sign in a ring of striking staff round a Time Clock with a red lens and a card on its bell; a cow with MOO, a sheep with THE JAR IS NOT AN OFFICE and a llama with FAIR WAGES strapped to their backs; the ring chants, the signs bob and &quot;Warmer broth now!&quot; floats over the Rep; then a cake from the player's hand, green sparkles, every sign comes down and the staff leave the ring for work, a zombie in a Hard Hat walking past the camera">

- **The Board's "unionise" motion** now does something, when it honestly carries near a site that already meets
  the strike test: the staff walk out at once.
- **The Spider Walker's legs find their own footing.** Each foot reaches for the block under it, up walls and down
  steps, and lands with a metal thump.

  <img src="docs/images/spider_walker_legs.gif" width="420" alt="Side by side, the same Spider Walker run before (left) and after (right): it walks up to a stone wall, climbs its face and over the top, and goes down a flight of stone steps onto a stone floor; on the left the legs swing in a fixed rhythm whatever is under them, on the right each foot reaches for the block beneath it, the legs fold up the wall and step down the stairs one by one">

- The project README is now [available in Brazilian Portuguese](README.pt-BR.md).
- Seven advancements, five memos, three handbook entries and two Safety Placard notices ("STRIKES WILL BE MET WITH
  CAKE", "CAKE RESOLVES MOST GRIEVANCES").

#### Changed

- **Sorting cards printed from 0.7.2** can name up to 9 items a Drop-Off, as many as the worker's grade can read.
  Cards printed before keep working as they did.

#### Fixed

- **Portuguese text:** Away Day no longer shares Orientation Day's name, the Hopper's ejection letter and the Body
  Locker's lines agree in gender, the Collar Cam has one name, and the company is Noggin & Sons everywhere.
- **Portuguese Safety Placards 0, 2, 3, 4 and 6** no longer run off their boards.
- **The Spider Walker** no longer crashes into the walls and stairs it climbs: a shell crashes only into what it can
  neither step up nor climb.

#### Updating

- A 0.7.2 game can join a 0.7.1 server; a 0.7.1 game cannot join a 0.7.2 server. Update both.
- Staff hired before 0.7.2 start as Interns and keep their completed tasks. A long-serving employee may show “Review due” on day one.

<details><summary>Full details</summary>

**Grades**

| Grade | Tasks | Work speed | Filters a stop | Carry | Wage |
|---|---|---|---|---|---|
| Intern | 0 | x1.0 | 1 | as its species | x1 |
| Associate | 50 | x1.1 | 3 | as its species | x1 |
| Senior Associate | 300 | x1.2 | 6 | half again | x1 |
| Team Lead | 1,000 | x1.3 | 9 | half again | x2 |

- A task is a haul trip, 8 crops or 4 animals, a hostile seen off or an hour on guard. Tasks counted since 0.7.0
  count.
- The Team Lead's 10% is for staff of the same site within 8 blocks, and two Team Leads do not add up.
- A worker due a review keeps working at its old grade and says "Still waiting on that review." now and then.
- Carrying half again is for hauling and sorting.

**The Review**
- The employer or someone they trust presses it, with the worker loaded and on that clock, once a day.
- The rating: "Placed on a Performance Plan" if it filed a grievance since its last review; else "Exceeds
  Expectations" at 100 tasks or more and Engaged, "Meets Expectations" at 25 or more, else "Needs Improvement". A
  review with nothing since the last still prints: "HR appreciates the effort."
- The Roster shows each worker's grade beside its name and "Review due" in its status; Review and Promote are the two
  small buttons on its row.

**Promotion to the Board**
- Only your own Team Lead, with an empty jar big enough for its head. Never a creature with a vanilla name tag, a
  boss, another player's staff (trusted players may review, not promote), and never during a strike.
- The candidate cannot be hurt during the ceremony ("HR has asked for quiet.").
- Never while a Separation Chair within 32 blocks is operating. A chair that starts during the ceremony stops it before
  the cut with nothing spent ("The Board will reconvene. Nothing was spent."), or silences what is left of it after.
- Walking more than 16 blocks away, or the candidate unloading or dying, stops it the same way.
- The head keeps its file, grade and tasks, with "Promoted to the Board" on its history. The body keeps no file: it is
  a plain host at 50% sync or more with the handshake done ("%s's body remembers its training."). The lanyard and a
  Hard Hat come back to you.
- A creature that is all head (a slime, a bee) goes to the Board whole: "There is no body to keep."
- A seconded Team Lead: press **Promote** on its Roster row within 8 blocks of the clock. It walks to the clock, the
  same ceremony plays there, and the collar unclips the jar into your hands; the body stays with the empty collar.
- At a Cerebral Array the first three promoted heads make 1.5 times their species' rate; a promoted head counts as one
  head toward a Board Meeting.

**Grievances**
- Site staff turn to the nearest wall within 4 blocks and stand; a head on a plinth turns away and stops turning to
  people. It ends at 40 morale: "Grievance withdrawn. Form 66-G has been shredded."
- A cake on a living member of staff: +40 morale, once a day.
- An Employee Mount's villager has its grievance on file after three days unpaid (it already faced the wall), and it
  is withdrawn when it is paid. Its bonus and complaints are as they were.
- With morale switched off there are no grievances and no strikes.

**Strikes**
- The test, at each Time Clock's dawn: half or more of the staff that can strike (two at least) under 40 morale, or
  any two unpaid two dawns running. Interns, wolves and Nitwits never strike.
- Strikers stand in a ring 3 to 5 blocks from the clock, never inside a block and never breaking anything; they hurt
  nobody. Bipeds hold their signs, four-legged staff wear them on their backs, secondees have them taped to the jar.
- A chant every 20 seconds, in each striker's own voice, while no Separation Chair near by is operating.
- Back pay: each striker's wage for every dawn it went unpaid, up to 7. Pay it into the Pay Drawer, then use a cake on
  the Rep: "Terms agreed. Back pay settled. There will be cake." Everyone goes back at 50 morale.
- A cake without the back pay is eaten anyway: "A pizza party is not a pay rise."
- Left alone for three loaded days, it collapses: everyone at 20. No new strike at that clock for three days.
- While it lasts the site hires nobody, takes no cards, and strikers cannot be let go, whistled, recalled or promoted.
  An Employee Mount on the site turns to the wall in solidarity ("Dental now.").
- The Board: when a vote on "unionise" really carries, every clock within 48 blocks of the Array whose site meets the
  test walks out, and the vote's line gives the real count.

**Also**
- New server values: `staff.promotion`, `staff.promotedArrayCap`, `staff.promotedArrayBonus`, `staff.strikes`,
  `staff.boardUnionises`.
- Advancements: Constructive Feedback, Middle Management, Promoted to the Board, Let Them Eat Cake, Industrial Action,
  Collective Bargaining, Pizza Party (hidden).
- New sounds: "Staff chants", "Union Rep accepts terms", "Staff files a grievance", the Spider Walker's foot thump, and
  DOLORES's two ceremony lines in English and Portuguese. Nobody has listened to the chant, the cheer or the stamp in
  the game yet.

</details>

## 0.7.1 · Secondment (2026-11-21)

Fit a Secondment Collar to a headless body, then attach a Jarred Head. The new employee brings the head’s skills to work in the borrowed body.

#### New

- **The Secondment Collar.** With hands, **Use** it on a host, then **Use** a Jarred Head on the collared host. The
  jar twists on, the body mumbles in the head's voice, and the pair works for you under the head's own file. "One
  head per body. HR is very clear."
- **Head is skills, body is hardware.** The head brings its jobs, wage, temper and turret post; the body brings its
  movement, hands, carry, health and habits (a zombie body burns by day).

  <img src="docs/images/secondment_climb.gif" width="420" alt="From beside a six-block stone-brick wall, a headless spider with a skeleton head in a jar on its brass collar climbs the wall's face to the top and stands on it, shooting arrows down at a creeper walking across the grass below; the creeper flashes red at each hit as it comes on toward the camera">

- **Team sync.** The pair grows into each other with work: at 25% the body's traits, at 50% its Ability, at 75% its
  Secondary, at 100% faster work and the Team Spirit advancement.
- **Broth.** The collar's canister needs broth. Staff top it up at each punch-in from the Time Clock's new
  **Broth tank**, seen on the clock's new **Broth** tab.
- **The Redundancy Package.** When the body dies, the head floats down under a tiny gold canopy and lands as a placed
  Jarred Head with its file and grade, and DOLORES regrets the loss of the body.

  <img src="docs/images/redundancy_package.gif" width="420" alt="A headless ravager with a zombie head in a jar on its collar stands on a stone ledge six blocks up beside its employer; struck, it falls, and the jar shoots up from its neck under a small gold canopy, drifts down the face of the ledge and lands at its foot as a placed jarred head, the canopy folding beside it; then Jade on the placed head shows its file: Jarred Head, Title: Clerk, No. 0002, Night Shift, Dev's staff, Nigel (Zombie)">

- **Sixteen famous pairings.** DOLORES remarks on each once: "Security has taken the stairs. All of them."
- Three advancements, one memo, a handbook entry, Jade lines for a secondee and the server value `staff.secondment`.

#### Fixed

- **The brass collar under a hosted jar** sampled the wrong rows of its sheet, so its back, side walls and one lug
  could be missing.
- **Swimming staff punch in from the water.** A squid on staff never reached its clock; now it punches from the
  water within reach of it, and a clock with no water by it is told so.
- **Climbing staff stay on top of a wall.** A spider stepping onto a stop at a wall's edge let go and fell.
- **Headless drowned, strays and sheep** no longer show their overlay's or wool's head above the neck.

#### Updating

- A 0.7.1 game can join a 0.7.0 server; a 0.7.0 game cannot join a 0.7.1 server. Update both.

<details><summary>Full details</summary>

**Fitting the collar**
- The body braces as the jar twists on, and the head's mind drives the body as a member of your staff under its own
  file. It finds a Time Clock of yours and works its Job Card.
- Collars, heads and the rest are refused in the book's order, each with its line ("One head per body. HR is very
  clear.").
- A host that refuses shakes its whole body; a seated head shakes in its jar. A head used on a creature that still
  has its own is refused too.

**Head and body**
- An attacking head uses its attack from the jar on Security.
- The body's movement: walls, air, water, hops, teleports.

**Team sync**
- 1% every 24 seconds of work on shift with a card, half that when the blood does not mix (an iron golem body takes
  any head).
- At 50% a Neural Lace takes too. At 100% the pair works 10% faster and carries 10% more.
- The job brain uses the tricks on their cooldowns, at intruders only, and never explodes, groans or calls a wind
  charge ("Staff do not explode. Policy 9.2.").

**Broth**
- The collar's canister holds 500 mB, drinks 1 mB every 6 seconds and shows its level in a sight glass.
- The Time Clock's Broth tank holds 4,000 mB; a bucket or a pipe fills it.
- Dry, the head sags, the body stands by, then walks back to the office for more.

**The Redundancy Package**
- The head survives unless its glass was gone, it fell into the void, or it came down in lava.
- A seconded jar has its glass (10, 20 or 30 points), lost to explosions, falling blocks, shots at the neck and swings
  at the jar, and mended by a Glass Patch.

**Handling a seconded pair**
- **Sneak** + **Use** with an empty hand unseats the head, file and grade kept.
- Shears take an empty collar back; a broth bucket fills the canister; a syringe held sneaking draws the head through
  the collar once a day.

**Also**
- Advancements: Secondment, Team Spirit, Redundancy Package.
- The collar's clasp has its own sound (nobody has listened to it yet).

</details>

## 0.7.0 · The workforce (2026-11-21)

Hire a living creature with a Staff Lanyard. Give it a Time Clock, a Job Card and a shift, and it can haul, sort, farm or keep watch while you’re away.

<img src="docs/images/dusk_queue.gif" width="600" alt="Six lanyarded zombies at dusk leave their ring round the Time Clock, queue in front of it and step up one at a time to punch in, each walking off with its card; then, close up, a late zombie's card goes into the slot and the lever is pulled">

#### New

- **The Staff Lanyard.** **Use** it on a living creature to hire it. A badge drops over its head, it looks at you and
  waits for work. Its own mind is off: it never despawns and attacks nobody of its own accord. Hostiles must be worn
  down to half their health first.

  <img src="docs/images/lanyard_hire.gif" width="420" alt="A zombie walks up and attacks the player, who hits it twice with an iron sword, then uses the Staff Lanyard on it: the loop and the teal badge drop onto its chest, it stops, faces the player and walks off to stand by the Time Clock">

- **The Time Clock.** A punch clock that makes a work site around it. At each shift your staff queue up, punch in,
  take a Job Card and go to work; off shift they stand round the clock. Its screen holds the Roster, the Job Rack,
  the Pay Drawer and the Shifts.
- **The Clipboard and Job Cards.** Mark chests as Pick-Ups and Drop-Offs and an area with the Clipboard, then print a
  Job Card. Put it in the Job Rack and an idle worker takes it, or hand it to one worker.
- **Four jobs.** **Hauling**, **Sorting**, **Farming** and **Security**. Every species has its own talents: zombies
  cannot read the labels, cats have one job, fliers fly. Nobody breaks a block or leaves the site.
- **The Hard Hat.** Undead staff in one can work by day without burning, and falling blocks do staff no harm. You can
  wear one too: "Policy 4.1: hard hats, not helmets."
- **The Supervisor's Whistle.** Pick up to six of your staff as a **detail**: they follow you and fight what you point
  at. Cats, wolves, parrots and foxes keep you company instead.

  <img src="docs/images/detail_of_six.gif" width="420" alt="At sunset a player walks backwards across a field while a detail of six keeps close in front of them, each wearing a teal staff badge: a zombie in a yellow Hard Hat named Ernest, two spiders, a skeleton, a wolf and a cat">

- **Letting staff go.** **Sneak** + **Use** a Clipboard on a worker twice within 3 seconds. You get the lanyard back
  with a Notice of Separation; the creature works its notice, is seen off the site, and is an ordinary creature
  again. It "may not take it well."
- **Quirks.** Staff keep a habit of their kind. The enderman stops when stared at ("Do you mind?"), a piglin pockets
  the odd item, a llama left unpaid spits at whoever opens its clock.

#### Changed

- **Turrets and golems spare staff.** Turret Pedestals now spare lanyarded monsters and all staff. Iron golems, snow
  golems and wolves leave staff alone unless staff start it.
- **The Safety Placard** has four new notices, among them "STAFF ARE NOT LUNCH", and clearer lettering.
- Five advancements, three memos, six handbook entries, and staff commands for operators.

#### Updating

- You can open existing 0.6.3 worlds in 0.7.0.
- A 0.7.0 game can join a 0.6.3 server; a 0.6.3 game cannot join a 0.7.0 server. Update both.

<details><summary>Full details</summary>

**Hiring**
- A string loop and a brass badge drop over the creature's head; it stops, looks at you and stands awaiting
  assignment. Its own mind is off: it never despawns, attacks nobody, can be led, and keeps its temperament as a
  quirk.
- Refused, each with its line ("Shulkers do not commute."): babies, bosses, hosts, creepers, fish, bats, vexes and
  shulkers, a village's iron golem, and anyone else's pet or staff.
- A player employs 24 at most.
- The badge is worn in your team's colour. Staff names float over them when you look (the client value
  `staffNameplates`).

**Letting go**
- The lanyard comes back with a **Notice of Separation (Form 45-S)** (and its Hard Hat), and the file says
  "restructuring".
- The creature serves 10 seconds' notice, head down, walking 12 blocks from you while a Security colleague sees it out
  and DOLORES says so. Then it is an ordinary creature again: "%s has left the company and may not take it well."

**The Time Clock**
- Its site reaches 16 blocks out on the level, 8 up and 8 down. Clocks need 8 blocks between them.
- Staff within 16 blocks join a clock with room: 8 to a clock.
- At each shift they walk up, punch in one at a time (the bell for the late), take a Job Card and go. Off shift they
  stand round the clock, facing it.
- The screen: **Roster** (rename, recall), **Job Rack**, **Pay Drawer** (wages taken at dawn; a hopper may fill it)
  and **Shifts** (Day, Night or Redstone for each worker; undead start on Night).
- Undead within 2 blocks of their own clock do not burn: it has an awning.

**The Clipboard and Job Cards**
- Bind a Clipboard to your clock, mark containers as Pick-Ups and Drop-Offs and two corners as an area, then
  **Print** a Job Card from one paper.
- In the Job Rack, idle staff take the card they can do with the fewest workers on it; or give a card to one worker
  by hand.
- Marks show as chalk lines to whoever holds the Clipboard (the client value `staffChalk`).

**The four jobs**
- **Hauling** carries from Pick-Ups to Drop-Offs, filters obeyed. It waits at a full Drop-Off, and for a cat on the
  chest.
- **Sorting** empties one Pick-Up by filter, with "Everything else" for the rest.
- **Farming** harvests ripe crops and replants, shears sheep and milks cows in a pen.
- **Security** patrols the site and sees hostiles off with the species' own attack: melee, arrows from the Pick-Up, a
  blaze's fireballs that light nothing, a snow golem's snowballs. A parrot or an armadillo raises the alarm.
- Each species has its aptitudes from the book's table: zombies cannot read the labels, cats have one job, fliers
  fly, slimes hop, endermen teleport between stops.
- Nobody breaks a block, tramples farmland, loads a chunk or leaves the site.

**The Hard Hat**
- **Use** it on a worker: undead staff in one may work days and do not burn, and falling blocks do staff no harm.
- A player may wear one too: a leather helmet's armour, and half the harm from falling blocks. It never wears out.

**The Supervisor's Whistle**
- **Use** it on up to six of your staff to make a detail that follows you (Follow and Hold in the air, **Sneak** +
  **Use** stands them down) and fights what you point at. Cats, wolves, parrots and foxes are pets that keep you
  company instead.
- A detail never follows through a portal. Left far behind, or five minutes without you, it takes the company
  shuttle back to its clock without loading a chunk.
- A jar whistles through a Speaker Grille.

**Every quirk**
- The enderman stops when stared at ("Do you mind?"); a piglin skims one item in 64 into its pocket; a chicken lays
  into what it carries; a goat rams a colleague; a llama left unpaid spits at whoever opens its clock; a dolphin
  surfaces for air; a villager will not trade on shift; an iron golem offers villager staff a poppy; a witch splashes
  hurt colleagues with Regeneration.

**Also**
- Operators have `/headoffice staff list`, `recall` and `pause` (the pause is kept with the world and shown by
  `/headoffice status`). Staff think twice a second, each in turn.
- The Safety Placard's lettering was redrawn: V comes to a point, M has its notch and N's diagonal runs to the foot,
  on every notice in both languages.
- Advancements: Non-Human Resources, Restructuring, Clocking In, In Writing, Away Day.

</details>

## 0.6.3 · Bodies at work (2026-11-21)

Every headless body has a trick of its own. Put one on a Treadmill to power your machines. Saw a chicken without a jar and you’ll have to catch it first.

<img src="docs/images/company_gym.gif" width="600" alt="The company gym: a headless cow, chicken, horse and spider walk in place on Treadmills in a row against a brick wall, under two Safety Placards showing &quot;A HEALTHY BODY IS A PRODUCTIVE BODY&quot;">

#### New

- **Every body does something.** The ten hosts that had no trick now have an Ability at 50% sync, such as the cow's
  **Moo**, the pig's **Rooting** and the cat's **Hiss**. Five more have a Secondary at 75%, such as the wolf's
  **Howl** and the dolphin's **Treasure Sense**. Every one is listed under Full details.
- **The headless chicken.** A chicken sawn without a jar runs in tight, flapping circles round where it was cut.
  "DOLORES: It will be fine. Probably."

  <img src="docs/images/headless_chicken.gif" width="420" alt="A headless chicken runs and flaps across a small farmyard past a pond and the hay, stops for a breath, then sets off again">

- **The Corporate Wellness Treadmill.** Ride a host onto the belt and get off: "Clocked in." It walks in place and
  makes power, more or less by species, and feeds it to the machine at its near end. **Use** it to read it.

#### Changed

- **The Safety Placard** has a new notice: "A HEALTHY BODY IS A PRODUCTIVE BODY".
- A memo the first time a Treadmill powers a machine, and handbook pages on the Treadmill and on every body's trick.

#### Updating

- Worlds from 0.6.2 load as they are.
- A 0.6.3 game can join a 0.6.2 server; a 0.6.2 game cannot join a 0.6.3 server. Update both.

<details><summary>Full details</summary>

**The new Abilities (at 50% sync)**
- Cow, **Moo**: animals that eat wheat within 16 blocks follow you for 10 seconds.
- Pig, **Rooting**: carrots, potatoes, beetroots and mushrooms within 16 blocks are outlined for you alone, through
  the ground, for 10 seconds.
- Sheep, **Shed**: 1 to 3 wool of its colour; the fleece stays on.
- Llama, **Spit**: 1 damage and a shove, 12 blocks.
- Villager, **Sound the Bell**: raiders within 32 blocks glow, villagers run indoors.
- Piglin, **Barter**: a gold ingot from your pockets, admired for 6 seconds, then a barter's loot. "No gold in your
  pockets. Piglins check."
- Strider, **Warm Up**: on or off; standing still on lava heals you.
- Turtle, **Withdraw**: 80% less damage for 5 seconds, going nowhere.
- Frog, **Long Jump**.
- Cat, **Hiss**: creepers within 8 blocks back off for 5 seconds.

**The new Secondaries (at 75% sync)**
- Camel, **Dash**.
- Horse, donkey and mule, **Rear**: a ring of knockback (players only where PvP is on).
- Iron golem, **Mend**: an iron ingot, +25 health.
- Wolf, **Howl**: your own tame wolves within 16 blocks follow you for a minute.
- Dolphin, **Treasure Sense**: bubbles point to the nearest shipwreck, ocean ruin or buried treasure within 4 chunks.

**New traits at 25% sync**
- A sheep takes half fall damage, iron golems leave a villager alone and piglins a piglin.

**The headless chicken**
- It never runs more than 12 blocks out, and runs round ponds and pits.
- Ride the chicken, attach a lead or put it on a Treadmill to stop it running. The server setting `bodies.headlessChicken` turns this behaviour off.
- A chicken host from an older world runs round where it stands.
- Watching one run for 10 seconds earns a hidden advancement.

**The Treadmill**
- Two blocks long. It makes 4 to 24 FE/t by species (a cow 10, a chicken 12, a camel 24, anything not listed 8),
  holds 10 kFE and pushes up to 1,000 FE/t from its near end, as the Galvanic Pile does.
- A body on the belt rots twice as fast; a laced one is Tired and makes half; full sync adds 10%.
- Fliers, swimmers, ghasts, striders, slimes, shells and the heavy ones refuse ("Ghasts do not do cardio."), and a
  creature with its head on gets "Staff with heads use the stairs."
- The rates are a data map (`headinajar:treadmill`) a modpack can change, and the server value
  `bodies.treadmillOutput` scales them all.
- Advancements **Corporate Wellness** and **Cardio Department**.

</details>

## 0.6.2 · DNA for every mob (2026-11-16)

Every naturally occurring vanilla creature carries a gene. Browse the Gene Splicer by department, track creatures in the DNA Sequencer’s Staff Directory or use a sample to print a host in the Body Printer.

<img src="docs/images/cow_gene.gif" width="600" alt="A Syringe jabbed into a cow: the toast &quot;Advancement Made! An Apology to the Cow&quot; and DOLORES's memo &quot;Following a review, the cow has been found to carry genes after all. HR apologises to the cow.&quot;; the sample spins in a Centrifuge and a DNA Sequencer reads its fraction of Ruminant Gut">

#### New

- **Every creature carries a gene.** Forty new genes, eighty-nine in all. Ruminant Gut lets you graze, Mountain
  Hooves step up whole blocks, Fleece hides your steps from sculk sensors. Each new gene's cost is printed on its
  cassette: "Cost: you moo when hurt."
- **The Staff Directory.** A new **Directory** tab on the DNA Sequencer: the vanilla creatures by department,
  stamped as your team samples, jars and rides them, with a hint for every blank.

  <img src="docs/images/staff_directory.gif" width="420" alt="The DNA Sequencer's Directory tab: &quot;Staff Directory, 2 of 77 on file&quot;, rows of spawn eggs by department with the sampled cow and pig undimmed; pointing at blank cells shows where each creature lives, the jar it wants, its blood, the tool and its genes">

- **Print-to-Order.** Put a good DNA Fraction in the Body Printer's new **Template** slot and it prints a headless
  host of that species. "Your new Cow is ready. It is a little damp."

  <img src="docs/images/print_to_order.gif" width="420" alt="The Body Printer at the end of a cow print: the booth door swings open, the headless cow host walks out onto the doorstep, shakes itself in a spray of white droplets and stands; the lamp on top turns from amber to green">

- **A Nitwit's sample** "Carries no readable genes. HR has checked twice." Every other villager still carries Hero's
  Blood.

#### Changed

- **The Splicer is sorted by department.** Each row has a department chip: press it for the next department, then
  the arrows for its genes. Twenty-two new named synergies and thirteen new named conflicts.

  <img src="docs/images/splicer_departments.gif" width="420" alt="A Gene Splicer's screen: the first row's department chip pressed again and again; the title strip names each department and the row picks that department's first gene">

- **The Safety Placard** has two new notices: "QUIET FLOOR: THE WARDEN IS WORKING" and "PLEASE DO NOT TAP THE GLASS".

  <img src="docs/images/safety_placard.gif" width="420" alt="A Safety Placard on a stone-brick wall used again and again, a notice a second, ending on the new &quot;PLEASE DO NOT TAP THE GLASS&quot;">

- Five advancements, five memos, handbook pages and ten new sounds with subtitles.

#### Fixed

- **Sampling tools refuse plainly.** A tool that cannot draw from a live creature now refuses with the refusal sound
  and the creature shaking its head.
- **A serum a host or a mecha will not take** is refused the same way, not with the welcome sound.

#### Updating

- Client and server must both be on 0.6.2.
- **Before downgrading**, back up the world. Opening it in 0.6.1 strips the new genes from serums and bodies and empties the Body Printer’s Template slot.

<details><summary>Full details</summary>

**The new genes**
- Every natural vanilla creature now carries at least one gene (the giant, the illusioner and the zombie horse still
  carry none).
- Among them: Ruminant Gut lets you graze; Fleece hides your steps from sculk sensors and a listening Warden;
  Mountain Hooves step up whole blocks; Undeath turns Instant Damage into healing and burns you by day; Weeping
  Glands cry a Ghast Tear every 20 minutes in a host or a mecha.
- Six are actives: Snow Pounce, Tongue and Spit Gland fit a body; Phase, Fang Line and Levitation Bolt only a host or
  a mecha.
- Every new gene's cost is printed in grey on its cassette.
- Old samples and fractions read into the new genes: "Following a review, the cow has been found to carry genes
  after all. HR apologises to the cow."

**The Splicer**
- Press a row's department chip for the next department with a gene you can use, then the arrows for its genes.
- The title strip names the department, a gene's name shows its card, and **Stab** lists the strand's named pairs.
- Twenty-two new synergies and thirteen new conflicts, all named.

**The Staff Directory**
- The 82 vanilla creatures by department with their spawn eggs, stamped as your team samples, jars and rides them,
  with a hint for every blank cell and three [REDACTED] creatures to find.
- A teammate's filing shows at the top of the grid ("Pufferfish: filed by Alex").
- The Bio-Scanner adds "Unfiled" to a creature your team has never sampled.

**Print-to-Order**
- The Template slot takes a DNA Fraction of quality 40 or better and prints a headless host of that species.
- Its materials are scaled by its size (a chicken is a quarter of a print, a pig half, a cow a whole one), and it
  comes out at the fraction's quality as freshness.
- The door is one block wide and two tall; marine models are delivered into water; printed hosts drop no loot when
  they die.

**Refusals**
- A sampling tool used on a live creature it cannot draw from (a Precision Syringe on a warden's thick hide, a Syringe
  on a skeleton) now refuses with the refusal sound and the creature shaking its head, as it does on the creature's
  placed head.
- A serum a host or a mecha will not take (too heavy, or no port free) is refused the same way, not with the welcome
  sound.
- A mecha's genes wait for its self-test after you climb in: "Snow Pounce waits for the self-test. Nothing fires
  before the checklist."

**Also**
- Advancements: An Apology to the Cow, Headhunter, Complete Census, Off the Books, Made to Order.
- The handbook has new pages on gene departments, named pairs, the Staff Directory and Print-to-Order.
- New server values `genetics.phaseThroughWalls`, `genetics.bulldozeBreaksBlocks` and `genetics.specimenPrinting`;
  new client option `geneQuirks`.
- Ten new sounds with subtitles ("Colleague moos", "Tongue lashes", "Phases through the wall"...).

</details>

## 0.6.1 · Heads at work (2026-11-16)

Ring a head’s bell to hear it talk. Give it lunch to start a desk job. Any head can keep watch from a Turret Pedestal, and every head can give a little blood once a day.

<img src="docs/images/heads_rung.gif" width="600" alt="Walking along a row of placed heads on a stone ledge and ringing each with an empty hand: a chicken, a cow, a creeper, a blaze and a ghast in turn say a line over the jar (&quot;Moo. Is there a canteen?&quot;, the ghast &quot;Ooooooh. It is a snug fit.&quot;), and Jade gives each one's title: Timekeeper, Canteen Supervisor, Demolition (Probationary), Heating, Grief Counsellor">

#### New

- **Every head has a title and a bell.** A placed head has a job title ("Canteen Supervisor", "Sleep Auditor").
  **Use** it with an empty hand: the bell rings and it says a line in its own noise, with HR's translation.
- **Lunch.** The plinth has a bowl. **Use** a Nutrient Broth Bucket on it to fill it; a pipe can top it up after the
  first lunch. A fed head works.
- **Desk jobs.** Eighteen species have a job. A blaze makes furnaces beside it cook faster, a ghast cries a tear at
  dawn, a cat keeps creepers off, a sheep gives wool to shears. Every job is listed under Full details.

  <img src="docs/images/ghast_tear.gif" width="420" alt="A fed ghast head in its jar at dawn: &quot;The Grief Counsellor has produced a tear. Nothing personal.&quot; appears over the jar, a Ghast Tear drops down the front of the plinth to its foot, and the subtitles read &quot;Ghast head weeps&quot; and &quot;Pay clinks into tray&quot;">

- **Morale does work.** Happy (Engaged) heads work faster; unhappy (Disengaged) ones work at half speed and complain.
  Lunch, colleagues, rivals and things its species dislikes move it; a cake helps a lot.
- **Lookouts.** Every head now fits a Turret Pedestal. A head with no attack keeps watch: it raises the alarm, makes
  intruders glow, and a comparator beside it can read the alarm.

  <img src="docs/images/lookout.gif" width="420" alt="Two Turret Pedestals with a comparator and a redstone lamp behind the left one: a zombie walks in from far off, the cow Lookout says &quot;Moo! Intruder at the canteen.&quot; over its jar, the zombie glows and the lamp lights; the skeleton head beside it shoots until the zombie falls, and the lamp goes out">

- **The Living Library.** Any placed or stationed head gives one blood sample a day to the right sampling tool, with
  no harm done. "It gave blood today. HR insists on a day's rest."

#### Changed

- **Staff stay with their employers.** Only a head's employer, or someone they trust, may take a head with an
  employer off its plinth or draw its blood: "Bessie reports to Steve. Ask them to trust you."
- **A goat's head** is drawn raised in its jar, looking out, so it is no longer tiny.
- Three advancements, four memos, handbook pages and eight new sounds with subtitles.

#### Fixed

- **Turret arrows reach their target.** A Turret Pedestal's arrows started inside the mount itself, so a skeleton, stray or
  bogged head's arrows stuck in it and never reached anything. Turrets in old worlds start hitting.

#### Updating

- Worlds from 0.6.0 still load. Trophy heads wait for you to ring the bell or serve lunch. A nearby Leech Jar can draw a sample once a day even before then.
- A 0.6.1 game can join a 0.6.0 server; a 0.6.0 game cannot join a 0.6.1 server (new sounds). Update both.

<details><summary>Full details</summary>

**Titles and the bell**
- A placed head's tooltip, Jade and file card give its job title ("Canteen Supervisor", "Grief Counsellor", "Sleep
  Auditor"; a villager's is its profession).
- **Use** a placed head with an empty hand: the bell rings, it looks up, nods and says a line in its own noise with
  HR's translation, over the jar for 5 seconds for everyone within 16 blocks and on your action bar: "Moo." (HR
  translates: "Is there a canteen?").
- Every species has two to four lines and never says the same one twice running. A villager head still opens its
  trades.
- A big head in a big jar (a warden in a Reinforced Jar, a ghast in an Executive one) says "It is a snug fit." the
  first time it is ever rung.

**Lunch**
- **Use** a Nutrient Broth Bucket on the bowl: it fills (1,000 mB, three in-game days) and the empty bucket comes
  back.
- The first lunch hires a trophy, villagers and wage-less creatures included. After that a pipe may top the bowl up
  from any side but the top.
- A spoon taps the bowl now and then while it eats. The bowl's broth stays in the head when you break it.

**Every desk job (a fed head works)**
- A cow makes broth near it last longer; a sheep gives wool to shears and takes dye; a mooshroom gives stew to a bowl;
  a chicken clucks the hour.
- A cat keeps creepers off and leaves its employer a gift after a night's sleep.
- A blaze makes furnaces beside it cook a quarter faster; a ghast cries a tear at dawn (and wails at night).
- A piglin barters a gold ingot (and turns, off a Nether block, outside the Nether); an allay fetches dropped items of
  the kind you gave it into a chest.
- A frog croaks before rain; a squid gives ink to a glass bottle; a goat gives up its horns; a sniffer digs up a seed.
- An iron golem cheers villager heads and hands out a poppy; an evoker turns blue sheep red.
- A warden logs every sound within 16 blocks (and does not like a noisy floor); a zombie answers the door.
- A fed villager reads its best offer when you ring it with an emerald.

**Morale**
- Engaged heads do their timed work (a blaze's furnaces, a piglin's inspection) a fifth faster, and Disengaged ones at
  half speed. A Disengaged ghast cries two tears.
- A Disengaged head complains over its jar every two minutes ("Moo." (HR translates: "I was promised dental.")).
- At dawn a fed head gains 5 (never above 60 from lunch alone) and a hungry one loses 5 (never below 30).
- A colleague of its department within 8 blocks is +2, a rival within 4 is -5, and something its species dislikes
  (rain for a bee, open sky for a zombie) is -5.
- A cake used on a staff head is +40, once a day ("It is not hungry for cake.").
- DOLORES writes the first time one of your heads is Disengaged.

**Lookouts**
- The thirteen heads that attacked still do, with today's numbers. Any other head is a **Lookout**: "Cow head: no
  attack. It will keep watch and raise the alarm."
- It watches 16 blocks (never through walls), raises its own species' alarm with a double ding every 5 seconds while
  a hostile is in sight, makes it glow for everyone, and deals no damage. It draws 1 FE/t watching, 2 alarmed.
- **A comparator** on either cell of a Turret Pedestal reads 15 while its Lookout is alarmed or its head has a target,
  and for 2 seconds after: the mod's first comparator output.

**The Living Library**
- Any placed head, and any head at a Turret Pedestal, Employee Mount, Neural Socket or Cerebral Array, gives one
  blood sample a day to the right sampling tool, quality 70 to 95 (50 to 75 for a trophy or a head whose bowl is
  empty), with no harm done; it winces.
- A Leech Jar touching a plinth draws the head once a day and farms creatures the rest of the time.

**Employers**
- A head nobody employs is anyone's, as before; whoever sets a head down employs it, trophy or not.
- A member of staff taken off its plinth, or out of a Turret Pedestal, says goodbye ("Clearing my desk.").

**The turret fix**
- Its fireballs, snowballs and potions started inside the mount too (0.6.0 did the same). They now leave from
  outside it.

**Also**
- Advancements: Lunch Is Served, Neighbourhood Watch and Blood Bank. Four memos from DOLORES. The Employee Handbook has
  new pages on desk jobs, Lookouts and the Living Library.
- New server values `heads.deskJobs`, `heads.lookouts`, `heads.wardenDarkness`, `heads.livingLibrary` and
  `staff.complaints`.
- Eight new sounds with subtitles ("Desk bell rings", "Lookout raises the alarm", "Warden head shushes"...).

**Old worlds**
- The Array, Mount and Socket numbers and an attacking Turret's are unchanged. A Turret holding a head with no attack
  is now a Lookout and draws 1 to 2 FE/t instead of its old idle draw.

</details>

## 0.6.0 · Foundations (2026-11-15)

The Surgical Saw explains why it refuses a cut. Jars show the heads inside, and first contact with a creature opens a staff file. Put a head on the payroll and it wears the company badge.

<img src="docs/images/cerebral_array.gif" width="600" alt="A Cerebral Array with its rack of nine heads (a pig's and a creeper's among them) in their small jars, the gavel on top lifting and dropping">

#### New

- **The saw reads a table.** Before anything spins up, the Surgical Saw says why it will not cut, each case in its own
  line, and nothing is spent. "Child labour is against company policy. Come back when it's grown."
- **Some creatures are all head.** A slime, magma cube, shulker, vex, bee, silverfish, endermite or tadpole goes into
  the jar whole, and only into a jar.

  <img src="docs/images/slime_executive.png" width="420" alt="A size-4 slime sawn whole into an Executive Life Support Jar and set down on its plinth: the green cube floats in the middle of the saline, its face to you">

- **Big heads need a big jar.** A warden, an elder guardian or a big slime needs a Reinforced Life Support Jar or
  bigger; a ghast or a ravager needs an Executive one. "The Ghast's head needs an Executive Life Support Jar."
- **Every head is drawn in its jar.** Until now only people-shaped heads were drawn; a cow head or a creeper on a
  Turret Pedestal sat in an empty-looking jar. Every vanilla creature's head now shows, floating in the saline.
- **The Personnel File.** Every creature the company samples, cuts, places or fits to a station gets a staff number,
  a name, a department and a short history. **Sneak** + **Use** a placed head with an empty hand to open its file.

  <img src="docs/images/jade_staff.gif" width="420" alt="Turning from the grass onto a placed cow head in its jar: Jade shows &quot;Jarred Head&quot;, &quot;No. 0001 · Livestock · Dev's staff&quot;, &quot;Bessie (Cow)&quot; and its morale">

- **Paying a head.** Feed a placed head its wage by hand (wheat for a cow) and it is on the payroll: "Bessie is on the
  payroll. Wages at dawn, from a chest beside it." Paid or not, its morale shows it.
- **Lanyards.** Heads on the payroll, and heads at work in stations, wear a small badge in their employer's team
  colour, or the company's teal.

  <img src="docs/images/badges_teams.gif" width="420" alt="From 10 blocks, two players' staff side by side: Turret Pedestals and paid plinth heads, one player's wearing blue badges and the other's red">

- **Leaving.** When a host or a Utility Shell dies, its employer gets an Exit Interview line and a Condolence Card
  drops where it happened: "[Exit Interview] Bessie (Cow), Livestock, 12 days: 'Moo.' Reason for leaving: lava."

#### Changed

- **DOLORES keeps to the rules.** Her memos come at most one a minute, never during an operation near you, and no
  longer cover the jar's bars.

  <img src="docs/images/memo.png" width="420" alt="Close in front of a jar, its headless body standing behind it; a memo from DOLORES in chat saying jars have no hands and where a Manipulator Arm comes from, its lines sitting above the jar's glass, saline and charge bars">

- **A head set down by hand faces you**, its plinth's front (and its badge) to you. Heads already placed keep the way
  they face.
- Three advancements and new handbook pages on staff files and pay; the saw's page has the table.

#### Updating

- Worlds from 0.5.4 still load. Jars that looked empty now show the heads they already held.
- A 0.6.0 game can join a 0.5.4 server; a 0.5.4 game cannot join a 0.6.0 server. Update both.

<details><summary>Full details</summary>

**The saw's refusals**
- Each refusal comes with the refusal sound, and the creature shakes its head once.
- Babies: "Child labour is against company policy. Come back when it's grown." (a server can allow them again with
  `saw.allowBabies`).
- The Ender Dragon: "The Dragon is a Board matter. See the Board Room Core." The Wither: "The Wither has three heads
  and no Human Resources department."
- Other bosses, named creatures, other people's pets, hosts, shells and armour stands each have their own line too.

**All-head creatures**
- Without a jar: "A slime is all head. Bring a jar; there would be no body to keep."
- With one, the whole creature goes into the jar: no body is left, nothing drops and a slime does not split.

**Big heads**
- A warden, elder guardian, hoglin, zoglin, sniffer or a size-2 slime or magma cube needs a Reinforced Life Support
  Jar or bigger; a ghast, a ravager or a slime of size 4 or more an Executive one.
- Without a jar they give a body as before.
- A snow golem loses its pumpkin to the first cut ("Pumpkin removed. The head underneath is snow. Saw again.").

**Heads in jars**
- Until now only heads of people-shaped creatures (zombies, skeletons, villagers, illagers and the like) were drawn: a
  placed cow head, a creeper on a Turret Pedestal or a blaze in a Cerebral Array sat in an empty jar.
- Every vanilla creature's head now shows, scaled to float inside the saline (a creature's jar is kept fuller than
  your own), and the creatures that are all head are drawn whole.
- A head records the jar it went into, and one in a Compact Jar is drawn in that jar's shape; the other three jars
  still look alike.

**The Personnel File**
- A staff number, a name from HR's pool, a department and up to eight history lines.
- With Jade: "No. 0012 · Livestock · Steve's staff", and the name for the employer and those they trust.
- Its employer can rename it on the file card (16 characters).
- Sneaking and using a villager head with an empty hand now opens its file instead of its trades.

**Pay**
- Use a placed head's wage on it by hand (wheat for a cow, a carrot for a pig) to put it on the payroll.
- At each dawn it takes one wage from a chest beside it. Its morale goes up when paid and down when not (Engaged,
  Content, Disengaged).
- A head that has never been paid by hand is a trophy and never takes anything. Villager heads still trade and are
  never paid by hand.

**Lanyards**
- Worn by a head on the payroll, and by every Turret Pedestal, Employee Mount, Neural Socket and Cerebral Array with a
  head in it, in the employer's team colour or the company's teal.
- The client setting `lanyards` hides them.

**Leaving**
- The employer is the player who sawed the host, or placed the shell. They get one Exit Interview line.
- A host farm sends one line for each host that rots away.

**DOLORES**
- Her memos now come at most one a minute, and never while a Separation Chair near you is operating.
- Two new memos: the first time one of your creatures is numbered, and the first unpaid dawn.
- Her memos no longer cross the jar's bars: the chat sits above them while they show.

**Heads set down by hand**
- A jarred head placed by hand used to be set facing away from whoever placed it, turned only partway round to look
  at them; it now looks at the player who set it down.

**Also**
- Advancements: Entirely Head, Staff Number and Pay Grade.

</details>

## 0.5.4 · Corrections to the minutes (2026-11-15)

The Board can vote a motion down. Pick the wrong sampling tool and the game names the one you need. A mecha’s Hemo-Syringe follows the same rules as a hand syringe.

#### Fixed

- **A Board Meeting's motion can fall.** A motion now carries only when the ayes outnumber the nays; before, every
  motion was announced as carried, even 1 to 8. "[Board Meeting] Motion: unionise. Not carried: 1 for, 4 against."
- **The right tool, named.** A Marrow Drill, Oil Tap or Ecto Trap used on the wrong bloodless creature now names the
  tool it takes: "Wrong tool for this creature. Use the Oil Tap."
- **The Hemo-Syringe stops at a thick hide.** On a mecha's arm it no longer draws blood from bosses, the Elder
  Guardian or the Warden, which by hand only a Leviathan Needle gets through.
- **The Hemo-Syringe no longer jabs the bloodless.** On a mecha's arm it no longer hurts a bloodless creature, an iron
  golem say; it names the tool that creature takes.
- **JEI says half.** The Surgical Saw's JEI page now says it takes a creature at half its health or less, as it has
  since 0.5.2.
- **The README quotes the game.** Eleven lines it quoted had drifted from what the game says; each now reads as the
  game's own.

#### Updating

- Version 0.5.4 leaves the save format and the client–server protocol unchanged.

<details><summary>Full details</summary>

- **The Board:** a tie does not carry; a motion that falls is announced as such.
- **The right tool:** before, a Marrow Drill, Oil Tap or Ecto Trap on a bloodless creature of another kind gave the
  syringe's line listing all three, the tool in your hand among them. Now it names the one that creature takes
  ("Wrong tool for this creature. Use the Oil Tap." for a Marrow Drill on an iron golem).
- **The Hemo-Syringe at a thick hide** now refuses as the hand syringes do ("Its hide is too thick: use a Leviathan
  Needle") and does not jab them.
- **The Hemo-Syringe at a bloodless creature** now refuses with the line that names the tool that creature takes
  ("Wrong tool for this creature. Use the Oil Tap." at an iron golem), and does not hurt it. Before, it hurt it and
  drew nothing.
- **JEI:** the page said the saw takes a creature below 25% of its health.
- **The README:** among the corrected lines are the glass's warnings, running out of saline, the EMP's line and the
  wrong-tool line.

</details>

## 0.5.3 · Dents from every side (2026-11-15)

Dents show from every side of a damaged machine. The Assembly Gantry welds each part as it lands, and the jar’s gauges leave more of your view clear.

<img src="docs/images/gantry_build.gif" width="600" alt="From the front-right, a Bulwark unfolds itself on the Assembly Gantry's turntable while the Gantry's arm reaches in to weld each part home; the turntable turns it round and it stands finished">

#### Changed

- **Dents from every side.** A damaged machine now shows its dents about as plainly from its front, back and flanks
  as the Bulwark does along its left, parked or on the move. The Chimera's flesh bruises, tears and cracks to the
  bone.
- **The Assembly Gantry's arm meets every part as it lands.** Each module shows on the frame only once the welder
  reaches it, and every weld lands on time. The arm crosses an Executive once instead of swinging across it five
  times.
- **A jar's hearts and armour show when they matter.** The glass takes every hit first, so while it holds above 3
  points and your head is unhurt, a jar's screen shows only its three bars.

  <img src="docs/images/hud.png" width="420" alt="The HUD at GUI scale 3 while riding an enderman: the host panel at the top left; by the hotbar the enderman's two rows of hearts and under them the jar's three marked bars with their numbers, glass 10/10, charge 17%; no hearts or armour row of the jar's own">

- **The action bar steps up over chat.** While chat lines show under it, the action bar sits just above them instead
  of across them.
- **Setting up a Utility Shell is heard:** a Lunk, a Rover or a Spider Walker set up from its chassis makes the
  machines' "Servo settles".

#### Fixed

- **A clean view when you swap into your jar.** Swapping into your jar soon after your head was put back on could
  cover the view with large flat purple squares. The stitch's Nausea now stays with your body.
- **A jar woken from the head you carry** no longer looks out through the inside of your body.
- **A new frame** no longer stands finished on the pad for a moment before it folds up to be built.

#### Updating

- Worlds from 0.5.2 load as they are.
- Clients and servers on 0.5.2 and 0.5.3 can connect in either direction.

<details><summary>Full details</summary>

**Dents**
- Seen from five and eight blocks. The Hopper, the Chimera and the Kite's flanks now worsen plainly at half health;
  the Wheelhouse's and the Executive's flanks show their first dents at three quarters.
- The Executive's black paint chips to bare steel round a dent instead of blurring into a mottle.
- The Chimera's flesh takes wear of its own: purple bruises, then tears, at the last torn to the bone, and its bone
  cracks.
- The Utility Shells' fainter sides dent more too. The Rover's front and back (mostly lamps, tyres and thin rails)
  and the Kite's back still show less.

**The Gantry's arm**
- Each module now shows on the frame only once the arm's welder has come to it, a few pixels off, and seats as the
  tool presses it home; before, it often showed alone for a moment first (most plainly on a Colossus's right
  shoulder).
- Every weld now lands on time on every frame. A Skitter fits its sensors before its second side plate and its arm
  last, the turntable turning it a little at a time, instead of welding four parts up to half a second late.
- A Chimera, a Kite, a Bulwark and a Colossus take a tick or a few longer over some parts.
- An Executive fits its middle plate, one side, the two sensors on top and then the other side, so the arm crosses it
  once instead of swinging from side to side across it five times.
- A Colossus's legs and back plates and a Skitter's arm are now welded by the tool instead of an arc. The thirteen
  parts the tool still cannot get to show with the welder aimed at them and get an arc as they seat.

**Swapping into the jar**
- The Nausea of the stitch went with you into the jar, and a jar is so small that the effect's motes were born at its
  eye. The Nausea now stays with your body, giving off no motes there, and comes back to you when you swap into the
  body again.
- A jar woken from the head you were carrying starts where your body stands; the body is no longer drawn around a
  first-person view inside it.
- A mote already in the air as you swap can still show for a moment.

**The screen**
- The action bar moves only while chat lines are showing under it (a memo from DOLORES arriving as she says
  something, say); with no chat in the way it stays where it was.
- The hearts and the armour row come back once the glass is down to 3 or less, or as soon as your head itself is
  hurt.
- The Utility Shell's "Servo settles" plays where it stands.

</details>

## 0.5.2 · Bolder dents (2026-11-15)

Dents are easier to spot on every mecha, and Utility Shells dent too. The Gantry arm is complete. The Surgical Saw gives you a chance to stop at half health.

#### Changed

- **Dents that read on every frame.** The Hopper, the Kite, the Skitter and the Chimera showed their dents only
  faintly; from five and eight blocks they now read nearly as plainly as the Bulwark's.
- **The Utility Shells dent too.** The Lunk, the Rover and the Spider Walker dent on the side they were hit from most,
  and the dents go when the shell is whole again.
- **The Assembly Gantry's arm, finished off.** Its rods are now steel as thick as the arm, its telescopes are heard,
  and it welds the heavy frames' shoulders as they land.

  <img src="docs/images/gantry_colossus.gif" width="420" alt="From the front-right, a Colossus builds itself on the Assembly Gantry; the arm's upper arm and forearm slide out on steel until its head stands at the Colossus's chest and shoulders, welding each part home; then the turntable turns the frame round for its last shoulder module">

- **The Surgical Saw takes a creature at half its health or less.** Below a quarter was often a narrower gap than one
  weapon hit. Now a fist or any sword leaves a cow, pig, sheep, villager, skeleton or zombie at half or less for at
  least one hit before the hit that kills it.
- **The Employee Mount says how it hangs:** hold **Sneak** as you use it on the machine. Its tooltip, the handbook and
  the README say so.
- **The Gantry's wall refusal is shorter**, so it fits the action bar at GUI scale 3: "The frame's head would be in
  the blocks beside the pad. Clear them."

#### Fixed

- **Parked machines keep their quick shadows after a portal** with the BSL shader pack.
- **A jar on the Charging Dock looks past the dock, not into it**, so your clicks and Telekinesis no longer go to the
  dock.
- **A Suture Kit held on past the stitch stays quiet** instead of saying your head is already on.

#### Updating

- Worlds from 0.5.1 load as they are.
- Clients and servers on 0.5.1 and 0.5.2 can connect in either direction. Players on 0.5.1 see shells without dents.

<details><summary>Full details</summary>

**Dents**
- The Kite reads along its folded wings, the Skitter down its splayed legs, the Hopper (parked too) over its arms and
  cage. The other frames' fainter sides take more dents as well.
- The Utility Shells go a stage further at three quarters, half and a quarter of their health, as the mecha frames do.

**The Gantry's arm**
- A rod run out of the arm now shows as steel as thick as the arm itself instead of a thin pole, and none of it shows
  at rest.
- The telescopes are heard going out and coming in ("Gantry arm extends", "Gantry arm retracts").
- A Colossus now fits its left shoulder hardpoint last, once the turntable has turned that shoulder round to the arm,
  and an Executive fits each shoulder hardpoint straight after the arm below it. The arm welds the heavies' shoulders
  as they land instead of up to most of a second late, and swings across an Executive less often.
- The swivel no longer spins round within a tick.
- Some welds still come as an arc where the arm has no clean way in, and a Skitter's left arm is welded about half a
  second after it lands.

**The saw at half health**
- A stone, iron or diamond sword used to take a cow from whole to dead without a stop below a quarter.
- Now every plain weapon from a fist to a diamond sword, and every axe on all but a sheep, leaves a cow, pig, sheep,
  villager, skeleton or zombie at half or less for at least one hit before the hit that kills it. A stone sword takes
  a cow 10, 5, dead, so saw after the first hit.
- A stone, iron or diamond axe still kills a sheep with its first hit.
- A host is still raised to a quarter of its health if it was lower.

**Shadows after a portal**
- With the BSL shader pack, a trip to the Nether used to switch off the parked machines' quick shadows until the game
  restarted, and parked machines took about five times as long to draw from then on. Each dimension now tries them
  afresh (in the Nether, BSL's shadows are still drawn the ordinary way).

**The Charging Dock**
- A head set down on the dock sits side-on to the dock's column, and swapping into it wakes you facing that way.
- Before, you woke looking into the column: your crosshair, your clicks and Telekinesis went to the dock ("Machines
  and chests stay put"), and the camera in front of the jar sat inside it.

**The Suture Kit**
- A stitch that worked is no longer followed by "Your head is already on. Keep the kit for when it isn't." while the
  button is still down; a fresh press still says so.

**The Employee Mount**
- Without Sneak, a machine with a screen opens instead, as a chest does when you place a block against it.
- Its tooltip, the handbook's Villager Staff entry and the README say so.

</details>

## 0.5.1 · Wear and tear (2026-11-14)

A damaged mecha shows which side took the most hits. When it’s close to wrecked, it limps on that side. The Assembly Gantry can reach tall frames, and one rule now covers who can pick up another player.

<img src="docs/images/limp.gif" width="600" alt="From the front, a Bulwark dented along its left flank limps towards you, its left boot dragging and its left arm hanging">

#### New

- **Wear and tear you can read from across the yard.** A damaged mecha's panels dent on the side it was hit from
  most, worse at three quarters, half and a quarter of its health. Below a quarter, a walking frame limps, dragging
  the leg on that side. The Assembly Gantry's plates take the dents out again.
- **The Assembly Gantry reaches the tall frames.** Its arm telescopes, so the welder reaches a Colossus's or an
  Executive's shoulders instead of striking an arc from the knees.

  <img src="docs/images/gantry_colossus.gif" width="420" alt="From the front-right, a Colossus builds itself on the Assembly Gantry; the arm's upper arm and forearm slide out on steel until its head stands at the Colossus's chest and shoulders, welding each part home; then the turntable turns the frame round for its last shoulder module">

#### Changed

- **One rule for handling a player.** The Bulwark's lift, the Kite's talons, the Tractor Beam and the Grapple Hook
  take a player only if that player trusts you or is on your team. "... has not authorised handling. Ask them to
  trust you."
- **Getting off a flier puts you on the ground** beside it, instead of on its back to fall from there.
- **Parked mecha are cheap to draw under shader packs too**, with Iris and the BSL or Complementary packs, and look
  the same.

#### Fixed

- **Power beside the Gantry no longer stops a build.** A frame may now overhang what stands beside the pad, such as
  the Galvanic Pile that powers the Gantry.
- **Old goggles wait for you.** Goggles coming back from the old Curios head slot to a creative player with no room
  anywhere stay at their feet instead of vanishing.

#### Updating

- Worlds from 0.5.0 load as they are.
- Use **0.5.1 on both client and server**. Connecting to 0.5.0 in either direction fails. The disconnect screen identifies Head in a Jar’s channels as the mismatch.

<details><summary>Full details</summary>

**Wear and tear**
- The dents go a stage further at three quarters, half and a quarter of its health, and come out again as the
  Assembly Gantry puts the plates on.
- Below a quarter of its health a walking frame limps at its usual speed, dragging the leg on the side it was hit
  from more, the arm on that side hanging.
- A 0.5.0 game and a 0.5.1 server now decline to connect rather than disagree about what a mecha is doing.

**Handling players**
- The Bulwark's lift, the Kite's talons, the Tractor Beam and the Grapple Hook take a player only if that player
  trusts you or is on your team, as the Lunk's toss does. The Hopper's landing and the Wheelhouse's ram move players
  by the same rule. A refused hook costs nothing.

**Getting off a flier**
- Before, you were put on its back to fall from there (four blocks from a ghast, and a knock on the glass).

**Old goggles**
- They stay at the player's feet, as they do for everyone else, instead of vanishing at the first touch.

**Shader packs**
- With Iris 1.8.12 and BSL Classic v10.0 or Complementary Reimagined r5.5.1, a parked machine is drawn from its kept
  look through the pack's own programs, its shadow included, for a fifth or less of what it cost, and looks the same.
  Any other pack or Iris version draws it as before.

**The Gantry's telescoping arm**
- For a Colossus or an Executive the upper arm and the forearm slide out along steel rods, and most welds now land on
  the tick their part does. A few of the highest still come a moment late or as an arc.

**Power beside the Gantry**
- A frame wider than the pad may now overhang what stands beside it. Before, a pile set beside it, as its tooltip
  says, made Assemble answer that something blocks the space over the pad.
- The space straight over the pad must still be clear, and so must the blocks beside it at the frame's head height:
  "The frame would stand with its head in the blocks beside the pad. Clear them up to its head height."

</details>

## 0.5.0 · The mecha line (2026-11-14)

All eight mecha frames, the three Utility Shells and the Assembly Gantry have new models and animations. Listen for a page from DOLORES, turn on subtitles for any sound or check the handbook for instructions.

<img src="docs/images/mecha_row.png" width="600" alt="All eleven standing on the grass in three ranks, fronts to the camera: at the back the Executive, Colossus and Wheelhouse; in the middle the Kite, Skitter, Chimera and Bulwark; in front the Spider Walker, Rover, Lunk and Hopper">

#### New

- **The mecha line, rebuilt.** Every frame and shell is animated from its build on the Gantry to its collapse when
  wrecked, with your jar in the seat and every module on its socket. **Drive** in a cockpit is each frame's own move,
  from the Hopper's Pogo Protocol to the Kite's Talon Lift.

  <img src="docs/images/hopper_pogo.gif" width="300" alt="From behind and to one side, a Hopper crouches on its springs, leaps high into the air and lands further on in a puff of dust"> <img src="docs/images/kite_talon_lift.gif" width="300" alt="From the side, a Kite beats its wings and lifts off beside a sheep, takes it up under its hips in its talons, and sets it down again a little further on">

- **The Golden Parachute is a real parachute:** a klaxon, the restraint blown open, a gold canopy and a letter from
  the company.

  <img src="docs/images/golden_parachute.gif" width="420" alt="From the side, a Hopper takes a last hit and flashes red; the jar is fired up out of its hoop, a gold canopy opens over it, and it drifts down to land beside the empty machine">

- **The Assembly Gantry, rebuilt.** A turntable and a welding arm: the arm welds each module home as the frame builds
  itself, and the turntable presents the finished machine to you.

  <img src="docs/images/gantry_build.gif" width="420" alt="From the front-right, a Bulwark unfolds itself on the Assembly Gantry's turntable while the Gantry's arm reaches in to weld each part home; the turntable turns it round and it stands finished">

- **Arms at work.** Every beam leaves its tool's muzzle and lands where you aim, and each tool spins, kicks, braces or
  strikes as it should. A hot mecha's vents glow; a damaged one sparks, smokes and limps.

  <img src="docs/images/plasma_lance.gif" width="420" alt="From behind and to one side, a Hopper raises its arm and a thin copper beam runs from the lance's tip to a cow, which catches fire; the beam cuts out and the cow burns on">

- **DOLORES pages you.** The first time something important happens, a memo arrives in chat with a beep, naming your
  keys and linking to the handbook page.

  <img src="docs/images/memo.png" width="420" alt="Close in front of a jar, its headless body standing behind it; a memo from DOLORES in chat: &quot;You are a jar now, and jars have no hands.&quot;, saying where a Manipulator Arm comes from, with a [Handbook] link">

- **A career ladder.** Twelve new advancements lead from your first ingot to your first mecha, each saying what to do
  next. **Orientation Day** is yours the moment you arrive.
- **The Employee Handbook, Second Edition.** Ten chapters in the order you need them, with the company's forms, memos
  and incident reports.

  <img src="docs/images/handbook.png" width="420" alt="The Employee Handbook, second edition, open in Patchouli on its landing page: the welcome text and the chapter icons">

- **Taking a body, made visible.** The saw pops a head like a cork, a jar locks onto a host with a brass collar, and
  sync shows as rings down the body.

  <img src="docs/images/cork.gif" width="420" alt="A colleague saws a weakened cow: its head pops out of the neck and turns over as it rises, gone in a puff, and the headless cow stands on">

- **The Commute.** Swapping between body and jar pulls the old view away with a teal band, and the body powers down
  and up with three beeps.

  <img src="docs/images/commute.gif" width="420" alt="From the doer's eyes: the body's view of its jar breaks into static as a teal band sweeps down into the jar's low view of the grass; then back, the band sweeping up and the body's view of the jar settling in">

- **Your body waits for you:** at attention, then fidgeting, then sitting down; it turns to you and waves. A body
  that dies falls over, and HR sends a card.

  <img src="docs/images/body_waiting.gif" width="420" alt="A headless body waiting at attention with its hands behind its back, patting its pockets, sitting down cross-legged, and waving at its jar">

- **Every jar shows its life support:** the saline stands at its level in the glass, a lamp on the lid shows the
  charge, and failing glass is heard to crack.

  <img src="docs/images/jar_levels.gif" width="420" alt="Three heads set down side by side on the grass: a nearly dry jar whose lid lamp pulses amber, a half-full one and a full one">

- **Ripe hosts slump, sway, stumble and draw flies.** Embalming goes in with a sparkle.

#### Changed

- **Mecha modules that now do what they say:** the Signal Booster, the Bio-Scanner, Anchor Clamps and shoulder
  hardpoints all work.
- **Every sound says what it is.** Every sound the mod plays has its own subtitle in both languages, and a room full
  of machines is heard as at most six sounds.
- **Parked mecha cost a tenth to draw.**
- **A clearer screen.** The jar's three bars carry their own marks, a low bar is hatched as well as red, and the
  host, mecha and gene panels share one column at the top left, clear of chat.

  <img src="docs/images/hud.png" width="420" alt="The HUD at GUI scale 3 while riding an enderman: the host panel at the top left, and by the hotbar the jar's three marked bars with their numbers, glass 10/10, charge 17%">

- **New default keys: Swap is Home, Secondary is mouse button 5**, so neither shares a key with Curios any more.
  Keys you set yourself are kept.
- **Fliers fly.** A ridden bat takes off now, and holding **Sneak** high up on any flier flies you down and lets you
  off near the ground instead of dropping you.

  <img src="docs/images/fly.gif" width="420" alt="Seen from the side, a jar riding a headless bat climbs past a row of log posts, flies on, then sinks to the grass and sits there as the bat flies off">

- **The Body Locker guards what it holds.** A locker with someone's body in it breaks only for its owner or someone
  they trust. The Curios head slot for goggles is gone: goggles count only on the jar.
- **Every key answers.** **Swap**, **Drive** and gene keys that cannot work right now say why.
- **One set of rules.** Small rules made consistent: the Lacrimal Laser stops at walls, lifting someone's
  mecha needs their trust, turrets need to see their target. All of them are under Full details.

#### Fixed

- A host's head stays hidden under Fresh Animations and other re-modelling packs; a corpse no longer lies half under
  the ground; a renamed Head Satchel counts; a dud serum says it was a dud; `/headoffice status` speaks your language,
  and `/headoffice trust` says when nothing changed.

#### Updating

- Worlds from 0.4.0 still load. If you left goggles in the old Curios head slot, check your inventory, your Ender Chest and the ground at your feet.
- Client and server must both be on 0.5.0.

<details><summary>Full details</summary>

**The mecha line**
- All eight frames and the three Utility Shells are fully animated, from the build on the Assembly Gantry, module by
  module, to the collapse when wrecked.
- **Drive** moves: the Hopper's Pogo Protocol, the Bulwark's Heavy Lifting, the Colossus's Siege, the Executive's
  premium jingle, the Wheelhouse's Rush Hour, the Skitter's Dragline, the Kite's Talon Lift and the Chimera's Graft.
- The Lunk holds what it tosses overhead first.
- The Golden Parachute opens a tangle instead of a canopy with no room overhead.

**Modules**
- The Signal Booster carries your link like a walking Relay Mast, the Bio-Scanner reads out the creature under your
  crosshair, Anchor Clamps grip the ground against knock-back, and shoulder hardpoints fire with the arm below them
  (alone in Siege).
- The Gantry and the HUD say when a mecha is built over its load lock; parked mecha no longer vent at passers-by;
  servers that forbid flight no longer kick pilots of flying, swinging or leaping mecha.

**Sounds**
- None borrows another thing's: the company jingle ends an operation and a printed body (no more level-up ding), a
  desk bell after the saw, a jar's wheels, roll, propeller and Hop Springs are heard, a weak link is static in your
  head that worsens with it, the Neural Socket clicks like a switchboard, and the Arc Cannon cracks instead of
  thundering.
- A room full of machines is heard as at most six sounds, identical machines together as one.

**Parked mecha**
- Kept as a copy of their look while nobody is aboard. Boarding shows only the mod's own climb-out line, never the
  game's "Press ... to Dismount".

**The Assembly Gantry**
- Repair ends with a weld pass and a charge lead from the reel, and Take apart is the arm's work with a wrench.
- Its lamp says ready, waiting, working, short of power or no.
- The turntable presents the finished machine to whoever pressed Assemble.

**Arms at work**
- The beams: the Plasma Lance (with a dimming visor), the Arc Cannon's jumping bolt, the Tractor Beam's ribbons, the
  Flamethrower's jet, the Welding Torch's arc.
- Each tool spins, kicks, braces, strikes or guards as it should, a fist's blow lands when the arm gets there, and the
  Manipulator Hand shows what it holds.
- A hot mecha's vents glow and its metal ticks; a damaged one sparks, smokes and limps.

**DOLORES's memos**
- They come the first time something important happens: your first day, your first moment as a jar with no hands,
  your head left out to dry, low charge, your first host, your first mecha.
- The link to the handbook page needs Patchouli. `memos` in the client config turns them off.

**The handbook**
- Without Patchouli the written book has the same text page for page, with a contents page you can click.
- The first-day copy goes into your hotbar, not your hand.

**The screen**
- The numbers show when they matter (`hudNumbers` keeps them up). The link bar points to your other half.
- The Neural Handshake's ring sits above the jar.
- Tooltips name the keys as you bound them, the Jar menu explains its slots, JEI has pages for some thirty more
  items, and Jade shows a host's abilities and your own head's saline and glass.

**Taking a body**
- The body shakes itself or pats the air where its head was; the collar is a brass bayonet collar; the handshake plays
  the company jingle.

**The Commute and the waiting body**
- The teal band goes up into the body or down into the jar.
- The waiting body holds out its arms to you. Your own corpse sends up a flare only you can see.

**Fliers**
- A ridden bat used to stay asleep.

**The Body Locker**
- It no longer takes power from cables.
- Goggles left in the old Curios slot come back to your inventory, Ender Chest or feet.

**Every key answers**
- **Swap** and **Drive** with your head on, and gene keys that cannot fire, all say why.
- A host's active genes fire with **Sneak**.
- A key another mod also uses is named once when you join.

**One set of rules**
- The Lacrimal Laser stops at walls. Lifting someone's mecha, or anything they ride, needs their trust.
- The Shock Lid zaps with no glass left, the Saline Recycler works for a set-down head, and a jar resting in an empty
  Cradle is topped up.
- Flat wheels fold away and say so. The Leech Jar never takes the last point of health.
- Turrets need to see their target, and their shots and blasts spare whoever they would never aim at.
- A Neural Socket's hotbar keys reach level 1 and leave your hotbar alone.
- Employee Mounts count on either half of a tall machine.
- A laced body refuses Embalming Fluid and a second lace, and keeps them.

</details>

## 0.4.0 · The machines (2026-11-12)

All 22 company machines have moving parts, distinct sounds and a front lamp that shows their status. Most now stand two blocks tall.

<img src="docs/images/machine_row.png" width="600" alt="The company machines standing in a row by day, the Separation Chair nearest, the rest running away into the distance">

#### New

- **The machine line, rebuilt.** From the Galvanic Pile to the Leech Jar, presses, paddles, dishes, shutters and
  spools move when they work, and a lamp on the front says ready, working, waiting or short of power.

  <img src="docs/images/galvanic_pile.gif" width="420" alt="A Galvanic Pile at work: the press screw turning a quarter at a time, sparks at the terminals, the lamp pulsing amber">

- **Machines that watch you.** Relay Masts turn their dishes along the link they carry, the Signal Jammer's turbine
  spins up when it cuts a link, a Turret Pedestal patrols and swings onto its target, and a placed Jarred Head turns
  to look at you.

  <img src="docs/images/relay_mast.gif" width="420" alt="A Relay Mast turning its dish round">

- **Tesla Nodes face each other.** Each node's ball turns to its partner and the arc runs ball to ball.

  <img src="docs/images/tesla_node.gif" width="420" alt="Two linked Tesla Nodes facing each other, a crackling arc running between their balls">

#### Changed

- **Most machines are two blocks tall.** Leave the block above free when you place one: "No headroom. Needs two
  blocks of height." Clicks, hoppers, pipes and cables work on either half.
- **Every refusal shows on the machine:** a red lamp for two seconds and a rattle of the part concerned, with the
  line that says why.
- **The Body Locker keeps a body for its owner.** A body checked in from now on goes back only to whoever checked it
  in, or to someone they trust (`/headoffice trust`).
- **The Injection Rig takes a moment.** The shot lands a second and a half after **Inject**; step away and it is
  called off, with nothing used.

  <img src="docs/images/injection_rig.gif" width="420" alt="An Injection Rig swinging its syringe arm out and back">

- **The Safety Placard's notices are painted on the board**, in English or Brazilian Portuguese with your game.

  <img src="docs/images/safety_placard.gif" width="420" alt="A Safety Placard on a stone-brick wall, its painted notice changing again and again, starting with &quot;HEADS MUST BE SECURED AT ALL TIMES&quot;">

#### Updating

- Worlds from 0.3.0 still load. A machine with a block directly above it keeps working at its old height. Clear that space and the top half appears within two seconds.
- Bodies already in a Body Locker go to anyone, as before.

<details><summary>Full details</summary>

- **The twenty-two machines** run from the Galvanic Pile to the Leech Jar; each has its own sounds.
- **New refusal lines:** an empty Charging Dock, cooked food at the Galvanic Pile, an empty bucket at a Saline Mixer
  with too little saline.
- **Tesla Nodes:** a pair linked in an older world finds its sender on the first tick.

</details>

## 0.3.0 · Fair warning (2026-11-12)

A glowing line shows what you’re lifting with Telekinesis. Your jar warns you when the glass is close to breaking.

<img src="docs/images/telekinesis.gif" width="600" alt="Seen from behind and to one side, a jar lifts a cow on a glowing line, swings it round in front of itself and throws it">

#### New

- **Telekinesis you can see.** A held creature, item or block hangs in front of the jar on a glowing line and swings
  with its weight. The ability key sets it down, attack throws it.
- **Light and sound.** Look for new effects when you swap between head and body, fire the Lacrimal Laser or link two Tesla Nodes. A guardian turret now shows its lock beam. Most of these effects have their own sounds.

  <img src="docs/images/laser.gif" width="420" alt="Side on, close: a jar weeps a thin green beam onto a pig four blocks away, which flashes red; twice">

- **Warned before it costs you.** A jar's glass says every knock it takes and warns at the last ones before a hit is
  a real death.

#### Changed

- **More clicks answer.** The company's items used at nothing or on a colleague say where they go, and a friend you
  trust can top up your jar.
- **Hosts ride at a sensible pace.** A ridden cow, pig or other land creature now tops out near a sprint (a cow was
  nearly twice that).

  <img src="docs/images/ride.gif" width="420" alt="A jar riding a headless cow across a field, seen from a few blocks behind and above, ground and sky in frame">

#### Fixed

- **The Neural Handshake now always starts when you first board a host** (it used to be skipped now and then), and
  the screen says the host's legs wait until it is done.

  <img src="docs/images/handshake.gif" width="420" alt="From behind a jar on a headless enderman: a cyan ring closes on a white circle in the upper part of the screen, with the handshake's caption under it">

- **Hitting your own placed head** no longer cracks it.
- **The chair:** a seated patient can reopen the panel with use, and DOLORES says so truly when your head is piped to
  a Cradle instead of the tray.

<details><summary>Full details</summary>

**Telekinesis**
- The held thing hangs out in front of the jar where you can see all of it, and lags behind with its weight.
- The hold says why it ended when it runs out of charge or reach. A grab that fails says why (too heavy, a boss, a
  machine, nothing in reach).
- Lifting another player, their placed head or their body takes their trust: `/headoffice trust add`.

**Effects**
- `screenShake` in the client config (0-100) sets how much they may move the camera; the photosensitive option turns
  it off.

**Warnings**
- A head left near fire, a jar smashed by a mob and a wrecked mecha all say what happened (a wrecked mecha throws you
  clear).
- The Syringe never takes a creature's last health, and a printed body that has to wait for you says so.

**Clicks**
- A friend you trust can top up your jar with a Saline Bottle or a Glass Patch.
- Clicks while plugged into a Neural Socket say how to unplug.

**Riding**
- Horses and the other vanilla mounts are unchanged.

</details>

## 0.2.0 · A new chair (2026-11-12)

DOLORES talks you through the rebuilt Separation Chair as the hood scans your head and the claw lowers it into the jar. When a click fails, the game tells you why.

<img src="docs/images/operation.gif" width="600" alt="The Separation Chair at work: the barrier comes down, the hood scans the patient, the claw carries the head into the jar on the tray">

#### New

- **A new Separation Chair.** The barrier comes down, the hood scans you, the blade swings, and a claw carries your
  head into the jar on the chair's tray, then hands it to you. Everyone nearby sees the same operation at the same
  moment.
- **DOLORES speaks.** The chair's attendant talks you through the operation out loud, in English or Brazilian
  Portuguese; the patient hears her muffled.
- **The handbook on your first day.** Every player is handed the Employee Handbook when they first join.

#### Changed

- **Every click answers.** Things that used to do nothing when clicked now say why not and what to do instead, in one
  short line. A bare jar can now work every Noggin & Sons block with a menu or a status.
- **The power numbers, on one scale.** Mecha batteries are a quarter of their old size and charge on the Assembly
  Gantry; jars, shells and machines were rebalanced to match.
- **And more:** the Charging Dock charges a jar standing on it or a head set down on it, and getting out of a mecha or
  a shell puts you beside it.

  <img src="docs/images/charging_dock.gif" width="420" alt="A head in its jar on a Charging Dock: the knife switch closes and the dial needle climbs">

#### Fixed

- **The jar crash is fixed.** Placed jarred heads, and turrets, mounts, Arrays and sockets holding a head, no longer
  crash the game when they come into view.

#### Updating

- Older saves still load. If a mecha had more charge than its new battery can hold, it starts with a full battery.
- Players in existing worlds get their handbook at their next login.

<details><summary>Full details</summary>

**The chair**
- Everyone nearby sees the same operation at the same moment, even if they walk up halfway through.
- The chair needs a little room to its left and in front for the tray and the hood, and says so if something is in
  the way.

**DOLORES**
- She speaks in whichever language your game is in.
- Her volume is the **Voice/Speech** slider in Music & Sounds, and `doloresVoice` in the client config turns her off
  (the lines still show on screen).

**Clicks that answer**
- Among them: a bare jar at a chest, the jar menu key with your head still on, a chair already in use, a Cradle with
  no power, and many more.
- Vanilla blocks still need a Manipulator Arm.

**The handbook**
- A book and a Surgical Steel Blend make a new copy; without Patchouli it is a written book.

**Power**
- A mecha parked on the Assembly Gantry charges from it.
- Reinforced and Executive jars hold more charge than a basic one.
- Shells, the Propeller, the Signal Jammer and idle turrets drain far less.
- Only one Dragon Head counts in a Cerebral Array.

**And more**
- A Rover drives at a Rover's pace and a crash costs one knock, not the whole jar.
- Held keys no longer carry over when your link breaks.
- A weak link shows the clicks it drops.
- The Galvanic Pile, the Gantry, the Dock and the Cradle explain themselves in their tooltips.
- A key shared by Sprint and the ability is explained once.

</details>

## 0.1.0 · Opening day (2026-11-08)

The first public version of Head in a Jar, in English and Brazilian Portuguese.

#### New

- **The Separation Chair.** The company's chair takes your head off and puts it in a jar.
- **Life-support jars and the linked body.** Your head lives in a jar, and your body carries on without it.
- **Mob hosts and Utility Shells.** A jar can ride a headless creature, or a shell built for the purpose.
- **Mecha frames and modules.** Bigger machines for a jar to drive.
- **The Genetics Department.** Sample, splice and inject genes.
- **Heads at work** and **the handbook.**
