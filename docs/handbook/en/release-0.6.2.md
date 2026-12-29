[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.6.2 · DNA for every mob

[New](#new) · [Changed](#changed) · [Fixed](#fixed) · [Updating](#updating)

Every naturally occurring vanilla creature carries a gene. Browse the Gene Splicer by department, track creatures in the DNA Sequencer’s Staff Directory or use a sample to print a host in the Body Printer.

<img src="../../images/cow_gene.gif" width="600" alt="A Syringe jabbed into a cow: the toast &quot;Advancement Made! An Apology to the Cow&quot; and DOLORES's memo &quot;Following a review, the cow has been found to carry genes after all. HR apologises to the cow.&quot;; the sample spins in a Centrifuge and a DNA Sequencer reads its fraction of Ruminant Gut">

## New

- **Every creature carries a gene.** Forty new genes, eighty-nine in all. Ruminant Gut lets you graze, Mountain
  Hooves step up whole blocks, Fleece hides your steps from sculk sensors. Each new gene's cost is printed on its
  cassette: "Cost: you moo when hurt."
- **The Staff Directory.** A new **Directory** tab on the DNA Sequencer: the vanilla creatures by department,
  stamped as your team samples, jars and rides them, with a hint for every blank.

  <img src="../../images/staff_directory.gif" width="420" alt="The DNA Sequencer's Directory tab: &quot;Staff Directory, 2 of 77 on file&quot;, rows of spawn eggs by department with the sampled cow and pig undimmed; pointing at blank cells shows where each creature lives, the jar it wants, its blood, the tool and its genes">

- **Print-to-Order.** Put a good DNA Fraction in the Body Printer's new **Template** slot and it prints a headless
  host of that species. "Your new Cow is ready. It is a little damp."

  <img src="../../images/print_to_order.gif" width="420" alt="The Body Printer at the end of a cow print: the booth door swings open, the headless cow host walks out onto the doorstep, shakes itself in a spray of white droplets and stands; the lamp on top turns from amber to green">

- **A Nitwit's sample** "Carries no readable genes. HR has checked twice." Every other villager still carries Hero's
  Blood.

## Changed

- **The Splicer is sorted by department.** Each row has a department chip: press it for the next department, then
  the arrows for its genes. Twenty-two new named synergies and thirteen new named conflicts.

  <img src="../../images/splicer_departments.gif" width="420" alt="A Gene Splicer's screen: the first row's department chip pressed again and again; the title strip names each department and the row picks that department's first gene">

- **The Safety Placard** has two new notices: "QUIET FLOOR: THE WARDEN IS WORKING" and "PLEASE DO NOT TAP THE GLASS".

  <img src="../../images/safety_placard.gif" width="420" alt="A Safety Placard on a stone-brick wall used again and again, a notice a second, ending on the new &quot;PLEASE DO NOT TAP THE GLASS&quot;">

- Five advancements, five memos, handbook pages and ten new sounds with subtitles.

## Fixed

- **Sampling tools refuse plainly.** A tool that cannot draw from a live creature now refuses with the refusal sound
  and the creature shaking its head.
- **A serum a host or a mecha will not take** is refused the same way, not with the welcome sound.

## Updating

- Client and server must both be on 0.6.2.
- **Before downgrading**, back up the world. Opening it in 0.6.1 strips the new genes from serums and bodies and empties the Body Printer’s Template slot.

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

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
