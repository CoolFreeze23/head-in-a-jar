[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/genetics.md)

# Genetics Department

Choose a sample tool, sequence DNA and check which bodies accept each gene.

[Collecting samples](#collecting-samples) · [Leech Jar](#leech-jar) · [Centrifuge](#centrifuge) · [DNA Sequencer](#dna-sequencer) · [Gene Splicer](#gene-splicer) · [Injecting](#injecting) · [Gene Wash](#gene-wash) · [Every creature carries a gene](#every-creature-carries-a-gene) · [All genes](#all-genes)

The Genetics Department borrows the best features of other creatures and puts them in you, your hosts and your mecha.
The work runs in five steps:

1. **Collect** a **Blood Sample** with a sampling tool.
2. **Spin** it in the **Centrifuge** into a **DNA Fraction**.
3. **Read** the fraction in the **DNA Sequencer**, which adds to your gene library.
4. **Splice** up to three genes into a **Serum Cassette** at the **Gene Splicer**.
5. **Inject** the serum: into your own body at the **Injection Rig**, or by hand into a host or a mecha with Gene Ports.

**Read this before you splice.** Every gene has a **load**. A serum's load is the sum of its genes' loads, and each
target has a limit:

| Target | Most load per serum | Serums it holds | Can reject |
|---|---|---|---|
| Your own **body** (Injection Rig) | 3 | 2 | yes |
| A **host** (by hand) | 6 | 1 | yes |
| A mecha's **Gene Ports** (by hand) | 8 | one per port | never |

A body therefore takes only genes of load 1 to 3. Most of the showy ones (Ender Blink, Guardian Eye, Frost Breath and
every legendary) weigh 4 to 6 and go only into a host or a mecha. The two active genes a body can carry are **Breeze
Updraft** and **Saci Whirl**. The full gene table is at the end of this section.

Genes work in your body only while you are in **body** or **linked** form. They belong to the body: they stay with it
when you take your head off, and come back when you put it on. They survive death unless the server sets
`keepGenesOnDeath` to false. In bodies and hosts a gene's numbers work at 70%; in a mecha at full strength.

## Collecting samples

Every sampling tool works the same way: **Use** it on a living creature, with your body on. You get a **Blood
Sample** named after the creature ("Blood Sample (Cow)"), and the tool loses one point of durability. A tool that
hurts deals 1 damage, but it **never takes a creature's last point of health**: no sample costs a specimen its life.
The draw takes a moment in your hand: the needle goes in, holds while it draws (a small wet plip, "Syringe draws"),
and comes back out.

| Tool | Sample | Limits |
| --- | --- | --- |
| **Syringe**<br>**Recipe (shaped)** iron nugget over glass over a Surgical Steel Ingot | **Draws from** anything with blood<br>**Quality** 30-60 | **Hurts** yes<br>**Gets through thick hide** no<br>**Durability** 32 |
| **Precision Syringe**<br>**Recipe (shaped)** a Lens between two gold nuggets, a Syringe under the Lens | **Draws from** anything with blood<br>**Quality** 60-90 | **Hurts** no<br>**Gets through thick hide** no<br>**Durability** 64 |
| **Leviathan Needle**<br>**Recipe (shaped)** a Precision Syringe between two netherite scraps | **Draws from** anything with blood<br>**Quality** 50-80 | **Hurts** yes<br>**Gets through thick hide** yes<br>**Durability** 16 |
| **Marrow Drill**<br>**Recipe (shaped)** Servo in a cross of three Surgical Steel Ingots, Neuro-Copper Wire below | **Draws from** marrow (skeletons, the Wither)<br>**Quality** 40-80 | **Hurts** yes<br>**Gets through thick hide** yes<br>**Durability** 64 |
| **Oil Tap**<br>**Recipe (shaped)** a bucket between two Surgical Steel Ingots on a diagonal | **Draws from** oil (iron golems, shells, mecha)<br>**Quality** 40-80 | **Hurts** no<br>**Gets through thick hide** yes<br>**Durability** 64 |
| **Ecto Trap**<br>**Recipe (shaped)** Surgical Steel Ingot over a soul lantern, four glass around | **Draws from** ecto (vex, allay, breeze, snow golem)<br>**Quality** 40-80 | **Hurts** no<br>**Gets through thick hide** yes<br>**Durability** 64 |

- **Quality** is rolled in the tool's range, then cut by up to half for a hurt creature (full at full health, half at
  a tenth), and cut by 20 more if it is poisoned, withering or on fire. Healthy, calm creatures give the best blood.
- **Thick hide:** bosses, the Elder Guardian and the Warden. "Its hide is too thick: use a Leviathan Needle". The
  bloodless tools get through too, so the Marrow Drill samples the Wither.
- **Bloodless** creatures: "No blood here: use a Marrow Drill, Oil Tap or Ecto Trap". A bloodless tool on a creature
  with blood: "Wrong tool for this creature. Its tooltip says what it draws from." On another bloodless kind it names
  the tool that creature takes: a Marrow Drill on an iron golem says "Wrong tool for this creature. Use the Oil Tap."
- Players are not specimens: "Colleagues are not samples. Draw from a creature."
- The Ender Dragon can be sampled with the Leviathan Needle, or the easy way: put **Dragon's Breath** in the
  Centrifuge.
- Ten samples earn **Out for Blood**.
- **The Living Library:** a placed head, or a head at a Turret Pedestal, Employee Mount, Neural Socket or Cerebral
  Array, gives one sample a day to its usual tool, quality 70 to 95 whatever the tool (50 to 75 for a trophy or a head
  whose bowl is empty), with no harm done: it winces. Use the tool on the plinth or the station (sneaking works too); a
  Cerebral Array gives from the first head that has not given today. Again the same day: "It gave blood today. HR
  insists on a day's rest."; an Array whose every head gave: "The whole Board gave blood today. The meeting
  continues." Only the head's employer and those they trust may draw from a head with an employer. A plinth head on
  staff loses 10 morale; station heads do not. The same head bled by hand on seven different days earns
  **Blood Bank**. The server value `heads.livingLibrary` turns it off.

A sample's tooltip shows its quality, the creature's blood type, the genes it carries, and how many auto-reads of
samples this good it takes to read each gene to a Draft. A creature with no genes (a zombie horse, or a creature from
a mod with none) says "Carries no readable genes".

**Blood types.** Warm, cold and ichor are all flesh and mix. Ender, brimstone, grave and arcane match only
themselves. Marrow, oil and ecto are bloodless. Players are warm. A serum can be rejected when a gene in it comes only
from creatures whose blood does not match the target's (see Injecting).

## Leech Jar

![A Leech Jar seen from the front, a cow behind it flashing red as a sample is drawn, the crank turning](../../images/leech_jar.gif)

*The Leech Jar sampling a cow beside it, every 30 seconds by itself.*

