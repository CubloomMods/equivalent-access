# Equivalent Access

A small, pack-friendly **economy mod** for Minecraft 1.21.1 (NeoForge). It gives players one window, the **Codex**, to sell items for coins and buy back what they have learned, and gives pack makers data-driven tools to hand out coins, knowledge and rewards.

It depends only on **NeoForge**. Everything is configured with plain JSON, hot-reloaded while the game runs.

## What it adds
- **The Codex** (a table, a tablet or one key, default apostrophe): a window with tabs, in the Minecraft look or three others from Resource Packs.
  - **Collection**: sell an item to learn it, then buy it back whenever you like. Favourites, locks against selling and prices on every item.
  - **Bestiary**: a journal of every creature you have defeated, modded ones included. Ten kills unlock a sigil to farm it with, and further kills earn ranks that pay coins.
  - **Skills**: schools of skills bought with coins, opened rank by rank.
  - **Estate**: virtual holdings bought with coins. They exist only in your account and store coins until you collect them. The next one of a kind costs `baseCost * growth^owned`.
  - **Shop tabs**: every file in `config/equivalent_access/shops/` becomes a tab that sells item stacks (including data components), with unlock conditions, requirements read from the player's data, purchase limits, and entries that run commands (e.g. teach a skill) instead of giving an item.
- **Values**: `values.json` sets what each item is worth, and `economy.json` what buying costs and selling pays.
- **Items for rewards**: Coin Vouchers (five tiers, any amount), Holding Deeds, Knowledge Scrolls, one-time Summoning Sigils.
- **Compasses**: buy one for a kind of place, such as a village or a stronghold, and follow its needle.
- **Rewards**: when a player's coins, income, holdings or lifetime earnings reach a threshold, grant a knowledge set, run commands, show a message. Great for completing quests automatically.
- **Chat filter**: `chat_filters.json` hides chat lines other mods print that a pack does not want to see.
- **Commands**: `/equivalentaccess value set|reset|remove <item>`, `/equivalentaccess learn <set> [players]`, `/equivalentaccess shop check <shop>`, `/equivalentaccess bestiary edit|info|check`.

## For pack makers
See [docs/PACK_MAKERS.md](docs/PACK_MAKERS.md): every config file, every item, and a worked shop example.

## For developers

- [Development](docs/development.md): build, run and release.
- [Architecture](docs/architecture.md): how the parts fit together.
- [Tasks](docs/tasks.md): what is being worked on.

## Status
Beta. Used by the *Mineshoku: Equivalent Reincarnation* modpack, which is where it is play-tested. A new install gets example generators, skills, compasses and rewards, which a pack can replace or remove.

## License
MIT. See [LICENSE](LICENSE).
