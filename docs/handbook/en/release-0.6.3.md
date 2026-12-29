[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.6.3 · Bodies at work

[New](#new) · [Changed](#changed) · [Updating](#updating)

Every headless body has a trick of its own. Put one on a Treadmill to power your machines. Saw a chicken without a jar and you’ll have to catch it first.

<img src="../../images/company_gym.gif" width="600" alt="The company gym: a headless cow, chicken, horse and spider walk in place on Treadmills in a row against a brick wall, under two Safety Placards showing &quot;A HEALTHY BODY IS A PRODUCTIVE BODY&quot;">

## New

- **Every body does something.** The ten hosts that had no trick now have an Ability at 50% sync, such as the cow's
  **Moo**, the pig's **Rooting** and the cat's **Hiss**. Five more have a Secondary at 75%, such as the wolf's
  **Howl** and the dolphin's **Treasure Sense**. Every one is listed under Full details.
- **The headless chicken.** A chicken sawn without a jar runs in tight, flapping circles round where it was cut.
  "DOLORES: It will be fine. Probably."

  <img src="../../images/headless_chicken.gif" width="420" alt="A headless chicken runs and flaps across a small farmyard past a pond and the hay, stops for a breath, then sets off again">

- **The Corporate Wellness Treadmill.** Ride a host onto the belt and get off: "Clocked in." It walks in place and
  makes power, more or less by species, and feeds it to the machine at its near end. **Use** it to read it.

## Changed

- **The Safety Placard** has a new notice: "A HEALTHY BODY IS A PRODUCTIVE BODY".
- A memo the first time a Treadmill powers a machine, and handbook pages on the Treadmill and on every body's trick.

## Updating

- Worlds from 0.6.2 load as they are.
- A 0.6.3 game can join a 0.6.2 server; a 0.6.2 game cannot join a 0.6.3 server. Update both.

<details><summary>Full details</summary>

**The new Abilities (at 50% sync)**
- Cow, **Moo**: animals that eat wheat within 16 blocks follow you for 10 seconds.
- Pig, **Rooting**: carrots, potatoes, beetroots and mushrooms within 16 blocks are outlined for you alone, through
  the ground, for 10 seconds.
- Sheep, **Shed**: 1 to 3 wool of its colour; the fleece stays on.
- Llama, **Spit**: 1 damage and a shove, 12 blocks.
- Villager, **Sound the Bell**: raiders within 32 blocks glow, villagers run indoors.
- Piglin, **Barter**: a gold ingot from your pockets, admired for 6 seconds, then a barter's loot. "No gold in your
  pockets. Piglins check."
- Strider, **Warm Up**: on or off; standing still on lava heals you.
- Turtle, **Withdraw**: 80% less damage for 5 seconds, going nowhere.
- Frog, **Long Jump**.
- Cat, **Hiss**: creepers within 8 blocks back off for 5 seconds.

**The new Secondaries (at 75% sync)**
- Camel, **Dash**.
- Horse, donkey and mule, **Rear**: a ring of knockback (players only where PvP is on).
- Iron golem, **Mend**: an iron ingot, +25 health.
- Wolf, **Howl**: your own tame wolves within 16 blocks follow you for a minute.
- Dolphin, **Treasure Sense**: bubbles point to the nearest shipwreck, ocean ruin or buried treasure within 4 chunks.

**New traits at 25% sync**
- A sheep takes half fall damage, iron golems leave a villager alone and piglins a piglin.

**The headless chicken**
- It never runs more than 12 blocks out, and runs round ponds and pits.
- Ride the chicken, attach a lead or put it on a Treadmill to stop it running. The server setting `bodies.headlessChicken` turns this behaviour off.
- A chicken host from an older world runs round where it stands.
- Watching one run for 10 seconds earns a hidden advancement.

**The Treadmill**
- Two blocks long. It makes 4 to 24 FE/t by species (a cow 10, a chicken 12, a camel 24, anything not listed 8),
  holds 10 kFE and pushes up to 1,000 FE/t from its near end, as the Galvanic Pile does.
- A body on the belt rots twice as fast; a laced one is Tired and makes half; full sync adds 10%.
- Fliers, swimmers, ghasts, striders, slimes, shells and the heavy ones refuse ("Ghasts do not do cardio."), and a
  creature with its head on gets "Staff with heads use the stairs."
- The rates are a data map (`headinajar:treadmill`) a modpack can change, and the server value
  `bodies.treadmillOutput` scales them all.
- Advancements **Corporate Wellness** and **Cardio Department**.

</details>

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
