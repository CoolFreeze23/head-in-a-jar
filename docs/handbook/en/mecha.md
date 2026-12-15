[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/mecha.md)

# Mecha Division

Build a frame at the Assembly Gantry. Check the load and heat limits before fitting more modules.

[The Assembly Gantry](#the-assembly-gantry) · [Your first mecha](#your-first-mecha) · [Getting in and out](#getting-in-and-out) · [Piloting](#piloting) · [Each frame's own move](#each-frames-own-move) · [Arms at work](#arms-at-work) · [Power, heat and mass](#power-heat-and-mass) · [Damage and repair](#damage-and-repair) · [The Golden Parachute](#the-golden-parachute) · [Passengers and the Cargo Hold](#passengers-and-the-cargo-hold) · [Trust](#trust) · [Gene Ports](#gene-ports) · [Frames](#frames) · [Modules](#modules)

A jar on its own is a modest career. A jar in a mecha is senior management. You build a mecha from a **frame** and
**modules** at the **Assembly Gantry**, climb into the cockpit as a jar, and the mecha does the walking, the lifting
and, where necessary, the restructuring. Every frame has a move of its own on **Drive**.

![All eleven standing on the grass in three ranks, fronts to the camera: at the back the Executive, Colossus and Wheelhouse; in the middle the Kite, Skitter, Chimera and Bulwark; in front the Spider Walker, Rover, Lunk and Hopper](../../images/mecha_row.png)

*The eight frames and the three shells.*

## The Assembly Gantry

The **Assembly Gantry** builds, takes apart, repairs and charges mecha. The mecha stands **on top of the block**: the
Gantry is the pad.

- **Recipe** (crafting table, shaped): 2 Neuro-Copper Wire, 1 Synapse Chip, 2 Surgical Steel Ingot, 1 Anvil and 3
  **Mecha Plating** (top row wire, chip, wire; middle row steel, anvil, steel; bottom row three plating).
- **Power:** it holds 100,000 FE and takes up to 5,000 FE a tick from any side. It gives none out.
- **Automation:** a hopper or pipe may keep the Mecha Plating slot filled from the top or the sides. The frame and module
  slots are yours alone.

The Gantry is a cream pedestal with a striped turntable on top and an Anglepoise welding arm folded behind it, its
brass head resting in a cup. Its lamp reads as every company machine's: green when it holds 10,000 FE or more, amber
while a frame stands parked on the pad, pulsing amber while it builds, repairs, takes apart or charges, dim and pulsing
when it is short of power, dark when empty, and red when it refuses. Open its screen and the head lifts and looks at you.

**Mecha Plating** comes 2 at a time from 8 Surgical Steel Ingot around 1 Iron Block. It goes into the Gantry, most frames
and many modules, and it is how a mecha is patched (see *Damage and repair*).

**Use** the Gantry to open its screen. In the prerelease, the Gantry shows one step at a time. If it asks for legs, hover over the prompt to see which modules let you walk. A red outline marks a misplaced module.

- The frame goes in the top-left slot, Mecha Plating under it. Then up to 16 module slots, in rows of six. Only as many
  slots as the frame has are open; the rest are grey. Each open slot is tinted by kind (Legs green, Back blue, Core
  yellow, Torso grey, Arm red, Sensor purple) and takes one module of that kind. Put the frame in first.
- The screen totals the mass against the frame's load rating (red when over) and the standing power drain in FE a tick.
  Over 125% of the rating it reads, for example, "807/350 kg: locked", and its tooltip explains: "Over 125% of its
  rating the servos lock: it stands, but it will not move. Take a module out."
- **<** and **>** pick a module slot (outlined in yellow). **-** and **+** move that module's slider by 10%, from 0 to
  100% (new modules start at 50%). The slider is kept on the module itself. A module without one: "... has nothing to
  adjust. Pick another module."
- **Assemble** spends 10,000 FE: a klaxon, the arm swings back to stand off, and half a second later the mecha
  **builds itself on top of the Gantry** while the arm reaches in and welds each module home with a spray of sparks
  as it lands (for a Colossus or an Executive the arm telescopes, its upper arm and forearm sliding out on steel as
  thick as the arm itself to reach their shoulders, with a hydraulic stroke going out and coming in; a Colossus fits
  its left shoulder hardpoint last, once the turntable has turned that shoulder round to the arm). The turntable
  turns the frame to reach its far side,
  then turns it to face whoever pressed Assemble: ten seconds for most
  frames, eleven for a Chimera, twelve for an Executive and sixteen for a Colossus, each fitted module clunking home in turn ("Module clunks home"). You are its owner.
  Its battery starts with whatever is left in the Gantry after the 10,000 FE, up to the battery's size, so a new mecha
  has at most 90,000 FE. A frame that kept serums from an earlier mecha (a Chimera, an Executive, or any frame that had a Bio-Integration
  Port) puts them back in. Built
  over the lock, you are told: "807/350 kg, too heavy to move. Remove a module."
  Climbing in before the build is done skips the rest of it.
- **Take apart** (three seconds of the arm at work with a wrench, ending in "Mecha taken apart") pulls the mecha on the pad back into the slots: frame, modules with their sliders, and any serums
  (kept on the frame, whose tooltip says "Keeps N serums"). Its battery's charge goes back into the Gantry, as much as fits in its 100,000 FE;
  the rest is lost. The **Cargo Hold's contents are dropped on top of the Gantry**. The frame and module slots must be
  empty first (the Mecha Plating can stay). A mecha rebuilt this way is at
  full health again.
- **Repair** spends Mecha Plating from its slot, 20 health a plate, until the mecha on the pad is whole. A paid armorer,
  weaponsmith or toolsmith in an Employee Mount facing the Gantry makes each plate go a third further (unpaid: a
  seventh). Repair also fills the battery at once, from the Gantry's own store; then the turntable presents the frame
  and the arm makes a weld pass along it while a charge lead runs from the reel, and the screen's gauge runs down.
- **Charging on the pad:** any mecha standing on the Gantry, piloted or parked, takes up to 5,000 FE a tick from it, so
  an empty Executive fills in about 20 seconds while the Gantry is fed that fast.

What the Gantry says when it won't:

| When | It says |
|---|---|
| no frame | "No frame to build on. Put one in the frame slot." |
| a press while it is still working | "The Gantry is at work. Wait for its arm to stand off." |
| blocks in the space over the pad | "Something blocks the space over the pad. Clear it for the frame." |
| blocks beside the pad where the frame's head would be (a frame may overhang anything lower) | "The frame's head would be in the blocks beside the pad. Clear them." |
| a mecha already on the pad | "Something stands on the Gantry. Clear its top first." |
| a frame that needs legs has none that walk | "This frame can't walk. Fit walking legs, like Hydraulic Legs." (Arachnid Legs, Stilts, a Hover Skirt and Lava Treads walk too) |
| under 10,000 FE | "Assembly needs 10 kFE. Feed the Gantry power." |
| the frame fails to stand | "The frame wouldn't stand up. Try again." |
| nothing on the pad (Take apart, Repair) | "No mecha on the Gantry. Park one on top of it." |
| someone is aboard it | "Someone is aboard that mecha. They need to get out first." |
| someone else's mecha | "That mecha isn't yours. Its owner can trust you." |
| Take apart with the slots in use | "The slots are full. Empty the Gantry first." |
| Repair with no Mecha Plating in its slot | "Nothing to mend it with. Put Mecha Plating in the plating slot." (the battery is still topped up) |
| Repair on a whole mecha with nothing to top up | "Hopper is in perfect order. Nothing to repair." |
| slider buttons on an empty slot | "Nothing in that slot to adjust. Pick a fitted module." |

Frames and modules used in the air say they go in the Gantry.

![The Assembly Gantry screen: a Bulwark frame, its modules in the slots, the Assemble, Take apart and Repair buttons, 775/800 kg and the Stride slider](../../images/gantry.png)

![From the front-right, a Bulwark unfolds itself on the Assembly Gantry's turntable while the Gantry's arm reaches in to weld each part home; the turntable turns it round and it stands finished, the arm standing off beside it](../../images/gantry_build.gif)

*Assemble: the frame builds itself on the pad while the arm welds each module home.*

![From the front-right, a Colossus builds itself on the Assembly Gantry; the arm's upper arm and forearm slide out on steel as thick as the arm until its head stands at the Colossus's chest and shoulders, welding each part home as it lands; then the turntable turns the frame round for its last shoulder module and the arm folds back](../../images/gantry_colossus.gif)

*For a Colossus or an Executive the arm telescopes to reach their shoulders.*

## Your first mecha

The cheapest mecha that walks:

1. An **Assembly Gantry**, powered, with at least 10,000 FE (more, if you want the battery to start with something in
   it). Its Synapse Chip takes nether quartz, so a trip to the Nether comes first.
2. A **Hopper Frame**: 1 Collar Cam, 2 Mecha Plating, 3 Servo (Collar Cam top middle; plating, servo, plating in the
   middle row; servos in the bottom corners).
3. **Hydraulic Legs**: 2 Servo, 4 Mecha Plating. A frame built on legs needs walking legs, or the Gantry refuses.
4. Optional but advisable: a **Galvanic Stack** (power, always), and a **Drill Arm** (something to do with your hands,
   which you no longer have).

Frame in, modules in, **Assemble**. The Hopper builds itself on top of the Gantry and keeps charging there while it
stands on it. Climb in and it boots: a self-test, the company jingle, and "SELF-TEST ... OK. N modules answered."

## Getting in and out

- **Getting in:** as a **jar**, **Use** the mecha. **Carrying your head**, **Use** the mecha: your body is left standing
  and the jar climbs in. You are now a **pilot**. The screen says "Hold **Sneak** and **Jar menu** to climb out".
- Only the owner, a player the owner trusts, or the owner's teammate (while the owner is online) may climb in: "That
  mecha belongs to someone else. Ask them to trust you." A mecha with someone already in it: "Someone is already in that
  body".
- **Getting out:** hold **Sneak** and **Jar menu** together for about a second (the status line counts "Ejecting...
  N%", unless it is already showing a warning). **Sneak** alone does not get you out. **Jar menu** on its own opens the jar menu as usual. The frame lets you out
  and you are set down behind it (or beside it, or in front, when behind is blocked) as a plain **jar**.
- Anyone else who **Uses** a mecha sees "Mecha: N kFE, H / M HP", or takes a passenger seat if it has one and is being
  piloted.

## Piloting

| Action | In the cockpit |
|---|---|
| **Attack** | the left arm. On a Colossus or Executive also the left shoulder hardpoint. |
| **Use** | the right arm. On a Colossus or Executive also the right shoulder hardpoint. |
| **Drive** | the frame's own move: see *Each frame's own move*. |
| **Jump** | jump (none on a Wheelhouse, or over 100% load); in mid-air, the Jump Jets; held, the Rocket Pack, the Kite's wings or the Glider Wings. Hanging from a Skitter's line, held, it pays the line out. |
| **Sneak** | switches **Ability** and **Secondary** to genes; on a Skitter clinging to a wall, lets go |
| **Ability** | fires the selected utility module (Ender Satchel, Smoke Mortar, Missile Pod, Workbench, Ore Scanner) |
| **Secondary** | picks the next utility module |
| **Sneak** + **Ability** / **Sneak** + **Secondary** | fire the mecha's first / second active gene. With no utility fitted, **Ability** and **Secondary** fire them alone. |
| **Swap** | opens the Cargo Hold |

Your clicks go to the arms, never to the world. Each arm acts on a press, while held, or on release, as its module
says. An arm button with nothing fitted: "Nothing fitted on that arm. Fit one at the Assembly Gantry." Venting, the arms
say "Venting heat. The arms come back once it cools."; on a flat battery, "Battery flat. Park it on the Assembly Gantry to
charge." With nothing on **Ability** or **Secondary** at all: "No utility module fitted. Fit one at the Assembly Gantry." Arm
damage counts as yours: PvP rules, land claims and kill credit apply, and digging goes through the same protection
checks as your own.

The pilot's panel, in the column at the top left, shows the mecha's name, the selected utility ("[**Ability**]
Missile Pod [**Secondary**] next"), the Cargo Hold's key if fitted, health, "Battery N kFE", "Heat N%", "Mass N / M kg"
against the load rating, each arm on its own line by the control that fires it ("Left Button: Drill Arm", "Right
Button: -", as you have bound **Attack** and **Use**), and one status line: "VENTING: wait for it to cool", "NO POWER:
park it on the Gantry", "OVERLOADED: servos locked. Lighten it at the Assembly Gantry", "NO LEGS: fit walking legs at
the Assembly Gantry", or the eject count. Under it, a reminder of what **Drive** does in this frame ("**Drive** kneels for Siege"). A Colossus or Executive adds its shoulders: "Shoulders, with the arm below  L: ...  R: ...". With a
**Bio-Scanner**, the creature under your crosshair is read out: "Cow: 8 / 10 health, Warm blood". The mecha's active
genes, if any, are listed under it.

The third-person camera sits further back for bigger frames and turns about the top of the machine, so the crosshair
passes over the jar rather than through the hull (the Hopper keeps your own eye as its pivot). First person: from the
jar's own eyes in a Colossus, Executive or Chimera; at your usual eye height in a Hopper, Bulwark, Wheelhouse or
Skitter; from inside the Kite's body, with the parts in the way left undrawn. Landings, the Wheelhouse's ram, and the
Colossus's footfalls and Siege spades shake the camera, unless the photosensitive option is on.


## Each frame's own move

**Drive** in a cockpit is the frame's signature move. Every press gets an answer: the move, or the frame's refusal
(a shrug, a buzzer, a cough of the line gun) and a line saying why.

| Frame | **Drive** | Costs |
|---|---|---|
| **Hopper** | The **Pogo Protocol**: hold to crouch ("POGO PROTOCOL N%"), let go to leap 3 to 9 blocks by how long you held; look up for height. It lands with a thud and a ring of knock-back that hurts nothing. | 250 to 1,000 FE and 5 to 15 heat, by the charge |
| **Bulwark** | **Heavy Lifting**: lifts what stands right in front of it (a creature up to horse size, or a loose block) overhead, and walks with it. Press again to throw it where you look, or, looking down, to set it down in front. | 500 FE a lift, 5 FE a tick held, 750 FE and 12 heat a throw |
| **Colossus** | **Siege**: from a standstill on firm, open ground it kneels and digs its knee spades in. Anchored: no knock-back, the shoulder weapons cycle twice as fast, it sheds heat half as fast again, and blows from the front are cut by 30%. The arms are planted and it cannot walk or turn. Press again to stand it up. | 10,000 FE to kneel, 8 FE a tick held |
| **Executive** | The **premium jingle**: it tugs its lapels, nods, and the jingle plays for all to hear. It does not lift; it delegates. Its four Gene Port vials show their serums. | 20,000 FE (it plays on whatever is left) |
| **Wheelhouse** | **Rush Hour**, on a road: the RIGHT OF WAY flag snaps up and it runs at 1.6 times speed for 4 seconds, its buffer beam knocking aside whatever stands in front. Then it cools down for 10 seconds. | 3,000 FE and 8 heat, then 3 FE a tick |
| **Skitter** | The **Dragline**: fires a hi-vis safety line at the block you look at, within 24 blocks. Hold to reel in, hold **Jump** while hanging to pay out, let go to swing, tap **Drive** to cut. | 2,000 FE and 3 heat a line, 3 FE a tick reeling |
| **Kite** | The **Talon Lift**, in flight: picks up the creature just below (up to sheep size) and carries it under the hips. Press again to drop it. | 625 FE a grab, 2 FE a tick carried |
| **Chimera** | The **Graft**: within 5 seconds of an arm hitting a creature, the arm comes up to its face, it sniffs and gulps, and it has that creature's gene for 60 seconds, at full strength and taking no Gene Port. Its veins run in the creature's blood colour meanwhile. | 2,000 FE, 1 Bio-Gel (Cargo Hold or your pockets), then 3 FE a tick |

The details, and what each frame says when it won't:

- **Hopper:** it needs walking legs, solid ground and two blocks clear overhead. "Not enough charge to jump. Recharge at
  the Assembly Gantry.", "Already airborne. Land first, then jump.", "No headroom for a jump. Find open sky.", "Venting
  heat. The springs wait for it to cool." The landing moves other players only if they trust you (teammates count), and
  the Hopper takes no fall damage from its own leap.
- **Bulwark:** the grab looks where you look, and the body turns to it while the fists reach. While its fists are full,
  the arms wait: "Hands full. Throw the load or set it down first." It refuses with "Nothing within reach to lift. Walk
  right up to it.", "... is over the lifting limit. Try something cow-sized.", "... is not freight. Find another load."
  (bosses), "... has not authorised handling. Ask them to trust you." (a player who has not trusted you and is not on
  your team), "No room overhead to carry Cow. Find open sky." It lets go by itself with "Load released: the ceiling is
  too low to carry it.", "Load released: no charge left to hold it." or "Load released: the fists vent with the rest."
  Blocks follow the Telekinesis rules, and a thrown block can hurt what it lands on. Suspicious sand and gravel stay
  where they are: "That is evidence. Brush it where it lies."
- **Colossus:** "Siege starts from a standstill. Stop first.", "No footing for Siege. Land first.", "Planning refuses a
  site under water. Find dry ground.", "The ground won't take the spades. Find solid ground.", "No room behind for the
  outriggers. Find open ground behind." (it needs 2.4 blocks clear to each side and 3.5 behind), "Not enough charge
  for Siege. Recharge at the Assembly Gantry." In Siege, **Attack** and **Use** fire only the shoulders ("The arms are
  planted for Siege. Stand it up to use them."). If the battery runs flat it stands up: "Siege lifted: no charge left to
  hold it." Leave it mid-Siege, or lose it there, and it stands itself up.
- **Executive:** "The jingle is still playing. Let it finish." Each vial fills with its serum's load, takes the colour
  of the kind of gene that makes up most of it, and dims while that gene rests.
- **Wheelhouse:** dirt and grass, sand, snow, gravel, leaves and mud are off-road: "OFF-ROAD: no right of way on dirt.
  Find a road." Otherwise: "COOLING DOWN: right of way again in N s.", "NO POWER for Rush Hour. Recharge at the Assembly
  Gantry.", "VENTING: right of way suspended. Wait for it to cool." The ram hurts each creature once a run (4 to 8, more
  the faster you go) and moves a player only if they trust you (teammates count); it leaves machines and anything being
  ridden alone.
- **Skitter:** "Nothing to fix the line to within 24 blocks. Aim at a wall.", "Not enough charge for the Dragline.
  Recharge at the Assembly Gantry." The line runs 32 blocks at most: "Line parted: too far from the anchor." or "Line
  lost: the anchor gave way." The Skitter also walks up walls and holds on to them where it stops; **Sneak** lets go. On
  a wall with a flat battery or while venting it cannot hold on: "No power to hold the wall. Recharge at the Assembly
  Gantry." or "Venting heat: the legs let go of the wall."
- **Kite:** "Talons work from the air. Take off first.", "Nothing below to pick up. Fly low over it.", "... is over
  the airmail limit. Try something sheep-sized.", "... is not airmail. Find another
  parcel.", "... has not authorised handling. Ask them to trust you." (a player who has not trusted you and is not on
  your team). A parcel that touches the ground is set down there; one that snags on a block is let go ("Parcel
  released: it caught on something.").
- **Chimera:** "Nothing tasted lately. Hit something, then graft.", "... tastes of nothing useful. Try another
  creature.", "... is above our pay grade. Graft something ordinary." (Legendary genes), "No Bio-Gel aboard. Carry some
  in the hold or on you.", "A graft is still taking (N s). Let it wear off." The HUD shows "Grafted: ... (N s)" while
  it lasts.

![From behind and to one side, a Hopper crouches on its springs, leaps high into the air and lands further on in a puff of dust](../../images/hopper_pogo.gif)

*Hopper: hold **Drive** to crouch, let go to leap.*

![From behind, a Bulwark lifts a cow overhead between its fists, walks on with it and throws it](../../images/bulwark_lift.gif)

*Bulwark: **Drive** lifts what stands in front of it; **Drive** again throws it.*

![From behind, a Colossus kneels into Siege, its knee spades biting into the grass with a spray of dirt, then stands up again](../../images/colossus_siege.gif)

*Colossus: **Drive** from a standstill kneels into Siege; **Drive** again stands it up.*

![From behind, an Executive plays its premium jingle, tugging at its lapels, the Gene Port vials beside its cockpit](../../images/executive_jingle.gif)

*Executive: **Drive** plays the premium jingle.*

![From behind, a Wheelhouse drives down a stone road with backfires popping, knocks a cow aside off its buffer beam and runs on](../../images/wheelhouse_rush_hour.gif)

*Wheelhouse: **Drive** on a road for Rush Hour.*

![From behind, a Skitter fires its striped safety line at a stone beam overhead, reels itself up and hangs under it](../../images/skitter_dragline.gif)

*Skitter: **Drive** at a block within 24 fires the line; hold it to reel in.*

![From the side, a Kite beats its wings and lifts off beside a sheep, takes it up under its hips in its talons, and sets it down again a little further on](../../images/kite_talon_lift.gif)

*Kite: in flight, low over a creature, **Drive** picks it up; **Drive** again drops it.*

![From the side, a Chimera punches a chicken, which flashes red, then raises its arm to its face and gulps](../../images/chimera_graft.gif)

*Chimera: hit a creature with an arm, then **Drive** within 5 seconds.*

## Arms at work

![From behind and to one side, a Hopper raises its arm and a thin copper beam runs from the lance's tip to a cow, which catches fire; the beam cuts out and the cow burns on](../../images/plasma_lance.gif)

*A Plasma Lance: hold the arm's button and the beam goes where you aim.*

Every beam and stream leaves the tool's own muzzle on the arm and lands where you aim: the Plasma Lance's copper beam
(while your own lance burns, the edges of your view dim like a welder's visor), the Arc Cannon's white bolt, jumping
on to up to three hostiles a moment apart (a miss lands where you aim), the Tractor Beam's three twisting teal ribbons
round what it holds, the Flamethrower's jet bending up at its end, the Welding Torch's short blue-white arc, the Rivet
Gun's rivets from the gun's own side. Each tool moves by its kind: the Drill, Chainsaw and Harvester spin; the Rivet
Gun and Arc Cannon kick; the Flamethrower, Tractor Beam, Welding Torch and Plasma Lance brace and hold; the Hydraulic
Fist, Grapple Hook, Excavator Scoop and Hemo-Syringe strike; the Riot Shield and Manipulator Hand guard, and a blow on
a raised guard jolts the arm back. The fist's blow and the syringe's jab land when the arm gets there, a moment after
the press, and the Arc Cannon fires on its recoil; the cost is paid at the press. The Manipulator Hand holds your
selected item in its claw.

**Heritage Protection.** No mecha tool destroys a find. The Excavator Scoop and the Drill Arm's 3x3 head go round
suspicious sand and gravel and say so once a press: "Skipped 2 suspicious blocks. Those are for a brush." The Drill
aimed straight at one will not start on it ("That is a find. Brush it where it lies."), and the Tractor Beam and the
Bulwark will not lift one ("That is evidence. Brush it where it lies."). The ground a find rests on stands too, so
digging under one never drops it ("That is holding up a find. Brush the find first."). A brush is the way in; a jar's
Manipulator Arm can use one by hand.

## Power, heat and mass

**Battery.** Every mecha has its own battery; the jar's charge is not touched. While piloted it pays the frame's idle
drain, each module's standing drain, 4 FE a tick while moving, and whatever the arms, utilities and its own move cost.
Overloaded, the idle, standing and moving drain is 1.5 times. **Parked, a mecha drains just 1 FE a tick** (plus 20 a tick for Lava Treads on lava, and 5,000 for each Reactive Armour
charge it buys back), and a Galvanic Stack or Solar Skin
keeps charging it; so do a Combustion Kernel, Bio-Reactor Core or Fusion Bottle with fuel in the Cargo Hold. Charge it
on the Gantry, or fit a core.

**Limp mode.** At 0 FE the mecha moves at 30% speed, cannot fly or climb, and every arm, utility and powered module
stops: "Battery flat. Park it on the Assembly Gantry to charge." Plain jumping and Glider Wings still work.

**Heat.** Heat is counted in points up to the frame's heat cap (see *Frames*); the HUD shows it as a percentage of the cap. Modules and actions make heat; the frame sheds a fixed amount each tick (plus 4 for Radiator Fins, 6 for a
Coolant Loop). Shedding is three times faster under water, half as fast again in rain, and half as fast in the Nether.
Lava adds 10 heat a tick, burning adds 3 (not with Fire Suppression). From 60% the heat bar turns yellow, Radiator
Fins open, the vents glow a dark amber and the hot metal ticks; from 85% the glow is amber, and red while venting. From 85% most arms work at 70%. At 100% it **vents**: 5 seconds of shutdown in a cloud of steam that blinds
and scalds anyone within 3 blocks (2 damage a second, 10 over a full vent: stand back from a hot machine); heat drops
to half at once and keeps falling while it vents. The steam also scalds the cockpit once, for 2 damage (which the
mecha takes, like any hit on the pilot), unless the jar has a Heat Shield. While venting it
cannot walk, jump, fire or use anything, though one already in the air keeps flying and steering, and a Rocket Pack
still lifts: "Venting heat. Everything comes back once it cools."
**A parked mecha makes no heat of its own and never vents by itself**: walk up to one with a Fusion Bottle and it stands quiet. An
**EMP Grenade** halves the battery and forces a vent, parked or not.

**Mass.** Frame plus modules, plus 1 kg for each filled Cargo Hold slot. Against the frame's load rating:

| Load | Speed | Jumping |
|---|---|---|
| up to 60% | full | full |
| 60 to 100% | falls to 60% | falls to half |
| 100 to 125% (overloaded) | 30%, drain 1.5 times | none, and a Kite cannot fly |
| over 125% | none: "OVERLOADED: servos locked. Lighten it at the Assembly Gantry" | none |

## Damage and repair

- **Dents.** Every machine keeps a note of where its last eight blows landed. At three quarters, half and a quarter of
  its health the panels on the side it was hit from most buckle a stage further; a side that took two of those blows
  besides is one stage behind. A machine not hit since it was last whole shows none, whatever its health (one parked
  before this policy came in starts with a clean record). **Repair** at the Gantry knocks them out as the plates go on,
  and the record is closed once the machine is whole. Cosmetic damage is not covered by the warranty.
- Damage shows otherwise too: below half health sparks spit from the seams; below a quarter the hull smokes, every blow
  crackles, and a walking frame limps at its usual speed: the leg on the side it was hit from more drags its toe and
  plants flat and late, the hips roll onto it and the arm on that side hangs. A flat battery limps too, slowly. The
  Skitter keeps its trot (its feet find the ground by themselves) and the Wheelhouse has no legs to favour.

![From the front, a Bulwark dented along its left flank limps towards you, its left boot dragging and its left arm hanging](../../images/limp.gif)
- A hit aimed at the pilot lands on the mecha. A pilot cannot hurt their own mecha. Falls of up to 6 blocks do nothing.
- **Wrecked** (0 health in one go): the Golden Parachute fires (below) and the glass takes one knock (never the last
  one): "Hopper wrecked, you're clear. Glass N/M." (your glass, now and at most). The
  machine collapses on its face, then a small blast that breaks no blocks and spares whoever was aboard. Each module has
  an even chance to drop; otherwise it drops as one Mecha Plating. The Cargo Hold drops everything. The frame is lost.
- **Repair:** **Repair** at the Gantry (20 health a plate), Mecha Plating **Used** on your own mecha (20 health; "Nothing
  to patch. The plating can wait." when whole; a pilot has no hands for it), the **Welding Torch**, the **Hemo-Syringe**,
  or a **Medical Injector** in a Chimera.

## The Golden Parachute

When a hit leaves a piloted mecha under 10% health, or wrecks it, the company's severance package deploys. The eject
klaxon sounds, the frame's restraint is blown open (the Hopper's hoop, the Bulwark's jar clamps, the Wheelhouse's ring,
the floor of the Kite's lantern) and the jar is fired up and back, clear of the machine (away from the wall, if it was
climbing one; a Kite in flight drops it out of its lantern instead). A gold canopy snaps open and the jar drifts down under it, held up until it lands: "GOLDEN PARACHUTE
DEPLOYED". With less than three blocks of air overhead the canopy tangles ("Golden Parachute tangled: no room overhead to
open. Brace for landing."), and on too short a drop it has no time to open ("Golden Parachute tangled: too little air to
open it. Brace for landing."). Every parachute comes with a letter, even when the machine survives: "Noggin & Sons regrets the loss of your Hopper at x,
y, z. Your Severance Form is in the post." (for the other frames, "your Bulwark Frame" and so on). The mecha
stays behind, empty.

![From the side, a Hopper takes a last hit and flashes red; the jar is fired up out of its hoop, a gold canopy opens over it, and it drifts down to land beside the empty machine](../../images/golden_parachute.gif)

*The Golden Parachute fires by itself when a hit leaves a piloted mecha under 10% health.*

## Passengers and the Cargo Hold

- **Seats:** the Wheelhouse has 2, a **Passenger Pod** adds 1. A player in **body** or **linked** form **Uses** a piloted
  mecha to take a seat ("No free seat. Wait for one to empty." when full) and leaves with **Sneak**. A jar cannot take a
  passenger seat. Passengers who log out are set down.
- **Cargo Hold:** 27 slots. Open it with **Swap** from the cockpit, or **Sneak** and **Use** a parked mecha from outside
  (owner or trusted). Drills, saws, scoops, the Harvester and the Hemo-Syringe put their haul in it; cores, the Rivet
  Gun, the Medical Injector, the Welding Torch and the Chimera's Graft take their supplies from it. Plasma Pellets and
  Bio-Gel **Used** on a mecha are refused: "Fuel goes in the Cargo Hold. Sneak-use the mecha to open it." Without one
  fitted: "No Cargo Hold fitted. Fit one at the Assembly Gantry."

## Trust

A mecha belongs to whoever assembled it. The owner, the players they trust with `/headoffice trust add <player>`, and
the owner's teammates (while the owner is online) may pilot it, open its hold, patch it with plating, inject it, rename
it with a Name Tag, and take it apart or repair it at a Gantry. Nobody else's Tractor Beam can pick it up. A lead does
not go on a machine. A mecha's lifts, landings and rams, its Tractor Beam and its Grapple Hook move another player only
if that player trusts the pilot (`/headoffice trust add`) or is on the pilot's team.

## Gene Ports

**In the prerelease**, once you’ve read DNA yourself and assembled or boarded a mecha, hover over an empty **Torso** slot at the Gantry. If no **Bio-Integration Port** is fitted, the tip explains the trade-off. You gain one serum slot and lose 20% of battery capacity.

**Before rebuilding**, count the saved serums on your frame. Each needs a Gene Port. If you removed the Bio-Integration Port, refit it before assembly. Upgrading a Bulwark to a Colossus or a Colossus to an Executive keeps those serums.

The Chimera has 3 Gene Ports, the Executive 4, and a **Bio-Integration Port** adds 1 to any frame. A player with hands
(**body** or **linked**, or a jar with a Manipulator Arm) **Uses** a Serum on the mecha from outside. Each port takes one
serum of load up to 8; blood type never matters, though a serum can still mutate or curdle. The bottle comes back. "This mecha has no Gene Port. Fit a
Bio-Integration Port at the Gantry."; "No room for another serum"; "Too heavy for this body: a host takes 6, a Gene
Port 8." Genes work at full strength in a mecha,
and Draconic Wings let any mecha fly (a host takes them but does not fly; a body cannot carry them, load 6). Fire the
active ones with **Sneak** + **Ability** and **Sneak** + **Secondary** (or the keys alone when no utility is fitted). Taking the mecha apart keeps the serums on the
frame. A Chimera's Graft adds a gene for a minute without using a port.

## Frames

Speed is against a player walking (1.0 = walking pace). Slots are Legs / Back / Core / Torso / Arm / Sensor.

| Frame | Stats | Limits |
| --- | --- | --- |
| **Hopper**<br>**Drive** Pogo Protocol<br>**Also** the first mecha | **Health** 60<br>**Armour** 6<br>**Battery** 100 kFE<br>**Speed** 1.3 | **Load / dry mass** 350 / 150 kg<br>**Heat cap / cooling a tick** 400 / 3<br>**Slots** 1/1/1/2/2/1 |
| **Bulwark**<br>**Drive** Heavy Lifting<br>**Also**  | **Health** 140<br>**Armour** 12<br>**Battery** 300 kFE<br>**Speed** 1.1 | **Load / dry mass** 800 / 320 kg<br>**Heat cap / cooling a tick** 800 / 5<br>**Slots** 1/2/1/3/2/2 |
| **Chimera**<br>**Drive** Graft<br>**Also** 3 Gene Ports; Medical Injector repairs it | **Health** 120<br>**Armour** 8<br>**Battery** 200 kFE<br>**Speed** 1.2 | **Load / dry mass** 700 / 220 kg<br>**Heat cap / cooling a tick** 700 / 6<br>**Slots** 1/1/1/3/2/1 |
| **Wheelhouse**<br>**Drive** Rush Hour<br>**Also** drives without legs; 2 passenger seats; cannot jump, so no Rocket Pack or Glider Wings, and Jump Jets fire only once it is already in the air (off a ledge) | **Health** 90<br>**Armour** 10<br>**Battery** 300 kFE<br>**Speed** 2.4 on built ground, 0.8 off-road | **Load / dry mass** 1000 / 300 kg<br>**Heat cap / cooling a tick** 600 / 4<br>**Slots** 0/2/1/2/1/1 |
| **Skitter**<br>**Drive** Dragline<br>**Also** walks without legs, climbs walls and clings to them; one arm | **Health** 100<br>**Armour** 10<br>**Battery** 200 kFE<br>**Speed** 1.2 | **Load / dry mass** 600 / 260 kg<br>**Heat cap / cooling a tick** 600 / 4<br>**Slots** 0/1/1/2/1/2 |
| **Kite**<br>**Drive** Talon Lift<br>**Also** flies by holding **Jump** (40 FE and 2 heat a tick aloft), no fall damage; walks without legs, so its Legs slot takes any Legs module; cannot fly overloaded; no Back slot | **Health** 70<br>**Armour** 6<br>**Battery** 250 kFE<br>**Speed** 1.2, much faster flying | **Load / dry mass** 280 / 120 kg<br>**Heat cap / cooling a tick** 500 / 6<br>**Slots** 1/0/1/1/2/1 |
| **Colossus**<br>**Drive** Siege<br>**Also** 2 arms and 2 shoulder hardpoints; too big for a nether portal | **Health** 300<br>**Armour** 18<br>**Battery** 1,000 kFE<br>**Speed** 0.9 | **Load / dry mass** 1800 / 700 kg<br>**Heat cap / cooling a tick** 1600 / 8<br>**Slots** 1/2/2/5/4/2 |
| **Executive**<br>**Drive** premium jingle<br>**Also** the Colossus, more so; 4 Gene Ports; too big for a nether portal | **Health** 360<br>**Armour** 20<br>**Battery** 2,000 kFE<br>**Speed** 1.0 | **Load / dry mass** 2000 / 750 kg<br>**Heat cap / cooling a tick** 2000 / 10<br>**Slots** 1/2/2/5/4/2 |

Idle drain: 2 FE a tick (Hopper, Kite), 3 (Chimera, Wheelhouse, Skitter), 5 (Bulwark), 8 (Colossus), 10 (Executive).
Every frame steps up one block, never drowns, and shrugs off most knockback. Frame tooltips list health, armour, load,
battery, slots and Gene Ports.

| Frame item | Recipe (crafting table, shaped) |
|---|---|
| **Hopper Frame** | 1 Collar Cam, 2 Mecha Plating, 3 Servo |
| **Bulwark Frame** | 4 Mecha Plating, 1 Collar Cam, 1 Netherite Scrap, 2 Servo |
| **Chimera Frame** | 2 Bio-Gel, 1 Collar Cam, 2 Mecha Plating, 1 Nether Wart Block, 2 Servo |
| **Wheelhouse Frame** | 4 Mecha Plating, 1 Collar Cam, 1 Minecart, 2 Servo |
| **Skitter Frame** | 4 Servo, 1 Collar Cam, 2 Mecha Plating, 1 Fermented Spider Eye |
| **Kite Frame** | 2 Phantom Membrane, 1 Collar Cam, 2 Mecha Plating, 2 Servo |
| **Colossus Frame** | 4 Mecha Plating, 1 Collar Cam, 2 Netherite Ingot, 1 Bulwark Frame, 1 Servo |
| **Executive Frame** | 4 Gold Block, 2 Synapse Chip, 2 Nether Star, 1 Colossus Frame |

All eight frames are animated: each builds itself on the pad, boots when you climb in, walks, turns, limps when hurt,
works its arms, vents, lets you out, and collapses when wrecked, with the real jar in its seat and every module on its
socket. Each has its own sounds, from the Bulwark's "Mecha cracks its neck" to the Executive's "Shoe taps impatiently",
every one with a subtitle. A parked mecha (standing still, nobody aboard) is drawn from a kept copy of its look, so a
yard full of parked machines costs about a tenth of the drawing time it used to. With Iris 1.8.12 and the shader pack BSL
Classic v10.0 or Complementary Reimagined r5.5.1 the copy is drawn through the pack's own programs, shadow included, and
a parked machine costs a fifth or less of what it did; under any other pack or Iris version parked machines are drawn as
before.

## Modules

58 modules in six kinds. Every module stacks to 1 and is made on a crafting table. Its tooltip gives what it does, its
slot and its mass, and its slider setting if it has one. FE costs are per use unless marked "a tick"; "standing" costs
are paid every tick while piloted. Every module shows on the machine where it is fitted.

![From behind and to one side, a Bulwark with every slot filled walks off and swings an arm up](../../images/full_loadout.gif)

*A Bulwark with every slot filled.*

<details>
<summary>All 58 mecha modules</summary>

**Legs.** A frame built on legs (Hopper, Bulwark, Chimera, Colossus, Executive) has one Legs slot, and it must hold one
that walks. The Kite walks on its own, so the modules here that do not walk fit only a Kite.

| Module | What it does | Recipe |
| --- | --- | --- |
| **Hydraulic Legs**<br>**Mass** 60 kg<br>**Key** – | Walks.<br>**Slider** Stride: 60% to 140% speed | 2 Servo, 4 Mecha Plating |
| **Spring Heels**<br>**Mass** 20 kg<br>**Key** **Jump** | Jumps higher. Kite only, and a Kite with charge takes off instead of jumping, so they work only on a flat battery.<br>**Slider** Tension: how high | 2 Piston, 2 Slime Block |
| **Anchor Clamps**<br>**Mass** 30 kg<br>**Key** – | Grip the ground: no knock-back while it stands; no fall damage. Kite only.<br>**Slider** none | 2 Anvil, 2 Mecha Plating |
| **Aqua Fins**<br>**Mass** 15 kg<br>**Key** – | Twice as fast in water; climbs out at the bank. Kite only.<br>**Slider** none | 2 Prismarine Shard, 2 Mecha Plating |
| **Sprint Servos**<br>**Mass** 25 kg<br>**Key** – | Up to 80% faster while there is power; 15 FE a tick while moving. Kite only.<br>**Slider** Boost: how much faster | 2 Redstone, 1 Servo |
| **Stilts**<br>**Mass** 35 kg<br>**Key** – | Walks; steps up two blocks.<br>**Slider** none | 2 Mecha Plating, 4 Iron Bars |
| **Arachnid Legs**<br>**Mass** 90 kg<br>**Key** – | Walks; walks up walls while powered (12 FE a tick on a wall). No fall damage while climbing.<br>**Slider** none | 4 String, 2 Servo, 1 Mecha Plating |
| **Hover Skirt**<br>**Mass** 50 kg<br>**Key** – | Walks; floats over ground, water and lava. No fall damage. Standing 30 FE and 2 heat a tick.<br>**Slider** Altitude: 0.5 to 2 blocks | 3 Mecha Plating, 2 Phantom Membrane |
| **Lava Treads**<br>**Mass** 40 kg<br>**Key** – | Walks; rises out of lava and puts out its own fire (20 FE and 3 heat a tick on lava, on top of the lava's own heat).<br>**Slider** none | 2 Magma Block, 1 Mecha Plating |

**Back**

| Module | What it does | Recipe |
| --- | --- | --- |
| **Jump Jets**<br>**Mass** 45 kg<br>**Key** **Jump** in mid-air | A burst upward. Three per landing, 600 FE and 15 heat each. "Jets spent. They refill when you land."<br>**Slider** Thrust: how high each burst lifts | 2 Fire Charge, 2 Blast Furnace, 1 Synapse Chip |
| **Rocket Pack**<br>**Mass** 110 kg<br>**Key** hold **Jump** | Flight while its thrust beats the mecha's mass: climbs, or sinks slowly while falling. 120 to 300 FE and 6 heat a tick while climbing.<br>**Slider** Thrust: 200 to 800 kg | 2 Blaze Rod, 1 Synapse Chip, 2 Fire Charge |
| **Glider Wings**<br>**Mass** 40 kg<br>**Key** hold **Jump** | Glide where you look while falling. No fall damage while gliding. Works on a flat battery.<br>**Slider** none | 2 Phantom Membrane, 1 Mecha Plating |
| **Cargo Hold**<br>**Mass** 80 kg<br>**Key** **Swap** | 27 slots; see *Passengers and the Cargo Hold*.<br>**Slider** none | 5 Mecha Plating, 1 Chest |
| **Passenger Pod**<br>**Mass** 120 kg<br>**Key** – | One passenger seat for a player in **body** or **linked** form.<br>**Slider** none | 3 Glass, 2 Mecha Plating, 1 White Wool |
| **Radiator Fins**<br>**Mass** 30 kg<br>**Key** – | Sheds 4 more heat a tick; the fins open when it runs hot.<br>**Slider** none | 3 Iron Bars, 3 Mecha Plating |
| **Battery Rack**<br>**Mass** 70 kg<br>**Key** – | +125 kFE battery.<br>**Slider** none | 3 Leyden Jar, 3 Mecha Plating |
| **Ender Satchel**<br>**Mass** 15 kg<br>**Key** **Ability** | Utility: opens your ender chest. 2,000 FE.<br>**Slider** none | 2 Mecha Plating, 1 Ender Chest |
| **Smoke Mortar**<br>**Mass** 35 kg<br>**Key** **Ability** | Utility: a smoke cloud 8 blocks across where you aim (up to 24 blocks), 10 seconds. Blinds what is inside; mobs in it lose their target. 2,000 FE, 10 heat.<br>**Slider** none | 1 Campfire, 2 Mecha Plating, 1 Dispenser |
| **Missile Pod**<br>**Mass** 90 kg<br>**Key** **Ability** | Utility: four homing **Micro-Missiles** (fewer if the charge runs out), shared in turn between what you aim at (up to 48 blocks) and the nearest hostiles within 32; with no target they fly straight. 4 to 12 damage a hit and a small blast that breaks no blocks. 4,000 FE each.<br>**Slider** Warhead: damage, and 10 to 30 heat a missile | 3 Firework Rocket, 2 Mecha Plating, 1 Synapse Chip |

**Core**

| Module | What it does | Recipe |
| --- | --- | --- |
| **Galvanic Stack**<br>**Mass** 25 kg<br>**Key** – | 10 FE a tick, always, parked too.<br>**Slider** none | 1 Galvanic Pile, 1 Mecha Plating |
| **Combustion Kernel**<br>**Mass** 60 kg<br>**Key** – | Burns furnace fuel from the Cargo Hold: up to 80 FE (and 0.2 heat) a tick (a coal is 16,000 FE). Keeps burning while parked, full or not.<br>**Slider** none | 4 Mecha Plating, 1 Blast Furnace, 1 Neuro-Copper Wire |
| **Bio-Reactor Core**<br>**Mass** 50 kg<br>**Key** – | Eats from the Cargo Hold: Bio-Gel 20,000 FE, a Plasma Vial 10,000, food 2,000 a point of hunger. Up to 60 FE and 2 heat a tick.<br>**Slider** none | 4 Mecha Plating, 1 Bio-Gel, 1 Smoker |
| **Capacitor Bank**<br>**Mass** 50 kg<br>**Key** – | +500 kFE battery.<br>**Slider** none | 3 Leyden Jar, 2 Mecha Plating, 1 Synapse Chip |
| **Fusion Bottle**<br>**Mass** 140 kg<br>**Key** – | Burns Plasma Pellets from the Cargo Hold or your inventory, 1,000,000 FE each. Very hot.<br>**Slider** Output: 150 to 600 FE and 3.75 to 15 heat a tick | 2 Tinted Glass, 1 Nether Star, 2 Mecha Plating, 1 Beacon |

**Torso**

| Module | What it does | Recipe |
| --- | --- | --- |
| **Mecha Armour Plating**<br>**Mass** 60 kg<br>**Key** – | Takes 10 to 30% off every hit.<br>**Slider** Thickness: how much | 5 Mecha Plating, 1 Iron Block |
| **Thorn Plating**<br>**Mass** 50 kg<br>**Key** – | A melee attacker takes 30% of the hit back.<br>**Slider** none | 2 Cactus, 1 Mecha Plating |
| **Fire Suppression**<br>**Mass** 25 kg<br>**Key** – | Mecha cannot burn; mecha and pilot are put out.<br>**Slider** none | 2 Water Bucket, 1 Mecha Plating |
| **Life Support Recycler**<br>**Mass** 20 kg<br>**Key** – | While powered, keeps the pilot's saline and charge full and mends the jar's glass one point every 30 seconds. Standing 10 FE a tick.<br>**Slider** none | 2 Saline Recycler, 1 Mecha Plating |
| **Signal Booster**<br>**Mass** 15 kg<br>**Key** – | A Relay Mast that walks: with charge in it, your head reaches the mecha within your goggles' range and the mecha reaches your body within 96 blocks, for you and those you trust. Standing 20 FE a tick.<br>**Slider** none | 1 Relay Mast, 2 Mecha Plating, 1 Synapse Chip |
| **Solar Skin**<br>**Mass** 20 kg<br>**Key** – | 15 FE a tick by day under open sky.<br>**Slider** none | 3 Daylight Detector, 3 Mecha Plating |
| **Coolant Loop**<br>**Mass** 45 kg<br>**Key** – | Sheds 6 more heat a tick.<br>**Slider** none | 2 Packed Ice, 1 Mecha Plating |
| **Reactive Armour**<br>**Mass** 70 kg<br>**Key** – | Takes 40% off explosions and projectiles, 6 charges; one comes back every 30 seconds for 5,000 FE.<br>**Slider** none | 2 TNT, 1 Mecha Plating |
| **Energy Shield**<br>**Mass** 40 kg<br>**Key** – | Takes part of each hit on the battery instead, 1,000 FE (and 1 heat) a point of damage, while the battery lasts. Standing 40 FE and 4 heat a tick.<br>**Slider** Strength: 25 to 100% of the hit | 2 Amethyst Shard, 3 Mecha Plating, 1 Synapse Chip |
| **Medical Injector**<br>**Mass** 30 kg<br>**Key** – | Once a second, each player aboard under the threshold gets 4 health for 1 Bio-Gel (Cargo Hold or your inventory). A hurt Chimera mends 1 health a second, 20 health a Bio-Gel.<br>**Slider** Threshold: 0 to 100% health | 2 Bio-Gel, 1 Syringe, 3 Mecha Plating |
| **Stealth Field**<br>**Mass** 30 kg<br>**Key** – | Mobs more than 4 blocks off lose track of you. Any arm drops it for 3 seconds. Standing 200 FE and 8 heat a tick.<br>**Slider** none | 2 Eye of Ender, 3 Mecha Plating, 1 Synapse Chip |
| **Tesla Coil**<br>**Mass** 60 kg<br>**Key** – | Once a second, arcs hit up to 3 nearby hostiles (10 heat when it does). 100 to 400 FE a tick while piloted.<br>**Slider** Voltage: reach 3 to 6 blocks, 2 to 6 damage | 1 Tesla Node, 1 Mecha Plating |
| **Workbench**<br>**Mass** 10 kg<br>**Key** **Ability** | Utility: a crafting grid. Free.<br>**Slider** none | 1 Crafting Table, 1 Mecha Plating |
| **Bio-Integration Port**<br>**Mass** 40 kg<br>**Key** – | One Gene Port on any frame; the battery holds 20% less.<br>**Slider** none | 2 Bio-Gel, 1 Injection Rig, 2 Mecha Plating, 1 Synapse Chip |

**Arms.** Fitted to an arm slot, or on a Colossus or Executive a shoulder hardpoint, which fires with the arm below it
(the Riot Shield works only on an arm). **Attack** works the left, **Use** the right. "Nothing in reach. Aim at
something." and "That arm is still cycling. One moment." apply throughout.

| Module | What it does | Recipe |
| --- | --- | --- |
| **Drill Arm**<br>**Mass** 70 kg<br>**Key** hold | Mines the block within 6 as an iron pickaxe would, 50 FE and 1 heat a block, into the Cargo Hold if fitted. "This ground is protected. Dig somewhere else." Never a suspicious block: "That is a find. Brush it where it lies."<br>**Slider** Torque: speed; from 50% a 3x3 head at half speed | 3 Diamond, 1 Iron Block, 1 Servo |
| **Chainsaw Arm**<br>**Mass** 60 kg<br>**Key** press, hold | On a creature within 4: 8 damage, 40 FE. Held on a log for under a second: fells the whole tree (up to 128 logs), 40 FE and 0.5 heat a log. "The chainsaw wants a creature or a log. Aim at one."<br>**Slider** none | 3 Iron Ingot, 2 Shears, 1 Servo |
| **Hydraulic Fist**<br>**Mass** 90 kg<br>**Key** press | On a creature within 4.5: 10 to 22 damage and knockback. 300 to 1,500 FE, up to 4 heat. Once every 0.6 seconds.<br>**Slider** Force: damage, knockback and cost | 5 Piston, 1 Servo |
| **Grapple Hook**<br>**Mass** 30 kg<br>**Key** press | A creature within 32 is yanked to you; otherwise you are pulled to the block you aim at. 800 FE a throw, hit or miss, once a second. A player is yanked only if they trust you (teammates count); otherwise the hook stays put and costs nothing: "... has not authorised handling. Ask them to trust you."<br>**Slider** none | 2 Tripwire Hook, 1 Servo |
| **Tractor Beam**<br>**Mass** 50 kg<br>**Key** press, hold | Grab a creature or a loose block within 24, hold to carry it, let go to drop it. 80 FE a tick. "The beam won't take that. It isn't yours to move." A suspicious block: "That is evidence. Brush it where it lies." A player is taken only if they trust you (teammates count): "... has not authorised handling. Ask them to trust you."<br>**Slider** none | 1 Telekinesis Module, 1 Servo |
| **Rivet Gun**<br>**Mass** 45 kg<br>**Key** hold | Five rivets a second, one Iron Nugget (Cargo Hold or inventory), 30 FE and 0.5 heat each. "Out of rivets. Carry iron nuggets."<br>**Slider** none | 2 Iron Ingot, 1 Crossbow, 1 Servo |
| **Riot Shield**<br>**Mass** 80 kg<br>**Key** hold | Hits from the front do a fifth of their damage.<br>**Slider** none | 5 Mecha Plating, 1 Shield |
| **Manipulator Hand**<br>**Mass** 30 kg<br>**Key** press | Uses your selected hotbar item like a hand on a block within 6 or in the air; a creature within 6 is hit with it. 50 FE.<br>**Slider** none | 3 Iron Ingot, 1 Servo |
| **Excavator Scoop**<br>**Mass** 80 kg<br>**Key** hold | Digs 3x3 of dirt, sand and gravel at a time, 20 FE a block, into the Cargo Hold if fitted. Suspicious sand and gravel are left standing: "Skipped 2 suspicious blocks. Those are for a brush."<br>**Slider** none | 4 Iron Shovel, 1 Servo |
| **Flamethrower**<br>**Mass** 50 kg<br>**Key** hold | A cone of fire 7 blocks long. Sets creatures alight for 4 seconds, 1 fire damage a hit. 60 FE and 8 heat a tick.<br>**Slider** Spread: narrow to wide cone | 2 Blaze Powder, 1 Fire Charge, 1 Servo |
| **Arc Cannon**<br>**Mass** 85 kg<br>**Key** press | A bolt to the first creature within 16 that jumps on to up to three hostiles nearby. 6,000 FE, 25 heat. "That arm needs 6 kFE. Recharge at the Assembly Gantry."<br>**Slider** Charge: 8 to 16 damage, 0.5 to 2 seconds between shots | 2 Lightning Rod, 1 Tesla Node, 1 Servo |
| **Hemo-Syringe**<br>**Mass** 25 kg<br>**Key** press | On a creature within 4: 4 damage, the frame mends a tenth of it, and a Blood Sample (quality up to 80, less from a hurt, poisoned or burning creature) goes to the Cargo Hold or your inventory. 20 FE. "Players don't give blood here. Aim at a creature." Like the hand syringes it does not get through the thick hide of a boss, the Elder Guardian or the Warden: "Its hide is too thick: use a Leviathan Needle". A bloodless creature is not jabbed either; the line names the tool it takes, "Wrong tool for this creature. Use the Oil Tap." for an iron golem.<br>**Slider** none | 1 Precision Syringe, 1 Servo |
| **Harvester**<br>**Mass** 10 kg<br>**Key** press | Picks and replants every ripe crop in a 5x5 around where you aim, 10 FE a crop. "Nothing ripe there. Come back at harvest."<br>**Slider** none | 3 Iron Hoe, 1 Servo |
| **Welding Torch**<br>**Mass** 30 kg<br>**Key** hold | Mends the mecha you aim at within 5, or your own, 2 health a second; one Mecha Plating from the Cargo Hold per 20 health. 80 FE and 6 heat a tick.<br>**Slider** none | 1 Blaze Rod, 1 Flint and Steel, 1 Servo |
| **Plasma Lance**<br>**Mass** 120 kg<br>**Key** hold | A beam 32 blocks long. 1 damage a hit and sets the target alight for 3 seconds. 600 FE and 15 heat a tick.<br>**Slider** none | 2 End Rod, 1 Plasma Pellet, 1 Servo |

**Sensors**

| Module | What it does | Recipe |
| --- | --- | --- |
| **Night Optics**<br>**Mass** 5 kg<br>**Key** – | Night vision for the pilot while powered. 2 FE a tick.<br>**Slider** none | 1 Lens, 1 Golden Carrot, 1 Servo |
| **Bio-Scanner**<br>**Mass** 5 kg<br>**Key** – | Reads out the creature under your crosshair on the HUD: "Cow: 8 / 10 health, Warm blood". 1 FE a tick.<br>**Slider** none | 1 Lens, 1 Synapse Chip |
| **Thermal Imaging**<br>**Mass** 8 kg<br>**Key** – | Living things within 32 blocks glow, for everyone who can see them. 10 FE and 1 heat a tick.<br>**Slider** none | 1 Lens, 1 Glow Ink Sac, 1 Servo |
| **Ore Scanner**<br>**Mass** 12 kg<br>**Key** **Ability** | Utility: marks ores around you for 5 seconds, for your eyes only. 4,000 FE per 8 blocks of radius, 6 heat.<br>**Slider** Radius: 8 to 24 blocks | 1 Lens, 1 Compass, 1 Block of Redstone |
| **Target Lock**<br>**Mass** 5 kg<br>**Key** – | While powered, your aim drifts onto a hostile within 24 blocks near the crosshair. 2 FE a tick.<br>**Slider** none | 1 Lens, 1 Synapse Chip, 1 Redstone |

</details>

A utility that cannot pay: "Missile Pod needs 4 kFE. Charge it at the Assembly Gantry."

**Prerelease.** Place or open an Assembly Gantry to unlock the recipes. Assemble or board a mecha to earn [Mecha Division](advancements.md#mecha-division).

Other milestones include **Corporate Ladder** (assemble a
mecha), **Corner Office** (climb into its cockpit), **Chairman of the Board** (build an Executive),
**Heavy Is the Head** (pilot a Colossus or an Executive), **Golden Parachute** (be thrown clear by it), **Frequent
Flyer** (30 seconds aloft in one Kite, all its flights counted together), **Chimera** (give a mecha five or more genes). Jade,
if installed, shows a mecha's charge, heat and mass, and any genes it carries.

---

← [Drive a robot](shells.md) · [Player handbook](README.md) · [Find and splice genes](genetics.md) →
