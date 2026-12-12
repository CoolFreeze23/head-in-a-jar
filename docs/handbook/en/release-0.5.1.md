[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.5.1 · Wear and tear

[New](#new) · [Changed](#changed) · [Fixed](#fixed) · [Updating](#updating)

A damaged mecha now shows where it was hit and limps when it is nearly wrecked, the Assembly Gantry reaches the tall
frames, and one rule decides who may pick up another player.

<img src="../../images/limp.gif" width="600" alt="From the front, a Bulwark dented along its left flank limps towards you, its left boot dragging and its left arm hanging">

## New

- **Wear and tear you can read from across the yard.** A damaged mecha's panels dent on the side it was hit from
  most, worse at three quarters, half and a quarter of its health. Below a quarter, a walking frame limps, dragging
  the leg on that side. The Assembly Gantry's plates take the dents out again.
- **The Assembly Gantry reaches the tall frames.** Its arm telescopes, so the welder reaches a Colossus's or an
  Executive's shoulders instead of striking an arc from the knees.

  <img src="../../images/gantry_colossus.gif" width="420" alt="From the front-right, a Colossus builds itself on the Assembly Gantry; the arm's upper arm and forearm slide out on steel until its head stands at the Colossus's chest and shoulders, welding each part home; then the turntable turns the frame round for its last shoulder module">

## Changed

- **One rule for handling a player.** The Bulwark's lift, the Kite's talons, the Tractor Beam and the Grapple Hook
  take a player only if that player trusts you or is on your team. "... has not authorised handling. Ask them to
  trust you."
- **Getting off a flier puts you on the ground** beside it, instead of on its back to fall from there.
- **Parked mecha are cheap to draw under shader packs too**, with Iris and the BSL or Complementary packs, and look
  the same.

## Fixed

- **Power beside the Gantry no longer stops a build.** A frame may now overhang what stands beside the pad, such as
  the Galvanic Pile that powers the Gantry.
- **Old goggles wait for you.** Goggles coming back from the old Curios head slot to a creative player with no room
  anywhere stay at their feet instead of vanishing.

## Updating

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

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
