[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/life-support.md)

# Living with your head off

Track your signal, top up saline, recover a lost body or put your head back on.

[Link quality](#link-quality) · [Swap](#swap) · [Your body, while you are out](#your-body-while-you-are-out) · [Carrying your head](#carrying-your-head) · [Your set-down head](#your-set-down-head) · [Saline](#saline) · [Jar Integrity](#jar-integrity) · [Charge](#charge) · [The jar's gauges](#the-jars-gauges) · [Reading a jar](#reading-a-jar) · [The Jar menu](#the-jar-menu) · [Getting about as a jar](#getting-about-as-a-jar) · [The Courier](#the-courier) · [Body death and corpses](#body-death-and-corpses) · [Putting your head back on](#putting-your-head-back-on) · [Emergency reattachment](#emergency-reattachment) · [Let go](#let-go) · [The Body Printer](#the-body-printer)

![A headless body seen from behind, its head set down a few blocks off; at the top the link bar reads LINK 100%, HEAD 9 m, with the PLACED box beside it, and a memo from DOLORES in chat](../../images/linked.png)

## Link quality

The bar at the top of the screen reads LINK (percent), HEAD or BODY (which half it measures to), and the distance in
metres: to your head as a linked body, to your body as a jar. Five steps show the signal at a glance. It stays up
while the link is under 70%, while you are a jar, and while your head is set down somewhere; otherwise it shows for a
few seconds after something changes, then fades. When your game can see your other half (within about 96 blocks), a
small arrow left of the bar points to it, turned to where you face: straight up means straight ahead. Carrying your
head, the bar says "ON HIP". While your head is away, a small "PLACED" or "DOCKED" box right of the bar shows its
saline and glass. With Jade showing its box at the top centre, the bar moves down under it.

- **Distance**: full strength up to half your goggles' range, then falling evenly to nothing at the full range.
  Relay Goggles Mk I reach 48 blocks (perfect to 24), Mk II 160, Mk III 640, Quantum Goggles the whole dimension.
- **Range boosts**: Hub Antenna module x1.5 (while the jar has charge), Antenna Whip on the collar x1.25. A crooked
  collar x0.9.
- **What surrounds you** multiplies it: under water x0.6 (not with a Waterproof Seal), deep underground with no sky
  above and more than 16 blocks below the surface x0.8, a thunderstorm x0.85, a Nether portal within 8 blocks x0.7,
  the Warden's Darkness x0.5, Mining Fatigue III or worse x0.5.
- **Head in the Clouds**: flying through the cloud layer (about y 192 to 196) x0.9, by creative or Propeller flight,
  an elytra, a happy ghast, a flying host or a mecha in the air. Standing on a peak in the clouds changes nothing. The
  first time: "Staff are reminded that the link is measured in a straight line, and up is a direction." Advancement
  **Head in the Clouds**: fly linked through the clouds with your head at least 48 blocks below, out of the clouds,
  and the link above 50%.
- **Signal Jammer**: someone else's, within 16 blocks, x0.3.
- **Relay Masts**: your head reaches a mast within your goggles' range, masts reach each other, and the last mast
  reaches your body within its radius (96 blocks, Mk II 192). Each mast in the chain costs 3%.
- **Other dimensions**: no link at all, unless your goggles and Collar Cam are entangled (80%, before the rest).
- **Carrying your head**: always 100%.

A Life Support Cradle has no effect on the link.

**When it is weak**: scanlines thicken as the link falls. Under 40% your body stutters now and then and snow creeps in.
Under 20% "WEAK SIGNAL" blinks, your body stutters more, and one click in four is lost (the bar's frame flashes red
and "CLICK LOST" shows under it).
`staticIntensity` and `photosensitive` in the client config tone this down; the Noise Filter halves it.

**When it breaks**: at 0% for five seconds, or when your body leaves the dimension without an entangled link, you wake
up in your head. "Connection to body lost. Walk back to it, or book the Courier." Your body stays standing. A link
that comes back after two seconds or more at 0%, before it breaks, says so out loud ("Link restored").

## Swap

![A headless body beside its jar: it powers down and clasps its hands behind its back as the mind leaves, then a teal ring flashes round it as the mind comes back and it shakes awake](../../images/commute_bystander.gif)

*Swap, seen by a colleague: out of the body into the jar, then back. Press **Swap**.*

- **Linked**: **Swap** (**Home** by default) wakes you in the jar at any signal, even while you’re carrying it. Your body is left standing, in its armour.
- **Jar**: **Swap** puts your head down where it stands (into a Cradle if you are sitting in one) and moves you into
  your body. It needs a body on file, not a corpse, a Collar Cam, and a link above 20%: "Signal at 18%. Get closer to
  your body or a Relay Mast." **Using** your standing body does the same.
- With your head still on: "Your head is still on. The Separation Chair sees to that." Not from a host, a mecha or a
  socket.

![From the doer's eyes: the body's view of its jar breaks into static as a teal band sweeps down into the jar's low view of the grass; then back, the band sweeping up and the body's view of the jar settling in](../../images/commute.gif)

*The Commute from the inside: from your body into your jar and back. Press **Swap**.*

**The Commute.** Going out into your body, the jar's view pulls back and away up the screen, there is one burst of
static, a pale teal band sweeps up the screen, and the body's view settles into place from slightly wide and slightly
above. Going back into the jar, the band sweeps down. It takes half a second, and you have control at once. Anyone
nearby hears the body power down with three falling beeps from its collar when you leave it ("Body powers down"), and
power up with three rising ones when you arrive ("Body powers up"). Under `photosensitive` the swap is a plain
crossfade; `screenShake` sets how much the view settles, and at 0 it arrives still.

## Your body, while you are out

![A headless body waiting at attention with its hands behind its back, patting its pockets, sitting down cross-legged, and waving at its jar](../../images/body_waiting.gif)

*A body left standing: at attention, a fidget, sitting down after three minutes, and a wave when its jar comes near
and looks at it (time sped up between the clips).*

Your body waits at attention, hands clasped behind its back, breathing, shifting its weight every few seconds. After
half a minute it starts to fidget, about every twelve seconds: it pats its pockets, reaches up to straighten its Collar
Cam (or pats the stump), checks a watch it does not have, or taps a foot. After three minutes it sits down
cross-legged and waits with its hands in its lap. When you come back as a jar within 16 blocks it turns toward you;
within 8, if you look at it, it waves; within 3 it holds out its arms for you. Staff are reminded that the body is not
a coat stand. The clock is your own game's: it starts when your game first sees the body.

## Carrying your head

![A headless player walks towards the camera hugging a jar with a head in it, a hand on each side](../../images/carry_hug.gif)

*Carrying your head with an empty hand: **Use** your set-down head with a Head Satchel on you.*

![Seen from the front, a headless player holding a stick walks along with the jar on their back, its glass showing past the shoulders](../../images/carry_back.gif)

*Hold anything and the jar goes on your back.*

![First person while carrying with an empty hand: an arm on each side of the jar, your own head inside it, low in front of the camera above the hotbar](../../images/carry_first_person.png)

With a **Head Satchel** in your inventory (or on a Curios belt; a renamed one counts too), **Use** your set-down head; to take it out of a
Cradle, **Use** the Cradle. Without a satchel: "You need a Head Satchel to carry your head".

With an empty hand you hug the jar in front of you, a hand on each side, your head turned round inside to look up at
you. Hold anything and it swings onto your back, looking out behind. Carried, the link is perfect, the head drinks no
saline, and portals let you through. Hits land on your body, not the jar. If your body dies, you become the jar on the
spot.

**Setting it down**: hold the satchel in your hand (the jar swings onto your back meanwhile), then **Sneak** and **Use** it: it goes down in front of you (at your feet against a wall), or
onto a Charging Dock you are looking at. **Use** an empty Cradle to dock it, or a Charging Dock to stand it on the plate.

## Your set-down head

No player can hurt it, you included: "That's your own head. Carry it in your Head Satchel instead." Mobs, explosions,
fire and lava can. Heat cracks one point of glass a second; anything else a point per point of damage. Each knock is
reported to you with what is left. While you are offline it is safe. A friend you trust can top it up.

## Saline

| Jar | Saline |
|---|---|
| Life Support Jar, Compact Jar | 1,000 mB |
| Reinforced | 1,500 mB |
| Executive | 2,000 mB |
| Reduced Jar | 600 mB |

A head out in the world drinks 1 mB every 12 seconds (half that with a Saline Recycler): a full basic jar lasts about 3
hours 20 minutes, a full Reduced Jar 2 hours. A docked or carried head drinks nothing. A **Saline Bottle** adds 250 mB;
its tooltip says how long your jar's saline lasts out in the world on this server's settings.

Run dry and "Out of saline: the glass cracks every 30 s, then you die. Find saline." Every 30 seconds after that the
jar loses a point of glass; once the glass is gone, a jar loses half a heart every 30 seconds, and **a set-down head
dies for real**. A basic head left dry dies five minutes after it runs out.

## Jar Integrity

The glass soaks up damage before you do. Life Support and Compact Jars have 10 points, Reinforced 20, Executive 30,
and a Reduced Jar 6.
Any hit on a jar costs at least one point. The jar tells you: "Glass hit: 7/10 left. A Glass Patch mends it." At 3 or
fewer: "Glass 3/10: deadly. Flee, then a Glass Patch." At 0: "No glass left: every hit now is real. Get away, then
rest in a Life Support Cradle."

A **Glass Patch** mends 5 points. A Cradle mends one point every 10 seconds, for a head docked in it or a jar sitting
on its cushion.

## Charge

| Jar | Charge |
|---|---|
| Life Support Jar, Compact Jar, Reduced Jar | 100,000 FE |
| Reinforced | 250,000 FE |
| Executive | 500,000 FE |

A jar spends 2 FE a tick just being alive (a full basic jar: about 42 minutes), plus whatever its modules use. A linked
player spends nothing. Charge it with redstone in the feed slot (5,000 FE a dust, 45,000 a block), on a **Charging
Dock** (500 FE a tick), or docked in a Cradle (up to 10,000 FE a second). Out of charge, powered modules stop: "The jar
is out of charge. Recharge at a Charging Dock."

## The jar's gauges

![The HUD at GUI scale 3 while riding an enderman: the host panel at the top left; by the hotbar the enderman's two rows of hearts and under them the jar's three marked bars with their numbers, glass 10/10, charge 17%; no hearts or armour row of the jar's own](../../images/hud.png)

*The HUD at GUI scale 3, a jar riding an enderman on low charge: the side column at the top left, the enderman's
hearts and the jar's bars by the hotbar. The glass is whole, so the jar's own hearts and armour stay hidden.*

As a jar (riding, piloting or plugged in included), three bars sit where your hunger bar would be: charge at the
bottom, marked with a bolt; saline above it, a drop; Jar Integrity on top, a pane of glass. A bar under 15% turns red
and is hatched, so low reads without the colour. The numbers (charge in percent, saline in mB, glass as points left)
appear just right of their bars for three seconds after any of them changes, while any is under a quarter, and while
you hold **Sneak**; `hudNumbers = true` in the client config keeps them up all the time. The glass takes every hit
before your head does, so your hearts and armour row stay hidden while it holds above 3 points and your head is
unhurt; they come back once the glass is down to 3 or less, or as soon as your head itself is hurt.

Everything else the mod tells you sits in one column at the top left, never wider than a third of the screen: the
host panel while you ride, the mecha's panel in a cockpit, and your active genes with their keys. A long line wraps.

## Reading a jar

![Three heads set down side by side on the grass: a nearly dry jar whose lid lamp pulses amber, a half-full one and a full one, both with green lamps](../../images/jar_levels.gif)

*A nearly dry jar low on charge, a half jar and a full one: the saline level in the glass, the lamp on the lid.*

Every jar shows how its occupant is doing, to anyone who looks: yours as a jar, on a host or in a mecha, in your
arms, and your set-down head.

- **Saline** stands at its level in the glass. A dry jar is empty glass.
- **Charge**: a small lamp on the lid. Steady green; a slow amber pulse under a quarter; dark when flat.
- **Glass**: as its integrity falls past half you hear it crack ("Jar glass cracks"), and past a quarter split ("Jar
  glass splits").

A head docked in a Cradle always looks full and topped up. Jarred creature heads, turrets and mounts show none of this.

## The Jar menu

**Jar menu**, in any jar form. Seven module slots, each framed; those past your jar's tier are shut, and say which
jar opens them. One of each module. Point at an empty slot and it says what goes there. A **feed slot** for
redstone, redstone blocks, Saline Bottles and Glass Patches (anything left over comes back when you close it); point
at it empty for what each is worth. The charge bar, which shows the exact figure ("11,416 / 100,000 FE") when you
point at it. Two buttons: **Courier** and **Let go**. As a linked body: "The jar menu is with your head. Swap to it
first."

## Getting about as a jar

**Drive** tips a bare jar on its side: it rolls at an eighth of walking speed and the world looks sideways. **Drive**
again sits it up. With the **Wheels** module, **Drive** drops the wheels instead (see Jar modules). A jar may also ride
a boat or a minecart.

**The Rideshare** (with Vanilla Backport). **Use** an adult happy ghast in a harness as a bare jar and you take its
front seat: a booster seat buckles you in, its goggles come down, and it flies where you look, exactly as it would for
a player in front (**Jump** climbs). **Sneak** sets you down on its roof, where it holds still and solid under you. "A
happy ghast has agreed to carry you. It has not signed anything. Please keep it that way." It refuses with no harness
("No harness, no seat. Fit one with your hands, or ask a colleague."), as a ghastling ("That one is still learning to
float. Wait until it has grown."), on staff ("That ghast is on the clock. Staff are not company cars."), or with
someone in front: a stranger ("That ghast is giving someone else a lift. Ask them to trust you.") or a friend ("The
front seat is taken. Jars ride at the front, or not at all."). Boarding ends a Propeller's flight, and a seated jar
takes no harm from the walls the ghast flies into. Whichever half of you is left aboard after a **Swap** keeps its
seat. 500 blocks flown earn **Commuter**.

A jar in a boat tied to a happy ghast's lead is cargo: it cannot paddle, and the lead lifts the boat, jar and all.
"Air freight for heads. Please keep your lid inside the boat." 100 blocks flown that way earn the hidden **Cargo
Class**.

## The Courier

As a jar or in a socket, check the **Jar menu** or run `/headoffice courier quote` for the fee and arrival time.
Press **Courier** or run `/headoffice courier` to bring your body or corpse to you. If you’re less than 8 blocks away in the same dimension, walk over instead.

**Even 0 FE gets a rescue.** Noggin & Sons takes a fifth of a basic jar’s capacity (20,000 FE by default) or
your remaining charge, whichever is less. The countdown runs while you’re online. Repeating the command checks
the delivery at no extra cost.

| Pickup | Time |
| --- | --- |
| Living body in the same dimension | 30 s |
| Corpse, including any belongings | Add 30 s |
| Corpse with too little charge to pay in full | Add up to 15 s, in proportion to the shortfall |
| Crossing dimensions | Add 30 s |
| Same dimension with a powered Relay Mast route at booking | Save 15 s |

A mast route needs at least 20 signal quality before weather and terrain. A direct link alone earns no discount.
If the body dies or the trip crosses dimensions after booking, the Courier updates the time once for each change.
Crossing dimensions also ends the mast discount. No second fee.

Leave room beside you on solid ground. The Courier avoids fire, lava, magma blocks and lit campfires. On a happy ghast, the body takes a free seat or waits for you to land. If delivery fails, the body is replaced or you stop being a jar, the fee comes back.

Press **Swap** to return to a living body with a good link. For a corpse, dismount and [reattach your head](#putting-your-head-back-on). Shipping does not include assembly.

## Body death and corpses

An idle body has 10 hearts and wears your chest, leg and foot armour. Killed, it lies down as a corpse.

![Seen from the side, a headless body flinches, sits down hard as its knees go and tips onto its back](../../images/corpse.gif)

*A body dying where it stood, seen from the side.*

A body that dies sits down hard as its knees go, then tips onto its back with a thud and a last three beeps from the
collar. If it was waiting idle, its owner is told in chat: "Your body has died. HR has sent a card." The card lies on
its chest under its folded hands; while someone has its things open, the hands move aside. Your own corpse sends up a small orange flare
every two seconds, which only you can see, and as a jar the link bar's arrow points to it.

If your **linked** body dies, you wake in your jar at full health. By default, your inventory and armour stay with the corpse. The server setting `linkLossInventory` can keep your inventory with you or drop it instead. If the body falls into the void, look for the corpse where it last stood.

A corpse can’t take damage. As a body, press **Use** to inspect its belongings. Your team and players you [trust](commands.md) can also open them. Only you can reattach your head.

## Putting your head back on

**A Suture Kit saves the jar.** Combine one string, one iron nugget, a bottle of Cranial Saline and either a slimeball or honeycomb in your inventory’s crafting grid. A spare kit in your inventory before signing Form 27-B covers you even if it ends up inside the corpse.

| Where you are | What to do |
| --- | --- |
| Carrying your head | Hold **Use** with the kit for three seconds. Listen for the desk bell. |
| In a jar beside your living body | Use the kit on the body to reattach. **Swap** alone leaves you linked. |
| In a jar beside your own corpse | Dismount first. Press **Use** on the corpse without sneaking. A kit in your inventory or the corpse’s belongings is used automatically, even without a Manipulator Arm. |

You return to your body with your modules and an empty jar of the same kind. The goggles and Collar Cam come back a little worn, with upgrades and entanglement intact. Expect 30 seconds of nausea. Reattaching to a corpse restores its belongings and leaves you with **three hearts**. Check the ground for anything that didn’t fit.

### Emergency reattachment

**This destroys your jar, including an upgraded one.** You keep the modules and recover your body and belongings as above. If you want to keep the jar, take the supplies and craft a kit instead.

1. As a jar, get off any mount and stand beside **your own corpse**. Press **Use** normally. With no kit in either inventory, the belongings open and the 15-second window starts.
2. Close the inventory and empty **both** hands. Hold **Sneak** and press **Use** on the same corpse within 15 seconds of opening it.
3. If the offer expired, press **Use** normally to start again. If a kit is available when you confirm, it takes priority and saves your jar.

## Let go

The **Jar menu**'s **Let go** button, after a confirmation: "Your head gives up. You die, your modules drop, and you
respawn with a body." The jar is not returned.

## The Body Printer

![The Body Printer finishing a print: the booth door swings open and a new body steps out](../../images/body_printer.gif)

*The end of a print: press **Print** as a jar with everything loaded.*

Lost your body for good? The **Body Printer** prints a new one, Collar Cam fitted. Recipe: ingot, glass, ingot; servo,
piston, servo; ingot, redstone block, ingot. It is a photo booth two blocks tall.

Load 16 rotten flesh, 8 bone blocks, 4 redstone blocks, 8 slime balls and 2,000 mB of saline (bottles, buckets or
pipes; the tank holds 4,000), store 200,000 FE (it holds 250,000 and takes up to 5,000 FE a tick), then press **Print**
as a jar. Nothing is taken until the whole print's power is stored. A minute later the body stands in front of the
printer: "Your new body is ready. It is a little damp." The new body replaces your old one; an old standing body falls
down. If you have a body on when it finishes, the new one waits in the vat until you are a jar.

While it prints, the print bar travels down the booth and the body takes shape beneath it, then colours in from the
top down; at the end the door swings open and the body steps out. With all four materials loaded the print head waits
in the middle. Short of power mid-print, the bar sags and the lamp dims.

Refusals: "Bodies are for heads in jars. Come back decapitated.", "Short 4 Slime Ball. Load it and press Print
again.", "Needs 200 kFE; has 100. Feed its Galvanic Pile.", "Printing already, 40 s to go.
Wait for the body."

### Print-to-Order

![The Body Printer at the end of a cow print: the cow's shape stands in the booth behind the glass door, the door swings open, the headless cow host walks out onto the doorstep, shakes itself in a spray of white droplets and stands; the lamp on top turns from amber to green](../../images/print_to_order.gif)

*A cow printed from a DNA Fraction: the host steps out of the door and shakes itself dry.*

The printer has a fifth slot, the **Template**. Put a **DNA Fraction** of quality 40 or better in it and the printer
prints a **headless host** of that species instead of your own body. The screen names the species and its size and
shows the materials it needs. Anyone in any form may press **Print** for a species; the one who pressed it is the
host's employer. A minute later the host steps out of the door, shakes itself like a wet dog and stands: "Your new Cow
is ready. It is a little damp." Its freshness is the fraction's quality, its sync 0, and the fraction is used up. A
printed villager has no job ("Printed villagers come without experience."). Printed hosts drop no loot when they die;
Jade says "Printed. Drops nothing when it dies."

The door is one block wide and two tall, and the materials follow the size:

| Size | Materials | Details |
| --- | --- | --- |
| Tiny (a quarter)<br>**For example** chicken, rabbit, bat, frog, parrot, cod, salmon, tropical fish, pufferfish, axolotl | 4 rotten flesh, 2 bone blocks, 1 redstone block, 2 slime balls | **Saline** 500 mB<br>**Energy** 50 kFE |
| Small (a half)<br>**For example** pig, sheep, wolf, fox, cat, ocelot, armadillo, cave spider | 8, 4, 2, 4 | **Saline** 1,000 mB<br>**Energy** 100 kFE |
| Medium (a full print)<br>**For example** cow, villager, witch, zombie, skeleton, creeper, blaze, piglin, squid, guardian, strider, llama | 16, 8, 4, 8 | **Saline** 2,000 mB<br>**Energy** 200 kFE |

Marine models (squid, fish, dolphins, guardians, axolotls) are delivered into water: "Marine models are delivered wet.
Flood the doorstep first." An undead model printed under open sky by day is warned about: "It burns in daylight.
Collect it after dark, or under a roof." Breaking the printer mid-print gives back the materials it took and the
template. With the slot empty the printer prints your own body exactly as before.

Refusals: "Templates are DNA Fractions. Spin a Blood Sample first.", "Too poor a fraction to print from (quality 32).
Bring 40 or more.", "That model will not fit through the door." (spider, panda, turtle), "We do not print antiques.
Hatch one." (a sniffer), "Fossils are for reading. We do not print the extinct." (a fossil fraction), "That model is too
tall for the booth.", "Bosses are not printed. Legal has been very clear.", "Our licence does not cover that model."
(warden, elder guardian), "We print flesh. Golems and spirits are Facilities' business.", "A Slime is all head. There is
no body to print.", "That model is not on our approved list." (creatures from other mods), and, with
`genetics.specimenPrinting` off, "Specimen printing is not licensed on this server."

---

← [Replace the in-game handbook](book.md) · [Player handbook](README.md) · [Choose a jar and camera](gear.md) →