The **Leech Jar** (glass all round, a Surgical Steel Ingot on top, a slime ball in the middle) is a mob farm's blood
bank: a gumball machine two blocks tall with a leech in the globe. Every 30 seconds it draws a sample from one
creature standing on it, beside it or just under it, for 0.5 damage (a quarter of a heart). Its samples are small:
quality 15-35 before the health rule. It never samples players, thick hides or the bloodless. It holds nine samples and
then stops. **Use** it to empty it into your inventory ("9 samples"), or pull them out with a hopper. It needs no
power. A Leech Jar touching a placed head draws the head once a day, at the head's quality, and farms creatures the
rest of the day; beside a head it cannot draw (bloodless, or too thick a hide) with nothing else to farm its lamp
stays amber, and Jade says why.

When a creature stands beside it the leech wakes, turns to face it and presses against the glass. Each sample pops the
nozzle out, turns the crank and drops a vial into the window under the globe. Emptied, the crank turns twice and the
vials clatter out. Full, the leech sulks.

Like the syringes, the leeches never take a creature's last point of health: a farm is not a slaughterhouse.

## Centrifuge

![A Centrifuge spinning, its four hangers swinging out under the striped canopy](../../images/centrifuge.gif)

*The Centrifuge spinning samples: put Blood Samples in.*

**Centrifuge:** four Surgical Steel Ingots, Neuro-Copper Wire, two copper ingots, a Servo and redstone. Two blocks tall.

Put a Blood Sample in. Eight seconds and about 3,000 FE later you have a **DNA Fraction** of the same creature and
quality, and a **Plasma Vial**. Dragon's Breath spins into an Ender Dragon DNA Fraction of quality 60 and an empty
bottle. A dried ghast (with Vanilla Backport) spins into a happy ghast DNA Fraction of quality 50, with no vial: "It
rehydrates slightly." It holds 20,000 FE (up to 1,000 FE a tick). A full output or a flicker of power pauses it
("Paused: output full", "Paused: no power"); it carries on where it stopped. Hoppers can feed and empty it.

The rotor spins up and its four hangers swing out as it gathers speed. Load one to three samples and it runs lopsided,
wobbling, with "PLEASE BALANCE ROTOR" on its side; four run smooth. The drawer slides out while its screen is open, and
a flag goes up when there is something to collect.

