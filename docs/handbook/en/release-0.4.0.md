[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.4.0 · The machines

[New](#new) · [Changed](#changed) · [Updating](#updating)

All twenty-two company machines are rebuilt as working machines: their parts move when they work, each has its own
sounds, and a lamp on its front says what it is doing. Most now stand two blocks tall.

<img src="../../images/machine_row.png" width="600" alt="The company machines standing in a row by day, the Separation Chair nearest, the rest running away into the distance">

## New

- **The machine line, rebuilt.** From the Galvanic Pile to the Leech Jar, presses, paddles, dishes, shutters and
  spools move when they work, and a lamp on the front says ready, working, waiting or short of power.

  <img src="../../images/galvanic_pile.gif" width="420" alt="A Galvanic Pile at work: the press screw turning a quarter at a time, sparks at the terminals, the lamp pulsing amber">

- **Machines that watch you.** Relay Masts turn their dishes along the link they carry, the Signal Jammer's turbine
  spins up when it cuts a link, a Turret Pedestal patrols and swings onto its target, and a placed Jarred Head turns
  to look at you.

  <img src="../../images/relay_mast.gif" width="420" alt="A Relay Mast turning its dish round">

- **Tesla Nodes face each other.** Each node's ball turns to its partner and the arc runs ball to ball.

  <img src="../../images/tesla_node.gif" width="420" alt="Two linked Tesla Nodes facing each other, a crackling arc running between their balls">

## Changed

- **Most machines are two blocks tall.** Leave the block above free when you place one: "No headroom. Needs two
  blocks of height." Clicks, hoppers, pipes and cables work on either half.
- **Every refusal shows on the machine:** a red lamp for two seconds and a rattle of the part concerned, with the
  line that says why.
- **The Body Locker keeps a body for its owner.** A body checked in from now on goes back only to whoever checked it
  in, or to someone they trust (`/headoffice trust`).
- **The Injection Rig takes a moment.** The shot lands a second and a half after **Inject**; step away and it is
  called off, with nothing used.

  <img src="../../images/injection_rig.gif" width="420" alt="An Injection Rig swinging its syringe arm out and back">

- **The Safety Placard's notices are painted on the board**, in English or Brazilian Portuguese with your game.

  <img src="../../images/safety_placard.gif" width="420" alt="A Safety Placard on a stone-brick wall, its painted notice changing again and again, starting with &quot;HEADS MUST BE SECURED AT ALL TIMES&quot;">

## Updating

- Worlds from 0.3.0 load as they are. A machine placed under a block keeps working at one block tall and takes its
  upper half within two seconds of the block above being cleared.
- Bodies already in a Body Locker go to anyone, as before.

<details><summary>Full details</summary>

- **The twenty-two machines** run from the Galvanic Pile to the Leech Jar; each has its own sounds.
- **New refusal lines:** an empty Charging Dock, cooked food at the Galvanic Pile, an empty bucket at a Saline Mixer
  with too little saline.
- **Tesla Nodes:** a pair linked in an older world finds its sender on the first tick.

</details>

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
