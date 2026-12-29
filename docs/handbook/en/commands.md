[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/commands.md)

# Commands

Check who can run each command and what it changes.

Most commands start with `/headoffice`. Use `/headoffice status` to locate your head and body. Commands marked **operators** require permission level 2 or higher.

## All commands

| Command | Who | What it does |
|---|---|---|
| `/headoffice trust add <players>` | anyone | Lets those players open your corpse, handle your head and body, lift you, your mecha and whatever you ride with Telekinesis, and top up your jar. "%s may now handle your head and body", or "%s is already trusted" |
| `/headoffice trust remove <players>` | anyone | Takes that back. "%s is no longer trusted", or "%s was not on your trust list" |
| `/headoffice trust list` | anyone | "Trusted: ..." |
| `/headoffice courier quote` | anyone | Check the price and arrival time for free. After booking, check the countdown or the reason for a hold. |
| `/headoffice courier` | anyone, as a jar or in a socket | [Call the Courier](life-support.md#the-courier) for your body or corpse. Pay up to a fifth of a basic jar’s charge (20,000 FE by default). Even 0 FE works. Calling again checks the delivery without a second charge. |
| `/headoffice status` | anyone | Shows your form, signal, charge and the dimension and coordinates of each half. Check whether your head is placed, docked or carried and whether your body is still standing. |
| `/headoffice status <player>` | operators | The same for another player. |
| `/headoffice separate <player>` | operators | Takes the player's head off on the spot, with a new **Life Support Jar**, **Relay Goggles Mk I** and **Collar Cam**. No chair, saline or power needed. |
| `/headoffice restore <player>` | operators | Puts the player's head back on their body (the body must be loaded). |
| `/headoffice downsize <player>` | operators | Downsizes the player's own head on the spot, wherever it is, as the Downsizing Tank would: a Reduced Jar's two module slots, any module beyond them handed back. A head already downsized, or in a Reinforced or Executive jar: "Nothing changed for Steve". |
| `/headoffice rehydrate <player>` | operators | Puts the player's downsized head back to full size at once, with three module slots. A head at full size: "Nothing changed for Steve". |
| `/headoffice staff list [player]` | operators | Lists each worker’s number, name, species, site, job and status, then shows how much server time the workforce uses. |
| `/headoffice staff recall <player>` | operators | Calls the player’s loaded workers back to their Time Clocks. They return personal Job Cards if the rack accepts them and take the shuttle for long trips. Workers on notice, in transit or without a clock stay put. |
| `/headoffice staff pause` | operators | Stops all workers where they stand. Run it again to resume. The world saves the pause setting. |
| `/headoffice restoregravity <target>` | operators | Restores gravity to one entity left floating after an earlier Telekinesis lift. Check the target first. This clears its no-gravity setting regardless of how it got there. |
| `/headinajar_handbook <entry>` | anyone with Patchouli | Opens a [handbook entry](book.md#which-edition-do-i-have) on your client, just like the link in a DOLORES memo. |

---

← [Find the next advancement](advancements.md) · [Player handbook](README.md) · [Configure a world or client](configuration.md) →
