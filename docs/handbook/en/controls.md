[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/controls.md)

# Controls

Look up the default keys, then check what each does in the form you’re using.

[Default keys](#default-keys) · [Body](#body) · [Linked body](#linked-body) · [Jar](#jar) · [Host](#host) · [Mecha](#mecha) · [Socket](#socket) · [Shared keys and exceptions](#shared-keys-and-exceptions) · [Ability costs and shortcuts](#ability-costs-and-shortcuts) · [Vanilla keys in the mod's forms](#vanilla-keys-in-the-mods-forms)

In **Controls**, look for **Head in a Jar** to change these six bindings. The tables below use the defaults.

## Default keys

| Action | Name in Controls | Default |
| --- | --- | --- |
| **Jar menu** | Jar menu | J |
| **Ability** | Ability (jar, host, mecha, genes) | R |
| **Secondary** | Secondary (laser, host, mecha, genes) | Mouse button 5 |
| **Swap** | Swap body / head, open Cargo Hold | Home |
| **Drive** | Drive (jar wheels, tip, mecha) | V |
| **Collar zoom** | Collar zoom | C |

## Body

| Action | Default | Result |
| --- | --- | --- |
| **Jar menu** | J | Refused: "Your head is still on. The jar menu is for a head in a jar." |
| **Ability** | R | Your first active gene |
| **Secondary** | Mouse button 5 | Your second active gene |
| **Swap** | Home | Refused: "Your head is still on. The Separation Chair sees to that." |
| **Drive** | V | Refused: "Nothing to drive on foot. Drive is for jars and mecha." |
| **Collar zoom** | C | - |

## Linked body

| Action | Default | Result |
| --- | --- | --- |
| **Jar menu** | J | Refused: "The jar menu is with your head. Swap to it first." |
| **Ability** | R | Your first active gene |
| **Secondary** | Mouse button 5 | Your second active gene |
| **Swap** | Home | Back into your head, at any signal |
| **Drive** | V | Refused: "Your body has legs. Walk." |
| **Collar zoom** | C | Zooms x3 while held, with a **Zoom Optic** on the **Collar Cam** |

## Jar

| Action | Default | Result |
| --- | --- | --- |
| **Jar menu** | J | Opens the Jar menu |
| **Ability** | R | Telekinesis: grab, or set down |
| **Secondary** | Mouse button 5 | Lacrimal Laser |
| **Swap** | Home | Out to your body, on a signal above 20% |
| **Drive** | V | Wheels down or up; without Wheels (or charge), tip over or sit up |
| **Collar zoom** | C | - |

## Host

| Action | Default | Result |
| --- | --- | --- |
| **Jar menu** | J | Opens the Jar menu |
| **Ability** | R | The host's main ability (needs 50% sync); with **Sneak**, or when the host has none, the host's first active gene |
| **Secondary** | Mouse button 5 | The host's second ability (needs 75% sync); with **Sneak**, or when the host has none, the host's second active gene |
| **Swap** | Home | Refused: "Not from up here. Get down first." |
| **Drive** | V | Refused: "Not from up here. Get down first." |
| **Collar zoom** | C | - |

## Mecha

| Action | Default | Result |
| --- | --- | --- |
| **Jar menu** | J | Opens the Jar menu. Hold it with **Sneak** for one second to climb out. |
| **Ability** | R | The selected utility module; with **Sneak**, or with no utility fitted, the mecha's first active gene |
| **Secondary** | Mouse button 5 | Next utility module; with **Sneak**, or with no utility fitted, the mecha's second active gene |
| **Swap** | Home | Opens the Cargo Hold |
| **Drive** | V | The frame's own move (see [Each frame's own move](mecha.md#each-frames-own-move)) |
| **Collar zoom** | C | - |

## Socket

| Action | Default | Result |
| --- | --- | --- |
| **Jar menu** | J | Opens the Jar menu |
| **Ability** | R | Pulses the selected face at full strength |
| **Secondary** | Mouse button 5 | Next face |
| **Swap** | Home | Refused: "Swap works from a jar or a body. Get down first." |
| **Drive** | V | Refused: "Plugged into the socket. Sneak with the jar menu key to unplug first." |
| **Collar zoom** | C | - |

## Shared keys and exceptions

A dash means the key does nothing in that form. While carrying your head, use the **Linked body** table.

- **R reloads shaders?** Iris may share R with **Ability**. Change one binding in **Controls**.
- **Using an older profile?** In 0.5.0, **Swap** moved from K to Home and **Secondary** from G to mouse button 5 to avoid Curios conflicts. Your saved bindings take priority.
- **A shared key stays quiet?** Check the message when you join a world for conflicting controls. With your head still attached, **Swap**, **Drive** and **Secondary** without an active gene can leave a shared key to the other control.

## Ability costs and shortcuts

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
- **Ability** is also the Neural Handshake key (see [Hostile Takeover](hosts.md#the-neural-handshake)).
- In a cockpit, **Drive** is the frame's own move; see [Each frame's own move](mecha.md#each-frames-own-move).
- If **Ability** and **Sprint** share a key, a jar without Telekinesis, and a body with no active gene, take the press
  as a sprint. A message appears the first time the key does both.

## Vanilla keys in the mod's forms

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

---

← [Check what your body can do](forms.md) · [Player handbook](README.md) · [Replace the in-game handbook](book.md) →
