[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/release-0.8.0.md)

# What's new in 0.8.0 · The Supplier Contract

[New](#new) · [Updating](#updating)

Head in a Jar now works with Vanilla Backport, which brings the newer Minecraft creatures to 1.21.1. Head Office calls
it "the supplier". It is optional: without it nothing changes, and with it every new creature gets its proper file
instead of being treated as a generic one.

<img src="../../images/new_arrivals_jars.png" width="560" alt="Eight Life Support Jars on grass, each with a new creature's head floating in green saline: a creaking's bark head with orange eyes, a copper golem's head with its antenna, a nautilus and a zombie nautilus with their tentacles, a camel husk's head and neck, a parched skull, a happy ghast's smiling face in an Executive jar and a whole sulfur cube in a Reinforced jar">

## New

- **Eight new arrivals on file.** With the supplier installed, the creaking, happy ghast, copper golem, nautilus,
  zombie nautilus, camel husk, parched and sulfur cube each have a title, a department, a blood type, the right jar
  and their own refusals. The happy ghast's head needs an Executive jar, as its sad cousin's does; the sulfur cube is
  all head and goes in a Reinforced jar.
- **Hosts for seven of them.** Saw one at half health and a jar sits on its neck: the jar now sits on top of the happy
  ghast instead of sinking into it.

  <img src="../../images/new_arrivals_hosts.png" width="560" alt="Five headless host bodies on grass, each with a jar on its neck and a zombie head in the jar: a copper golem, a nautilus standing on its shell, a camel husk, a parched skeleton and a creaking">

- **Hiring.** The Staff Lanyard takes the happy ghast, copper golem, nautilus, zombie nautilus, camel husk and parched,
  each with its own wage. A creaking answers to its heart ("Already employed by its heart."), and a mount with a
  rider already works for the rider.
- **New Arrivals in the Directory.** The DNA Sequencer's Directory gains a last row for them, and a hidden
  advancement, New Starters, for sampling every one. The Complete Census stays at 77, so a finished Directory stays
  finished.
- **Copper chests and shelves are containers to staff.** Mark them with the Clipboard as Pick-Ups or Drop-Offs; hauling
  and sorting use them like any chest.

  <img src="../../images/copper_hauler.gif" width="420" alt="A hired copper golem named Trevor walks from a copper chest on the left to an oak shelf on the right and back, past a Time Clock standing behind them: first an apple appears on the shelf, then a loaf of bread">

- **The Unseating Policy.** A charging spear knocks riders off. A jar on a host comes off beside the body with one knock
  on the glass, and the body keeps standing. Mecha pilots, the Lunk, the Passenger Pod and Neural Sockets hold. A
  server value turns it off for hosts.

  <img src="../../images/unseating.gif" width="420" alt="Third person behind a jar riding a headless cow at a gallop across grass toward a zombie horseman in an iron helmet with a spear; the spear strikes, the picture breaks into static for a moment and the jar falls into the grass beside the cow, which keeps standing while the horseman rides past; then the jar's own view from the grass, looking up at the headless cow named Bessie">

- **Discontinued models.** Open a world without the supplier and the heads of its creatures are kept, not lost: they
  say "Discontinued model", cannot be placed, and come back when the supplier does. Staff that vanished with it are
  listed in one memo.
- `/headoffice status` lists the new arrivals on file, or "none. The supplier has not delivered."

## Updating

- Without Vanilla Backport the game plays as 0.7.2, and 0.7.2 worlds load with nothing changed. A 0.8.0 game and a
  0.7.2 server can join each other either way, as long as both have Vanilla Backport or neither does: Vanilla Backport
  turns away a game or server without it.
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

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/release-0.8.0.md)
