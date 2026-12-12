[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.5.4 · Corrections to the minutes

[Fixed](#fixed) · [Updating](#updating)

A small release of corrections. The Board can now vote a motion down, the wrong sampling tool names the right one,
and a mecha's Hemo-Syringe keeps the same rules as the hand syringes.

## Fixed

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

## Updating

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

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
