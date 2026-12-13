[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/commands.md)

# Commands

Check who can run each command and what it changes.

Everything is under `/headoffice`.

## All commands

| Command | Who | What it does |
|---|---|---|
| `/headoffice trust add <players>` | anyone | Lets those players open your corpse, handle your head and body, lift you, your mecha and whatever you ride with Telekinesis, and top up your jar. "%s may now handle your head and body", or "%s is already trusted" |
| `/headoffice trust remove <players>` | anyone | Takes that back. "%s is no longer trusted", or "%s was not on your trust list" |
| `/headoffice trust list` | anyone | "Trusted: ..." |
| `/headoffice courier quote` | anyone | Check the price and arrival time for free. After booking, check the countdown or the reason for a hold. |
| `/headoffice courier` | anyone, as a jar or in a socket | [Call the Courier](life-support.md#the-courier) for your body or corpse. Pay up to a fifth of a basic jar’s charge (20,000 FE by default). Even 0 FE works. Calling again checks the delivery without a second charge. |
| `/headoffice status` | anyone | Your form, link strength, where your head and body are (set down, in a Cradle, carried; standing or a corpse) with dimension and coordinates, and your charge, in your own language. |
| `/headoffice status <player>` | operators | The same for another player. |
| `/headoffice separate <player>` | operators | Takes the player's head off on the spot, with a new **Life Support Jar**, **Relay Goggles Mk I** and **Collar Cam**. No chair, saline or power needed. |
| `/headoffice restore <player>` | operators | Puts the player's head back on their body (the body must be loaded). |
| `/headoffice downsize <player>` | operators | Downsizes the player's own head on the spot, wherever it is, as the Downsizing Tank would: a Reduced Jar's two module slots, any module beyond them handed back. A head already downsized, or in a Reinforced or Executive jar: "Nothing changed for Steve". |
| `/headoffice rehydrate <player>` | operators | Puts the player's downsized head back to full size at once, with three module slots. A head at full size: "Nothing changed for Steve". |
| `/headoffice staff list [player]` | operators | One line per worker (number, name, species, site, job, status), and what staff thinking costs the server. |
| `/headoffice staff recall <player>` | operators | Every worker of that player drops its card back in its rack and goes back to its clock (by the company shuttle if far away). |
| `/headoffice staff pause` | operators | Every worker stops where it is: "All staff are on a mandatory break." Again: "Back to work." Kept with the world. |

---

← [Find the next advancement](advancements.md) · [Player handbook](README.md) · [Configure a world or client](configuration.md) →
