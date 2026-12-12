[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/configuration.md)

# Configuration

Check the file paths, defaults and allowed values for each setting.

[Server values](#server-values) · [Client values](#client-values)

The server values are per world, in `serverconfig/headinajar-server.toml` inside the world folder. The client values
are in `config/headinajar-client.toml`, and since 0.8.4 on a screen of their own too: Head in a Jar's **Config** button
in the mods list, each option named and explained in English or Portuguese. The server values are not on it.

## Server values

| Key | Default | Range | What it changes |
|---|---|---|---|
| `jar.maxCharge` | 100000 | 1,000 to 10,000,000 | FE a basic or Compact jar holds. A Reinforced jar holds 2.5 times this, an Executive jar 5 times. The Courier's fee is a fifth of it. |
| `jar.idleDrain` | 2 | 0 to 10,000 | FE per tick a jar spends keeping its head alive while you are the jar. 0 turns it off. |
| `jar.telekinesisRange` | 16 | 4 to 64 | How far Telekinesis reaches, in blocks. A hold lets go 8 blocks past this. |
| `jar.telekinesisMaxHardness` | 50.0 | 0 to 1,000 | The hardest block Telekinesis can lift (obsidian is 50). |
| `booth.energyPerOp` | 40000 | 0 to 1,000,000 | FE one separation costs. The chair won't start until its buffer holds all of it. |
| `booth.botchEnabled` | true | true / false | A worn blade can botch the cut and leave your view upside down for 30 seconds. |
| `link.goggleRanges` | 48, 160, 640 | whole numbers above 0 | Link range in blocks for Relay Goggles Mk I, II and III. |
| `link.portalRule` | block | block / break | A linked body without its head at a portal: `block` stops it ("Your body can't leave your head behind. Carry it in a Head Satchel."), `break` lets it through and the link breaks. Carrying your head, or an Entangled Pair, lets you through either way. |
| `link.allowManualUnlink` | true | true / false | Whether **Swap** may take you out of your body at any signal. Off: "This server doesn't allow swapping out. Walk back to your head." |
| `life.linkLossInventory` | corpse | corpse / keep / vanilla | When a linked body dies: `corpse` keeps your things on the corpse, `keep` leaves them with you, `vanilla` drops them. |
| `life.salineDrainSeconds` | 12 | 1 to 3,600 | Seconds per mB of Cranial Saline a head uses out in the world. Docked and carried heads use none. A Saline Recycler doubles it. |
| `life.protectOfflineBodies` | true | true / false | Idle bodies, corpses and placed heads of offline players can't be hurt. |
| `genetics.pvpTurrets` | false | true / false | Turret Pedestals may shoot players who are not on the owner's team. Off, their shots and blasts pass over players. |
| `genetics.keepGenesOnDeath` | true | true / false | Spliced genes stay in your body when you die and respawn. |
| `genetics.phaseThroughWalls` | true | true / false | The Phase gene may dash through walls. Off: "This server keeps its walls." |
| `genetics.bulldozeBreaksBlocks` | true | true / false | The Bulldoze gene breaks the leaves, crops, flowers and cobwebs it walks into. Off: it only shoves. |
| `genetics.specimenPrinting` | true | true / false | The Body Printer's Template slot prints hosts from DNA Fractions. Off, the slot is locked: "Specimen printing is not licensed on this server." |
| `saw.allowBabies` | false | true / false | Babies may be sawn (as before 0.6.0). Off: "Child labour is against company policy. Come back when it's grown." |
| `staff.morale` | true | true / false | Morale moves with pay. Off: it never moves and every head shows Content; wages are still taken. |
| `staff.complaints` | true | true / false | Disengaged heads on plinths complain over their jars every two minutes. Off: they sulk in silence. |
| `heads.deskJobs` | true | true / false | Fed heads on plinths do their desk jobs. Off: titles, bells and lunch stay, desk jobs stop. |
| `heads.lookouts` | true | true / false | A head with no attack fits a Turret Pedestal as a Lookout. Off: "That head (Pig) has nothing to shoot with." |
| `heads.wardenDarkness` | true | true / false | A warden head at a Grievance gives Darkness to every player within 16 blocks when it shrieks. |
| `heads.livingLibrary` | true | true / false | Placed and station heads give one sample a day to a tool or a Leech Jar. Off: tools do nothing on heads. |
| `bodies.treadmillOutput` | 100 | 0 to 1,000 | What a Corporate Wellness Treadmill makes, in percent of its body's rate. |
| `staff.enabled` | true | true / false | Living staff can be hired. Off: the Lanyard refuses ("Staffing is not licensed on this server."), Time Clocks only keep time, every staff brain is off. |
| `staff.hireHostiles` | true | true / false | Hostile creatures can be hired at half their health. Off: "Head Office does not hire hostiles on this server." |
| `staff.maxPerPlayer` | 24 | 0 to 1,000 | Most living staff one player may employ. |
| `staff.maxPerClock` | 8 | 1 to 64 | Most staff on one Time Clock's roster. |
| `staff.thinkTicks` | 10 | 5 to 40 | Ticks between a worker's thinks. Higher is cheaper and slower. |
| `staff.clockSpacing` | 8 | 1 to 64 | Blocks needed between two Time Clocks, on the level. |
| `staff.siteRadius` | 16 | 8 to 16 | How far a site reaches from its clock on the level (8 up and 8 down). |
| `staff.detailSize` | 6 | 0 to 16 | Most staff on one player's detail. |
| `staff.detailShuttle` | true | true / false | A detail left far from home takes the company shuttle back to its clock. Off: it stays where it was left, on Hold. |
| `staff.secondment` | true | true / false | A Secondment Collar can be fitted and a jarred head seated on it. Off: the collar refuses, and heads already seated stand by where they are. |
| `staff.promotion` | true | true / false | A Team Lead of your own can be promoted to the Board. Off: "Promotions are frozen on this server."; reviews and grades go on. |
| `staff.promotedArrayCap` | 3 | 0 to 9 | Promoted heads per Cerebral Array that make the promoted rate; any more make their species' plain rate. |
| `staff.promotedArrayBonus` | 150 | 100 to 300 | What a promoted head makes at a Cerebral Array, in percent of its species' rate. |
| `staff.strikes` | true | true / false | Neglected sites go on strike at dawn (never in a world's first week). Off: no strikes. |
| `staff.boardUnionises` | true | true / false | A "unionise" motion that really carries walks out a site near the Array that already meets the strike test. Off: the motion is only words. |
| `staff.automationMorale` | true | true / false | With Vanilla Backport: staff and heads within 8 blocks of a wild copper golem that moved things lose 2 morale at dawn, 4 at most. Off: nobody loses morale; the Roster line and the Time and Motion Study go on. |
| `combat.lanceUnseatsHosts` | true | true / false | A lance's unseating hit (a charging spear, or any weapon in `#minecraft:spears` that knocks a rider off) takes a jar off its host body, Rover or Spider Walker. Off: hosts hold, as mechas, Neural Sockets and the Passenger Pod do. |
| `bodies.headlessChicken` | true | true / false | A chicken host nobody rides runs in circles round where it was cut. Off: it stands still like any host. |



## Client values

| Key | Default | Range | What it changes |
|---|---|---|---|
| `photosensitive` | false | true / false | No flashing, tearing or static bursts in the link HUD; signal effects are shown as text. The swap is a plain crossfade. Also stops all camera movement from the mod's effects, and keeps the rest of the mod's motion small. |
| `staticIntensity` | 100 | 0 to 100 | How strong the link's static and scanlines are, in percent. |
| `handshake` | true | true / false | Play the Neural Handshake when first boarding a host. Off: a flat 5% sync. |
| `doloresVoice` | true | true / false | DOLORES speaks her lines aloud. Off: her lines show as text only. |
| `screenShake` | 100 | 0 to 100 | How much the mod's effects may move the camera (shake, kicks, field-of-view pulls), in percent. It also tones down, to no less than about a third, how much bodies, jars and tools in hand move. |
| `memos` | true | true / false | DOLORES's memos: a line in chat with a beep, the first time something new happens. Off: none are shown, and those missed are not sent again. |
| `hudNumbers` | false | true / false | Keep the numbers beside the jar's bars up all the time. Off: they show while a bar is under a quarter, while you hold **Sneak**, and for three seconds after a change. |
| `lanyards` | true | true / false | The staff badge on heads and stations that work for someone. Off: no badges are drawn for you. |
| `staffChalk` | true | true / false | The Clipboard's chalk lines round marked stops and areas while you hold one. |
| `staffNameplates` | true | true / false | A worker's given name over it when you look at it from close by. Off: no names (their stop lines still show). |
| `geneQuirks` | true | true / false | Hear other players' and hosts' gene quirks (the moos, oinks, croaks, sneezes and sobs). Off: only your own. |
| `hostFit.nautilus` | SHELL | SHELL / MOUTH | How your jar is fitted on a hosted nautilus: the Shell Mount on the crown or the Mouth Mount in the shell's opening (see [Lookout Necks and Shell Mounts](hosts.md#lookout-necks-and-shell-mounts)). Only how it looks, and only for you. |
| `hostFit.zombie_nautilus` | SHELL | SHELL / MOUTH | The same, for the zombie nautilus. |

---

← [Look up a command](commands.md) · [Player handbook](README.md) · [Choose optional mods](integrations.md) →
