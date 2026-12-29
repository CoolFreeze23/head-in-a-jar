[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/board.md)

# Board of Directors: heads at work

Use a head in a pedestal, an array, an Employee Mount or a socket.

[Turret Pedestal](#turret-pedestal) · [Cerebral Array](#cerebral-array) · [Employee Mount](#employee-mount) · [Neural Socket](#neural-socket)

A head is too valuable to waste. Saw one off with an empty jar in your other hand (see the Surgical Saw) and the
**Jarred Head** finds work here. **Use** a block while holding the head to fit it; **Use** with an empty hand to take
it back.

## Turret Pedestal

![A Turret Pedestal holding a blaze head's jar in its brass vise swings round onto a zombie nine blocks off and fires; the fireballs arc over, the zombie burns and falls](../../images/turret_vise.gif)

*A Turret Pedestal swinging onto a zombie: fit a jarred mob head and give it power.*

The **Turret Pedestal** stands two blocks tall. Put a hopper between two gold ingots in the top row, a dispenser between two Surgical Steel Ingots in the middle and redstone between two more Surgical Steel Ingots at the bottom.

Fit a Jarred Head to the pedestal to guard a 16-block radius. The head uses its old attacks. The pedestal draws **1 FE/t** on watch and **10 FE/t** while tracking a target. Remove the head to stop the draw. The pedestal stores 40,000 FE and accepts up to 2,000 FE per tick.


| Head | Attack | Every |
|---|---|---|
| Skeleton | arrow; needs arrows in a chest or other container under or beside the pedestal. With none it clicks and waits | 1 s |
| Stray | arrow with slowness (10 s) | 1 s |
| Bogged | arrow with poison (5 s) | 1 s |
| Blaze | fireball | 1.5 s |
| Guardian, Elder Guardian | locks on for 2 s, then a laser for 6 damage (3 hearts) | 3 s |
| Creeper | explodes when a hostile comes within 3 blocks; the head is spent | once |
| Zombie, Husk, Drowned | bites for 4 damage within 2.5 blocks | 1 s |
| Snow Golem | snowball; slowness on what it hits | 0.5 s |
| Witch | splash potion of Weakness | 3 s |
| Evoker | a line of fangs toward the target | 3 s |

It shoots only hostile mobs it can see, the nearest first: never through a wall. It never aims at its owner (whoever
placed it), other players (unless the server sets `pvpTurrets`, then only players not on the owner's team), tame
pets, villagers, iron golems or the owner's team, and its arrows, fireballs, splashes, fangs and blasts pass over all
of them.

The head's jar sits at full size in the mount's vise, which opens for an Overflow Bell, S or M. With nothing to shoot it sweeps 60 degrees either side of its front; given a
target it swings round onto it and tilts to aim; without power it droops. Each shot kicks the barrel back, and each
head has its own: the blaze winds up with a flame at the muzzle, the zombie headbutts, the creeper hisses, the evoker
nods. A guardian's lock shows as a guardian beam from the muzzle to its target, warming from cold purple to yellow over
the two seconds while brackets close on the target, amber, then red; a ring flashes when the laser lands.

**Lookouts.** Any other head fits too: "Cow head: no attack. It will keep watch and raise the alarm." A Lookout
deals no damage. It looks for a hostile once a second, by the same rules, and while one is in sight it raises its
species' own alarm (a moo, a cluck) with a double ding ("Lookout raises the alarm") every 5 seconds, makes the
hostile glow for everyone for 5 seconds, turns to it and says a line over its jar the first time; its saline stirs.
1 FE/t watching, 2 FE/t alarmed. The server value `heads.lookouts` turns Lookouts off (the pig's old refusal comes
back). Only the employer and those they trust may take a head with an employer out.

![Two Turret Pedestals with a Galvanic Pile between them, a comparator and a redstone lamp behind the left one: a zombie walks in from far off, the cow Lookout says "Moo! Intruder at the canteen." over its jar, the zombie glows and the lamp lights; the skeleton head beside it shoots until the zombie falls, and the lamp goes out](../../images/lookout.gif)

*A cow Lookout raising the alarm while the skeleton head next door does the shooting; its comparator lights the lamp.*

**The nose.** A sniffer head is a Lookout that smells: it alarms on the nearer of a hostile it sees within 16 blocks and
one it smells within 12, through walls, invisible ones included. It never smells players ("It does not smell
colleagues. HR has asked it not to."). The first hostile it finds without seeing it sends a memo and the advancement
**Nose for Trouble**.

**The comparator.** A comparator against either cell of a Turret Pedestal reads **15** while its Lookout is alarmed or
its head has a target, and for 2 seconds after; 0 otherwise.

Refusals (the mount shakes its head): "A turret needs a brain. Fit a Jarred Head.", "This turret has its head
(Skeleton). Take it out by hand first." Fitting a bow head
with no arrows in reach warns "No arrows in reach. Put a Chest of them under it."; a creeper head warns "A creeper
head goes off once and is spent. Choose the spot."

## Cerebral Array

![A Cerebral Array three blocks by three on three tiers, nine heads in full-size jars (a villager's, a creeper's and a pig's among them): the gavel on the chairman's desk comes down, the members' cards turn up green or red one after another, then fold away](../../images/cerebral_array_jury.gif)

*A Board Meeting at a Cerebral Array: the gavel comes down and the members vote.*

**Cerebral Array:** a Life Support Jar between two Surgical Steel Ingots, Synapse Chips above and below, Neuro-Copper
Wire in the corners. A jury box three by three on three tiers, each member in its own full-size jar, the chairman's
desk on top. It needs three by three clear and four high: "The Board needs three by three clear, four high. It does
not sit in halls."

Up to nine jarred heads make FE by thinking very hard about broth. **Use** it to open the rack: nine head slots and a
tenth for the **Board Room Core**. Heads and the Core go in by hand only. Each head drinks 1 mB of **Nutrient Broth**
a second; **Use** a broth bucket on the Array or pipe it in (tank 8,000 mB, shown on the urn). No broth, no power.

**The Gallery.** A head in an Overflow Bell sits only in the Gallery, the back row's centre, one at a time, and only
with both seats beside it empty; while it sits, those seats are withdrawn and a placard stands on each. "Seat
withdrawn while a bell sits in the Gallery. Do not lean on the placard." A head reduced on intake is no bell and sits
anywhere.


| Head | FE/t |
|---|---|
| Zombie, Husk, Drowned | 20 |
| Villager, Zombie Villager, Wandering Trader | 40 |
| Witch, Piglin, Piglin Brute | 60 |
| Enderman | 80 |
| Wither Skeleton | 100 |
| Evoker | 120 |
| Any other jarred mob | 10 |
| Dragon Head (with the Board Room Core) | 300 |

- Fed, the heads sit up and bob a little and the chairman lifts his gavel every few seconds; unfed, they sag.
- Five or more heads hold a **Board Meeting**: output +10%, and every five minutes a vote: the gavel comes down, the
  jurors' cards flip up one by one, and the result is announced to everyone within 32 blocks: "[Board Meeting] Motion:
  dental cover. Carried 4 to 1." A motion carries only when the ayes outnumber the nays (a tie does not), and the line
  says when it falls: "[Board Meeting] Motion: a team picnic. Not carried: 1 for, 4 against." The Board can be heard
  murmuring.
- **A longer lunch.** A successful vote saves this Array 1 mB of broth a second for 60 seconds while five or more heads sit on the Board. The discount comes after farmer and cow savings and never stacks. The minimum bill stays at 1 mB/s.
- **Other minutes.** If dental cover, the gardens or the moss win a vote, stay for the decision. Only the longer lunch reduces the broth bill.
- **Seniority.** A sniffer head on the Board decides a tied vote: "Carried on the casting vote of the oldest member." or
  "Not carried. The oldest member abstained from progress." (two sniffers: the lower staff number; Staff No. 0000 is
  always the oldest). While it sits, two motions of its own join the agenda, "a heritage listing for the moss" and
  "restore the old gardens".
- **With Vanilla Backport**, two more motions join the agenda, "a company airship" and "a window seat for every jar",
  and a Chief Happiness Officer on the Board makes 40 FE/t instead of 20 while rain or snow falls on the Array.
- **With copper golems** (Vanilla Backport), three more: "automate the canteen", "rust-proofing for all" and "a statue
  of the chairman". When the chairman's motion carries, the nearest copper golem statue within 32 blocks of the Board
  turns round to face it with a puff: "[Board Meeting] A statue has been found and turned round." (or "It was already
  facing the Board. It always was.", or "No statue could be found. The chairman has been informed in writing.").
- The **Dragon Head** is the vanilla one. It makes nothing without a Board Room Core, and only one sits at the head of
  the table: a second makes nothing.
- The Array holds 500,000 FE and pushes power into every machine touching its lower half. The screen shows broth, FE/t
  and heads.
- Advancements: **Board Meeting** (five heads at work) and **Brain Trust** (500 FE/t).

**Board Room Core:** four gold blocks, four Synapse Chips and a Nether Star. It does one thing: lets the Dragon Head
take the chair.

**Nutrient Broth Bucket:** a water bucket, beetroot soup, mushroom stew and sugar, shapeless.

## Employee Mount

![An Employee Mount, a two-block cubicle with a villager's head in a full-size jar on the desk: the telephone receiver comes off the partition, is held to the jar while it complains, and is hung up again](../../images/employee_mount_cubicle.gif)

*A villager at its Employee Mount picks up the phone to complain.*

**Employee Mount:** four Surgical Steel Ingots and two iron ingots: a steel ingot in each top corner, an iron ingot
between two steel ones in the middle row, an iron ingot at the bottom centre. A cubicle two blocks tall: a desk, a
partition, a telephone, a stamp and a lamp, the villager in its real jar. It needs the block above it clear: "No
headroom. Needs two blocks of height."

Hang it on a machine: hold **Sneak** as you **Use** it on the machine (without Sneak, a machine with a screen opens
instead, as a chest does when you place a block against it). Then **Use** the mount with a jarred villager. The
villager works for that machine, for one emerald a day, taken from any chest or container touching the mount (not the
machine). **Use** the mount to check on them ("Librarian: on the job, paid up"); **Sneak** and **Use** with an empty
hand to take them down. Only villagers apply: "Staff positions are for a jarred Villager only." The first hire earns
**Employee of the Month**.

Paid staff stamp forms at their desk, glance about now and then, and keep the day's emerald on the tray; payday comes
with a clink. Unpaid staff give half the bonus, hang their heads, and every two minutes pick up the phone to complain
("I was promised dental."). Three days unpaid and they face the wall. Nitwits do nothing, are never paid, and complain
anyway.


| Profession | Works at | Paid | Unpaid |
|---|---|---|---|
| Librarian | DNA Sequencer (Auto) | accuracy 90% | 75% |
| Cleric | Gene Splicer | stability +10 | +5 |
| Butcher | Leech Jar | samples x1.5 quality | x1.25 |
| Farmer | Cerebral Array | half the broth | three quarters |
| Fletcher | Turret Pedestal | fires 25% faster | 12.5% |
| Mason | Separation Chair | blade wear 3 per operation instead of 5 | 4 |
| Armorer, Weaponsmith, Toolsmith | Assembly Gantry repair | each plate a third further | about a seventh |
| Fisherman | Saline Mixer | 25% faster | 12.5% |
| Cartographer | Relay Mast | range +50% | +25% |

Shepherds and leatherworkers have no post in the company. A machine can take a mount on each side. On a two-block
machine a mount counts against either half, facing it, or standing on top of the machine; the Separation Chair and
the Assembly Gantry also take one on top.

## Neural Socket

![A jar plugged into a Neural Socket: the channel bars on its sides and bands light and change as its outputs are set](../../images/neural_socket.gif)

*A jar plugging into a Neural Socket: as a jar, **Use** the socket.*

**Neural Socket:** redstone in the corners, Synapse Chips above and below, Neuro-Copper Wire either side of a Surgical
Steel Ingot. One block tall. It needs no power.

Its six redstone channels show as lit bars, one per face: on its four sides, a band under its cap (up) and its foot
(down). When a jar plugs in, or a head is fitted, the clamps rise round the jar, the jack plugs up into it and the bars
light once in turn.

**Plug yourself in.** In **jar** form, **Use** the empty socket. You sit on top in **socket** form and drive six
redstone channels, one per face:

- **scroll** picks a face, **Secondary** steps to the next;
- the hotbar keys set that face's level, 1 the lowest (level 1) and 9 full (15); 0 turns it off. Your hotbar stays
  where it was;
- **Ability** sends a full-strength pulse on it (the first earns **Ask Me Anything**);
- **Sneak** and **Jar menu** unplug: "Unplugged. Back to a plain jar."

The HUD shows every face's output and the signal it receives, how many items sit in touching inventories and how full
touching tanks are. You cannot move or use things while plugged in: "Plugged into the socket. Sneak with the jar menu
key to unplug first." If the socket is broken or you are moved away: "The socket let go. Back to a plain jar."

**Or let a mob head run it.** A jarred head runs a fixed program on all six faces:


| Head | Program |
|---|---|
| Zombie, Husk, Drowned | a 1 Hz clock: on half a second, off half a second |
| Villager | a staircase, 1 up to 15 in eight steps, one step every half second |
| Enderman | full signal while any player within 16 blocks looks straight at it |

Other heads have no program: "That head (Pig) has no program. Try zombie, villager, enderman." A socket with
someone plugged in: "Steve is plugged in. Wait until they unplug." Refused, the open clamps hop, or the shut ones
chatter.

---

← [Assign a desk job](desk-jobs.md) · [Player handbook](README.md) · [Hire staff and assign routes](workforce.md) →
