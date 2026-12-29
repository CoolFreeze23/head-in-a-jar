[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/modules.md)

# Jar modules

Check the slot, power and control each upgrade needs before you fit it.

[Fitting a module](#fitting-a-module) · [What a jar costs to run](#what-a-jar-costs-to-run) · [Telekinesis](#telekinesis) · [Lacrimal Laser](#lacrimal-laser) · [Wheels, and tipping over](#wheels-and-tipping-over) · [Propeller](#propeller) · [All jar modules](#all-jar-modules)

A head in a jar is a head. Modules are how Noggin & Sons makes it an employee again.

## Fitting a module

- Craft your modules before surgery or while controlling your linked body. Keep them in your inventory. It stays with your head, and a jar can’t use a crafting table.
- After surgery, **Swap** to your jar and open the **Jar menu**. Drag a module into an open slot or Shift-click it in your inventory. Remove it the same way.
- One of each kind per jar. A second **Telekinesis Module** simply won't go in.
- Slots: **Life Support Jar** 3, **Compact Jar** 3, **Reinforced Jar** 5, **Executive Jar** 7. Slots your jar doesn't
  have are shown shut; point at one and it names the jar that has it.
- Each module's tooltip says to fit it from the **Jar menu**; the Telekinesis Module, Lacrimal Laser and Wheels also
  name the key that works them, as you have bound it.
- The **Jar menu** opens as a **jar**, **hosted**, **pilot** or in a **socket**. As a **linked** body it says "The jar
  menu is with your head. Swap to it first." With your head still on: "Your head is still on. The jar menu is for a
  head in a jar."
- The menu also shows your charge, a feed slot (Redstone 5,000 FE a dust, 45,000 FE a block; Saline Bottles and Glass
  Patches go in too), **Let go** and **Courier**.
- When you put your head back on, every module comes back to you with an empty jar of the same kind. If the jar
  breaks for real, the modules drop where it broke.

## What a jar costs to run

- **Charge:** a Life Support or Compact Jar holds 100,000 FE, a Reinforced Jar 250,000 FE, an Executive Jar 500,000 FE.
- **Keeping the head alive:** 2 FE every tick (40 FE a second) while you are the jar, whatever else you do. A full
  basic jar lasts about 42 minutes on that alone (config `idleDrain`, `maxCharge`).
- **With a Manipulator Arm**, as a **jar**: every attack, every block broken and every block placed costs 200 FE.
- Modules whose tooltip says "Uses charge" spend charge and stop working at 0 FE. Those whose tooltip says "Needs some
  charge" spend nothing of their own but stop at 0 FE too; the table says which.
- A key pressed with no module behind it makes the jar glug and says "No Telekinesis Module fitted. Fit one from the
  jar menu" (with the key). A module fitted on an empty jar says "The jar is out of charge. Recharge at a Charging
  Dock."

## Telekinesis

![Seen from behind and to one side, a jar lifts a cow on a glowing line, swings it round in front of itself and throws it](../../images/telekinesis.gif)

*Telekinesis: **Ability** to grab, look to move it, **Attack** to throw.*

The **Telekinesis Module** lets the head move things it has no hands for. Craft it from 4 Amethyst Shards (corners),
3 Ender Pearls, 1 Copper Ingot (centre) and 1 Redstone (bottom middle).

It works only as a bare **jar** (the Compact Jar too, and in a boat or minecart). **Hosted**, **pilot** or in a
**socket**, **Ability** belongs to the host, the mecha or the socket, and anything you held is let go.

- **Grab:** look at it and press **Ability**. It reaches 16 blocks (config `telekinesisRange`). While nothing is held,
  corner brackets show what you would get, as far as the server lets you reach: teal if you can lift it, grey if not.
  (Someone else's things show teal even without their trust; the grab then says so.) 500 FE.
- **Hold:** it hangs in front of the jar (a held block becomes a **Lifted Block** until you let go), far enough out that you can see all of it. Look up to raise it, down to lower
  it. Heavy things lag and swing behind. A glowing line runs from the goggles; a held creature glows teal and stops
  walking. 50 FE a tick (1,000 FE a second): a full basic jar holds for about a minute and a half.
- **Set down:** press **Ability** again. It drops where it is.
- **Throw:** **Attack** while holding. It flies along your look. A thrown block lands as a falling block and hurts what
  it lands on, more the further it fell. 2,000 FE.
- **It also lets go** when you **Swap** to your body, when the charge runs out (the line dims twice and goes slack),
  when the held thing ends up more than 24 blocks away (the line snaps), when you take the module out, or when you climb
  onto a host or into a mecha.

What you can lift: any creature, a dropped item, a placed head jar, and any single plain block up to obsidian (config
`telekinesisMaxHardness`). What you can't, and what the jar says:

| Tried to lift | The jar says |
|---|---|
| nothing, air or a liquid | "Nothing in reach to lift. Look straight at it." |
| a chest, a furnace, any machine | "Machines and chests stay put. Lift a plain block." |
| suspicious sand or gravel | "That is evidence. Brush it where it lies." |
| bedrock, anything harder than obsidian | "Too hard to budge. Pick something softer." |
| a door, a tall flower, a bed | "Too awkward to lift in one piece. Try a single block." |
| a block you may not break there | "You may not move that here. It isn't yours to move." |
| the Ender Dragon, the Wither | "Far too important to lift. Find something smaller." |
| a player in creative or spectator | "That one can't be lifted. Try a creature or a block." |
| another player, their placed head or body, their mecha, or anything another player is riding | "(name) hasn't trusted you. Ask them: /headoffice trust add." |

Another player, their head, their body and their mecha (parked or not) can be lifted only once they have trusted you
with `/headoffice trust add`, or while you are on their team and they are online. Anything another player is riding,
a host, a shell or a horse, counts as theirs while they ride it.
A failed grab sends the line out and curls it back, with a fizzle.

## Lacrimal Laser

![Side on, close: a jar weeps a thin green beam onto a pig four blocks away, which flashes red; twice](../../images/laser.gif)

*The Lacrimal Laser, seen from the side. Press **Secondary** as a jar.*

The **Lacrimal Laser** makes the head weep under pressure. Craft it from 1 Lens on top of 2 Ghast Tears with a Copper
Ingot between them.

As a **jar**, press **Secondary**: two thin beams of tears leave the goggles and meet on the first creature in front
of you within 8 blocks, for 4 damage (2 hearts), ignoring armour. The beam stops at the first block in its way:
nothing behind a wall is hurt. It sets nothing alight. Each shot costs 1,500 FE,
hit or miss, and the laser needs 1 second between shots.

- Under 1,500 FE: "Not enough charge for the laser. Recharge at a Charging Dock."
- Too soon: "The laser is still cooling. Give it a second."
- **Hosted**, **pilot** or in a **socket**, **Secondary** is the host's, the mecha's or the socket's.

## Wheels, and tipping over

![A jar on four little wheels drives towards the camera](../../images/wheels.gif)

*Wheels down: press **Drive** with the Wheels module fitted, then walk.*

![A jar lying on its side rolls slowly across the grass](../../images/roll.gif)

*No wheels: **Drive** tips the jar over and it rolls, very slowly.*

![A jar lying on its side on the grass, seen from two blocks off and a little above, its lid towards you; on screen the line "You tip the jar over. Roll, very slowly. Press V again to sit up." above the jar's bars](../../images/tipped_jar.png)

*A bare jar tipped over: **Drive** tips it and sits it up again.*

The **Wheels** module is a jar's commute. Craft it from 2 Iron Nuggets over 2 Black Dye with a Copper Ingot between
them.

- As a **jar**, press **Drive**: "Wheels down". Four little wheels drop under the jar and you drive at half walking
  speed, 10 FE a tick while moving. No jumping on wheels. **Drive** again: "Wheels up".
- If the jar runs out of charge, the wheels fold away. You’ll see “Wheels flat: folded. Charge at a Charging
  Dock, or (your **Drive** key) to roll.”
- **No Wheels** (or no charge)? **Drive** tips the bare jar on its side: "You tip the jar over. Roll, very slowly.
  Press (your **Drive** key) again to sit up." You roll at about an eighth of walking speed and see the world
  sideways. It costs nothing. **Drive** again: "Upright again".
- When you leave **jar** form, the wheels fold and the jar sits upright. As a **pilot**, press **Drive** to use your mecha’s special move.
- On foot, pressing **Drive** brings up “Nothing to drive on foot. Drive is for jars and mecha.” In a **linked** body, you get the shorter “Your body has legs. Walk.”
- In a **host**, you’ll see “Not from up here. Get down first.” In a **socket**, you’ll see “Plugged into the socket. Sneak with the jar menu key to unplug first.”

## Propeller

The **Propeller** gives the jar flight. Craft it from 4 Feathers in the corners, 3 Iron Ingots, a Copper Ingot in the
middle and one redstone dust at the bottom.

A bare jar can't walk, but with a Propeller it can **Jump**. Press **Jump** twice quickly to take off, then fly as in
creative: **Jump** to rise, **Sneak** to sink. 25 FE a tick while flying. On the ground it still only hops.

## All jar modules

<details><summary>All 23 jar modules: recipe, what it does, cost</summary>

All recipes are shaped, on a crafting table. "Needs some charge" means it stops at 0 FE but spends none of its own.

| Module | What it does | Recipe |
| --- | --- | --- |
| **Hop Springs**<br>**Key** walk | the jar hops along whenever you walk, at 60% speed<br>**Cost** 100 FE a hop | Piston on top, Iron Ingot, Copper Ingot, Iron Ingot across, Slime Ball below |
| **Propeller**<br>**Key** **Jump** | flight (**Jump** twice)<br>**Cost** 25 FE a tick flying | 4 Feathers, 3 Iron Ingots, Copper Ingot, Redstone |
| **Wheels**<br>**Key** **Drive** | drive at half walking speed<br>**Cost** 10 FE a tick moving | 2 Iron Nuggets, 2 Black Dye, Copper Ingot |
| **Spider Legs**<br>**Key** walk | walk at 80% speed and step up full blocks<br>**Cost** needs some charge | 4 String, 2 Surgical Steel Ingots, Servo |
| **Suction Cups**<br>**Key** walk, **Sneak** | walk into a wall to climb it; **Sneak** to hang on; no fall damage while on it. Needs legs, springs or wheels to reach the wall<br>**Cost** needs some charge | 2 Slime Balls, Copper Ingot, Surgical Steel Ingot |
| **Water Jet**<br>**Key** walk | swim 2.5 times as fast; hop along the bottom<br>**Cost** 50 FE a tick moving in water | Kelp, 2 Prismarine Shards, Copper Ingot, 2 Iron Ingots, Redstone |
| **Manipulator Arm**<br>**Key** **Use**, **Attack** | as a **jar**: mine (at half speed), place, use items and blocks, open chests, trade, fight (half damage), pick things up<br>**Cost** 200 FE per attack, break or place | 3 Iron Ingots, Redstone, Copper Ingot |
| **Telekinesis Module**<br>**Key** **Ability**, **Attack** | grab, hold, set down and throw blocks, creatures and items<br>**Cost** 500 grab, 50 a tick held, 2,000 throw | 4 Amethyst Shards, 3 Ender Pearls, Copper Ingot, Redstone |
| **Drill Bit**<br>**Key** **Attack** | mining six times as fast as a jar otherwise digs (three times normal). Works only as a **jar** with a **Manipulator Arm**<br>**Cost** none | Diamond, Gold Ingot, 2 Iron Ingots, Copper Ingot |
| **Armour Plating**<br>**Key** - | +6 armour, +2 toughness<br>**Cost** none | 8 Iron Ingots around a Copper Ingot |
| **Heat Shield**<br>**Key** - | fire, lava and magma can't hurt the jar, and it stops burning; keeps your placed head cool while you're out in your body<br>**Cost** 100 FE a tick while burning or in lava | 4 Blaze Powder, 4 Magma Cream, Copper Ingot |
| **Night Lens**<br>**Key** - | Night Vision<br>**Cost** none | Glass, 2 Gold Nuggets, Copper Ingot, Golden Carrot |
| **Magnet**<br>**Key** - | pulls dropped items within 6 blocks to the jar; lets a jar without an arm pick them up<br>**Cost** none | Redstone, Lapis Lazuli, 3 Iron Ingots, Copper Ingot |
| **Speaker Grille**<br>**Key** chat | what you say in chat floats over your jar for 5 seconds (up to 60 letters), every line, the same words twice included<br>**Cost** none | 3 Iron Bars, 2 Neuro-Copper Wire, Note Block |
| **Saline Recycler**<br>**Key** - | the head uses half the saline (1 mB every 24 seconds), whether you are the jar or it is set down while you walk your body<br>**Cost** needs some charge | 2 Glass, Hopper, 2 Neuro-Copper Wire, Servo |
| **Shock Lid**<br>**Key** - | anything that hits the jar in melee takes 3 damage (1.5 hearts) and is knocked back, glass or no glass<br>**Cost** 500 FE a zap | 3 Lightning Rods, 2 Neuro-Copper Wire, Redstone Block |
| **Self-Righting Gyro**<br>**Key** - | no knockback; no upside-down view after a botched cut<br>**Cost** none | 4 Gold Ingots around a Compass |
| **Hub Antenna**<br>**Key** - | +50% neuro-link range, as long as the jar has charge<br>**Cost** needs some charge | Lightning Rod, Neuro-Copper Wire, 2 Surgical Steel Ingots, Synapse Chip |
| **Life Sign Monitor**<br>**Key** - | your body's health on the HUD ("BODY 20/20") while you're the jar<br>**Cost** none | 2 Neuro-Copper Wire, Glistering Melon Slice, 2 Surgical Steel Ingots, Redstone |
| **Hat Mount**<br>**Key** - | the helmet in your helmet slot sits on the lid<br>**Cost** none | Leather Helmet between 2 Surgical Steel Ingots |
| **Cortex Coprocessor**<br>**Key** - | forgives one miscalled base per call at the DNA Sequencer; as a **pilot**, pulls your aim onto a hostile within 24 blocks<br>**Cost** needs some charge | 2 Gold Nuggets, Synapse Chip, 2 Redstone, Lens |
| **Lacrimal Laser**<br>**Key** **Secondary** | twin tear beams: 4 damage (2 hearts) to the first creature within 8 blocks; stops at the first block<br>**Cost** 1,500 FE a shot, 1 s apart | Lens, 2 Ghast Tears, Copper Ingot |
| **Body Recall Beacon**<br>**Key** - | while you're the jar, your idle body walks to you (3 blocks a second) if it's in the same world and its chunk is loaded; it stops at drops over 3 blocks, lava and fire<br>**Cost** 10 FE a tick it walks | Bell, 2 Copper Ingots, Neuro-Copper Wire |

</details>

---

← [Power your base](power.md) · [Player handbook](README.md) · [Shrink a head or restore it](downsizing.md) →
