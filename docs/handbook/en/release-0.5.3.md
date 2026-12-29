[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.5.3 · Dents from every side

[Changed](#changed) · [Fixed](#fixed) · [Updating](#updating)

Dents show from every side of a damaged machine. The Assembly Gantry welds each part as it lands, and the jar’s gauges leave more of your view clear.

<img src="../../images/gantry_build.gif" width="600" alt="From the front-right, a Bulwark unfolds itself on the Assembly Gantry's turntable while the Gantry's arm reaches in to weld each part home; the turntable turns it round and it stands finished">

## Changed

- **Dents from every side.** A damaged machine now shows its dents about as plainly from its front, back and flanks
  as the Bulwark does along its left, parked or on the move. The Chimera's flesh bruises, tears and cracks to the
  bone.
- **The Assembly Gantry's arm meets every part as it lands.** Each module shows on the frame only once the welder
  reaches it, and every weld lands on time. The arm crosses an Executive once instead of swinging across it five
  times.
- **A jar's hearts and armour show when they matter.** The glass takes every hit first, so while it holds above 3
  points and your head is unhurt, a jar's screen shows only its three bars.

  <img src="../../images/hud.png" width="420" alt="The HUD at GUI scale 3 while riding an enderman: the host panel at the top left; by the hotbar the enderman's two rows of hearts and under them the jar's three marked bars with their numbers, glass 10/10, charge 17%; no hearts or armour row of the jar's own">

- **The action bar steps up over chat.** While chat lines show under it, the action bar sits just above them instead
  of across them.
- **Setting up a Utility Shell is heard:** a Lunk, a Rover or a Spider Walker set up from its chassis makes the
  machines' "Servo settles".

## Fixed

- **A clean view when you swap into your jar.** Swapping into your jar soon after your head was put back on could
  cover the view with large flat purple squares. The stitch's Nausea now stays with your body.
- **A jar woken from the head you carry** no longer looks out through the inside of your body.
- **A new frame** no longer stands finished on the pad for a moment before it folds up to be built.

## Updating

- Worlds from 0.5.2 load as they are.
- Clients and servers on 0.5.2 and 0.5.3 can connect in either direction.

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

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
