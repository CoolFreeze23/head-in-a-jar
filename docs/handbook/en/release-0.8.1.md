[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/release-0.8.1.md)

# What's new in 0.8.1 · The Sniffer Division

[New](#new) · [Fixed](#fixed) · [Updating](#updating)

The sniffer goes to work. Ride one as a host, hire one to dig for seeds, put its head on a turret or the Board. None of
it needs another mod: the sniffer, its eggs, torchflowers and pitchers are all in Minecraft 1.21.1.

## New

- **The sniffer host.** Saw a sniffer at half health and ride it as a jar. From 25% sync its Keen Nose is yours:
  suspicious sand and gravel puff for you. At 50%, **Dig**: it lowers its front and digs where its nose is, as a wild
  sniffer does, and up comes a torchflower seed or a pitcher pod, while the saline in your jar clouds with every sniff.
  It remembers where it dug. At 75%, **Scent**: every suspicious block and sniffer egg within 32 blocks is outlined
  for you alone.

  <img src="../../images/scent.gif" width="480" alt="At sunset in a spruce forest, from behind a jar riding a sniffer host: it walks a few steps and stops, then pale yellow outlines of buried suspicious blocks appear in the ground to its left, seen through the earth; the view moves into the jar, and the outlines show past the sniffer's green back.">

- **A sniffer dog at last.** A sniffer head on a Turret Pedestal smells hostiles within 12 blocks through walls,
  invisible ones too, and makes them glow for everyone. It never smells players: "It does not smell colleagues. HR has
  asked it not to." A hired sniffer on a Security card, or on your Whistle detail, does the same every 10 seconds and
  points its nose; it never fights, and your guards go for what it pointed at first.

  <img src="../../images/sniffer_turret.gif" width="480" alt="At dusk, walking up to a sniffer head in a jar on a Turret Pedestal in front of a stone wall: an invisible zombie behind the wall shows through the stone as a glowing white outline, and as the invisible walker comes near, a line over the jar says Hfff. It does not smell colleagues. HR has asked it not to.">

- **The Talent Scout.** A fed sniffer head turns to the nearest creature your Staff Directory has no stamp for, within
  16 blocks. Ring it: "Unfiled: Fox, 10 blocks north." At dawn it files a shortlist. Hire what it pointed at within 5
  minutes and it starts at 60 morale instead of 50.
- **The Head Gardener.** The sniffer head's dawn find goes into a chest touching its plinth, or it plants it on empty
  farmland nearby. Seven happy dawns in a row: "It found a photograph of its grandmother."
- **Survey.** A new Job Card for the one member of staff with a nose. Mark up to 16 by 16 of grass, dirt, moss or mud
  and a Drop-Off: a hired sniffer digs there as a wild one does, once every 8 minutes, never twice in the same spot,
  and carries each find to the Drop-Off.
- **Truffle Season.** A sniffer head seconded onto a pig reads the Survey card too and roots for it; from 50% team sync
  it finds twice as often.
- **Seniority.** A sniffer head on the Board breaks tied votes: "Carried on the casting vote of the oldest member." It
  tables two motions of its own, and a tie on "unionise" that it carries really walks a site out.
- **Ancient Stock.** Torchflower seeds and pitcher pods go in the Gene Splicer's catalyst slot; a pitcher pod is
  heirloom stock, and makes rare mutations twice as likely. Farmers now plant pitcher pods as well as torchflowers.
- Seven new remarks from DOLORES for sniffer heads and sniffer bodies, and a sniffer body on secondment carries three
  stacks.

## Fixed

- The Portuguese Directory shows its title beside the count again.
- A discontinued head's tooltip no longer files it under General Staff: it says "Discontinued line".
- A jar sitting on dropped items says "No hands to pick that up." once for each item, not over and over.
- Staff wider than a block no longer stop short of a spot beside a chest and give up: "Can't get there. Moving on."
- The pig host's Rooting outlines stay on screen with the HUD hidden (F1), as Scent's do.

## Updating

- 0.8.0 worlds load with nothing changed. A 0.8.1 game and a 0.8.0 server can join each other either way, as long as
  both have Vanilla Backport or neither does. On a mixed pair the sniffer host's Dig and Scent and the Survey job only
  work when both are 0.8.1, so update both.

<details><summary>Full details</summary>

**The sniffer host**

| Sync | What you get |
|---|---|
| 25% | Keen Nose: suspicious sand and gravel within 12 blocks puff for you every 2 seconds |
| 50% | Dig, 2 minutes (1 at 100% sync): the block under its nose, 2.25 blocks ahead, if it is grass, dirt, podzol, moss, mud or (with Vanilla Backport) pale moss. The find comes 6 seconds in, the dig ends at 8 and it rises for 2; it stands still meanwhile and your jar goes down with its front |
| 75% | Scent, 30 seconds: suspicious blocks and sniffer eggs within 32 outlined for 10 seconds and counted |

- Dig uses the game's own sniffer dig and its own memory: a sniffer remembers its last 20 dug spots and the newest,
  host or wild, and the memory is saved with it. Refusals: "Sniffers dig soil: grass, dirt, moss or mud. Look at some."
  / "Sand is for the brush, not the nose." / "It remembers digging there. Try fresh ground." / "Too wet to dig. Get out
  of the water." / "Land first. It digs from the ground."
- The first ride brings a memo ("Sniffers are an endangered species. This one is now a company vehicle. Please drive
  it gently."). Advancements: Nose to the Grindstone (dig up a seed), and a hidden one at 100% sync. Cold blood, rots
  2% a minute, 20 FE/t on the Treadmill as before.

**Sniffers on watch**

- At a Turret Pedestal the head alarms on the nearer of what it sees within 16 and what it smells within 12; the
  comparator reads 15 while it is alarmed. The first hostile it finds without seeing it sends a memo ("Your sniffer
  has found an intruder behind a wall. It cannot tell you which wall. It has pointed.") and the advancement Nose for
  Trouble.
- On Security or a Whistle detail a sniffer sniffs every 10 seconds within 12 blocks; the nearest hostile glows for 5
  seconds and is marked, and the sniffer raises its nose at it. A seconded sniffer head keeps the same post on any body.

**The Talent Scout and the Head Gardener**

- The Scout sniffs every 30 seconds (24 when Engaged, a minute when Disengaged: "I could smell potential. I have
  stopped."). Nothing new: "Nothing new within 16. I have smelled everyone." A creature on no file: "Something here is
  not on any file." The dawn shortlist names one species the Directory lacks with its "Found near" hint. A scouted hire
  gets "Scouted by Bessie (Sniffer)" on its file and the advancement Scouted.
- The Gardener plants on empty farmland within 4 blocks across, from 2 below to 1 above its plinth; the first time:
  "It planted it. Facilities did not ask." and a memo. Everything it finds carries "Found by Bessie, No. 0042." Seven
  Engaged dawns in a row give one Snort Pottery Sherd, then the count starts again. Hidden advancement Self-Funding: pay
  a sniffer head its wage with a seed it found.

**Survey and Truffle Season**

- The Clipboard prints a Survey card only for an area of soil with a Drop-Off on a site with a nose on its roster:
  "Nobody here can read a Survey card. It takes a nose." / "Nothing here to survey. Mark grass, dirt, moss or mud." /
  "A survey needs a Drop-Off for the finds." Given by hand to anyone else: "Only a nose can read a Survey card."; a
  sniffer head on a body other than a pig: "The nose is willing. Only a pig body roots for it."
- A delivered find is a task, and so is every 10 minutes on the card. Its Review: "Strengths: thorough, very old.
  Areas for growth: speed." Memo, once: "Your sniffer is surveying. Everything it finds is company property.
  Everything it finds is a seed." Advancement Field Work.
- A truffle pig roots every 8 minutes, every 4 from 50% team sync, and keeps its own 20-spot memory. DOLORES: "The pig
  has found its calling. The calling is the sniffer's." Advancement Truffle Season.
- Pairings, once each: a sniffer head on a wolf ("It is finally a sniffer dog."), a camel, a chicken; a zombie
  ("Logistics has bought a very old van."), villager, skeleton or warden head on a sniffer body.

**The Board**

- With a sniffer head seated, a tie is decided by its casting vote (the lowest staff number, if there are two): "Not
  carried. The oldest member abstained from progress." when it goes against. Its motions: "a heritage listing for the
  moss" and "restore the old gardens", which it always backs.

**Ancient Stock**

- Torchflower seed +8 stability, pitcher pod +8 and heirloom: rare mutations at injection go from 8% to 16%. The
  cassette says "Catalyst: heirloom stock."

</details>

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/release-0.8.1.md)
