[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/shells.md)

# Utility Shells

Choose between tossing creatures, sprinting across open ground and climbing walls.

![From behind, a jar in a Spider Walker walks up to a stone wall, climbs straight up it and walks on across the top](../../images/spider_walker_climb.gif)

*A Spider Walker climbing: walk into the wall.*

Since 0.7.2 the Spider Walker's legs find their own footing: each foot reaches for the block under it, up a wall and
down a stair, and each pad lands with a metal thump.

<img src="../../images/spider_walker_legs.gif" width="420" alt="Side by side, the same Spider Walker run before (left) and after (right): it walks up to a stone wall, climbs its face and over the top, and goes down a flight of stone steps onto a stone floor; on the left the legs swing in a fixed rhythm whatever is under them, on the right each foot reaches for the block beneath it, the legs fold up the wall and step down the stairs one by one">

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

![From behind and to one side, a jar on a Rover drives off down a stone road past a row of log posts](../../images/rover_sprint.gif)

*The Rover's sprint: **Ability**.*

![From behind, a jar in a Lunk lifts a pig overhead in its fists and throws it high into the air](../../images/lunk_toss.gif)

*The Lunk's toss: look at a creature within 4 blocks and press **Ability**.*

---

← [Borrow a mob’s body](hosts.md) · [Player handbook](README.md) · [Build and pilot a mecha](mecha.md) →