**Fossils.** Brushing suspicious sand or gravel at a desert well, a desert pyramid, trail ruins or an ocean ruin turns
up a **Fossilised Sample** one time in 15, beside the find ("Sample (Unknown). Estimated age: before the company."). A
block placed by hand, or one whose find was rolled before 0.8.2, gives none. The Centrifuge spins one in 12 seconds for
3,000 FE into a DNA Fraction of quality 30 to 50, marked with its site, and gives the glass bottle back. What it was
fits where it was found: a husk, a camel or a rabbit from a desert, a sniffer, a turtle or a dolphin from a warm ocean
ruin, a drowned, a cod or a squid from a cold one, and from trail ruins a land creature your team has not sampled yet.
Only desert and trail ruins fossils have a one in 20 chance to open a sealed file. Deserts yield the giant. Trail ruins favor a missing sample of the illusioner or
(in a world without Vanilla Backport's Mounts of Mayhem content) the zombie horse. The machine spins for whoever last
opened it, or for whoever brushed the fossil out when a hopper feeds it; every member of that team online earns
**Carbon Dated**. Fossils are for reading: the Body Printer will not print one, and a syringe at a Fossilised Sample
says "It gave blood a very long time ago."

## DNA Sequencer

![A DNA Sequencer ringing up bases: keys pressed one by one and the call flag changing colour](../../images/dna_sequencer.gif)

*An auto-read: put a DNA Fraction in and press **Auto**.*

**DNA Sequencer:** four Surgical Steel Ingots, a Lens, two copper ingots, a Synapse Chip and redstone. A cash register,
two blocks tall. Holds 40,000 FE (up to 2,000 FE a tick).

Each read uses up one DNA Fraction. Call the bases yourself to earn [Fine Print](advancements.md#research-division). Auto reads still contribute to your research.

- **Auto.** Press **Auto** to process one fraction every 10 seconds at 4,000 FE per read. Base accuracy is **60%**. A [Librarian](board.md#employee-mount) raises it to 75% unpaid or 90% paid. Auto keeps going as fractions arrive. Press it again to stop.
- **Call the bases yourself.** Twelve letters scroll across the screen. Call each in turn with the **A**, **C**,
  **G** and **T** buttons (the same letters on the keyboard work while the screen is open). When the twelfth is in,
  the read happens at once for 4,000 FE: accuracy 50%, plus 50% scaled by how many you called right. "Called 11 of 12
  bases". A jar fitted with a **Cortex Coprocessor** gets one miscall forgiven.

Each base read rings up on the register: its key goes down, the crank turns and the call flag shows the base, and the
receipt grows. A read you call tallies its tabs, right and wrong. At the end the receipt is torn off and the cash drawer
rings. Anyone watching sees the keys you strike in the screen.

**How the library grows.** Each read adds, to every gene the creature carries:

> quality x accuracy x 25% / the number of genes the creature carries

With no Librarian, **Auto** earns 15% of the sample’s quality. A perfect manual read earns 25%. A quality-80 sample with one gene adds **12 percentage points** on Auto, enough for a Draft in three reads. If the creature has two genes, as a bat or cave spider does, each gets **6 points** instead. The screen shows progress for each gene up to 100%.

| Library | Band | Gene works at | Stability cost |
|---|---|---|---|
| under 30% | not usable | - | - |
| 30% or more | **Draft** | 50% | x1.5 |
| 60% or more | **Working** | 75% | x1.2 |
| 100% | **Complete** | 100% | x1 |

The library belongs to your scoreboard team, or to you alone if you have none. Teammates share every percentage. A
read is filed with whoever last pressed a button on the machine. In the Staff Directory a read you call yourself is
filed in your name; an auto-read is filed by the machine. Reading any legendary gene to 100% earns **Legendary
Genes**.

Refusals: "Nothing to read. Put a DNA Fraction in the slot." and "This creature isn't in this world. Take the
fraction out." (a fraction from a mod that is not installed; nothing is spent).

### The Staff Directory

![The DNA Sequencer's Directory tab: "Staff Directory, 2 of 77 on file", rows of spawn eggs under Livestock, Field Office, Logistics, Security and Night Shift, the sampled cow and pig undimmed with their stamps; pointing at the blank Mooshroom and Sheep cells shows where they live, the jar they want, their blood, the tool and their genes at 0% read; scrolled down, the blank Stray cell says "Found near: snowy plains, ice spikes and frozen places. Any jar. Marrow Drill, not a syringe."](../../images/staff_directory.gif)

*The Staff Directory: point at a blank cell for where to find the creature and what to draw it with.*

The Sequencer's screen has two tabs: **Sequencer** and **Directory**. The Directory is every vanilla creature, 82 of
them, in rows by department, each shown by its spawn egg (a personnel folder for the two that have none). A cell is
stamped when anyone on your team **samples** the species, **jars** its head or **rides** it as a host. Point at a cell
for its blood type, the tool it wants, its genes and your team's read of each, its title as a head and the jar its
head needs; a blank cell gives a hint on where to find it. Three creatures show as **[REDACTED]** until filed: "Head
Office has no record of this creature." They are the giant, the illusioner and the zombie horse, and a fossil from the
Centrifuge can be any of them; once filed, the giant's and the illusioner's cells show a personnel folder, as neither
has a spawn egg ("Giant: filed by you"). Creatures from other mods get a row of their own per mod. When a teammate
files a species while you have the tab open, the top of the grid says so: "Pufferfish: filed by Alex".

Ten species stamped brings a memo ("Your directory is filling up. Lunch is your problem."), 25 species jarred earns
**Headhunter**, and sampling all 77 species on the books earns **Complete Census**. The counter tracks samples only. The three sealed samples earn a separate closing memo. The Directory belongs to your
scoreboard team, or to you alone, like the gene library. Species already in your library from before 0.6.2 start
stamped as sampled where the gene belongs to that species alone. A mecha's Bio-Scanner adds "Unfiled" to a creature
your team has never sampled.

## Gene Splicer

![A Gene Splicer at work: the wheel turning and the needle stitching](../../images/gene_splicer.gif)

*A splice under way: pick genes, load gel and a bottle, press **Splice**.*

**Gene Splicer:** two Lenses, a Synapse Chip, four Surgical Steel Ingots, a brewing stand and redstone. A sewing
machine, two blocks tall. Holds 40,000 FE (up to 2,000 FE a tick).

The screen has three strand rows. **Use** the arrows on each row to cycle through every gene your library holds at
Draft or better; names are coloured by band. Load the slots: an optional **catalyst**, a **Bio-Gel**, a glass
bottle. Read the numbers, then press **Splice**. A splice takes 60 seconds and about 20,000 FE, uses one catalyst, one
Bio-Gel and the bottle, and makes a **Serum Cassette**. The first earns **Splice of Life**.

Each gene picked lifts its spool, threaded in the gene's colour. Splicing, the wheel turns, the needle stitches and the
spools turn; a riskier strand makes the stitch catch now and then, and a bell rings at each quarter. At the end the
wheel coasts, hiccups once or twice for a risky strand, and the cassette pops up.

- **Stability** starts at 100. Each gene costs its stability cost times its band's factor. Conflicting pairs cost 15
  more, synergy pairs give 10 back, the catalyst adds its bonus. It stays between 0 and 100.
- **Mutation** odds on injection: none at 60 stability or more, then 1.5% per point below 60 (60% at 20, 90% at 0).
  Both numbers show before you commit.
- **Load** shows against the lightest target that takes it: "Load 3/3 (body)", "Load 5/6 (host)", "Load 8/8
  (Chimera)". Over 8 it will not splice.

| Conflicts (-15 each) | Synergies (+10 each) |
|---|---|
| Blaze Core + Gills | Spider Climb + Venom Sac |
| Blaze Core + Axolotl Regrowth | Ender Blink + Echolocation |
| Ender Blink + Golem Frame | Blaze Core + Strider Soles |
| Creeper Gland + Turtle Shell | Glow Cells + Cat Eyes |
| Cat Eyes + Echolocation | Golem Frame + Hoglin Tusks |

**Catalysts:** Nether Star +40, Echo Shard +20, Amethyst Shard +10, Torchflower Seeds +8, Pitcher Pod +8, Slime Ball
+5. A Cleric on staff adds 10 more. A pitcher pod is heirloom stock: rare mutations from that serum are twice as likely
("Catalyst: heirloom stock.").

**Bio-Gel:** a slime ball between two Plasma Vials makes two.

Refusals, among others: "No genes picked. Pick at least one with the arrows.", "Ender Blink is already in the
strand. Pick another gene.", "Out of Bio-Gel. Load some in the second slot.", "The last Serum Cassette is still in.
Take it out first.", "Splicing in progress. Wait for the cassette." Taking the gel or bottle out mid-run pauses it.

The cassette's tooltip lists each gene and its strength, then its stability, load and mutation odds ("Stability 85,
load 4, mutation 0%").

## Injecting

![An Injection Rig swinging its syringe arm out and back](../../images/injection_rig.gif)

*The rig's arm swinging out: press **Inject** standing at the rig with your body on.*

**Your own body: the Injection Rig.** Six Surgical Steel Ingots around a Syringe, a Servo below. Two blocks tall.
Holds 20,000 FE (up to 1,000 FE a tick). Put the cassette in, stand at the rig with your body on (**body** or
**linked**), press **Inject**. The arm swings the syringe out to you and the shot lands a second and a half later; move
more than a block in that time and it is called off: "Hold still: the shot was called off. Nothing was used." Each
injection costs 5,000 FE and 1 damage, and returns the glass bottle. Serums cannot be injected by hand into yourself:
"No self-injection by hand. Use the Injection Rig."
Refusals: "The rig injects bodies. Put your head back on, or link.", "Too heavy for this body. Splice a lighter
serum." (load over 3), "No room for another serum. A Gene Wash clears the body." (two already in), "The rig is giving
a shot. Wait for it." Refused at the jab, the rig withdraws the needle, its lamp goes red and nothing is taken.

**A host.** **Use** the cassette on a host, with your body on. One serum, load up to 6. A host's passive genes work in
it while it lives. Its active genes fire as a mecha's do: while **hosted**, hold **Sneak** with **Ability** or
**Secondary**, or press the key alone when the host has no ability of its own on it. The gene lines at the top left
list them on the keys they answer.

**A mecha.** **Use** the cassette on your own mecha. The **Chimera** has three Gene Ports, the **Executive** four, and
a **Bio-Integration Port** module adds one to any frame. Load up to 8 per serum, never rejected. Without ports: "This
mecha has no Gene Port. Fit a Bio-Integration Port at the Gantry." Not yours: "That mecha belongs to someone else". The genes stay with the
frame when it is taken apart at the Assembly Gantry. A mecha carrying five or more genes earns **Chimera**.

Anything else (a plain creature, another player, a Headless Body): "Serums go in hosts. Use the Injection Rig, or make
one: Surgical Saw."

**What can happen.** In a body or a host, a serum holding a gene whose blood does not match is rejected 30% of the
time: "REJECTED: the blood types fought", with nausea and poison, and the serum is lost. **Hero's Blood**, in the serum
or already in the body, stops rejection altogether. Then the mutation roll: "Serum accepted... with a mutation".
Mostly a nuisance; sometimes nothing takes at all ("DUD: the serum curdled. Nothing took.") and the serum is used up;
now and then something good. Otherwise: "Serum accepted". A serum holding a synergy pair earns **Synergy!**; a first
mutation **Mutually Assured**.

**Stacking.** The same gene in a second serum adds half again, a third a quarter, a fourth nothing.

**Firing active genes.** Your first active gene answers **Ability**, the second **Secondary**. The keys show at the
top left of the screen (for your body and a mecha). In **body** or **linked** form they always fire. As **pilot**,
they fire if the mecha has no utility modules; otherwise hold **Sneak** with the key. **Hosted**, the same with the
host's own abilities. A key that can't fire says why: "No active gene in this body. The Injection Rig can give it
one.", "Only one active gene here: Ender Blink, on (your **Ability** key).", "Ender Blink is still recovering. Give it
a moment.", "Guardian Eye needs something in reach to aim at."

### Departments

![A Gene Splicer's screen: the first row's department chip pressed again and again, the pointer resting on it; the title strip names each department with the start of its line ("Field Office: Out of the office...", "Logistics: Things go where...", "Legal: Fangs, contracts...", "Sales: Hrm.", "Marine Division: Our offshore..."), the chip's letters and colour change, the row picks that department's first gene (Bamboo Diet, Ender Blink, Golem Frame, Phantom Membrane, Spider Climb, Wither Ward, Phase, Hero's Blood, Dolphin Grace, Creeper Gland, Sonic Boom), and a note under the chip says "Press for the next department; the other button goes back."](../../images/splicer_departments.gif)

*A row's department chip pressed through the departments: the title strip names each one.*

Ninety-four genes need sorting, so each Splicer row starts with a **department chip**: press it for the next
department that has a gene you can use (the other mouse button goes back), then **<** and **>** for that department's
genes. The title strip names the department while you point at its chip ("Legal: Fangs, contracts, axes.").
Point at a gene's name for its card: full name, department, load and stability, where it fits and, for the forty new
genes, what it does and what it costs. Point at **Stab** for the strand's named pairs and what the Splicer says about
each. A serum cassette shows each new gene's cost in grey ("Cost: you moo when hurt."). The first time you open a
Splicer, DOLORES writes: "The gene list is now sorted by department. HR sorted it. HR would like that noted."

## Gene Wash

**Gene Wash:** a milk bucket over two Plasma Vials with a glass bottle between them; makes two. Drink it with your
body on and every serum and mutation is gone: "Your genes are back to factory settings". A jar cannot drink: "A jar
has nothing to wash. Drink it with your body on." Hosts and mecha cannot be washed.

## Every creature carries a gene

![A Syringe jabbed into a cow: the toast "Advancement Made! An Apology to the Cow" and DOLORES's memo "Following a review, the cow has been found to carry genes after all. HR apologises to the cow."; the sample spins in a Centrifuge beside the cow; a DNA Sequencer reads its fraction ("Ruminant Gut 0%", "Reading...") and the next cow fraction shows "Ruminant Gut 8%"](../../images/cow_gene.gif)

*A cow sampled, spun and read: DOLORES apologises to the cow, and Ruminant Gut is in the library.*

Every natural vanilla creature now carries at least one gene: forty new ones, eighty-nine in all. "Following a review,
the cow has been found to carry genes after all. HR apologises to the cow." (the hidden advancement **An Apology to
the Cow**). Old samples and fractions sequence into the new genes: a cow sample kept in a chest since an earlier
release reads into Ruminant Gut. A Nitwit's sample "Carries no readable genes. HR has checked twice."; every other
villager still carries Hero's Blood. The zombie horse still carries none; the giant and the illusioner each gave up a
gene in 0.8.2, from fossils (below), which makes ninety-one, the happy ghast's Cloud Nine (0.8.3, below) makes
ninety-two, and the copper golem's Filing Instinct and Patina (0.8.4, below) ninety-four.

The new genes keep the old rules: stability 5 per load, load 1 to 3 fits a body, load 4 (Phase, Fang Line, Bulldoze,
Weeping Glands, Levitation Bolt) only a host or a Gene Port, and numbers work at 70% in bodies and hosts. Food, bows,
trades and armour genes work for players only. Six are actives: Snow Pounce, Tongue and Spit Gland fit a body, Phase,
Fang Line and Levitation Bolt only a host or a mecha. A body that carries a third active cannot fire it; the HUD lists
it as "No key". Phase stops at claims, bedrock and the world's edge ("That wall is protected. Phase somewhere else."),
Bulldoze and Snow Trail never change protected ground, and the Tongue never takes a colleague ("Tongues are for items
and small creatures. Not colleagues."). A mecha's Chimera Graft takes no gene of load 4 or more. Your own gene quirks
(the moo, the oink, the croak, the sneeze, the sob) play for everyone; the client option `geneQuirks` mutes other
people's. Fleece stacks with nothing but its own silence: while fleeced, your steps, landings and eating make no
vibration, so sculk sensors stay dark and a listening Warden 8 blocks away does not hear you (sniffing still finds you
up close). Arctic Coat and Tadpole Tail each add 30% swim speed, and they stack with Dolphin Grace.

<details><summary>The 40 genes of 0.6.2</summary>

| Gene | What it does | Limits |
| --- | --- | --- |
| **Ruminant Gut**<br>**Carried by** cow<br>**Kind** passive | Food fills a quarter more. Sneak and use grass, empty-handed, to graze. Wheat is lunch. A host on grass holds off rot.<br>**Cost** you moo when hurt. | **Load** 1<br>**Takes it** B H M |
| **Stew Glands**<br>**Carried by** mooshroom<br>**Kind** passive | Small flowers are food, with their stew effect, most for three times as long. Sneak and use a bowl: stew, every 5 min.<br>**Cost** stews fill half, and a wither rose withers you. | **Load** 2<br>**Takes it** B H M |
| **Swine Appetite**<br>**Carried by** pig<br>**Kind** passive | Rotten flesh, spider eyes, raw chicken, poisonous potatoes and pufferfish never make you sick. Rotten flesh fills 2 more.<br>**Cost** you oink at every bite. | **Load** 1<br>**Takes it** B H M |
| **Fleece**<br>**Carried by** sheep<br>**Kind** passive | You grow a fleece in 5 min. Fleeced, your steps, landings and meals make no vibrations, and powder snow cannot freeze you.<br>**Cost** fleeced, fire burns longer and 25% harder. | **Load** 2<br>**Takes it** B H M |
| **Mountain Hooves**<br>**Carried by** goat<br>**Kind** passive | You walk up full blocks (not while sneaking), falls of up to 7 blocks do not hurt, and you walk on powder snow.<br>**Cost** hooves take no boots. | **Load** 2<br>**Takes it** B H M |
| **Phase**<br>**Carried by** vex (Ecto Trap)<br>**Kind** active | Active: dash 5 blocks along your look, through up to 2 blocks of wall, into open space. 6 s cooldown. Claims hold.<br>**Cost** each phase takes 2 health from a host, 3% from a mecha. | **Load** 4<br>**Takes it** H M |
| **Bamboo Diet**<br>**Carried by** panda<br>**Kind** passive | Bamboo and sugar cane are food, eaten at once. Cake slices fill double.<br>**Cost** you sit down to eat. | **Load** 1<br>**Takes it** B H M |
| **Snow Pounce**<br>**Carried by** fox<br>**Kind** active | Active: leap to the block you look at within 8. Creatures where you land take 3, are knocked back and slowed. 4 s cooldown.<br>**Cost** by day under open sky, the cooldown is 8 s. | **Load** 3<br>**Takes it** B H M |
| **Pollinator**<br>**Carried by** bee<br>**Kind** passive | Crops and saplings you pass get a growth tick, each once a minute at most. Bees never anger at you. Honey fills 4 more.<br>**Cost** 20% slower in the rain. | **Load** 2<br>**Takes it** B H M |
| **Arctic Coat**<br>**Carried by** polar bear<br>**Kind** passive | You never freeze. Slowness on you lasts half as long. You swim 30% faster.<br>**Cost** heat and the Nether slow you and make you hungry. | **Load** 2<br>**Takes it** B H M |
| **Roll Up**<br>**Carried by** armadillo<br>**Kind** passive | Sneak still for a second and you curl up low: 60% less damage and no knockback. You shed a scute every 20 minutes.<br>**Cost** curled, you cannot move, hit or use anything. | **Load** 3<br>**Takes it** B H M |
| **Keen Nose**<br>**Carried by** sniffer<br>**Kind** passive | Creatures whose gene you have not finished reading leave a scent only you see. Suspicious sand puffs. Sneak on grass for seeds.<br>**Cost** you sneeze near flowers. | **Load** 1<br>**Takes it** B H M |
| **Mimicry**<br>**Carried by** parrot<br>**Kind** passive | Every 8 s, you imitate a hostile within 32 blocks that you cannot see. Out loud. A creeper's hiss, from behind the wall.<br>**Cost** cookies poison you. | **Load** 1<br>**Takes it** B H M |
| **Tongue**<br>**Carried by** frog<br>**Kind** active | Active: lick what you look at within 8. Items and creatures up to chicken size come to you; a small slime is eaten. 2 s cooldown.<br>**Cost** you croak when you jump. | **Load** 3<br>**Takes it** B H M |
| **Tadpole Tail**<br>**Carried by** tadpole<br>**Kind** passive | You swim 30% faster.<br>**Cost** none. It is a tadpole. | **Load** 1<br>**Takes it** B H M |
| **Puffer**<br>**Carried by** pufferfish<br>**Kind** passive | A hostile within 2, or a melee hit, puffs you up for 3 s: 30% bigger, and what touches you is poisoned. Pufferfish is safe to eat.<br>**Cost** puffed, you are 30% slower and cannot sprint. | **Load** 2<br>**Takes it** B H M |
| **Spit Gland**<br>**Carried by** llama, trader llama<br>**Kind** active | Active: spit at what you look at within 12: 1 damage, and a creature loses interest in you for 4 s, once in 12 s. 2 s cooldown.<br>**Cost** stand in front of you for 5 s and get spat at. | **Load** 2<br>**Takes it** B H M |
| **Dusk Draught**<br>**Carried by** wandering trader<br>**Kind** passive | At dusk you turn invisible for 60 s. At night, the first hostile to target you in 2 min makes you vanish for 8 s.<br>**Cost** at dawn you drink any milk you carry: every effect goes. | **Load** 2<br>**Takes it** B H M |
| **Undeath**<br>**Carried by** zombie<br>**Kind** passive | Harming heals you and Healing harms. Poison and Regeneration do nothing. Zombies, husks and drowned ignore you till you hit one.<br>**Cost** bare-headed, daylight burns you. Smite hurts. | **Load** 3<br>**Takes it** B H M |
| **Sun-Baked**<br>**Carried by** husk<br>**Kind** passive | Daylight never burns you, Undeath or no Undeath. Your melee hits leave players hungry and creatures weakened.<br>**Cost** 30 s in water slows you for a minute. | **Load** 2<br>**Takes it** B H M |
| **Rehabilitated**<br>**Carried by** zombie villager<br>**Kind** passive | Villagers give you the cured-zombie discount, as if you had cured them yourself.<br>**Cost** golden apples sicken you. Hit a villager: suspended a day. | **Load** 2<br>**Takes it** B H M |
| **Gilded Rot**<br>**Carried by** zombified piglin<br>**Kind** passive | Golden swords and axes do 3 more to the undead and lose no durability on them. A zombified piglin you hit fights you alone.<br>**Cost** gold armour wears out twice as fast. | **Load** 2<br>**Takes it** B H M |
| **Rampage**<br>**Carried by** zoglin<br>**Kind** passive | Each melee hit within 3 s of the last does 1 more, up to 3 more. Three quiet seconds end the streak.<br>**Cost** on a streak you take 15% more damage and cannot sneak. | **Load** 3<br>**Takes it** B H M |
| **Bowstring Arms**<br>**Carried by** skeleton (Marrow Drill)<br>**Kind** passive | A bow draws fully in 0.7 s instead of 1, and your arrows do 1 more.<br>**Cost** wild wolves hunt you. | **Load** 2<br>**Takes it** B H M |
| **Rime Arrows**<br>**Carried by** stray (Marrow Drill)<br>**Kind** passive | Your arrows, from a bow or a crossbow, slow what they hit for 5 s.<br>**Cost** fire burns you 20% harder. | **Load** 2<br>**Takes it** B H M |
| **Spore Arrows**<br>**Carried by** bogged (Marrow Drill)<br>**Kind** passive | Your arrows, from a bow or a crossbow, poison what they hit for 4 s.<br>**Cost** poison on you lasts 50% longer. | **Load** 2<br>**Takes it** B H M |
| **Undertow Stride**<br>**Carried by** skeleton horse (Marrow Drill)<br>**Kind** passive | You walk the seabed at land speed, jump off it and do not float.<br>**Cost** you sink, and swim up half as fast. | **Load** 2<br>**Takes it** B H M |
| **Snow Trail**<br>**Carried by** snow golem (Ecto Trap)<br>**Kind** passive | You leave snow where you walk, wherever a snow golem would. Your snowballs do 2 and slow for 2 s.<br>**Cost** you melt in hot places, the Nether and the rain. | **Load** 2<br>**Takes it** B H M |
| **Gold Standard**<br>**Carried by** piglin<br>**Kind** passive | Piglins treat you as if you wore gold. Golden carrots and golden apples give half as much again.<br>**Cost** gold in sight on the ground slows you 10%. | **Load** 2<br>**Takes it** B H M |
| **Brute Strength**<br>**Carried by** piglin brute<br>**Kind** passive | Axes do 3 more, and Weakness does nothing to you.<br>**Cost** piglins attack you, gold or no gold, and never barter. | **Load** 3<br>**Takes it** B H M |
| **Breaking and Entering**<br>**Carried by** vindicator<br>**Kind** passive | With an axe, wooden doors, trapdoors and fence gates break in one hit and drop. Axes do 1 more. Claims hold.<br>**Cost** villagers will not trade while you hold an axe. | **Load** 2<br>**Takes it** B H M |
| **Steady Aim**<br>**Carried by** pillager<br>**Kind** passive | Crossbows load 40% faster. Bolts fly 25% faster, and so hit about a quarter harder.<br>**Cost** bows draw 20% slower. | **Load** 2<br>**Takes it** B H M |
| **Fang Line**<br>**Carried by** evoker<br>**Kind** active | Active: a line of eight evoker fangs toward your aim within 12, 6 to each creature caught. Look down for a ring. 4 s cooldown.<br>**Cost** blue sheep nearby turn red. Mecha: 15% of its heat limit. | **Load** 4<br>**Takes it** H M |
| **Potion Tolerance**<br>**Carried by** witch<br>**Kind** passive | Potions you drink last 50% longer. Harmful potions splashed on you last half as long.<br>**Cost** milk does nothing for you. | **Load** 3<br>**Takes it** B H M |
| **Bulldoze**<br>**Carried by** ravager<br>**Kind** passive | Leaves, crops, saplings, bamboo, vines, flowers, sugar cane and cobwebs break as you walk into them. Claims hold.<br>**Cost** you trample everything, your own farm included. | **Load** 4<br>**Takes it** H M |
| **Weeping Glands**<br>**Carried by** ghast<br>**Kind** passive | A Ghast Tear every 20 minutes: at a host's feet, or into a mecha's Cargo Hold.<br>**Cost** it sobs every few minutes, and fogs a mecha's glass. | **Load** 4<br>**Takes it** H M |
| **Pearl Digestion**<br>**Carried by** endermite<br>**Kind** passive | An ender pearl you throw flies half as far again, does you no harm, and its cooldown is halved.<br>**Cost** endermen attack you on sight. | **Load** 2<br>**Takes it** B H M |
| **Levitation Bolt**<br>**Carried by** shulker<br>**Kind** active | Active: a homing shulker bullet at what you aim at within 24: 4 damage and 3 s of Levitation. 3 s cooldown.<br>**Cost** a mecha takes 10% of its heat limit a shot. | **Load** 4<br>**Takes it** H M |
| **Stone Lungs**<br>**Carried by** silverfish<br>**Kind** passive | You never suffocate inside blocks. Stone, deepslate and cobblestone mine 20% faster.<br>**Cost** one stone block in a hundred lets out a silverfish. | **Load** 2<br>**Takes it** B H M |
| **Fetch**<br>**Carried by** allay (Ecto Trap)<br>**Kind** passive | Dropped items like the one in your off hand drift to you from 12 blocks, or to a note block played in the last 30 s.<br>**Cost** near a playing jukebox, you dance instead of attacking. | **Load** 2<br>**Takes it** B H M |

B = body, H = host, M = mecha.

</details>

<details><summary>The 2 genes from fossils (0.8.2)</summary>

Both come only from a fossil fraction (see [Centrifuge](#centrifuge)), weigh 4, and so fit only a host or a Gene Port.

| Gene | What it does | Limits |
| --- | --- | --- |
| **Big Boned**<br>**Carried by** giant<br>**Kind** passive | +4 health and 30% more knockback resistance. The giant's, filed from a fossil.<br>**Cost** 10% slower. Doors are a problem: you duck. | **Load** 4<br>**Takes it** H M |
| **Mirror Image**<br>**Carried by** illusioner<br>**Kind** active | Active: two images of you stand beside you for 5 s, and hostiles go for them. One touched is gone. 12 s cooldown.<br>**Cost** when they go, you see double for a second. | **Load** 4<br>**Takes it** H M |

The images are your body's size and pose; hostiles within 24 that were after you turn on them. Reading a giant's
fraction brings a memo: "Big Boned. Found in a desert well. HR does not know how it fitted."

</details>

<details><summary>The gene from the happy ghast (0.8.3)</summary>

With Vanilla Backport: sample a happy ghast, or spin a dried ghast in the Centrifuge. A Syringe on a ghastling draws
half a sample: "Small, and mostly air. Half a sample."

| Gene | What it does | Limits |
| --- | --- | --- |
| **Cloud Nine**<br>**Carried by** happy ghast<br>**Kind** passive | In rain, snow or the cloud band, 1 health every 2 s in a mecha, every 3 s in a body or host. The happy ghast's.<br>**Cost** you hum when it rains. It is the company jingle. You do not know the words. There are no words. | **Load** 3<br>**Takes it** B H M |

Rain or snow counts where it falls on you under open sky; the cloud band is about y 192 to 196. You steam as it heals,
and a mecha's column of steam shows from far off. The hum comes every 20 seconds in its weather, each carrier on its
own note ("Someone hums the jingle"); the client option `geneQuirks` mutes other people's.

</details>

<details><summary>The genes from the copper golem (0.8.4)</summary>

With Vanilla Backport: sample a copper golem with the Oil Tap.

| Gene | What it does | Limits |
| --- | --- | --- |
| **Filing Instinct**<br>**Carried by** copper golem<br>**Kind** passive | A pickup tops up a stack you carry; a new kind goes in a pocket, not the hotbar, while one is free. Body or host; in a mecha it does nothing.<br>**Cost** you tink when you file. Everyone hears it. Nobody says anything. | **Load** 1<br>**Takes it** B H |
| **Patina**<br>**Carried by** copper golem<br>**Kind** passive | Each day unhurt, +1 armour*, up to +4; any damage starts it again. Lightning heals you 4 instead of hurting ("Logged as routine maintenance.").<br>**Cost** you turn green. A shade a day. HR calls it seniority. | **Load** 2<br>**Takes it** B H M |

DOLORES on the first Filing Instinct serum: "Filing Instinct is now in your blood. Your pockets will be tidier. Your
mind will not." The tink is a new sound ("Colleague tinks"); the client option `geneQuirks` mutes other people's.
Patina counts its days ("Days without an accident: 3. A shade greener.") and loses them all at once ("Accident logged.
Days without an accident: 0.").

</details>

<details><summary>Named pairs</summary>

A pair in one strand is named: a synergy adds 10 stability, a conflict takes 15. Most of the new pairs only fit a host
or a Gene Port. Three synergies do something extra: **Heritage Metal** (Patina and Golem Frame: one more point of
armour), **Spitting Cobra** (Spit Gland and Venom Sac: the spit poisons for
3 s) and **Herbalist** (Potion Tolerance and Stew Glands: suspicious stew counts as a potion).

| Pair | Genes | Kind | The Splicer says |
|---|---|---|---|
| **The Full Spider** | Spider Climb + Venom Sac | +10 | Climbs the wall, then bites. |
| **Blind Jump** | Ender Blink + Echolocation | +10 | Hears where it is going before it goes. |
| **Lava Commute** | Blaze Core + Strider Soles | +10 | Walks to work through the lava. |
| **Night Light** | Glow Cells + Cat Eyes | +10 | Glows and sees. The night crew's favourite. |
| **Battering Ram** | Golem Frame + Hoglin Tusks | +10 | Iron behind, tusks in front. |
| **Winter Range** | Fleece + Arctic Coat | +10 | Two coats. HR has stopped asking about the heating. |
| **Abominable** | Snow Trail + Arctic Coat | +10 | Leaves tracks. Feels no cold. Never in the photographs. |
| **Mummy** | Undeath + Sun-Baked | +10 | The zombie that doesn't burn. |
| **Caravan** | Spit Gland + Dusk Draught | +10 | Spits, vanishes, keeps walking. |
| **Spitting Cobra** | Spit Gland + Venom Sac | +10 | And the spit poisons, 3 s. |
| **Early Warning** | Mimicry + Echolocation | +10 | Hears it coming, and says so. |
| **Field Biologist** | Keen Nose + Echolocation | +10 | Finds the specimen in the dark. |
| **Garden Centre** | Pollinator + Stew Glands | +10 | Grows the flowers. Eats the flowers. |
| **Herbalist** | Potion Tolerance + Stew Glands | +10 | Suspicious stew counts as a potion. |
| **Hard Shell** | Roll Up + Turtle Shell | +10 | Two shells. Nothing gets in. Nothing gets done. |
| **Cold Shoulder** | Bowstring Arms + Rime Arrows | +10 | A fast arrow and a cold reception. |
| **Hog Wild** | Rampage + Hoglin Tusks | +10 | Hits harder the longer it goes. So does the bill. |
| **Old Money** | Gold Standard + Gilded Rot | +10 | Gold on both sides of the family. |
| **Community Service** | Rehabilitated + Hero's Blood | +10 | Paid its debt to the village. The village pays it back. |
| **Wall Walker** | Phase + Stone Lungs | +10 | Goes through walls, and breathes in them. |
| **Air Mail** | Levitation Bolt + Breeze Updraft | +10 | Posted upward. No return address. |
| **Demolition** | Bulldoze + Golem Frame | +10 | Facilities approves. Facilities is worried. |
| **Raid Leader** | Fang Line + Breaking and Entering | +10 | Doors first, then the fangs. |
| **Night Prowler** | Snow Pounce + Cat Eyes | +10 | Sees it in the dark. Lands on it. |
| **Seabed Survey** | Undertow Stride + Gills | +10 | Walks the seabed. Breathes down there. |
| **Waterworks** | Weeping Glands + Guardian Eye | +10 | Turns on the waterworks, then the laser. |
| **Alpine** | Mountain Hooves + Rabbit Spring | +10 | Up the cliff, and down it again. |
| **Closure** | Cloud Nine + Weeping Glands | +10 | Tears and rain. HR calls it closure. |
| **Heritage Metal** | Patina + Golem Frame | +10 | And +1 armour. Two generations of company metal. |
| **Steam** | Blaze Core + Gills | -15 | Fire and water. Pick one. |
| **Dry Heat** | Blaze Core + Axolotl Regrowth | -15 | The axolotl dries out next to the furnace. |
| **Excess Baggage** | Ender Blink + Golem Frame | -15 | Iron does not teleport well. |
| **Pressure Cooker** | Creeper Gland + Turtle Shell | -15 | A shell is a bad place to explode. |
| **Second Opinion** | Cat Eyes + Echolocation | -15 | The cat sees it, the bat hears it. They argue. |
| **Food Chain** | Snow Pounce + Rabbit Spring | -15 | The rabbit gene will not share a strand with the fox gene. |
| **Phobia** | Roll Up + Spider Climb | -15 | Armadillos are afraid of spiders. |
| **Workplace Bullying** | Pearl Digestion + Ender Blink | -15 | The enderman gene picks on the endermite gene. |
| **Thermostat Dispute** | Arctic Coat + Blaze Core | -15 | One of these wants a coat, the other a furnace. |
| **Meltdown** | Snow Trail + Blaze Core | -15 | You cannot be a snowman and a furnace. |
| **Medical History** | Undeath + Axolotl Regrowth | -15 | Healing is complicated for the dead. |
| **Bad Blood** | Breaking and Entering + Hero's Blood | -15 | The villager and the vindicator cannot share a strand. |
| **Relapse** | Rehabilitated + Breaking and Entering | -15 | Recovery means no more doors. |
| **Class Struggle** | Brute Strength + Gold Standard | -15 | The brute despises the gold-grubber. |
| **Quiver Policy** | Spore Arrows + Rime Arrows | -15 | One quiver, one coating. |
| **Job Description** | Tongue + Spit Gland | -15 | One mouth, one job. |
| **Land Dispute** | Bulldoze + Pollinator | -15 | One grows them, one flattens them. |
| **Health and Safety** | Phase + Golem Frame | -15 | Mass and phasing do not mix. |
| **Fire and Rain** | Cloud Nine + Blaze Core | -15 | Rain and fire do not share a desk. |

</details>

## All genes

Numbers are at Complete, one copy, in a mecha. Bodies and hosts get 70% of the marked (*) numbers. B = body,
H = host, M = mecha. "Foreign blood" means a player body may reject it (30%) unless it has Hero's Blood.

<details><summary>The 38 genes before 0.6.2</summary>

| Gene | What it does | Limits |
| --- | --- | --- |
| **Spider Climb**<br>**Carried by** spider, cave spider<br>**Kind** passive | climb walls; no fall damage while climbing | **Load** 2<br>**Takes it** B H M |
| **Ender Blink**<br>**Carried by** enderman<br>**Kind** active | teleport to the block you look at, up to 24 blocks; 3 s cooldown | **Load** 4<br>**Takes it** H M |
| **Rabbit Spring**<br>**Carried by** rabbit<br>**Kind** passive | jump strength +0.15* | **Load** 1<br>**Takes it** B H M |
| **Strider Soles**<br>**Carried by** strider<br>**Kind** passive | float up out of lava (no fire protection); foreign blood | **Load** 3<br>**Takes it** B H M |
| **Phantom Membrane**<br>**Carried by** phantom, bat<br>**Kind** passive | falling fast, hold **Sneak** to glide forward; no fall damage | **Load** 3<br>**Takes it** B H M |
| **Dolphin Grace**<br>**Carried by** dolphin<br>**Kind** passive | swim speed +100%* | **Load** 2<br>**Takes it** B H M |
| **Equine Gait**<br>**Carried by** horse, camel, donkey, mule<br>**Kind** passive | speed +15%* | **Load** 2<br>**Takes it** B H M |
| **Breeze Updraft**<br>**Carried by** breeze (Ecto Trap)<br>**Kind** active | fire a wind charge, 1.5 s cooldown; also no fall damage; foreign blood | **Load** 3<br>**Takes it** B H M |
| **Gills**<br>**Carried by** squid, cod, salmon, drowned, tropical fish<br>**Kind** passive | never run out of air underwater | **Load** 2<br>**Takes it** B H M |
| **Golem Frame**<br>**Carried by** iron golem (Oil Tap)<br>**Kind** passive | armour +4*, knockback resistance +50%*; foreign blood | **Load** 3<br>**Takes it** B H M |
| **Turtle Shell**<br>**Carried by** turtle<br>**Kind** passive | projectile damage -30% | **Load** 2<br>**Takes it** B H M |
| **Blaze Core**<br>**Carried by** blaze, magma cube<br>**Kind** passive | never burns, immune to fire; foreign blood | **Load** 3<br>**Takes it** B H M |
| **Slime Body**<br>**Carried by** slime<br>**Kind** passive | no fall damage; knocks back whoever hits you | **Load** 2<br>**Takes it** B H M |
| **Wither Ward**<br>**Carried by** wither skeleton (Marrow Drill)<br>**Kind** passive | immune to Wither; your hits wither for 3 s; foreign blood | **Load** 3<br>**Takes it** B H M |
| **Cat Eyes**<br>**Carried by** cat, ocelot<br>**Kind** passive | night vision (players) | **Load** 1<br>**Takes it** B H M |
| **Glow Cells**<br>**Carried by** glow squid<br>**Kind** passive | you give off light (level 10) | **Load** 1<br>**Takes it** B H M |
| **Echolocation**<br>**Carried by** bat<br>**Kind** passive | every 4 s, everything within 16 blocks glows for 3 s | **Load** 1<br>**Takes it** B H M |
| **Venom Sac**<br>**Carried by** cave spider<br>**Kind** passive | your hits poison for 4 s | **Load** 2<br>**Takes it** B H M |
| **Pack Instinct**<br>**Carried by** wolf<br>**Kind** passive | +1 damage per player or tame pet within 8 blocks, up to +3 | **Load** 2<br>**Takes it** B H M |
| **Hoglin Tusks**<br>**Carried by** hoglin<br>**Kind** passive | your hits toss the target up; foreign blood | **Load** 2<br>**Takes it** B H M |
| **Guardian Eye**<br>**Carried by** guardian, elder guardian<br>**Kind** active | laser at what you aim at within 16 blocks, 8* damage; 3 s cooldown | **Load** 4<br>**Takes it** H M |
| **Creeper Gland**<br>**Carried by** creeper<br>**Kind** passive | you explode when you die (no block damage) | **Load** 3<br>**Takes it** B H M |
| **Axolotl Regrowth**<br>**Carried by** axolotl<br>**Kind** passive | in water or rain, heal half a heart every 2 s | **Load** 2<br>**Takes it** B H M |
| **Feather Bones**<br>**Carried by** chicken<br>**Kind** passive | fall slowly, no fall damage | **Load** 1<br>**Takes it** B H M |
| **Hero's Blood**<br>**Carried by** villager<br>**Kind** passive | Hero of the Village (players); stops blood rejection; costs no stability | **Load** 1<br>**Takes it** B H M |
| **Draconic Wings**<br>**Carried by** Ender Dragon<br>**Kind** passive | a mecha carrying it can fly | **Load** 6<br>**Takes it** H M |
| **Sonic Boom**<br>**Carried by** warden (Leviathan Needle)<br>**Kind** active | sonic boom at what you aim at within 15 blocks, 10 damage; 15 s cooldown | **Load** 6<br>**Takes it** H M |
| **Decay Aura**<br>**Carried by** wither (Marrow Drill)<br>**Kind** active | fire a wither skull (2 s cooldown); hostiles within 6 blocks wither | **Load** 6<br>**Takes it** H M |
| **Moa Wings**<br>**Carried by** moa (Aether)<br>**Kind** passive | glide down slowly unless you **Sneak** | **Load** 3<br>**Takes it** B H M |
| **Saci Whirl**<br>**Carried by** saci (Brazil Legends)<br>**Kind** active | whirl 8 blocks along your look; 4 s cooldown | **Load** 3<br>**Takes it** B H M |
| **Mule Fire**<br>**Carried by** headless mule (Brazil Legends)<br>**Kind** passive | immune to fire; leave a fire trail that lights what follows you; foreign blood | **Load** 3<br>**Takes it** B H M |
| **Frost Breath**<br>**Carried by** frostmaw (Mowzie's Mobs), iceologer (Friends & Foes)<br>**Kind** active | freezing cone 9 blocks: 4* damage, slowness; 5 s cooldown | **Load** 4<br>**Takes it** H M |
| **Mutant Might**<br>**Carried by** mutant zombie, mutant skeleton (Mutant Monsters)<br>**Kind** passive | attack damage +3*, more knockback; foreign blood | **Load** 3<br>**Takes it** B H M |
| **Pachyderm Hide**<br>**Carried by** elephant, rhino, hippo (Naturalist)<br>**Kind** passive | armour +3*, knockback resistance +30%* | **Load** 2<br>**Takes it** B H M |
| **Photosynthesis**<br>**Carried by** sunflower, marigold (Plants & Zombies)<br>**Kind** passive | in sunlight, a little food (players) or healing | **Load** 1<br>**Takes it** B H M |
| **Regrowth**<br>**Carried by** hydra (Twilight Forest)<br>**Kind** passive | once every 10 minutes, a killing blow leaves you at 30% health | **Load** 5<br>**Takes it** H M |
| **Blazing Soul**<br>**Carried by** Ignis (Cataclysm)<br>**Kind** passive | landing from 3+ blocks: no fall damage, a ring of fire around you (4* damage) | **Load** 6<br>**Takes it** H M |
| **Atomic Breath**<br>**Carried by** Godzilla (OreSpawn)<br>**Kind** active | fire beam 24 blocks: 12* damage, sets it alight; heats a mecha hard; 15 s cooldown | **Load** 6<br>**Takes it** H M |

Genes from other mods appear only when that mod is installed.

</details>

<details><summary>All 11 mutations</summary>

| Mutation | Effect |
|---|---|
| **Hiccups** | every 20-40 s on the ground, a small hop and a burp |
| **Clucking** | you cluck every 15 s |
| **Bioluminescence** | you give off light, like Glow Cells |
| **Brittle Bones** | fall damage x1.5 |
| **Photophobia** | 15% slower in open daylight |
| **Glass Jaw** | all damage taken +10% |
| **Gigantism** | 10% bigger |
| **Shrinkage** | 10% smaller |
| **Magnetic Personality** | iron ingots and nuggets within 4 blocks drift to you |
| **Hybrid Vigour** (rare) | max health +10% |
| **Chimeric Harmony** (rare) | Adds 10 stability when rolling for mutations on later injections into the same recipient. The original serum stays unchanged. |

A Gene Wash clears mutations along with everything else.

</details>

---

← [Build and pilot a mecha](mecha.md) · [Player handbook](README.md) · [Collect and display heads](heads.md) →
