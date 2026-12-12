[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.6.0 · Foundations

[New](#new) · [Changed](#changed) · [Updating](#updating)

The Surgical Saw now says why it will not cut, every creature's head shows in its jar, and every creature the company
touches gets a staff file. Heads can be put on the payroll and wear the company's badge.

<img src="../../images/cerebral_array.gif" width="600" alt="A Cerebral Array with its rack of nine heads (a pig's and a creeper's among them) in their small jars, the gavel on top lifting and dropping">

## New

- **The saw reads a table.** Before anything spins up, the Surgical Saw says why it will not cut, each case in its own
  line, and nothing is spent. "Child labour is against company policy. Come back when it's grown."
- **Some creatures are all head.** A slime, magma cube, shulker, vex, bee, silverfish, endermite or tadpole goes into
  the jar whole, and only into a jar.

  <img src="../../images/slime_executive.png" width="420" alt="A size-4 slime sawn whole into an Executive Life Support Jar and set down on its plinth: the green cube floats in the middle of the saline, its face to you">

- **Big heads need a big jar.** A warden, an elder guardian or a big slime needs a Reinforced Life Support Jar or
  bigger; a ghast or a ravager needs an Executive one. "The Ghast's head needs an Executive Life Support Jar."
- **Every head is drawn in its jar.** Until now only people-shaped heads were drawn; a cow head or a creeper on a
  Turret Pedestal sat in an empty-looking jar. Every vanilla creature's head now shows, floating in the saline.
- **The Personnel File.** Every creature the company samples, cuts, places or fits to a station gets a staff number,
  a name, a department and a short history. **Sneak** + **Use** a placed head with an empty hand to open its file.

  <img src="../../images/jade_staff.gif" width="420" alt="Turning from the grass onto a placed cow head in its jar: Jade shows &quot;Jarred Head&quot;, &quot;No. 0001 · Livestock · Dev's staff&quot;, &quot;Bessie (Cow)&quot; and its morale">

- **Paying a head.** Feed a placed head its wage by hand (wheat for a cow) and it is on the payroll: "Bessie is on the
  payroll. Wages at dawn, from a chest beside it." Paid or not, its morale shows it.
- **Lanyards.** Heads on the payroll, and heads at work in stations, wear a small badge in their employer's team
  colour, or the company's teal.

  <img src="../../images/badges_teams.gif" width="420" alt="From 10 blocks, two players' staff side by side: Turret Pedestals and paid plinth heads, one player's wearing blue badges and the other's red">

- **Leaving.** When a host or a Utility Shell dies, its employer gets an Exit Interview line and a Condolence Card
  drops where it happened: "[Exit Interview] Bessie (Cow), Livestock, 12 days: 'Moo.' Reason for leaving: lava."

## Changed

- **DOLORES keeps to the rules.** Her memos come at most one a minute, never during an operation near you, and no
  longer cover the jar's bars.

  <img src="../../images/memo.png" width="420" alt="Close in front of a jar, its headless body standing behind it; a memo from DOLORES in chat saying jars have no hands and where a Manipulator Arm comes from, its lines sitting above the jar's glass, saline and charge bars">

- **A head set down by hand faces you**, its plinth's front (and its badge) to you. Heads already placed keep the way
  they face.
- Three advancements and new handbook pages on staff files and pay; the saw's page has the table.

## Updating

- Worlds from 0.5.4 load as they are. Heads in them appear in jars that looked empty.
- A 0.6.0 game can join a 0.5.4 server; a 0.5.4 game cannot join a 0.6.0 server. Update both.

<details><summary>Full details</summary>

**The saw's refusals**
- Each refusal comes with the refusal sound, and the creature shakes its head once.
- Babies: "Child labour is against company policy. Come back when it's grown." (a server can allow them again with
  `saw.allowBabies`).
- The Ender Dragon: "The Dragon is a Board matter. See the Board Room Core." The Wither: "The Wither has three heads
  and no Human Resources department."
- Other bosses, named creatures, other people's pets, hosts, shells and armour stands each have their own line too.

**All-head creatures**
- Without a jar: "A slime is all head. Bring a jar; there would be no body to keep."
- With one, the whole creature goes into the jar: no body is left, nothing drops and a slime does not split.

**Big heads**
- A warden, elder guardian, hoglin, zoglin, sniffer or a size-2 slime or magma cube needs a Reinforced Life Support
  Jar or bigger; a ghast, a ravager or a slime of size 4 or more an Executive one.
- Without a jar they give a body as before.
- A snow golem loses its pumpkin to the first cut ("Pumpkin removed. The head underneath is snow. Saw again.").

**Heads in jars**
- Until now only heads of people-shaped creatures (zombies, skeletons, villagers, illagers and the like) were drawn: a
  placed cow head, a creeper on a Turret Pedestal or a blaze in a Cerebral Array sat in an empty jar.
- Every vanilla creature's head now shows, scaled to float inside the saline (a creature's jar is kept fuller than
  your own), and the creatures that are all head are drawn whole.
- A head records the jar it went into, and one in a Compact Jar is drawn in that jar's shape; the other three jars
  still look alike.

**The Personnel File**
- A staff number, a name from HR's pool, a department and up to eight history lines.
- With Jade: "No. 0012 · Livestock · Steve's staff", and the name for the employer and those they trust.
- Its employer can rename it on the file card (16 characters).
- Sneaking and using a villager head with an empty hand now opens its file instead of its trades.

**Pay**
- Use a placed head's wage on it by hand (wheat for a cow, a carrot for a pig) to put it on the payroll.
- At each dawn it takes one wage from a chest beside it. Its morale goes up when paid and down when not (Engaged,
  Content, Disengaged).
- A head that has never been paid by hand is a trophy and never takes anything. Villager heads still trade and are
  never paid by hand.

**Lanyards**
- Worn by a head on the payroll, and by every Turret Pedestal, Employee Mount, Neural Socket and Cerebral Array with a
  head in it, in the employer's team colour or the company's teal.
- The client setting `lanyards` hides them.

**Leaving**
- The employer is the player who sawed the host, or placed the shell. They get one Exit Interview line.
- A host farm sends one line for each host that rots away.

**DOLORES**
- Her memos now come at most one a minute, and never while a Separation Chair near you is operating.
- Two new memos: the first time one of your creatures is numbered, and the first unpaid dawn.
- Her memos no longer cross the jar's bars: the chat sits above them while they show.

**Heads set down by hand**
- A jarred head placed by hand used to be set facing away from whoever placed it, turned only partway round to look
  at them; it now looks at the player who set it down.

**Also**
- Advancements: Entirely Head, Staff Number and Pay Grade.

</details>

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
