# Equivalent Access

An **economy mod** for Minecraft 1.21.1 (NeoForge), made for modpack creators. Players get one window, the **Codex**: they sell items for coins, buy back what they have learned, and spend the rest on skills, stories, creatures and compasses.

It depends only on NeoForge. Everything is configured with plain JSON, and every default is an example that a pack can change or remove.

## What players get

**Collection.** Sell an item to learn it, then buy it back whenever you like.

![The Codex showing learned items and their prices](docs/images/collection.png)

**Bestiary.** Every creature you have defeated. Enough kills unlock a sigil to farm it with.

![A Bestiary page for one creature, with its drops](docs/images/bestiary.png)

**Skills.** Schools of skills bought with coins and opened rank by rank.

![The wheel of skill schools](docs/images/skills.png)

**Chronicle.** Stories that earn coins over time and store them until you collect.

![A Chronicle page for one story, with its animated scene](docs/images/chronicle.png)

**Compasses.** Buy a compass to a kind of place and follow its needle.

![The list of places to buy a compass for](docs/images/compasses.png)

## What a pack can configure

- **Shops:** your own tabs of items or commands, with requirements and purchase limits.
- **Rewards:** commands, knowledge and messages when a player reaches a goal, also as FTB Quests tasks.
- **Values:** what every item is worth, what buying costs and what selling pays.
- **Coins:** one to four, with your names and symbols.
- **Look:** four built-in looks, and resource packs for the rest.

## Start configuring

1. Start the game once. The defaults are copied to `config/equivalent_access/generated/defaults/` to read.
2. Write your change into `config/equivalent_access/`, for example an item's price in `economy/values.json`:

   ```json
   { "values": { "minecraft:diamond": 800 } }
   ```

3. The change applies while the game runs. Check your files with `/equivalentaccess check`.

## Guide

| You want to | Read |
| --- | --- |
| Know where the files are, or ship them in a datapack | [Config files and datapacks](docs/guide/files-and-datapacks.md) |
| Set coins, item values and selling | [Money and values](docs/guide/money-and-values.md) |
| Change how the Codex is opened | [The Codex](docs/guide/codex.md) |
| Set up stories | [Chronicle](docs/guide/chronicle.md) |
| Write schools of skills | [Skills](docs/guide/skills.md) |
| List places for compasses | [Compasses](docs/guide/compasses.md) |
| Change creatures and sigils | [Bestiary](docs/guide/bestiary.md) |
| Add a shop tab | [Shops](docs/guide/shops.md) |
| Give rewards and items | [Rewards and items](docs/guide/rewards-and-items.md) |
| Restyle the Codex | [Changing the look](docs/guide/look.md) |
| Check what does not work | [Commands](docs/guide/commands.md) |

## For developers
`./gradlew build` builds and tests the mod, with Java 21. See [Development](docs/development.md), [Architecture](docs/architecture.md) and [Tasks](docs/tasks.md).

## Status
Beta. MIT license, see [LICENSE](LICENSE).
