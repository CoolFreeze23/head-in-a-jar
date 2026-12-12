[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.7.1 · Secondment

[New](#new) · [Fixed](#fixed) · [Updating](#updating)

Put a jarred head on a headless body with the Secondment Collar, and the head drives the body as a member of your
staff: the head brings the skills, the body brings the hardware.

## New

- **The Secondment Collar.** With hands, **Use** it on a host, then **Use** a Jarred Head on the collared host. The
  jar twists on, the body mumbles in the head's voice, and the pair works for you under the head's own file. "One
  head per body. HR is very clear."
- **Head is skills, body is hardware.** The head brings its jobs, wage, temper and turret post; the body brings its
  movement, hands, carry, health and habits (a zombie body burns by day).

  <img src="../../images/secondment_climb.gif" width="420" alt="From beside a six-block stone-brick wall, a headless spider with a skeleton head in a jar on its brass collar climbs the wall's face to the top and stands on it, shooting arrows down at a creeper walking across the grass below; the creeper flashes red at each hit as it comes on toward the camera">

- **Team sync.** The pair grows into each other with work: at 25% the body's traits, at 50% its Ability, at 75% its
  Secondary, at 100% faster work and the Team Spirit advancement.
- **Broth.** The collar's canister needs broth. Staff top it up at each punch-in from the Time Clock's new
  **Broth tank**, seen on the clock's new **Broth** tab.
- **The Redundancy Package.** When the body dies, the head floats down under a tiny gold canopy and lands as a placed
  Jarred Head with its file and grade, and DOLORES regrets the loss of the body.

  <img src="../../images/redundancy_package.gif" width="420" alt="A headless ravager with a zombie head in a jar on its collar stands on a stone ledge six blocks up beside its employer; struck, it falls, and the jar shoots up from its neck under a small gold canopy, drifts down the face of the ledge and lands at its foot as a placed jarred head, the canopy folding beside it; then Jade on the placed head shows its file: Jarred Head, Title: Clerk, No. 0002, Night Shift, Dev's staff, Nigel (Zombie)">

- **Sixteen famous pairings.** DOLORES remarks on each once: "Security has taken the stairs. All of them."
- Three advancements, one memo, a handbook entry, Jade lines for a secondee and the server value `staff.secondment`.

## Fixed

- **The brass collar under a hosted jar** sampled the wrong rows of its sheet, so its back, side walls and one lug
  could be missing.
- **Swimming staff punch in from the water.** A squid on staff never reached its clock; now it punches from the
  water within reach of it, and a clock with no water by it is told so.
- **Climbing staff stay on top of a wall.** A spider stepping onto a stop at a wall's edge let go and fell.
- **Headless drowned, strays and sheep** no longer show their overlay's or wool's head above the neck.

## Updating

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

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
