# Head in a Jar

**English** · [Português (Brasil)](README.pt-BR.md)

*Head Office, Noggin & Sons' employee programme for the ambitious and the slightly unhinged.*

A Minecraft mod for **NeoForge 1.21.1**. Sit in the Separation Chair, sign Form 27-B, and lose your head on purpose. Your
head lives in a life-support jar; your headless body walks around on a wireless neuro-link while you see through a camera
on its neck. From there it gets stranger. Jars can ride the headless bodies of mobs, pilot mecha you build part by part,
splice genes from the creatures you sample, and put other people's heads to work.

Prospective employees may tour the premises first at the
[showcase site](https://coolfreeze23.github.io/head-in-a-jar/). Visitors keep their heads; HR keeps their names.

![The Separation Chair at work: the barrier comes down, the hood scans the patient, the claw carries the head into the jar on the tray](docs/images/operation.gif)

*The operation, seen by a colleague (shown at double speed). Sit down with **Use** and hold the Sign button on its screen.*

Fully playable in **English** and **Brazilian Portuguese** (every line of text, the handbook, the advancements and
DOLORES's voice). This page describes release **0.8.4**.

## Requirements

- Minecraft **1.21.1** with **NeoForge 21.1.200** or newer.
- **GeckoLib 4.9.3** or a newer 4.x for 1.21.1 (required; GeckoLib 5 is not accepted).
- Install it on both the client and the server.
- Optional: Curios, JEI, Jade, Patchouli, Entity Model Features, Vanilla Backport 1.2.2 (see [Other mods](#other-mods)).

## How to read this page

New here? Read [Your first week at Head Office](#your-first-week-at-head-office): it takes you from a fresh world to
your first mecha. Lost in a strange body? [What can I do right now?](#what-can-i-do-right-now) says what each form can
and cannot do. Everything else is reference. Keys are named by their action (**Ability**, **Swap**, **Use**...); the
default key for each is in [Controls](#controls).

## Contents

- [Your first week at Head Office](#your-first-week-at-head-office)
- [What can I do right now?](#what-can-i-do-right-now)
- [The Separation Chair](#the-separation-chair)
- [Living with your head off](#living-with-your-head-off)
- [Jars and telepresence gear](#jars-and-telepresence-gear)
- [Power and life-support blocks](#power-and-life-support-blocks)
- [Downsizing](#downsizing)
  - [The Downsizing Tank](#the-downsizing-tank)
  - [The Reduced Jar](#the-reduced-jar)
  - [Rehydration Therapy](#rehydration-therapy)
  - [Downsized heads on hosts](#downsized-heads-on-hosts)
  - [Downsized staff](#downsized-staff)
- [Jar modules](#jar-modules)
- [Hostile Takeover: mob bodies](#hostile-takeover-mob-bodies)
  - [Host fittings](#host-fittings)
  - [Lookout Necks and Shell Mounts](#lookout-necks-and-shell-mounts)
- [Utility Shells](#utility-shells)
- [Jarred heads](#jarred-heads)
- [Staff files, pay and lanyards](#staff-files-pay-and-lanyards)
- [Heads at work: the bell, lunch and desk jobs](#heads-at-work-the-bell-lunch-and-desk-jobs)
- [Mecha Division](#mecha-division)
- [Genetics Department](#genetics-department)
- [Board of Directors: heads at work](#board-of-directors-heads-at-work)
- [The workforce](#the-workforce)
- [Secondment](#secondment)
- [Careers: grades, the Board, grievances and strikes](#careers-grades-the-board-grievances-and-strikes)
- [Controls](#controls)
- [Commands](#commands)
- [Configuration](#configuration)
- [Advancements](#advancements)
- [The Employee Handbook](#the-employee-handbook)
- [Other mods](#other-mods)
- [Sounds](#sounds)
- [Release notes](#release-notes)
- [Building from source](#building-from-source)
- [License](#license)

---

## Your first week at Head Office

A walkthrough from a fresh world to your first jarred week. Every new employee is handed the **Employee Handbook**
on their first day: it goes into a free slot of your hotbar, not into your hand. A lost copy is a book and a
**Surgical Steel Blend**, shapeless. The advancements tab **Head in a Jar** is open from your first moment, and each
step there says what to do next (see [Advancements](#advancements)); DOLORES pages you in chat the first time
something new happens (see [Memos from DOLORES](#memos-from-dolores)).

### Day 1: Surgical Steel and parts

Shopping list before you start: iron, coal, bone meal, copper, redstone, glass, **amethyst shards** (a geode),
**slime balls**, **kelp**, sugar, leather, string, white wool, a piston, a lever, shears, a repeater. Later tiers need
nether quartz, gold, lapis, diamonds, ender pearls, netherite scrap, obsidian and tinted glass.

1. **Surgical Steel Blend**: iron ingot, bone meal and coal, shapeless. Smelt it (10 seconds) or blast it (5 seconds)
   into a **Surgical Steel Ingot**. Nine ingots make a **Block of Surgical Steel**, and back.
2. The parts. In every recipe on this page, "ingot" on its own means a Surgical Steel Ingot, and "gap" an empty
   square.

| Part | Recipe |
|---|---|
| **Neuro-Copper Wire** (makes 4) | copper ingot, redstone, copper ingot in a row |
| **Lens** | glass, amethyst shard, glass in a row |
| **Servo** | a piston on top; ingot, wire, ingot below |
| **Synapse Chip** | quartz, wire, quartz; gold ingot, lapis, gold ingot below (needed from Day 7: nether quartz) |

### Day 2: power and saline

- **Galvanic Pile**: six copper ingots, two wires and one rotten flesh (copper ring, wire above and below the flesh).
  It stands two blocks tall, so leave the block above it free. **Use** meat on it to feed it: rotten flesh gives
  4,000 FE, a spider eye 6,000, any raw meat or fish 3,000. It burns at 20 FE a tick and shares its power evenly among
  every machine touching its lower half, taking turns over who goes first. **Use** it with an empty hand to see its
  stock. Hoppers can feed it.
- **Cranial Saline**: a water bottle, sugar, kelp and redstone, shapeless, make **two** bottles. You need **four** for
  the operation. A few spares are wise.

### Day 3: the kit

| Item | Recipe | What it is for |
|---|---|---|
| **Life Support Jar** | copper ingot on top; glass, slime ball, glass; ingot, redstone, ingot | Your new home. 3 module slots |
| **Relay Goggles Mk I** | leather, copper ingot, leather; lens, wire, lens | Worn by your head. 48 blocks of link |
| **Collar Cam** | a lens on top; wire, servo, wire; three ingots | Bolted to your neck. Your body sees through it |
| **Head Satchel** | string, leather, string; leather, gap, leather; three leather | Carry your own head with a perfect link |
| **Suture Kit** | string, slime ball, iron nugget, saline bottle, shapeless | Puts your head back on. Bring a spare |

### Day 4: the operation

1. Make the **Excision Head** (a Block of Surgical Steel on top; servo, lens, shears; a redstone block below) and the
   **Booth Console** (wire, glass pane, wire; ingot, repeater, ingot; wire below), then the **Separation Chair**
   (white wool, Excision Head, white wool; ingot, white wool, ingot; Booth Console, servo, lever).
2. Place the chair with your Galvanic Pile touching it. It needs **40,000 FE**: ten rotten flesh, about 100 seconds of
   burning.
3. Keep the room clear (left as the patient sits): the block to the left of the seat and the one above it (the jar tray), the block in front and
   the two above it, the front-left block one and two up, and the space above the chair.
4. **Use** the chair to sit down; its console opens. Load the jar, the goggles, the Collar Cam and four bottles of
   saline. Hold the **Sign** button for two seconds.
5. Watch. You can get up with **Sneak** before the five-second mark. After that, DOLORES finishes.

You stand up in your own headless body, seeing through the Collar Cam. Your head is in its jar on the chair's tray,
to your left. If an empty **Life Support Cradle** stood within 3 blocks of the chair, your head was piped there
instead, and DOLORES says so. The bar at the top of the screen is your **link quality**; the small arrow at its left
points to your head.

### Day 5: living with it

- **Pick your head up.** With the Head Satchel on you, **Use** your jar. An empty hand hugs it in front of you; hold
  anything and it goes on your back. A carried head always has a perfect link and drinks no saline.
- **Or dock it** in a Life Support Cradle, filled with saline and powered. A docked head is safe and kept topped up.
- **Swap** between body and head whenever you like. Back into the body needs a link above 20%.
- **Feed the head.** A set-down head slowly drinks saline: 1 mB every 12 seconds, about 3 hours 20 minutes for a full
  basic jar. From your body, **Use** Cranial Saline on it. In jar form, the **Jar menu** has a feed slot for Saline Bottles, Glass Patches and redstone (5,000 FE a
  dust, 45,000 a block). A **Charging Dock** charges a jar standing on it.
- **Your body can die without you.** It becomes a corpse that keeps your things, and you wake up in your jar.

### Day 6: when it goes wrong

Walk too far and the link breaks: you wake up in your head. To get back:

- **Drive** tips a bare jar on its side to roll, very slowly. With the **Wheels** module it drives at half speed.
- **Courier**, in the **Jar menu**: your body is delivered to your head in 30 seconds, for 20,000 FE of charge.
- **Suture Kit** at your body, as a jar, sews the head back on for good.
- **Let go**, in the **Jar menu**, is the last resort: a real death, and you respawn whole.

### Day 7: what's next

- **Borrow a body.** Make a **Surgical Saw**, wear a creature down to half its health or less and saw its head
  off. As a jar, **Use** the standing body to climb on. See [Hostile Takeover](#hostile-takeover-mob-bodies).
- **Build a mecha.** **Mecha Plating** (8 ingots around an iron block, makes 2), an **Assembly Gantry**, a **Hopper
  Frame** and **Hydraulic Legs**, 10 kFE, Assemble, and watch it build itself on the pad; climb in as a jar and hold
  **Drive** to pogo. A **Galvanic Stack** keeps it charged. See [Mecha Division](#mecha-division).
- **Start the lab.** Syringe, Centrifuge, DNA Sequencer, Gene Splicer, Injection Rig. See
  [Genetics Department](#genetics-department).
- **Put heads to work.** Saw a head off with an empty Life Support Jar in your other hand. See
  [Board of Directors](#board-of-directors-heads-at-work).

---

## What can I do right now?

Head Office recognises six forms of employee, plus one carrying arrangement. Find yours.

| | **Body** (head on) | **Linked** (headless body) | **Carrying your head** | **Jar** (and Compact Jar) | **Hosted** | **Pilot** | **Socket** |
|---|---|---|---|---|---|---|---|
| How you get here | You start here | The Separation Chair; **Swap** from a jar | Linked, with a **Head Satchel** on you: **Use** your set-down head | **Swap** from linked; your linked body dies; the link breaks | As a jar, **Use** a host body or a shell | As a jar, **Use** your own mecha's cockpit | As a jar, plug into a **Neural Socket** |
| How you leave | Separation Chair | **Swap** (to your head); **Suture Kit** | Set it down (**Sneak** + **Use** the satchel), dock it, or sew it on | **Swap** to your body; **Suture Kit**; **Let go** | **Sneak** (on a flier, within three blocks of the ground) | Hold **Sneak** and press **Jar menu** | **Sneak** and press **Jar menu** |
| Walk | Yes | Yes (stutters on a weak link) | Yes | No. Tip over and roll, or fit legs, springs, wheels or a propeller | The host walks | The mecha walks | No |
| Break and place blocks | Yes | Yes | Yes | Only with a **Manipulator Arm** (half speed, 200 FE a block) | No | Through the mecha's arms | No |
| Attack | Yes | Yes | Yes | Only with an Arm (200 FE a swing, half damage) | The host's abilities | The mecha's arms | No |
| Use items in the air | Yes | Yes | Yes | Only with an Arm | No | No | No |
| Pick up items | Yes | Yes | Yes | Only with an Arm or a **Magnet** (Telekinesis lifts items but does not pocket them) | Same as jar | Same as jar | Same as jar |
| Open blocks | All | All | All | The company's machines only (see below); vanilla blocks need an Arm | None | None | None |
| Portals | Yes | **No**, unless you carry your head or your goggles and collar are entangled | Yes | Yes | As a ridden mob | Yes, except the Colossus and Executive (too big) | No |
| **Swap** | "Your head is still on. The Separation Chair sees to that." | Wake up in your head | Become a jar where you stand | Back into your body | "Not from up here. Get down first." | Opens the Cargo Hold | "Swap works from a jar or a body. Get down first." |
| Dying | A normal death | Not a death: your body becomes a corpse, you wake up in your head | Your body becomes a corpse, you become a jar on the spot | A real death | A real death | A real death | A real death |

A jar never gets hungry and cannot drown. A linked body cannot wear a helmet: it goes into your pockets.

Without an Arm, a jar can still work every Noggin & Sons block with a menu or a status: the Body Printer, Saline Mixer,
Charging Dock, Life Support Cradle, Galvanic Pile, Leyden Jar, Tesla Node, Relay Masts, Signal Jammer, Safety Placard,
Separation Chair and the other departments' machines. It can read them, not pour things into them: whatever it holds is
not used on the block. It can also **Use** its own body, a host or shell to climb onto, a boat or a minecart, or a
harnessed happy ghast (front seat; with Vanilla Backport, see [Getting about as a jar](#getting-about-as-a-jar)).

A **real death** in jar form ends the arrangement. Your modules, goggles and Collar Cam drop where you were. The jar
itself is not returned. Your idle body falls down for good. You respawn with your head on. A real death also happens
if, while linked, your set-down head is destroyed or dries out.

---

## The Separation Chair

![The Separation Chair after an operation: the barrier up, the seat empty, and the patient's head in its jar on the tray to the left as the patient sits, its lid lamp green](docs/images/chair.png)

The **Separation Chair** takes your head off and leaves your body linked to it. It is staffed by DOLORES, who is
professional about it.

### What it needs

- **Parts**: one jar (any of the four), one pair of goggles (any tier), one **Collar Cam**, four bottles of
  **Cranial Saline**. Hoppers and pipes can load it. Empty slots show what goes in them. A patient whose head was
  downsized is cut into a Reduced Jar whatever jar was loaded, and the loaded jar is spent all the same (see
  [The Reduced Jar](#the-reduced-jar)).
- **Power**: 40,000 FE stored before it will start. It holds 50,000 and takes up to 2,000 FE a tick. A Galvanic Pile
  touching it is the usual supply.
- **Room** (left and right as the patient sits): the block to the left of the seat and the block above that (the tray: a jar can't even be loaded with them
  blocked), the block in front and the two above it, the front-left block one and two up, and the space above the chair.

**Use** sits you down and opens the console. **Sneak** and **Use** with empty hands opens it without sitting. Anyone
clicking while someone is seated, and any jar, gets the console only. Only the seated patient can sign.

The console lists Power (40 kFE), Life Support Jar, Relay Goggles, Collar Cam and Cranial Saline x4, ticked or not, and
shows the blade wear. **Form 27-B**: hold the Sign button for two seconds. Let go or slide off and the pen lifts.
Point at **Sign** first: if it can't be signed yet, its hover says why ("Sit down to sign", or DOLORES's line for the
first missing part).

### What refuses

Only the first missing thing is named, in DOLORES's words:

| Missing | She says |
|---|---|
| Power | "Insufficient power. I refuse to stop halfway." |
| Jar | "Where would we put your head? Insert a Life Support Jar." |
| Goggles | "Relay Goggles required. You will want to see." |
| Collar Cam | "Collar Cam required. Your neck needs a hat." |
| Saline | "Four bottles of Cranial Saline, please. Heads get thirsty." |
| Your head is already off | "Our records show your head is already off." |
| Room | "The chair needs room to work. Clear the block in front." (or whichever) |
| Tray space, when loading a jar | "The jar tray can't come out. Clear the block to its left." |
| Not seated | "Sit down to sign" (on the Sign button) |

Mid-operation, others are told "Operation in progress. Kindly wait behind the line." The chair cannot be broken until
it is done: "Not mid-operation. It comes apart once it is done." Broken when idle, it drops what it holds.

### The operation, beat by beat

Twelve seconds. Everyone nearby sees the same moment, even someone who walks up halfway through.

| Time | What a bystander sees and hears | What the patient sees |
|---|---|---|
| 0 s | "Thank you for choosing Elective Separation. Please keep your arms inside the chair." The barrier motors down and latches. | The edges darken |
| 1-3 s | "Administering a pleasant gas. Breathe normally. Or don't." The hood nods; pale green gas puffs from under the dome; three beeps | A green tint |
| 3-5 s | "Scanning. Please hold still. You have a lovely neck." A ring of light runs down over the face | A green line follows the ring |
| 5 s | "Commencing separation. This will not hurt for very long." From here there is no getting up | Fade to black |
| 5.3-6.7 s | A privacy curtain rises. "Privacy, please." | Black |
| 6 s | The blade. A ring of white smoke at the neck, a spark. Heard 24 blocks off. A helmet goes into your pockets | Black, and silent |
| 7-10 s | "Your head is now in a jar. Congratulations on your promotion." The jar's lid pops, the claw carries the head over, the goggles go on, the head drops into the jar and the saline rises | Black; muffled bubbling |
| 10.5-12 s | The Collar Cam is bolted on with three ratchet clicks; sparks on the antenna; the barrier lifts | The feed boots up: "NEURO-LINK 2.1 ... 100%" |

At the end you stand up in front of the chair, linked, a little dizzy for 8 seconds. DOLORES: "Neuro-link established.
Please collect your head on the way out." Or, if an empty Cradle within 3 blocks took it: "Your head has been piped to
the Cradle." Your jar starts full of charge, saline and glass.

### Getting up before the cut

**Sneak** before the five-second mark and the operation is called off: "Procedure cancelled. Your head remains
attached. For now." You keep every part. The chair keeps three quarters of its energy: a cancellation costs 10,000 FE.
After the five-second mark the restraints hold. A patient who leaves the game after the cut is finished at once.

### Blade wear and the botch

Each operation adds 5% blade wear (3% with a Mason on staff beside the chair). Above 80% the blade can botch: 10% odds
at 85% wear, rising to 40% at 100%. With no Mason, the first 17 operations are always clean. A botch: DOLORES says
"Oopsie.", your view is upside down for 30 seconds, your head floats upside down in its jar for as long, and the
Collar Cam is left **Crooked**, losing 10% of its range for good. A Self-Righting Gyro rights the view at once.

**Replacement Blade**: two Surgical Steel Ingots and a diamond, shapeless. **Use** it on the idle chair: wear back to
0. "New blade fitted. So shiny." Not mid-operation: "Not mid-operation. Change the blade afterwards."

### DOLORES

She speaks her lines aloud, in English or Brazilian Portuguese to match your game, in the **Voice/Speech** volume
slider; the patient hears her muffled through the anaesthetic. Her refusals are spoken at most once a sitting each.
`doloresVoice = false` in the client config keeps her to text.

### Memos from DOLORES

![Close in front of a jar, its headless body standing behind it with its arms over the lid; a memo from DOLORES in chat saying jars have no hands and where a Manipulator Arm comes from, its lines sitting above the jar's glass, saline and charge bars](docs/images/memo.png)

*A memo arriving: the first time you are a jar without a Manipulator Arm.*

The first time something important happens to you, DOLORES pages you: one line in chat, "[Memo] DOLORES: ...", with
a beep. There are seven, and each comes once per player, ever:

| When | What she tells you |
|---|---|
| Your first day as a new employee (not a player from an earlier version), head still on | Welcome to Noggin & Sons: the book you were handed is your Employee Handbook (**Use** it to read it), and your first jobs are on the Head in a Jar tab of the advancements. |
| Linked, your head left behind (on the tray, set down or docked) | You are your body now; **Swap** takes you to your head, which drinks saline while you are away unless you carry it in a Head Satchel. |
| Linked, your set-down head under a quarter of its saline | When it runs out the glass cracks, then it is a real death: use Cranial Saline on it, or carry it. |
| A jar with no Manipulator Arm | A jar has no hands; the company's machines answer you, nothing else will. Fit an Arm from the **Jar menu**: craft it with your hands on (3 iron ingots, redstone, a copper ingot) and keep it in your pocket. |
| In any jar form, charge under a quarter | Stand on a fed Charging Dock, put redstone in the jar menu's feed slot, or dock in a Life Support Cradle. |
| Your first ride on a mob host | Sync grows about 5% a minute; the first ability opens at 50% (**Ability**), the second at 75%. **Sneak** gets you down. |
| Your first mecha assembled | It is on the pad: **Swap** to your jar and **Use** the mecha to climb in; hold **Sneak** and **Jar menu** to get out. |

Each memo names your keys as you have bound them. With Patchouli installed, a "[Handbook]" link at the end opens the
handbook at the page that says more. Memos are a courtesy, not a requirement: `memos = false` in the client config
turns them off (a memo missed that way is not sent again later).

---

## Living with your head off

![A headless body seen from behind, its head set down a few blocks off; at the top the link bar reads LINK 100%, HEAD 9 m, with the PLACED box beside it, and a memo from DOLORES in chat](docs/images/linked.png)

### Link quality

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

### Swap

![A headless body beside its jar: it powers down and clasps its hands behind its back as the mind leaves, then a teal ring flashes round it as the mind comes back and it shakes awake](docs/images/commute_bystander.gif)

*Swap, seen by a colleague: out of the body into the jar, then back. Press **Swap**.*

- **Linked**: **Swap** wakes you up in your head at any signal. Your body is left standing, in its armour.
- **Jar**: **Swap** puts your head down where it stands (into a Cradle if you are sitting in one) and moves you into
  your body. It needs a body on file, not a corpse, a Collar Cam, and a link above 20%: "Signal at 18%. Get closer to
  your body or a Relay Mast." **Using** your standing body does the same.
- With your head still on: "Your head is still on. The Separation Chair sees to that." Not from a host, a mecha or a
  socket.

![From the doer's eyes: the body's view of its jar breaks into static as a teal band sweeps down into the jar's low view of the grass; then back, the band sweeping up and the body's view of the jar settling in](docs/images/commute.gif)

*The Commute from the inside: from your body into your jar and back. Press **Swap**.*

**The Commute.** Going out into your body, the jar's view pulls back and away up the screen, there is one burst of
static, a pale teal band sweeps up the screen, and the body's view settles into place from slightly wide and slightly
above. Going back into the jar, the band sweeps down. It takes half a second, and you have control at once. Anyone
nearby hears the body power down with three falling beeps from its collar when you leave it ("Body powers down"), and
power up with three rising ones when you arrive ("Body powers up"). Under `photosensitive` the swap is a plain
crossfade; `screenShake` sets how much the view settles, and at 0 it arrives still.

### Your body, while you are out

![A headless body waiting at attention with its hands behind its back, patting its pockets, sitting down cross-legged, and waving at its jar](docs/images/body_waiting.gif)

*A body left standing: at attention, a fidget, sitting down after three minutes, and a wave when its jar comes near
and looks at it (time sped up between the clips).*

Your body waits at attention, hands clasped behind its back, breathing, shifting its weight every few seconds. After
half a minute it starts to fidget, about every twelve seconds: it pats its pockets, reaches up to straighten its Collar
Cam (or pats the stump), checks a watch it does not have, or taps a foot. After three minutes it sits down
cross-legged and waits with its hands in its lap. When you come back as a jar within 16 blocks it turns toward you;
within 8, if you look at it, it waves; within 3 it holds out its arms for you. Staff are reminded that the body is not
a coat stand. The clock is your own game's: it starts when your game first sees the body.

### Carrying your head

![A headless player walks towards the camera hugging a jar with a head in it, a hand on each side](docs/images/carry_hug.gif)

*Carrying your head with an empty hand: **Use** your set-down head with a Head Satchel on you.*

![Seen from the front, a headless player holding a stick walks along with the jar on their back, its glass showing past the shoulders](docs/images/carry_back.gif)

*Hold anything and the jar goes on your back.*

![First person while carrying with an empty hand: an arm on each side of the jar, your own head inside it, low in front of the camera above the hotbar](docs/images/carry_first_person.png)

With a **Head Satchel** in your inventory (or on a Curios belt; a renamed one counts too), **Use** your set-down head; to take it out of a
Cradle, **Use** the Cradle. Without a satchel: "You need a Head Satchel to carry your head".

With an empty hand you hug the jar in front of you, a hand on each side, your head turned round inside to look up at
you. Hold anything and it swings onto your back, looking out behind. Carried, the link is perfect, the head drinks no
saline, and portals let you through. Hits land on your body, not the jar. If your body dies, you become the jar on the
spot.

**Setting it down**: hold the satchel in your hand (the jar swings onto your back meanwhile), then **Sneak** and **Use** it: it goes down in front of you (at your feet against a wall), or
onto a Charging Dock you are looking at. **Use** an empty Cradle to dock it, or a Charging Dock to stand it on the plate.

### Your set-down head

No player can hurt it, you included: "That's your own head. Carry it in your Head Satchel instead." Mobs, explosions,
fire and lava can. Heat cracks one point of glass a second; anything else a point per point of damage. Each knock is
reported to you with what is left. While you are offline it is safe. A friend you trust can top it up.

### Saline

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

### Jar Integrity

The glass soaks up damage before you do. Life Support and Compact Jars have 10 points, Reinforced 20, Executive 30,
and a Reduced Jar 6.
Any hit on a jar costs at least one point. The jar tells you: "Glass hit: 7/10 left. A Glass Patch mends it." At 3 or
fewer: "Glass 3/10: deadly. Flee, then a Glass Patch." At 0: "No glass left: every hit now is real. Get away, then
rest in a Life Support Cradle."

A **Glass Patch** mends 5 points. A Cradle mends one point every 10 seconds, for a head docked in it or a jar sitting
on its cushion.

### Charge

| Jar | Charge |
|---|---|
| Life Support Jar, Compact Jar, Reduced Jar | 100,000 FE |
| Reinforced | 250,000 FE |
| Executive | 500,000 FE |

A jar spends 2 FE a tick just being alive (a full basic jar: about 42 minutes), plus whatever its modules use. A linked
player spends nothing. Charge it with redstone in the feed slot (5,000 FE a dust, 45,000 a block), on a **Charging
Dock** (500 FE a tick), or docked in a Cradle (up to 10,000 FE a second). Out of charge, powered modules stop: "The jar
is out of charge. Recharge at a Charging Dock."

### The jar's gauges

![The HUD at GUI scale 3 while riding an enderman: the host panel at the top left; by the hotbar the enderman's two rows of hearts and under them the jar's three marked bars with their numbers, glass 10/10, charge 17%; no hearts or armour row of the jar's own](docs/images/hud.png)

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

### Reading a jar

![Three heads set down side by side on the grass: a nearly dry jar whose lid lamp pulses amber, a half-full one and a full one, both with green lamps](docs/images/jar_levels.gif)

*A nearly dry jar low on charge, a half jar and a full one: the saline level in the glass, the lamp on the lid.*

Every jar shows how its occupant is doing, to anyone who looks: yours as a jar, on a host or in a mecha, in your
arms, and your set-down head.

- **Saline** stands at its level in the glass. A dry jar is empty glass.
- **Charge**: a small lamp on the lid. Steady green; a slow amber pulse under a quarter; dark when flat.
- **Glass**: as its integrity falls past half you hear it crack ("Jar glass cracks"), and past a quarter split ("Jar
  glass splits").

A head docked in a Cradle always looks full and topped up. Jarred creature heads, turrets and mounts show none of this.

### The Jar menu

**Jar menu**, in any jar form. Seven module slots, each framed; those past your jar's tier are shut, and say which
jar opens them. One of each module. Point at an empty slot and it says what goes there. A **feed slot** for
redstone, redstone blocks, Saline Bottles and Glass Patches (anything left over comes back when you close it); point
at it empty for what each is worth. The charge bar, which shows the exact figure ("11,416 / 100,000 FE") when you
point at it. Two buttons: **Courier** and **Let go**. As a linked body: "The jar menu is with your head. Swap to it
first."

### Getting about as a jar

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

### The Courier

From the **Jar menu** (or `/headoffice courier`), as a jar or in a socket. Thirty seconds later Noggin & Sons sets
your body down beside you, from anywhere, another dimension included. The fee is 20,000 FE, or all your charge if you
have less: it never refuses for charge. Refunded if the body can't be found, or if you stop being a jar first. Refusals:
"Your body is right here. Use it." (under 8 blocks away), "The Courier is already on its way. Thank you for waiting."
A corpse is delivered too: "one body, deceased". Aboard a happy ghast with a free seat, the body is delivered to the
seat behind you: "Delivered to seat 2, a little damp. Please keep your arms inside the ghast." With none: "No free seat
aboard. The Courier will deliver once you land."

### Body death and corpses

An idle body has 10 hearts and wears your chest, leg and foot armour. Killed, it lies down as a corpse.

![Seen from the side, a headless body flinches, sits down hard as its knees go and tips onto its back](docs/images/corpse.gif)

*A body dying where it stood, seen from the side.*

A body that dies sits down hard as its knees go, then tips onto its back with a thud and a last three beeps from the
collar. If it was waiting idle, its owner is told in chat: "Your body has died. HR has sent a card." The card lies on
its chest under its folded hands; while someone has its things open, the hands move aside. Your own corpse sends up a small orange flare
every two seconds, which only you can see, and as a jar the link bar's arrow points to it.

When your **linked** body dies, it is not your death. It becomes a corpse holding your inventory and armour, and you
wake up in your head at full health, told once: "Your body has died. You wake up in your head. A Suture Kit on the
corpse brings it back." (no card from HR this time) `linkLossInventory` in the server config can keep your things with you, or drop them.

A corpse can't be hurt. You, in a body, can **Use** it to open its belongings, as can anyone you trust (and your
team). Anyone else: "They can let you in with /headoffice trust." As a jar at your corpse, **Use** it: a Suture Kit
anywhere on you or in the corpse is used and your head goes back on; with no kit, the belongings open so you can take
the parts for one (a Suture Kit is shapeless and fits your inventory's own crafting grid). A body that falls into the void leaves its corpse where it last stood.

### Putting your head back on

**Suture Kit**:

- **Carrying your head**: hold **Use** for 3 seconds. The needle hand works small circles, a stitch at a time; the
  desk dings when you are done.
- **As a jar**: **Use** the kit on your own body or corpse.

You are whole again, back where your body was. Your modules and an empty jar of the same kind come back; the goggles
and Collar Cam come back a little worn (upgrades and entanglement kept). You feel queasy for 30 seconds. From a corpse
you get all your things back and start on 3 hearts.

### Let go

The **Jar menu**'s **Let go** button, after a confirmation: "Your head gives up. You die, your modules drop, and you
respawn with a body." The jar is not returned.

### The Body Printer

![The Body Printer finishing a print: the booth door swings open and a new body steps out](docs/images/body_printer.gif)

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

#### Print-to-Order

![The Body Printer at the end of a cow print: the cow's shape stands in the booth behind the glass door, the door swings open, the headless cow host walks out onto the doorstep, shakes itself in a spray of white droplets and stands; the lamp on top turns from amber to green](docs/images/print_to_order.gif)

*A cow printed from a DNA Fraction: the host steps out of the door and shakes itself dry.*

The printer has a fifth slot, the **Template**. Put a **DNA Fraction** of quality 40 or better in it and the printer
prints a **headless host** of that species instead of your own body. The screen names the species and its size and
shows the materials it needs. Anyone in any form may press **Print** for a species; the one who pressed it is the
host's employer. A minute later the host steps out of the door, shakes itself like a wet dog and stands: "Your new Cow
is ready. It is a little damp." Its freshness is the fraction's quality, its sync 0, and the fraction is used up. A
printed villager has no job ("Printed villagers come without experience."). Printed hosts drop no loot when they die;
Jade says "Printed. Drops nothing when it dies."

The door is one block wide and two tall, and the materials follow the size:

| Size | For example | Materials | Saline | Energy |
|---|---|---|---|---|
| Tiny (a quarter) | chicken, rabbit, bat, frog, parrot, cod, salmon, tropical fish, pufferfish, axolotl | 4 rotten flesh, 2 bone blocks, 1 redstone block, 2 slime balls | 500 mB | 50 kFE |
| Small (a half) | pig, sheep, wolf, fox, cat, ocelot, armadillo, cave spider | 8, 4, 2, 4 | 1,000 mB | 100 kFE |
| Medium (a full print) | cow, villager, witch, zombie, skeleton, creeper, blaze, piglin, squid, guardian, strider, llama | 16, 8, 4, 8 | 2,000 mB | 200 kFE |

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

## Jars and telepresence gear

### The jars

![Left, a Life Support Jar riding a headless cow, its saline full and its brass collar round the base; right, a Compact Jar, head-sized, riding a headless husk](docs/images/jars.png)

| Jar | Recipe | Slots | Charge | Saline | Glass |
|---|---|---|---|---|---|
| **Life Support Jar** | copper ingot; glass, slime ball, glass; ingot, redstone, ingot | 3 | 100 kFE | 1,000 mB | 10 |
| **Compact Jar** | a Life Support Jar alone in the grid (and back) | 3 | 100 kFE | 1,000 mB | 10 |
| **Reinforced Life Support Jar** | netherite scrap; tinted glass, Life Support Jar, tinted glass; obsidian. Fire-proof | 5 | 250 kFE | 1,500 mB | 20 |
| **Executive Life Support Jar** | shulker shell, Synapse Chip, shulker shell; gold block, Reinforced Jar, gold block. Fire-proof | 7 | 500 kFE | 2,000 mB | 30 |
| **Reduced Jar** | not made: issued by the [Downsizing Tank](#the-downsizing-tank) with a downsized head in it. Alone in the grid, an empty one gives a Life Support Jar back | 2 | 100 kFE | 600 mB | 6 |

The Life Support, Reinforced and Executive jars are roomy: your head turns right round inside. The Compact Jar is
head-sized: your head faces its front and the whole jar turns with it. A jar goes into the Separation Chair. You get it
back only from a Suture Kit. The Reduced Jar is the exception: it holds a head wrung down to 60%, roomy for that head,
and an empty one goes into neither the saw's off hand nor the Chair (see [Downsizing](#downsizing)).

### Relay Goggles

| Goggles | Recipe | Range |
|---|---|---|
| **Relay Goggles Mk I** | leather, copper ingot, leather; lens, wire, lens | 48 blocks |
| **Relay Goggles Mk II** | gold ingot, Synapse Chip, gold ingot; Mk I below | 160 blocks |
| **Relay Goggles Mk III** | diamond, Synapse Chip, diamond; ender pearl, Mk II, ender pearl | 640 blocks |
| **Quantum Goggles** | Quantum Knot, Mk III, Quantum Knot | the whole dimension |

**New goggles after the cut**: as a linked body, **Use** them on your set-down head or on the Cradle holding it. The
old pair comes back. A carried head has to be set down first.

### Collar Cam and its upgrades

**Collar Cam**: a lens on top; wire, servo, wire; three ingots. Without one on your neck you can't swap back into your
body.

Each Collar Cam takes up to **4** upgrades. **Use** an upgrade with a Collar Cam in your other hand, or, once your head
is off, as a linked body (it goes into the collar on your neck). "No Collar Cam to fit it to, or no room left (4
upgrades)".

<details><summary>The nine Collar Cam upgrades</summary>

| Upgrade | Recipe | What it does |
|---|---|---|
| **Wide Lens** | glass pane, lens, glass pane | A wider view (linked) |
| **Periscope Stalk** | lens over two iron bars | Your headless body stands at full height |
| **Night Optics** | lens over a golden carrot | Night vision (linked) |
| **Waterproof Seal** | dried kelp, slime ball, dried kelp | No link loss under water |
| **Shielded Housing** | iron ingot, lead, iron ingot | Immune to EMP |
| **Antenna Whip** | lightning rod over two copper ingots | +25% link range |
| **Noise Filter** | white wool, amethyst shard, white wool | Half the static |
| **Thermal Overlay** | lens over a glow ink sac | Living things within 24 blocks glow (linked) |
| **Zoom Optic** | lens, spyglass, lens | Hold **Collar zoom** for x3 zoom (linked) |

</details>

### Entangled Pair, Entangled Shard, Quantum Knot

**Quantum Knot**: eye of ender, echo shard, eye of ender; amethyst shard, Synapse Chip, amethyst shard; eye of ender,
amethyst shard, eye of ender. A rare ingredient.

**Entangled Pair**: Quantum Knot, end crystal, Quantum Knot. **Use** it to split it into two **Entangled Shards** that
share one state. Craft one shard with your goggles and the other with your Collar Cam. Do the collar before the
operation: it can't be changed afterwards. Entangled goggles and collar carry the link into other dimensions (80%), and
let a linked body use portals without its head.

### EMP Grenade

Two iron ingots, two copper ingots and a redstone block (iron above and below, copper either side). **Use** to throw.
Within 8 blocks of where it lands: linked bodies drop back into their heads ("EMP! The link dropped: you're back in
your head. Swap to go back."), jars lose half their charge, mecha half their battery, turrets go dark. Shielded
Housing protects you. Two seconds between throws.

### Head Satchel, Suture Kit, Glass Patch

- **Head Satchel**: two string and six leather. Carries your head (see Carrying your head).
- **Suture Kit**: string, slime ball, iron nugget and a Saline Bottle, shapeless. Stacks to 16. Puts your head back on.
- **Glass Patch**: a glass pane and a slime ball, shapeless. Stacks to 16. Mends 5 points of glass. **Use** it in the
  air while carrying your head or as a jar with an Arm, **Use** it on your set-down head, or put it in the feed slot.
  "The glass is sound. Keep the patch for later."

---

## Power and life-support blocks

![The company machines standing in a row by day, the Separation Chair nearest, the rest running away into the distance](docs/images/machine_row.png)

Every Noggin & Sons machine is a working machine now: parts that move when it works, sounds of its own (all
subtitled), and a **lamp** on its front that tells you how it is getting on.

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

### Two blocks tall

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

### Galvanic Pile

![A Galvanic Pile at work: the press screw turning a quarter at a time, sparks at the terminals, the lamp pulsing amber](docs/images/galvanic_pile.gif)

*The Galvanic Pile at work after meat goes in: **Use** rotten flesh on it.*

**Galvanic Pile**: six copper ingots, two Neuro-Copper Wires and one rotten flesh (copper ring, wire above and below
the flesh). A Volta press over a glass pan of meat.

- **Use** meat on it to feed it (a jar can't): rotten flesh gives 4,000 FE, a spider eye 6,000, any raw meat or fish
  3,000. It says how much went in and how much it has left to burn. Its slot takes one stack of one kind of meat.
  Hoppers can feed it.
- It burns 20 FE a tick into its own 50,000 FE store, and shares it evenly, up to 1,000 FE a tick each, among the
  machines touching its lower half. **Use** it with an empty hand to see its charge and fuel.
- At work the handle turns the press screw a quarter at a time, a spark jumps the terminals, the meat smokes a little
  and now and then twitches. The press sinks as each piece burns. A new piece winds the handle back; the last one
  leaves the press with a sigh.
- Refusals: "The pile is full of Rotten Flesh. Let it burn some first." and, for food it doesn't burn, "The Pile burns
  Rotten Flesh and Spider Eye, not Cooked Beef." (raw meat and fish burn too).

### Leyden Jar

![A Leyden Jar beside a Galvanic Pile, the charge cells in its windows lighting as it fills](docs/images/leyden_jar.gif)

*A Leyden Jar filling from the pile behind it: its cells light up as the charge rises.*

**Leyden Jar**: wire on top; glass, copper block, glass; glass, ingot, glass. A glass battery in a carrying cage.

- Holds 250,000 FE. Takes up to 2,000 FE a tick, and gives up to 2,000 FE a tick to every machine touching its lower
  half. It never feeds another Leyden Jar, beside it or stacked above or below it.
- Nothing on it moves. Its charge shows as lit cells in three windows, in four steps; the lamp pulses while it fills,
  and a spark snaps from the knob when it is full.

### Tesla Node

![Two linked Tesla Nodes facing each other, a crackling arc running between their balls](docs/images/tesla_node.gif)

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

### Charging Dock

![A head in its jar on a Charging Dock: the knife switch closes and the dial needle climbs](docs/images/charging_dock.gif)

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

### Relay Mast

![A Relay Mast turning its dish round](docs/images/relay_mast.gif)

*A Relay Mast turning its dish along the link it carries.*

**Relay Mast**: lens; wire, ingot, wire; ingot. A pole with a dish.

- Relays your link 96 blocks (see [Link quality](#link-quality)). Holds 100,000 FE, takes up to 2,000 FE a tick and
  uses 1 FE a tick (about 83 minutes on a full charge), even while its chunk is unloaded. A Cartographer on staff adds
  half again to its reach.
- While it carries a link, the dish turns toward the next mast in the chain (the last one toward your body) and the
  lamp pulses. Its aviation lamp is lit while it has power. Without power the dish droops. It flinches at a lightning
  strike within 32 blocks while it rains.

### Relay Mast Mk II

![A Relay Mast Mk II turning its dish round on its tripod](docs/images/relay_mast_mk2.gif)

*A Relay Mast Mk II turning its dish to a new hop.*

**Relay Mast Mk II**: Synapse Chip; wire, Relay Mast, wire; gold block. As the Mast, 192 blocks. Its lamp stage rises
over the dish while it carries a link, and its beacon glows while it has power.

### Signal Jammer

![A powered Signal Jammer, its turbine spinning on top](docs/images/signal_jammer.gif)

*A powered Signal Jammer, its turbine turning.*

**Signal Jammer**: wire, Synapse Chip, wire; amethyst, ingot, amethyst; wire, redstone block, wire. One block tall,
with a turbine on top.

- Cuts other people's link to 30% within 16 blocks. Whoever placed it, those they trust and their team are spared. A
  jammer placed by a command has no owner and spares nobody. Holds 100,000 FE and uses 4 FE a tick.
- Powered, its turbine idles round. When it cuts someone's link the turbine spins up hard, it crackles, and the grille
  fills with static.

### Saline Mixer

![A Saline Mixer at work, the canister caps lifting and saline bubbling in the tank](docs/images/saline_mixer.gif)

*The Saline Mixer mixing a batch: it starts by itself once water and ingredients are in.*

**Saline Mixer**: ingot, bucket, ingot; wire, cauldron, wire; ingot, redstone, ingot. A soda fountain.

- 1,000 mB water + sugar + kelp (or dried kelp) + redstone + 2,000 FE over 10 seconds = 1,000 mB saline. It starts by
  itself once everything is in; a batch that runs short waits where it stopped. A Fisherman on staff mixes 25% faster.
- Holds 4,000 mB of water, 4,000 mB of saline and 20,000 FE (up to 1,000 FE a tick). **Use** it to open its screen.
  **Use** a water bucket on it to pour the water in, an empty bucket to take 1,000 mB of saline out. Glass bottles in
  its bottle slot fill at 250 mB each. Pipes put water in and take saline out.
- Mixing, the caps on the sugar, kelp and redstone canisters lift in turn and drop a dose, the paddle turns and the
  saline bubbles. Bottling, the tap is pulled and saline runs into the bottle. A flag goes up when bottles are ready.
  The tank and the water sight glass show how full they are.
- Refusals: "Not enough Cranial Saline in the Saline Mixer to fill a Bucket." and, for the wrong liquid, "The Saline
  Mixer doesn't take Lava. Check what it runs on."

**Cranial Saline**: a bottle is a water bottle, sugar, kelp and redstone, shapeless (makes 2); a **Bucket of Cranial Saline**
 comes from an empty bucket on the Saline Mixer. 250 mB a bottle, 1,000 a bucket. A bottle tops up a jar;
buckets and bottles fill the Cradle and the Body Printer. Poured out, it is a teal liquid you can swim in.

### Life Support Cradle

![A head docked in a Life Support Cradle: the blanket laid over it and the bellows on the back rising](docs/images/life_support_cradle.gif)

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
  [Rehydration Therapy](#rehydration-therapy)). **Use** a dried ghast on a Cradle with no head, power and at least
  100 mB of saline. It sits in the chair under the blanket for four stages of about a minute (100 mB of saline a
  stage, 100 FE a second), going from grey and grimacing to white and smiling and floating a little higher each stage,
  while the bellows quicken and the chart on the arm gets a red tick. Then the blanket is flung onto the arm and a
  ghastling floats out, on Work Experience: "Your new colleague is ready. It is a little damp." Dry or unpowered, it
  waits; broken, the dried ghast comes back ("Therapy interrupted. It will have to start again."). With an empty hand:
  "In rehydration: stage 2 of 4. Please do not tap the glass." No head docks while anything is in therapy. The chart
  hangs on every Cradle, blank when nobody is in.

### Safety Placard

![A Safety Placard on a stone-brick wall used fourteen times, a notice a second: from "HEADS MUST BE SECURED AT ALL TIMES" through "DOLORES IS LISTENING" to the two new ones, "QUIET FLOOR: THE WARDEN IS WORKING" and "PLEASE DO NOT TAP THE GLASS"](docs/images/safety_placard.gif)

*A Safety Placard changing notices: **Use** it.*

**Safety Placard**: yellow dye, black dye, yellow dye; yellow dye, ingot, yellow dye (makes 4). Hangs on a wall.
**Use** it to show the next of twenty-seven company notices, from "HEADS MUST BE SECURED AT ALL TIMES" to "THE IN-TRAY IS
COPPER", "A HEALTHY BODY IS A PRODUCTIVE BODY" among them; with Vanilla Backport, three more for new starters. Six have
pictures: a brush and a struck-out pickaxe for "BRUSH, DO NOT BREAK", a tentacle patting a head for "MIND THE
TENTACLES", a jarred head pushed into a smile for "THE GHAST IS HAPPY. BE LIKE THE GHAST", and, in copper, a retired
golem beside a piggy bank for "COPPER IS NOT A PENSION PLAN", a honeycomb and the golem in a red ring for "DO NOT WAX
YOUR COLLEAGUES", and a letter going into an open copper chest for "THE IN-TRAY IS COPPER". The notice is painted on
the board in your game's language, and read out above your hotbar.

### Materials

| Material | Recipe |
|---|---|
| **Surgical Steel Blend** | iron ingot, bone meal, coal, shapeless |
| **Surgical Steel Ingot** | smelt (10 s) or blast (5 s) the blend; nine from a block |
| **Block of Surgical Steel** | nine ingots |
| **Neuro-Copper Wire** | copper ingot, redstone, copper ingot in a row (makes 4) |
| **Lens** | glass, amethyst shard, glass in a row |
| **Servo** | piston on top; ingot, wire, ingot below |
| **Synapse Chip** | quartz, wire, quartz; gold ingot, lapis, gold ingot below |
| **Excision Head** | Block of Surgical Steel on top; servo, lens, shears; redstone block below |
| **Booth Console** | wire, glass pane, wire; ingot, repeater, ingot; wire below |
| **Replacement Blade** | two ingots and a diamond, shapeless |

## Downsizing

*"Downsizing. The head is smaller; the company is not. Saline costs are down 40%. Wages are unchanged. Morale is a
separate matter."* (DOLORES's memo, the first time you are admitted)

A head is mostly water, and water costs money. The **Downsizing Tank** wrings a jarred head down to 60% of its size
through a dry sponge, a creature's or your own, and the head stays that size everywhere it goes, in a **Reduced Jar**
made to fit it, until a Life Support Cradle puts the water back. No other mod is needed.

### The Downsizing Tank

<img src="docs/images/tank_head.gif" width="360" alt="A jarred head sits in the green brine of the Downsizing Tank, bubbles rising from its brass top; the brine drains away and a small Reduced Jar stands in the empty tank">

**Downsizing Tank**: glass, Saline Recycler, glass; glass, gap, glass; copper ingot, cauldron, copper ingot. A glass vat
on a cauldron, two blocks tall, with a gauge on the front and a sponge on a tray. It takes FE from any side, as every
machine does, holds 40 kFE, and runs at 20 FE a tick.

- **A creature's head:** put its Jarred Head (in a Life Support or Compact Jar), a dry Sponge and a bottle of Cranial
  Saline in the Tank's screen, and it starts by itself. About a minute later the head comes out at 60% in a Reduced
  Jar, with a Wet Sponge and the empty bottle, and everyone within 8 blocks is told: "No. 0042 (Cat) downsized. Wages
  unchanged. Saline is not." One sponge and one bottle a head. Take the head out halfway and it comes out as it went in;
  the sponge keeps what it took.
- **Your own head:** as a jar, **Use** the Tank (**Sneak** and **Use** opens its screen). Load the sponge and the saline
  first. "Admitted for Downsizing. About a minute. Please remain still." You are stood in the vat, facing out through
  the glass. Leave the vat, or have it broken round you, and you come out as you went in: "Downsizing interrupted. The
  sponge keeps what it took." At the end: "Downsized. Your head is 60% of what it was. Your hat fits loosely." Your jar
  is a Reduced Jar now. Its third module goes into the Tank's surplus tray ("One module surplus to requirements.
  Returned to stores."). Short of power it waits, and so do you.
- **Refusals**, each with the refusal sound and the red lamp: a head in a bigger jar, or a head that needs one ("The
  Ravager's head is above standard. Heavy heads stay heavy."); your own Reinforced or Executive jar ("Your jar is above
  the standard grade. Management is not downsized."); a head already done, or reduced on intake ("Already downsized.
  There is a minimum."); a head in an Overflow Bell ("The Piglin exceeds standard enclosure. Not downsized further.");
  no sponge ("Needs a dry sponge. The water has to go somewhere."), a wet one ("That sponge is full. Dry it first."),
  no saline ("Needs Cranial Saline. The brine does not top itself up."), no power ("No power. A Galvanic Pile beside
  it, please."), full trays ("The trays are full. Empty them first; this is not storage."), someone or something
  already in it ("The Tank is occupied. One head at a time.") and no room to stand in the vat ("No room in the vat.
  Clear it before you are admitted.").
- While it runs, the gauge's needle sweeps the minute, the sponge swells and darkens, the brine fizzes over the drum and
  the head in the glass shrinks as you watch. At the end the brine drains and the wet sponge drips. Jade shows how far
  along it is ("Downsizing: 40%"). The handbook's Life Support chapter has its page.

<img src="docs/images/tank_self.gif" width="330" alt="A player&#x27;s own head in its jar sits in the Downsizing Tank&#x27;s brine; the brine drains away and the head is left in a small Reduced Jar">

### The Reduced Jar

A downsized head is 60% of what it was wherever it goes, and its jar is made to fit it, not drawn smaller: in your hand
and hotbar, set down on a plinth (only as big as its jar), on a wooden shelf, on a desk, at a Cerebral Array or Employee
Mount, in a Head Satchel, docked in a Cradle, on a host. A downsized player's head is small on their own body too, hat
and helmet with it, for everyone who looks, and a Suture Kit gives the Reduced Jar back and leaves the head as it is.
A creature's head says when ("Downsized day 12: 60%.").

| | Slots | Charge | Saline | Glass |
|---|---|---|---|---|
| **Reduced Jar** | 2 | 100 kFE | 600 mB | 6 |

The memo says saline costs are down 40%. The jar holds 40% less. It drinks at the usual rate, so a full one lasts two
hours out in the world, not three and a third. Accounts are aware.

- The saw will not cut into one: "Reduced Jars are issued, not filled. Use the Downsizing Tank." The Separation Chair has
  no slot for one. It does put a downsized patient back into one: whatever jar was loaded, the head under the blade goes
  into a Reduced Jar, and the loaded jar is spent all the same.
- An empty Reduced Jar, alone in the crafting grid, gives a Life Support Jar back.
- Operators can do it without the Tank: `/headoffice downsize <player>` and `/headoffice rehydrate <player>` (see
  [Commands](#commands)).
- Heads and jars from 0.8.3 load at full size.

<img src="docs/images/reduced_jar.png" width="600" alt="A downsized head in a Reduced Jar: in hand beside a full-size jar, on a shelf between a full-size jar and a Compact Jar, on a desk beside them, and small on its own player&#x27;s body under an iron helmet">

### Rehydration Therapy

The only way back is the Life Support Cradle's Rehydration Therapy, the same four stages a dried ghast goes through.

- **A creature's head:** **Use** a downsized Jarred Head on a Cradle with no head in it, power and at least 100 mB of
  saline: "Admitted for Rehydration Therapy. Four stages back to the old size. Hold still." It sits in the chair under
  the blanket in its Reduced Jar, a little bigger at each stage, about a minute a stage (100 mB of saline a stage,
  100 FE a second). Then it comes out of the seat at full size in a Life Support Jar: "Rehydrated to full size. The
  Reduced Jar is returned to stores." Dry or unpowered, it waits; broken, the Cradle drops the head as it went in. A
  head at its full size: "That head is already its full size. Therapy is not a perk."
- **Your own head:** dock it in a Cradle as usual ("Downsized head docked. Sneak and use the Cradle for Rehydration."),
  then **Sneak** + **Use** the Cradle. Only you may ask: anyone else hears "That head is not yours to rehydrate. It must
  ask in person." It goes on only while you are online, and your head stays docked and topped up throughout, so the
  Cradle spends its usual 100 FE a second on you on top of the therapy's 100: keep it fed. At the end your head is full
  size again where it lies, with three module slots. Broken halfway, the Cradle sets your head down, still downsized.

<img src="docs/images/rehydration_head.gif" width="560" alt="A Reduced Jar is seated in the Life Support Cradle: &quot;Admitted for Rehydration Therapy. Four stages back to the old size. Hold still.&quot; The Cradle&#x27;s panel counts stages 1 to 4 of 4 as its saline falls, a puff of smoke, &quot;Rehydrated to full size. The Reduced Jar is returned to stores.&quot;, and the head stands in a full-size jar beside the Cradle">

### Downsized heads on hosts

A downsized head rides any host, yours or a seconded creature's. A small body gets a small fitting of its own, cut to the
Reduced Jar's foot, and you sit where it sits:

| Body | Its small fitting |
|---|---|
| Cat, ocelot, fox, wolf, chicken | Small Animals Harness, Reduced Grade |
| Cave spider | Arachnid Annexe Webbing, Reduced Grade |
| Bat | **Sonar Dome** |
| Frog | Frog Saddle, Reduced Grade |
| Turtle | Turtle Saddle, Reduced Grade |
| Copper golem (with Vanilla Backport) | Facilities Copper Bracket, Reduced Grade |
| Nautilus and zombie nautilus (with Vanilla Backport) | Shell Mount, Reduced Grade, or Mouth Mount, Reduced Grade, as your option picks |

- **The Sonar Dome.** The Echolocation Department takes the bat's head off, ears and all, bolts a steel receiver in its
  place and stands the Reduced Jar on it, level and clear of the wings. The bat came with ears; the head did not. Both
  now have brass ones: two ear horns on the lid that sweep back as the bat flies, lean into its turns and twitch now and
  then while it listens. A seconded head on a roosting bat hangs upside down with it.
- At the small size the Mouth Mount stands the jar on a tray at the shell's opening, not inside it. The jar is taller
  than the hole.
- A full-size head on a small body keeps its full-size yoke. Nobody is shrunk to fit the furniture.
- Every other fitted body keeps its fitting, and the downsized head sits in a **Reducer Bushing**: a brass bushing that
  steps the socket down to its size. A body with no fitting of its own gets the bushing too.
- Jade says which: "Fitting: Small Animals Harness, Reduced Grade (downsized head)", "Fitting: Full-Size Yoke
  (full-size head)", "Fitting: Equine Depot Yoke, with Reducer Bushing".

<img src="docs/images/before_after_cat.gif" width="420" alt="A tabby cat wears a full-size Life Support Jar on a tall brass yoke; in one frame it becomes a small Reduced Jar on a low brass tray on the cat&#x27;s back">
<img src="docs/images/bat_after_turn.gif" width="400" alt="A bat carrying a downsized head flies through a turn, the small jar level on the Sonar Dome&#x27;s receiver and its two brass ear horns on top">
<img src="docs/images/before_after_horse.gif" width="420" alt="A black horse carries a full-size jar on a brass yoke at its neck; in one frame the jar becomes a small Reduced Jar standing on a dark ring, the Reducer Bushing, on the same yoke">

### Downsized staff

A head on staff loses 15 morale when it is downsized, once, and its file says so ("Downsized day 12.", and later
"Rehydrated day 20."). Its wage is not touched. The first time it is rung in its new jar it mentions the room: "Plenty
of room. Too much room." It has one complaint more than it had ("I used to be bigger than this."), and its voice is a
quarter higher. Jade over a placed one says "Downsized: 60%".

## Jar modules

A head in a jar is a head. Modules are how Noggin & Sons makes it an employee again.

### Fitting a module

- Modules go into the jar, not the jar item. You fit them **after** the operation, as a **jar**: press **Jar menu**,
  then drag a module into an open slot (or **Sneak**-click it from your inventory). Take it out the same way.
  Craft modules before the operation or as a linked body, and keep them in your inventory: your head keeps the
  inventory, but a jar cannot use a crafting table.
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

### What a jar costs to run

- **Charge:** a Life Support or Compact Jar holds 100,000 FE, a Reinforced Jar 250,000 FE, an Executive Jar 500,000 FE.
- **Keeping the head alive:** 2 FE every tick (40 FE a second) while you are the jar, whatever else you do. A full
  basic jar lasts about 42 minutes on that alone (config `idleDrain`, `maxCharge`).
- **With a Manipulator Arm**, as a **jar**: every attack, every block broken and every block placed costs 200 FE.
- Modules whose tooltip says "Uses charge" spend charge and stop working at 0 FE. Those whose tooltip says "Needs some
  charge" spend nothing of their own but stop at 0 FE too; the table says which.
- A key pressed with no module behind it makes the jar glug and says "No Telekinesis Module fitted. Fit one from the
  jar menu" (with the key). A module fitted on an empty jar says "The jar is out of charge. Recharge at a Charging
  Dock."

### Telekinesis

![Seen from behind and to one side, a jar lifts a cow on a glowing line, swings it round in front of itself and throws it](docs/images/telekinesis.gif)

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

### Lacrimal Laser

![Side on, close: a jar weeps a thin green beam onto a pig four blocks away, which flashes red; twice](docs/images/laser.gif)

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

### Wheels, and tipping over

![A jar on four little wheels drives towards the camera](docs/images/wheels.gif)

*Wheels down: press **Drive** with the Wheels module fitted, then walk.*

![A jar lying on its side rolls slowly across the grass](docs/images/roll.gif)

*No wheels: **Drive** tips the jar over and it rolls, very slowly.*

![A jar lying on its side on the grass, seen from two blocks off and a little above, its lid towards you; on screen the line "You tip the jar over. Roll, very slowly. Press V again to sit up." above the jar's bars](docs/images/tipped_jar.png)

*A bare jar tipped over: **Drive** tips it and sits it up again.*

The **Wheels** module is a jar's commute. Craft it from 2 Iron Nuggets over 2 Black Dye with a Copper Ingot between
them.

- As a **jar**, press **Drive**: "Wheels down". Four little wheels drop under the jar and you drive at half walking
  speed, 10 FE a tick while moving. No jumping on wheels. **Drive** again: "Wheels up".
- Out of charge with the wheels down, they fold away and the jar says so: "Wheels flat: folded. Charge at a Charging
  Dock, or (your **Drive** key) to roll."
- **No Wheels** (or no charge)? **Drive** tips the bare jar on its side: "You tip the jar over. Roll, very slowly.
  Press (your **Drive** key) again to sit up." You roll at about an eighth of walking speed and see the world
  sideways. It costs nothing. **Drive** again: "Upright again".
- Wheels fold and the jar sits up when you leave the **jar** form. With your head on, **Drive** says "Nothing to drive
  on foot. Drive is for jars and mecha."; **linked**, "Your body has legs. Walk."; **hosted** or **pilot**: "Not from
  up here. Get down first."; in a socket, "Plugged into the socket. Sneak with the jar menu key to unplug first."

### Propeller

The **Propeller** gives the jar flight. Craft it from 4 Feathers in the corners, 2 Iron Ingots, a Copper Ingot in the
middle and a Redstone at the bottom.

A bare jar can't walk, but with a Propeller it can **Jump**. Press **Jump** twice quickly to take off, then fly as in
creative: **Jump** to rise, **Sneak** to sink. 25 FE a tick while flying. On the ground it still only hops.

### All jar modules

<details><summary>All 23 jar modules: recipe, what it does, cost</summary>

All recipes are shaped, on a crafting table. "Needs some charge" means it stops at 0 FE but spends none of its own.

| Module | Recipe | What it does | Cost | Key |
|---|---|---|---|---|
| **Hop Springs** | Piston on top, Iron Ingot, Copper Ingot, Iron Ingot across, Slime Ball below | the jar hops along whenever you walk, at 60% speed | 100 FE a hop | walk |
| **Propeller** | 4 Feathers, 2 Iron Ingots, Copper Ingot, Redstone | flight (**Jump** twice) | 25 FE a tick flying | **Jump** |
| **Wheels** | 2 Iron Nuggets, 2 Black Dye, Copper Ingot | drive at half walking speed | 10 FE a tick moving | **Drive** |
| **Spider Legs** | 4 String, 2 Surgical Steel Ingots, Servo | walk at 80% speed and step up full blocks | needs some charge | walk |
| **Suction Cups** | 2 Slime Balls, Copper Ingot, Surgical Steel Ingot | walk into a wall to climb it; **Sneak** to hang on; no fall damage while on it. Needs legs, springs or wheels to reach the wall | needs some charge | walk, **Sneak** |
| **Water Jet** | Kelp, 2 Prismarine Shards, Copper Ingot, 2 Iron Ingots, Redstone | swim 2.5 times as fast; hop along the bottom | 50 FE a tick moving in water | walk |
| **Manipulator Arm** | 3 Iron Ingots, Redstone, Copper Ingot | as a **jar**: mine (at half speed), place, use items and blocks, open chests, trade, fight (half damage), pick things up | 200 FE per attack, break or place | **Use**, **Attack** |
| **Telekinesis Module** | 4 Amethyst Shards, 3 Ender Pearls, Copper Ingot, Redstone | grab, hold, set down and throw blocks, creatures and items | 500 grab, 50 a tick held, 2,000 throw | **Ability**, **Attack** |
| **Drill Bit** | Diamond, Gold Ingot, 2 Iron Ingots, Copper Ingot | mining six times as fast as a jar otherwise digs (three times normal). Works only as a **jar** with a **Manipulator Arm** | none | **Attack** |
| **Armour Plating** | 8 Iron Ingots around a Copper Ingot | +6 armour, +2 toughness | none | - |
| **Heat Shield** | 4 Blaze Powder, 4 Magma Cream, Copper Ingot | fire, lava and magma can't hurt the jar, and it stops burning; keeps your placed head cool while you're out in your body | 100 FE a tick while burning or in lava | - |
| **Night Lens** | Glass, 2 Gold Nuggets, Copper Ingot, Golden Carrot | Night Vision | none | - |
| **Magnet** | Redstone, Lapis Lazuli, 3 Iron Ingots, Copper Ingot | pulls dropped items within 6 blocks to the jar; lets a jar without an arm pick them up | none | - |
| **Speaker Grille** | 3 Iron Bars, 2 Neuro-Copper Wire, Note Block | what you say in chat floats over your jar for 5 seconds (up to 60 letters), every line, the same words twice included | none | chat |
| **Saline Recycler** | 2 Glass, Hopper, 2 Neuro-Copper Wire, Servo | the head uses half the saline (1 mB every 24 seconds), whether you are the jar or it is set down while you walk your body | needs some charge | - |
| **Shock Lid** | 3 Lightning Rods, 2 Neuro-Copper Wire, Redstone Block | anything that hits the jar in melee takes 3 damage (1.5 hearts) and is knocked back, glass or no glass | 500 FE a zap | - |
| **Self-Righting Gyro** | 4 Gold Ingots around a Compass | no knockback; no upside-down view after a botched cut | none | - |
| **Hub Antenna** | Lightning Rod, Neuro-Copper Wire, 2 Surgical Steel Ingots, Synapse Chip | +50% neuro-link range, as long as the jar has charge | needs some charge | - |
| **Life Sign Monitor** | 2 Neuro-Copper Wire, Glistering Melon Slice, 2 Surgical Steel Ingots, Redstone | your body's health on the HUD ("BODY 20/20") while you're the jar | none | - |
| **Hat Mount** | Leather Helmet between 2 Surgical Steel Ingots | the helmet in your helmet slot sits on the lid | none | - |
| **Cortex Coprocessor** | 2 Gold Nuggets, Synapse Chip, 2 Redstone, Lens | forgives one miscalled base per call at the DNA Sequencer; as a **pilot**, pulls your aim onto a hostile within 24 blocks | needs some charge | - |
| **Lacrimal Laser** | Lens, 2 Ghast Tears, Copper Ingot | twin tear beams: 4 damage (2 hearts) to the first creature within 8 blocks; stops at the first block | 1,500 FE a shot, 1 s apart | **Secondary** |
| **Body Recall Beacon** | Bell, 2 Copper Ingots, Neuro-Copper Wire | while you're the jar, your idle body walks to you (3 blocks a second) if it's in the same world and its chunk is loaded; it stops at drops over 3 blocks, lava and fire | 10 FE a tick it walks | - |

</details>

## Hostile Takeover: mob bodies

![Three hosts each carrying a jar in its own fitting: a cow under a brass yoke strapped round its body, an enderman with the jar on a dark tray at its shoulders, and a bat hanging under the jar's brass tray](docs/images/hosts.png)

A creature with its head taken off keeps walking, provided someone steers. Noggin & Sons calls this a **host**. You
are the someone.

### The Surgical Saw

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

![A colleague saws a weakened cow: its head pops out of the neck and turns over as it rises, gone in a puff, and the headless cow stands on](docs/images/cork.gif)

*Taking a body, seen by a colleague: **Use** the saw on a creature at half its health or less.*

The saw does one of two things, depending on your **off hand**:

| Off hand | Result |
|---|---|
| Anything but a Life Support Jar | The head comes off and the body stays standing as a **host**: "Cow is now a host body". It is raised to a quarter of its health if it was lower. |
| An empty Life Support Jar (basic, Compact, Reinforced or Executive, big enough for the head) | The head does not fly off: it arcs from the neck into the jar in your hand. You keep the **head** in the jar, and the body falls (normal drops). A creature that is all head goes into the jar whole and leaves nothing. The head remembers which jar it went into. See [Jarred heads](#jarred-heads). |

![A size-4 slime sawn whole into an Executive Life Support Jar, reduced on intake to 35%, and set down on its plinth: the green cube fills the glass under a band of red intake tape, the plinth's bowl and spoon at its front corner](docs/images/slime_executive_intake.png)

Every creature the saw cuts is put on file: see [Staff files](#staff-files-pay-and-lanyards).

A jar in your main hand does not count. If the creature somehow survives the cut (a totem, Resistance, a claim), you
keep your jar and hear "Cow pulled through. Weaken it further and try again."

A host has no mind of its own. It stands where it was cut, fights nobody, never despawns (not even a monster on
Peaceful), and is drawn without its head, under re-modelling resource packs such as Fresh Animations too. (The head
that flies off is the creature's own model head; under such a pack it may be the plain vanilla one.)

### Boarding and getting off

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

![A jar climbs onto a headless cow's neck: the cow braces under it and a brass collar twists home round the jar's base](docs/images/seat.gif)

*A jar seating on a host: as a jar, **Use** the host.*
- Hosted, you have no hands. **Use** on anything else gets "A host has no hands for that. Get down first." (on another
  host: "One body at a time. Get down from this one first."). **Swap** and **Drive** get "Not from up here. Get down
  first."

### Host fittings

<img src="docs/images/horse_tq_before.gif" width="420" alt="0.8.3: a hosted horse walking, seen from three-quarters: the jar sits on a flat collar over where its head was">
<img src="docs/images/horse_tq_after.gif" width="420" alt="0.8.4: the same walk: the jar rides a riveted leather and brass yoke up the horse&#x27;s neck and nods with it">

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
hosts](#downsized-heads-on-hosts)).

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

<img src="docs/images/chicken_tq_before.gif" width="420" alt="0.8.3: a hosted chicken walking with the full-size jar on a flat collar where its head was">
<img src="docs/images/chicken_tq_after.gif" width="420" alt="0.8.4: the chicken walks under the full-size jar, carried on a brass tray held up by struts from its back">
<img src="docs/images/pair_warden_before.gif" width="420" alt="0.8.3: a hosted warden walking, its jar floating half a block over its shoulders">
<img src="docs/images/pair_warden_after.gif" width="420" alt="0.8.4: the jar sits down on the warden&#x27;s shoulders in a dark sculk seal with claws gripping round it">
<img src="docs/images/after_phantom_fly.gif" width="420" alt="A hosted phantom flying and banking, its jar strapped flat on its back between the wings">

### Lookout Necks and Shell Mounts

**The ghasts.** The Aerial Survey Division's view is that a ghast can see everything except its own top, and a jar on
its top can see nothing but ghast. So a ghast gets no plinth. The Division straps a steel turret down over the crown and
raises a three-length brass **Lookout Neck** from it, which hangs the jar out past the brow in a lantern cage, so the head
can see what the ghast is crying at. The neck nods with the float a joint at a time, trails in flight and swings out on
a turn; the lantern takes most of it back, and the jar rides level. In first person you look out of the lantern; your
third-person camera sits just behind it, so what you see of yourself is mostly neck. With Vanilla Backport, the happy
ghast gets the **Rideshare issue**: shorter, hi-vis orange with reflector bands, mounted ahead of the passenger seats,
because passengers must be able to see who is driving. Its harness and goggles stay where they were. The head stays
its own size on both.

<img src="docs/images/ghast_before.gif" width="420" alt="0.8.3: a hosted ghast turning and flying, a small jar sitting on its crown">
<img src="docs/images/ghast_after.gif" width="420" alt="0.8.4: the same flight: the jar hangs in a lantern at the end of a curved, jointed brass neck rising from the ghast&#x27;s crown, and swings out on the turn">

**The nautilus** (with Vanilla Backport) can be fitted two ways, and you pick per species:

- **The Shell Mount**, the default. Marine Division takes the head out of the shell and fits a **Jet Bellows** in its
  place, pumping on the head's old schedule. The jar rides the crown in a brass **Crown Cradle** strapped down the coil,
  with a siphon hose up the back. A nautilus is already a head in a shell; the company kept the shell.
- **The Mouth Mount.** The jar rides a sled in the shell's opening, where the head used to be.

The zombie nautilus is fitted the same way. The choice changes only how the jar looks, and only for you: where you
ride, what you see from and where you can be hit stay with the Shell Mount. A downsized head gets the same choice in
its own size.

<img src="docs/images/pair_after_swim.gif" width="480" alt="Underwater beside a glass wall: a nautilus host swims along with its jar standing in a brass cradle strapped down its shell">

**The client options** open from the mods list: Head in a Jar's **Config** button, every option named and explained in
English or Portuguese. **Host fittings...** opens the nautilus's page: Nautilus and Zombie nautilus, each Shell or
Mouth. In the client file they are `hostFit.nautilus` and `hostFit.zombie_nautilus` (see
[Configuration](#configuration)).

### Steering

![A jar riding a headless cow across a field, seen from a few blocks behind and above, ground and sky in frame](docs/images/ride.gif)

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

![Seen from the side, a jar riding a headless bat climbs past a row of log posts, flies on, then sinks to the grass and sits there as the bat flies off](docs/images/fly.gif)

*On a flier: hold **Jump** to climb, hold **Sneak** to come down and off.*

### The Neural Handshake

![From behind a jar on a headless enderman: a cyan ring closes on a white circle in the upper part of the screen, with the handshake's caption under it](docs/images/handshake.gif)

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

### Sync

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

### Freshness and rot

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

![A Body Locker letting a headless body step out in front of it](docs/images/body_locker.gif)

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

### The host HUD

While hosted, the top left of the screen shows the host's name, a red health bar, a green freshness bar ("Fresh 87%"),
a purple sync bar ("Sync 40%"), and a line for each ability the body really has: green with its key once it is open
("R: Teleport", with your key), grey with the sync it opens at until then ("Teleport (further): 75% sync"). A second
ability of the same kind as the first is called "(further)". A body with none says "No abilities in this body". A
Utility Shell shows no freshness, and says "NO CHARGE: recharge at a Charging Dock" when your jar is flat. The panel is
no wider than a third of the screen; a long line wraps. With Jade installed, looking at a host shows its freshness,
sync and abilities (see [Other mods](#other-mods)).

### Abilities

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
one dig in 10 also turns up a **Personnel Record (Fragment)** (see [The Employee Handbook](#the-employee-handbook)).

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

| Mod | Creature | Ability (50%) | Secondary (75%) | Traits | Rot |
|---|---|---|---|---|---|
| Aether | Flying Cow | – | – | flight | |
| Aether | Moa | Hover, 6 s | Sprint, 10 s | slow fall, no fall damage | |
| Aether | Phyg | – | – | flight | |
| Brazil Legends | Capelobo | Pounce (5 damage), 3 s | – | night vision | |
| Brazil Legends | Headless Mule | 1 fireball, 2 s | Sprint, 10 s | fire immune; needs no saw | never |
| Brazil Legends | Mapinguari | Roar, 10 s | Charge (8 damage), 6 s | knockback immune | |
| Brazil Legends | Saci Pererê | Teleport (8 blocks), 3 s | – | no fall damage | |
| Friends & Foes | Copper Golem | – | – | – | never |
| Friends & Foes | Tuff Golem | – | – | knockback immune | never |
| Friends & Foes | Wildfire | 3 fireballs, 2 s | – | fire immune, slow fall; blazes leave you alone | |
| Mowzie's Mobs | Foliaath | Pounce (6 damage), 2 s | – | knockback immune | 1%/min |
| Mowzie's Mobs | Grottol | Charge (4 damage), 4 s | – | knockback immune | never |
| Mutant Monsters | Mutant Creeper | Explode (bigger), 10 s | Pounce (6 damage), 3 s | – | |
| Mutant Monsters | Mutant Enderman | Teleport (32 blocks), 2 s | Toss, 3 s | endermen leave you alone | |
| Mutant Monsters | Mutant Skeleton | 5 arrows, 2 s | – | skeletons leave you alone | |
| Mutant Monsters | Mutant Zombie | Roar, 8 s | Toss, 3 s | knockback immune; zombies leave you alone | |
| Naturalist | Alligator | Pounce (7 damage), 3 s | – | water breathing | |
| Naturalist | Bear | Roar, 10 s | – | – | |
| Naturalist | Elephant | Toss, 3 s | Charge (6 damage), 5 s | knockback immune | |
| Naturalist | Giraffe | Sprint, 10 s | – | – | |
| Naturalist | Komodo Dragon | Pounce (5 damage), 3 s | – | – | |
| Naturalist | Lion | Pounce (6 damage), 2 s | Roar, 10 s | – | |
| Naturalist | Rhino | Charge (8 damage), 3 s | – | knockback immune | |
| Naturalist | Tiger | Pounce (6 damage), 2 s | – | night vision | |
| OreSpawn | Baryonyx | Pounce (6 damage), 3 s | – | water breathing | |
| OreSpawn | Cryolophosaurus | Charge (6 damage), 3 s | – | – | |
| OreSpawn | Emperor Scorpion | Pounce (8 damage), 3 s | – | knockback immune | |
| OreSpawn | Mothra | – | – | flight, slow fall | |
| OreSpawn | Spider Robot | Web Shot, 3 s | – | climbs, no fall damage | never |
| OreSpawn | T-Rex | Roar (8 blocks), 8 s | Charge (10 damage), 5 s | knockback immune | |
| Plants & Zombies | Chomper | Pounce (8 damage), 3 s | – | – | 1%/min |
| Plants & Zombies | Gargantuar | Toss, 3 s | Roar, 10 s | knockback immune | |
| Plants & Zombies | Peashooter | 1 arrow, 1 s | – | – | 1%/min |
| Plants & Zombies | Sunflower | – | – | – | 1%/min |
| Bumblezone | Beehemoth | – | – | flight, slow fall; bees leave you alone | |
| Twilight Forest | Boar | Charge (3 damage), 3 s | – | – | |
| Twilight Forest | Deer | Sprint, 10 s | – | no fall damage | |
| Twilight Forest | Minotaur | Charge (8 damage), 4 s | – | minotaurs leave you alone | |
| Twilight Forest | Skeleton Druid | Splash, 5 s | – | druids leave you alone | |
| Twilight Forest | Troll | Toss, 3 s | – | knockback immune | |
| Twilight Forest | Yeti | Toss, 3 s | Roar, 10 s | – | |

</details>

### The headless chicken

![A headless chicken runs and flaps across a small farmyard past a pond and the hay, stops for a breath, then sets off again](docs/images/headless_chicken.gif)

A chicken sawn without a jar does not stand still: it runs in tight, flapping circles round the spot where it was cut,
hopping every half second and stopping for breath every six, and never goes more than **12 blocks** from that spot. It
goes round ponds, lava and drops of more than a block; knocked further out, it heads straight back. DOLORES has a word,
every time: "DOLORES: It will be fine. Probably." It stops while someone rides it (and starts again two seconds after),
on a lead, in a boat or on a Treadmill, and it still lays its eggs. A chicken host from before 0.6.3 runs round where it
stands. The server value `bodies.headlessChicken` turns the running off. Watching one run for 10 seconds, within 16
blocks, earns the hidden advancement **Running Around Like a Headless Chicken**.

### The Corporate Wellness Treadmill

![The company gym: a headless cow, chicken, horse and spider walk in place on Treadmills in a row against a brick wall, under two Safety Placards showing "A HEALTHY BODY IS A PRODUCTIVE BODY"](docs/images/company_gym.gif)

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

### The Headless Mule

The Headless Mule from Brazil Legends never had a head, so it needs no saw: as a **jar**, **Use** it and you are aboard.
It never rots, is fire immune once synced, throws fireballs and sprints. Riding one earns **Mula-sem-cabeça**.

## Utility Shells

![From behind, a jar in a Spider Walker walks up to a stone wall, climbs straight up it and walks on across the top](docs/images/spider_walker_climb.gif)

*A Spider Walker climbing: walk into the wall.*

Since 0.7.2 the Spider Walker's legs find their own footing: each foot reaches for the block under it, up a wall and
down a stair, and each pad lands with a metal thump.

<img src="docs/images/spider_walker_legs.gif" width="420" alt="Side by side, the same Spider Walker run before (left) and after (right): it walks up to a stone wall, climbs its face and over the top, and goes down a flight of stone steps onto a stone floor; on the left the legs swing in a fixed rhythm whatever is under them, on the right each foot reaches for the block beneath it, the legs fold up the wall and step down the stairs one by one">

Robot bodies for a jar, for when a cow will not do. A shell needs no saw and no handshake, never rots, and counts as
fully synced from the start. It runs on your jar's charge.

| | **Lunk** | **Rover** | **Spider Walker** |
|---|---|---|---|
| Recipe (shaped) | Servo, Iron Block, Servo / Iron Block, Collar Cam, Iron Block / Iron Block, –, Iron Block | –, Collar Cam, – / Surgical Steel Ingot, Chest, Surgical Steel Ingot / Servo, –, Servo | String, Collar Cam, String / Servo, Surgical Steel Ingot, Servo / String, Surgical Steel Ingot, String |
| Chassis item | **Lunk Chassis** | **Rover Chassis** | **Spider Walker Chassis** |
| Health | 66 (33 hearts) | 33 (16.5 hearts) | 33 (16.5 hearts) |
| Attack | 9.9 | 2.2 | 4.4 |
| Speed | about 4.4 blocks/s | about 9 blocks/s | about 7 blocks/s |
| Steps up | 1 block | 1.5 blocks | 1 block |
| **Ability** | Toss: lifts the creature you look at (within 4 blocks) overhead and throws it into the air, every 1.5 s | Sprint: Speed III for 5 s, every 10 s | Web Shot, up to 16 blocks, every 3 s |
| Extras | not knocked back | 9-slot cargo hold | climbs walls, never takes fall damage |

None of them has a **Secondary**.

- **Set up:** **Use** the chassis on the ground. The shell stands there facing you.
- **Get in:** as a **jar** (or **carrying your head**), **Use** it. **Get out:** **Sneak**. The Rover and the Spider
  Walker put you down behind them, or to the right, left or front when behind is blocked. The Lunk turns and lifts you
  down in front of it, or behind, right or left.
- **The Lunk's toss:** the fists close on what you look at, hold it overhead, and throw it up and a little forward. The
  toss itself does no harm; the landing is the creature's business. It takes a player only if they trust you
  (teammates count): "... has not authorised handling. Ask them to trust you." Anything up to 1.5 blocks wide and 2 tall
  is held first; anything bigger is thrown without the courtesy. Refused, its arms come up and drop: "Nothing there to aim at. Look at
  a target."
- **The Rover's sprint:** the motor revs, the bell rings and it gallops. The Rover limps when your jar is nearly flat.
- **The Spider Walker's web:** aimed at a creature if one is in reach, otherwise at the block you look at. The web lands
  a moment after the spit and melts after 10 seconds. "No room for a web there. Aim at open air."
- **The Rover's hold:** **Sneak** and **Use** the Rover, in any form, to open its 9 slots. Shells have no owner, so
  anyone can open anyone's Rover. The other two say "Only the Rover has a cargo hold".
- **Charge:** a shell takes **3 FE a tick** from your jar on top of the jar's own upkeep, so a basic jar lasts about 17
  minutes, a Reinforced about 42 and an Executive about 83. Out of charge, the shell stops: "NO CHARGE: recharge at a
  Charging Dock", and abilities get "The jar is out of charge. Recharge at a Charging Dock."
- **Crashes:** drive into a wall at more than 6 blocks a second and the jar takes one knock (one integrity, never the
  last one): sparks at the front, a clang, and "Crash! Rover met a wall. The jar took one knock." The next crash counts
  only after 2 seconds. The Rover and the Spider Walker are fast enough for this; the Lunk is not, unless something
  speeds it up.
- **Dents:** a shell remembers where its last eight blows came from and dents on the side hit most, a stage further at
  three quarters, half and a quarter of its health, as a mecha does; whole again, it forgets them. A 0.5.1 game on a
  0.5.2 server, or a 0.5.2 game on a 0.5.1 server, sees its shells clean.
- Shells cannot drown, do not despawn and stand still when empty. Leads, Embalming Fluid and Neural Lace do not work on
  them ("A machine has no nerves to lace. Neural Lace is for flesh.").
- A shell cannot be folded back into its chassis. Destroyed, it plays out its last moments, then drops 2 Servos, 3
  Surgical Steel Ingots and whatever was in its hold.

![From behind and to one side, a jar on a Rover drives off down a stone road past a row of log posts](docs/images/rover_sprint.gif)

*The Rover's sprint: **Ability**.*

![From behind, a jar in a Lunk lifts a pig overhead in its fists and throws it high into the air](docs/images/lunk_toss.gif)

*The Lunk's toss: look at a creature within 4 blocks and press **Ability**.*

## Jarred heads

![A placed jarred villager head in its jar turning to follow a player who walks past behind it, comes round beside it and rings it; it answers over the jar: "Hrm. Is that a jar?"](docs/images/jarred_head.gif)

*A placed jarred head turning to watch a player walk past.*

Saw a creature with an empty Life Support Jar in your **off hand** and you keep its head: a **Jarred Head**, named for
its owner ("Jarred Villager Head"). It keeps everything the creature was.

- **Place it:** **Use** it on any surface, with hands (not as a bare jar). It needs nothing under it. It stands in its
  jar on a small plinth with a push bell, facing you, and the head turns to look at the nearest player within 6 blocks.
- **Use the placed head** (a jar can do this): a jarred villager opens its usual trading screen with all its trades
  (the bell rings), keeps the uses and experience you give it, nods at each trade, and restocks if 10 minutes have
  passed since it last did. If someone else is trading, it shakes its head: "This head is with another customer. Come
  back shortly." Any other head rings its bell and answers (see
  [Heads at work](#heads-at-work-the-bell-lunch-and-desk-jobs)); a head of a creature from another mod with no lines of
  its own still says "A jarred Cow head. It looks at you."
- **Break it** to get the item back with everything in it, mid-trade included, its bowl's broth too. A head with an
  employer can be broken only by its employer or someone they trust: "Bessie reports to Steve. Ask them to trust you."
- **Every creature's head is drawn** in its jar at its own size, floating in the saline (the jar is kept fuller than a
  player's own). Since 0.8.4 a small head is no longer enlarged to fill its jar: a chicken's head is the size of a
  chicken's head. A big head is not drawn smaller either:
  - **The Overflow Bell.** A head too big for its jar's glass stands in a steel-framed glass bell on the jar's base, one
    block across (a piglin's, a goat's) or one and a half (a ravager's, a sniffer's, a witch's), with the jar's valve on
    its lid. The saw says so: "Exceeds standard enclosure. Overflow Bell fitted, at no cost to the company." Jade and the
    tooltip say it too, and the head's item shows its bell.
  - **Reduced on intake.** A head too big for any bell (a ghast's, a happy ghast's, an elder guardian's, a guardian's, a
    warden's, a giant's, a strider's, a camel's, or a slime's or magma cube's of size 4) is taken down at the saw to a
    standard jar's glass, and it goes on file: "Head exceeds every enclosure in stores. Reduced on intake to 15%." Its jar
    wears red intake tape, Jade and the tooltip give the figure, and now and then it mentions it: "I came in bigger than
    this." It is final: the Life Support Cradle will not rehydrate it and the Downsizing Tank will not take it. A giant's
    head cut before 0.8.4 is reduced by the same rule, "before records began".

  The creatures that are all head (a slime, a shulker, a bee) are drawn whole, a ghast as its face, a goat with its head raised and horns swept back. A head in a Compact Jar is drawn in the Compact Jar's shape; the Life Support, Reinforced
  and Executive jars look alike. Its tooltip says which jar it is in ("In a Reinforced Life Support Jar").
- A **downsized** head (see [Downsizing](#downsizing)) stands in its Reduced Jar on a plinth no bigger than the jar, 60%
  of its old size, and Jade says "Downsized: 60%".

<img src="docs/images/heads_1to1.png" width="600" alt="Eleven small heads (chicken, bat, allay, frog, cat, bee, silverfish, parrot, rabbit, endermite, tadpole) on desks, each in a Compact Jar and a Life Support Jar, each its own size">
- **Sneak** and **Use** the placed head with an empty hand to open its file card (see below). A plain **Use** does what
  it always did.
- Only villagers trade. Fed, a head does a desk job (see [Heads at work](#heads-at-work-the-bell-lunch-and-desk-jobs)),
  and at a station it has other work: see [Board of Directors](#board-of-directors-heads-at-work).

## Staff files, pay and lanyards

*"We do not lose staff. We occasionally misplace them."*

![Turning from the grass onto a placed cow head in its jar: Jade shows "Jarred Head", "Title: Canteen Supervisor", "No. 0001 · Livestock · Dev's staff", "Bessie (Cow)", "Morale: Content", "Lunch: 0 mB" and "Not on lunch. It looks at you." to its employer](docs/images/jade_staff.gif)

The first time the company touches a creature (a syringe or any sampling tool, the Leech Jar or the Hemo-Syringe, the
saw, placing a jarred head, fitting one to a station, putting down a Utility Shell) it gets a **staff number** and a
**Personnel File**: its number (four digits, then five after 9999), a name HR gives it from a pool in your language, its
species and department (Livestock, Field Office, Logistics, Security, Night Shift, Facilities, Accounts, Legal, Sales,
Marine Division, Demolitions, Senior Management; heads at a Cerebral Array sit on The Board; Utility Shells come from
the Temp Agency; creatures from other mods are General Staff), its employer, the day it joined, and its last eight
history lines ("Sampled day 3.", "Jarred day 5.", "Put on the payroll by Steve day 6."). The first time one of yours is
numbered, DOLORES writes: "Staff No. 0001 (Cow) has been entered in the register. We do not lose staff. We
occasionally misplace them."

- **Who employs it:** whoever sawed it (head or host), placed its head, fitted it to a station or put the shell down.
  A creature that was only sampled works for nobody. Heads and hosts from worlds before 0.6.0 are put on file the first
  time they load, with "Registered retroactively"; a Turret Pedestal's owner employs its head, everyone else's is
  "on file" until it is fitted or paid again. Nothing about how a Turret, Array, Mount or Socket works changes.
- **Jade** shows anyone "No. 0012 · Livestock · Steve's staff" (or "Employer: on file") on a creature, a placed head
  or a station; the name, "Bessie (Cow)", only to the employer and players they trust.
- **Hatched on site:** a sniffer egg that hatches inside one of your Time Clock sites (see [The
  workforce](#the-workforce)) hatches onto the register: the snifflet has a number and a file at once, "Hatched on site,
  day 12.", with whoever set the egg down as its employer, and is on **Work Experience** ("No. 0042 · Field Office ·
  Work Experience" on Jade) until it grows up, 40 minutes later. The Lanyard still refuses it as a baby. Hired within a
  day of growing up, it starts as an Associate: "Work Experience complete, day 15. Joined as an Associate." An egg
  brushed out of a warm ocean ruin says "Excavated. Provenance: before records began." The first of those to hatch on a
  site in a world is **Staff No. 0000**: "Joined: before records began. Previous employer: unknown." HR did not issue
  the number and never issues it again; when it dies its employer is told "There was only ever one." Advancement
  **Before Records Began**.
- **Hydrated on site** (with Vanilla Backport): a ghastling from a dried ghast made of a staff member's tears, or out
  of a Life Support Cradle, is on file at once, on Work Experience ("Hydrated day 14, from the tears of Gerald
  (Ghast)."), its employer whoever set it down; a dried ghast with no donor only on its placer's site, as an egg. With
  no player in sight it shadows the nearest grown creature it can see; if that is your worker with a Job Card, after
  half its childhood it has learnt the job ("Shadowed Bessie (Cow), Farming. Grown up day 9."), and hired within a day
  of growing up it joins as an Associate and keeps it (**Graduate Scheme**). Jade: "Graduate. Shadowing Bessie (Cow).
  Not on the payroll." Zombies and golems are never shadowed.
- **The file card:** **Sneak** and **Use** a placed head with an empty main hand (whatever is in your other hand): its
  number, name, species, department, employer, the day it joined, morale, wage, jar, genes and history. Its employer, or
  someone they trust, can rename it there (16 characters; the name lives in the file and is never a name tag, so it
  never stops the saw). Anyone else: "Bessie reports to Steve. Ask them to trust you."

![From 10 blocks, two players' staff side by side: on the left a Turret Pedestal and two paid plinth heads (bowls at their front corners) wearing blue badges, on the right two more and a Turret wearing red ones](docs/images/badges_teams.gif)

- **Pay:** a placed head is a **trophy** until someone pays it by hand. **Use** its wage on it (wheat for a cow, a
  carrot for a pig, rotten flesh for a zombie; the card says which) and it is on the payroll: "Bessie is on the
  payroll. Wages at dawn, from a chest beside it." The payer is its employer. From then on, at each dawn it takes one
  wage from a chest, barrel or anything that holds items touching its plinth: paid, a clink and a green sparkle;
  unpaid, a sigh and a grey puff, and the first time ever, DOLORES: "Payroll was short this morning. Bessie noticed.
  Bessie will remember." A head that was away (unloaded) for days takes one wage when it comes back, never more. Paying
  twice in a day: "It was paid today." The wrong wage: "Bessie is paid in Wheat. HR has the paperwork." Creatures that
  want nothing (a slime, a ghast) count as paid and cannot be hired by hand: "A Slime draws no wage. HR files it as a
  trophy." A trophy never takes anything from a chest beside it.
- **Scrip** (with Vanilla Backport): Noggin & Sons Scrip, four from Paper and a copper nugget, is a wage that is not a
  wage ("Accepted at the company store. There is no company store."). A head whose wage is missing from the chest
  beside it, or a worker whose wage is missing from the Pay Drawer, takes one Scrip at dawn instead: it counts as paid,
  but costs 3 morale where a wage gives 10. On the third dawn running it asks, in its own noise, "Where is the company
  store?" A copper golem paid in Scrip gets its 10 anyway: "It is paid in copper either way. It has not noticed."
  Scrip by hand is refused ("Scrip goes in the drawer. Even HR will not hand it over in person."), and so is Scrip for
  the union (see [Strikes](#strikes)). Eight staff paid in Scrip on one dawn: **Truck System**.
<img src="docs/images/copper-scrip.gif" width="480" alt="Dawn by the Time Clock: a cow and copper golems on staff, no wage in the Pay Drawer; &quot;Paid in Scrip.&quot; floats over the cow and &quot;Paid in Scrip. It is paid in copper either way. It has not noticed.&quot; over a copper golem, the lines stacked clear of each other">
- **Villager heads** are never paid by hand: an emerald in hand still trades. A villager head, or a creature that
  wants no wage, is hired by lunch instead (see [Heads at work](#heads-at-work-the-bell-lunch-and-desk-jobs)).
- **Morale**, for heads on the payroll: they start at 50, gain 10 for each paid dawn (to 100) and lose 15 for each
  unpaid one. 75 and over is **Engaged** (the head tips up a little and bobs more), 40 to 74 **Content**, under 40
  **Disengaged** (it sags and turns a little away from you); under 15 at two dawns running it files a **Grievance**
  (see [Grievances](#grievances)). Morale changes how a fed head works (see [Heads at work](#heads-at-work-the-bell-lunch-and-desk-jobs)).
  An Employee Mount's villager shows a band read from
  its pay record (paid today and yesterday Engaged, paid today Content, unpaid one or two days Disengaged, three or more
  Grievance); nothing about the Mount changes. The server value `staff.morale` turns morale off.
- **The copper workforce** moves morale too (with Vanilla Backport), for living staff and heads alike: paid in Scrip
  -3 at dawn instead of +10; rust-proofed with honeycomb +10, once (an axe takes the wax off, -10, or scrapes a stage,
  -5); the Poppy Commendation on a copper golem's antenna +5 a dawn; each wild copper golem that moved things within 8
  blocks since yesterday -2 at dawn, 4 at most (server value `staff.automationMorale`); and the site's Mascot: Crunch
  Week -2 a dawn, Wellness Week +2, the Employee of the Month +5 and everyone else -1 (see [The
  Mascot](#the-mascot)). In Uniform is +2 a dawn, with no other mod (see [The Hard Hat](#the-hard-hat)).
- **Lanyards:** a head on the payroll, and every Turret Pedestal, Employee Mount, Neural Socket and Cerebral Array with
  a head in it, wears a small badge in its employer's scoreboard team colour, or the company's teal. The client value
  `lanyards` hides them.
- **Leaving:** when a host or a Utility Shell with an employer dies, the employer (only) gets one line in chat, or at
  their next login: "[Exit Interview] Bessie (Cow), Livestock, 12 days: 'Moo.' Reason for leaving: fell from a high
  place." The reasons: a fall, lava (or fire), drowning, an explosion, "management" (killed by its employer), the name
  of whatever killed it, "natural wastage" (a host that rotted away) or "a workplace incident". A **Condolence Card**
  drops where it happened: "HR is sorry for your loss of Bessie. The desk will be cleared by Tuesday." In lava or the
  void it is lost with everything else. A host farm sends a line for every host that rots away. A copper golem on staff
  that turns into a statue has not died: it has retired (see [Retirement and the
  pension](#retirement-and-the-pension)).

## Heads at work: the bell, lunch and desk jobs

*"Every member of staff has a title. Some of them have a head to go with it."*

![Walking along a row of placed heads on a stone ledge and ringing each with an empty hand: a chicken, a cow, a creeper, a blaze and a ghast in turn say a line over the jar ("Moo. Is there a canteen?", "Fwoosh. I run hot. It is in my appraisal.", the ghast "Ooooooh. It is a snug fit."), the same line on the action bar, and Jade at the top right gives each one's title: Timekeeper, Canteen Supervisor, Demolition (Probationary), Heating, Grief Counsellor](docs/images/heads_rung.gif)

*A row of staff rung in turn: each nods, says its line over the jar and on your action bar, and Jade gives its title.*

- **A title:** every placed head has a job title, on its tooltip, on Jade and on its file card: a cow is the Canteen
  Supervisor, a ghast the Grief Counsellor, a happy ghast the Chief Happiness Officer, a snow golem the Cold Room, a
  phantom the Sleep Auditor; a villager's title is its profession.
- **The bell:** **Use** a placed head with an empty hand. The bell on its plinth rings, the head looks up and nods, and
  it says a line in its own noise with HR's translation, over the jar for 5 seconds for everyone within 16 blocks (each
  in their own language) and on your action bar: "Moo." (HR translates: "Is there a canteen?"). Every species has two
  to four lines and never says the same one twice running; a second ring within a second is ignored. Anyone may ring
  anyone's head. A head that needed a Reinforced or Executive Jar says its noise and "It is a snug fit." the first time
  it is ever rung (once, wherever it is set down after); a sniffer head with a Talent Scout report to give gives that
  first, and says it at a later ring.
- **Lunch:** the plinth has a bowl on its front corner. **Use** a Nutrient Broth Bucket on the plinth: the bowl fills
  (1,000 mB) and the empty bucket comes back. A head eats 1 mB every 72 ticks, so a bucket is three in-game days of
  lunch; a spoon taps the bowl about once a minute while it eats. The first lunch hires a trophy, its feeder the
  employer ("Bessie is on lunch. Lunch is employment. HR has the paperwork."), and earns **Lunch Is Served**. A hired
  head's bowl also takes broth by pipe, from any side but the top; a trophy's never does. A full bowl: "It has had
  lunch. It will eat again in 3.0 days." Another fluid: "Heads eat Nutrient Broth. Not Water Bucket." A paid Farmer on
  an Employee Mount facing the plinth halves what it eats.
- **Desk jobs:** a fed head does its job. Things used on a head go in this order: a sampling tool, a broth bucket, the
  species' desk item, a cake, then its wage. A desk item on a head that is not fed: "It does that on a full stomach. Use
  a Nutrient Broth Bucket on the plinth."; a daily one used twice: "It did that today. Come back tomorrow."

![A fed ghast head in its jar at dawn: "The Grief Counsellor has produced a tear. Nothing personal." appears over the jar, a Ghast Tear drops down the front of the plinth to its foot by the bowl, green sparkles of the dawn's pay rise, and the subtitles read "Ghast head weeps" and "Pay clinks into tray"](docs/images/ghast_tear.gif)

*The Grief Counsellor's first tear, at dawn.*

| Head | Desk job |
|---|---|
| Villager | Rung with an emerald in hand, reads its best offer aloud ("Best offer: Emerald x1 for Bread x4."); the trading screen opens as always. |
| Cow | Broth used by any bowl or Cerebral Array within 8 blocks lasts a tenth longer. |
| Sheep | Shears: one wool of its colour, once a day. A dye: its fleece takes the colour, for good. |
| Mooshroom | A bowl: stew, once a day; a brown one fed a small flower first gives that flower's suspicious stew. Shears: "It keeps its mushrooms. They are load-bearing." |
| Chicken | Clucks every in-game hour (heard 16 blocks off) and lays a feather at dawn. |
| Cat | Creepers keep 6 blocks away and phantoms break off their swoop within 16, as from a live cat. At dawn, if its employer slept, a morning gift from the cat's own list. |
| Blaze | Furnaces, smokers and blast furnaces touching the plinth cook a quarter faster; one blaze per furnace counts. Dislikes rain and water. |
| Ghast | A Ghast Tear at dawn (two when Disengaged). Wails once a night, heard far off. Each tear carries the Counsellor's number and name, "Ghast Tear (Grief Counsellor No. 0042)", and a paper tag; with Vanilla Backport a dried ghast crafted from them remembers its donor, and the dawn after the ghastling grows up the Counsellor gains 15: "Ooooooh." (HR translates: "Is that mine? It looks like me. It looks happy."). Within 8 of a fed Chief Happiness Officer it cries one tear, never two: "The Grief Counsellor still cries. It cries less." |
| Happy Ghast (Vanilla Backport) | **The Chief Happiness Officer.** Staff within 8 gain 2 at dawn. A snowball on it, once a day, with a Disengaged or aggrieved head within 8: it throws the snowball at the gloomiest one's jar, which is Content again (40) and its grievance over: "The Chief Happiness Officer has spoken to Sandra. Sandra is fine now. Please do not ask how." With nobody gloomy, the snowball is its wage. Its own morale never falls under 40 ("It refuses to be disengaged. HR has tried."), and its glass fogs from inside every 3 seconds. |
| Snow Golem | **The Cold Room.** A snowball at dawn into a container touching the plinth ("One snowball, filed in the cold store."), two where it snows, none where a snow golem melts ("It is melting. Slowly. Professionally."). |
| Copper Golem (Vanilla Backport) | **The Records Clerk.** Every 30 seconds it takes up to 16 of the first stack in a copper chest touching its plinth and puts them in a container touching the plinth that already holds that item, else an empty one, never a copper chest; the item flies across on a little arc and the head turns to watch it go. Rung with a stack in hand it counts that item in everything it touches ("Logged: 41 Paper."); unfed or empty-handed it rings by its age, "Tink." to "Clonk.". It goes green in its jar, a stage every 21 to 23 days: honeycomb waxes it, an axe scrapes a stage back. Fully green it is "Retired in place.": it neither files nor counts and makes 10 FE/t at a Cerebral Array, until an axe brings it back ("Scraped. It is filing again. It had plans."). Its first filing for you earns **Paper Trail**. |
| Piglin | A gold ingot: it inspects it for 6 seconds, then one vanilla barter. Outside the Nether, off a Nether block (netherrack, nylium, soul sand or soil, blackstone, basalt), a fed piglin head turns into a zombified piglin's after 15 seconds, for good; you are warned as you feed it. With Vanilla Backport, fed and hired, it is also **the Petty Cash Tin**: it guards every copper chest within 8 blocks, and anyone its employer does not trust who opens one glows for 5 seconds and goes in its log ("Accounts has two eyes and no body. Both eyes are on you.", **Petty Cash**); rung, it reads back the newest entry ("Logged: Steve opened the tin at 14:02.") and strikes it off. It keeps the last eight. |
| Allay | Use any item on it: it takes one (another swaps, the old one back to you). Every 30 seconds it calls one dropped item of that kind within 16 blocks into a container touching the plinth. |
| Frog | Croaks a minute before rain or a thunderstorm: "Frog head croaks: rain is due within the minute." |
| Squid | A glass bottle: an Ink Sac, once a day; the bottle stays in your hand. |
| Goat | Rung while it still has a horn, it rams its glass and a Goat Horn of its kind drops: twice, ever. A screaming goat screams at 3 a.m. |
| Sniffer | **The Head Gardener.** On a plinth standing on dirt, grass, moss or mud, a seed from the sniffer's own list at dawn: into a container touching the plinth, else planted on empty farmland within 4 blocks ("It planted it. Facilities did not ask."), else by the bowl. Everything it finds says "Found by" it. Seven Engaged dawns in a row: a Snort Pottery Sherd ("It found a photograph of its grandmother."). **The Talent Scout.** Every 30 seconds it turns to the nearest creature within 16 your Directory has no stamp for; rung, it reports ("Unfiled: Fox, 10 blocks north."), and at dawn it files a shortlist with the Directory's hint. A creature it pointed at, hired within 5 minutes, starts at 60 morale. |
| Iron Golem | Villager heads on staff within 16 gain 2 morale at dawn. On its first ring of the day it hands you a poppy. |
| Evoker | Every 30 seconds turns one blue sheep, or blue sheep head, within 8 blocks red. |
| Warden | The Noise Log: hears every vibration within 16 blocks as a sculk sensor does (wool blocks it) and turns to the last. Rung, it shushes and reads its last five ("Logged: 3 steps, 1 opening."). More than 20 in a minute costs it 5 morale; at a Grievance it shrieks once and gives Darkness for 10 seconds to every player within 16 (server value `heads.wardenDarkness`). |
| Zombie | Bangs on a door within 4 blocks of the plinth when a player comes within 4 of the door, at most once per player in 30 seconds. Smokes in daylight under open sky (no harm done) and dislikes it. |

- **Morale does work** for a fed head on staff: **Engaged** heads do their timed work (a blaze's furnaces, a piglin's
  inspection) a fifth faster, **Disengaged** ones at half speed, and a Disengaged ghast cries two tears. A Disengaged
  head complains over its jar every two minutes in its own voice ("Moo." (HR translates: "I was promised dental.")),
  never in chat; the first time, DOLORES tells its employer. The server value `staff.complaints` silences them.
  With Vanilla Backport, one complaint in three from a head that can see a copper golem within 16 blocks of its desk is
  about automation: "They said the robots would not take the sorting jobs." (a zombie: "Braaains." (HR translates: "It
  has no brain and it has my job.")). A copper golem's own head says "I do not even get a chest. I get a copper
  chest." and "I am talking to the union. It is mostly cows."
- **What moves morale** for a placed head on staff, at dawn: fed +5 (never above 60 from lunch alone); on lunch with an
  empty bowl -5 (never below 30 from hunger alone); a colleague of its department within 8 blocks +2; a ghastling it
  can see within 8 +1 ("A visitor. How lovely."; heads also turn to watch one go by); a rival within 4
  (villager and zombie villager, pillager or vindicator; skeleton and wolf; piglin and wither skeleton; creeper and cat
  or ocelot; spider and armadillo; with Vanilla Backport, copper golem and allay) -5; something its species dislikes
  -5 (rain for a bee or an enderman, thunder for a panda, open sky for a zombie, skeleton or phantom, a hot biome for a
  polar bear, the Overworld for a strider, warped fungus within 8 for a hoglin). Any time: a cake used on it +40, once a day ("It is not hungry for cake."; on a station
  head "The Board does not eat cake. It takes broth."); a blood sample -10. Heads at stations stay Content.
- **Desk Dressing** moves it too, at dawn, for a placed head on staff (and, for plants, staff at a Time Clock). All the
  bonuses together give at most +5 a dawn ("Decor is capped at +5. The rest is just furniture."); the penalties always
  count in full.
  - **Family photo:** a decorated pot within 4 blocks with a pottery sherd of the head's own kind (Snort for a sniffer,
    Howl a wolf, Archer or Skull a skeleton, stray or bogged, Danger a creeper, Guster a breeze, Angler a fish, Friend a
    villager, Heart anyone): +3, one photo a head, and the head turns to look at it now and then. A Heartbreak sherd on
    the pot: -3, "Someone keeps a picture of their ex on the desk." A photo broken with a tool or a projectile (by
    hand, or with Silk Touch, it comes away whole) costs its head 10 at once: "Someone broke Bessie's photo. Bessie has
    noticed. Bessie will remember." Advancement **Family Values**.
  - **Office plants:** a potted plant within 4 blocks of a head or a Time Clock +2, a potted torchflower +4 instead ("An
    ancient specimen.", advancement **Green Fingers**), a potted dead bush -2 ("Facilities has been informed."). One
    good plant counts.
  - **The brush:** use a brush on a placed head on staff once a day: dust, a glint on the glass, one point of the
    brush's wear, "Dusted. It appreciates the attention." and +2 at the next dawn. Again the same day: "Already dusted
    today. Any more would be polishing." A trophy: "Dusted. Trophies appreciate nothing."
  - **The buttonhole:** a small flower on your own living Team Lead, once a day: it wears it on its badge until dawn,
    +5 ("Buttonhole for Bessie: Poppy. It has been told it looks nice."). Below Team Lead: "Buttonholes are for Team
    Leads. Bessie has been told to aspire."
  - **With Vanilla Backport:** a firefly bush within 8 of a Time Clock cheers its Night shift, +2 ("The night shift
    likes the fireflies. It is the only thing it likes."); a potted open eyeblossom within 2 of a head or 8 of a clock
    makes the staff it watches work 1.2 times as fast and costs them 3 ("It looked at me all night."); polished
    cinnabar, cinnabar bricks or chiseled cinnabar within 4 of a promoted head or a Team Lead +2 ("Befitting."); sulfur
    or potent sulfur within 4 -2 ("It smells of eggs."), but +2 for a sulfur cube ("It smells of home.").
- **On leave (the Archive)**, with Vanilla Backport: a Jarred Head put on a wooden shelf, by hand or by a powered
  shelf's hotbar swap, is on leave: no wage, no broth, no morale, nobody's colleague. "On leave: Cow. Ring again when it
  is back at its desk." It stands on the shelf as a small jar, its head dozing inside, with a manila tag under it that
  reads ON LEAVE when you come close. Taken down, it is back ("Cow is back from leave. It picks up where it left off.")
  and owes nothing for the days away; its file notes both days. A promoted head keeps its seat ("The Board would like
  it back."), a Records Clerk's copper does not age on a shelf, and broth on a shelf with heads is refused ("Heads on
  leave do not take lunch. HR checked."). Nine heads on three shelves side by side: **Extended Leave**.
<img src="docs/images/copper_on_leave.png" width="600" alt="Three oak shelves with five small jarred heads standing on them, a manila tag under each">
- **Goodbyes:** a member of staff broken off its plinth, or taken out of a Turret Pedestal, says goodbye where it stood:
  "Clearing my desk." (a zombie: "Braaains." (HR translates: "I'll see myself out.")).
- The server value `heads.deskJobs` turns desk jobs off (titles, bells and lunch stay).

## Mecha Division

A jar on its own is a modest career. A jar in a mecha is senior management. You build a mecha from a **frame** and
**modules** at the **Assembly Gantry**, climb into the cockpit as a jar, and the mecha does the walking, the lifting
and, where necessary, the restructuring. Every frame has a move of its own on **Drive**.

![All eleven standing on the grass in three ranks, fronts to the camera: at the back the Executive, Colossus and Wheelhouse; in the middle the Kite, Skitter, Chimera and Bulwark; in front the Spider Walker, Rover, Lunk and Hopper](docs/images/mecha_row.png)

*The eight frames and the three shells.*

### The Assembly Gantry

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

**Use** the Gantry to open its screen:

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

![The Assembly Gantry screen: a Bulwark frame, its modules in the slots, the Assemble, Take apart and Repair buttons, 775/800 kg and the Stride slider](docs/images/gantry.png)

![From the front-right, a Bulwark unfolds itself on the Assembly Gantry's turntable while the Gantry's arm reaches in to weld each part home; the turntable turns it round and it stands finished, the arm standing off beside it](docs/images/gantry_build.gif)

*Assemble: the frame builds itself on the pad while the arm welds each module home.*

![From the front-right, a Colossus builds itself on the Assembly Gantry; the arm's upper arm and forearm slide out on steel as thick as the arm until its head stands at the Colossus's chest and shoulders, welding each part home as it lands; then the turntable turns the frame round for its last shoulder module and the arm folds back](docs/images/gantry_colossus.gif)

*For a Colossus or an Executive the arm telescopes to reach their shoulders.*

### Your first mecha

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

### Getting in and out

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

### Piloting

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


### Each frame's own move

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

![From behind and to one side, a Hopper crouches on its springs, leaps high into the air and lands further on in a puff of dust](docs/images/hopper_pogo.gif)

*Hopper: hold **Drive** to crouch, let go to leap.*

![From behind, a Bulwark lifts a cow overhead between its fists, walks on with it and throws it](docs/images/bulwark_lift.gif)

*Bulwark: **Drive** lifts what stands in front of it; **Drive** again throws it.*

![From behind, a Colossus kneels into Siege, its knee spades biting into the grass with a spray of dirt, then stands up again](docs/images/colossus_siege.gif)

*Colossus: **Drive** from a standstill kneels into Siege; **Drive** again stands it up.*

![From behind, an Executive plays its premium jingle, tugging at its lapels, the Gene Port vials beside its cockpit](docs/images/executive_jingle.gif)

*Executive: **Drive** plays the premium jingle.*

![From behind, a Wheelhouse drives down a stone road with backfires popping, knocks a cow aside off its buffer beam and runs on](docs/images/wheelhouse_rush_hour.gif)

*Wheelhouse: **Drive** on a road for Rush Hour.*

![From behind, a Skitter fires its striped safety line at a stone beam overhead, reels itself up and hangs under it](docs/images/skitter_dragline.gif)

*Skitter: **Drive** at a block within 24 fires the line; hold it to reel in.*

![From the side, a Kite beats its wings and lifts off beside a sheep, takes it up under its hips in its talons, and sets it down again a little further on](docs/images/kite_talon_lift.gif)

*Kite: in flight, low over a creature, **Drive** picks it up; **Drive** again drops it.*

![From the side, a Chimera punches a chicken, which flashes red, then raises its arm to its face and gulps](docs/images/chimera_graft.gif)

*Chimera: hit a creature with an arm, then **Drive** within 5 seconds.*

### Arms at work

![From behind and to one side, a Hopper raises its arm and a thin copper beam runs from the lance's tip to a cow, which catches fire; the beam cuts out and the cow burns on](docs/images/plasma_lance.gif)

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

### Power, heat and mass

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

### Damage and repair

- **Dents.** Every machine keeps a note of where its last eight blows landed. At three quarters, half and a quarter of
  its health the panels on the side it was hit from most buckle a stage further; a side that took two of those blows
  besides is one stage behind. A machine not hit since it was last whole shows none, whatever its health (one parked
  before this policy came in starts with a clean record). **Repair** at the Gantry knocks them out as the plates go on,
  and the record is closed once the machine is whole. Cosmetic damage is not covered by the warranty.
- Damage shows otherwise too: below half health sparks spit from the seams; below a quarter the hull smokes, every blow
  crackles, and a walking frame limps at its usual speed: the leg on the side it was hit from more drags its toe and
  plants flat and late, the hips roll onto it and the arm on that side hangs. A flat battery limps too, slowly. The
  Skitter keeps its trot (its feet find the ground by themselves) and the Wheelhouse has no legs to favour.

![From the front, a Bulwark dented along its left flank limps towards you, its left boot dragging and its left arm hanging](docs/images/limp.gif)
- A hit aimed at the pilot lands on the mecha. A pilot cannot hurt their own mecha. Falls of up to 6 blocks do nothing.
- **Wrecked** (0 health in one go): the Golden Parachute fires (below) and the glass takes one knock (never the last
  one): "Hopper wrecked, you're clear. Glass N/M." (your glass, now and at most). The
  machine collapses on its face, then a small blast that breaks no blocks and spares whoever was aboard. Each module has
  an even chance to drop; otherwise it drops as one Mecha Plating. The Cargo Hold drops everything. The frame is lost.
- **Repair:** **Repair** at the Gantry (20 health a plate), Mecha Plating **Used** on your own mecha (20 health; "Nothing
  to patch. The plating can wait." when whole; a pilot has no hands for it), the **Welding Torch**, the **Hemo-Syringe**,
  or a **Medical Injector** in a Chimera.

### The Golden Parachute

When a hit leaves a piloted mecha under 10% health, or wrecks it, the company's severance package deploys. The eject
klaxon sounds, the frame's restraint is blown open (the Hopper's hoop, the Bulwark's jar clamps, the Wheelhouse's ring,
the floor of the Kite's lantern) and the jar is fired up and back, clear of the machine (away from the wall, if it was
climbing one; a Kite in flight drops it out of its lantern instead). A gold canopy snaps open and the jar drifts down under it, held up until it lands: "GOLDEN PARACHUTE
DEPLOYED". With less than three blocks of air overhead the canopy tangles ("Golden Parachute tangled: no room overhead to
open. Brace for landing."), and on too short a drop it has no time to open ("Golden Parachute tangled: too little air to
open it. Brace for landing."). Every parachute comes with a letter, even when the machine survives: "Noggin & Sons regrets the loss of your Hopper at x,
y, z. Your Severance Form is in the post." (for the other frames, "your Bulwark Frame" and so on). The mecha
stays behind, empty.

![From the side, a Hopper takes a last hit and flashes red; the jar is fired up out of its hoop, a gold canopy opens over it, and it drifts down to land beside the empty machine](docs/images/golden_parachute.gif)

*The Golden Parachute fires by itself when a hit leaves a piloted mecha under 10% health.*

### Passengers and the Cargo Hold

- **Seats:** the Wheelhouse has 2, a **Passenger Pod** adds 1. A player in **body** or **linked** form **Uses** a piloted
  mecha to take a seat ("No free seat. Wait for one to empty." when full) and leaves with **Sneak**. A jar cannot take a
  passenger seat. Passengers who log out are set down.
- **Cargo Hold:** 27 slots. Open it with **Swap** from the cockpit, or **Sneak** and **Use** a parked mecha from outside
  (owner or trusted). Drills, saws, scoops, the Harvester and the Hemo-Syringe put their haul in it; cores, the Rivet
  Gun, the Medical Injector, the Welding Torch and the Chimera's Graft take their supplies from it. Plasma Pellets and
  Bio-Gel **Used** on a mecha are refused: "Fuel goes in the Cargo Hold. Sneak-use the mecha to open it." Without one
  fitted: "No Cargo Hold fitted. Fit one at the Assembly Gantry."

### Trust

A mecha belongs to whoever assembled it. The owner, the players they trust with `/headoffice trust add <player>`, and
the owner's teammates (while the owner is online) may pilot it, open its hold, patch it with plating, inject it, rename
it with a Name Tag, and take it apart or repair it at a Gantry. Nobody else's Tractor Beam can pick it up. A lead does
not go on a machine. A mecha's lifts, landings and rams, its Tractor Beam and its Grapple Hook move another player only
if that player trusts the pilot (`/headoffice trust add`) or is on the pilot's team.

### Gene Ports

The Chimera has 3 Gene Ports, the Executive 4, and a **Bio-Integration Port** adds 1 to any frame. A player with hands
(**body** or **linked**, or a jar with a Manipulator Arm) **Uses** a Serum on the mecha from outside. Each port takes one
serum of load up to 8; blood type never matters, though a serum can still mutate or curdle. The bottle comes back. "This mecha has no Gene Port. Fit a
Bio-Integration Port at the Gantry."; "No room for another serum"; "Too heavy for this body: a host takes 6, a Gene
Port 8." Genes work at full strength in a mecha,
and Draconic Wings let any mecha fly (a host takes them but does not fly; a body cannot carry them, load 6). Fire the
active ones with **Sneak** + **Ability** and **Sneak** + **Secondary** (or the keys alone when no utility is fitted). Taking the mecha apart keeps the serums on the
frame. A Chimera's Graft adds a gene for a minute without using a port.

### Frames

Speed is against a player walking (1.0 = walking pace). Slots are Legs / Back / Core / Torso / Arm / Sensor.

| Frame | Health | Armour | Battery | Load / dry mass | Speed | Heat cap / cooling a tick | Slots | **Drive** | Also |
|---|---|---|---|---|---|---|---|---|---|
| **Hopper** | 60 | 6 | 100 kFE | 350 / 150 kg | 1.3 | 400 / 3 | 1/1/1/2/2/1 | Pogo Protocol | the first mecha |
| **Bulwark** | 140 | 12 | 300 kFE | 800 / 320 kg | 1.1 | 800 / 5 | 1/2/1/3/2/2 | Heavy Lifting | |
| **Chimera** | 120 | 8 | 200 kFE | 700 / 220 kg | 1.2 | 700 / 6 | 1/1/1/3/2/1 | Graft | 3 Gene Ports; Medical Injector repairs it |
| **Wheelhouse** | 90 | 10 | 300 kFE | 1000 / 300 kg | 2.4 on built ground, 0.8 off-road | 600 / 4 | 0/2/1/2/1/1 | Rush Hour | drives without legs; 2 passenger seats; cannot jump, so no Rocket Pack or Glider Wings, and Jump Jets fire only once it is already in the air (off a ledge) |
| **Skitter** | 100 | 10 | 200 kFE | 600 / 260 kg | 1.2 | 600 / 4 | 0/1/1/2/1/2 | Dragline | walks without legs, climbs walls and clings to them; one arm |
| **Kite** | 70 | 6 | 250 kFE | 280 / 120 kg | 1.2, much faster flying | 500 / 6 | 1/0/1/1/2/1 | Talon Lift | flies by holding **Jump** (40 FE and 2 heat a tick aloft), no fall damage; walks without legs, so its Legs slot takes any Legs module; cannot fly overloaded; no Back slot |
| **Colossus** | 300 | 18 | 1,000 kFE | 1800 / 700 kg | 0.9 | 1600 / 8 | 1/2/2/5/4/2 | Siege | 2 arms and 2 shoulder hardpoints; too big for a nether portal |
| **Executive** | 360 | 20 | 2,000 kFE | 2000 / 750 kg | 1.0 | 2000 / 10 | 1/2/2/5/4/2 | premium jingle | the Colossus, more so; 4 Gene Ports; too big for a nether portal |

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

### Modules

58 modules in six kinds. Every module stacks to 1 and is made on a crafting table. Its tooltip gives what it does, its
slot and its mass, and its slider setting if it has one. FE costs are per use unless marked "a tick"; "standing" costs
are paid every tick while piloted. Every module shows on the machine where it is fitted.

![From behind and to one side, a Bulwark with every slot filled walks off and swings an arm up](docs/images/full_loadout.gif)

*A Bulwark with every slot filled.*

<details>
<summary>All 58 mecha modules</summary>

**Legs.** A frame built on legs (Hopper, Bulwark, Chimera, Colossus, Executive) has one Legs slot, and it must hold one
that walks. The Kite walks on its own, so the modules here that do not walk fit only a Kite.

| Module | Mass | Recipe | What it does | Key | Slider |
|---|---|---|---|---|---|
| **Hydraulic Legs** | 60 kg | 2 Servo, 4 Mecha Plating | Walks. | – | Stride: 60% to 140% speed |
| **Spring Heels** | 20 kg | 2 Piston, 2 Slime Block | Jumps higher. Kite only, and a Kite with charge takes off instead of jumping, so they work only on a flat battery. | **Jump** | Tension: how high |
| **Anchor Clamps** | 30 kg | 2 Anvil, 2 Mecha Plating | Grip the ground: no knock-back while it stands; no fall damage. Kite only. | – | none |
| **Aqua Fins** | 15 kg | 2 Prismarine Shard, 2 Mecha Plating | Twice as fast in water; climbs out at the bank. Kite only. | – | none |
| **Sprint Servos** | 25 kg | 2 Redstone, 1 Servo | Up to 80% faster while there is power; 15 FE a tick while moving. Kite only. | – | Boost: how much faster |
| **Stilts** | 35 kg | 2 Mecha Plating, 4 Iron Bars | Walks; steps up two blocks. | – | none |
| **Arachnid Legs** | 90 kg | 4 String, 2 Servo, 1 Mecha Plating | Walks; walks up walls while powered (12 FE a tick on a wall). No fall damage while climbing. | – | none |
| **Hover Skirt** | 50 kg | 3 Mecha Plating, 2 Phantom Membrane | Walks; floats over ground, water and lava. No fall damage. Standing 30 FE and 2 heat a tick. | – | Altitude: 0.5 to 2 blocks |
| **Lava Treads** | 40 kg | 2 Magma Block, 1 Mecha Plating | Walks; rises out of lava and puts out its own fire (20 FE and 3 heat a tick on lava, on top of the lava's own heat). | – | none |

**Back**

| Module | Mass | Recipe | What it does | Key | Slider |
|---|---|---|---|---|---|
| **Jump Jets** | 45 kg | 2 Fire Charge, 2 Blast Furnace, 1 Synapse Chip | A burst upward. Three per landing, 600 FE and 15 heat each. "Jets spent. They refill when you land." | **Jump** in mid-air | Thrust: how high each burst lifts |
| **Rocket Pack** | 110 kg | 2 Blaze Rod, 1 Synapse Chip, 2 Fire Charge | Flight while its thrust beats the mecha's mass: climbs, or sinks slowly while falling. 120 to 300 FE and 6 heat a tick while climbing. | hold **Jump** | Thrust: 200 to 800 kg |
| **Glider Wings** | 40 kg | 2 Phantom Membrane, 1 Mecha Plating | Glide where you look while falling. No fall damage while gliding. Works on a flat battery. | hold **Jump** | none |
| **Cargo Hold** | 80 kg | 5 Mecha Plating, 1 Chest | 27 slots; see *Passengers and the Cargo Hold*. | **Swap** | none |
| **Passenger Pod** | 120 kg | 3 Glass, 2 Mecha Plating, 1 White Wool | One passenger seat for a player in **body** or **linked** form. | – | none |
| **Radiator Fins** | 30 kg | 3 Iron Bars, 3 Mecha Plating | Sheds 4 more heat a tick; the fins open when it runs hot. | – | none |
| **Battery Rack** | 70 kg | 3 Leyden Jar, 3 Mecha Plating | +125 kFE battery. | – | none |
| **Ender Satchel** | 15 kg | 2 Mecha Plating, 1 Ender Chest | Utility: opens your ender chest. 2,000 FE. | **Ability** | none |
| **Smoke Mortar** | 35 kg | 1 Campfire, 2 Mecha Plating, 1 Dispenser | Utility: a smoke cloud 8 blocks across where you aim (up to 24 blocks), 10 seconds. Blinds what is inside; mobs in it lose their target. 2,000 FE, 10 heat. | **Ability** | none |
| **Missile Pod** | 90 kg | 3 Firework Rocket, 2 Mecha Plating, 1 Synapse Chip | Utility: four homing **Micro-Missiles** (fewer if the charge runs out), shared in turn between what you aim at (up to 48 blocks) and the nearest hostiles within 32; with no target they fly straight. 4 to 12 damage a hit and a small blast that breaks no blocks. 4,000 FE each. | **Ability** | Warhead: damage, and 10 to 30 heat a missile |

**Core**

| Module | Mass | Recipe | What it does | Key | Slider |
|---|---|---|---|---|---|
| **Galvanic Stack** | 25 kg | 1 Galvanic Pile, 1 Mecha Plating | 10 FE a tick, always, parked too. | – | none |
| **Combustion Kernel** | 60 kg | 4 Mecha Plating, 1 Blast Furnace, 1 Neuro-Copper Wire | Burns furnace fuel from the Cargo Hold: up to 80 FE (and 0.2 heat) a tick (a coal is 16,000 FE). Keeps burning while parked, full or not. | – | none |
| **Bio-Reactor Core** | 50 kg | 4 Mecha Plating, 1 Bio-Gel, 1 Smoker | Eats from the Cargo Hold: Bio-Gel 20,000 FE, a Plasma Vial 10,000, food 2,000 a point of hunger. Up to 60 FE and 2 heat a tick. | – | none |
| **Capacitor Bank** | 50 kg | 3 Leyden Jar, 2 Mecha Plating, 1 Synapse Chip | +500 kFE battery. | – | none |
| **Fusion Bottle** | 140 kg | 2 Tinted Glass, 1 Nether Star, 2 Mecha Plating, 1 Beacon | Burns Plasma Pellets from the Cargo Hold or your inventory, 1,000,000 FE each. Very hot. | – | Output: 150 to 600 FE and 3.75 to 15 heat a tick |

**Torso**

| Module | Mass | Recipe | What it does | Key | Slider |
|---|---|---|---|---|---|
| **Mecha Armour Plating** | 60 kg | 5 Mecha Plating, 1 Iron Block | Takes 10 to 30% off every hit. | – | Thickness: how much |
| **Thorn Plating** | 50 kg | 2 Cactus, 1 Mecha Plating | A melee attacker takes 30% of the hit back. | – | none |
| **Fire Suppression** | 25 kg | 2 Water Bucket, 1 Mecha Plating | Mecha cannot burn; mecha and pilot are put out. | – | none |
| **Life Support Recycler** | 20 kg | 2 Saline Recycler, 1 Mecha Plating | While powered, keeps the pilot's saline and charge full and mends the jar's glass one point every 30 seconds. Standing 10 FE a tick. | – | none |
| **Signal Booster** | 15 kg | 1 Relay Mast, 2 Mecha Plating, 1 Synapse Chip | A Relay Mast that walks: with charge in it, your head reaches the mecha within your goggles' range and the mecha reaches your body within 96 blocks, for you and those you trust. Standing 20 FE a tick. | – | none |
| **Solar Skin** | 20 kg | 3 Daylight Detector, 3 Mecha Plating | 15 FE a tick by day under open sky. | – | none |
| **Coolant Loop** | 45 kg | 2 Packed Ice, 1 Mecha Plating | Sheds 6 more heat a tick. | – | none |
| **Reactive Armour** | 70 kg | 2 TNT, 1 Mecha Plating | Takes 40% off explosions and projectiles, 6 charges; one comes back every 30 seconds for 5,000 FE. | – | none |
| **Energy Shield** | 40 kg | 2 Amethyst Shard, 3 Mecha Plating, 1 Synapse Chip | Takes part of each hit on the battery instead, 1,000 FE (and 1 heat) a point of damage, while the battery lasts. Standing 40 FE and 4 heat a tick. | – | Strength: 25 to 100% of the hit |
| **Medical Injector** | 30 kg | 2 Bio-Gel, 1 Syringe, 3 Mecha Plating | Once a second, each player aboard under the threshold gets 4 health for 1 Bio-Gel (Cargo Hold or your inventory). A hurt Chimera mends 1 health a second, 20 health a Bio-Gel. | – | Threshold: 0 to 100% health |
| **Stealth Field** | 30 kg | 2 Eye of Ender, 3 Mecha Plating, 1 Synapse Chip | Mobs more than 4 blocks off lose track of you. Any arm drops it for 3 seconds. Standing 200 FE and 8 heat a tick. | – | none |
| **Tesla Coil** | 60 kg | 1 Tesla Node, 1 Mecha Plating | Once a second, arcs hit up to 3 nearby hostiles (10 heat when it does). 100 to 400 FE a tick while piloted. | – | Voltage: reach 3 to 6 blocks, 2 to 6 damage |
| **Workbench** | 10 kg | 1 Crafting Table, 1 Mecha Plating | Utility: a crafting grid. Free. | **Ability** | none |
| **Bio-Integration Port** | 40 kg | 2 Bio-Gel, 1 Injection Rig, 2 Mecha Plating, 1 Synapse Chip | One Gene Port on any frame; the battery holds 20% less. | – | none |

**Arms.** Fitted to an arm slot, or on a Colossus or Executive a shoulder hardpoint, which fires with the arm below it
(the Riot Shield works only on an arm). **Attack** works the left, **Use** the right. "Nothing in reach. Aim at
something." and "That arm is still cycling. One moment." apply throughout.

| Module | Mass | Recipe | What it does | Key | Slider |
|---|---|---|---|---|---|
| **Drill Arm** | 70 kg | 3 Diamond, 1 Iron Block, 1 Servo | Mines the block within 6 as an iron pickaxe would, 50 FE and 1 heat a block, into the Cargo Hold if fitted. "This ground is protected. Dig somewhere else." Never a suspicious block: "That is a find. Brush it where it lies." | hold | Torque: speed; from 50% a 3x3 head at half speed |
| **Chainsaw Arm** | 60 kg | 3 Iron Ingot, 2 Shears, 1 Servo | On a creature within 4: 8 damage, 40 FE. Held on a log for under a second: fells the whole tree (up to 128 logs), 40 FE and 0.5 heat a log. "The chainsaw wants a creature or a log. Aim at one." | press, hold | none |
| **Hydraulic Fist** | 90 kg | 5 Piston, 1 Servo | On a creature within 4.5: 10 to 22 damage and knockback. 300 to 1,500 FE, up to 4 heat. Once every 0.6 seconds. | press | Force: damage, knockback and cost |
| **Grapple Hook** | 30 kg | 2 Tripwire Hook, 1 Servo | A creature within 32 is yanked to you; otherwise you are pulled to the block you aim at. 800 FE a throw, hit or miss, once a second. A player is yanked only if they trust you (teammates count); otherwise the hook stays put and costs nothing: "... has not authorised handling. Ask them to trust you." | press | none |
| **Tractor Beam** | 50 kg | 1 Telekinesis Module, 1 Servo | Grab a creature or a loose block within 24, hold to carry it, let go to drop it. 80 FE a tick. "The beam won't take that. It isn't yours to move." A suspicious block: "That is evidence. Brush it where it lies." A player is taken only if they trust you (teammates count): "... has not authorised handling. Ask them to trust you." | press, hold | none |
| **Rivet Gun** | 45 kg | 2 Iron Ingot, 1 Crossbow, 1 Servo | Five rivets a second, one Iron Nugget (Cargo Hold or inventory), 30 FE and 0.5 heat each. "Out of rivets. Carry iron nuggets." | hold | none |
| **Riot Shield** | 80 kg | 5 Mecha Plating, 1 Shield | Hits from the front do a fifth of their damage. | hold | none |
| **Manipulator Hand** | 30 kg | 3 Iron Ingot, 1 Servo | Uses your selected hotbar item like a hand on a block within 6 or in the air; a creature within 6 is hit with it. 50 FE. | press | none |
| **Excavator Scoop** | 80 kg | 4 Iron Shovel, 1 Servo | Digs 3x3 of dirt, sand and gravel at a time, 20 FE a block, into the Cargo Hold if fitted. Suspicious sand and gravel are left standing: "Skipped 2 suspicious blocks. Those are for a brush." | hold | none |
| **Flamethrower** | 50 kg | 2 Blaze Powder, 1 Fire Charge, 1 Servo | A cone of fire 7 blocks long. Sets creatures alight for 4 seconds, 1 fire damage a hit. 60 FE and 8 heat a tick. | hold | Spread: narrow to wide cone |
| **Arc Cannon** | 85 kg | 2 Lightning Rod, 1 Tesla Node, 1 Servo | A bolt to the first creature within 16 that jumps on to up to three hostiles nearby. 6,000 FE, 25 heat. "That arm needs 6 kFE. Recharge at the Assembly Gantry." | press | Charge: 8 to 16 damage, 0.5 to 2 seconds between shots |
| **Hemo-Syringe** | 25 kg | 1 Precision Syringe, 1 Servo | On a creature within 4: 4 damage, the frame mends a tenth of it, and a Blood Sample (quality up to 80, less from a hurt, poisoned or burning creature) goes to the Cargo Hold or your inventory. 20 FE. "Players don't give blood here. Aim at a creature." Like the hand syringes it does not get through the thick hide of a boss, the Elder Guardian or the Warden: "Its hide is too thick: use a Leviathan Needle". A bloodless creature is not jabbed either; the line names the tool it takes, "Wrong tool for this creature. Use the Oil Tap." for an iron golem. | press | none |
| **Harvester** | 10 kg | 3 Iron Hoe, 1 Servo | Picks and replants every ripe crop in a 5x5 around where you aim, 10 FE a crop. "Nothing ripe there. Come back at harvest." | press | none |
| **Welding Torch** | 30 kg | 1 Blaze Rod, 1 Flint and Steel, 1 Servo | Mends the mecha you aim at within 5, or your own, 2 health a second; one Mecha Plating from the Cargo Hold per 20 health. 80 FE and 6 heat a tick. | hold | none |
| **Plasma Lance** | 120 kg | 2 End Rod, 1 Plasma Pellet, 1 Servo | A beam 32 blocks long. 1 damage a hit and sets the target alight for 3 seconds. 600 FE and 15 heat a tick. | hold | none |

**Sensors**

| Module | Mass | Recipe | What it does | Key | Slider |
|---|---|---|---|---|---|
| **Night Optics** | 5 kg | 1 Lens, 1 Golden Carrot, 1 Servo | Night vision for the pilot while powered. 2 FE a tick. | – | none |
| **Bio-Scanner** | 5 kg | 1 Lens, 1 Synapse Chip | Reads out the creature under your crosshair on the HUD: "Cow: 8 / 10 health, Warm blood". 1 FE a tick. | – | none |
| **Thermal Imaging** | 8 kg | 1 Lens, 1 Glow Ink Sac, 1 Servo | Living things within 32 blocks glow, for everyone who can see them. 10 FE and 1 heat a tick. | – | none |
| **Ore Scanner** | 12 kg | 1 Lens, 1 Compass, 1 Block of Redstone | Utility: marks ores around you for 5 seconds, for your eyes only. 4,000 FE per 8 blocks of radius, 6 heat. | **Ability** | Radius: 8 to 24 blocks |
| **Target Lock** | 5 kg | 1 Lens, 1 Synapse Chip, 1 Redstone | While powered, your aim drifts onto a hostile within 24 blocks near the crosshair. 2 FE a tick. | – | none |

</details>

A utility that cannot pay: "Missile Pod needs 4 kFE. Charge it at the Assembly Gantry."

Advancements in this division: **Facilities Request** (place an Assembly Gantry), **Corporate Ladder** (assemble a
mecha), **Corner Office** (climb into its cockpit), **Chairman of the Board** (build an Executive),
**Heavy Is the Head** (pilot a Colossus or an Executive), **Golden Parachute** (be thrown clear by it), **Frequent
Flyer** (30 seconds aloft in one Kite, all its flights counted together), **Chimera** (give a mecha five or more genes). Jade,
if installed, shows a mecha's charge, heat and mass, and any genes it carries.

---

## Genetics Department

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

### Collecting samples

Every sampling tool works the same way: **Use** it on a living creature, with your body on. You get a **Blood
Sample** named after the creature ("Blood Sample (Cow)"), and the tool loses one point of durability. A tool that
hurts deals 1 damage, but it **never takes a creature's last point of health**: no sample costs a specimen its life.
The draw takes a moment in your hand: the needle goes in, holds while it draws (a small wet plip, "Syringe draws"),
and comes back out.

| Tool | Recipe (shaped) | Draws from | Quality | Hurts | Gets through thick hide | Durability |
|---|---|---|---|---|---|---|
| **Syringe** | iron nugget over glass over a Surgical Steel Ingot | anything with blood | 30-60 | yes | no | 32 |
| **Precision Syringe** | a Lens between two gold nuggets, a Syringe under the Lens | anything with blood | 60-90 | no | no | 64 |
| **Leviathan Needle** | a Precision Syringe between two netherite scraps | anything with blood | 50-80 | yes | yes | 16 |
| **Marrow Drill** | Servo in a cross of three Surgical Steel Ingots, Neuro-Copper Wire below | marrow (skeletons, the Wither) | 40-80 | yes | yes | 64 |
| **Oil Tap** | a bucket between two Surgical Steel Ingots on a diagonal | oil (iron golems, shells, mecha) | 40-80 | no | yes | 64 |
| **Ecto Trap** | Surgical Steel Ingot over a soul lantern, four glass around | ecto (vex, allay, breeze, snow golem) | 40-80 | no | yes | 64 |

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

### Leech Jar

![A Leech Jar seen from the front, a cow behind it flashing red as a sample is drawn, the crank turning](docs/images/leech_jar.gif)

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

### Centrifuge

![A Centrifuge spinning, its four hangers swinging out under the striped canopy](docs/images/centrifuge.gif)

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
One in 20 is a creature Head Office has no record of: the giant from a desert, the illusioner from trail ruins, or
(in a world without Vanilla Backport's Mounts of Mayhem content) the zombie horse. The machine spins for whoever last
opened it, or for whoever brushed the fossil out when a hopper feeds it; every member of that team online earns
**Carbon Dated**. Fossils are for reading: the Body Printer will not print one, and a syringe at a Fossilised Sample
says "It gave blood a very long time ago."

### DNA Sequencer

![A DNA Sequencer ringing up bases: keys pressed one by one and the call flag changing colour](docs/images/dna_sequencer.gif)

*An auto-read: put a DNA Fraction in and press **Auto**.*

**DNA Sequencer:** four Surgical Steel Ingots, a Lens, two copper ingots, a Synapse Chip and redstone. A cash register,
two blocks tall. Holds 40,000 FE (up to 2,000 FE a tick).

Put a DNA Fraction in. There are two ways to read it, and each read uses up the fraction:

- **Auto.** Press **Auto**: it reads one fraction every 10 seconds for 4,000 FE at 60% accuracy, and keeps going while
  fractions arrive. Press **Auto** again to stop.
- **Call the bases yourself.** Twelve letters scroll across the screen. Call each in turn with the **A**, **C**,
  **G** and **T** buttons (the same letters on the keyboard work while the screen is open). When the twelfth is in,
  the read happens at once for 4,000 FE: accuracy 50%, plus 50% scaled by how many you called right. "Called 11 of 12
  bases". A jar fitted with a **Cortex Coprocessor** gets one miscall forgiven.

Each base read rings up on the register: its key goes down, the crank turns and the call flag shows the base, and the
receipt grows. A read you call tallies its tabs, right and wrong. At the end the receipt is torn off and the cash drawer
rings. Anyone watching sees the keys you strike in the screen.

**How the library grows.** Each read adds, to every gene the creature carries:

> quality x accuracy x 25% / the number of genes the creature carries

So an auto-read adds 15% of the sample's quality, a perfect call 25%. A quality-80 sample of a one-gene creature adds
12% per auto-read: three reads to a Draft. A two-gene creature (a bat, a cave spider) splits it. A gene stops at
100%. The screen shows the fraction's genes with your current percentage.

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

#### The Staff Directory

![The DNA Sequencer's Directory tab: "Staff Directory, 2 of 77 on file", rows of spawn eggs under Livestock, Field Office, Logistics, Security and Night Shift, the sampled cow and pig undimmed with their stamps; pointing at the blank Mooshroom and Sheep cells shows where they live, the jar they want, their blood, the tool and their genes at 0% read; scrolled down, the blank Stray cell says "Found near: snowy plains, ice spikes and frozen places. Any jar. Marrow Drill, not a syringe."](docs/images/staff_directory.gif)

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
**Headhunter**, and all 77 species on the books sampled earns **Complete Census**. The Directory belongs to your
scoreboard team, or to you alone, like the gene library. Species already in your library from before 0.6.2 start
stamped as sampled where the gene belongs to that species alone. A mecha's Bio-Scanner adds "Unfiled" to a creature
your team has never sampled.

### Gene Splicer

![A Gene Splicer at work: the wheel turning and the needle stitching](docs/images/gene_splicer.gif)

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

### Injecting

![An Injection Rig swinging its syringe arm out and back](docs/images/injection_rig.gif)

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

#### Departments

![A Gene Splicer's screen: the first row's department chip pressed again and again, the pointer resting on it; the title strip names each department with the start of its line ("Field Office: Out of the office...", "Logistics: Things go where...", "Legal: Fangs, contracts...", "Sales: Hrm.", "Marine Division: Our offshore..."), the chip's letters and colour change, the row picks that department's first gene (Bamboo Diet, Ender Blink, Golem Frame, Phantom Membrane, Spider Climb, Wither Ward, Phase, Hero's Blood, Dolphin Grace, Creeper Gland, Sonic Boom), and a note under the chip says "Press for the next department; the other button goes back."](docs/images/splicer_departments.gif)

*A row's department chip pressed through the departments: the title strip names each one.*

Ninety-four genes need sorting, so each Splicer row starts with a **department chip**: press it for the next
department that has a gene you can use (the other mouse button goes back), then **<** and **>** for that department's
genes. The title strip names the department while you point at its chip ("Legal: Fangs, contracts, axes.").
Point at a gene's name for its card: full name, department, load and stability, where it fits and, for the forty new
genes, what it does and what it costs. Point at **Stab** for the strand's named pairs and what the Splicer says about
each. A serum cassette shows each new gene's cost in grey ("Cost: you moo when hurt."). The first time you open a
Splicer, DOLORES writes: "The gene list is now sorted by department. HR sorted it. HR would like that noted."

### Gene Wash

**Gene Wash:** a milk bucket over two Plasma Vials with a glass bottle between them; makes two. Drink it with your
body on and every serum and mutation is gone: "Your genes are back to factory settings". A jar cannot drink: "A jar
has nothing to wash. Drink it with your body on." Hosts and mecha cannot be washed.

### Every creature carries a gene

![A Syringe jabbed into a cow: the toast "Advancement Made! An Apology to the Cow" and DOLORES's memo "Following a review, the cow has been found to carry genes after all. HR apologises to the cow."; the sample spins in a Centrifuge beside the cow; a DNA Sequencer reads its fraction ("Ruminant Gut 0%", "Reading...") and the next cow fraction shows "Ruminant Gut 8%"](docs/images/cow_gene.gif)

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

| Gene | Carried by | Kind | What it does | Cost | Load | Takes it |
|---|---|---|---|---|---|---|
| **Ruminant Gut** | cow | passive | Food fills a quarter more. Sneak and use grass, empty-handed, to graze. Wheat is lunch. A host on grass holds off rot. | you moo when hurt. | 1 | B H M |
| **Stew Glands** | mooshroom | passive | Small flowers are food, with their stew effect, most for three times as long. Sneak and use a bowl: stew, every 5 min. | stews fill half, and a wither rose withers you. | 2 | B H M |
| **Swine Appetite** | pig | passive | Rotten flesh, spider eyes, raw chicken, poisonous potatoes and pufferfish never make you sick. Rotten flesh fills 2 more. | you oink at every bite. | 1 | B H M |
| **Fleece** | sheep | passive | You grow a fleece in 5 min. Fleeced, your steps, landings and meals make no vibrations, and powder snow cannot freeze you. | fleeced, fire burns longer and 25% harder. | 2 | B H M |
| **Mountain Hooves** | goat | passive | You walk up full blocks (not while sneaking), falls of up to 7 blocks do not hurt, and you walk on powder snow. | hooves take no boots. | 2 | B H M |
| **Phase** | vex (Ecto Trap) | active | Active: dash 5 blocks along your look, through up to 2 blocks of wall, into open space. 6 s cooldown. Claims hold. | each phase takes 2 health from a host, 3% from a mecha. | 4 | H M |
| **Bamboo Diet** | panda | passive | Bamboo and sugar cane are food, eaten at once. Cake slices fill double. | you sit down to eat. | 1 | B H M |
| **Snow Pounce** | fox | active | Active: leap to the block you look at within 8. Creatures where you land take 3, are knocked back and slowed. 4 s cooldown. | by day under open sky, the cooldown is 8 s. | 3 | B H M |
| **Pollinator** | bee | passive | Crops and saplings you pass get a growth tick, each once a minute at most. Bees never anger at you. Honey fills 4 more. | 20% slower in the rain. | 2 | B H M |
| **Arctic Coat** | polar bear | passive | You never freeze. Slowness on you lasts half as long. You swim 30% faster. | heat and the Nether slow you and make you hungry. | 2 | B H M |
| **Roll Up** | armadillo | passive | Sneak still for a second and you curl up low: 60% less damage and no knockback. You shed a scute every 20 minutes. | curled, you cannot move, hit or use anything. | 3 | B H M |
| **Keen Nose** | sniffer | passive | Creatures whose gene you have not finished reading leave a scent only you see. Suspicious sand puffs. Sneak on grass for seeds. | you sneeze near flowers. | 1 | B H M |
| **Mimicry** | parrot | passive | Every 8 s, you imitate a hostile within 32 blocks that you cannot see. Out loud. A creeper's hiss, from behind the wall. | cookies poison you. | 1 | B H M |
| **Tongue** | frog | active | Active: lick what you look at within 8. Items and creatures up to chicken size come to you; a small slime is eaten. 2 s cooldown. | you croak when you jump. | 3 | B H M |
| **Tadpole Tail** | tadpole | passive | You swim 30% faster. | none. It is a tadpole. | 1 | B H M |
| **Puffer** | pufferfish | passive | A hostile within 2, or a melee hit, puffs you up for 3 s: 30% bigger, and what touches you is poisoned. Pufferfish is safe to eat. | puffed, you are 30% slower and cannot sprint. | 2 | B H M |
| **Spit Gland** | llama, trader llama | active | Active: spit at what you look at within 12: 1 damage, and a creature loses interest in you for 4 s, once in 12 s. 2 s cooldown. | stand in front of you for 5 s and get spat at. | 2 | B H M |
| **Dusk Draught** | wandering trader | passive | At dusk you turn invisible for 60 s. At night, the first hostile to target you in 2 min makes you vanish for 8 s. | at dawn you drink any milk you carry: every effect goes. | 2 | B H M |
| **Undeath** | zombie | passive | Harming heals you and Healing harms. Poison and Regeneration do nothing. Zombies, husks and drowned ignore you till you hit one. | bare-headed, daylight burns you. Smite hurts. | 3 | B H M |
| **Sun-Baked** | husk | passive | Daylight never burns you, Undeath or no Undeath. Your melee hits leave players hungry and creatures weakened. | 30 s in water slows you for a minute. | 2 | B H M |
| **Rehabilitated** | zombie villager | passive | Villagers give you the cured-zombie discount, as if you had cured them yourself. | golden apples sicken you. Hit a villager: suspended a day. | 2 | B H M |
| **Gilded Rot** | zombified piglin | passive | Golden swords and axes do 3 more to the undead and lose no durability on them. A zombified piglin you hit fights you alone. | gold armour wears out twice as fast. | 2 | B H M |
| **Rampage** | zoglin | passive | Each melee hit within 3 s of the last does 1 more, up to 3 more. Three quiet seconds end the streak. | on a streak you take 15% more damage and cannot sneak. | 3 | B H M |
| **Bowstring Arms** | skeleton (Marrow Drill) | passive | A bow draws fully in 0.7 s instead of 1, and your arrows do 1 more. | wild wolves hunt you. | 2 | B H M |
| **Rime Arrows** | stray (Marrow Drill) | passive | Your arrows, from a bow or a crossbow, slow what they hit for 5 s. | fire burns you 20% harder. | 2 | B H M |
| **Spore Arrows** | bogged (Marrow Drill) | passive | Your arrows, from a bow or a crossbow, poison what they hit for 4 s. | poison on you lasts 50% longer. | 2 | B H M |
| **Undertow Stride** | skeleton horse (Marrow Drill) | passive | You walk the seabed at land speed, jump off it and do not float. | you sink, and swim up half as fast. | 2 | B H M |
| **Snow Trail** | snow golem (Ecto Trap) | passive | You leave snow where you walk, wherever a snow golem would. Your snowballs do 2 and slow for 2 s. | you melt in hot places, the Nether and the rain. | 2 | B H M |
| **Gold Standard** | piglin | passive | Piglins treat you as if you wore gold. Golden carrots and golden apples give half as much again. | gold in sight on the ground slows you 10%. | 2 | B H M |
| **Brute Strength** | piglin brute | passive | Axes do 3 more, and Weakness does nothing to you. | piglins attack you, gold or no gold, and never barter. | 3 | B H M |
| **Breaking and Entering** | vindicator | passive | With an axe, wooden doors, trapdoors and fence gates break in one hit and drop. Axes do 1 more. Claims hold. | villagers will not trade while you hold an axe. | 2 | B H M |
| **Steady Aim** | pillager | passive | Crossbows load 40% faster. Bolts fly 25% faster, and so hit about a quarter harder. | bows draw 20% slower. | 2 | B H M |
| **Fang Line** | evoker | active | Active: a line of eight evoker fangs toward your aim within 12, 6 to each creature caught. Look down for a ring. 4 s cooldown. | blue sheep nearby turn red. Mecha: 15% of its heat limit. | 4 | H M |
| **Potion Tolerance** | witch | passive | Potions you drink last 50% longer. Harmful potions splashed on you last half as long. | milk does nothing for you. | 3 | B H M |
| **Bulldoze** | ravager | passive | Leaves, crops, saplings, bamboo, vines, flowers, sugar cane and cobwebs break as you walk into them. Claims hold. | you trample everything, your own farm included. | 4 | H M |
| **Weeping Glands** | ghast | passive | A Ghast Tear every 20 minutes: at a host's feet, or into a mecha's Cargo Hold. | it sobs every few minutes, and fogs a mecha's glass. | 4 | H M |
| **Pearl Digestion** | endermite | passive | An ender pearl you throw flies half as far again, does you no harm, and its cooldown is halved. | endermen attack you on sight. | 2 | B H M |
| **Levitation Bolt** | shulker | active | Active: a homing shulker bullet at what you aim at within 24: 4 damage and 3 s of Levitation. 3 s cooldown. | a mecha takes 10% of its heat limit a shot. | 4 | H M |
| **Stone Lungs** | silverfish | passive | You never suffocate inside blocks. Stone, deepslate and cobblestone mine 20% faster. | one stone block in a hundred lets out a silverfish. | 2 | B H M |
| **Fetch** | allay (Ecto Trap) | passive | Dropped items like the one in your off hand drift to you from 12 blocks, or to a note block played in the last 30 s. | near a playing jukebox, you dance instead of attacking. | 2 | B H M |

B = body, H = host, M = mecha.

</details>

<details><summary>The 2 genes from fossils (0.8.2)</summary>

Both come only from a fossil fraction (see [Centrifuge](#centrifuge)), weigh 4, and so fit only a host or a Gene Port.

| Gene | Carried by | Kind | What it does | Cost | Load | Takes it |
|---|---|---|---|---|---|---|
| **Big Boned** | giant | passive | +4 health and 30% more knockback resistance. The giant's, filed from a fossil. | 10% slower. Doors are a problem: you duck. | 4 | H M |
| **Mirror Image** | illusioner | active | Active: two images of you stand beside you for 5 s, and hostiles go for them. One touched is gone. 12 s cooldown. | when they go, you see double for a second. | 4 | H M |

The images are your body's size and pose; hostiles within 24 that were after you turn on them. Reading a giant's
fraction brings a memo: "Big Boned. Found in a desert well. HR does not know how it fitted."

</details>

<details><summary>The gene from the happy ghast (0.8.3)</summary>

With Vanilla Backport: sample a happy ghast, or spin a dried ghast in the Centrifuge. A Syringe on a ghastling draws
half a sample: "Small, and mostly air. Half a sample."

| Gene | Carried by | Kind | What it does | Cost | Load | Takes it |
|---|---|---|---|---|---|---|
| **Cloud Nine** | happy ghast | passive | In rain, snow or the cloud band, 1 health every 2 s in a mecha, every 3 s in a body or host. The happy ghast's. | you hum when it rains. It is the company jingle. You do not know the words. There are no words. | 3 | B H M |

Rain or snow counts where it falls on you under open sky; the cloud band is about y 192 to 196. You steam as it heals,
and a mecha's column of steam shows from far off. The hum comes every 20 seconds in its weather, each carrier on its
own note ("Someone hums the jingle"); the client option `geneQuirks` mutes other people's.

</details>

<details><summary>The genes from the copper golem (0.8.4)</summary>

With Vanilla Backport: sample a copper golem with the Oil Tap.

| Gene | Carried by | Kind | What it does | Cost | Load | Takes it |
|---|---|---|---|---|---|---|
| **Filing Instinct** | copper golem | passive | A pickup tops up a stack you carry; a new kind goes in a pocket, not the hotbar, while one is free. Body or host; in a mecha it does nothing. | you tink when you file. Everyone hears it. Nobody says anything. | 1 | B H |
| **Patina** | copper golem | passive | Each day unhurt, +1 armour*, up to +4; any damage starts it again. Lightning heals you 4 instead of hurting ("Logged as routine maintenance."). | you turn green. A shade a day. HR calls it seniority. | 2 | B H M |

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

### All genes

Numbers are at Complete, one copy, in a mecha. Bodies and hosts get 70% of the marked (*) numbers. B = body,
H = host, M = mecha. "Foreign blood" means a player body may reject it (30%) unless it has Hero's Blood.

<details><summary>The 38 genes before 0.6.2</summary>

| Gene | Carried by | Kind | What it does | Load | Takes it |
|---|---|---|---|---|---|
| **Spider Climb** | spider, cave spider | passive | climb walls; no fall damage while climbing | 2 | B H M |
| **Ender Blink** | enderman | active | teleport to the block you look at, up to 24 blocks; 3 s cooldown | 4 | H M |
| **Rabbit Spring** | rabbit | passive | jump strength +0.15* | 1 | B H M |
| **Strider Soles** | strider | passive | float up out of lava (no fire protection); foreign blood | 3 | B H M |
| **Phantom Membrane** | phantom, bat | passive | falling fast, hold **Sneak** to glide forward; no fall damage | 3 | B H M |
| **Dolphin Grace** | dolphin | passive | swim speed +100%* | 2 | B H M |
| **Equine Gait** | horse, camel, donkey, mule | passive | speed +15%* | 2 | B H M |
| **Breeze Updraft** | breeze (Ecto Trap) | active | fire a wind charge, 1.5 s cooldown; also no fall damage; foreign blood | 3 | B H M |
| **Gills** | squid, cod, salmon, drowned, tropical fish | passive | never run out of air underwater | 2 | B H M |
| **Golem Frame** | iron golem (Oil Tap) | passive | armour +4*, knockback resistance +50%*; foreign blood | 3 | B H M |
| **Turtle Shell** | turtle | passive | projectile damage -30% | 2 | B H M |
| **Blaze Core** | blaze, magma cube | passive | never burns, immune to fire; foreign blood | 3 | B H M |
| **Slime Body** | slime | passive | no fall damage; knocks back whoever hits you | 2 | B H M |
| **Wither Ward** | wither skeleton (Marrow Drill) | passive | immune to Wither; your hits wither for 3 s; foreign blood | 3 | B H M |
| **Cat Eyes** | cat, ocelot | passive | night vision (players) | 1 | B H M |
| **Glow Cells** | glow squid | passive | you give off light (level 10) | 1 | B H M |
| **Echolocation** | bat | passive | every 4 s, everything within 16 blocks glows for 3 s | 1 | B H M |
| **Venom Sac** | cave spider | passive | your hits poison for 4 s | 2 | B H M |
| **Pack Instinct** | wolf | passive | +1 damage per player or tame pet within 8 blocks, up to +3 | 2 | B H M |
| **Hoglin Tusks** | hoglin | passive | your hits toss the target up; foreign blood | 2 | B H M |
| **Guardian Eye** | guardian, elder guardian | active | laser at what you aim at within 16 blocks, 8* damage; 3 s cooldown | 4 | H M |
| **Creeper Gland** | creeper | passive | you explode when you die (no block damage) | 3 | B H M |
| **Axolotl Regrowth** | axolotl | passive | in water or rain, heal half a heart every 2 s | 2 | B H M |
| **Feather Bones** | chicken | passive | fall slowly, no fall damage | 1 | B H M |
| **Hero's Blood** | villager | passive | Hero of the Village (players); stops blood rejection; costs no stability | 1 | B H M |
| **Draconic Wings** | Ender Dragon | passive | a mecha carrying it can fly | 6 | H M |
| **Sonic Boom** | warden (Leviathan Needle) | active | sonic boom at what you aim at within 15 blocks, 10 damage; 15 s cooldown | 6 | H M |
| **Decay Aura** | wither (Marrow Drill) | active | fire a wither skull (2 s cooldown); hostiles within 6 blocks wither | 6 | H M |
| **Moa Wings** | moa (Aether) | passive | glide down slowly unless you **Sneak** | 3 | B H M |
| **Saci Whirl** | saci (Brazil Legends) | active | whirl 8 blocks along your look; 4 s cooldown | 3 | B H M |
| **Mule Fire** | headless mule (Brazil Legends) | passive | immune to fire; leave a fire trail that lights what follows you; foreign blood | 3 | B H M |
| **Frost Breath** | frostmaw (Mowzie's Mobs), iceologer (Friends & Foes) | active | freezing cone 9 blocks: 4* damage, slowness; 5 s cooldown | 4 | H M |
| **Mutant Might** | mutant zombie, mutant skeleton (Mutant Monsters) | passive | attack damage +3*, more knockback; foreign blood | 3 | B H M |
| **Pachyderm Hide** | elephant, rhino, hippo (Naturalist) | passive | armour +3*, knockback resistance +30%* | 2 | B H M |
| **Photosynthesis** | sunflower, marigold (Plants & Zombies) | passive | in sunlight, a little food (players) or healing | 1 | B H M |
| **Regrowth** | hydra (Twilight Forest) | passive | once every 10 minutes, a killing blow leaves you at 30% health | 5 | H M |
| **Blazing Soul** | Ignis (Cataclysm) | passive | landing from 3+ blocks: no fall damage, a ring of fire around you (4* damage) | 6 | H M |
| **Atomic Breath** | Godzilla (OreSpawn) | active | fire beam 24 blocks: 12* damage, sets it alight; heats a mecha hard; 15 s cooldown | 6 | H M |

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
| **Chimeric Harmony** (rare) | Has no effect in this release. |

A Gene Wash clears mutations along with everything else.

</details>

## Board of Directors: heads at work

A head is too valuable to waste. Saw one off with an empty jar in your other hand (see the Surgical Saw) and the
**Jarred Head** finds work here. **Use** a block while holding the head to fit it; **Use** with an empty hand to take
it back.

### Turret Pedestal

![A Turret Pedestal holding a blaze head's jar in its brass vise swings round onto a zombie nine blocks off and fires; the fireballs arc over, the zombie burns and falls](docs/images/turret_vise.gif)

*A Turret Pedestal swinging onto a zombie: fit a jarred mob head and give it power.*

**Turret Pedestal:** a hopper between two gold ingots, a dispenser between Surgical Steel Ingots, redstone at the
bottom between two more ingots. A brass gun mount, two blocks tall.

Fit a jarred mob head and the pedestal guards 16 blocks around it the way that mob fought. It runs on FE: 1 FE/t while
it watches, 10 FE/t while it has a target. It holds 40,000 FE (up to 2,000 FE a tick). With no head it draws nothing.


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

![Two Turret Pedestals with a Galvanic Pile between them, a comparator and a redstone lamp behind the left one: a zombie walks in from far off, the cow Lookout says "Moo! Intruder at the canteen." over its jar, the zombie glows and the lamp lights; the skeleton head beside it shoots until the zombie falls, and the lamp goes out](docs/images/lookout.gif)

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

### Cerebral Array

![A Cerebral Array three blocks by three on three tiers, nine heads in full-size jars (a villager's, a creeper's and a pig's among them): the gavel on the chairman's desk comes down, the members' cards turn up green or red one after another, then fold away](docs/images/cerebral_array_jury.gif)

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

### Employee Mount

![An Employee Mount, a two-block cubicle with a villager's head in a full-size jar on the desk: the telephone receiver comes off the partition, is held to the jar while it complains, and is hung up again](docs/images/employee_mount_cubicle.gif)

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

### Neural Socket

![A jar plugged into a Neural Socket: the channel bars on its sides and bands light and change as its outputs are set](docs/images/neural_socket.gif)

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

## The workforce

*"Wear your badge at all times. It is how we know you are staff."* Living creatures, heads still on, hired with a
lanyard and put to work at a Time Clock.

![A zombie walks up and attacks the player, who hits it twice with an iron sword; the player then uses the Staff Lanyard on it: the loop and the teal badge drop onto its chest, it stops and faces the player, turns, and walks to the Time Clock to stand beside it, facing it](docs/images/lanyard_hire.gif)

### The Staff Lanyard

Shaped, makes 2: String, Neuro-Copper Wire, String across the top; Paper in the centre; a Gold Nugget at the bottom.
With hands (a body, a linked body, or a jar with a Manipulator Arm), **Use** it on a creature. The loop and badge drop
over its head; it stops, looks at you, and stands awaiting assignment until a Time Clock of yours with room is within
16 blocks. From then on its own mind is off: it never despawns (not even a monster on Peaceful), attacks nobody, can be
led, and works for you. The badge is worn in your team's colour (company teal with none), and Jade reads its job and
status under its staff line.

| Who | Hired? |
|---|---|
| Passive and neutral creatures, your own pets, golems you built | yes |
| Hostile creatures | at half their health or less ("The candidate is not ready to listen.") |
| Babies | "Child labour is against company policy. Come back when it's grown." |
| A village's iron golem | "Already employed by the village. We do not poach from the public sector." |
| Someone else's pet or staff | "Already employed by %s. Poaching staff is against policy." |
| Hosts | "Hosts don't wear lanyards. A lanyard needs a neck with a head on it." |
| Bosses, the warden, the elder guardian | "This candidate is overqualified. And very loud." |
| Creepers | "A creeper goes off once. HR is drawing up a job for it." |
| Fish, tadpoles, bats, guardians | "This candidate has no legs and no prospects." |
| Vexes; shulkers | "There is nothing to a vex but intention."; "Shulkers do not commute." |
| Players | "Colleagues are hired by HR, not by lanyard." |
| Your 25th | "Headcount frozen: %s staff on file. Let someone go first." |

**Let go:** **Sneak** + **Use** a Clipboard on the worker, twice within 3 seconds ("Let %s go? Do it again to
confirm."). Only its employer, or someone they trust, may. The lanyard comes back with a **Notice of Separation (Form
45-S)** and any Hard Hat; what it carried is set down; its file reads "Left the company: restructuring" and its
employer gets an Exit Interview. It then serves 10 seconds' notice: it targets nobody and walks, head down, to a spot
12 blocks from the nearest player while a Security colleague from its site walks beside it and DOLORES says so. After
that it is an ordinary creature, free to despawn as it could before; a hostile is hostile again.

A worker that dies drops its lanyard, its load, its tools and its Hard Hat; its employer gets the Exit Interview and a
Condolence Card, and colleagues within 16 blocks lose 5 morale.

### The Time Clock

![Six lanyarded zombies at dusk leave their ring round the Time Clock, queue in front of it and step up one at a time to punch in, each walking off to a chest with its card; then, close up under a pink sky, a late zombie steps up, the card goes into the slot and the lever is pulled](docs/images/dusk_queue.gif)

Shaped: Surgical Steel Ingot, Clock, Surgical Steel Ingot; Neuro-Copper Wire, Chest, Neuro-Copper Wire; a Surgical Steel
Ingot at the bottom. It makes a **site**: 16 blocks out from the clock on the level (33 by 33), 8 up and 8 down. A clock
needs 8 blocks between it and any other ("Too close to another site."). Staff within 16 blocks with no clock join one
with room; a clock takes 8 ("Site full: %s staff."). **Use** it (its owner, or someone they trust) for four tabs:

| Tab | What it holds |
|---|---|
| **Roster** | each worker: number, name, species, job, shift, a morale face and its status; **Rename** (the file's name, never a name tag) and **Recall** (drop the card, come back) |
| **Job Rack** | 8 Job Cards printed for this site, and how many work each |
| **Pay Drawer** | 9 slots and the day's wages owed. At dawn each worker takes its wage, as a plinth head does; a hopper may fill it, nothing takes from it but staff |
| **Shifts** | Day (1,000 to 11,000), Night (13,000 to 23,000) or Redstone (while the clock is powered) for each worker, by the Overworld's time in every dimension. Undead and foxes start on Night; undead on Day need a Hard Hat |

At each shift staff queue in front of the clock and step up to punch in one at a time (the clock rings its bell for one
more than 30 seconds late), take a card and go. Off shift they stand round the clock, within 2 blocks of it, facing it;
staff wider than a block, such as a sniffer, stand back far enough to leave the clock in view, and a ghast with no
room in front punches in from another side. The dial shows the time
of day. Undead within 2 blocks of their own clock do not burn: the clock has an awning. The lamp is green with staff and
nothing wrong, amber when someone is held up, pulsing amber while they work, red for a refusal. A broken clock drops its
drawer and rack; its staff stand off site until another clock within 16 blocks takes them.

### The Clipboard and Job Cards

Shaped: an Iron Nugget at the top, three Paper across the middle, any wooden slab at the bottom. **Use** it on your
clock to bind it ("Clipboard bound to this site."). Then, inside the site:

- **Use** a container: a **Pick-Up**. **Sneak** + **Use** one: a **Drop-Off**. The face you clicked is the one used (a
  furnace's top, side or bottom).
- **Use** two blocks that are not containers: the corners of an **area** (a field, a pen or a patrol; at most 16 by 16).
- **Use** a marked stop again to unmark it. A container you may not open (claims, locks) is refused.
- **Use** a pottery sherd on a marked Drop-Off to label it with a pictogram (see Pictogram Filing below).
- With Vanilla Backport: **Sneak** + **Use** a copper chest already marked as a Drop-Off to make it the site's
  **Inbox** ("All deliveries to the in-tray. The in-tray is copper."): a load with nowhere to go (a full Drop-Off,
  Contract Sorting's leftovers) goes there instead ("Drop-off full. Left it in the in-tray."). One a site; **Use** it
  to close it. **Use** a lightning rod on the site to mark a Wellness Point (see [The Wellness
  Programme](#the-wellness-programme)). **Sneak** + **Use** a copper golem statue for its Employee of the Month, or
  twice on a retiree to forget it (see [The Mascot](#the-mascot)).
- **Use** it in the air: the order screen. Choose the job, set one filter for each Drop-Off, mark one "Everything
  else", name the order, and **Print**: one Paper from your inventory becomes a **Job Card**.

Cards go in the clock's Job Rack, where idle staff take, top to bottom, the first card they can do among those with
the fewest workers on it (one card, eight workers; eight cards, one each). **Use** a card on one worker to give it to
it alone. While you hold the Clipboard its marks show as chalk lines; nobody else sees them.

| Job | What it does |
|---|---|
| **Hauling** | a trip at a time from a Pick-Up to a Drop-Off that accepts it, up to the worker's carry; it waits at a full Drop-Off ("Drop-off full. Waiting.") and for a cat on the chest |
| **Sorting** | empties one Pick-Up into Drop-Offs by filter, the rest to "Everything else"; a pictogram on a Drop-Off is one of its filters; Disengaged staff misfile 1 item in 20 (a Librarian never), into another picture if the card has one |
| **Farming** | harvests ripe crops in its field and replants, planting bare farmland from the Pick-Up's seeds; in a pen, shears sheep and milks cows with shears and buckets from the Pick-Up; never tramples |
| **Security** | patrols its area or the whole site and sees hostiles off with its own attack; ranged staff take arrows from the Pick-Up; it never leaves the site ("Off site. Not our problem."). A sniffer (or a seconded sniffer head) smells instead: every 10 seconds the nearest hostile within 12 blocks, through walls, glows for 5 seconds and it points its nose at it; it never fights, and the guards go for what it pointed at first |
| **Contract Sorting** | copper golems only (Vanilla Backport), the way vanilla's golem sorts: from its Home Desk, any copper chests marked as Pick-Ups and the site's Inbox, up to 16 at a time, to the chest already holding that item, else an empty one. It leans into each chest and the lid opens. With nowhere to put it, it lifts the item to its face and shakes its head ("Tonk." (HR translates: "There is no chest for this. There should be one.")), puts it back and leaves that item for 30 seconds. Pick-Ups must be copper chests, Drop-Offs plain or trapped chests; anyone else: "Zombie cannot sort by looking. It needs labels." |
| **Survey** | a sniffer digs its area (grass, dirt, moss or mud, up to 16 by 16) as a wild sniffer does, once every 8 minutes, never in one of its last 20 spots, and carries each find to the Drop-Off; each find and each 10 minutes on the card is a task. Only a nose reads it: "Nobody here can read a Survey card. It takes a nose." A sniffer head seconded onto a pig reads it too (**Truffle Season**), finding every 4 minutes from 50% team sync; the jar on its collar dips with each stroke and the soil bursts up |

What each species can do comes from its staff file (a data pack can change it): villagers do the first four (a Farmer
farms faster, a Librarian sorts, a Fletcher shoots), zombies haul and guard but "cannot read the labels" (they sort by
pictogram), skeletons guard with bows, endermen teleport between stops, slimes carry their load inside them, spiders
climb to high stops, ghasts and allays fly (a happy ghast is Air Freight, below), dolphins and squid work in water,
cats and ocelots keep creepers and phantoms off the site with no card at all ("Cats have one job."). When a worker
stops it says why over its head ("Nothing on the rack for me.", "Can't get there. Moving on."). Swimmers (a squid, a
dolphin, a squid-bodied secondee) punch in from the water within reach of the clock; at a clock with no water by it
they say "The clock is on dry land. I am not."

**Air Freight** (with Vanilla Backport). A happy ghast hired with the Lanyard is in Logistics: it hauls only, up to
six stacks a trip, flying over whatever is in the way, for a snowball a day, thrown to it at dawn from the clock or by
a snow golem of its site and caught in its mouth. It wears a hi-vis band that glows at night, the lanyard and card at
its own size (with a navy tie at Team Lead), and, while it carries something, a cargo net showing what. It never
strikes ("Happy ghasts do not strike. HR is studying this."), takes a minute's break when rain or snow starts on it on
the job ("It is standing in the rain. This is its break."), holds still while anyone stands on it ("Please do not
stand on colleagues."), follows the Whistle slowly, and cannot be ridden while it works ("Staff may give lifts. Staff
may not be steered."). On a grievance a tear runs down its face: "It is called a happy ghast. That is a job title, not
a guarantee." Fifty trips earn **Airmail**.

**The Mailroom** (with Vanilla Backport). A copper golem hired with the Lanyard is in Logistics for one copper nugget a
day ("Please do not tell the others what it costs."). It hauls, sorts and reads its own card, Contract Sorting
(above); it cannot farm or stand Security. The copper chest it was built over is its **Home Desk**: "Tink." (HR
translates: "My desk is the copper chest at 12, 64, -30."); a golem built before 0.8.4 takes the nearest copper chest
within 2 blocks. Your first earns **Automation Is Coming**. **Use** an empty hand on one and it answers by its age, a
step lower each stage: "Tink." (HR translates: "Where does this go?"), "Tonk.", "Tunk.", "Clonk." (HR translates: "I
was here before the chests."). An iron golem on staff gives its poppy to the nearest copper golem on staff with a bare
antenna, which wears it there for +5 a dawn: the **Poppy Commendation**. Shears withdraw it ("Commendation
withdrawn."), and a poppy by hand is refused ("Commendations come from Security, not from the garden."). A head
seconded onto a copper golem's body that turns into a statue retires in place: the head comes home in a Redundancy
Package and the collar is set down beside the statue.

A hired copper golem wears the lanyard and card (and the Team Lead tie or the Union rosette, if it has one) and
carries what it moves in both hands, the real item, where everyone can see it. The greener it gets, the lower its lids
sit and the slower it blinks; with a Grievance it glares, and at night its eyes are half-moons. Staff villagers and
animals turn their heads to watch a wild golem carry things past. On staff it still weathers as vanilla's golem does:
honeycomb waxes it, an axe scrapes it, and, fully green and unwaxed, it retires as a statue (see [Retirement and the
pension](#retirement-and-the-pension)).

<img src="docs/images/copper-contract-sorting.gif" width="480" alt="A hired copper golem in its lanyard and Hard Hat leans into its copper desk, carries a block in both hands to the chest beside it, leans in, and the lid opens and shuts">

**The snow golem's jobs.** A lanyarded snow golem on a Farming card puts 8 snowballs in its clock's Pay Drawer at
dawn, before the wages: "8 snowballs, filed under Payroll." Its head on a plinth is the Cold Room (see [Heads at
work](#heads-at-work-the-bell-lunch-and-desk-jobs)).

**The Tethered Post.** Tie a worker with a lead to a fence post inside its own site and it stays within 5 blocks of
the post, on the job, off shift and on its way to the clock; a stop farther off is refused ("Every member of staff has
a line manager. Some have a line."), and the lead no longer walks it back to the post. A post off site, a lead in a
player's hand or a Whistle detail is no tether.

**Pictogram Filing.** Hold a pottery sherd and **Use** a Drop-Off you have marked (on a Clipboard or Job Card you
carry, on a card in your clock's rack, or on a card one of its staff holds): the sherd's picture goes on the face you
clicked, a small clay plaque, and the Drop-Off takes that sherd's kind of thing: "Filed under Mourner: the company's
paperwork." The 23 pictures are Miner (ores, raw metal, coal and stone), Sheaf (crops and seeds), Shelter (logs,
planks and saplings), Snort (flowers, ancient seeds and other plants), Skull (mob drops), Danger (gunpowder, TNT and
fire charges), Archer (bows, crossbows and arrows), Blade (swords and axes), Scrape (pickaxes, shovels, hoes, shears
and brushes), Arms Up (armour), Brewer (potions and what goes in them), Burn (anything that burns in a furnace), Heart
(food), Heartbreak (food nobody wants), Angler (fish), Prize (gems and gold), Explorer (maps, compasses and clocks),
Flow (buckets, full or empty), Guster (wind charges and breeze rods), Howl (bones and meat, for the pets), Friend (the
payroll: anything staff are paid in), Mourner (the company's paperwork) and Plenty (everything else); each is an item
tag, `#headinajar:pictogram/<name>`, and a data pack can add to it or match sherds differently (the data map
`headinajar:pictogram`). One a container ("One pictogram a container. Take the old one off first."); **Sneak** +
**Use** with an empty hand takes it back ("Pictogram taken down. The container is illiterate again."), and breaking the
container drops it. "A brick is not a pictogram. It is a brick."

On a Sorting card a picture is the first of a Drop-Off's filters, before the written ones the grade allows, so an
Intern sorts by picture. An item two pictures take goes to the one nearer the Pick-Up. Staff who cannot read (zombies,
husks, drowned and their kin) take a Sorting card that has a picture on a Drop-Off, and file only into pictures, never
into a Drop-Off whose only label is written; a card with no picture still gets "Zombies cannot read the labels. Give
Sorting to someone else." The first zombie to file into a picture earns its employer **Hieroglyphics**.

### The Hard Hat

Shaped: Yellow Dye, Iron Ingot, Yellow Dye; a Leather Helmet in the centre. **Use** it on a worker to put it on (any
helmet it wore comes back to you): undead staff wearing one may work the Day shift and do not burn, and falling blocks
do staff no harm. Only a Hard Hat counts ("Policy 4.1: hard hats, not helmets."). You can wear one too: a leather
helmet's armour, and half the harm from falling blocks. It never wears out, and it sits on a jar's Hat Mount.

On a copper golem (Vanilla Backport) the antenna goes through a hole in the crown ("Policy 4.1 now covers antennae.
Facilities drilled a hole."), and the hat's lamp comes on at night. One thing on the antenna at a time: a golem wearing
its poppy refuses the hat ("One thing on the antenna at a time. Policy 4.1, as amended.").

**The Uniform Allowance** (no other mod needed). **Use** a chestplate, leggings or boots on a worker with a uniform
size: zombies, husks, drowned, zombie villagers, zombified piglins, skeletons, strays, wither skeletons, bogged,
piglins, piglin brutes and giants (and the parched, with Vanilla Backport). "Uniform issued to Ernest. Matching
pieces, please." Chest, legs and feet of one material is **In Uniform**: +2 morale a dawn and Security 10% faster
("Ernest is In Uniform. Morale will be issued at dawn."; in netherite, "Someone in Accounts is crying."). The head
stays Policy 4.1's: helmets are refused, copper ones too ("Copper is still a helmet."). A worker's own armour is not
taken ("HR does not confiscate. Yet."), a creature with no uniform size is refused ("Villager does not have a uniform
size. HR has looked."), and the pieces issued come back on Let go.

<img src="docs/images/uniform-allowance.gif" width="300" alt="A zombie on staff with its lanyard is issued an iron chestplate, leggings and boots, one by one, until it stands in full iron">

### The Supervisor's Whistle

![At sunset a player walks backwards across a field while a detail of six keeps close in front of them, each wearing a teal staff badge: a zombie in a yellow Hard Hat named Ernest, two spiders, a skeleton, a wolf and a cat](docs/images/detail_of_six.gif)

Shapeless: Iron Nugget, Copper Ingot, String. **Use** it on your staff to add them to your **detail** (six at most).
**Use** it in the air: Follow (one blast) or Hold (two short). **Attack** with it in hand: the fighters go for what you
point at; pets stay with you. **Sneak** + **Use**: the detail is stood down and goes home. Members walk home within 48
blocks; further, or left 5 minutes without you, they take the company shuttle back to their clock and arrive the next
time its chunk is loaded. A detail never follows you through a portal ("Waiting at the portal. They don't do
travel."). Your cat keeps creepers away, your wolf sits by your idle body while you are a jar, your parrot rides your
shoulder and your fox brings you what it finds. A jar whistles through a Speaker Grille ("A jar can't whistle. It has
tried.").

### Quirks

The enderman stops while you stare at it ("Do you mind?") and shelters from the rain at its clock; a cat sits on the
chests; a piglin skims one item in 64 into its pocket (**Use** it with an empty hand: "Fine. It was resting in my
pocket.") and zombifies outside the Nether, staying on staff; a chicken lays its eggs into what it carries; a goat
rams a colleague now and then; an unpaid llama spits at whoever opens its clock; a dolphin surfaces for air; a villager
will not trade on shift ("I'm on the clock. Come back after my shift.") and trades off shift; an iron golem offers
villager staff a poppy (with Vanilla Backport, a copper golem on staff first: the Poppy Commendation); a witch
splashes hurt colleagues with Regeneration; a Nitwit, a cow or a pig is pleasant to work with (+2 morale at dawn for
colleagues within 8).

### Server rules

A site costs what a village costs: staff think every 10 ticks, each in turn; paths are rationed and stay inside the
site; nothing loads a chunk, and an unloaded site simply stops. Turret Pedestals, iron golems, snow golems and wolves
spare staff unless staff start it. Operators have `/headoffice staff list [player]`, `/headoffice staff recall
<player>` and `/headoffice staff pause` (kept with the world, and shown by `/headoffice status`).

## Secondment

*"Staff with excellent minds and no body may be seconded to a body with no mind."* A jarred mob head on a host's neck,
in a brass collar, running the body for the company.

![From beside a six-block stone-brick wall, a headless spider with a skeleton head in a jar on its brass collar climbs the wall's face to the top and stands on it, shooting arrows down at a creeper walking across the grass below; the creeper flashes red at each hit as it comes on toward the camera](docs/images/secondment_climb.gif)

### The Secondment Collar

Shaped: three Surgical Steel Ingots across the top; Neuro-Copper Wire, a Synapse Chip, Neuro-Copper Wire across the
middle; a Surgical Steel Ingot, a Glass Bottle, a Surgical Steel Ingot across the bottom. With hands, **Use** it on a
host (a body you sawed, printed or found headless): the ring clicks round the neck ("Collar fitted."). Then **Use** a
Jarred Head on the collared host: the jar twists on and seals, the body braces, and it mumbles in the head's own voice
("Jar locks on."). It is now a **secondee**: on your staff under the head's own Personnel File, and it looks for a Time
Clock of yours with room within 16 blocks, as a hired worker does. Give it a Job Card.

| Case | What you are told |
|---|---|
| A creature with its head | "The collar fits a host. Make one with the Surgical Saw." |
| A jarred head on a creature with its own head | "Jarred Zombie Head is for host bodies. Use a Surgical Saw on it first." |
| A Utility Shell or a mecha | "Machines take your jar, not a collar. A mob head would not know the controls." |
| A host someone is riding (or the jar riding it) | "Someone is already in that body." |
| A head on a host with no collar | "Fit a Secondment Collar first. The head needs somewhere to sit." |
| A player head | "Seconding colleagues is not policy. A mob head only." |
| A skull or another vanilla head | "That is a trophy, not a colleague. Bring a jarred head." |
| The Dragon Head | "The Dragon is on the Board. It does not take a field position." |
| A creeper head | "A creeper head goes off once. It cannot be seconded." |
| A second head | "One head per body. HR is very clear." |
| Your jar boarding a seconded host | "This body has a head on staff. Unseat it first (Sneak and Use it)." |
| Over your headcount (24) | "Headcount frozen: 24 staff on file. Let someone go first." |
| Someone else's collar or head | "%s reports to %s." / "That head is on someone else's staff: %s. Ask for their trust." |

A bare jar has no hands for a collar or a head ("A host has no hands for that. Get down first."); a jar with a
Manipulator Arm has. An empty collared host still takes your own jar. A host that refuses shakes its whole body; a
seated head shakes in its jar. The Surgical Saw on a secondee: "Colin is on secondment. Unseat the head first: Sneak and
Use."

### Head is skills, body is hardware

From the **head**: which of the four jobs it can do and how fast, its wage and department, its file and grade, its
temper (the enderman's shyness goes with an enderman head), and its **turret post**: a head with an attack of its own
uses it from the jar on Security (a skeleton head shoots arrows from its Pick-Up, a blaze head throws fireballs), and
every other head raises a Lookout's alarm. From the **body**: how it gets about (walking, climbing walls, flying,
swimming, hopping, teleporting), hands or none, what it carries, its health, its habits (a zombie body burns by day
and works Night unless it wears a Hard Hat, which sits on the jar's lid), and, as team sync grows, its tricks.

### Team sync

A seconded head and its body start as strangers. **Team sync** grows 1% every 24 seconds of work, on shift with a
card, and at half that rate when the head's blood and the body's do not mix on the lab's chart (warm, cold and ichor
mix; the rest only with their own); an iron golem body takes any head at full rate. A teal ring runs down the body at
each quarter.

| Team sync | What opens | At full rate |
|---|---|---|
| 25% | the body's traits (a squid body breathes water) | 10 minutes |
| 50% | its Ability joins the job brain; the body takes a Neural Lace | 20 minutes |
| 75% | its Secondary | 30 minutes |
| 100% | 10% faster, 10% more carried, 10% more health and attack; **Team Spirit** | 40 minutes |

At work the brain uses the body's tricks on their usual cooldowns: on Security against intruders (arrows, fireballs,
webs, a charge or pounce, a toss, a roar, ink, a sonic boom, a witch body's potion), and between stops (an enderman
body hops, a horse body sprints to far stops, a blaze body hovers up to a high one, a chicken body lays into what it
carries). Tricks that hit everyone near are aimed at intruders only; nothing breaks a block. It never explodes, groans
or calls up a wind charge: a creeper body asked to says "Staff do not explode. Policy 9.2." Moving a head to another
body starts team sync again ("A new body is a new team."); grade and tasks stay with the head.

### Broth, rot and glass

The collar's canister holds 500 mB of Nutrient Broth: the head drinks 1 mB every 6 seconds, about 50 minutes, and the
canister's sight glass shows full, two thirds, one third or empty. Each time the secondee punches in it tops up from its
Time Clock's **Broth tank** (4,000 mB: pour a bucket on the clock or pipe broth in; nothing takes it back out), shown on
the clock's new **Broth** tab with every secondee's canister. Dry, the head sags and the body stands by ("Out of broth:
standing by."), then walks back to its clock for more ("Out of broth: going back to the office."). A Nutrient Broth
Bucket used on the collar fills the canister.

The body still rots (2% a minute by default), halved for a day by Embalming Fluid and stopped by a Neural Lace, which
now takes at 50% sync or team sync. A team whose blood does not mix needs Embalming Fluid before the lace.

The seconded head's jar has its glass, as yours does: 10 points in a Life Support or Compact Jar, 20 Reinforced, 30
Executive. Explosions, falling blocks and anvils, shots at or above the neck, and a player's swing that meets the jar
cost glass; everything else is the body's. A Glass Patch mends 5. Jade shows the head, the body, team sync, broth and
glass.

### The Redundancy Package

![A headless ravager with a zombie head in a jar on its collar stands on a stone ledge six blocks up beside its employer; struck, it falls, and the jar shoots up from its neck under a small gold canopy, drifts down the face of the ledge and lands at its foot as a placed jarred head, the canopy folding beside it; then Jade on the placed head shows its file: Jarred Head, Title: Clerk, No. 0002, Night Shift, Dev's staff, Nigel (Zombie)](docs/images/redundancy_package.gif)

When the body dies (killed, burned, drowned, fallen, blown up, rotted away), the collar fires the head up and back
under a tiny gold canopy. It drifts down and lands as a placed Jarred Head, file and grade kept, and DOLORES writes to
its employer: "Noggin & Sons regrets the loss of Ernest's body at 120, 64, -38. Ernest is in the post." Under a low
ceiling the package tangles and drops straight down ("Package tangled. Brace for landing."); over water the head is
left floating as its item; a body that dies in lava fires it toward the nearest bank. A seconded head survives its
body **unless its glass was gone, it fell into the void, or it came down in lava**; then it is lost, with an Exit
Interview and a Condolence Card.

### Unseating, and what else the collar takes

**Sneak** + **Use** a secondee with an empty hand: the head comes off into your hand as its Jarred Head, file and
grade kept, and the collar stays on the host. **Use** shears on an empty collared host to take the collar back. A
syringe used normally draws the body's blood; held while sneaking, it draws the head's through the collar, once a day.
A secondee is unseated, not let go: the Clipboard says so. As a body with an empty hand, **Use** shows team sync and
broth.

DOLORES has a remark for twenty-three famous pairings, once each: "Security has taken the stairs. All of them." (a
skeleton head on a spider), "Please do not make eye contact with the pig." (an enderman head on a pig), "It is finally
a sniffer dog." (a sniffer head on a wolf), "Logistics has bought a very old van." (a zombie head on a sniffer), and
nineteen more. A sniffer body carries three stacks.

## Careers: grades, the Board, grievances and strikes

*"Noggin & Sons respects its staff's right to organise. Noggin & Sons is also keeping a list."* Living staff and
secondees climb by tasks, may be promoted to the Board, and object when they are neglected.

<img src="docs/images/promotion.gif" width="420" alt="First person, a Surgical Saw in hand and an empty jar in the off hand, at a work site with a llama, a chest and a Time Clock: a working cow with a gold-edged staff badge turns round to face the camera and nods, teal and gold confetti bursts over its head and flutters down past its face, its head flies out of its neck toward the camera and into the jar in a white puff, and the headless body stays standing beside the llama">

### Grades and the Performance Review

Staff earn tasks at work (a haul trip, 8 crops or 4 animals, a hostile seen off, an hour on guard). Enough tasks make
a grade due, and the Time Clock's Roster says "Review due" on its row. Press **Review** on that row with Paper in your
inventory: one sheet becomes a **Performance Review**, the grade goes to the highest the tasks earn, and the worker
gets +5 morale. Once a day per worker, by its employer or someone they trust. Hover the slip to read it.

| Grade | Tasks | Work speed | Sorting filters a stop | Carry | Wage | Badge |
|---|---|---|---|---|---|---|
| **Intern** | 0 | x1.0 | 1 | as its species | x1 | plain |
| **Associate** | 50 | x1.1 | 3 | as its species | x1 | a brass stripe |
| **Senior Associate** | 300 | x1.2 | 6 | half again | x1 | two stripes |
| **Team Lead** | 1,000 | x1.3 | 9 | half again | x2 | a gold card and a navy tie |

A Team Lead makes staff of its site within 8 blocks work 10% faster (two do not add up). The rating on the slip: "Placed
on a Performance Plan" if it filed a grievance since its last review, else "Exceeds Expectations" at 100 tasks or more
and Engaged, "Meets Expectations" at 25 or more, else "Needs Improvement". Sorting cards printed from 0.7.2 open more
filters per Drop-Off (the green **+** on the Clipboard); the Clipboard refuses to print one nobody on the site can read.
Cards printed before keep working. A pictogram on a Drop-Off takes the first of its filters (see Pictogram Filing).
Interns never strike.

### Promotion to the Board

Hold an empty jar big enough for its head in your off hand and **Use** the Surgical Saw on your own living Team Lead.
The half-health rule is waived (it has agreed). Eight seconds: DOLORES makes the offer aloud, staff within 16 blocks
stop and turn to watch, the candidate nods, teal and gold confetti, the jingle, the cut, the desk bell, and
"Congratulations on your promotion." You keep both halves: the head, with "Promoted to the Board" on its file, and the
body, a plain host already at 50% sync with you, handshake done. The lanyard and a Hard Hat come back to you. A slime,
a bee or anything else that is all head goes whole.

A seconded Team Lead is promoted from the Roster: **Promote** on its row within 8 blocks of the clock. It walks to the
clock, the same ceremony plays, and the collar unclips the jar into your hands.

At a **Cerebral Array** the first three promoted heads make half again their species' rate (a cow 15, a villager 60,
an evoker 180); the rest make the plain rate. Refused: anyone below Team Lead ("The Board does not take interns. It
has tried."), someone else's staff (trusted players may review, never promote), a vanilla name tag, a boss, during a
strike, and while a Separation Chair within 32 blocks is operating. A chair that starts mid-ceremony stops it before
the cut, with nothing spent, or silences the rest after it. Nobody may hurt the candidate meanwhile.

### Grievances

Staff on the payroll under 15 morale at two dawns running file **Form 66-G**: a stamp, a sigh, and a memo to the
employer. Living staff stop work, turn to the nearest wall within 4 blocks and stand; a head on a plinth turns away and
stops turning to people. Once morale is back to 40 the grievance ends: "Grievance withdrawn. Form 66-G has been
shredded." A cake does it in one (+40, once a day; living staff take cake too), and earns **Let Them Eat Cake**. An
Employee Mount's villager has its grievance on file after three days unpaid and withdrawn when it is paid; its bonus
and complaints do not change.

### Strikes

<img src="docs/images/strike.gif" width="420" alt="First person behind the Union Rep, a villager holding up a WARMER BROTH sign in a ring of striking staff round a Time Clock with a red lens and a card on its bell; a cow with MOO, a sheep with THE JAR IS NOT AN OFFICE and a llama with FAIR WAGES strapped to their backs; the ring chants, the signs bob and &quot;Warmer broth now!&quot; floats over the Rep; then a cake from the player's hand, green sparkles, every sign comes down and the staff leave the ring for work, a zombie in a Hard Hat walking past the camera">

At dawn a site strikes if half or more of its staff that can strike (two at least) are under 40 morale, or any two
have gone unpaid two dawns running. Interns, wolves and Nitwits never strike, and nothing strikes in a world's first
week. The strikers walk to the clock and stand in a ring 3 to 5 blocks out with picket signs (held, strapped to a
back, or taped to a secondee's jar), the clock pulses red with an ON STRIKE card on its bell, and they chant every 20
seconds. Nothing is broken and nobody is hurt.

The **Union Rep** wears a red rosette. **Use** it with an empty hand for the demands: each striker's wage for every
dawn it went unpaid, up to 7. Put that in the Pay Drawer, then **Use** a cake on the Rep: "Terms agreed. Back pay
settled. There will be cake." Everyone goes back at 50 morale. A cake without the back pay is eaten anyway ("A pizza
party is not a pay rise."). Left alone for three loaded days a strike collapses, everyone at 20, and that clock has
three days' peace. While it lasts the site hires nobody and takes no cards, and strikers cannot be let go, whistled,
recalled or promoted. An Employee Mount on the site turns to the wall in solidarity.

The Board's "unionise" motion is no longer only words: when a vote on it really carries, every site within 48 blocks of
the Array that already meets the test walks out at once, and the vote's line gives the real count.

With Vanilla Backport, a retiree's statue whose pension has gone unpaid two dawns running counts in the test as an
unpaid member of staff (a strike still needs living staff to walk out), and no strike may start during the Mascot's
Celebration.

**Automation and the Scab** (with Vanilla Backport). A wild copper golem working on your site for nothing is not
staff, but the site counts it: the Roster lists "Automation: 3 copper golems (unpaid, not on file)" under the staff,
DOLORES notices ("Staff have noticed. Staff always notice."), and at dawn staff within 8 blocks of one that moved
things since yesterday lose 2 morale a golem, 4 at most (`staff.automationMorale` turns that off and keeps the rest).
Every seven loaded dawns DOLORES posts a **Time and Motion Study** from the real counts, to the owner and anyone within
32 blocks of the clock: "[Time and Motion Study] Site at 12, 64, -30: copper golems moved 380 items. Staff moved 200
and asked for cake. No action is planned. Yet." (**Efficiency Savings** when the golems are ahead). A worker let go
while a golem has been working one of its Drop-Offs leaves for "position automated".

During a strike, a wild golem within 6 blocks of the picket ring is a **scab**: it ducks its head and hurries, the
strikers turn to glare, angry puffs rise over each one it passes, and the chant becomes the strikers' own noise, twice
(HR translates: "Scab! Scab!"). The Rep adds "And the golem joins the union or the golem goes.", and so does the
Roster. A cake while a golem is still working anywhere on the site (holding a stack, or moved something in the last 2
minutes) is eaten: "Terms not agreed. The golem is still working." Waxing the scab: "Rust-proofing is a benefit, not a
settlement." Take the golem off site, or hire it: the Lanyard works on a copper golem through a picket line, and the
new member walks into the ring at once, owed nothing, with a small sign of its own, FAIR WAX. Hired golems strike like
anyone, holding their signs in front of them like post and chanting "Tink! Tink!" (HR translates: "Wax! Wax!") under
RUST-PROOFING NOW and ONE NUGGET IS NOT A WAGE. Settle with a golem in the union for **Closed Shop**: "The golem is
now a union member. Its first demand is wax." A strike that names a golem: **Crossing the Line**. Scrip offered to the
Rep is refused ("The union does not accept Scrip. The union has a long memory.", **Funny Money**); back pay is still
real wages.

<img src="docs/images/scab_glare.gif" width="480" alt="Cows and copper golems on strike stand in a picket line holding their signs (WE ARE NOT LUNCH, MOO); a copper golem carrying cobblestone walks past in front of them from left to right, the big cow&#x27;s head turning after it, and &quot;Tink. Tink. (HR translates: &quot;Scab! Scab!&quot;)&quot; floats up over a striking golem">

### The Wellness Programme

With Vanilla Backport. **Use** the Clipboard on a lightning rod inside your site to mark it a **Wellness Point**
("Wellness Point. In a storm, copper staff will stand by it."): up to four a site ("4 Wellness Points a site. Wellness
has a budget."), never off it ("That rod is off site. Not our problem."); marking it again closes it ("Wellness Point
closed. Staff will be told it was voluntary.").

In a thunderstorm, copper golems on staff that have started to go green stop work, walk to a Wellness Point and stand
round it, facing it, arms out, very still. When the bolt comes, each one it strikes flashes white once and a stage of
green comes off it in sparks and smoke: "Wellness session complete: Gary is one stage younger." The session lasts the
storm, or under a minute; a golem that has not reached the rod in 30 seconds stands where it is. A golem with a
Grievance sits it out ("I am not standing in the rain for this company."); one under half health is not sent ("Not
well enough for wellness."), nor one on notice, on a detail or the shuttle, seated, off site or on strike. One the bolt
kills left for "Incident 0031: wellness". Someone else's staff caught by your rod: "Your staff were near someone
else's wellness programme." The first golem made younger earns **Act of God**.

<img src="docs/images/wellness_bolt.gif" width="480" alt="Dusk and rain: four weathered blue-green copper golems on staff stand round a lightning rod with their arms out; the bolt strikes, they burn for a moment and come out a stage less green, and &quot;Wellness session complete: Maureen is one stage younger.&quot; and Colin&#x27;s line float over them">

### Retirement and the pension

With Vanilla Backport. A copper golem on staff weathers as vanilla's does, a stage every 21 to 23 days.

- **Rust-Proofing:** honeycomb on one waxes it and enrols it in the benefits package: +10 morale, once, a line on its
  file, "Benefits: rust-proofing" on Jade and **Benefits Package**. An axe takes the wax off (-10); an axe on an
  unwaxed one scrapes a stage off, a spa day nobody asked for (-5). Honeycomb on a waxed golem, and an axe on a shiny
  unwaxed one, are refused.
- **Retirement:** fully green and unwaxed, it turns into a statue where it stands, as vanilla's do; on staff that is
  retirement, not a death. What it carries drops, its card goes back to the rack, and it moves from the Roster to its
  **Retired** section, each line with "pension paid" or "pension OWED". Its file closes as retired and goes onto the
  statue (number, grade, tasks and history), and stays with it when the statue is mined (its item says "Retired: No.
  0042, Team Lead") and set down again. A **Long Service Certificate** drops ("The company thanks you for your rust.");
  there is no Condolence Card. The employer gets a "[Long Service]" line, a memo and **Long Service**. The statue keeps
  its lanyard in the employer's colour, its card with a red ribbon across it, and a Team Lead's tie; its eyes are
  closed.
- **The pension:** at each dawn every retiree's statue inside one of its employer's sites takes one copper nugget from
  that clock's Pay Drawer, once a dawn however long it was away. Unpaid, it smokes and "What about my pension?" floats
  over it, at dawn and then at most once a minute while someone is within 12 blocks; Jade says "Pension: owed". A
  nugget put in the drawer later pays it.
- **Recall:** scrape the statue back to bare copper with an axe, a stage a use, and use the axe once more to wake it:
  the same golem, with its file, grade and tasks, on 30 morale, goes back to its old clock if its employer still owns
  it ("[Rehire] Gary (Copper Golem) is back from retirement on 30 morale. The pension stops."). Bringing back a Team
  Lead: **Emeritus**.
- The Lanyard on a retiree is refused ("An axe will bring it back; HR will not."). The Clipboard, sneaking, twice
  within 10 seconds on a retiree forgets it: the file comes off, the pension stops and a Staff Lanyard comes back.

<img src="docs/images/copper-pension.gif" width="480" alt="Dawn: &quot;What about my pension? (a copper nugget, in the Pay Drawer)&quot; floats over a retired copper golem statue">

### The Mascot

With Vanilla Backport. The copper golem statue nearest a Time Clock, within 4 blocks, retired or not, is the site's
**Mascot**. At dawn the clock reads its pose and sets the week:

| Pose | Week | What it does |
|---|---|---|
| standing | business as usual | nothing |
| running | Crunch Week | staff work a tenth faster and lose 2 morale a dawn |
| sitting | Wellness Week | +2 morale a dawn, a tenth slower |
| star | Celebration | no strike may start, and every wage, late ones too, costs one more item |

The week is read once, at dawn, kept on the statue and told to the owner in chat with the clock's place; turning the
statue to another pose does nothing until the next morning. The Mascot dresses for its week: a sweatband for Crunch
Week, a towel for Wellness Week, and for a Celebration a party hat and a line of bunting from its raised hand to the
clock; the clock hangs the week's card on its side. Any week but business as usual earns **Culture Fit**.

**Sneak** + **Use** the Clipboard on the Mascot to name an **Employee of the Month**: the next on the Roster in turn,
strikers skipped, then the post is vacant. At dawn they gain 5 and everyone else loses 1 ("Bessie again."). Any other
statue: "That statue is not this site's Mascot. Only the one nearest the clock is."

<img src="docs/images/copper_week_dressing.gif" width="480" alt="A copper golem statue with a raised arm, a line of bunting from its hand to a Time Clock swaying, among the site&#x27;s statues and clocks">

## Controls

Six keys of your own, under **Head in a Jar** in the Controls screen. Rebind them as you like; every line the game shows
uses the key you chose.

| Action (its name in the Controls screen) | Default | body | linked | jar | hosted | pilot | socket |
|---|---|---|---|---|---|---|---|
| **Jar menu** (Jar menu) | J | Refused: "Your head is still on. The jar menu is for a head in a jar." | Refused: "The jar menu is with your head. Swap to it first." | Opens the Jar menu | Opens the Jar menu | Opens the Jar menu; held with **Sneak** for a second, climbs out | Opens the Jar menu |
| **Ability** (Ability (jar, host, mecha, genes)) | R | Your first active gene | Your first active gene | Telekinesis: grab, or set down | The host's main ability (needs 50% sync); with **Sneak**, or when the host has none, the host's first active gene | The selected utility module; with **Sneak**, or with no utility fitted, the mecha's first active gene | Pulses the selected face at full strength |
| **Secondary** (Secondary (laser, host, mecha, genes)) | Mouse button 5 | Your second active gene | Your second active gene | Lacrimal Laser | The host's second ability (needs 75% sync); with **Sneak**, or when the host has none, the host's second active gene | Next utility module; with **Sneak**, or with no utility fitted, the mecha's second active gene | Next face |
| **Swap** (Swap body / head, open Cargo Hold) | Home | Refused: "Your head is still on. The Separation Chair sees to that." | Back into your head, at any signal | Out to your body, on a signal above 20% | Refused: "Not from up here. Get down first." | Opens the Cargo Hold | Refused: "Swap works from a jar or a body. Get down first." |
| **Drive** (Jar wheels / tip over) | V | Refused: "Nothing to drive on foot. Drive is for jars and mecha." | Refused: "Your body has legs. Walk." | Wheels down or up; without Wheels (or charge), tip over or sit up | Refused: "Not from up here. Get down first." | The frame's own move (see [Each frame's own move](#each-frames-own-move)) | Refused: "Plugged into the socket. Sneak with the jar menu key to unplug first." |
| **Collar zoom** (Collar zoom) | C | - | Zooms x3 while held, with a **Zoom Optic** on the **Collar Cam** | - | - | - | - |

A dash means the key does nothing there. For these keys, carrying your head counts as linked. Iris binds Reload
Shaders to R by default as well: with Iris installed, move one of the two in the Controls screen.

**Swap** defaults to Home and **Secondary** to mouse button 5 (a side button), keys no other common mod uses; until
0.4.0 they were K and G, which Curios also uses. A key you set yourself is kept. When one of the mod's keys shares
its key with another control, the game names the clash once when you join a world; with your head on, a press of
**Secondary** (with no active gene), **Swap** or **Drive** on a shared key is left to the other control and says
nothing. Rebind one of them if they get in each other's way.

Some details the table has no room for:

- **Ability** in a jar costs 500 FE per grab. Grabs that fail say why: "Nothing in reach to lift. Look straight at it.",
  "Machines and chests stay put. Lift a plain block.", "Too hard to budge. Pick something softer.", "Far too
  important to lift. Find something smaller." Lifting another player, their body, their placed head, their mecha or
  anything they ride needs their trust (see Commands). Without the module: "No Telekinesis Module fitted. Fit one from
  the jar menu (J)."
- **Secondary** in a jar fires the **Lacrimal Laser**: 4 damage (2 hearts) to the first creature within 8 blocks, not
  through blocks, 1,500 FE a shot, once a second. Otherwise: "The laser is still cooling. Give it a second." or "Not
  enough charge for the laser. Recharge at a Charging Dock."
- **Ability** and **Secondary** on a body's genes (yours, a host's, a mecha's) say why when nothing fires: "No active
  gene in this body. The Injection Rig can give it one.", "Only one active gene here: Ender Blink, on (your **Ability** key).", "Ender Blink
  is still recovering. Give it a moment.", "Guardian Eye needs something in reach to aim at."
- In a cockpit, **Ability** and **Secondary** run the mecha's utility modules. Hold **Sneak** with them, or fit no
  utility, and they fire the mecha's genes instead. With neither: "No utility module fitted. Fit one at the Assembly
  Gantry." The jar's own Telekinesis never works from a cockpit.
- **Ability** is also the Neural Handshake key (see [Hostile Takeover](#the-neural-handshake)).
- In a cockpit, **Drive** is the frame's own move; see [Each frame's own move](#each-frames-own-move).
- If **Ability** and **Sprint** share a key, a jar without Telekinesis, and a body with no active gene, take the press
  as a sprint. The first time the key does both, a line says so, once.

### Vanilla keys in the mod's forms

| Keys | Where | What happens |
|---|---|---|
| Hold **Sneak** + **Jar menu** for one second | pilot | Ejects you. The HUD counts "Ejecting... %". **Sneak** alone does not get you out of a mecha. |
| **Sneak** + **Jar menu** | socket | Unplugs: "Unplugged. Back to a plain jar." |
| **Sneak** | hosted | Gets you down. On a flier more than three blocks up: "Too high to get off Bat. Hold (your **Sneak** key) to fly down and off."; held, the flier sinks and lets you off low down. |
| **Sneak** + **Ability** / **Secondary** | hosted | Fires the host's own active genes instead of its abilities. |
| **Sneak** | pilot | Switches **Ability** and **Secondary** to the mecha's genes. On a Skitter holding a wall, lets go of it. |
| **Sneak** | hosted, on a shell | Gets you down: a Lunk sets the jar in front of it, a Rover or Spider Walker behind it (or to its right, left or front when behind is blocked). |
| **Jump** / **Sneak** | hosted, on a flier | Up / down. |
| **Jump** in the air | pilot, with **Jump Jets** | A mid-air burst, three per landing. Spent: "Jets spent. They refill when you land."; venting or flat, the usual venting and flat-battery lines. |
| **Jump** | pilot | Jumps (with Spring Heels, higher; on a Kite that is only with a flat battery, since a charged Kite takes off instead). The Wheelhouse cannot jump, nor a Colossus in Siege. Held: a Kite takes off and climbs, a Rocket Pack lifts, Glider Wings glide; hanging from a Skitter's Dragline, it pays the line out. |
| **Attack** | jar holding something with Telekinesis | Throws it. |
| **Attack** / **Use** | pilot | Left arm / right arm, with the shoulder hardpoint above it on a Colossus or Executive (in Siege, the shoulders alone). An empty arm: "Nothing fitted on that arm. Fit one at the Assembly Gantry." |
| **Attack** | hosted | The host attacks. |
| **Use** | hosted | Refused: "A host has no hands for that. Get down first." |
| **Use** / **Attack** | jar without a **Manipulator Arm** | Refused with a tap on the glass: "A jar has no hands. Fit a Manipulator Arm.", "A jar can't dig. Fit a Manipulator Arm.", "Glaring is not an attack. Fit a Manipulator Arm.", "Nobody trades with a jar. Fit a Manipulator Arm." Your own body, hosts, shells, mecha, boats and every Noggin & Sons block still answer. |
| **Use** / **Attack** | socket | Refused: "Plugged into the socket. Sneak with the jar menu key to unplug first." |
| **Sneak** + **Use** with the **Head Satchel** | carrying your head | Sets your head down. |
| Scroll | socket | Picks a face of the socket. |
| Hotbar keys (1 to 9) | socket | Set the picked face's redstone level: 1 to 9 give 1, 3, 5, 6, 8, 10, 12, 13 and 15. Your hotbar does not move. |
| 0 | socket | Turns the picked face off. |
| Any click | linked, signal under 20% | One in four is lost. The link bar shows "CLICK LOST". |
| Movement keys | after any change of form | Keys you were holding count as let go until you press them again. |


## Commands

Everything is under `/headoffice`.

<details><summary>All commands</summary>

| Command | Who | What it does |
|---|---|---|
| `/headoffice trust add <players>` | anyone | Lets those players open your corpse, handle your head and body, lift you, your mecha and whatever you ride with Telekinesis, and top up your jar. "%s may now handle your head and body", or "%s is already trusted" |
| `/headoffice trust remove <players>` | anyone | Takes that back. "%s is no longer trusted", or "%s was not on your trust list" |
| `/headoffice trust list` | anyone | "Trusted: ..." |
| `/headoffice courier` | anyone, as a jar or in a socket | Books the Courier, as the Jar menu's button does: your body is delivered to your head in 30 seconds, from anywhere, for a fifth of a basic jar's charge (20,000 FE by default), or all you have if less. Refused if your body is within 8 blocks, already on its way, or there is no body. |
| `/headoffice status` | anyone | Your form, link strength, where your head and body are (set down, in a Cradle, carried; standing or a corpse) with dimension and coordinates, and your charge, in your own language. |
| `/headoffice status <player>` | operators | The same for another player. |
| `/headoffice separate <player>` | operators | Takes the player's head off on the spot, with a new **Life Support Jar**, **Relay Goggles Mk I** and **Collar Cam**. No chair, saline or power needed. |
| `/headoffice restore <player>` | operators | Puts the player's head back on their body (the body must be loaded). |
| `/headoffice downsize <player>` | operators | Downsizes the player's own head on the spot, wherever it is, as the Downsizing Tank would: a Reduced Jar's two module slots, any module beyond them handed back. A head already downsized, or in a Reinforced or Executive jar: "Nothing changed for Steve". |
| `/headoffice rehydrate <player>` | operators | Puts the player's downsized head back to full size at once, with three module slots. A head at full size: "Nothing changed for Steve". |
| `/headoffice staff list [player]` | operators | One line per worker (number, name, species, site, job, status), and what staff thinking costs the server. |
| `/headoffice staff recall <player>` | operators | Every worker of that player drops its card back in its rack and goes back to its clock (by the company shuttle if far away). |
| `/headoffice staff pause` | operators | Every worker stops where it is: "All staff are on a mandatory break." Again: "Back to work." Kept with the world. |

</details>

## Configuration

The server values are per world, in `serverconfig/headinajar-server.toml` inside the world folder. The client values
are in `config/headinajar-client.toml`, and since 0.8.4 on a screen of their own too: Head in a Jar's **Config** button
in the mods list, each option named and explained in English or Portuguese. The server values are not on it.

<details><summary>Server values</summary>

| Key | Default | Range | What it changes |
|---|---|---|---|
| `jar.maxCharge` | 100000 | 1,000 to 10,000,000 | FE a basic or Compact jar holds. A Reinforced jar holds 2.5 times this, an Executive jar 5 times. The Courier's fee is a fifth of it. |
| `jar.idleDrain` | 2 | 0 to 10,000 | FE per tick a jar spends keeping its head alive while you are the jar. 0 turns it off. |
| `jar.telekinesisRange` | 16 | 4 to 64 | How far Telekinesis reaches, in blocks. A hold lets go 8 blocks past this. |
| `jar.telekinesisMaxHardness` | 50.0 | 0 to 1,000 | The hardest block Telekinesis can lift (obsidian is 50). |
| `booth.energyPerOp` | 40000 | 0 to 1,000,000 | FE one separation costs. The chair won't start until its buffer holds all of it. |
| `booth.botchEnabled` | true | true / false | A worn blade can botch the cut and leave your view upside down for 30 seconds. |
| `link.goggleRanges` | 48, 160, 640 | whole numbers above 0 | Link range in blocks for Relay Goggles Mk I, II and III. |
| `link.portalRule` | block | block / break | A linked body without its head at a portal: `block` stops it ("Your body can't leave your head behind. Carry it in a Head Satchel."), `break` lets it through and the link breaks. Carrying your head, or an Entangled Pair, lets you through either way. |
| `link.allowManualUnlink` | true | true / false | Whether **Swap** may take you out of your body at any signal. Off: "This server doesn't allow swapping out. Walk back to your head." |
| `life.linkLossInventory` | corpse | corpse / keep / vanilla | When a linked body dies: `corpse` keeps your things on the corpse, `keep` leaves them with you, `vanilla` drops them. |
| `life.salineDrainSeconds` | 12 | 1 to 3,600 | Seconds per mB of Cranial Saline a head uses out in the world. Docked and carried heads use none. A Saline Recycler doubles it. |
| `life.protectOfflineBodies` | true | true / false | Idle bodies, corpses and placed heads of offline players can't be hurt. |
| `genetics.pvpTurrets` | false | true / false | Turret Pedestals may shoot players who are not on the owner's team. Off, their shots and blasts pass over players. |
| `genetics.keepGenesOnDeath` | true | true / false | Spliced genes stay in your body when you die and respawn. |
| `genetics.phaseThroughWalls` | true | true / false | The Phase gene may dash through walls. Off: "This server keeps its walls." |
| `genetics.bulldozeBreaksBlocks` | true | true / false | The Bulldoze gene breaks the leaves, crops, flowers and cobwebs it walks into. Off: it only shoves. |
| `genetics.specimenPrinting` | true | true / false | The Body Printer's Template slot prints hosts from DNA Fractions. Off, the slot is locked: "Specimen printing is not licensed on this server." |
| `saw.allowBabies` | false | true / false | Babies may be sawn (as before 0.6.0). Off: "Child labour is against company policy. Come back when it's grown." |
| `staff.morale` | true | true / false | Morale moves with pay. Off: it never moves and every head shows Content; wages are still taken. |
| `staff.complaints` | true | true / false | Disengaged heads on plinths complain over their jars every two minutes. Off: they sulk in silence. |
| `heads.deskJobs` | true | true / false | Fed heads on plinths do their desk jobs. Off: titles, bells and lunch stay, desk jobs stop. |
| `heads.lookouts` | true | true / false | A head with no attack fits a Turret Pedestal as a Lookout. Off: "That head (Pig) has nothing to shoot with." |
| `heads.wardenDarkness` | true | true / false | A warden head at a Grievance gives Darkness to every player within 16 blocks when it shrieks. |
| `heads.livingLibrary` | true | true / false | Placed and station heads give one sample a day to a tool or a Leech Jar. Off: tools do nothing on heads. |
| `bodies.treadmillOutput` | 100 | 0 to 1,000 | What a Corporate Wellness Treadmill makes, in percent of its body's rate. |
| `staff.enabled` | true | true / false | Living staff can be hired. Off: the Lanyard refuses ("Staffing is not licensed on this server."), Time Clocks only keep time, every staff brain is off. |
| `staff.hireHostiles` | true | true / false | Hostile creatures can be hired at half their health. Off: "Head Office does not hire hostiles on this server." |
| `staff.maxPerPlayer` | 24 | 0 to 1,000 | Most living staff one player may employ. |
| `staff.maxPerClock` | 8 | 1 to 64 | Most staff on one Time Clock's roster. |
| `staff.thinkTicks` | 10 | 5 to 40 | Ticks between a worker's thinks. Higher is cheaper and slower. |
| `staff.clockSpacing` | 8 | 1 to 64 | Blocks needed between two Time Clocks, on the level. |
| `staff.siteRadius` | 16 | 8 to 16 | How far a site reaches from its clock on the level (8 up and 8 down). |
| `staff.detailSize` | 6 | 0 to 16 | Most staff on one player's detail. |
| `staff.detailShuttle` | true | true / false | A detail left far from home takes the company shuttle back to its clock. Off: it stays where it was left, on Hold. |
| `staff.secondment` | true | true / false | A Secondment Collar can be fitted and a jarred head seated on it. Off: the collar refuses, and heads already seated stand by where they are. |
| `staff.promotion` | true | true / false | A Team Lead of your own can be promoted to the Board. Off: "Promotions are frozen on this server."; reviews and grades go on. |
| `staff.promotedArrayCap` | 3 | 0 to 9 | Promoted heads per Cerebral Array that make the promoted rate; any more make their species' plain rate. |
| `staff.promotedArrayBonus` | 150 | 100 to 300 | What a promoted head makes at a Cerebral Array, in percent of its species' rate. |
| `staff.strikes` | true | true / false | Neglected sites go on strike at dawn (never in a world's first week). Off: no strikes. |
| `staff.boardUnionises` | true | true / false | A "unionise" motion that really carries walks out a site near the Array that already meets the strike test. Off: the motion is only words. |
| `staff.automationMorale` | true | true / false | With Vanilla Backport: staff and heads within 8 blocks of a wild copper golem that moved things lose 2 morale at dawn, 4 at most. Off: nobody loses morale; the Roster line and the Time and Motion Study go on. |
| `combat.lanceUnseatsHosts` | true | true / false | A lance's unseating hit (a charging spear, or any weapon in `#minecraft:spears` that knocks a rider off) takes a jar off its host body, Rover or Spider Walker. Off: hosts hold, as mechas, Neural Sockets and the Passenger Pod do. |
| `bodies.headlessChicken` | true | true / false | A chicken host nobody rides runs in circles round where it was cut. Off: it stands still like any host. |

</details>

<details><summary>Client values</summary>

| Key | Default | Range | What it changes |
|---|---|---|---|
| `photosensitive` | false | true / false | No flashing, tearing or static bursts in the link HUD; signal effects are shown as text. The swap is a plain crossfade. Also stops all camera movement from the mod's effects, and keeps the rest of the mod's motion small. |
| `staticIntensity` | 100 | 0 to 100 | How strong the link's static and scanlines are, in percent. |
| `handshake` | true | true / false | Play the Neural Handshake when first boarding a host. Off: a flat 5% sync. |
| `doloresVoice` | true | true / false | DOLORES speaks her lines aloud. Off: her lines show as text only. |
| `screenShake` | 100 | 0 to 100 | How much the mod's effects may move the camera (shake, kicks, field-of-view pulls), in percent. It also tones down, to no less than about a third, how much bodies, jars and tools in hand move. |
| `memos` | true | true / false | DOLORES's memos: a line in chat with a beep, the first time something new happens. Off: none are shown, and those missed are not sent again. |
| `hudNumbers` | false | true / false | Keep the numbers beside the jar's bars up all the time. Off: they show while a bar is under a quarter, while you hold **Sneak**, and for three seconds after a change. |
| `lanyards` | true | true / false | The staff badge on heads and stations that work for someone. Off: no badges are drawn for you. |
| `staffChalk` | true | true / false | The Clipboard's chalk lines round marked stops and areas while you hold one. |
| `staffNameplates` | true | true / false | A worker's given name over it when you look at it from close by. Off: no names (their stop lines still show). |
| `geneQuirks` | true | true / false | Hear other players' and hosts' gene quirks (the moos, oinks, croaks, sneezes and sobs). Off: only your own. |
| `hostFit.nautilus` | SHELL | SHELL / MOUTH | How your jar is fitted on a hosted nautilus: the Shell Mount on the crown or the Mouth Mount in the shell's opening (see [Lookout Necks and Shell Mounts](#lookout-necks-and-shell-mounts)). Only how it looks, and only for you. |
| `hostFit.zombie_nautilus` | SHELL | SHELL / MOUTH | The same, for the zombie nautilus. |

</details>

## Advancements

Eighty-one (a hundred and five with Vanilla Backport), in their own tab, starting at **Orientation Day**, which every employee is given the moment they
arrive. The steps from there to your first mecha are a career ladder: each says what to do next.

<details><summary>All advancements</summary>

| Advancement | Follows | How you earn it |
|---|---|---|
| **Orientation Day** | - | Arrive. Given on your first moment in the world. |
| **Steel Yourself** | Orientation Day | Get a **Surgical Steel Ingot** into your inventory. |
| **Stay Hydrated** | Orientation Day | Get a bottle of **Cranial Saline** into your inventory. |
| **Meat-Based Economy** | Steel Yourself | **Use** meat on a **Galvanic Pile**. |
| **Corporate Wellness** | Meat-Based Economy | Power a machine from a **Corporate Wellness Treadmill** (its owner, else the nearest player). |
| **Cardio Department** | Corporate Wellness | Be within 16 blocks of Treadmills making 100 FE/t between them. |
| **Take a Seat** | Meat-Based Economy | Place a **Separation Chair** beside a fed **Galvanic Pile** (fuel in it, or power made), or feed a pile next to a chair. |
| **Signed in Triplicate** | Take a Seat | Sign Form 27-B in the **Separation Chair**. |
| **Head Start** | Signed in Triplicate | Have the chair's cut go through. |
| **Entirely Head** (hidden) | Head Start | Saw a slime into a jar. "The jar holds the whole slime. The slime has opinions about this." |
| **Some Assembly Required** | Head Start | As a jar, fit a module from the **Jar menu**. |
| **Hands-Free No More** | Some Assembly Required | Fit a **Manipulator Arm**. |
| **Plugged In** | Head Start | Charge your jar: a fed Charging Dock, a Cradle, or redstone in the feed slot. |
| **Hands-On Management** | Head Start | Carry your own head in a **Head Satchel**. |
| **Back on Your Shoulders** | Head Start | Put your head back on with a **Suture Kit**. |
| **Cutting Remarks** | Head Start | Get a botched cut. |
| **Have You Tried Turning It Off and On Again** | Head Start | Lose the neuro-link while linked. |
| **Headless Horseman** | Head Start | Mount a horse, donkey, mule, llama or camel while linked. |
| **Headless Aviator** (hidden, with Vanilla Backport) | Headless Horseman | Ride a happy ghast into the clouds while linked. |
| **Head in the Clouds** | Head Start | Fly linked through the clouds with your head at least 48 blocks below and out of them, the link above 50%. |
| **Commuter** (with Vanilla Backport) | Head Start | Fly 500 blocks as a jar in the front seat of a happy ghast. |
| **Cargo Class** (hidden, with Vanilla Backport) | Commuter | Fly 100 blocks as a jar in a boat on a happy ghast's lead. |
| **Head and Shoulders Above** | Head Start | Fit a **Periscope Stalk** to your Collar Cam. |
| **Hostile Takeover** | Head Start | Board a mob host as a jar (shells and mecha don't count). |
| **Fully Synced** | Hostile Takeover | Reach 100% sync with a host. Sync grows 1% per 12 seconds of riding. |
| **Nose to the Grindstone** | Hostile Takeover | Dig up a seed on a sniffer host. |
| **Nose Job** (hidden) | Fully Synced | Reach 100% sync with a sniffer host. |
| **Relieved of Your Post** (hidden, with Vanilla Backport) | Hostile Takeover | Be unseated from a host by a lance. The body stayed on. |
| **Mula-sem-cabeça** | Hostile Takeover | Board the Headless Mule. Needs the Brazil Legends mod. |
| **Running Around Like a Headless Chicken** (hidden) | Hostile Takeover | Watch a headless chicken run for 10 seconds, within 16 blocks. |
| **Temp Agency** | Head Start | As a jar, climb into a Lunk, Rover or Spider Walker. |
| **Facilities Request** | Steel Yourself | Place an **Assembly Gantry**. |
| **Corporate Ladder** | Facilities Request | Assemble a mecha at the Assembly Gantry. |
| **Corner Office** | Corporate Ladder | Climb into a mecha's cockpit. |
| **Entourage** (hidden, with Vanilla Backport) | Corner Office | Play the Executive's premium jingle with four happy ghasts on its leads. |
| **Golden Parachute** | Corporate Ladder | Be thrown clear by your mecha's Golden Parachute: below 10% health, or wrecked. |
| **Frequent Flyer** | Corporate Ladder | Pilot a Kite in the air for 30 seconds in all. The time adds up over every flight of that Kite and does not reset when you land. |
| **Flight Deck** (with Vanilla Backport) | Frequent Flyer | Land a Kite on a happy ghast and take off from it again. |
| **Heavy Is the Head** | Corporate Ladder | Board a Colossus or an Executive. |
| **Chairman of the Board** | Heavy Is the Head | Assemble an Executive. |
| **Out for Blood** | Orientation Day | Draw 10 Blood Samples. |
| **Carbon Dated** | Out for Blood | Spin a Fossilised Sample in a Centrifuge. Every member of its team online earns it. |
| **Staff Number** | Out for Blood | Have any creature entered in the register: sample it, saw it, or place or fit its head. |
| **Before Records Began** | Staff Number | Hatch an excavated sniffer egg on a site of yours. |
| **Turning That Frown** (hidden, with Vanilla Backport) | Staff Number | Raise a ghastling to adulthood from the tears of one Grief Counsellor. |
| **Blood Bank** | Out for Blood | Bleed the same placed head on seven different days. |
| **Splice of Life** | Out for Blood | Have a Gene Splicer finish a serum from your library while you are within 16 blocks. |
| **Mutually Assured** | Splice of Life | Suffer a mutation from a serum. |
| **Synergy!** | Splice of Life | Inject a serum that holds both genes of a synergy pair. |
| **Chimera** | Splice of Life | Inject a serum into a mecha that leaves it carrying five or more genes. Any frame counts. |
| **Legendary Genes** | Splice of Life | Read a Legendary gene to 100% in your library. |
| **An Apology to the Cow** (hidden) | Out for Blood | Sample a cow, now that it counts. |
| **Complete Census** | Out for Blood | Sample all 77 species on the books. |
| **New Starters** (hidden, with Vanilla Backport) | Out for Blood | Sample every new arrival. Induction is mandatory. |
| **Off the Books** (hidden) | Complete Census | File a creature Head Office has no record of. |
| **Headhunter** | Staff Number | Jar the heads of 25 different species. |
| **Made to Order** | Splice of Life | Print a host from a DNA Fraction. |
| **Non-Human Resources** | Orientation Day | Hire your first member of staff with a **Staff Lanyard**. |
| **Prior Art** | Non-Human Resources | Find a Personnel Record (Fragment), or read one someone else found. |
| **Company History** | Prior Art | Read all twelve fragments of DORIS's records. |
| **Scouted** | Non-Human Resources | Hire a creature the Talent Scout pointed out. |
| **Airmail** (with Vanilla Backport) | Non-Human Resources | Have a happy ghast make 50 trips. It did not ask where to. |
| **Graduate Scheme** (with Vanilla Backport) | Non-Human Resources | Hire a grown happy ghast that shadowed one of your staff as a ghastling. |
| **Automation Is Coming** (with Vanilla Backport) | Non-Human Resources | Hire a copper golem. |
| **Restructuring** | Non-Human Resources | Let a member of staff go. |
| **Clocking In** | Non-Human Resources | Have a worker punch in at a **Time Clock**. |
| **In Writing** | Clocking In | Give a worker a **Job Card** by hand. |
| **Hieroglyphics** | In Writing | Have a zombie sort an item into a pictogram Drop-Off. |
| **Field Work** | In Writing | Have a sniffer on staff deliver a find to a Drop-Off. |
| **Away Day** | Clocking In | Take a detail of six more than 16 blocks out of their sites. |
| **Benefits Package** (with Vanilla Backport) | Clocking In | Rust-proof a copper golem on staff. That is the whole package. |
| **Act of God** (with Vanilla Backport) | Benefits Package | Have a copper golem on staff made younger by lightning at a Wellness Point. |
| **Long Service** (with Vanilla Backport) | Clocking In | See a copper golem on staff retire. It cannot come to its own leaving do. |
| **Emeritus** (hidden, with Vanilla Backport) | Long Service | Bring a Team Lead back from retirement. They kept the tie. |
| **Culture Fit** (with Vanilla Backport) | Clocking In | Have a Time Clock read a week off its Mascot. Posture is policy. |
| **Efficiency Savings** (hidden, with Vanilla Backport) | Clocking In | Have a Time and Motion Study find the copper golems ahead. |
| **Secondment** | Hostile Takeover | Seat a mob head on a host with a **Secondment Collar**. |
| **Truffle Season** | Secondment | Have a sniffer head seconded onto a pig find something. |
| **Team Spirit** | Secondment | A secondee reaches 100% team sync. |
| **Redundancy Package** | Secondment | Have a seconded head land safely under its canopy. |
| **Constructive Feedback** | Clocking In | Print a Performance Review. |
| **Middle Management** | Constructive Feedback | Have a member of staff reach Team Lead. |
| **Promoted to the Board** | Middle Management | Promote a Team Lead to the Board, and hold a Board Meeting. |
| **Industrial Action** | Clocking In | Have a strike. |
| **Collective Bargaining** | Industrial Action | End a strike by agreement. |
| **Closed Shop** (with Vanilla Backport) | Collective Bargaining | Settle a strike after hiring the copper golem it named. |
| **Pizza Party** (hidden) | Industrial Action | Give the Union Rep a cake without the back pay. |
| **Funny Money** (hidden, with Vanilla Backport) | Industrial Action | Offer Scrip to the Union Rep. |
| **Crossing the Line** (hidden, with Vanilla Backport) | Industrial Action | Have a strike name a copper golem that would not stop working. |
| **Employee of the Month** | Orientation Day | Hang a jarred villager on an **Employee Mount**. |
| **Pay Grade** | Employee of the Month | Pay a placed jarred head that is not a villager its wage by hand. |
| **Self-Funding** (hidden) | Pay Grade | Pay a sniffer head its wage with a seed it found. |
| **Truck System** (hidden, with Vanilla Backport) | Pay Grade | Pay eight staff in Scrip on one dawn. |
| **Family Values** | Pay Grade | Give a head a family photo: a decorated pot with a sherd of its kind. |
| **Green Fingers** | Pay Grade | Cheer a head up with a potted torchflower. |
| **Lunch Is Served** | Employee of the Month | Feed a jarred head on its plinth a Nutrient Broth Bucket. |
| **Neighbourhood Watch** | Lunch Is Served | Have a Lookout raise the alarm. |
| **Nose for Trouble** | Neighbourhood Watch | Have a sniffer raise the alarm on a hostile it cannot see. |
| **Paper Trail** (with Vanilla Backport) | Lunch Is Served | Have a Records Clerk file its first stack for you. |
| **Extended Leave** (with Vanilla Backport) | Lunch Is Served | Put nine heads on leave on three shelves side by side. |
| **Petty Cash** (hidden, with Vanilla Backport) | Lunch Is Served | Be logged by a piglin head for opening someone else's copper chest. |
| **Let Them Eat Cake** | Pay Grade | End a Grievance with a cake. |
| **Board Meeting** | Employee of the Month | Be within 16 blocks of a fed Cerebral Array holding five or more heads. |
| **Brain Trust** | Board Meeting | Be within 16 blocks of a fed Cerebral Array making 500 FE/t. |
| **Ask Me Anything** | Orientation Day | Pulse a face from a **Neural Socket** with **Ability**. |

</details>

Twelve more, one for each fragment of DORIS's records, have no display and never show: they unlock the handbook's
appendix pages. Advancements earned in an older world are kept.

## The Employee Handbook

Every new player is handed the **Employee Handbook** on their first day, once. It goes into the last free slot of
the hotbar, never the one in your hand (then your inventory; only a full one drops it at your feet). A lost copy is
crafted from a Book and a **Surgical Steel Blend** (shapeless, any crafting grid).

This is the Second Edition: ten chapters in the order you will need them (Orientation, Facilities, Life Support,
Separation, Life as a Jar, Getting Home, Temporary Staffing, Mecha Division, Research, Human Resources) and an
appendix, 70 entries.
Alongside the explanations it carries the company's paperwork: Form 1-A, the shopping list for one operation; Form
27-B, the chair's checklist; Form 12-M, which frame takes how many of each module; Form 3-P, the pilot's warnings;
Form 9-H, which host does what; Form 31-E, villager staff. Two memos from DOLORES, five Incident Reports, and the odd
footnote from DOLORES. Every key is shown as you have bound it.

With Patchouli installed it is a Patchouli book of 233 pages, with crafting pages for the things you make by hand and
the items themselves on show. DOLORES's memos then end in a "[Handbook]" link that opens it at the right page
(`/headinajar_handbook <entry>` does the same).

Without Patchouli it is a written book from Noggin & Sons with the same text in 225 pages, recipes in
words, and a contents page whose chapter names take you there when clicked.

**The appendix, A Short History of the Company** (in the book, the category Company History), holds the records of
Noggin & Sons (Holdings) Ltd., in liquidation, the firm here before us, kept by DORIS, the system before DOLORES. They
turn up in trail ruins: one brushing in 20, or one dig in 10 by a sniffer host inside a ruin, gives a **Personnel Record
(Fragment)**, one of twelve. Use it to read it: "[Record] DORIS: Fragment 7: ..." in chat and "Filed: Fragment 7. 3 of
12 on record." With Patchouli, each fragment you read becomes a page of the appendix, for you alone; the printed
handbook has the appendix's two opening pages only ("A printed handbook cannot grow: keep the paper."). A duplicate:
"Fragment 7 is already on file. Duplicates are paper." The Research chapter also gains The Fossil Record.

With Vanilla Backport and Patchouli, the Temporary Staffing chapter also files **Form 7-A: The Flight Plan** after
Riding a Host: one harness, four seats (the first steers, and a jar may take it), an Emergency Descent Policy (there
is none), altitude and snowballs, and Incident 0721: "A jar was left on the roof of a ghast overnight. The ghast did
not move. Neither did the jar. Both report this as a good night. No action required." DOLORES adds: "Happiness is a
job title." The printed handbook leaves it out.

With Vanilla Backport and Patchouli, Human Resources also files **Form 52-C, the Copper Addendum**, after the
Incident Reports: hiring a copper golem and its Home Desk, its wage of one copper nugget a day, its duties, wax,
retirement and the pension, recall by axe, and the Wellness Point. DOLORES adds: "Automation does not need dental."
The printed handbook leaves it out.

Both read in your game's language, English or Brazilian Portuguese.

![The Employee Handbook, second edition, open in Patchouli on its landing page: the welcome text and the chapter icons](docs/images/handbook.png)

## Other mods

None is needed. Each hook turns on only when its mod is there.

- **JEI:** an information page for every machine and most of the company's items: the Separation Chair, Life Support
  Cradle, Saline Mixer, Body Printer, Downsizing Tank, Galvanic Pile, Leyden Jar, Tesla Node, Surgical Wrench, Charging Dock, Relay Mast
  and Mk II, Signal Jammer, Body Locker, Safety Placard, Assembly Gantry, Centrifuge, DNA Sequencer, Gene Splicer,
  Injection Rig, Leech Jar, Turret Pedestal, Cerebral Array, Board Room Core, Employee Mount, Neural Socket; the four
  jars; Cranial Saline and its bucket, the Glass Patch, the Suture Kit and the Replacement Blade; the Manipulator Arm
  and the Body Recall Beacon; the Surgical Saw, Syringe, Precision Syringe, Serum Cassette, Plasma Vial, Neural Lace
  and Embalming Fluid; the three Utility Shell chassis; the Entangled Pair, Quantum Knot, EMP Grenade and Jarred Head;
  and one shared page for all eight mecha frames. Every recipe shows up in JEI as usual.
- **Jade:** six lines, each can be switched off in Jade's settings. A mecha's battery, heat and mass against its load
  rating. A host's freshness and sync, and the abilities riding it would give, with the sync each opens at
  ("Abilities: Teleport (50%) Teleport (further) (75%)"). Your own set-down head's saline and glass, shown to you
  alone. Whose body or corpse this is. The genes any creature, player or mecha carries. The head working a Turret
  Pedestal, Employee Mount or Neural Socket, and a villager's profession ("On staff: Librarian"). Since 0.8.4 a host
  also names the fitting it wears ("Fitting: Equine Depot Yoke", "Fitting: Equine Depot Yoke, with Reducer Bushing"),
  a placed downsized head says "Downsized: 60%", and a Downsizing Tank at work how far along it is ("Downsizing: 40%").

  ![Two views with Jade: a headless enderman host with its freshness, sync and abilities; and your own set-down head with its saline and glass, the link bar under the box](docs/images/jade.png)

- **Curios:** the **Head Satchel** can be worn in the belt slot and counts as carried there. Goggles count only on
  your jar, so the mod offers no Curios head slot for them (goggles left in one from an older world come back to
  you when you join: into your inventory, or your Ender Chest if it is full, or at your feet, where they never
  despawn and wait, in creative too, until you have room; a line in chat says where).
- **Patchouli** (any version): the Employee Handbook as a Patchouli book, with recipe pages, and DOLORES's memos link to it.
- **Entity Model Features**, and packs built on it such as **Fresh Animations** (player extension): they keep
  animating you while you carry your head; only your arms stay on the jar. They do not animate a headless body, which
  keeps its own waiting, fidgets and fall, and a host's head stays hidden on a re-modelled creature too.
- **First-person arm mods** such as Punchy: while your head is in your arms, you see just your own two hands on the jar.
- **Camera Overhaul** and **Perception:** with either installed, the mod's own camera shake is halved.
- **Mobs that become hosts** (each needs its mod):
  - Aether: Flying Cow, Moa, Phyg
  - Brazil Legends: Capelobo, Headless Mule (takes a jar without any sawing), Mapinguari, Saci Pererê
  - Friends & Foes: Copper Golem, Tuff Golem, Wildfire
  - Mowzie's Mobs: Foliaath, Grottol
  - Mutant Monsters: Mutant Creeper, Mutant Enderman, Mutant Skeleton, Mutant Zombie
  - Naturalist: Alligator, Bear, Elephant, Giraffe, Komodo Dragon, Lion, Rhino, Tiger
  - OreSpawn: Baryonyx, Cryolophosaurus, Emperor Scorpion, Mothra, Spider Robot, T. Rex
  - Plants & Zombies: Chomper, Gargantuar, Peashooter, Sunflower
  - The Bumblezone: Beehemoth
  - Twilight Forest: Boar, Deer, Minotaur, Skeleton Druid, Troll, Yeti
- **Genes from other mods:** Moa Wings (Aether's Moa), Saci Whirl and Mule Fire (Brazil Legends), Frost Breath
  (Mowzie's Frostmaw, Friends & Foes' Iceologer), Mutant Might (Mutant Monsters), Pachyderm Hide (Naturalist's
  Elephant, Rhino, Hippo), Photosynthesis (Plants & Zombies' Sunflower, Marigold), Regrowth (Twilight Forest's Hydra),
  Blazing Soul (L_Ender's Cataclysm's Ignis), Atomic Breath (OreSpawn's Godzilla). Creatures from Twilight Forest,
  Friends & Foes and OreSpawn also carry some vanilla genes.

### Vanilla Backport (the supplier)

Vanilla Backport brings creatures from newer Minecraft to 1.21.1 under
their own names. Head Office calls it **the supplier**, and the supplier has not been told. It is optional: Head in a
Jar never requires it, and without it the game plays exactly as 0.7.2 did. The version tested is **Vanilla Backport
1.2.2** (with its Platform library 1.4.2) on NeoForge 1.21.1; older versions are refused at start-up.

With it installed:

- The creaking, happy ghast, copper golem, nautilus, zombie nautilus, camel husk, parched and sulfur cube each have a
  title, department, blood type, jar and their own refusals, instead of reading "General Staff"; seven of them can be
  hosts, and six can be hired with a Staff Lanyard.
- The Directory gains a New Arrivals row and a hidden advancement, New Starters. The Complete Census stays at 77.
- Copper chests and shelves work as Pick-Ups and Drop-Offs for staff.
- A charging spear can unseat a jar from its host (the Unseating Policy; `combat.lanceUnseatsHosts`).
- `/headoffice status` lists the new arrivals on file.
- Desk Dressing gains four rows: the firefly bush, the potted open eyeblossom, cinnabar and sulfur (see
  [Heads at work](#heads-at-work-the-bell-lunch-and-desk-jobs)). With its Mounts of Mayhem content, a trail-ruin fossil
  is never a zombie horse.
- **The company ghast** (0.8.3). A jar rides a harnessed happy ghast in the front seat, and the Courier delivers your
  body to the seat behind (see [Getting about as a jar](#getting-about-as-a-jar)). A hired one is **Air Freight** in
  Logistics, in a hi-vis band, the lanyard and, at Team Lead, a navy tie, with a cargo net under it (see [The
  workforce](#the-workforce)). Its head is the Chief Happiness Officer (see [Heads at
  work](#heads-at-work-the-bell-lunch-and-desk-jobs)). A dried ghast made of a Grief Counsellor's tears hatches a
  ghastling on file, in water or in a Life Support Cradle (see [Life Support Cradle](#life-support-cradle)); it can
  shadow your staff and graduate as an Associate. Its gene is Cloud Nine (see [Genetics
  Department](#genetics-department)).
- A Kite can land on a hovering happy ghast and take off again (**Flight Deck**); the Executive keeps an entourage of
  up to four happy ghasts on its leads, tied on with **Sneak** + **Use**, which put on Executive Shades and bob in
  step when it plays its jingle (**Entourage**: "Four is an entourage. Five is a parade."); a jar in a boat on a happy
  ghast's lead is lifted with it (**Cargo Class**).
- **The copper workforce** (0.8.4). A hired copper golem sorts the post from its Home Desk on its own Contract Sorting
  card, for a copper nugget a day or for Scrip, and wears the lanyard and a Hard Hat drilled for its antenna (see [The
  workforce](#the-workforce)). Honeycomb is its benefits package; fully green, it retires as a statue that keeps its
  file and draws a pension, comes back with an axe, and, by a Time Clock, sets the site's week as its Mascot. Wild
  golems working for nothing worry the staff and cross picket lines, and a marked lightning rod is a Wellness Point
  (see [Careers](#careers-grades-the-board-grievances-and-strikes)). Its head is the Records Clerk, Jarred Heads go on
  leave on shelves, and a piglin head guards the copper chests (see [Heads at
  work](#heads-at-work-the-bell-lunch-and-desk-jobs)). Its genes are Filing Instinct and Patina (see [Genetics
  Department](#genetics-department)). Form 52-C, three Board motions and complaints about automation come with it, and
  a creaking can be sawn into a host while you watch it.
- Form 7-A in the handbook, two Board motions, three placard notices for new starters, and the Treadmill's line for
  the happy ghast.
- **Fittings** (0.8.4): every new arrival that can be a host is fitted like the rest (see [Host
  fittings](#host-fittings)): the happy ghast's Rideshare Lookout Neck, the copper golem's hazard-striped deck, the
  nautilus's Shell or Mouth Mount, and small fittings for a downsized head on a copper golem or a nautilus.
- Without it, 0.8.4 still brings the host fittings, Downsizing, heads at their true size, the Uniform Allowance and three
  more placard notices,
  and 0.8.3 the snow golem's jobs, tears that carry their donor, Head in the Clouds for any flier, the Tethered Post and its own placard notices.

Everything is filed under the creatures' `minecraft:` names and loads only when they exist, so a world that drops the
supplier keeps its heads as "Discontinued model" until it comes back.

## Sounds

The mod brings its own sounds, and every one has a subtitle in English and Brazilian Portuguese. None borrows another
thing's subtitle any more: where the mod still plays a sound from the game, it is under a name that says what you
hear (no bees, beacons or anvils standing in). Below, sounds are named by their subtitles.

- **The Separation Chair**, for every move of the operation, from "Barrier lowers" to "Head plops in", and
  **DOLORES**, who talks you through it aloud in English or Brazilian Portuguese (whichever your game is in). The
  patient hears her muffled. Her volume is the Voice/Speech slider in Music & Sounds, and `doloresVoice` in the client
  config turns her off; her lines still show on screen. A memo from her arrives with "DOLORES sends a memo".
- **The company jingle** ("Noggin & Sons jingle") when an operation ends and when the Body Printer finishes a body; a
  botched operation gets "Jingle goes wrong"; and when your jar runs flat, you alone hear "Jingle signs off". The
  "Desk bell dings" after the saw's cut, an embalming and a suture.
- **The head and the body:** a head popping off ("Head pops off"), the Surgical Saw ("Surgical Saw cuts", "Saw snips
  through"), a jar locking onto a host and letting go ("Jar locks on", "Jar unlocks"), the handshake's jingle and its
  buzz (heard only by you), a body powering down and up and slumping ("Body slumps"), the flies round a ripe host
  ("Flies buzz"), a syringe jab, a serum taking or being rejected ("Serum takes", "Body rejects serum"), and the jar's
  glass ("Jar glass takes a knock", "Jar glass patched", "Jar shatters"; a badly cracked jar "Jar drips").
- **A jar getting about:** its Wheels folding down and away ("Jar wheels fold down", "Jar wheels fold away") and
  whirring faster as it drives ("Jar wheels whir"), a jar tipping over, rolling and righting itself ("Jar tips over",
  "Jar rolls", "Jar rights itself"), the Propeller ("Propeller whirs"), Hop Springs ("Hop Springs release", "Jar
  lands"), and the Shock Lid ("Shock Lid zaps").
- **The link, heard in your head:** a weak link is static that follows its strength: "Link hisses" under 70%, "Link
  crackles" under 40%, "Link breaks up" under 20%, swelling at the very moments a click is lost; then "Link lost" and
  "Link restored". `staticIntensity` in the client config and the Noise Filter turn it down with the picture's static.
  Swapping, Telekinesis taking hold, humming, throwing and letting go, the Lacrimal Laser and arcing Tesla Nodes have
  their own sounds too.
- **The Neural Socket is a switchboard:** "Switchboard connects" when a jar plugs in and "Switchboard disconnects"
  when it leaves, a click for each channel switched on or off ("Socket channel on", "Socket channel off"), each face at
  its own pitch. A zombie head in it ticks once a second ("Socket clock ticks") and groans now and then ("Socketed
  zombie groans").
- **Every company machine at work**, from the Galvanic Pile's press to the Cloakroom's bell, and its refusal rattle; a
  turret locking on ("Turret locks on"). A room full of machines stays listenable: identical machines close together
  are heard as one, at most six machine sounds play at once, nearer and louder first, and idle sounds (a socket's
  clock, an unpaid employee's sigh) are rationed to a few a second. The company's big moments (the jingles, a mecha
  booting, the chair's cut) briefly turn the machines nearby down.
- **Every mecha frame and shell at work**, each with its own: footsteps, servos, the Hopper's pogo spring, the
  Bulwark's grab and throw ("Mecha cracks its neck"), the Colossus's knee spades ("Knee spades dig in"), the
  Executive's premium jingle and "Shoe taps impatiently", the Wheelhouse's engine and horn ("Horn: beep-beep"), the
  Skitter's line gun and reel, the Kite's wingbeats and talons, the Chimera's sniff and gulp ("Graft goes down well"),
  the Lunk's filing drawers ("Filing goes everywhere"); "Mecha powers up" ending on the company jingle, "Vents steam",
  "Jump jets fire", "Missiles launch", the Arc Cannon ("Arc Cannon charges", "Arc Cannon cracks", "Arc jumps"; no thunder),
  the Plasma Lance ("Plasma Lance burns") and the Tesla Coil ("Tesla Coil zaps"), "Hot metal ticks" on a hot machine,
  "Mecha sparks" on a damaged one, the Gantry's "Plating patched" and its arm's telescopes ("Gantry arm extends",
  "Gantry arm retracts"), the eject klaxon and the Golden Parachute's canopy; genes splicing, something
  mutating, the Board murmuring, staff complaining.
- **Answers:** "Noggin & Sons declines" when something is refused, "Noggin & Sons approves" when a lab machine
  finishes or the Body Locker takes a body, a tap on the glass when a bare jar reaches for something, a gurgle in the
  jar when a key has no module behind it, and, heard only by you, "Management coughs" for a warning and "Alarm sounds"
  when the next knock may be the last.
- **The Secondment Collar** clasps shut with "Collar fitted"; a seconded jar seats with the jar's own twist and seal,
  and the Redundancy Package opens and folds with the Golden Parachute's sounds, higher. Nobody has listened to the
  clasp in the game yet.
- **Careers (0.7.2):** a strike's crowd ("Staff chants") under each striker's own voice, the Union Rep's small cheer
  ("Union Rep accepts terms"), a rubber stamp and a sigh for a grievance ("Staff files a grievance"), and DOLORES's
  two ceremony lines aloud in English and Portuguese. The Spider Walker's pads land with a metal thump. Nobody has
  listened to the chant, the cheer or the stamp in the game yet.
- **The company ghast (0.8.3):** Cloud Nine's carriers hum the company jingle in the rain ("Someone hums the jingle"),
  a new sound. The rest is the game's own: the happy ghast's coo as it catches its wage, the ghast's moan when a tear
  runs, the snowball's throw, the jar's knock as the booster seat buckles.
- **The copper workforce (0.8.4):** Filing Instinct's carriers tink when they file ("Colleague tinks"), a new
  sound. The rest is the game's own: the copper golem's spin when it is rung, a step lower each stage, the chest lids
  it opens, a dispenser's launch as a Records Clerk files, the wax and the axe.

## Release notes

The notes for every release are also kept in [CHANGELOG.md](CHANGELOG.md).

### What's new in 0.8.4 · The Copper Workforce

The company has taken on the copper golem. Nobody asked the copper golem. With Vanilla Backport installed, a copper
golem you built can be hired to sort the post from its own copper chest for one copper nugget a day, rust-proofed with
honeycomb (that is the whole benefits package), and, when it goes fully green, retired as a statue that keeps its file
and asks about its pension. The union has noticed the golems that work for nothing, the wellness programme runs on
lightning, and a statue by the Time Clock now sets the mood of the week. A hired golem is easy to tell from a wild one:
it wears the lanyard, a Hard Hat with a hole for its antenna, and the tired eyes of its age. Some of it needs no other
mod at all: the Uniform Allowance and three new Safety Placard notices.

Three more things came out of the same budget meeting, and none needs another mod: every host now wears its jar in a
fitting made for its body; the Downsizing Tank wrings a jarred head, yours included, down to 60%, for the small staff
who were carrying a jar bigger than they are; and every head is now its true size in its jar, the big ones in an
Overflow Bell at no cost to the company, and the machines that employ them rebuilt around them.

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

- 0.8.3 worlds open with nothing lost, with or without Vanilla Backport; a giant's head from one is drawn reduced on
  intake, "before records began". A 0.8.4 game can join a 0.8.3 server, as long as both have Vanilla Backport or
  neither does; there it plays as 0.8.3 does, though it still draws what your game draws by itself: the host fittings,
  heads 1:1 and their Overflow Bells, the jars on a shelf, and a hired copper golem's lanyard and tired eyes. A held head's bell and intake lines, and the intake band on its icon, need a 0.8.4
  server. It also sits where 0.8.3 seats a rider, below the fitting it draws: in first person on a fitted horse or
  ghast you see the inside of the yoke or the Lookout Neck. A 0.8.3 game cannot join a 0.8.4 server: it stops at
  "Connection Lost" (the server has three new items, Noggin & Sons Scrip, the Long Service Certificate and the Reduced
  Jar; a new machine, the Downsizing Tank, with its screen; two new kinds of item data, a retiree's file and the
  Mascot's; and a new sound, Filing Instinct's tink). Update both.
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

<details><summary>What changed in 0.8.3, 0.8.2, 0.8.1, 0.8.0, 0.7.2, 0.7.1, 0.7.0, 0.6.3, 0.6.2, 0.6.1, 0.6.0, 0.5.4, 0.5.3, 0.5.2, 0.5.1, 0.5.0, 0.4.0, 0.3.0 and 0.2.0</summary>

### What's new in 0.8.3 · The Company Airship

The company has acquired the happy ghast. Nobody told the happy ghast. With Vanilla Backport installed, a happy ghast
can now carry a jar, haul freight for a snowball a day, cheer up a whole department from inside a jar, and be grown
from a sad colleague's tears in a Life Support Cradle. A company ghast is easy to tell from a wild one across a
valley: it wears the band, the lanyard and, if it has earned one, a tie. Some of it needs no other mod at all: the
snow golem goes to work, tears remember who cried them, a fence post becomes a line manager, and the Safety Placard
has three new notices.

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

- 0.8.2 worlds open with nothing changed, with or without Vanilla Backport. A 0.8.3 game can join a 0.8.2 server, as
  long as both have Vanilla Backport or neither does; there it plays as 0.8.2 does (the placard goes from its last
  notice back to the first, tears carry no donor, and a hired happy ghast is no Air Freight), though it already
  dresses that server's hired happy ghasts in the Hi-Vis Band and the lanyard. A 0.8.2 game cannot join a 0.8.3
  server: it stops at "Connection Lost" (the server has a new block, a new kind of item data, the tears' donor, and
  a new sound, Cloud Nine's hum). Update both.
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

### What's new in 0.8.2 · The Heritage Department

Archaeology joins the company. Brushing old ruins now turns up fossils to spin into DNA, the records of the firm
that was here before Noggin & Sons, and sniffer eggs that hatch straight onto the payroll. Pottery sherds label your
chests, what you put on a desk changes how its head feels, and the mecha leave a find where it lies. None of it needs
another mod: archaeology, sherds, decorated pots and sniffer eggs are all in Minecraft 1.21.1.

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

- 0.8.1 worlds load with nothing changed, with or without Vanilla Backport. A 0.8.2 game can join a 0.8.1 server, as
  long as both have Vanilla Backport or neither does; there it plays as 0.8.1 does: a sherd opens a Drop-Off as it
  always did, heads do not look at their photos, and the Scoop and the Drill still dig suspicious blocks, finds and
  all. A 0.8.1 game cannot join a 0.8.2 server: it stops at "Connection Lost" (the server has new items, and a new
  creature: the Mirror Image's decoy). Update both.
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

### What's new in 0.8.1 · The Sniffer Division

The sniffer goes to work. Ride one as a host, hire one to dig for seeds, put its head on a turret or the Board. None of
it needs another mod: the sniffer, its eggs, torchflowers and pitchers are all in Minecraft 1.21.1.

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

- 0.8.0 worlds load with nothing changed. A 0.8.1 game and a 0.8.0 server can join each other either way, as long as
  both have Vanilla Backport or neither does. On a mixed pair the sniffer host's Dig and Scent and the Survey job only
  work when both are 0.8.1, so update both.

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

### What's new in 0.8.0 · The Supplier Contract

Head in a Jar now works with Vanilla Backport, which brings the newer Minecraft creatures to 1.21.1. Head Office calls
it "the supplier". It is optional: without it nothing changes, and with it every new creature gets its proper file
instead of being treated as a generic one.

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

### What's new in 0.7.2 · The moments

Your staff now have careers. They earn grades by working, get promoted to the Board in a short ceremony, file
grievances when they are neglected, and go on strike when a whole site is.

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

- **This page in Brazilian Portuguese:** [README.pt-BR.md](README.pt-BR.md).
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
- Staff hired before 0.7.2 start as Interns with the tasks they have done, so a long-serving worker may be "Review
  due" on day one.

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

### What's new in 0.7.1 · Secondment

Put a jarred head on a headless body with the Secondment Collar, and the head drives the body as a member of your
staff: the head brings the skills, the body brings the hardware.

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


### What's new in 0.7.0 · The workforce

Hire living creatures as staff. Give them a Time Clock, a job on a card and a shift, and they haul, sort, farm and
keep watch on your site while you do something else.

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

### What's new in 0.6.3 · Bodies at work

Every headless body now has a trick of its own, a chicken sawn without a jar runs about as chickens do, and a
headless body can walk a Treadmill to make power for your machines.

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
- Riding it, a lead or a Treadmill stops it. The server value `bodies.headlessChicken` turns it off.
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

### What's new in 0.6.2 · DNA for every mob

Every natural vanilla creature now carries a gene you can sample and splice. The Gene Splicer is sorted by
department, the DNA Sequencer keeps a Staff Directory of every creature, and the Body Printer can print a host from a
sample.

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
- Going back to 0.6.1 drops the new genes from serums and bodies and empties a Body Printer's Template slot.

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

### What's new in 0.6.1 · Heads at work

Placed heads go to work. Ring one and it talks; give it lunch and it does a desk job. Any head can keep watch from a
Turret Pedestal, and every head gives a little blood once a day.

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

- Worlds from 0.6.0 load as they are. A trophy head does nothing new until it is fed or rung, except that a Leech
  Jar beside it now draws it once a day.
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

### What's new in 0.6.0 · Foundations

The Surgical Saw now says why it will not cut, every creature's head shows in its jar, and every creature the company
touches gets a staff file. Heads can be put on the payroll and wear the company's badge.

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

- Worlds from 0.5.4 load as they are. Heads in them appear in jars that looked empty.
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

### What's new in 0.5.4 · Corrections to the minutes

A small release of corrections. The Board can now vote a motion down, the wrong sampling tool names the right one,
and a mecha's Hemo-Syringe keeps the same rules as the hand syringes.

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

- 0.5.4 changes no saved data and nothing that passes between game and server.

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

### What's new in 0.5.3 · Dents from every side

Damaged machines show their dents from every side, the Assembly Gantry's arm welds each part as it lands, and the
jar's screen gets out of your way.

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
- 0.5.2 and 0.5.3 connect to each other, either way round.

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

### What's new in 0.5.2 · Bolder dents

Dents read plainly on every mecha and now on the Utility Shells too, the Gantry's arm is finished, and the Surgical
Saw gives you a fair chance to stop at half health.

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
- 0.5.1 and 0.5.2 still connect to each other, either way round; a 0.5.1 game sees the shells clean.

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

### What's new in 0.5.1 · Wear and tear

A damaged mecha now shows where it was hit and limps when it is nearly wrecked, the Assembly Gantry reaches the tall
frames, and one rule decides who may pick up another player.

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
- Client and server must both be on 0.5.1. A 0.5.0 game and a 0.5.1 server (or the other way round) decline to
  connect, the disconnect screen naming Head in a Jar's channels as the mismatch.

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

### What's new in 0.5.0 · The mecha line

All eight mecha frames, the three Utility Shells and the Assembly Gantry are rebuilt and fully animated. Every sound
has a subtitle, DOLORES pages you when something important happens, and the screen and the handbook say what is going
on.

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

- Worlds from 0.4.0 load as they are. Goggles left in the old Curios head slot come back to your inventory, Ender
  Chest or feet.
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

### What's new in 0.4.0 · The machines

All twenty-two company machines are rebuilt as working machines: their parts move when they work, each has its own
sounds, and a lamp on its front says what it is doing. Most now stand two blocks tall.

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

- Worlds from 0.3.0 load as they are. A machine placed under a block keeps working at one block tall and takes its
  upper half within two seconds of the block above being cleared.
- Bodies already in a Body Locker go to anyone, as before.

<details><summary>Full details</summary>

- **The twenty-two machines** run from the Galvanic Pile to the Leech Jar; each has its own sounds.
- **New refusal lines:** an empty Charging Dock, cooked food at the Galvanic Pile, an empty bucket at a Saline Mixer
  with too little saline.
- **Tesla Nodes:** a pair linked in an older world finds its sender on the first tick.

</details>

### What's new in 0.3.0 · Fair warning

Telekinesis and the big moments are drawn properly now, and the game warns you before something costs you your head.

<img src="docs/images/telekinesis.gif" width="600" alt="Seen from behind and to one side, a jar lifts a cow on a glowing line, swings it round in front of itself and throws it">

#### New

- **Telekinesis you can see.** A held creature, item or block hangs in front of the jar on a glowing line and swings
  with its weight. The ability key sets it down, attack throws it.
- **Effects for the big moments.** Swapping between body and head, the Lacrimal Laser, the arcs between linked Tesla
  Nodes and a guardian turret's lock beam are drawn properly now, most with their own sounds.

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

### What's new in 0.2.0 · A new chair

The Separation Chair is rebuilt and fully animated, its attendant DOLORES talks you through the operation, and things
that did nothing when clicked now say why.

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

- Older saves load: a mecha charged above its new battery size starts full.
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

</details>

## Building from source

Requires JDK 21.

```bash
./gradlew build
```

The jar lands in `build/libs/`. Gradle downloads everything the build needs, including the jars the optional
integrations compile against (JEI, Jade, Curios, Patchouli, Entity Model and Texture Features, Shoulder Surfing
Reloaded) from each project's own Maven repository, so the first build needs an internet connection. None of them is
needed to play: the mod requires only NeoForge and GeckoLib.

## License

All rights reserved for now.
