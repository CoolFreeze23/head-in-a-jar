[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/hosts.md)

# Hostile Takeover: mob bodies

Board a host, build sync to unlock its abilities and get out before the body expires.

[The Surgical Saw](#the-surgical-saw) · [Boarding and getting off](#boarding-and-getting-off) · [Host fittings](#host-fittings) · [Lookout Necks and Shell Mounts](#lookout-necks-and-shell-mounts) · [Steering](#steering) · [The Neural Handshake](#the-neural-handshake) · [Sync](#sync) · [Freshness and rot](#freshness-and-rot) · [The host HUD](#the-host-hud) · [Abilities](#abilities) · [The headless chicken](#the-headless-chicken) · [The Corporate Wellness Treadmill](#the-corporate-wellness-treadmill) · [The Headless Mule](#the-headless-mule)

![Three hosts each carrying a jar in its own fitting: a cow under a brass yoke strapped round its body, an enderman with the jar on a dark tray at its shoulders, and a bat hanging under the jar's brass tray](../../images/hosts.png)

A creature with its head taken off keeps walking, provided someone steers. Noggin & Sons calls this a **host**. You
are the someone.

## The Surgical Saw

The **Surgical Saw** takes the head off a weakened creature. It has 200 uses.

- **Recipe** (shaped): a Diamond in the bottom left corner, a Servo in the centre, and a Surgical Steel Ingot to the right
  of the Servo and another in the top right corner. That is 2 Surgical Steel Ingots, 1 Servo, 1 Diamond.
- **Use** it on a creature at **half its health or less**. You need hands: a body or a linked body. Above half: "Too
  lively. Wear it down to half its health or less first." Every plain weapon, a fist to a diamond sword or axe, leaves
  a cow, pig, sheep, villager, skeleton or zombie there for at least one hit before the hit that kills it (a stone
  sword takes a cow 10, 5, dead: saw after the first hit). Only a stone, iron or diamond axe kills a sheep outright.
- **The saw's table** is read before anything spins up. Whatever it refuses costs nothing (no use, no jar): the line,
  the refusal sound, and the creature shakes its head once (a villager shakes its own).

| Creature | What the saw says |
|---|---|
| A baby (anything the game calls a baby) | "Child labour is against company policy. Come back when it's grown." (the server value `saw.allowBabies` allows them) |
| The Ender Dragon | "The Dragon is a Board matter. See the Board Room Core." |
| The Wither | "The Wither has three heads and no Human Resources department." |
| Any other boss | "Bosses are off limits. Legal has been very clear." |
| **Any creature with a name tag** | "This one has a name. Somebody cares. The saw does not cut named creatures." (the names HR gives staff are not name tags and never stop the saw) |
| Someone else's tamed pet (yours is fine) | "That is Steve's pet. The saw does not cut other people's pets." |
| Already a host | "Already a host. One cut per creature." |
| A Utility Shell or a mecha | "That is company equipment, not a colleague. Nothing to cut." |
| An armour stand | "That one came headless and empty. It is furniture." |
| A player, or a colleague's headless body | "Colleagues aren't specimens. Use the Surgical Saw on a creature." |
| A snow golem with its pumpkin | Not a refusal: the first cut takes the pumpkin off (it drops, one use) with "Pumpkin removed. The head underneath is snow. Saw again." The next cut is a normal cut. |

- **All head:** a slime, magma cube, shulker, vex, bee, silverfish, endermite or tadpole has no body to keep, so it is
  sawn only into a jar ("A slime is all head. Bring a jar; there would be no body to keep.", and a line of its own for
  each). In the jar goes the whole creature: nothing is left behind, nothing drops, and a slime does not split.
- **Big heads need a big jar:** a warden, elder guardian, hoglin, zoglin, sniffer, or a slime or magma cube of size 2,
  needs a Reinforced Life Support Jar or bigger ("The Warden's head needs a Reinforced Life Support Jar or bigger."); a
  ghast, a ravager, or a slime or magma cube of size 4 or more, an Executive Life Support Jar. A bigger jar always takes
  a smaller head. Without a jar these give a body as any creature does.
- Every cut costs one use. The creature holds perfectly still while the saw spins up, then its head comes out of the
  neck like a champagne cork ("Head pops off"), with the snip of the blade and a small sanitary puff at the neck. The
  head rises, turns over and is gone in a puff at the top. A moment later the desk dings: the paperwork is done.
- The body takes a moment to notice. Half a second later a creature on four legs (or any shape that is not a person)
  takes a step back and shakes itself like a wet dog. A two-armed one reaches up to where its head was, pats the air
  twice, and lowers its hands.
- In your hands the saw is held two-handed; it trembles as it spins up and pushes through on the pop.

![A colleague saws a weakened cow: its head pops out of the neck and turns over as it rises, gone in a puff, and the headless cow stands on](../../images/cork.gif)

*Taking a body, seen by a colleague: **Use** the saw on a creature at half its health or less.*

The saw does one of two things, depending on your **off hand**:

| Off hand | Result |
|---|---|
| Anything but a Life Support Jar | The head comes off and the body stays standing as a **host**: "Cow is now a host body". It is raised to a quarter of its health if it was lower. |
| An empty Life Support Jar (basic, Compact, Reinforced or Executive, big enough for the head) | The head does not fly off: it arcs from the neck into the jar in your hand. You keep the **head** in the jar, and the body falls (normal drops). A creature that is all head goes into the jar whole and leaves nothing. The head remembers which jar it went into. See [Jarred heads](heads.md). |

![A size-4 slime sawn whole into an Executive Life Support Jar, reduced on intake to 35%, and set down on its plinth: the green cube fills the glass under a band of red intake tape, the plinth's bowl and spoon at its front corner](../../images/slime_executive_intake.png)

Every creature the saw cuts is put on file: see [Staff files](payroll.md).

A jar in your main hand does not count. If the creature somehow survives the cut (a totem, Resistance, a claim), you
keep your jar and hear "Cow pulled through. Weaken it further and try again."

A host has no mind of its own. It stands where it was cut, fights nobody, never despawns (not even a monster on
Peaceful), and is drawn without its head, under re-modelling resource packs such as Fresh Animations too. (The head
that flies off is the creature's own model head; under such a pack it may be the plain vanilla one.)

## Boarding and getting off

- **Board:** as a **jar**, **Use** the host. You climb into its fitting (see [Host fittings](#host-fittings)) and are now
  **hosted**. If you are **carrying your
  head** in the Head Satchel, **Use** works too: your body is left standing and you go up in the jar.
- With your head on, **Use** on a host only reads it out: "Host: freshness 87%, sync 40%".
- Someone already aboard: "Someone is already in that body".
- Boarding, the jar locks on with a bayonet twist and a soft seal ("Jar locks on"): a brass collar round the jar's base
  turns a quarter turn home, the body braces under the weight and settles, and a moment later it mumbles in its own
  voice, low and groggy. The collar stays for as long as you ride. A fitting that holds the jar itself (a spider's, a
  flier's, a squid's) has no collar.
- **Get off:** **Sneak**. On a flier more than three blocks up, sneak does not drop you: "Too high to get off Bat.
  Hold (your **Sneak** key) to fly down and off." Keep holding it and the flier sinks; within three blocks of the
  ground or water you get off by yourself. Getting off a flier puts you on the ground beside it (under it if there is
  no room), not on top of it to fall from there. If the host dies
  or rots away you are a plain jar again at once. However you come off, the seal lets go ("Jar unlocks"), the legs
  buckle a little, and the body mumbles itself back to sleep.

![A jar climbs onto a headless cow's neck: the cow braces under it and a brass collar twists home round the jar's base](../../images/seat.gif)

*A jar seating on a host: as a jar, **Use** the host.*
- Hosted, you have no hands. **Use** on anything else gets "A host has no hands for that. Get down first." (on another
  host: "One body at a time. Get down from this one first."). **Swap** and **Drive** get "Not from up here. Get down
  first."

## Host fittings

<img src="../../images/horse_tq_before.gif" width="420" alt="0.8.3: a hosted horse walking, seen from three-quarters: the jar sits on a flat collar over where its head was">
<img src="../../images/horse_tq_after.gif" width="420" alt="0.8.4: the same walk: the jar rides a riveted leather and brass yoke up the horse&#x27;s neck and nods with it">

A host no longer wears your jar on a stock collar at a fixed point over its neck. Since 0.8.4 each species is fitted by
its own department, and the jar rides the part of the body it is fitted to: it nods with a horse's neck, leans with a
zombie's body, pitches with a phantom's flight and rides a squid's mantle as it swims. The head in the jar is always its
own size, on every body: the fitting is made to the creature, never the jar. The animals were not consulted.

| Department | Bodies | Fitting (as Jade names it) |
|---|---|---|
| Stables & Pens | horse, donkey, mule | **Equine Depot Yoke**: the neck is kept, the skull is not. The jar rides the top of the neck in a riveted leather yoke |
| | llama, camel, camel husk | **Caravan Cuff**: a woven replacement neck with the jar on top |
| | cow, sheep, pig, goat, polar bear | **Dairy & Pork Bracket**: a bracket where the head was, and a girth band round the chest to keep it there |
| | cat, ocelot, fox, wolf, chicken | **Small Animals Harness**: the full-size jar on a company yoke, kept level when the animal sits |
| Personnel | zombie, husk, drowned, skeleton, stray, parched, piglin, creaking | **Personnel Gorget**: a plate on the shoulders with the jar socketed in. Rusted for the dead, polished for the living, gilt for piglins, wood for the creaking |
| | enderman | **Personnel Gorget, Long Neck** |
| | villager, witch | **Personnel Gorget, Robed** |
| Facilities | iron golem | **Facilities Boiler Collar**: the jar taken down into a riveted boiler collar on the shoulders |
| | copper golem | **Facilities Copper Bracket**: a hazard-striped deck over its shoulders |
| Heavy Plant | ravager | **Heavy Plant Cage Bracket**: a cage on its neck |
| | warden | **Heavy Plant Sculk Seal**: down on its shoulders, no longer half a block over them |
| | sniffer | **Heavy Plant Saddle Plate**, which goes down with its front when it digs |
| Special Cases | spider | **Arachnid Annexe Webbing**: strapped to the thorax, with lamps under the jar |
| | cave spider | **Arachnid Annexe Webbing, Cave Grade** |
| | squid, glow squid | **Marine Wing Mantle Seal**: a rubber cap sealed over the mantle and clamped. Water in, water out |
| | dolphin | **Marine Wing Hull Collar**: a riveted steel nose where the head was, a brass saddle and a depth gauge |
| | creeper | **Padded Blast Collar**: quilted leather round the jar's foot under a warning band. If it goes off, the jar goes up, not out |
| | blaze | **Heat-Shielded Ring**: tiled, resting on its rods, with a heat sink hanging into the smoke |
| | breeze | **Tethered Cage**: brass, set into the top of the wind, a line down to a sinker |
| | frog | **Frog Saddle**: a brass tray the frog disappears under, legs excepted |
| | turtle | **Turtle Saddle**: a brass plate on the shell, the jar standing on it like a howdah |
| | strider | **Insulated Gasket**: a quilted pad that keeps the jar off the heat |
| | phantom | **Night Shift Harness**: a brass saddle between the wings, with running lights, red to port and green to starboard |
| | bat | **Night Shift Mast**: a steel mast and a brass tray on its head, a red flag on the load. Night Shift Aviation regrets the payload |
| Aerial Survey Division | ghast, happy ghast | the **Lookout Neck** (see [Lookout Necks and Shell Mounts](#lookout-necks-and-shell-mounts)) |
| Marine Division | nautilus, zombie nautilus | the **Shell Mount** or the **Mouth Mount** (see the same section) |

The camel husk, parched, creaking, copper golem, happy ghast and the nautiluses need Vanilla Backport. A downsized head
gets a small fitting on a small body and a Reducer Bushing on a big one (see [Downsized heads on
hosts](downsizing.md#downsized-heads-on-hosts)).

- **Where you sit.** Only the drawing moves with the body: where you ride, what you see from and where you can be hit is
  the fitting's place at rest. Those places moved with the fittings, so your eye height on many hosts changed from
  0.8.3 (in blocks over the feet): a horse from 1.55 to 2.06; the warden down to its shoulders; the small animals 0.3 to
  0.6 higher; a ghast about 2.7 higher and a happy ghast 1.9, the jar out ahead of the brow.
- **Anything else.** A host with no fitting of its own (a hoglin, a rabbit, a creature from another mod) still wears
  0.8.3's brass collar on its neck, and so does any creature under a resource pack that replaces its model and renames
  its parts. Under packs that only re-pose it, such as Fresh Animations, the fitting is found and leans with the pack's
  poses.
- **Whose drawing.** The fittings are drawn by your own game from its own files: nothing is sent, and a 0.8.3 server
  neither knows nor minds. A 0.8.4 game on a 0.8.3 server still draws them.

<img src="../../images/chicken_tq_before.gif" width="420" alt="0.8.3: a hosted chicken walking with the full-size jar on a flat collar where its head was">
<img src="../../images/chicken_tq_after.gif" width="420" alt="0.8.4: the chicken walks under the full-size jar, carried on a brass tray held up by struts from its back">
<img src="../../images/pair_warden_before.gif" width="420" alt="0.8.3: a hosted warden walking, its jar floating half a block over its shoulders">
<img src="../../images/pair_warden_after.gif" width="420" alt="0.8.4: the jar sits down on the warden&#x27;s shoulders in a dark sculk seal with claws gripping round it">
<img src="../../images/after_phantom_fly.gif" width="420" alt="A hosted phantom flying and banking, its jar strapped flat on its back between the wings">

## Lookout Necks and Shell Mounts

**The ghasts.** The Aerial Survey Division's view is that a ghast can see everything except its own top, and a jar on
its top can see nothing but ghast. So a ghast gets no plinth. The Division straps a steel turret down over the crown and
raises a three-length brass **Lookout Neck** from it, which hangs the jar out past the brow in a lantern cage, so the head
can see what the ghast is crying at. The neck nods with the float a joint at a time, trails in flight and swings out on
a turn; the lantern takes most of it back, and the jar rides level. In first person you look out of the lantern; your
third-person camera sits just behind it, so what you see of yourself is mostly neck. With Vanilla Backport, the happy
ghast gets the **Rideshare issue**: shorter, hi-vis orange with reflector bands, mounted ahead of the passenger seats,
because passengers must be able to see who is driving. Its harness and goggles stay where they were. The head stays
its own size on both.

<img src="../../images/ghast_before.gif" width="420" alt="0.8.3: a hosted ghast turning and flying, a small jar sitting on its crown">
<img src="../../images/ghast_after.gif" width="420" alt="0.8.4: the same flight: the jar hangs in a lantern at the end of a curved, jointed brass neck rising from the ghast&#x27;s crown, and swings out on the turn">

**The nautilus** (with Vanilla Backport) can be fitted two ways, and you pick per species:

- **The Shell Mount**, the default. Marine Division takes the head out of the shell and fits a **Jet Bellows** in its
  place, pumping on the head's old schedule. The jar rides the crown in a brass **Crown Cradle** strapped down the coil,
  with a siphon hose up the back. A nautilus is already a head in a shell; the company kept the shell.
- **The Mouth Mount.** The jar rides a sled in the shell's opening, where the head used to be.

The zombie nautilus is fitted the same way. The choice changes only how the jar looks, and only for you: where you
ride, what you see from and where you can be hit stay with the Shell Mount. A downsized head gets the same choice in
its own size.

<img src="../../images/pair_after_swim.gif" width="480" alt="Underwater beside a glass wall: a nautilus host swims along with its jar standing in a brass cradle strapped down its shell">

**The client options** open from the mods list: Head in a Jar's **Config** button, every option named and explained in
English or Portuguese. **Host fittings...** opens the nautilus's page: Nautilus and Zombie nautilus, each Shell or
Mouth. In the client file they are `hostFit.nautilus` and `hostFit.zombie_nautilus` (see
[Configuration](configuration.md)).

## Steering

![A jar riding a headless cow across a field, seen from a few blocks behind and above, ground and sky in frame](../../images/ride.gif)

*Riding a host: it goes where you look. **Sneak** gets off.*

- It goes where you look. Forward is full speed, backward a quarter, sideways half.
- **Jump** jumps, except the Iron Golem, which cannot.
- **Fliers** climb while you hold **Jump**, sink while you hold **Sneak**, and glide down slowly when you let go.
  They take no fall damage.
- **Climbers** go up any wall they walk into. **Slow fallers** drift down and take no fall damage.
- **Attack** makes the host hit with its own strength (2 damage if it has none), out to about 2.5 blocks past its
  front. Too far: "Out of this body's reach. Get closer." The blow is yours for PvP, claims and kill credit.
- **Speed:** land hosts are held to about a player's pace: up to 5.1 blocks a second, 5.6 at full sync (a sprint).
  Horses, donkeys, mules, llamas and camels keep their own riding speed. Fliers and swimmers in water are not held back.

![Seen from the side, a jar riding a headless bat climbs past a row of log posts, flies on, then sinks to the grass and sits there as the bat flies off](../../images/fly.gif)

*On a flier: hold **Jump** to climb, hold **Sneak** to come down and off.*

## The Neural Handshake

![From behind a jar on a headless enderman: a cyan ring closes on a white circle in the upper part of the screen, with the handshake's caption under it](../../images/handshake.gif)

*The Neural Handshake when you first board a host: press **Ability** as the ring meets the circle.*

The first time anyone boards a host, the jar and the body introduce themselves.

- A white circle appears in the upper part of the screen, well above your crosshair, with a cyan ring closing in on it
  and, under them, "NEURAL HANDSHAKE 1/3: press (your **Ability** key) on the ring". Press **Ability** once as the
  ring meets the circle. There is a short window, about a third of a second
  in each round.
- Three rounds of 1.5 seconds each. The circle flashes green for a hit and red for a miss. "Its legs wait until the
  handshake is done": you cannot move until it is over.
- Each hit: **+3% sync**. Each miss: 2 seconds of Nausea. A perfect handshake is +9%.
- Each hit plays the next note of the company jingle; a miss buzzes and the tune starts over. A perfect handshake
  finishes the jingle with a little teal sparkle. Only you hear it: the rest of the office is spared.
- It happens once per body. Getting off halfway cancels it, and it starts again next time.
- Not a fan: set `handshake = false` in the client config for a flat +5% instead.

## Sync

Sync is how well the jar and the body get along. It starts at 0 and grows **1% every 12 seconds you ride**: 10 minutes
of riding to 50%, 20 to 100%. It does not grow while nobody rides.

| Sync | What you get |
|---|---|
| under 25% | the legs stop listening for half a second every 10 seconds |
| 25% | the body's traits: fire immunity, water breathing, no fall damage, knockback immunity, night vision, Dolphin's Grace, and creatures of its kind leaving you alone |
| 50% | the **Ability** (and the body will take Neural Lace) |
| 75% | the **Secondary** |
| 100% | +10% health, damage and speed; the advancement **Fully Synced** |

Below the mark: "Needs 50% sync". A body moves its own way from the first second: a flier flies, a spider climbs, a
chicken floats; until 25% the host panel says "Moves as itself now; traits at 25% sync". Using an ability the body does not
have: "Cow has no trick for that. Try another body." Too soon after the last: "This body is catching its breath. One
moment." Boarding your first host earns **Hostile Takeover**.

Each time sync passes a quarter (25, 50, 75, 100%), a teal ring runs down the body; at 100% a wide pale ring spreads
on the ground. Anyone nearby can see it.

## Freshness and rot

A host loses **2% freshness a minute**, ridden or not: 50 minutes from fresh to nothing. Below 50% it walks 15% slower,
starts to slump forward, and a fly finds it. Below 25% it walks 30% slower, slumps further, sways, and has two flies.
Below 10% it stumbles now and then and has three. The flies hum, faintly and high. At 0 it falls apart, drops what it
would drop, and puts you on the ground. An embalmed body has none of this.

**Embalming Fluid** (shapeless: Saline Bottle, Spider Eye, Sugar, Bone Meal; stacks to 16). **Use** it on a host:
freshness back to 100%, and for the next 20 minutes it rots at **half** the rate. It does not stop rot. You get the
bottle back. "Embalmed: fresh again, and it keeps longer". It goes in with a hiss, a lavender sparkle and a ding. On a creature with its head on: "Embalming Fluid is for host
bodies. Use a Surgical Saw on it first." On a machine: "Machines don't rot. Embalming Fluid is for flesh." Hosts cannot
eat: food gets "Nothing to eat with. Embalming Fluid keeps it fresh."

**Neural Lace** (shaped: Gold Nugget, String, Gold Nugget / Spider Eye, Synapse Chip, Spider Eye / Gold Nugget, String,
Gold Nugget). **Use** it on a host at **50% sync or more**: freshness back to 100%, and the body **never rots again**.
"Neural Lace grafted: this body will never decay". Under 50%: "The lace needs at least 50% sync to take", and you keep
the lace. Once a body is laced, Embalming Fluid is refused and kept: "Laced bodies never rot. Keep the Embalming
Fluid for one that does." A second lace: "This body is laced already. Keep the Neural Lace."

![A Body Locker letting a headless body step out in front of it](../../images/body_locker.gif)

*A body checked out of the Body Locker: **Use** the locker.*

**Body Locker** (shaped: Surgical Steel Ingot, Iron Door, Surgical Steel Ingot / Surgical Steel Ingot, Glass, Surgical
Steel Ingot / Surgical Steel Ingot, Packed Ice, Surgical Steel Ingot). A theatre cloakroom, two blocks tall. **Use** it
to check in the nearest unridden host within 3 blocks, where time stops for it: "Cow stored. It will keep." The body is
whisked inside, the shutter rolls down, the ticket clinks, the body's portrait appears in the header and Noggin & Sons
approves. **Use** it again and the body steps out in front at once, "Cow released", while the shutter unlatches, the
bell rings and the shutter rolls back up. The body goes back only to whoever
checked it in, or to someone they trust (`/headoffice trust`, or their team). Anyone else: "That body is someone
else's. Its owner can trust you with /headoffice trust." A body stored before 0.4.0 carries no owner on its ticket, and
anyone can take it out. It holds one body, takes shells and your own mechas, and will not take someone else's mecha, or
a pet whose owner doesn't trust you (the same line). Break the locker and the body walks out, but a locker holding
someone's body breaks only for its owner or someone they trust: "That locker holds someone else's Cow. Its owner can
break it." (said once for each time you hold the button down) (An empty locker, or one holding a body stored before 0.4.0, breaks for anyone.) Nothing in range: "No host
body within 3 blocks". A jar can work it. It needs no power and takes none from cables.

## The host HUD

While hosted, the top left of the screen shows the host's name, a red health bar, a green freshness bar ("Fresh 87%"),
a purple sync bar ("Sync 40%"), and a line for each ability the body really has: green with its key once it is open
("R: Teleport", with your key), grey with the sync it opens at until then ("Teleport (further): 75% sync"). A second
ability of the same kind as the first is called "(further)". A body with none says "No abilities in this body". A
Utility Shell shows no freshness, and says "NO CHARGE: recharge at a Charging Dock" when your jar is flat. The panel is
no wider than a third of the screen; a long line wraps. With Jade installed, looking at a host shows its freshness,
sync and abilities (see [Other mods](integrations.md)).

## Abilities

| Ability | What it does |
|---|---|
| Teleport | the body jumps to the block you look at |
| Explode | a blast that breaks no blocks; the body is gone and your jar loses half its integrity unless it has a Shock Lid |
| Fireball | fireballs where you look (blaze: three small; ghast: one large) |
| Arrows | a volley of arrows that cannot be picked up |
| Web Shot | a cobweb on the creature or block you look at, only into open air; it melts after 10 seconds. Blocked: "No room for a web there. Aim at open air." |
| Charge | a lunge forward that hits and knocks back what is in the way |
| Pounce | a charge with a hop |
| Toss | throws the creature you look at (within 4 blocks) into the air |
| Roar | everything nearby gets Slowness V and Weakness and is pushed back |
| Ink | Blindness for 4 seconds on everything within 6 blocks |
| Sonic Boom | 10 damage to the creature you look at, up to 15 blocks |
| Groan | every creature of the host's kind within 16 blocks attacks the one you look at |
| Echolocation | everything within 16 blocks glows for 10 seconds |
| Wind Charge | a wind charge where you look |
| Splash | a splash Potion of Weakness |
| Hover | the body floats up, then drifts down |
| Sprint | Speed III for 5 seconds |
| Lay Egg | an egg |
| Moo | every animal within 16 blocks that eats wheat (cows, sheep, goats...) follows you for 10 seconds, 24 at most. Nobody there: "Nobody here eats wheat. The moo has been noted." |
| Rooting | carrots, potatoes, beetroots and mushrooms within 16 blocks are outlined for you alone, through the ground, for 10 seconds, and counted: "12 things worth digging up. The snout has filed its report." |
| Shed | 1 to 3 wool of the sheep's colour; the fleece stays on |
| Spit | a llama spit where you look: 1 damage and a shove, up to 12 blocks, the blow yours |
| Sound the Bell | raiders within 32 blocks glow for 10 seconds; villagers within 32 run indoors, as for the village bell |
| Barter | a gold ingot from your pockets goes to the piglin's hand; 6 seconds later a barter's loot drops. No gold: "No gold in your pockets. Piglins check." |
| Warm Up | on or off; while on, standing still on lava heals 1 a second ("Warm Up: on" on the host panel). Off lava: "Warm Up needs lava underfoot. Stand still on it." |
| Withdraw | 5 seconds in the shell: 80% less damage, and the body goes nowhere |
| Long Jump | the frog's own leap, about 6 blocks where you look, in its jump pose |
| Hiss | creepers within 8 blocks back off for 5 seconds, their fuse put out |
| Dash | the camel's leap, about 8 blocks forward |
| Rear | the body rears; everything within 3 blocks is knocked back (players only where PvP is on) |
| Mend | an iron ingot from your pockets, +25 health. No iron: "No iron in your pockets. Golems are particular." |
| Howl | your own tame wolves within 16 blocks get up and follow you for a minute, then sit where they are |
| Dig | the sniffer digs where its nose is, as a wild sniffer does: a torchflower seed or a pitcher pod comes up 6 seconds in, and your jar's saline clouds with every sniff. Only soil (grass, dirt, podzol, moss, mud): "Sniffers dig soil: grass, dirt, moss or mud. Look at some."; never twice in one of its last 20 spots: "It remembers digging there. Try fresh ground." |
| Scent | every suspicious block and sniffer egg within 32 blocks is outlined for you alone for 10 seconds, and counted: "4 finds in range. The nose has filed its report." |
| Treasure Sense | a stream of bubbles from the body toward the nearest shipwreck, ocean ruin or buried treasure within 4 chunks, for 10 seconds. None: "No treasure in range. Try the sea." |

Aimed abilities with nothing in sight: "Nothing there to aim at. Look at a target." Times below are the cooldowns.

**The sniffer** digs only from dry ground and stands still while it digs, your jar going down with its front. It
remembers where it dug as a wild sniffer does (its last 20 spots, saved with it), and it is the one body with a trait of
its own nose: from 25% sync, Keen Nose's puffs off suspicious sand and gravel are yours. The first ride brings a memo:
"Sniffers are an endangered species. This one is now a company vehicle. Please drive it gently." Inside a trail ruin,
one dig in 10 also turns up a **Personnel Record (Fragment)** (see [The Employee Handbook](book.md)).

<details><summary>Every vanilla host</summary>

Any creature the saw accepts can be a host. One not listed here just walks: no traits, no abilities. All rot at 2% a
minute. Traits other than flight, climbing, slow fall and walking on lava need 25% sync.

| Creature | Ability (50%) | Secondary (75%) | Traits |
|---|---|---|---|
| Bat | Echolocation, 10 s | – | flight, night vision |
| Blaze | 3 fireballs, 5 s | Hover (4 s up, 7 s down), 8 s | fire immune, slow fall |
| Breeze | Wind Charge, 2 s | – | no fall damage |
| Camel | Charge (a shove, no damage), 4 s | Dash (the camel's leap, about 8 blocks), 5 s | – |
| Cat | Hiss (creepers within 8 back off for 5 s), 10 s | – | no fall damage; phantoms keep off (as they always have) |
| Cave Spider | Web Shot (12 blocks), 3 s | – | climbs, night vision |
| Chicken | Lay Egg, 60 s | – | slow fall |
| Cow | Moo (wheat-eaters within 16 follow you for 10 s), 20 s | – | – |
| Creeper | Explode | – | – |
| Dolphin | Charge (4 damage), 3 s | Treasure Sense (4 chunks), 60 s | water breathing, Dolphin's Grace for you |
| Donkey | Sprint, 10 s | Rear (knockback ring, 3 blocks), 8 s | – |
| Drowned | Groan, 10 s | – | water breathing; zombies leave you alone |
| Enderman | Teleport (24 blocks), 3 s | Teleport (48 blocks), 10 s | endermen leave you alone |
| Fox | Pounce (3 damage), 3 s | – | night vision |
| Frog | Long Jump (about 6 blocks), 4 s | – | no fall damage |
| Ghast | 1 large fireball, 3 s | – | flight, fire immune |
| Glow Squid | Ink, 10 s | – | water breathing, night vision |
| Goat | Charge (2 damage, big knockback), 4 s | – | no fall damage |
| Horse | Sprint, 10 s | Rear (knockback ring, 3 blocks), 8 s | – |
| Husk | Groan, 10 s | – | zombies leave you alone |
| Iron Golem | Toss, 2 s | Mend (an iron ingot, +25 health), 10 s | knockback immune; cannot jump |
| Llama | Spit (1 damage, 12 blocks), 2 s | – | – |
| Mule | Sprint, 10 s | Rear (knockback ring, 3 blocks), 8 s | – |
| Ocelot | Sprint, 8 s | – | no fall damage |
| Phantom | Pounce (6 damage), 4 s | – | flight |
| Pig | Rooting (crops and mushrooms within 16 outlined for 10 s), 15 s | – | – |
| Piglin | Barter (a gold ingot; loot after 6 s), 6 s | – | piglins leave you alone |
| Polar Bear | Roar (4 blocks, 1.5 s), 10 s | – | – |
| Ravager | Charge (12 damage), 5 s | Roar (6 blocks, 2 s), 10 s | – |
| Sheep | Shed (1 to 3 wool), 60 s | – | half fall damage |
| Skeleton | 3 arrows, 6 s | – | 2.5 hearts less health |
| Sniffer | Dig (a torchflower seed or pitcher pod where its nose is), 2 min (1 at 100% sync) | Scent (suspicious blocks and sniffer eggs within 32 outlined for 10 s), 30 s | Keen Nose: suspicious sand and gravel within 12 puff for you |
| Spider | Web Shot (16 blocks), 3 s | – | climbs, night vision |
| Squid | Ink, 10 s | – | water breathing |
| Stray | 3 arrows, 6 s | – | – |
| Strider | Warm Up (on or off: still on lava, heal 1 a second) | – | fire immune; walks on lava |
| Turtle | Withdraw (80% less damage, no moving, 5 s), 15 s | – | water breathing |
| Villager | Sound the Bell (32 blocks), 60 s | – | iron golems leave you alone |
| Warden | Sonic Boom, 10 s | – | night vision, knockback immune |
| Witch | Splash, 5 s | – | – |
| Wolf | Pounce (4 damage), 3 s | Howl (your tame wolves within 16 follow for 60 s), 30 s | – |
| Zombie | Groan, 10 s | – | zombies leave you alone |

</details>

<details><summary>Hosts from other mods</summary>

Each works only when its mod is installed. Rot is 2% a minute unless the last column says otherwise.

| Creature | Abilities | Details |
| --- | --- | --- |
| Flying Cow<br>**Mod** Aether | **Ability (50%)** –<br>**Secondary (75%)** – | **Traits** flight<br>**Rot**  |
| Moa<br>**Mod** Aether | **Ability (50%)** Hover, 6 s<br>**Secondary (75%)** Sprint, 10 s | **Traits** slow fall, no fall damage<br>**Rot**  |
| Phyg<br>**Mod** Aether | **Ability (50%)** –<br>**Secondary (75%)** – | **Traits** flight<br>**Rot**  |
| Capelobo<br>**Mod** Brazil Legends | **Ability (50%)** Pounce (5 damage), 3 s<br>**Secondary (75%)** – | **Traits** night vision<br>**Rot**  |
| Headless Mule<br>**Mod** Brazil Legends | **Ability (50%)** 1 fireball, 2 s<br>**Secondary (75%)** Sprint, 10 s | **Traits** fire immune; needs no saw<br>**Rot** never |
| Mapinguari<br>**Mod** Brazil Legends | **Ability (50%)** Roar, 10 s<br>**Secondary (75%)** Charge (8 damage), 6 s | **Traits** knockback immune<br>**Rot**  |
| Saci Pererê<br>**Mod** Brazil Legends | **Ability (50%)** Teleport (8 blocks), 3 s<br>**Secondary (75%)** – | **Traits** no fall damage<br>**Rot**  |
| Copper Golem<br>**Mod** Friends & Foes | **Ability (50%)** –<br>**Secondary (75%)** – | **Traits** –<br>**Rot** never |
| Tuff Golem<br>**Mod** Friends & Foes | **Ability (50%)** –<br>**Secondary (75%)** – | **Traits** knockback immune<br>**Rot** never |
| Wildfire<br>**Mod** Friends & Foes | **Ability (50%)** 3 fireballs, 2 s<br>**Secondary (75%)** – | **Traits** fire immune, slow fall; blazes leave you alone<br>**Rot**  |
| Foliaath<br>**Mod** Mowzie's Mobs | **Ability (50%)** Pounce (6 damage), 2 s<br>**Secondary (75%)** – | **Traits** knockback immune<br>**Rot** 1%/min |
| Grottol<br>**Mod** Mowzie's Mobs | **Ability (50%)** Charge (4 damage), 4 s<br>**Secondary (75%)** – | **Traits** knockback immune<br>**Rot** never |
| Mutant Creeper<br>**Mod** Mutant Monsters | **Ability (50%)** Explode (bigger), 10 s<br>**Secondary (75%)** Pounce (6 damage), 3 s | **Traits** –<br>**Rot**  |
| Mutant Enderman<br>**Mod** Mutant Monsters | **Ability (50%)** Teleport (32 blocks), 2 s<br>**Secondary (75%)** Toss, 3 s | **Traits** endermen leave you alone<br>**Rot**  |
| Mutant Skeleton<br>**Mod** Mutant Monsters | **Ability (50%)** 5 arrows, 2 s<br>**Secondary (75%)** – | **Traits** skeletons leave you alone<br>**Rot**  |
| Mutant Zombie<br>**Mod** Mutant Monsters | **Ability (50%)** Roar, 8 s<br>**Secondary (75%)** Toss, 3 s | **Traits** knockback immune; zombies leave you alone<br>**Rot**  |
| Alligator<br>**Mod** Naturalist | **Ability (50%)** Pounce (7 damage), 3 s<br>**Secondary (75%)** – | **Traits** water breathing<br>**Rot**  |
| Bear<br>**Mod** Naturalist | **Ability (50%)** Roar, 10 s<br>**Secondary (75%)** – | **Traits** –<br>**Rot**  |
| Elephant<br>**Mod** Naturalist | **Ability (50%)** Toss, 3 s<br>**Secondary (75%)** Charge (6 damage), 5 s | **Traits** knockback immune<br>**Rot**  |
| Giraffe<br>**Mod** Naturalist | **Ability (50%)** Sprint, 10 s<br>**Secondary (75%)** – | **Traits** –<br>**Rot**  |
| Komodo Dragon<br>**Mod** Naturalist | **Ability (50%)** Pounce (5 damage), 3 s<br>**Secondary (75%)** – | **Traits** –<br>**Rot**  |
| Lion<br>**Mod** Naturalist | **Ability (50%)** Pounce (6 damage), 2 s<br>**Secondary (75%)** Roar, 10 s | **Traits** –<br>**Rot**  |
| Rhino<br>**Mod** Naturalist | **Ability (50%)** Charge (8 damage), 3 s<br>**Secondary (75%)** – | **Traits** knockback immune<br>**Rot**  |
| Tiger<br>**Mod** Naturalist | **Ability (50%)** Pounce (6 damage), 2 s<br>**Secondary (75%)** – | **Traits** night vision<br>**Rot**  |
| Baryonyx<br>**Mod** OreSpawn | **Ability (50%)** Pounce (6 damage), 3 s<br>**Secondary (75%)** – | **Traits** water breathing<br>**Rot**  |
| Cryolophosaurus<br>**Mod** OreSpawn | **Ability (50%)** Charge (6 damage), 3 s<br>**Secondary (75%)** – | **Traits** –<br>**Rot**  |
| Emperor Scorpion<br>**Mod** OreSpawn | **Ability (50%)** Pounce (8 damage), 3 s<br>**Secondary (75%)** – | **Traits** knockback immune<br>**Rot**  |
| Mothra<br>**Mod** OreSpawn | **Ability (50%)** –<br>**Secondary (75%)** – | **Traits** flight, slow fall<br>**Rot**  |
| Spider Robot<br>**Mod** OreSpawn | **Ability (50%)** Web Shot, 3 s<br>**Secondary (75%)** – | **Traits** climbs, no fall damage<br>**Rot** never |
| T-Rex<br>**Mod** OreSpawn | **Ability (50%)** Roar (8 blocks), 8 s<br>**Secondary (75%)** Charge (10 damage), 5 s | **Traits** knockback immune<br>**Rot**  |
| Chomper<br>**Mod** Plants & Zombies | **Ability (50%)** Pounce (8 damage), 3 s<br>**Secondary (75%)** – | **Traits** –<br>**Rot** 1%/min |
| Gargantuar<br>**Mod** Plants & Zombies | **Ability (50%)** Toss, 3 s<br>**Secondary (75%)** Roar, 10 s | **Traits** knockback immune<br>**Rot**  |
| Peashooter<br>**Mod** Plants & Zombies | **Ability (50%)** 1 arrow, 1 s<br>**Secondary (75%)** – | **Traits** –<br>**Rot** 1%/min |
| Sunflower<br>**Mod** Plants & Zombies | **Ability (50%)** –<br>**Secondary (75%)** – | **Traits** –<br>**Rot** 1%/min |
| Beehemoth<br>**Mod** Bumblezone | **Ability (50%)** –<br>**Secondary (75%)** – | **Traits** flight, slow fall; bees leave you alone<br>**Rot**  |
| Boar<br>**Mod** Twilight Forest | **Ability (50%)** Charge (3 damage), 3 s<br>**Secondary (75%)** – | **Traits** –<br>**Rot**  |
| Deer<br>**Mod** Twilight Forest | **Ability (50%)** Sprint, 10 s<br>**Secondary (75%)** – | **Traits** no fall damage<br>**Rot**  |
| Minotaur<br>**Mod** Twilight Forest | **Ability (50%)** Charge (8 damage), 4 s<br>**Secondary (75%)** – | **Traits** minotaurs leave you alone<br>**Rot**  |
| Skeleton Druid<br>**Mod** Twilight Forest | **Ability (50%)** Splash, 5 s<br>**Secondary (75%)** – | **Traits** druids leave you alone<br>**Rot**  |
| Troll<br>**Mod** Twilight Forest | **Ability (50%)** Toss, 3 s<br>**Secondary (75%)** – | **Traits** knockback immune<br>**Rot**  |
| Yeti<br>**Mod** Twilight Forest | **Ability (50%)** Toss, 3 s<br>**Secondary (75%)** Roar, 10 s | **Traits** –<br>**Rot**  |

</details>

## The headless chicken

![A headless chicken runs and flaps across a small farmyard past a pond and the hay, stops for a breath, then sets off again](../../images/headless_chicken.gif)

A chicken sawn without a jar does not stand still: it runs in tight, flapping circles round the spot where it was cut,
hopping every half second and stopping for breath every six, and never goes more than **12 blocks** from that spot. It
goes round ponds, lava and drops of more than a block; knocked further out, it heads straight back. DOLORES has a word,
every time: "DOLORES: It will be fine. Probably." It stops while someone rides it (and starts again two seconds after),
on a lead, in a boat or on a Treadmill, and it still lays its eggs. A chicken host from before 0.6.3 runs round where it
stands. The server value `bodies.headlessChicken` turns the running off. Watching one run for 10 seconds, within 16
blocks, earns the hidden advancement **Running Around Like a Headless Chicken**.

## The Corporate Wellness Treadmill

![The company gym: a headless cow, chicken, horse and spider walk in place on Treadmills in a row against a brick wall, under two Safety Placards showing "A HEALTHY BODY IS A PRODUCTIVE BODY"](../../images/company_gym.gif)

**Corporate Wellness Treadmill** (shaped: three Leather / Servo, Neuro-Copper Wire, Servo / three Surgical Steel
Ingots). Two blocks long, placed like a bed: the near end where you click, the console end away from you. No room:
"The belt needs two clear blocks in front of you." Breaking either end breaks both and drops one Treadmill.

Ride a host onto the belt, stop on it and get off with **Sneak**: "Clocked in." The body walks in place, facing the
console, and makes FE by species:

| FE/t | Bodies |
|---|---|
| 2 | silverfish, endermite |
| 4 | skeleton, stray, bogged, wither skeleton, skeleton horse, turtle |
| 6 | zombie, husk, drowned, zombified piglin, zombie villager, zombie horse, cat, armadillo, snow golem |
| 8 | pig, sheep, fox, creeper, cave spider, frog, rabbit, ocelot, and any body not listed here |
| 10 | cow, mooshroom, villager, wandering trader, goat, wolf, witch, pillager, vindicator, evoker, illusioner, piglin, piglin brute |
| 12 | chicken (it never stops), panda |
| 14 | llama, trader llama, spider |
| 16 | donkey, enderman |
| 18 | mule, polar bear |
| 20 | horse, sniffer |
| 24 | camel |

It holds 10 kFE and pushes up to 1,000 FE/t from its **near end** into the machines touching it, as the Galvanic Pile
does; the dial on its console shows the rate. A body on the belt rots **twice as fast** (an embalmed one at the usual
rate); a laced body is Tired and makes half, for good; full sync adds 10%. A jar riding a body on the belt makes the FE
too, and syncs as on any ride, but forward goes nowhere: back, strafe or jump step off. **Use** it with an empty hand
to read it ("Cow: 10 FE/t. Fresh 92%, sync 40%."), or "Belt idle. Ride a body on and get off to clock it in." The
first time a Treadmill powers a machine, its owner gets a memo ("Your colleague is walking for the company. Please
keep the belt clear and the body fresh.") and **Corporate Wellness**; 100 FE/t from Treadmills within 16 blocks earns
**Cardio Department**. Whatever falls from a body on the belt lands at the near end, so a hopper under it collects.

Some bodies refuse: fliers ("A Bat doesn't walk. Try a cow."), swimmers ("Out of its depth."), the ghast ("Ghasts do
not do cardio."; a happy ghast: "Happy ghasts do not do cardio either. They are already happy."), the strider ("It
won't walk on anything but lava."), slimes and magma cubes ("A Slime bounces. The belt needs feet."), the iron golem,
ravager, warden, hoglin and zoglin ("Iron Golem needs the Industrial Treadmill. Head Office has it on order."),
Utility Shells and mechas ("Shells run on charge, not cardio."), and any creature with its head still on ("Staff with
heads use the stairs."). The rates and refusals are a data map,
`data/<namespace>/data_maps/entity_type/treadmill.json` (`{"fe": 10}` or `{"refuse": "flier"}`), so a modpack can add
its own creatures; the server value `bodies.treadmillOutput` (100%) scales every rate.

## The Headless Mule

The Headless Mule from Brazil Legends never had a head, so it needs no saw: as a **jar**, **Use** it and you are aboard.
It never rots, is fire immune once synced, throws fireballs and sprints. Riding one earns **Mula-sem-cabeça**.

---

← [Shrink a head or restore it](downsizing.md) · [Player handbook](README.md) · [Drive a robot](shells.md) →
