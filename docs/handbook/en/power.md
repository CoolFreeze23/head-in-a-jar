[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/power.md)

# Power and life-support blocks

Start with a Galvanic Pile. Add charging, saline production and a Cradle when you can afford to leave your head at home.

[Two blocks tall](#two-blocks-tall) · [Galvanic Pile](#galvanic-pile) · [Leyden Jar](#leyden-jar) · [Tesla Node](#tesla-node) · [Charging Dock](#charging-dock) · [Relay Mast](#relay-mast) · [Relay Mast Mk II](#relay-mast-mk-ii) · [Signal Jammer](#signal-jammer) · [Saline Mixer](#saline-mixer) · [Life Support Cradle](#life-support-cradle) · [Safety Placard](#safety-placard) · [Materials](#materials)

![The company machines standing in a row by day, the Separation Chair nearest, the rest running away into the distance](../../images/machine_row.png)

Check the **lamp** on the front of a Noggin & Sons machine to see what it’s doing. Watch the moving parts or turn on subtitles to identify each machine by sound.

| Lamp | Means |
|---|---|
| Dark | Off: no power, or nothing to do (**Use** it with an empty hand to see which) |
| Green | Ready |
| Amber | Waiting for something you can fix: an output full, an input missing, a jar full |
| Amber, pulsing | Working |
| Dim amber, pulsing | Working short of power |
| Red, for two seconds | It has just refused you |

A refusal also says why in one line, plays "Noggin & Sons declines" and rattles the part it concerns.

**Powering things.** Every machine takes FE (Forge Energy) from any side, its upper half included: a Galvanic Pile,
Leyden Jar or unlinked Tesla Node touching it, a linked Tesla Node, or another mod's cables. Those three push power out
only from their lower half; a cable can draw from either half. 1 kFE is 1,000 FE; mB is a thousandth of a bucket. **Use** a power block with an empty
hand to see its charge.

## Two blocks tall

Most machines stand two blocks tall. Of the twenty-two rebuilt machines only the Signal Jammer, the Employee Mount, the Neural Socket, the Safety Placard
and a placed Jarred Head fit in one. A tall machine needs the block above it free when you place it: "No headroom.
Needs two blocks of height." Its upper half (a block of its own, **Machine (upper half)**) is part of the machine: clicking it clicks the machine, breaking it breaks
the machine (which drops as usual), and hoppers, pipes and cables connect to either half.

**Machines from an older world.** A machine placed before 0.4.0 takes the block above it on its first tick, if that
block is empty (air, grass, a snow layer). If anything else is there, nothing is replaced: the machine stays one block
high and works as before, but only its lower half is drawn. On the Life Support Cradle, Charging Dock, Body Printer,
Cerebral Array, Leyden Jar and Relay Mast the lamp is in the upper half and is not drawn either. Break the block above
and the machine takes its upper half within two seconds. Machines that had no facing before (the Galvanic Pile, Life
Support Cradle, Charging Dock, Tesla Node, both Relay Masts, Signal Jammer and Leyden Jar) now face north. Everything
they held is kept.

## Galvanic Pile

![A Galvanic Pile at work: the press screw turning a quarter at a time, sparks at the terminals, the lamp pulsing amber](../../images/galvanic_pile.gif)

*The Galvanic Pile at work after meat goes in: **Use** rotten flesh on it.*

**Build the Pile.** Put six copper ingots in the two outside columns of a crafting table. In the middle column, place a Neuro-Copper Wire above and below any one fuel from the table. The recipe consumes that piece.

**Power the chair.** As a body, use the Pile with more fuel in hand. The Pile queues as much of the held stack as fits. Split it first if you want to save some. Its slot holds one stack of a single kind. A hopper works too. These amounts assume the default 40,000 FE operation and no other machines drawing power.

| Fuel | FE per item | Items to burn | Total FE |
| --- | ---: | ---: | ---: |
| Rotten flesh | 4,000 | 10 | 40,000 |
| Spider eye | 6,000 | 7 | 42,000 |
| Raw meat or raw fish | 3,000 | 14 | 42,000 |

Face the Pile and place the [chair](chair.md#what-it-needs) on the ground directly in front of its base. Leave room on the patient’s left for the tray. Watch the chair’s power bar. The Pile can read zero while transferring energy.

Aim at the ground while holding the chair. A tick beside the bolt confirms contact with the Pile. A red X marks a block to clear.

- It burns 20 FE a tick into its own 50,000 FE store, and shares it evenly, up to 1,000 FE a tick each, among the
  machines touching its lower half. **Use** it with an empty hand to see its charge and fuel.
- At work the handle turns the press screw a quarter at a time, a spark jumps the terminals, the meat smokes a little
  and now and then twitches. The press sinks as each piece burns. A new piece winds the handle back; the last one
  leaves the press with a sigh.
- If the Pile refuses fuel, check for a full slot or a different item already in it. Cooked food won’t burn. The company has standards.

### Check fuel with a comparator

Put the back of a comparator against either half of the Pile. It reads the waiting fuel stack. A half stack gives **8** and a full stack gives **15**. The last piece keeps the signal at **1** while it burns. At **0**, the Pile needs more fuel, even if there is energy left in its buffer.

For an empty-fuel lamp, run the comparator into a solid block with a redstone torch on its side. The torch lights when the last piece runs out.

## Leyden Jar

![A Leyden Jar beside a Galvanic Pile, the charge cells in its windows lighting as it fills](../../images/leyden_jar.gif)

*A Leyden Jar filling from the pile behind it: its cells light up as the charge rises.*

**Leyden Jar**: wire on top; glass, copper block, glass; glass, ingot, glass. A glass battery in a carrying cage.

- Holds 250,000 FE. Takes up to 2,000 FE a tick, and gives up to 2,000 FE a tick to every machine touching its lower
  half. It never feeds another Leyden Jar, beside it or stacked above or below it.
- Nothing on it moves. Its charge shows as lit cells in three windows, in four steps; the lamp pulses while it fills,
  and a spark snaps from the knob when it is full.

## Tesla Node

![Two linked Tesla Nodes facing each other, a crackling arc running between their balls](../../images/tesla_node.gif)

*Two linked Tesla Nodes passing power: link them with the Surgical Wrench, sender first.*

**Tesla Node**: lightning rod; wire, copper block, wire; three ingots. A small Tesla coil with a ball riding its ring.

- Holds 10,000 FE and takes up to 2,000 FE a tick. Linked, it sends up to 2,000 FE a tick to the node it is linked to,
  up to 16 blocks away, losing 5%. Unlinked, it feeds the machines touching its lower half (but not other nodes); so does the
  receiving node of a linked pair.
- **Surgical Wrench** (shaped: an ingot top middle; a wire in the centre with an ingot to its right; an
  ingot bottom left): **Use** the sending node ("Sending node chosen: now
  use the receiving node"; the node looks round for its partner), then the receiving one ("Tesla Nodes linked").
  **Sneak** and **Use** a node to unlink it. Either half of a node will do. Each click that works turns the wrench a
  quarter turn in three ratchet clicks.
- Each node's ball turns to face its partner. While power flows the sender's ring spins, a crackling arc joins the two
  balls with a bead running toward the receiver, and once a second the ring kicks and the ball lights up. The
  `photosensitive` option in the client config turns the kick and the light off.
- Refusals: "Too far: nodes reach 16 blocks. Put one closer.", "A node can't send to itself. Use a second node.",
  "This node sends nowhere. Unlink it at the sending node." The wrench on any other company block: "The wrench only
  links each Tesla Node. Nothing to adjust here."

## Charging Dock

![A head in its jar on a Charging Dock: the knife switch closes and the dial needle climbs](../../images/charging_dock.gif)

*A head set down on a Charging Dock: carrying your head, **Use** the dock.*

**Charging Dock**: copper ingot, wire, copper ingot; ingot, redstone block, ingot. A charging plate with a knife
switch and a dial.

- Holds 20,000 FE and takes up to 2,000 FE a tick. It charges a jar standing on its plate at 500 FE a tick, or your
  own head set down on it while you are out in your body: carrying your head, **Use** the dock and the head goes onto
  the plate. "Charging Dock: charging, 40%." and, when it is done, "Charging Dock: your jar is fully charged."
- A head set down on the plate sits side-on to the dock's column, and swapping into it wakes you facing that way, so
  your view, your crosshair and a third-person camera are clear of the dock.
- When a jar or a head is on the plate the switch closes and the needle follows its charge from E to F; sparks fly
  while it charges and a bell rings when it is full. With nothing left to give, the switch drops open and the needle
  sinks below E.
- **Use** it with an empty hand to see its charge. With no charge at all it refuses: "The Charging Dock is empty.
  Feed it from a Galvanic Pile or a cable."

## Relay Mast

![A Relay Mast turning its dish round](../../images/relay_mast.gif)

*A Relay Mast turning its dish along the link it carries.*

**Relay Mast**: lens; wire, ingot, wire; ingot. A pole with a dish.

- Relays your link 96 blocks (see [Link quality](life-support.md#link-quality)). Holds 100,000 FE, takes up to 2,000 FE a tick and
  uses 1 FE a tick (about 83 minutes on a full charge), even while its chunk is unloaded. A Cartographer on staff adds
  half again to its reach.
- While it carries a link, the dish turns toward the next mast in the chain (the last one toward your body) and the
  lamp pulses. Its aviation lamp is lit while it has power. Without power the dish droops. It flinches at a lightning
  strike within 32 blocks while it rains.

## Relay Mast Mk II

![A Relay Mast Mk II turning its dish round on its tripod](../../images/relay_mast_mk2.gif)

*A Relay Mast Mk II turning its dish to a new hop.*

**Relay Mast Mk II**: Synapse Chip; wire, Relay Mast, wire; gold block. As the Mast, 192 blocks. Its lamp stage rises
over the dish while it carries a link, and its beacon glows while it has power.

## Signal Jammer

![A powered Signal Jammer, its turbine spinning on top](../../images/signal_jammer.gif)

*A powered Signal Jammer, its turbine turning.*

**Signal Jammer**: wire, Synapse Chip, wire; amethyst, ingot, amethyst; wire, redstone block, wire. One block tall,
with a turbine on top.

- Cuts other people's link to 30% within 16 blocks. Whoever placed it, those they trust and their team are spared. A
  jammer placed by a command has no owner and spares nobody. Holds 100,000 FE and uses 4 FE a tick.
- Powered, its turbine idles round. When it cuts someone's link the turbine spins up hard, it crackles, and the grille
  fills with static.

## Saline Mixer

![A Saline Mixer at work, the canister caps lifting and saline bubbling in the tank](../../images/saline_mixer.gif)

*The Saline Mixer mixing a batch: it starts by itself once water and ingredients are in.*

**Saline Mixer**: ingot, bucket, ingot; wire, cauldron, wire; ingot, redstone, ingot. A soda fountain.

- 1,000 mB water + sugar + kelp (or dried kelp) + redstone + 2,000 FE over 10 seconds = 1,000 mB saline. It starts by
  itself once everything is in; a batch that runs short waits where it stopped. A Fisherman on staff mixes 25% faster.
- Holds 4,000 mB of water, 4,000 mB of saline and 20,000 FE (up to 1,000 FE a tick). **Use** it to open its screen.
  **Use** a water bucket on it to pour the water in, an empty bucket to take 1,000 mB of saline out. Glass bottles in
  its bottle slot fill at 250 mB each. Pipes put water in and take saline out.
- Hover over a gauge to read the amount and capacity. When the panel says **Glass bottle in the top right**, add empty bottles there. Collect the filled bottles on the right.
- Mixing, the caps on the sugar, kelp and redstone canisters lift in turn and drop a dose, the paddle turns and the
  saline bubbles. Bottling, the tap is pulled and saline runs into the bottle. A flag goes up when bottles are ready.
  The tank and the water sight glass show how full they are.
- Refusals: "Not enough Cranial Saline in the Saline Mixer to fill a Bucket." and, for the wrong liquid, "The Saline
  Mixer doesn't take Lava. Check what it runs on."

**Crafting by hand** gives two bottles of Cranial Saline from a water bottle, sugar, redstone and either kelp or seagrass. The Mixer accepts kelp or dried kelp in its plant slot. Save seagrass for the crafting grid.

Use an empty bucket on the Mixer for a **Bucket of Cranial Saline**. A bottle holds 250 mB and a bucket holds 1,000 mB. Bottles top up a jar. Both containers fill the Cradle and the Body Printer. Poured out, saline is a teal liquid you can swim in.

## Life Support Cradle

![A head docked in a Life Support Cradle: the blanket laid over it and the bellows on the back rising](../../images/life_support_cradle.gif)

*A head docked in the Cradle: carrying your head, **Use** the empty Cradle.*

**Life Support Cradle**: glass, gap, glass; wire, gap, wire; three ingots. A wingback armchair that keeps a head
alive.

- Holds one docked head, safe from all harm. Each second it refills the head's saline from its 4,000 mB tank, gives up
  to 10,000 FE of charge and uses 100 FE; every 10 seconds it mends a point of glass. The saline and glass work without
  power; the charge needs it. A docked head drinks no saline. It holds 50,000 FE (up to 2,000 FE a tick). Broken, it
  sets the head down. It does not change the link.
- **Docking a head**: carrying your head, **Use** the empty Cradle. As a jar, **Use** it to climb onto its cushion
  ("You settle into the Cradle. Swap now and your head stays docked."). Sitting there you are kept topped up as a
  docked head is, from the same tank and buffer; **Swap** and your head stays docked. Or have one within 3 blocks of
  the Separation Chair when you are operated on. To take the head out, **Use** the Cradle with a Head Satchel on you.
- Docking, the hose swings onto the jar's valve and a blanket is laid over its lap. With power, the bellows on its back
  breathes slowly for as long as the head is there. Undocking puts hose and blanket back. The saline bag shows its
  level.
- Anyone else who uses it hears whose head it holds and, if it lacks power or saline, what to bring: "This Cradle has
  no power. Put a Galvanic Pile beside it.", "This Cradle has no saline to give. Fill it with Cranial Saline." or "No
  power, no saline. Put a Galvanic Pile beside it; fill with Cranial Saline." Other refusals: "The Cradle is empty. Carry
  your head here in a Head Satchel and use it.", "Your head is docked here. Bring a Head Satchel to take it out.", "The
  Cradle's tank is full. Keep the bottle.", "The Cradle takes Cranial Saline only.", "No room to climb in. Clear the
  space above the Cradle."
- **Rehydration Therapy**, for a dried ghast (with Vanilla Backport) or, since 0.8.4, a downsized head (see
  [Rehydration Therapy](downsizing.md#rehydration-therapy)). **Use** a dried ghast on a Cradle with no head, power and at least
  100 mB of saline. It sits in the chair under the blanket for four stages of about a minute (100 mB of saline a
  stage, 100 FE a second), going from grey and grimacing to white and smiling and floating a little higher each stage,
  while the bellows quicken and the chart on the arm gets a red tick. Then the blanket is flung onto the arm and a
  ghastling floats out, on Work Experience: "Your new colleague is ready. It is a little damp." Dry or unpowered, it
  waits; broken, the dried ghast comes back ("Therapy interrupted. It will have to start again."). With an empty hand:
  "In rehydration: stage 2 of 4. Please do not tap the glass." No head docks while anything is in therapy. The chart
  hangs on every Cradle, blank when nobody is in.

### Monitor a Cradle

Put the back of a comparator against either half. A docked head or a patient in therapy counts as an occupant. A jar sitting on the cushion has yet to check in.

| Signal | What it means |
| --- | --- |
| **0** | The seat is free, regardless of supplies. |
| **1** | Occupied with no power. Check the power supply first. |
| **2** | Occupied and powered with an empty saline tank. |
| **3–15** | Occupied and powered. The signal rises with the saline level. Half full gives **9** and full gives **15**. |

### Travel Expenses

1. Leave your head in a Cradle and take your linked body mining in the same dimension.
2. Pick a spot where **you and the ore are at least 32 blocks away horizontally**. Keep signal on the link. At ground level, 32 to 36 blocks is within the 48-block range of Relay Goggles Mk I.
3. Mine the ore yourself and pick up a drop. When the sample notice appears, bring one item of that kind back to **within three blocks** of the same Cradle. Leave the head docked until you get the advancement.

Payroll reimburses **25 XP** once. You keep the sample. Lost it? Mine another ore. If you switched back to your head, dock again and start a new trip.

## Safety Placard

![A Safety Placard on a stone-brick wall used fourteen times, a notice a second: from "HEADS MUST BE SECURED AT ALL TIMES" through "DOLORES IS LISTENING" to the two new ones, "QUIET FLOOR: THE WARDEN IS WORKING" and "PLEASE DO NOT TAP THE GLASS"](../../images/safety_placard.gif)

*A Safety Placard changing notices: **Use** it.*

**Safety Placard**: yellow dye, black dye, yellow dye; yellow dye, ingot, yellow dye (makes 4). Hangs on a wall.
**Use** it to show the next of twenty-seven company notices, from "HEADS MUST BE SECURED AT ALL TIMES" to "THE IN-TRAY IS
COPPER", "A HEALTHY BODY IS A PRODUCTIVE BODY" among them; with Vanilla Backport, three more for new starters. Six have
pictures: a brush and a struck-out pickaxe for "BRUSH, DO NOT BREAK", a tentacle patting a head for "MIND THE
TENTACLES", a jarred head pushed into a smile for "THE GHAST IS HAPPY. BE LIKE THE GHAST", and, in copper, a retired
golem beside a piggy bank for "COPPER IS NOT A PENSION PLAN", a honeycomb and the golem in a red ring for "DO NOT WAX
YOUR COLLEAGUES", and a letter going into an open copper chest for "THE IN-TRAY IS COPPER". The notice is painted on
the board in your game's language, and read out above your hotbar.

## Materials

| Material | Recipe |
|---|---|
| **Surgical Steel Blend** | Iron ingot, bone meal and coal or charcoal, in any order |
| **Surgical Steel Ingot** | smelt (10 s) or blast (5 s) the blend; nine from a block |
| **Block of Surgical Steel** | nine ingots |
| **Neuro-Copper Wire** | copper ingot, redstone, copper ingot in a row (makes 4) |
| **Lens** | glass, amethyst shard, glass in a row |
| **Servo** | piston on top; ingot, wire, ingot below |
| **Synapse Chip** | quartz, wire, quartz; gold ingot, lapis, gold ingot below |
| **Excision Head** | Block of Surgical Steel on top; servo, lens, shears; redstone block below |
| **Booth Console** | wire, glass pane, wire; ingot, repeater, ingot; wire below |
| **Replacement Blade** | two ingots and a diamond, shapeless |

---

← [Choose a jar and camera](gear.md) · [Player handbook](README.md) · [Upgrade your jar](modules.md) →
