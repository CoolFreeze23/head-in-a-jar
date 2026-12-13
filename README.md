[![Head in a Jar — Lose your head. Keep your job.](docs/images/cover-en.jpg)](https://coolfreeze23.github.io/head-in-a-jar/)

**[Try the 0.8.4-branches.4 prerelease (.jar)](https://github.com/CoolFreeze23/head-in-a-jar/releases/download/v0.8.4-branches.4/head-in-a-jar-0.8.4-branches.4.jar)** · [Download stable 0.8.4 (.jar)](https://github.com/CoolFreeze23/head-in-a-jar/releases/download/v0.8.4/head-in-a-jar-0.8.4.jar)

[Install](#install) · [Gameplay tour](https://coolfreeze23.github.io/head-in-a-jar/) · [Player handbook](docs/handbook/en/README.md) · [Release notes](docs/handbook/en/releases.md) · [Português (Brasil)](README.pt-BR.md)

**Head in a Jar** is a Minecraft mod that lets you remove your head, put it in a jar and keep playing. Your body sees through a camera on its neck. Your head can borrow a spider, pilot a custom mecha or run a business.

*At Noggin & Sons, we count employees by the head. This used to be easier.*

**Choose one build.** The optional [prerelease](https://github.com/CoolFreeze23/head-in-a-jar/releases/tag/v0.8.4-branches.4) adds the closed branches and recipe book unlocks described below, plus [recovery and model fixes](CHANGELOG.md). Choose stable 0.8.4 to keep playing on a 0.8.4 server.

## Install

**Starting fresh?** [Download the Return Policy profile](https://github.com/CoolFreeze23/head-in-a-jar/releases/download/v0.8.4-branches.4/head-in-a-jar-0.8.4-branches.4.mrpack) and import the `.mrpack` file in a compatible launcher. It includes Head in a Jar and fetches GeckoLib for Minecraft 1.21.1 and NeoForge 21.1.265. Launch the profile and create a world. Leave structures enabled to find the abandoned branches. You can build the chair in either case.

**Already have a profile?** Use the manual steps below.

1. Set up **Minecraft Java Edition 1.21.1** with **Java 21**. Run the [NeoForge 21.1.262 installer](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.262/neoforge-21.1.262-installer.jar) or use a launcher profile with NeoForge **21.1.200 or newer** for 1.21.1.
2. Download [GeckoLib for NeoForge 1.21.1](https://modrinth.com/mod/geckolib/versions?g=1.21.1&l=neoforge). Choose **4.9.3 or a later 4.x**.
3. Back up existing worlds before updating. Put **two files** in that profile’s `mods/` folder — your chosen Head in a Jar build and GeckoLib. Replace older copies.
4. Launch the NeoForge profile and create a world or join a server. For multiplayer, install the same builds of both mods on the server and every client.

The prerelease gets you started with a chat memo and the vanilla recipe book. [Patchouli and JEI are optional](docs/handbook/en/integrations.md). The game, handbook and DOLORES’s voice support English and Brazilian Portuguese.

## Your first operation

Press **L** by default and open **Orientation Day**. Hover over the icons for directions. The packing list remembers each part you pick up. Other tabs open when you pick up a Staff Lanyard, Syringe or Surgical Saw, place or open a Gantry, or complete the operation.

Look for a jar sign in fields or woods. A master cartographer can sell you a **Closed Branch Map** for eight emeralds and a compass. Follow the cyan banner and check the barrel. A **Field Office** has four amethyst shards, fuel, a furnace and a crafting table. A **Returns Kiosk** stocks two slimeballs. Try the front button. The kiosk has one recording and the office has two. The staff have gone home. The phones have not.

Follow DOLORES’s first memo and the vanilla recipe book. [Your first week](docs/handbook/en/first-week.md) has the complete shopping list. [Check the branch barrel](docs/handbook/en/book.md#closed-branches). Someone left a forwarding address.

1. **Make surgical steel.** Combine an iron ingot, bone meal and either coal or charcoal in any order. Smelt the blend. Pick up the ingot. In Return Policy, open the recipe book at a **crafting table**, show all recipes and search for **27-B** to see the Separation Chair.
2. **Power the chair.** Place the lower half of a Galvanic Pile directly behind the Separation Chair. Feed it ten rotten flesh or fourteen raw fish to reach **40,000 FE**. [Leave room for the tray and moving parts.](docs/handbook/en/chair.md)
3. **Sit down with Use.** Load a Life Support Jar, Relay Goggles Mk I, a Collar Cam and **four bottles of Cranial Saline**.
4. **Consider packing a Suture Kit.** It takes one extra bottle of saline, a string, an iron nugget and either a slimeball or honeycomb. It saves the jar if your body dies.
5. **Hold Sign for two seconds.** You can cancel with **Sneak** before five seconds. At the default settings, that costs **10,000 FE**.

The warranty covers the jar. Your employer has declined to comment on its contents.

Look on the tray to your left. If an empty Life Support Cradle was within three blocks, check there first. With a **Head Satchel** in your inventory, **Use** the jar to pick it up. A carried head has a perfect link and uses no saline.

<details>
<summary>Watch the operation from a safe distance · gameplay at 2× speed</summary>

![The chair lowers its shield, scans the patient and transfers the head to a jar on the left tray.](docs/images/operation.gif)

</details>

## What do you want to do?

| I want to… | Start here |
| --- | --- |
| Find my head or put it back on | [Link and recovery](docs/handbook/en/life-support.md) · [Suture Kit](docs/handbook/en/life-support.md#putting-your-head-back-on) |
| Get around in a jar | [What my form can do](docs/handbook/en/forms.md) · [Modules](docs/handbook/en/modules.md) · [Downsizing](docs/handbook/en/downsizing.md) |
| Borrow a body | [Mob hosts](docs/handbook/en/hosts.md) · [Utility Shells](docs/handbook/en/shells.md) |
| Build a better body | [Mecha](docs/handbook/en/mecha.md) · [Genetics](docs/handbook/en/genetics.md) |
| Run a workplace | [Hire staff](docs/handbook/en/workforce.md) · [Pay them](docs/handbook/en/payroll.md) · [Resolve a strike](docs/handbook/en/careers.md) |
| Set up a server | [Commands](docs/handbook/en/commands.md) · [Configuration](docs/handbook/en/configuration.md) · [Other mods](docs/handbook/en/integrations.md) |

## Which key do I press?

**Home** swaps between head and body. You can always return from your linked body to your jar. Going back into your body needs **more than 20% signal**.

| Default | Action |
| --- | --- |
| **J** | Open the jar menu while in your jar |
| **R** / **Mouse 5** | Use your primary / secondary ability |
| **V** | Drive, tip your jar or use your mecha’s movement skill |
| **C** | Hold to zoom with a Zoom Optic on the Collar Cam |

[Controls for each form](docs/handbook/en/controls.md) · [All handbook chapters](docs/handbook/en/README.md) · [Replace a lost book](docs/handbook/en/book.md)

## What’s new in 0.8.4?

**Everyone** gets fitted jars for hosts, true-size heads, the Overflow Bell and a Downsizing Tank that shrinks heads to 60% of their usual size.

**With Vanilla Backport**, copper golems can sort your mail for one copper nugget per day. A fully oxidized employee retires as a statue. Payroll keeps the file.

[See the Copper Workforce in action](docs/handbook/en/release-0.8.4.md) · [All releases](docs/handbook/en/releases.md) · [Full changelog](CHANGELOG.md)

## Building from source

Use **JDK 21** and run `./gradlew build` (Windows `.\gradlew.bat build`). The first build downloads dependencies, including optional integrations. Find the JAR in `build/libs/`.

**License** · All rights reserved for now.
