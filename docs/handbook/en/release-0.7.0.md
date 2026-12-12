[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.7.0 · The workforce

[New](#new) · [Changed](#changed) · [Updating](#updating)

Hire living creatures as staff. Give them a Time Clock, a job on a card and a shift, and they haul, sort, farm and
keep watch on your site while you do something else.

<img src="../../images/dusk_queue.gif" width="600" alt="Six lanyarded zombies at dusk leave their ring round the Time Clock, queue in front of it and step up one at a time to punch in, each walking off with its card; then, close up, a late zombie's card goes into the slot and the lever is pulled">

## New

- **The Staff Lanyard.** **Use** it on a living creature to hire it. A badge drops over its head, it looks at you and
  waits for work. Its own mind is off: it never despawns and attacks nobody of its own accord. Hostiles must be worn
  down to half their health first.

  <img src="../../images/lanyard_hire.gif" width="420" alt="A zombie walks up and attacks the player, who hits it twice with an iron sword, then uses the Staff Lanyard on it: the loop and the teal badge drop onto its chest, it stops, faces the player and walks off to stand by the Time Clock">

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

  <img src="../../images/detail_of_six.gif" width="420" alt="At sunset a player walks backwards across a field while a detail of six keeps close in front of them, each wearing a teal staff badge: a zombie in a yellow Hard Hat named Ernest, two spiders, a skeleton, a wolf and a cat">

- **Letting staff go.** **Sneak** + **Use** a Clipboard on a worker twice within 3 seconds. You get the lanyard back
  with a Notice of Separation; the creature works its notice, is seen off the site, and is an ordinary creature
  again. It "may not take it well."
- **Quirks.** Staff keep a habit of their kind. The enderman stops when stared at ("Do you mind?"), a piglin pockets
  the odd item, a llama left unpaid spits at whoever opens its clock.

## Changed

- **Turrets and golems spare staff.** Turret Pedestals now spare lanyarded monsters and all staff. Iron golems, snow
  golems and wolves leave staff alone unless staff start it.
- **The Safety Placard** has four new notices, among them "STAFF ARE NOT LUNCH", and clearer lettering.
- Five advancements, three memos, six handbook entries, and staff commands for operators.

## Updating

- Worlds from 0.6.3 load as they are.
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

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
