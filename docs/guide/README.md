# Guide

How to configure Equivalent Access for a modpack. Start with the [README](../../README.md).

## Where do I change this?

| You want to change | Where | Takes effect |
| --- | --- | --- |
| A running world: ways into the Codex, feature switches, sell, income and sigil percentages | Game rules, `/gamerule` | At once |
| What new worlds start with | `config/equivalent_access-common.toml`, or Mods, Config, New worlds | After a game restart |
| Your own sounds, tooltips and notices | Mods, Config, You | At once |
| Content: values, stories, skills, places, creatures, shops | `config/equivalent_access/`, or a datapack | While the game runs; `/reload` for datapacks |
| One item's value or one creature's sigil price | [Commands](commands.md) | At once |

To start a file, copy an example from `config/equivalent_access/generated/examples/` to the same path without `generated/examples/`. The mod never reads the examples where they are.

## Pages

| Page | Covers |
| --- | --- |
| [Config files and datapacks](files-and-datapacks.md) | Where the files are and how datapacks ship them. |
| [The Codex](codex.md) | Opening it and the Collection. |
| [Money and values](money-and-values.md) | Coins, item values and selling rules. |
| [Chronicle](chronicle.md) | Stories that earn over time. |
| [Skills](skills.md) | Schools, ranks and requirements. |
| [Compasses](compasses.md) | Places players can buy a compass to. |
| [Bestiary](bestiary.md) | Creatures, sigils and milestones. |
| [Shops](shops.md) | Your own tabs of items and commands. |
| [Rewards and items](rewards-and-items.md) | Rewards, vouchers, scrolls and the chat filter. |
| [Changing the look](look.md) | What a resource pack can replace. |
| [Commands](commands.md) | Setting values and checking files. |
