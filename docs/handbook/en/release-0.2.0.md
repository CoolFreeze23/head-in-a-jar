[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.2.0 · A new chair

[New](#new) · [Changed](#changed) · [Fixed](#fixed) · [Updating](#updating)

DOLORES talks you through the rebuilt Separation Chair as the hood scans your head and the claw lowers it into the jar. When a click fails, the game tells you why.

<img src="../../images/operation.gif" width="600" alt="The Separation Chair at work: the barrier comes down, the hood scans the patient, the claw carries the head into the jar on the tray">

## New

- **A new Separation Chair.** The barrier comes down, the hood scans you, the blade swings, and a claw carries your
  head into the jar on the chair's tray, then hands it to you. Everyone nearby sees the same operation at the same
  moment.
- **DOLORES speaks.** The chair's attendant talks you through the operation out loud, in English or Brazilian
  Portuguese; the patient hears her muffled.
- **The handbook on your first day.** Every player is handed the Employee Handbook when they first join.

## Changed

- **Every click answers.** Things that used to do nothing when clicked now say why not and what to do instead, in one
  short line. A bare jar can now work every Noggin & Sons block with a menu or a status.
- **The power numbers, on one scale.** Mecha batteries are a quarter of their old size and charge on the Assembly
  Gantry; jars, shells and machines were rebalanced to match.
- **And more:** the Charging Dock charges a jar standing on it or a head set down on it, and getting out of a mecha or
  a shell puts you beside it.

  <img src="../../images/charging_dock.gif" width="420" alt="A head in its jar on a Charging Dock: the knife switch closes and the dial needle climbs">

## Fixed

- **The jar crash is fixed.** Placed jarred heads, and turrets, mounts, Arrays and sockets holding a head, no longer
  crash the game when they come into view.

## Updating

- Older saves still load. If a mecha had more charge than its new battery can hold, it starts with a full battery.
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

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
