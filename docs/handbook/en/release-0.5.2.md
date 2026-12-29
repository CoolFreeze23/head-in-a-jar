[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.5.2 · Bolder dents

[Changed](#changed) · [Fixed](#fixed) · [Updating](#updating)

Dents are easier to spot on every mecha, and Utility Shells dent too. The Gantry arm is complete. The Surgical Saw gives you a chance to stop at half health.

## Changed

- **Dents that read on every frame.** The Hopper, the Kite, the Skitter and the Chimera showed their dents only
  faintly; from five and eight blocks they now read nearly as plainly as the Bulwark's.
- **The Utility Shells dent too.** The Lunk, the Rover and the Spider Walker dent on the side they were hit from most,
  and the dents go when the shell is whole again.
- **The Assembly Gantry's arm, finished off.** Its rods are now steel as thick as the arm, its telescopes are heard,
  and it welds the heavy frames' shoulders as they land.

  <img src="../../images/gantry_colossus.gif" width="420" alt="From the front-right, a Colossus builds itself on the Assembly Gantry; the arm's upper arm and forearm slide out on steel until its head stands at the Colossus's chest and shoulders, welding each part home; then the turntable turns the frame round for its last shoulder module">

- **The Surgical Saw takes a creature at half its health or less.** Below a quarter was often a narrower gap than one
  weapon hit. Now a fist or any sword leaves a cow, pig, sheep, villager, skeleton or zombie at half or less for at
  least one hit before the hit that kills it.
- **The Employee Mount says how it hangs:** hold **Sneak** as you use it on the machine. Its tooltip, the handbook and
  the README say so.
- **The Gantry's wall refusal is shorter**, so it fits the action bar at GUI scale 3: "The frame's head would be in
  the blocks beside the pad. Clear them."

## Fixed

- **Parked machines keep their quick shadows after a portal** with the BSL shader pack.
- **A jar on the Charging Dock looks past the dock, not into it**, so your clicks and Telekinesis no longer go to the
  dock.
- **A Suture Kit held on past the stitch stays quiet** instead of saying your head is already on.

## Updating

- Worlds from 0.5.1 load as they are.
- Clients and servers on 0.5.1 and 0.5.2 can connect in either direction. Players on 0.5.1 see shells without dents.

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

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
